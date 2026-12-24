package com.wemakeprice.review.api.product.v3

import com.wemakeprice.green.util.WmpImagePathUtils
import com.wemakeprice.green.util.WmpMaskingUtils
import com.wemakeprice.green.util.config.ImageType
import com.wemakeprice.review.api.catalog.v3.CatalogSnsService
import com.wemakeprice.review.api.product.dto.ProductOption
import com.wemakeprice.review.api.product.dto.SatisfactionRate
import com.wemakeprice.review.api.product.v3.dto.AllReviewSnsInfo
import com.wemakeprice.review.api.product.v3.dto.MainReviewInfoSns
import com.wemakeprice.review.api.product.v3.dto.WriteReviewInfoSns
import com.wemakeprice.review.api.review.dto.ReviewRequest
import com.wemakeprice.review.api.review.v3.dto.ProductReviewSnsList
import com.wemakeprice.review.api.review.v3.dto.ReviewResponseSns
import com.wemakeprice.review.api.user.v3.UserSnsService
import com.wemakeprice.review.api.util.ServiceTypeUtils
import com.wemakeprice.review.api.util.UserAgentUtils
import com.wemakeprice.review.common.ReviewDtoConverter
import com.wemakeprice.review.common.constants.CatalogExposureUnitType
import com.wemakeprice.review.common.constants.ShippingCode
import com.wemakeprice.review.common.dto.DefaultResponse
import com.wemakeprice.review.common.dto.esEvent.EsUpsertEvent
import com.wemakeprice.review.common.dto.messageEvent.NewFeedEvent
import com.wemakeprice.review.common.dto.parentProd.ParentProdEvent
import com.wemakeprice.review.common.enums.ReviewSnsSortType
import com.wemakeprice.review.config.RedisCacheConfig
import com.wemakeprice.review.config.db.WmpReviewDbConfiguration
import com.wemakeprice.review.core.exception.*
import com.wemakeprice.review.core.exception.v3.ReviewNotRightRangeParameterException

import com.wemakeprice.review.dao.wmp_review.entity.*
import com.wemakeprice.review.dao.wmp_review.entity.custom.ReviewSns
import com.wemakeprice.review.dao.wmp_review.repository.*
import com.wemakeprice.review.enums.AttachType
import com.wemakeprice.review.enums.ReviewChannel
import com.wemakeprice.review.enums.UpperYnFlag
import com.wemakeprice.review.enums.YnFlag
import com.wemakeprice.review.event.SaveReviewEvent
import com.wemakeprice.review.lib.*
import com.wemakeprice.review.lib.score.ScoreService
import org.slf4j.LoggerFactory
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

@Transactional(transactionManager = WmpReviewDbConfiguration.TRANSACTION_MANAGER,
               propagation = Propagation.REQUIRED,
               readOnly = true)
