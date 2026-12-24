package com.wemakeprice.review.api.product

import com.wemakeprice.green.util.WmpImagePathUtils
import com.wemakeprice.green.util.WmpMaskingUtils
import com.wemakeprice.green.util.config.ImageType
import com.wemakeprice.review.api.product.dto.*
import com.wemakeprice.review.api.review.dto.*
import com.wemakeprice.review.api.survey.SurveyService
import com.wemakeprice.review.api.survey.answer.SurveyAnswerService
import com.wemakeprice.review.api.survey.dto.SurveyTypes
import com.wemakeprice.review.api.survey.question.SurveyQuestionService
import com.wemakeprice.review.api.util.ServiceTypeUtils
import com.wemakeprice.review.api.util.UserAgentUtils
import com.wemakeprice.review.common.ReviewDtoConverter
import com.wemakeprice.review.common.ReviewImageDtoConverter
import com.wemakeprice.review.common.constants.DeprecatingMessage
import com.wemakeprice.review.common.constants.ShippingCode
import com.wemakeprice.review.common.dto.DefaultResponse
import com.wemakeprice.review.common.dto.esEvent.EsUpsertEvent
import com.wemakeprice.review.common.dto.parentProd.ParentProdEvent
import com.wemakeprice.review.common.enums.Review20SortType
import com.wemakeprice.review.common.enums.Review20ViewScoreType
import com.wemakeprice.review.common.enums.WmpUserAgentType
import com.wemakeprice.review.config.RedisCacheConfig
import com.wemakeprice.review.config.db.WmpReviewDbConfiguration
import com.wemakeprice.review.core.exception.*
import com.wemakeprice.review.dao.wmp_review.entity.*
import com.wemakeprice.review.dao.wmp_review.entity.custom.Review20
import com.wemakeprice.review.dao.wmp_review.repository.*
import com.wemakeprice.review.enums.AttachType
import com.wemakeprice.review.enums.ReviewChannel
import com.wemakeprice.review.enums.YnFlag
import com.wemakeprice.review.event.SaveReviewEvent
import com.wemakeprice.review.lib.*
import com.wemakeprice.review.lib.score.ScoreService
import org.springframework.cache.annotation.CacheConfig
import org.springframework.cache.annotation.Cacheable
import org.springframework.context.ApplicationContext
import org.springframework.context.ApplicationEventPublisher
import org.springframework.core.env.Environment
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Propagation
import org.springframework.transaction.annotation.Transactional
import java.math.BigInteger
import java.util.*
import javax.annotation.PostConstruct
import kotlin.math.max

@Transactional(transactionManager = WmpReviewDbConfiguration.TRANSACTION_MANAGER,
               propagation = Propagation.REQUIRES_NEW,
               readOnly = true)
