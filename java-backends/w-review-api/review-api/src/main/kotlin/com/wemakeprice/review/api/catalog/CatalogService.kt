package com.wemakeprice.review.api.catalog

import com.wemakeprice.review.api.product.dto.AllReviewInfo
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
class CatalogService(
        private val applicationContext: ApplicationContext,
        private val tbReviewRepository: TbReviewRepository,
        private val tbReviewAttachFileRepository: TbReviewAttachFileRepository,
        private val tbReviewProdInfoRepository: TbReviewProdInfoRepository,
        private val tbReviewProdInfoInheritRepository: TbReviewProdInfoInheritRepository,
        private val tbReviewReportRepository: TbReviewReportRepository,
        private val reviewDtoConverter: ReviewDtoConverter,
        private val reviewImageDtoConverter: ReviewImageDtoConverter
) {
    private val defaultPage = 1L
    private val defaultPageCount = 10L
    private val defaultReviewLimit = 10L
    private val defaultPhotoReviewLimit = 20L

    private lateinit var self: CatalogService

    @PostConstruct
    fun init() {
        self = applicationContext.getBean(CatalogService::class.java)
    }

    fun getAllReviews(mId: Long, catalogId: Long, limit: Long, userAgentType: String?, isIncludeParentProd: Boolean = false) =
            AllReviewInfo<ReviewResponse>().apply {
                this.isExposeReview = true
                this.legacyReviewCount = 0

                val totalReviewCount = self.getTotalReviewCountByCatalogId(catalogId, isIncludeParentProd)
                if (totalReviewCount == 0L) {
                    return@apply
                }

                // google UGC 위반 대응
                val reportedReviews = getReportedReviewsByMId(mId, userAgentType, catalogId, 0, isIncludeParentProd)
                val reportedPhotos = reportedReviews.second
                val totalPhotoCount = max(self.getPhotoCountByCatalogId(catalogId) - reportedPhotos.size, 0)
                val catalogReviews = when (limit) {
                    defaultReviewLimit ->
                        self.getCachedCatalogReviews(catalogId, isIncludeParentProd)

                    else               -> if (isIncludeParentProd) {
                        tbReviewRepository.searchByCatalogIdWithParentProd(catalogId,
                                                                           Review20SortType.BEST,
                                                                           Review20ViewScoreType.TOTAL,
                                                                           defaultPage,
                                                                           limit)
                    } else {
                        tbReviewRepository.searchByCatalogId(catalogId,
                                                             Review20SortType.BEST,
                                                             Review20ViewScoreType.TOTAL,
                                                             defaultPage,
                                                             limit)
                    }

                }

                this.satisfactionRate = self.getSatisfactionRate(catalogId, isIncludeParentProd)
                this.reviewList =
                        getCatalogReviews(totalReviewCount,
                                          totalPhotoCount,
                                          mId,
                                          catalogReviews,
                                          defaultPage,
                                          limit,
                                          userAgentType,
                                          reportedReviews.first.size,
                                          originTotalReviewCount = self.getOriginTotalReviewCountByCatalogId(catalogId))
                this.photoReviewList =
                        getPhotoReviews(totalPhotoCount,
                                        mId,
                                        catalogId,
                                        defaultPage,
                                        defaultPhotoReviewLimit,
                                        reportedPhotos,
                                        isIncludeParentProd)
            }

    @Cacheable(cacheNames = [RedisCacheConfig.CATALOG_REVIEWS_CACHE_KEY],
               key = "#catalogId.toString() + '-' + #isIncludeParentProd.toString()",
               unless = "#result.size() == 0")
    fun getCachedCatalogReviews(catalogId: Long, isIncludeParentProd: Boolean = false) = if (isIncludeParentProd) {
        tbReviewRepository.searchByCatalogIdWithParentProd(catalogId,
                                                           Review20SortType.BEST,
                                                           Review20ViewScoreType.TOTAL,
                                                           defaultPage,
                                                           defaultReviewLimit)
    } else {
        tbReviewRepository.searchByCatalogId(catalogId,
                                             Review20SortType.BEST,
                                             Review20ViewScoreType.TOTAL,
                                             defaultPage,
                                             defaultReviewLimit)
    }

    fun getCatalogReviews(mId: Long, catalogId: Long,
                          sortType: Review20SortType, viewScoreType: Review20ViewScoreType,
                          page: Long, limit: Long,
                          userAgentType: String?,
                          isIncludeParentProd: Boolean = false
    ): ProductReviewList<ReviewResponse> =
            getReviewCountByCatalogId(catalogId, viewScoreType, isIncludeParentProd).let { totalReviewCount ->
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
                            getReportedReviewsByMId(mId, userAgentType, catalogId, viewScoreType.satisfaction, isIncludeParentProd)

                    getCatalogReviews(totalReviewCount,
                                      self.getPhotoCountByCatalogId(catalogId),
                                      mId,
                                      when (isIncludeParentProd) {
                                          true  -> tbReviewRepository.searchByCatalogIdWithParentProd(catalogId,
                                                                                                      sortType,
                                                                                                      viewScoreType,
                                                                                                      page,
                                                                                                      limit)

                                          false -> tbReviewRepository.searchByCatalogId(catalogId,
                                                                                        sortType,
                                                                                        viewScoreType,
                                                                                        page,
                                                                                        limit)
                                      },
                                      page,
                                      limit,
                                      userAgentType,
                                      reportedReviews.first.size)
                }

            }

    fun getPhotoReviews(mId: Long,
                        catalogId: Long,
                        page: Long,
                        limit: Long,
                        userAgentType: String? = "",
                        isIncludeParentProd: Boolean = false
    ): ProductPhotoReviewList {
        val reportedPhotos = getReportedReviewsByMId(mId, userAgentType, catalogId, 0, isIncludeParentProd).second
        val totalPhotoCount = max(self.getPhotoCountByCatalogId(catalogId) - reportedPhotos.size, 0)
        return getPhotoReviews(totalPhotoCount, mId, catalogId, page, limit, reportedPhotos, isIncludeParentProd)
    }

    private fun getReportedReviewsByMId(mId: Long,
                                        userAgentType: String?,
                                        catalogId: Long,
                                        satisfaction: Int,
                                        isIncludeParentProd: Boolean = false
    ) = if ((userAgentType == WmpUserAgentType.APP.name || userAgentType == WmpUserAgentType.MWEB.name) && mId > 0L) {
        val reportedReviews = when (isIncludeParentProd) {
            true -> tbReviewReportRepository.findByReportMIdAndCatalogIdAndSatisfactionWithParentProd(mId, catalogId, satisfaction)
            else -> tbReviewReportRepository.findByReportMIdAndCatalogIdAndSatisfaction(mId, catalogId, satisfaction)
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

    private fun getCatalogReviews(totalReviewCount: Long, totalPhotoCount: Long,
                                  mId: Long, catalogReviews: List<Review20>, page: Long, limit: Long,
                                  userAgentType: String?,
                                  reportedReviewCount: Int,
                                  originTotalReviewCount: Long? = null
    ) =
            ProductReviewList(
                    reviewCount = totalReviewCount,
                    photoReviewCount = totalPhotoCount,
                    reportedReviewCount = reportedReviewCount,
                    reviews = catalogReviews.let {
                        reviewDtoConverter.convertEntityToReviewDto(mId,
                                                                    it,
                                                                    UserAgentUtils.getUserAgentCd(userAgentType))
                    },
                    pagination = PaginationUtil.createPagination(page, limit, defaultPageCount, totalReviewCount),
                    originReviewCount = originTotalReviewCount
            )

    private fun getPhotoReviews(totalPhotoCount: Long,
                                mId: Long,
                                catalogId: Long,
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
                            true -> tbReviewAttachFileRepository.searchProductImageByCatalogIdWithParentProd(mId,
                                                                                                             catalogId,
                                                                                                             page,
                                                                                                             limit)

                            else -> tbReviewAttachFileRepository.searchProductImageByCatalogId(mId,
                                                                                               catalogId,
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

    @Cacheable(cacheNames = [RedisCacheConfig.CATALOG_SATISFACTION_RATES_CACHE_KEY], key = "#catalogId.toString() + '-' + #isIncludeParentProd.toString()")
    fun getSatisfactionRate(catalogId: Long, isIncludeParentProd: Boolean = false) =
            SatisfactionRate(
                    satisfaction = tbReviewProdInfoRepository.avgOriginSatisfactionByCatalogIdWithParentProd(catalogId).ceil(1),
                    rateItems = ProductUtil.convertSatisfactionRate(
                            when (isIncludeParentProd) {
                                true -> tbReviewRepository.avgSatisfactionPercentageByCatalogIdWithParentProd(catalogId)
                                else -> tbReviewRepository.avgSatisfactionPercentageByCatalogId(catalogId)
                            }

                    )
            )

    @Deprecated(message = DeprecatingMessage.LEGACY)
    fun getLegacyReviewCount(catalogId: Long) = tbReviewProdInfoInheritRepository.sumReviewCountByCatalogId(catalogId)

    @Cacheable(cacheNames = [RedisCacheConfig.CATALOG_REVIEW_COUNTS_CACHE_KEY], key = "#catalogId")
    fun getTotalReviewCountByCatalogId(catalogId: Long, isIncludeParentProd: Boolean = false) = tbReviewProdInfoRepository.sumOriginReviewCountByCatalogIdWithParentProd(catalogId)

    @Cacheable(cacheNames = [RedisCacheConfig.CATALOG_ORIGIN_REVIEW_COUNTS_CACHE_KEY], key = "#catalogId")
    fun getOriginTotalReviewCountByCatalogId(catalogId: Long) = tbReviewProdInfoRepository.sumOriginReviewCountByCatalogId(catalogId)

    fun getReviewCountByCatalogId(catalogId: Long, viewScoreType: Review20ViewScoreType, isIncludeParentProd: Boolean = false) =
            if (viewScoreType == Review20ViewScoreType.TOTAL) {
                self.getTotalReviewCountByCatalogId(catalogId, isIncludeParentProd)
            } else {
                if (isIncludeParentProd) {
                    tbReviewRepository.countExposingReviewByCatalogIdWithParentProd(catalogId, viewScoreType.satisfaction)
                } else {
                    tbReviewRepository.countExposingReviewByCatalogId(catalogId, viewScoreType.satisfaction)
                }
            }

    @Cacheable(cacheNames = [RedisCacheConfig.CATALOG_PHOTO_REVIEW_COUNTS_CACHE_KEY], key = "#catalogId")
    fun getPhotoCountByCatalogId(catalogId: Long) = tbReviewProdInfoRepository.sumOriginPhotoCountByCatalogIdWithParentProd(catalogId)
}