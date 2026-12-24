package com.wemakeprice.review.api.deal

import com.wemakeprice.review.api.product.dto.AllReviewInfo
import com.wemakeprice.review.api.product.dto.MainReviewInfo
import com.wemakeprice.review.api.product.dto.ProductPhotoReviewList
import com.wemakeprice.review.api.product.dto.SatisfactionRate
import com.wemakeprice.review.api.review.dto.ProductReviewList
import com.wemakeprice.review.api.review.dto.ReviewResponse
import com.wemakeprice.review.api.util.UserAgentUtils
import com.wemakeprice.review.common.ReviewDtoConverter
import com.wemakeprice.review.common.ReviewImageDtoConverter
import com.wemakeprice.review.common.constants.DeprecatingMessage
import com.wemakeprice.review.common.enums.Review20SortType
import com.wemakeprice.review.common.enums.Review20ViewScoreType
import com.wemakeprice.review.common.enums.WmpUserAgentType
import com.wemakeprice.review.config.RedisCacheConfig
import com.wemakeprice.review.config.db.WmpReviewDbConfiguration
import com.wemakeprice.review.dao.wmp_review.entity.custom.Review20
import com.wemakeprice.review.dao.wmp_review.repository.*
import com.wemakeprice.review.enums.AttachType
import com.wemakeprice.review.lib.PaginationUtil
import com.wemakeprice.review.lib.ProductUtil
import com.wemakeprice.review.lib.ceil
import org.springframework.cache.annotation.CacheConfig
import org.springframework.cache.annotation.Cacheable
import org.springframework.context.ApplicationContext
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Propagation
import org.springframework.transaction.annotation.Transactional
import java.math.BigInteger
import javax.annotation.PostConstruct
import kotlin.math.max

@Transactional(transactionManager = WmpReviewDbConfiguration.TRANSACTION_MANAGER,
               propagation = Propagation.REQUIRES_NEW,
               readOnly = true)