@Service
@CacheConfig(cacheManager = "redisCacheManager")
class ProductSnsService(
        private val env: Environment,
        private val applicationContext: ApplicationContext,
        private val tbReviewRepository: TbReviewRepository,
        private val tbReviewAttachFileRepository: TbReviewAttachFileRepository,
        private val tbViewBasicProdInfoRepository: TbViewBasicProdInfoRepository,
        private val tbViewBasicMemberInfoRepository: TbViewBasicMemberInfoRepository,
        private val tbReviewProdInfoRepository: TbReviewProdInfoRepository,
        private val tbReviewChannelProdInfoRepository: TbReviewChannelProdInfoRepository,
        private val tbViewOrderShippingInfoRepository: TbViewOrderShippingInfoRepository,
        private val wsinCtlgBuycdtSetProdMappingRepository: WsinCtlgBuycdtSetProdMappingRepository,
        private val catalogSnsService: CatalogSnsService,
        private val scoreService: ScoreService,
        private val validatorUtil: ValidatorUtil,
        private val userSnsService: UserSnsService,
        private val reviewDtoConverter: ReviewDtoConverter,
        private val applicationEventPublisher: ApplicationEventPublisher
) {
    private val bestReviewSnsLimitCount = 5L
    private val defaultPage = 1L
    private val defaultPageCount = 10L
    private val defaultReviewLimit = 10L

    private lateinit var self: ProductSnsService

    companion object {
        private val log = LoggerFactory.getLogger(ProductSnsService::class.java)
    }

    @PostConstruct
    fun init() {
        self = applicationContext.getBean(ProductSnsService::class.java)
    }

    fun getBestReviewsSns(mId: Long, productNo: BigInteger, userAgentType: String?, isIncludeParentProd: Boolean = false) =
            self.getCatalogId(productNo)?.let {
                when (it) {
                    -1L  -> getBestReviewsSnsProduct(mId, productNo, userAgentType, isIncludeParentProd)
                    else -> catalogSnsService.getBestReviewsSns(mId, it, userAgentType, isIncludeParentProd)
                }
            }

    fun getBestReviewsSnsProduct(mId: Long, productNo: BigInteger, userAgentType: String?, isIncludeParentProd: Boolean = false) =
            self.getTotalReviewCountByProductNo(productNo).let { totalReviewCount ->
                if (totalReviewCount == 0L) {
                    MainReviewInfoSns(isExposeReview = true)
                } else {
                    MainReviewInfoSns(
                            isExposeReview = isExposeReview(isIncludeParentProd, productNo),
                            satisfactionRate = self.getSatisfaction(productNo),
                            reviewList = getProductReviewsSns(totalReviewCount,
                                                              mId,
                                                              self.getCachedBestReviewsSns(productNo, isIncludeParentProd),
                                                              defaultPage,
                                                              bestReviewSnsLimitCount,
                                                              userAgentType,
                                                              originTotalReviewCount = self.getOriginTotalReviewCountByProductNo(productNo))
                    )
                }
            }

    @Cacheable(cacheNames = [RedisCacheConfig.PRODUCT_BEST_REVIEWS_SNS_CACHE_KEY],
               key = "#productNo.toString() + '-' + #isIncludeParentProd.toString()",
               unless = "#result.size() == 0")
    fun getCachedBestReviewsSns(productNo: BigInteger, isIncludeParentProd: Boolean = false) = if (isIncludeParentProd) {
        tbReviewRepository.searchByProdNoSnsWithParentProd(productNo,
                                                           ReviewSnsSortType.BEST,
                                                           defaultPage,
                                                           bestReviewSnsLimitCount)
    } else {
        tbReviewRepository.searchByProdNoSns(productNo,
                                             ReviewSnsSortType.BEST,
                                             defaultPage,
                                             bestReviewSnsLimitCount)
    }

    fun getAllReviewsSns(mId: Long,
                         productNo: BigInteger,
                         isIncludeCatalog: Boolean,
                         limit: Long,
                         userAgentType: String?,
                         isIncludeParentProd: Boolean = false
    ): AllReviewSnsInfo<ReviewResponseSns> {
        return when (isIncludeCatalog) {
            false -> getAllReviewsSns(mId, productNo, limit, userAgentType, isIncludeParentProd = isIncludeParentProd)
            true  ->
                self.getCatalogId(productNo).let { catalogId ->
                    when (catalogId) {
                        -1L  -> getAllReviewsSns(mId, productNo, limit, userAgentType, isIncludeParentProd = isIncludeParentProd)
                        else -> catalogSnsService.getAllReviewsSns(mId, catalogId, limit, userAgentType, isIncludeParentProd).apply {
                            this.catalogId = catalogId
                        }
                    }
                }
        }
    }

    fun getAllReviewsSns(mId: Long,
                         productNo: BigInteger,
                         limit: Long,
                         userAgentType: String?,
                         isIncludeCatalog: Boolean = false,
                         isIncludeParentProd: Boolean = false
    ): AllReviewSnsInfo<ReviewResponseSns> {
        if (defaultReviewLimit > limit) throw ReviewNotRightRangeParameterException()
        return AllReviewSnsInfo<ReviewResponseSns>().apply {
            val totalReviewCount = getReviewSnsCountByProductNo(productNo, false, isIncludeParentProd)
            this.legacyReviewCount = 0
            // 리뷰 count 없으면 빈값 리턴
            this.isExposeReview = isExposeReview(isIncludeParentProd, productNo)
            this.isExposeLegacyReview = false
            if (totalReviewCount == 0L) {
                return this
            }

            val bestPlusRecentReviews = self.bestPlusRecentReviews(productNo, limit, isIncludeParentProd)

            // 실제 리뷰 활동 정보들을 채움
            this.satisfactionRate = self.getSatisfactionRate(productNo, isIncludeParentProd)
            this.reviewList = getProductReviewsSns(totalReviewCount,
                                                   mId,
                                                   bestPlusRecentReviews,
                                                   defaultPage,
                                                   limit,
                                                   userAgentType)
        }
    }

    @Cacheable(cacheNames = [RedisCacheConfig.PRODUCT_REVIEWS_SNS_CACHE_KEY],
               key = "#productNo.toString() + #isIncludeParentProd",
               condition = "#limit == 10",
               unless = "#result.size() == 0")
    fun bestPlusRecentReviews(productNo: BigInteger, limit: Long, isIncludeParentProd: Boolean = false): List<ReviewSns> {
        val best = self.getCachedBestReviewsSns(productNo, isIncludeParentProd)
        val recent = when (isIncludeParentProd) {
            true -> tbReviewRepository.searchByProdNoSnsWithParentProd(productNo,
                                                                       ReviewSnsSortType.RECENTLY,
                                                                       defaultPage,
                                                                       limit,
                                                                       best.map { it.reviewSeq })

            else -> tbReviewRepository.searchByProdNoSns(productNo,
                                                         ReviewSnsSortType.RECENTLY,
                                                         defaultPage,
                                                         limit,
                                                         best.map { it.reviewSeq })
        }

        return expressToBest(best) + recent.take((limit - best.size).toInt())
    }


    fun expressToBest(bestReviews: List<ReviewSns>): List<ReviewSns> {
        return bestReviews.onEach {
            it.isBest = true
        }
    }

    fun getProductReviewsSns(mId: Long,
                             productNo: BigInteger,
                             sortType: ReviewSnsSortType,
                             photoReviewOnly: Boolean,
                             page: Long,
                             limit: Long,
                             userAgentType: String?,
                             bestReviewSeqs: List<BigInteger>? = null,
                             isIncludeParentProd: Boolean = false
    ): ProductReviewSnsList<ReviewResponseSns> {
        if (defaultReviewLimit > limit) throw ReviewNotRightRangeParameterException()
        return getReviewSnsCountByProductNo(productNo, photoReviewOnly, isIncludeParentProd).let { totalReviewCount ->
            if (totalReviewCount == 0L) {
                ProductReviewSnsList(
                        pagination = PaginationUtil.createPagination(
                                page, limit, defaultPageCount, totalReviewCount
                        )
                )
            } else {
                val productReviews = if (ReviewSnsSortType.BEST_PLUS_RECENTLY == sortType) {
                    // 1페이지 : best + recent
                    // 이후 : bestReviewSeqs 제외, 페이징 offset 수정

                    if (defaultPage == page) {
                        self.bestPlusRecentReviews(productNo, limit, isIncludeParentProd)
                    } else {
                        if (isIncludeParentProd) {
                            tbReviewRepository.searchReviewsSnsWithParentProd(
                                    productNo,
                                    sortType,
                                    false, // BEST_PLUS_RECENTLY 시 photoReviewOnly 무시됨.
                                    page,
                                    limit,
                                    bestReviewSeqs
                            )
                        } else {
                            tbReviewRepository.searchReviewsSns(
                                    productNo,
                                    sortType,
                                    false, // BEST_PLUS_RECENTLY 시 photoReviewOnly 무시됨.
                                    page,
                                    limit,
                                    bestReviewSeqs
                            )
                        }
                    }
                } else {
                    if (isIncludeParentProd) {
                        tbReviewRepository.searchReviewsSnsWithParentProd(
                                productNo,
                                sortType,
                                photoReviewOnly,
                                page,
                                limit
                        )
                    } else {
                        tbReviewRepository.searchReviewsSns(
                                productNo,
                                sortType,
                                photoReviewOnly,
                                page,
                                limit
                        )
                    }
                }

                getProductReviewsSns(
                        totalReviewCount,
                        mId,
                        productReviews,
                        page,
                        limit,
                        userAgentType
                )
            }
        }
    }

    @Cacheable(cacheNames = [RedisCacheConfig.PRODUCT_CATALOG_IDS_CACHE_KEY],
               key = "#productNo")
    fun getCatalogId(productNo: BigInteger): Long =
            wsinCtlgBuycdtSetProdMappingRepository.findByProdNoAndUseYnAndExposureUnitTypeNot(
                    prodNo = productNo,
                    useYn = UpperYnFlag.Const.Y,
                    exposureUnitType = CatalogExposureUnitType.PRODUCT
            )?.ctlgSeq ?: -1L

    private fun getProductReviewsSns(totalReviewCount: Long,
                                     mId: Long,
                                     productReviews: List<ReviewSns>,
                                     page: Long,
                                     limit: Long,
                                     userAgentType: String?,
                                     originTotalReviewCount : Long? = null
    ) =
            ProductReviewSnsList(
                    reviewCount = totalReviewCount,
                    reviews = productReviews.let {
                        reviewDtoConverter.convertEntityToReviewDtoSns(mId,
                                                                       it,
                                                                       UserAgentUtils.getUserAgentCd(userAgentType))
                    },
                    pagination = PaginationUtil.createPagination(page, limit, defaultPageCount, totalReviewCount),
                    originReviewCount = originTotalReviewCount
            )

    fun getWritableProductOptionSns(isApp: Boolean, mId: Long, orderOptionNo: BigInteger) =
            tbReviewRepository.findByOrderOptNo(orderOptionNo)?.also {
                throw ReviewHaveWrittenReviewException()
            }.let {
                validatorUtil.validateMIdOrThrowException(mId)

                self.getWritableOrderShippingInfo(mId, orderOptionNo).let { tvosi ->
                    tbViewBasicProdInfoRepository.searchByProdNoSns(tvosi.prodNo)!!.let { basicProdInfo ->
                        WriteReviewInfoSns(isApp,
                                           basicProdInfo.isExposeReview,
                                           ProductOption(
                                                   tvosi,
                                                   WmpImagePathUtils.getImagePath(
                                                           basicProdInfo.prodNo.toLong(),
                                                           env.activeProfiles[0],
                                                           ImageType.PRODUCT_MAIN_SMALL)),
                                           userSnsService.getUserSimpleSns(mId)
                        )
                    }
                }
            }

    @Transactional
    fun postReviewSns(mId: Long,
                      userAgentType: String?,
                      orderOptionNo: BigInteger,
                      reviewRequest: ReviewRequest,
                      preTrimmedContent: String = ""
    ): DefaultResponse {
        validatorUtil.validateMIdOrThrowException(mId)

        return self.getWritableOrderShippingInfo(mId, orderOptionNo).let { tbViewOrderShippingInfo ->
            if (tbViewOrderShippingInfo.orderMId != mId) {
                throw ReviewNotOrderedUserException()
            }

            tbReviewRepository.findByOrderOptNo(orderOptionNo)?.also {
                throw ReviewHaveWrittenReviewException()
            }

            val tbReviewAttachFiles = if (reviewRequest.imageAttachSeqList.isNotEmpty()) {
                tbReviewAttachFileRepository.findInAttachFileByMId(mId, reviewRequest.imageAttachSeqList)
            } else {
                listOf()
            }

            val validRequest =
                    validatorUtil.getValidReviewRequestSns(mId,
                                                           tbViewOrderShippingInfo.prodNo,
                                                           reviewRequest,
                                                           tbReviewAttachFiles)
            val basicMemberInfo = tbViewBasicMemberInfoRepository.findByMId(mId)
                                  ?: throw ReviewNotFoundUserException()

            saveReview(tbViewOrderShippingInfo,
                       validRequest,
                       mId,
                       basicMemberInfo,
                       userAgentType,
                       getAttachCountByType(tbReviewAttachFiles, AttachType.IMG),
                       getAttachCountByType(tbReviewAttachFiles, AttachType.VOD)
            ).let {
                scoreService.saveCalculateScore(mId, it.reviewSeq!!, preTrimmedContent)
                applicationEventPublisher.publishEvent(NewFeedEvent(it.reviewSeq!!, it.prodNm, mId))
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

    @Cacheable(cacheNames = [RedisCacheConfig.PRODUCT_BASIC_PROD_INFOS_SNS_CACHE_KEY],
               key = "#productNo",
               unless = "#result == null")
    fun getBasicProdInfoSns(productNo: BigInteger) = tbViewBasicProdInfoRepository.searchByProdNoSns(productNo)


    fun getReviewSnsCountByProductNo(productNo: BigInteger, photoReviewOnly: Boolean, isIncludeParentProd: Boolean = false) = if (isIncludeParentProd) {
        tbReviewRepository.countExposingReviewByProdNoSnsWithParentProd(productNo, photoReviewOnly)
    } else {
        tbReviewRepository.countExposingReviewByProdNoSns(productNo, photoReviewOnly)
    }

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
    fun setCalculatedProdInfoSimple(productNo: BigInteger) {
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

    fun getAttachCountByType(tbReviewAttachFiles: List<TbReviewAttachFile>, attachType: AttachType): Int {
        var count = 0
        tbReviewAttachFiles.forEach {
            if (it.attachType == attachType.name) {
                count++
            }
        }
        return count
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

    // TODO : isIncludeParentProd에 따른 분기 처리 필요
    @Cacheable(cacheNames = [RedisCacheConfig.PRODUCT_REVIEW_COUNTS_CACHE_KEY], key = "#productNo")
    fun getTotalReviewCountByProductNo(productNo: BigInteger) =
            tbReviewProdInfoRepository.findReviewCountByProdNo(productNo) ?: 0L

    @Cacheable(cacheNames = [RedisCacheConfig.PRODUCT_ORIGIN_REVIEW_COUNTS_CACHE_KEY], key = "#productNo")
    fun getOriginTotalReviewCountByProductNo(productNo: BigInteger) =
            tbReviewProdInfoRepository.findOriginTotalReviewCountByProdNo(productNo) ?: 0L


    // TODO : isIncludeParentProd에 따른 분기 처리 필요
    @Cacheable(cacheNames = [RedisCacheConfig.PRODUCT_SATISFACTIONS_CACHE_KEY], key = "#productNo")
    fun getSatisfaction(productNo: BigInteger, isIncludeParentProd: Boolean = false) =
            (tbReviewProdInfoRepository.avgSatisfactionByProdNo(productNo) ?: 0F).ceil(1)

    @Cacheable(cacheNames = [RedisCacheConfig.PRODUCT_SATISFACTION_RATES_CACHE_KEY], key = "#productNo.toString() + '-' + #isIncludeParentProd.toString()")
    fun getSatisfactionRate(productNo: BigInteger, isIncludeParentProd: Boolean = false) =
            SatisfactionRate(
                    satisfaction = (tbReviewProdInfoRepository.avgSatisfactionByProdNo(productNo) ?: 0F).ceil(1),
                    rateItems = ProductUtil.convertSatisfactionRate(
                            when (isIncludeParentProd) {
                                true -> tbReviewRepository.avgSatisfactionPercentageByProdNoWithParentProd(productNo)
                                else -> tbReviewRepository.avgSatisfactionPercentageByProdNo(productNo)
                            }
                    )
            )

    private fun isExposeReview(isIncludeParentProd: Boolean = false, prodNo: BigInteger) = if (isIncludeParentProd) {
        tbViewBasicProdInfoRepository.isExposeReviewWithParentProd(prodNo)
    } else {
        tbViewBasicProdInfoRepository.isExposeReview(prodNo)
    }
}