@Service
@CacheConfig(cacheManager = "redisCacheManager")
class ProductService(
        private val env: Environment,
        private val applicationContext: ApplicationContext,
        private val tbReviewRepository: TbReviewRepository,
        private val tbReviewProdInfoRepository: TbReviewProdInfoRepository,
        private val tbReviewAttachFileRepository: TbReviewAttachFileRepository,
        private val tbReviewProdInfoInheritRepository: TbReviewProdInfoInheritRepository,
        private val tbViewOrderShippingInfoRepository: TbViewOrderShippingInfoRepository,
        private val tbViewBasicProdInfoRepository: TbViewBasicProdInfoRepository,
        private val tbViewBasicMemberInfoRepository: TbViewBasicMemberInfoRepository,
        private val scoreService: ScoreService,
        private val validatorUtil: ValidatorUtil,
        private val surveyService: SurveyService,
        private val surveyAnswerService: SurveyAnswerService,
        private val surveyQuestionService: SurveyQuestionService,
        private val reviewDtoConverter: ReviewDtoConverter,
        private val reviewImageDtoConverter: ReviewImageDtoConverter,
        private val tbReviewChannelProdInfoRepository: TbReviewChannelProdInfoRepository,
        private val applicationEventPublisher: ApplicationEventPublisher
) {
    private val bestReviewLimitCount = 3L
    private val defaultPage = 1L
    private val defaultPageCount = 10L
    private val defaultReviewLimit = 10L
    private val defaultPhotoReviewLimit = 20L

    private lateinit var self: ProductService

    @PostConstruct
    fun init() {
        self = applicationContext.getBean(ProductService::class.java)
    }

    fun getBestReviews(mId: Long, productNo: BigInteger, userAgentType: String?, isIncludeParentProd: Boolean = false) =
            self.getTotalReviewCountByProductNo(productNo).let { totalReviewCount ->
                if (totalReviewCount == 0L) {
                    MainReviewInfo(isExposeReview = true)
                } else {
                    // google UGC 위반 대응
                    val reportedReviews = getReportedReviewsByMId(mId, productNo, userAgentType, isIncludeParentProd = isIncludeParentProd)

                    MainReviewInfo(
                            isExposeReview = isExposeReview(isIncludeParentProd, productNo),
                            satisfactionRate = self.getSatisfaction(productNo),
                            reviewList = getProductReviews(totalReviewCount,
                                                           self.getPhotoReviewCountByProductNo(productNo),
                                                           mId,
                                                           self.getCachedBestReviews(productNo, isIncludeParentProd),
                                                           defaultPage,
                                                           bestReviewLimitCount,
                                                           userAgentType,
                                                           reportedReviews.first.size,
                                                           originReviewCount = self.getOriginTotalReviewCountByProductNo(productNo))
                    )
                }
            }

    @Cacheable(cacheNames = [RedisCacheConfig.PRODUCT_BEST_REVIEWS_CACHE_KEY],
               key = "#productNo.toString() + '-' + #isIncludeParentProd.toString()",
               unless = "#result.size() == 0")
    fun getCachedBestReviews(productNo: BigInteger, isIncludeParentProd: Boolean = false) = if (isIncludeParentProd) {
        tbReviewRepository.searchByProdNoWithParentProd(productNo,
                                                        Review20SortType.BEST,
                                                        Review20ViewScoreType.TOTAL,
                                                        defaultPage,
                                                        bestReviewLimitCount)
    } else {
        tbReviewRepository.searchByProdNo(productNo,
                                          Review20SortType.BEST,
                                          Review20ViewScoreType.TOTAL,
                                          defaultPage,
                                          bestReviewLimitCount)
    }


    @Deprecated("사용이 중단될 예정입니다")
    fun getAllReviews(mId: Long, productNo: BigInteger, limit: Long, userAgentType: String?, isIncludeParentProd: Boolean = false) =
            AllReviewInfo<ReviewResponse>().apply {
                val totalReviewCount = self.getTotalReviewCountByProductNo(productNo)
                this.isExposeReview = isExposeReview(isIncludeParentProd, productNo)
                this.isExposeLegacyReview = false
                this.legacyReviewCount = 0
                // 리뷰 count 없으면 빈값 리턴
                if (totalReviewCount == 0L) {
                    return this
                }

                val totalPhotoCount = self.getPhotoReviewCountByProductNo(productNo)
                val productReviews = when (limit) {
                    bestReviewLimitCount ->
                        self.getCachedBestReviews(productNo, isIncludeParentProd)

                    defaultReviewLimit   ->
                        self.getCachedProductReviews(productNo, isIncludeParentProd)

                    else                 ->
                        if (isIncludeParentProd) {
                            tbReviewRepository.searchByProdNoWithParentProd(productNo,
                                                                            Review20SortType.BEST,
                                                                            Review20ViewScoreType.TOTAL,
                                                                            defaultPage,
                                                                            limit)
                        } else {
                            tbReviewRepository.searchByProdNo(productNo,
                                                              Review20SortType.BEST,
                                                              Review20ViewScoreType.TOTAL,
                                                              defaultPage,
                                                              limit)
                        }

                }

                // 실제 리뷰 활동 정보들을 채움
                this.satisfactionRate = self.getSatisfactionRate(productNo, isIncludeParentProd)
                this.reviewList = getProductReviews(totalReviewCount,
                                                    totalPhotoCount,
                                                    mId,
                                                    productReviews,
                                                    defaultPage,
                                                    limit,
                                                    userAgentType,
                                                    0)

                if (this.isExposeReview!!) {
                    this.photoReviewList = getPhotoReviewsByOffset(totalPhotoCount, mId, productNo,
                                                                   defaultPage, defaultPhotoReviewLimit, isIncludeParentProd = isIncludeParentProd)
                }
            }


    fun getAllReviewsNew(mId: Long, productNo: BigInteger, limit: Long, userAgentType: String?, isIncludeParentProd: Boolean = false): AllReviewInfoNew {
        val surveyMappedCateCd = surveyService.getCachedSurveyMappedCateCd(productNo)
        val basicProdInfo = self.getBasicProdInfo(productNo)

        return AllReviewInfo<ReviewResponseNew>().apply {
                val totalReviewCount = self.getTotalReviewCountByProductNo(productNo)
                this.isExposeReview = isExposeReview(isIncludeParentProd, productNo)
                this.isExposeLegacyReview = false
                this.legacyReviewCount = 0

                // 리뷰 count 없으면 빈값 리턴
                if (totalReviewCount == 0L) {
                    return AllReviewInfoNew()
                }

                // google UGC 위반 대응
                val reportedReviews = getReportedReviewsByMId(mId, productNo, userAgentType, isIncludeParentProd = isIncludeParentProd)
                val reportedPhotos = reportedReviews.second

                val totalPhotoCount = max(self.getPhotoReviewCountByProductNo(productNo) - reportedPhotos.size, 0)
                val productReviews = when (limit) {
                    bestReviewLimitCount ->
                        self.getCachedBestReviews(productNo, isIncludeParentProd)

                    defaultReviewLimit   ->
                        self.getCachedProductReviews(productNo, isIncludeParentProd)

                    else                 ->
                        if (isIncludeParentProd) {
                            tbReviewRepository.searchReviewsWithParentProd(productNo,
                                                                           Review20SortType.BEST,
                                                                           Review20ViewScoreType.TOTAL,
                                                                           defaultPage,
                                                                           limit,
                                                                           listOf())
                        } else {
                            tbReviewRepository.searchReviews(productNo,
                                                             Review20SortType.BEST,
                                                             Review20ViewScoreType.TOTAL,
                                                             defaultPage,
                                                             limit,
                                                             listOf())
                        }
                }

                // 실제 리뷰 활동 정보들을 채움
                this.satisfactionRate = self.getSatisfactionRate(productNo, isIncludeParentProd)
                this.reviewList = getProductReviews(
                        totalReviewCount,
                        totalPhotoCount,
                        mId,
                        productReviews,
                        defaultPage,
                        limit,
                        userAgentType,
                        surveyMappedCateCd,
                        reportedReviews.first.size
                )

                if (this.isExposeReview!!) {
                    this.photoReviewList = getPhotoReviewsByOffset(totalPhotoCount, mId, productNo,
                                                                   defaultPage, defaultPhotoReviewLimit, reportedPhotos, isIncludeParentProd)
                }

        }.let { allReviewInfo ->
            basicProdInfo?.takeIf {
                isExposeReview(isIncludeParentProd, productNo)
            }?.let { _ ->
                AllReviewInfoNew(
                        allReviewInfo,
                        surveyService.getCachedSummaryInfoForProductQuestion(productNo, surveyMappedCateCd),
                        ReviewListFilterInfo(
                                surveyService.getCachedSurveySearchFilter(productNo, surveyMappedCateCd)
                        )
                )
            } ?: AllReviewInfoNew(
                    allReviewInfo,
                    SurveyTypes.SummaryInfo(),
                    ReviewListFilterInfo(listOf())
            )
        }
    }

    @Cacheable(cacheNames = [RedisCacheConfig.PRODUCT_REVIEWS_CACHE_KEY],
               key = "#productNo.toString() + '-' + #isIncludeParentProd.toString()",
               unless = "#result.size() == 0")
    fun getCachedProductReviews(productNo: BigInteger, isIncludeParentProd: Boolean = false) = if (isIncludeParentProd) {
        tbReviewRepository.searchByProdNoWithParentProd(productNo,
                                                        Review20SortType.BEST,
                                                        Review20ViewScoreType.TOTAL,
                                                        defaultPage,
                                                        defaultReviewLimit)
    } else {
        tbReviewRepository.searchByProdNo(productNo,
                                          Review20SortType.BEST,
                                          Review20ViewScoreType.TOTAL,
                                          defaultPage,
                                          defaultReviewLimit)
    }

    @Deprecated("사용이 중단될 예정입니다")
    fun getProductReviews(mId: Long,
                          productNo: BigInteger,
                          sortType: Review20SortType,
                          viewScoreType: Review20ViewScoreType,
                          page: Long, limit: Long,
                          userAgentType: String?,
                          isIncludeParentProd: Boolean = false
    ): ProductReviewList<ReviewResponse> =
            getReviewCountByProductNo(productNo, viewScoreType, isIncludeParentProd).let { totalReviewCount ->
                if (totalReviewCount == 0L) {
                    ProductReviewList(
                            pagination = PaginationUtil.createPagination(page,
                                                                         limit,
                                                                         defaultPageCount,
                                                                         totalReviewCount),
                            reportedReviewCount = 0
                    )
                } else {
                    // google UGC 위반 대응
                    val reportedReviews = getReportedReviewsByMId(mId, productNo, userAgentType, viewScoreType, isIncludeParentProd = isIncludeParentProd)

                    getProductReviews(totalReviewCount,
                                      self.getPhotoReviewCountByProductNo(productNo),
                                      mId,
                                      when (isIncludeParentProd) {
                                          true -> tbReviewRepository.searchByProdNoWithParentProd(productNo, sortType, viewScoreType,
                                                                                                  page, limit)

                                          else -> tbReviewRepository.searchByProdNo(productNo, sortType, viewScoreType,
                                                                                    page, limit)
                                      },
                                      page,
                                      limit,
                                      userAgentType,
                                      reportedReviews.first.size)
                }
            }

    fun getProductReviews(mId: Long,
                          productNo: BigInteger,
                          sortType: Review20SortType,
                          viewScoreType: Review20ViewScoreType,
                          surveySearchFilterParams: List<SurveyTypes.SearchFilterParamItem>,
                          page: Long,
                          limit: Long,
                          userAgentType: String?,
                          isIncludeParentProd: Boolean = false
    ): ProductReviewList<ReviewResponseNew> =
            getReviewCountByProductNo(
                    productNo, viewScoreType, surveySearchFilterParams, isIncludeParentProd
            ).let { totalReviewCount ->
                if (totalReviewCount == 0L) {
                    ProductReviewList(
                            pagination = PaginationUtil.createPagination(
                                    page, limit, defaultPageCount, totalReviewCount
                            ),
                            reportedReviewCount = 0
                    )
                } else {
                    // google UGC 위반 대응
                    val reportedReviews = getReportedReviewsByMId(mId,
                                                                  productNo,
                                                                  userAgentType,
                                                                  viewScoreType,
                                                                  surveySearchFilterParams,
                                                                  isIncludeParentProd = isIncludeParentProd)

                    getProductReviews(
                            totalReviewCount,
                            self.getPhotoReviewCountByProductNo(productNo),
                            mId,
                            when (isIncludeParentProd) {
                                true -> tbReviewRepository.searchReviewsWithParentProd(
                                        productNo,
                                        sortType,
                                        viewScoreType,
                                        page,
                                        limit,
                                        surveySearchFilterParams)

                                else -> tbReviewRepository.searchReviews(
                                        productNo,
                                        sortType,
                                        viewScoreType,
                                        page,
                                        limit,
                                        surveySearchFilterParams)
                            },

                            page,
                            limit,
                            userAgentType,
                            surveyService.getCachedSurveyMappedCateCd(productNo),
                            reportedReviews.first.size
                    )
                }
            }

    fun getPhotoReviewsByLastAttachSeq(mId: Long, productNo: BigInteger, lastAttachSeq: BigInteger, limit: Long, isIncludeParentProd: Boolean = false) =
            ProductPhotoReviewList(
                    photoReviewCount = self.getPhotoReviewCountByProductNo(productNo),
                    photoReviewImages = when (isIncludeParentProd) {
                        true  -> tbReviewAttachFileRepository.searchProductImageByLastAttachSeqWithParentProd(mId,
                                                                                                              productNo,
                                                                                                              lastAttachSeq,
                                                                                                              limit)

                        false -> tbReviewAttachFileRepository.searchProductImageByLastAttachSeq(mId,
                                                                                                productNo,
                                                                                                lastAttachSeq,
                                                                                                limit)
                    }.filter {
                        AttachType.IMG.name == it.attachType
                    }.let {
                        reviewImageDtoConverter.convertImageUri(it)
                    }
            )

    fun getPhotoReviewsByOffset(mId: Long,
                                productNo: BigInteger,
                                page: Long,
                                limit: Long,
                                userAgentType: String? = "",
                                isIncludeParentProd: Boolean = false
    ) = if (isExposeReview(isIncludeParentProd, productNo)) {
        val reportedPhotos = getReportedReviewsByMId(mId, productNo, userAgentType, isIncludeParentProd = isIncludeParentProd).second
        val totalPhotoCount = max(self.getPhotoReviewCountByProductNo(productNo) - reportedPhotos.size, 0)
        getPhotoReviewsByOffset(totalPhotoCount, mId, productNo, page, limit, reportedPhotos, isIncludeParentProd)
    } else {
        ProductPhotoReviewList(
                pagination = PaginationUtil.createPagination(page, limit, defaultPageCount, 0L)
        )
    }

    private fun getReportedReviewsByMId(mId: Long,
                                        productNo: BigInteger,
                                        userAgentType: String?,
                                        viewScoreType: Review20ViewScoreType = Review20ViewScoreType.TOTAL,
                                        surveySearchFilterParams: List<SurveyTypes.SearchFilterParamItem> = listOf(),
                                        isIncludeParentProd: Boolean = false
    ) = if ((userAgentType == WmpUserAgentType.APP.name || userAgentType == WmpUserAgentType.MWEB.name) && mId > 0L) {
        val reportedReviews = when (isIncludeParentProd) {
            true -> tbReviewRepository.findByReportMIdAndProductNoWithParentProd(mId,
                                                                                 productNo,
                                                                                 viewScoreType.satisfaction,
                                                                                 surveySearchFilterParams)

            else -> tbReviewRepository.findByReportMIdAndProductNo(mId,
                                                                   productNo,
                                                                   viewScoreType.satisfaction,
                                                                   surveySearchFilterParams)
        }

        val reviews = reportedReviews.map {
            it.reviewSeq
        }.distinct()
        val photos = reportedReviews.map {
            it.attachSeq
        }.filter {
            it > 0.toBigInteger()
        }.distinct()

        Pair(reviews, photos)
    } else Pair(listOf(), listOf())

    private fun getProductReviews(totalReviewCount: Long, totalPhotoCount: Long, mId: Long,
                                  productReviews: List<Review20>,
                                  page: Long, limit: Long,
                                  userAgentType: String?,
                                  reportedReviewCount: Int,
                                  originReviewCount: Long? = null
    ) =
            ProductReviewList(
                    reviewCount = totalReviewCount,
                    photoReviewCount = totalPhotoCount,
                    reviews = productReviews.let {
                        reviewDtoConverter.convertEntityToReviewDto(mId,
                                                                    it,
                                                                    UserAgentUtils.getUserAgentCd(userAgentType))
                    },
                    pagination = PaginationUtil.createPagination(page, limit, defaultPageCount, totalReviewCount),
                    reportedReviewCount = reportedReviewCount,
                    originReviewCount = originReviewCount
            )

    private fun getProductReviews(totalReviewCount: Long,
                                  totalPhotoCount: Long,
                                  mId: Long,
                                  productReviews: List<Review20>,
                                  page: Long,
                                  limit: Long,
                                  userAgentType: String?,
                                  surveyMappedCateCd: Long?,
                                  reportedReviewCount: Int
    ): ProductReviewList<ReviewResponseNew> {
        val surveyAnswerMap = if (productReviews.isNotEmpty() && productReviews[0].isExposeReview) {
            surveyService.getCachedSurveyAnswer(productReviews.map { it.reviewSeq }, surveyMappedCateCd)
        } else mapOf()

        return ProductReviewList(
                reviewCount = totalReviewCount,
                photoReviewCount = totalPhotoCount,
                reviews = reviewDtoConverter.convertEntityToReviewDto(
                        mId, productReviews, UserAgentUtils.getUserAgentCd(userAgentType)
                ).map { item ->
                    ReviewResponseNew(
                            reviewResponse = item,
                            surveyAnswers = surveyAnswerMap[item.reviewSeq] ?: listOf()
                    )
                },
                pagination = PaginationUtil.createPagination(page, limit, defaultPageCount, totalReviewCount),
                reportedReviewCount = reportedReviewCount
        )
    }

    private fun getPhotoReviewsByOffset(totalPhotoCount: Long,
                                        mId: Long,
                                        productNo: BigInteger,
                                        page: Long,
                                        limit: Long,
                                        reportedPhotos: List<BigInteger> = listOf(),
                                        isIncludeParentProd: Boolean = false
    ) =
            if (totalPhotoCount == 0L) {
                ProductPhotoReviewList(
                        pagination = PaginationUtil.createPagination(page, limit, defaultPageCount, totalPhotoCount)
                )
            } else {
                ProductPhotoReviewList(
                        photoReviewCount = totalPhotoCount,
                        photoReviewImages = when (isIncludeParentProd) {
                            true  -> tbReviewAttachFileRepository.searchProductImageByOffsetWithParentProd(mId,
                                                                                                           productNo,
                                                                                                           page,
                                                                                                           limit)

                            false -> tbReviewAttachFileRepository.searchProductImageByOffset(mId,
                                                                                             productNo,
                                                                                             page,
                                                                                             limit)
                        }.filter {
                            AttachType.IMG.name == it.attachType
                        }.filterNot {
                            reportedPhotos.contains(it.attachSeq)
                        }.let {
                            reviewImageDtoConverter.convertImageUri(it)
                        },
                        pagination = PaginationUtil.createPagination(page, limit, defaultPageCount, totalPhotoCount)
                )
            }

    fun getWritableProductOption(isApp: Boolean, mId: Long, orderOptionNo: BigInteger) =
            tbReviewRepository.findByOrderOptNo(orderOptionNo)?.also {
                throw ReviewHaveWrittenReviewException()
            }.let {
                validatorUtil.validateMIdOrThrowException(mId)

                getWritableOrderShippingInfo(mId, orderOptionNo).let { tvosi ->
                    tbViewBasicProdInfoRepository.searchByProdNo(tvosi.prodNo)!!.let { basicProdInfo ->
                        WriteReviewInfo(isApp,
                                        basicProdInfo.isExposeReview,
                                        ProductOption(tvosi,
                                                      WmpImagePathUtils.getImagePath(basicProdInfo.prodNo.toLong(),
                                                                                     env.activeProfiles[0],
                                                                                     ImageType.PRODUCT_MAIN_SMALL))
                        )
                    }
                }
            }

    fun getWritableProductOptionV2(isApp: Boolean, mId: Long, orderOptionNo: BigInteger) =
            getWritableProductOption(isApp, mId, orderOptionNo).apply {
                survey = surveyQuestionService.getSurveyQuestion(productOption.productNo, isApp, isExposeReview)
            }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    fun postReview(mId: Long,
                   userAgentType: String?,
                   orderOptionNo: BigInteger,
                   reviewRequest: ReviewRequest,
                   preTrimmedContent: String = ""
    ): DefaultResponse {
        validatorUtil.validateMIdOrThrowException(mId)

        return getWritableOrderShippingInfo(mId, orderOptionNo).let { tbViewOrderShippingInfo ->
            if (tbViewOrderShippingInfo.orderMId != mId) {
                throw ReviewNotOrderedUserException()
            }

            tbReviewRepository.findByOrderOptNo(orderOptionNo)?.also {
                throw ReviewHaveWrittenReviewException()
            }
            val validRequest =
                    validatorUtil.getValidReviewRequest(mId, tbViewOrderShippingInfo.prodNo, reviewRequest)
            val basicMemberInfo = tbViewBasicMemberInfoRepository.findByMId(mId)
                                  ?: throw ReviewNotFoundUserException()

            saveReview(tbViewOrderShippingInfo,
                       validRequest,
                       mId,
                       basicMemberInfo,
                       userAgentType,
                       validRequest.imageAttachSeqList.size,
                       0
            ).let {
                scoreService.saveCalculateScore(mId, it.reviewSeq!!, preTrimmedContent)
                applicationEventPublisher.publishEvent(EsUpsertEvent(it.reviewSeq!!))
                applicationEventPublisher.publishEvent(ParentProdEvent(it.prodNo))
                DefaultResponse(isSuccess = true)
            }
        }
    }


    fun getAttachCountByType(tbReviewAttachFiles: List<TbReviewAttachFile>, attachType: AttachType): Int {
        var count = 0
        tbReviewAttachFiles.forEach {
            if (it.attachType == attachType.name) {
                count++
            }
        }
        return count
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    fun postReviewSurvey(mId: Long,
                         userAgentType: String?,
                         orderOptionNo: BigInteger,
                         reviewSurveyRequest: ReviewSurveyRequest,
                         preTrimmedContent: String = ""
    ): DefaultResponse {
        validatorUtil.validateMIdOrThrowException(mId)

        return getWritableOrderShippingInfo(mId, orderOptionNo).let { tvosi ->
            if (tvosi.orderMId != mId) {
                throw ReviewNotOrderedUserException()
            }

            tbReviewRepository.findByOrderOptNo(orderOptionNo)?.also {
                throw ReviewHaveWrittenReviewException()
            }
            val validRequest =
                    validatorUtil.getValidReviewRequest(mId, tvosi.prodNo, ReviewRequest(
                            satisfaction = reviewSurveyRequest.satisfaction,
                            content = reviewSurveyRequest.content,
                            imageAttachSeqList = reviewSurveyRequest.imageAttachSeqList
                    ))

            if (!tbViewBasicProdInfoRepository.isExposeReview(tvosi.prodNo)) {
                if (reviewSurveyRequest.surveyAnswers != null && reviewSurveyRequest.surveyAnswers.isNotEmpty())
                    throw ReviewCanNotWritableProductException()
            }

            val validSurveyAnswer =
                    reviewSurveyRequest.surveyAnswers?.run {
                        surveyAnswerService.getValidSurveyAnswer(reviewSurveyRequest.surveyAnswers,
                                                                 tvosi.prodNo)
                    }

            val basicMemberInfo = tbViewBasicMemberInfoRepository.findByMId(mId)
                                  ?: throw ReviewNotFoundUserException()

            saveReview(tvosi,
                       validRequest,
                       mId,
                       basicMemberInfo,
                       userAgentType,
                       validRequest.imageAttachSeqList.size,
                       0
            ).also {
                if (validSurveyAnswer != null) {
                    surveyAnswerService.saveSurveyAnswer(it.reviewSeq!!,
                                                         it.prodNo,
                                                         validSurveyAnswer,
                                                         ReviewChannelUtil.getReviewChannelByOrderType(tvosi.orderType))
                }
            }.let {
                scoreService.saveCalculateScore(mId, it.reviewSeq!!, preTrimmedContent)

                applicationEventPublisher.publishEvent(EsUpsertEvent(it.reviewSeq!!))
                applicationEventPublisher.publishEvent(ParentProdEvent(it.prodNo))
                DefaultResponse(isSuccess = true)
            }
        }
    }

    @Transactional(propagation = Propagation.REQUIRED)
    fun saveReview(
            tbViewOrderShippingInfo: TbViewOrderShippingInfo,
            validRequest: ReviewRequest,
            mId: Long,
            basicMemberInfo: TbViewBasicMemberInfo,
            userAgentType: String?,
            attachCountIMG: Int,
            attachCountVOD: Int
    ): TbReview {
        val reviewChannel = ReviewChannelUtil.getReviewChannelByOrderType(tbViewOrderShippingInfo.orderType)

        return TbReview(
                reviewSeq = null,
                orderNo = tbViewOrderShippingInfo.orderNo,
                prodNo = tbViewOrderShippingInfo.prodNo,
                prodNm = tbViewOrderShippingInfo.prodNm,
                optNo = tbViewOrderShippingInfo.optNo,
                orderOptNo = tbViewOrderShippingInfo.orderOptNo,
                optTitle = tbViewOrderShippingInfo.optTitle(isIncludeTextOption = false).take(900),
                reviewContent = "",
                content = validRequest.content,
                reviewMId = mId,
                reviewUserId = WmpMaskingUtils.maskingUserIdOrEmail(
                        ReviewCryptoUtil.getDecryptUserId(basicMemberInfo)
                ),
                reviewUserName = WmpMaskingUtils.maskingUserName(basicMemberInfo.userName),
                companyId = tbViewOrderShippingInfo.companyId,
                companyName = tbViewOrderShippingInfo.companyName,
                blindYn = YnFlag.Const.N,
                exposureYn = YnFlag.Const.Y,
                reportCount = 0,
                likeCount = 0,
                helpfulCount = 0,
                unhelpfulCount = 0,
                experienceGroupYn = YnFlag.Const.N,
                score = 0F,
                totalSatisfaction = (validRequest.satisfaction!! * 2),
                orderSatisfaction = validRequest.satisfaction,
                shipSatisfaction = validRequest.satisfaction,
                userAgentCd = UserAgentUtils.getUserAgentCd(userAgentType),
                attachCount = attachCountIMG,
                delYn = YnFlag.Const.N,
                serviceCd = ServiceTypeUtils.getServiceCodeFromUserAgent(userAgentType),
                regDate = Date(),
                modifyDate = Date(),
                experienceGroupType = 0,
                reviewChannel = reviewChannel,
                attachVodCount = attachCountVOD
        ).also {
            tbReviewRepository.save(it)
            setCalculatedProdInfo(it.prodNo)
            setCalculatedReviewChannelProdInfo(it.prodNo, reviewChannel)
            applicationEventPublisher.publishEvent(SaveReviewEvent(it))
        }.also {
            validRequest.imageAttachSeqList.forEachIndexed { index, attachSeq ->
                tbReviewAttachFileRepository.save(
                        tbReviewAttachFileRepository.findByAttachSeq(attachSeq)?.apply {
                            reviewSeq = it.reviewSeq!!
                            sortNo = index.toLong() + 1
                        } ?: throw ReviewRegisterFailException()
                )
            }
        }
    }

    fun getWritableOrderShippingInfo(mId: Long, orderOptionNo: BigInteger) =
            tbViewOrderShippingInfoRepository.findByOrderOptNo(orderOptionNo)
                    ?.also {
                        if (it.orderMId != mId) {
                            throw ReviewNotOrderedUserException()
                        }
                        it.unreceivedReplyYn?.also { unreceivedReplyYn ->
                            if (YnFlag.isN(unreceivedReplyYn)) {
                                throw ReviewNotAllowWriteProductException()
                            }
                        }
                        if (!(it.claimInProgressYn == YnFlag.Const.N
                              && it.orderOptQty > it.claimOptQty
                              && it.shippingCode == ShippingCode.COMPLETE)
                        ) {
                            throw ReviewNotAllowWriteProductException()
                        }
                    } ?: throw ReviewNotFoundReviewProductException()

    @Transactional
    fun setCalculatedProdInfo(productNo: BigInteger) {
        val originProdInfo = tbReviewRepository.findSumByProdNo(productNo)
        tbReviewRepository.findSumByProdNoWithParentProd(productNo).let {
            TbReviewProdInfo(
                    prodNo = productNo,
                    totalReviewCount = it.reviewCount.toInt(),
                    photoCount = it.attachFile.toInt(),
                    totalPoint = it.totalSatisfaction.toInt(),
                    shipTotalPoint = it.shipSatisfaction.toInt(),
                    orderTotalPoint = it.orderSatisfaction.toInt(),
                    totalScore = it.totalScore,
                    vodCount = it.attachVodFile.toInt(),

                    // 원본 리뷰 데이터
                    originTotalReviewCount = originProdInfo.reviewCount.toInt(),
                    originOrderTotalPoint = originProdInfo.orderSatisfaction.toInt(),
                    originPhotoCount = originProdInfo.attachFile.toInt(),
                    originVodCount = originProdInfo.attachVodFile.toInt()
            )
        }.apply {
            tbReviewProdInfoRepository.findByProdNo(prodNo)?.also {
                regDate = it.regDate
            }
        }.also {
            tbReviewProdInfoRepository.save(it)
        }
    }

    @Transactional
    fun setCalculatedReviewChannelProdInfo(productNo: BigInteger, reviewChannel: String?): TbReviewChannelProdInfo {
        val reviewChannel = reviewChannel ?: ReviewChannel.Constants.WMP
        return tbReviewRepository.findSumByProdNoAndReviewChannel(productNo, reviewChannel).let {
            TbReviewChannelProdInfo(
                    prodNo = productNo,
                    reviewChannel = reviewChannel,
                    totalReviewCount = it.reviewCount.toInt(),
                    photoCount = it.attachFile.toInt(),
                    totalPoint = it.totalSatisfaction.toInt(),
                    shipTotalPoint = it.shipSatisfaction.toInt(),
                    orderTotalPoint = it.orderSatisfaction.toInt(),
                    totalScore = it.totalScore
            )
        }.apply {
            tbReviewChannelProdInfoRepository.findByProdNoAndReviewChannel(prodNo, reviewChannel)?.also {
                regDate = it.regDate
            }
        }.also {
            tbReviewChannelProdInfoRepository.save(it)
        }
    }

    @Cacheable(cacheNames = [RedisCacheConfig.PRODUCT_BASIC_PROD_INFOS_CACHE_KEY],
               key = "#productNo",
               unless = "#result == null")
    fun getBasicProdInfo(productNo: BigInteger) = tbViewBasicProdInfoRepository.searchByProdNo(productNo)

    // TODO : isIncludeParentProd에 따른 분기 처리 필요
    @Cacheable(cacheNames = [RedisCacheConfig.PRODUCT_SATISFACTIONS_CACHE_KEY], key = "#productNo")
    fun getSatisfaction(productNo: BigInteger) =
            (tbReviewProdInfoRepository.avgSatisfactionByProdNo(productNo) ?: 0F).ceil(1)

    // TODO : isIncludeParentProd에 따른 분기 처리 필요
    @Cacheable(cacheNames = [RedisCacheConfig.PRODUCT_SATISFACTION_RATES_CACHE_KEY], key = "#productNo.toString() + '-' + #isIncludeParentProd.toString()")
    fun getSatisfactionRate(productNo: BigInteger, isIncludeParentProd: Boolean = false) =
            SatisfactionRate(
                    satisfaction = (tbReviewProdInfoRepository.avgSatisfactionByProdNo(productNo) ?: 0F).ceil(1),
                    rateItems = ProductUtil.convertSatisfactionRate(
                            when(isIncludeParentProd){
                                true -> tbReviewRepository.avgSatisfactionPercentageByProdNoWithParentProd(productNo)
                                else -> tbReviewRepository.avgSatisfactionPercentageByProdNo(productNo)
                            }
                    )
            )

    @Deprecated(message = DeprecatingMessage.LEGACY)
    fun getLegacyReviewCount(productNo: BigInteger) =
            tbReviewProdInfoInheritRepository.findByProdNo(productNo)?.totalReviewCount?.toLong() ?: 0

    // TODO : isIncludeParentProd에 따른 분기 처리 필요
    @Cacheable(cacheNames = [RedisCacheConfig.PRODUCT_REVIEW_COUNTS_CACHE_KEY], key = "#productNo")
    fun getTotalReviewCountByProductNo(productNo: BigInteger) =
            tbReviewProdInfoRepository.findReviewCountByProdNo(productNo) ?: 0L

    @Cacheable(cacheNames = [RedisCacheConfig.PRODUCT_ORIGIN_REVIEW_COUNTS_CACHE_KEY], key = "#productNo")
    fun getOriginTotalReviewCountByProductNo(productNo: BigInteger) =
            tbReviewProdInfoRepository.findOriginTotalReviewCountByProdNo(productNo) ?: 0L

    fun getReviewCountByProductNo(productNo: BigInteger, viewScoreType: Review20ViewScoreType, isIncludeParentProd: Boolean = false) =
            if (viewScoreType == Review20ViewScoreType.TOTAL) {
                self.getTotalReviewCountByProductNo(productNo)
            } else {
                if (isIncludeParentProd) {
                    tbReviewRepository.countExposingReviewByProdNoWithParentProd(productNo, viewScoreType.satisfaction)
                } else {
                    tbReviewRepository.countExposingReviewByProdNo(productNo, viewScoreType.satisfaction)
                }
            }

    fun getReviewCountByProductNo(productNo: BigInteger,
                                  viewScoreType: Review20ViewScoreType,
                                  surveySearchFilterParams: List<SurveyTypes.SearchFilterParamItem>,
                                  isIncludeParentProd: Boolean = false
    ) =
            if (viewScoreType == Review20ViewScoreType.TOTAL && surveySearchFilterParams.isEmpty()) {
                self.getTotalReviewCountByProductNo(productNo)
            } else {
                if (isIncludeParentProd) {
                    tbReviewRepository.countExposingReviewByProdNoWithParentProd(productNo,
                                                                                 viewScoreType.satisfaction,
                                                                                 surveySearchFilterParams)
                } else {

                    tbReviewRepository.countExposingReviewByProdNo(productNo,
                                                                   viewScoreType.satisfaction,
                                                                   surveySearchFilterParams)
                }
            }


    // TODO : isIncludeParentProd에 따른 분기 처리 필요
    @Cacheable(cacheNames = [RedisCacheConfig.PRODUCT_PHOTO_REVIEW_COUNTS_CACHE_KEY], key = "#productNo")
    fun getPhotoReviewCountByProductNo(productNo: BigInteger) =
            tbReviewProdInfoRepository.findPhotoCountByProdNo(productNo) ?: 0L

    private fun isExposeReview(isIncludeParentProd: Boolean = false, prodNo: BigInteger) = if (isIncludeParentProd) {
        tbViewBasicProdInfoRepository.isExposeReviewWithParentProd(prodNo)
    } else {
        tbViewBasicProdInfoRepository.isExposeReview(prodNo)
    }
}