@Service
@CacheConfig(cacheManager = "redisCacheManager")
class DealService(
        private val applicationContext: ApplicationContext,
        private val tbReviewRepository: TbReviewRepository,
        private val tbReviewAttachFileRepository: TbReviewAttachFileRepository,
        private val tbReviewProdInfoRepository: TbReviewProdInfoRepository,
        private val tbReviewProdInfoInheritRepository: TbReviewProdInfoInheritRepository,
        private val tbReviewReportRepository: TbReviewReportRepository,
        private val reviewDtoConverter: ReviewDtoConverter,
        private val reviewImageDtoConverter: ReviewImageDtoConverter
) {
    private val bestReviewLimitCount = 3L
    private val defaultPage = 1L
    private val defaultPageCount = 10L
    private val defaultReviewLimit = 10L
    private val defaultPhotoReviewLimit = 20L

    private lateinit var self: DealService

    @PostConstruct
    fun init() {
        self = applicationContext.getBean(DealService::class.java)
    }

    fun getBestReviews(mId: Long, dealNo: BigInteger, userAgentType: String?, isIncludeParentProd: Boolean = false)
        = self.getTotalReviewCountByDealNo(dealNo).let { totalReviewCount ->
            if (totalReviewCount == 0L) {
                MainReviewInfo(isExposeReview = true)
            } else {
                // google UGC 위반 대응
                val reportedReviews = getReportedReviewsByMId(mId, userAgentType, dealNo, 0, isIncludeParentProd)

                MainReviewInfo(
                        isExposeReview = true,
                        satisfactionRate = self.getSatisfaction(dealNo),
                        reviewList = getDealReviews(
                                totalReviewCount,
                                self.getPhotoCountByDealNo(dealNo),
                                mId,
                                self.getCachedBestReviews(dealNo, isIncludeParentProd),
                                defaultPage,
                                bestReviewLimitCount,
                                userAgentType,
                                reportedReviews.first.size,
                                originTotalReviewCount = self.getOriginTotalReviewCountByDealNo(dealNo))
                )
            }
    }

    @Cacheable(cacheNames = [RedisCacheConfig.DEAL_BEST_REVIEWS_CACHE_KEY],
               key = "#dealNo + #isIncludeParentProd.toString()",
               unless = "#result.size() == 0")
    fun getCachedBestReviews(dealNo: BigInteger, isIncludeParentProd: Boolean = false): List<Review20> {
        if (isIncludeParentProd) {
            return tbReviewRepository.searchByDealNoWithParentProd(dealNo,
                                                                   Review20SortType.BEST,
                                                                   Review20ViewScoreType.TOTAL,
                                                                   defaultPage,
                                                                   bestReviewLimitCount)
        }

        return tbReviewRepository.searchByDealNo(dealNo,
                                                 Review20SortType.BEST,
                                                 Review20ViewScoreType.TOTAL,
                                                 defaultPage,
                                                 bestReviewLimitCount)
    }

    fun getAllReviews(mId: Long, dealNo: BigInteger, limit: Long, userAgentType: String?, isIncludeParentProd: Boolean = false) =
            AllReviewInfo<ReviewResponse>().apply {
                this.isExposeReview = true
                this.legacyReviewCount = 0

                val totalReviewCount = self.getTotalReviewCountByDealNo(dealNo)
                if (totalReviewCount == 0L) {
                    return@apply
                }

                // google UGC 위반 대응
                val reportedReviews = getReportedReviewsByMId(mId, userAgentType, dealNo, 0, isIncludeParentProd)
                val reportedPhotos = reportedReviews.second
                val totalPhotoCount = max(self.getPhotoCountByDealNo(dealNo) - reportedPhotos.size, 0)

                val dealReviews = when (limit) {
                    bestReviewLimitCount ->
                        self.getCachedBestReviews(dealNo, isIncludeParentProd)

                    defaultReviewLimit   ->
                        self.getCachedDealReviews(dealNo, isIncludeParentProd)

                    else                 ->
                        when (isIncludeParentProd) {
                            true ->
                                tbReviewRepository.searchByDealNoWithParentProd(dealNo,
                                                                                Review20SortType.BEST,
                                                                                Review20ViewScoreType.TOTAL,
                                                                                defaultPage,
                                                                                limit)

                            else ->
                                tbReviewRepository.searchByDealNo(dealNo,
                                                                  Review20SortType.BEST,
                                                                  Review20ViewScoreType.TOTAL,
                                                                  defaultPage,
                                                                  limit)
                        }
                }

                this.satisfactionRate = self.getSatisfactionRate(dealNo, isIncludeParentProd)
                this.reviewList =
                        getDealReviews(totalReviewCount,
                                       totalPhotoCount,
                                       mId,
                                       dealReviews,
                                       defaultPage,
                                       limit,
                                       userAgentType,
                                       reportedReviews.first.size)
                this.photoReviewList =
                        getPhotoReviews(totalPhotoCount,
                                        mId,
                                        dealNo,
                                        defaultPage,
                                        defaultPhotoReviewLimit,
                                        reportedPhotos,
                                        isIncludeParentProd)
            }

    @Cacheable(cacheNames = [RedisCacheConfig.DEAL_REVIEWS_CACHE_KEY], key = "#dealNo.toString() + '-' + #isIncludeParentProd.toString()", unless = "#result.size() == 0")
    fun getCachedDealReviews(dealNo: BigInteger, isIncludeParentProd: Boolean = false): List<Review20> {
        if (isIncludeParentProd) {
            return tbReviewRepository.searchByDealNoWithParentProd(dealNo,
                                                                   Review20SortType.BEST,
                                                                   Review20ViewScoreType.TOTAL,
                                                                   defaultPage,
                                                                   defaultReviewLimit)
        }

        return tbReviewRepository.searchByDealNo(dealNo,
                                                 Review20SortType.BEST,
                                                 Review20ViewScoreType.TOTAL,
                                                 defaultPage,
                                                 defaultReviewLimit)
    }

    fun getDealReviews(mId: Long, dealNo: BigInteger,
                       sortType: Review20SortType, viewScoreType: Review20ViewScoreType,
                       page: Long, limit: Long,
                       userAgentType: String?,
                       isIncludeParentProd: Boolean = false
    ): ProductReviewList<ReviewResponse> =
            getReviewCountByDealNo(dealNo, viewScoreType, isIncludeParentProd).let { totalReviewCount ->
                if (totalReviewCount == 0L) {
                    ProductReviewList(
                            pagination = PaginationUtil.createPagination(page,
                                                                         limit,
                                                                         defaultPageCount,
                                                                         totalReviewCount)
                    )
                } else {
                    // google UGC 위반 대응
                    val reportedReviews =
                            getReportedReviewsByMId(mId, userAgentType, dealNo, viewScoreType.satisfaction, isIncludeParentProd)

                    getDealReviews(totalReviewCount,
                                   self.getPhotoCountByDealNo(dealNo),
                                   mId,
                                   when (isIncludeParentProd) {
                                       true -> tbReviewRepository.searchByDealNoWithParentProd(dealNo, sortType, viewScoreType, page, limit)
                                       else ->
                                           tbReviewRepository.searchByDealNo(dealNo, sortType, viewScoreType, page, limit)
                                   },
                                   page,
                                   limit,
                                   userAgentType,
                                   reportedReviews.first.size)
                }
            }

    fun getPhotoReviews(mId: Long,
                        dealNo: BigInteger,
                        page: Long,
                        limit: Long,
                        userAgentType: String? = "",
                        isIncludeParentProd: Boolean = false
    ): ProductPhotoReviewList {
        val reportedPhotos = getReportedReviewsByMId(mId, userAgentType, dealNo, 0, isIncludeParentProd).second
        val totalPhotoCount = max(self.getPhotoCountByDealNo(dealNo) - reportedPhotos.size, 0)
        return getPhotoReviews(totalPhotoCount, mId, dealNo, page, limit, reportedPhotos, isIncludeParentProd)
    }

    private fun getReportedReviewsByMId(mId: Long,
                                        userAgentType: String?,
                                        dealNo: BigInteger,
                                        satisfaction: Int,   // 0 이면 전체
                                        isIncludeParentProd: Boolean = false
    ) = if ((userAgentType == WmpUserAgentType.APP.name || userAgentType == WmpUserAgentType.MWEB.name) && mId > 0L) {
        val reportedReviews = when (isIncludeParentProd) {
            true ->
                tbReviewReportRepository.findByReportMIdAndDealNoAndSatisfactionWithParentProd(mId, dealNo, satisfaction)

            else ->
                tbReviewReportRepository.findByReportMIdAndDealNoAndSatisfaction(mId, dealNo, satisfaction)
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


    private fun getDealReviews(totalReviewCount: Long, totalPhotoCount: Long,
                               mId: Long, dealReviews: List<Review20>, page: Long, limit: Long,
                               userAgentType: String?,
                               reportedReviewCount: Int,
                               originTotalReviewCount : Long? = null
    ) =
            ProductReviewList(
                    reviewCount = totalReviewCount,
                    photoReviewCount = totalPhotoCount,
                    reportedReviewCount = reportedReviewCount,
                    reviews = dealReviews.let {
                        reviewDtoConverter.convertEntityToReviewDto(mId,
                                                                    it,
                                                                    UserAgentUtils.getUserAgentCd(userAgentType))
                    },
                    pagination = PaginationUtil.createPagination(page, limit, defaultPageCount, totalReviewCount),
                    originReviewCount = originTotalReviewCount
            )

    private fun getPhotoReviews(totalPhotoCount: Long,
                                mId: Long,
                                dealNo: BigInteger,
                                page: Long,
                                limit: Long,
                                reportedPhotos: List<BigInteger>,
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
                            true -> tbReviewAttachFileRepository.searchProductImageByDealNoWithParentProd(mId,
                                                                                                          dealNo,
                                                                                                          page,
                                                                                                          limit)

                            else -> tbReviewAttachFileRepository.searchProductImageByDealNo(mId,
                                                                                            dealNo,
                                                                                            page,
                                                                                            limit)
                        }

                                .filter {
                                    AttachType.IMG.name == it.attachType
                                }.filterNot {
                                    reportedPhotos.contains(it.attachSeq)
                                }.let {
                                    reviewImageDtoConverter.convertImageUri(it)
                                },
                        pagination = PaginationUtil.createPagination(page, limit, defaultPageCount, totalPhotoCount)
                )
            }

    @Cacheable(cacheNames = [RedisCacheConfig.DEAL_SATISFACTIONS_CACHE_KEY], key = "#dealNo")
    fun getSatisfaction(dealNo: BigInteger) = tbReviewProdInfoRepository.avgOriginSatisfactionByDealNoWithParentProd(dealNo).ceil(1)

    @Cacheable(cacheNames = [RedisCacheConfig.DEAL_SATISFACTION_RATES_CACHE_KEY], key = "#dealNo.toString() + '-' + #isIncludeParentProd.toString()")
    fun getSatisfactionRate(dealNo: BigInteger, isIncludeParentProd: Boolean = false) =
            SatisfactionRate(
                    satisfaction = tbReviewProdInfoRepository.avgOriginSatisfactionByDealNoWithParentProd(dealNo).ceil(1),
                    rateItems = ProductUtil.convertSatisfactionRate(
                            if (isIncludeParentProd) {
                                tbReviewRepository.avgSatisfactionPercentageByDealNoWithParentProd(dealNo)
                            } else {
                                tbReviewRepository.avgSatisfactionPercentageByDealNo(dealNo)
                            }
                    )
            )

    @Deprecated(message = DeprecatingMessage.LEGACY)
    fun getLegacyReviewCount(dealNo: BigInteger) = tbReviewProdInfoInheritRepository.sumReviewCountByDealNo(dealNo)

    @Cacheable(cacheNames = [RedisCacheConfig.DEAL_REVIEW_COUNTS_CACHE_KEY], key = "#dealNo")
    fun getTotalReviewCountByDealNo(dealNo: BigInteger) = tbReviewProdInfoRepository.sumOriginReviewCountByDealNoWithParentProd(dealNo)

    @Cacheable(cacheNames = [RedisCacheConfig.DEAL_ORIGIN_REVIEW_COUNTS_CACHE_KEY], key = "#dealNo")
    fun getOriginTotalReviewCountByDealNo(dealNo: BigInteger) = tbReviewProdInfoRepository.sumOriginReviewCountByDealNo(dealNo)

    fun getReviewCountByDealNo(dealNo: BigInteger, viewScoreType: Review20ViewScoreType, isIncludeParentProd: Boolean = false) =
            if (viewScoreType == Review20ViewScoreType.TOTAL) {
                self.getTotalReviewCountByDealNo(dealNo)
            } else {
                getCountExposingReviewByDealNo(dealNo, viewScoreType.satisfaction, isIncludeParentProd)
            }

    @Cacheable(cacheNames = [RedisCacheConfig.DEAL_PHOTO_REVIEW_COUNTS_CACHE_KEY], key = "#dealNo")
    fun getPhotoCountByDealNo(dealNo: BigInteger) = tbReviewProdInfoRepository.sumOriginPhotoCountByDealNoWithParentProd(dealNo)


    fun getCountExposingReviewByDealNo(dealNo: BigInteger, satisfaction: Int, isIncludeParentProd: Boolean = false) = if (isIncludeParentProd) {
        tbReviewRepository.countExposingReviewByDealNoWithParentProd(dealNo, satisfaction)
    } else {
        tbReviewRepository.countExposingReviewByDealNo(dealNo, satisfaction)
    }
}