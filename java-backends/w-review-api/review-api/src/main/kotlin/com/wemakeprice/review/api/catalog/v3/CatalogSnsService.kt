package com.wemakeprice.review.api.catalog.v3

import com.wemakeprice.review.api.product.dto.SatisfactionRate
import com.wemakeprice.review.api.product.v3.dto.AllReviewSnsInfo
import com.wemakeprice.review.api.product.v3.dto.MainReviewInfoSns
import com.wemakeprice.review.api.review.v3.dto.ProductReviewSnsList
import com.wemakeprice.review.api.review.v3.dto.ReviewResponseSns
import com.wemakeprice.review.api.util.UserAgentUtils
import com.wemakeprice.review.common.ReviewDtoConverter
import com.wemakeprice.review.common.enums.ReviewSnsSortType
import com.wemakeprice.review.config.RedisCacheConfig
import com.wemakeprice.review.config.db.WmpReviewDbConfiguration
import com.wemakeprice.review.dao.wmp_review.entity.custom.ReviewSns
import com.wemakeprice.review.dao.wmp_review.repository.TbReviewProdInfoRepository
import com.wemakeprice.review.dao.wmp_review.repository.TbReviewRepository
import com.wemakeprice.review.dao.wmp_review.repository.WsinCtlgBuycdtSetProdMappingRepository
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

@Transactional(transactionManager = WmpReviewDbConfiguration.TRANSACTION_MANAGER,
               propagation = Propagation.REQUIRED,
               readOnly = true)
@Service
@CacheConfig(cacheManager = "redisCacheManager")
class CatalogSnsService(
        private val applicationContext: ApplicationContext,
        private val tbReviewRepository: TbReviewRepository,
        private val tbReviewProdInfoRepository: TbReviewProdInfoRepository,
        private val wsinCtlgBuycdtSetProdMappingRepository: WsinCtlgBuycdtSetProdMappingRepository,
        private val reviewDtoConverter: ReviewDtoConverter
) {
    val bestReviewSnsLimitCount = 5L
    private val defaultPage = 1L
    private val defaultPageCount = 10L

    private lateinit var self: CatalogSnsService

    @PostConstruct
    fun init() {
        self = applicationContext.getBean(CatalogSnsService::class.java)
    }

    fun getBestReviewsSns(mId: Long, catalogId: Long, userAgentType: String?, isIncludeParentProd: Boolean = false) =
            self.getTotalReviewCountByCatalogId(catalogId).let { totalReviewCount ->
                if (totalReviewCount == 0L) {
                    MainReviewInfoSns(isExposeReview = true)
                } else {
                    MainReviewInfoSns(
                            isExposeReview = self.getIsExposeReviewByCtlgSeq(catalogId, isIncludeParentProd),
                            satisfactionRate = self.getSatisfaction(catalogId, isIncludeParentProd),
                            reviewList = getCatalogReviewsSns(totalReviewCount,
                                                              mId,
                                                              self.getCachedBestReviewsSns(catalogId, isIncludeParentProd),
                                                              defaultPage,
                                                              bestReviewSnsLimitCount,
                                                              userAgentType)
                    )
                }
            }

    fun getAllReviewsSns(mId: Long, catalogId: Long, limit: Long, userAgentType: String?, isIncludeParentProd: Boolean = false) =
            AllReviewSnsInfo<ReviewResponseSns>().apply {
                this.legacyReviewCount = 0

                val totalReviewCount = self.getTotalReviewCountByCatalogId(catalogId)
                if (totalReviewCount == 0L) {
                    return this.apply {
                        isExposeReview = true
                    }
                }

                this.isExposeReview = self.getIsExposeReviewByCtlgSeq(catalogId, isIncludeParentProd)

                val bestPlusRecentReviews = self.bestPlusRecentReviews(catalogId, limit, isIncludeParentProd)

                this.satisfactionRate = self.getSatisfactionRate(catalogId, isIncludeParentProd)
                this.reviewList =
                        getCatalogReviewsSns(totalReviewCount,
                                             mId,
                                             bestPlusRecentReviews,
                                             defaultPage,
                                             limit,
                                             userAgentType,
                                             self.getOriginTotalReviewCountByCatalogId(catalogId))
            }

    @Cacheable(cacheNames = [RedisCacheConfig.CATALOG_REVIEWS_SNS_CACHE_KEY],
               key = "#catalogId.toString() + '-' + #isIncludeParentProd.toString()",
               condition = "#limit == 10",
               unless = "#result.size() == 0")
    fun bestPlusRecentReviews(catalogId: Long, limit: Long, isIncludeParentProd: Boolean = false): List<ReviewSns> {
        val best = self.getCachedBestReviewsSns(catalogId, isIncludeParentProd)
        val recent = when (isIncludeParentProd) {
            true -> tbReviewRepository.searchByCatalogIdSnsWithParentProd(catalogId,
                                                                          ReviewSnsSortType.RECENTLY,
                                                                          defaultPage,
                                                                          limit,
                                                                          false,
                                                                          best.map { it.reviewSeq })

            else -> tbReviewRepository.searchByCatalogIdSns(catalogId,
                                                            ReviewSnsSortType.RECENTLY,
                                                            defaultPage,
                                                            limit,
                                                            false,
                                                            best.map { it.reviewSeq })
        }

        return expressToBest(best) + recent.take((limit - best.size).toInt())
    }

    fun expressToBest(bestReviews: List<ReviewSns>): List<ReviewSns> {
        return bestReviews.onEach {
            it.isBest = true
        }
    }

    @Cacheable(cacheNames = [RedisCacheConfig.CATALOG_BEST_REVIEWS_SNS_CACHE_KEY],
               key = "#catalogId.toString() + '-' + #isIncludeParentProd.toString()",
               unless = "#result.size() == 0")
    fun getCachedBestReviewsSns(catalogId: Long, isIncludeParentProd: Boolean = false) = if (isIncludeParentProd) {
        tbReviewRepository.searchByCatalogIdSnsWithParentProd(catalogId,
                                                              ReviewSnsSortType.BEST,
                                                              defaultPage,
                                                              bestReviewSnsLimitCount,
                                                              false)

    } else {
        tbReviewRepository.searchByCatalogIdSns(catalogId,
                                                ReviewSnsSortType.BEST,
                                                defaultPage,
                                                bestReviewSnsLimitCount,
                                                false)
    }

    fun getCatalogReviewsSns(mId: Long, catalogId: Long,
                             sortType: ReviewSnsSortType,
                             page: Long, limit: Long,
                             userAgentType: String?,
                             photoReviewOnly: Boolean,
                             bestReviewSeqs: List<BigInteger>? = null,
                             isIncludeParentProd: Boolean = false
    ): ProductReviewSnsList<ReviewResponseSns> =
            getReviewCountByCatalogIdSns(catalogId, photoReviewOnly, isIncludeParentProd).let { totalReviewCount ->
                if (totalReviewCount == 0L) {
                    ProductReviewSnsList(
                            pagination = PaginationUtil.createPagination(page,
                                                                         limit,
                                                                         defaultPageCount,
                                                                         totalReviewCount)
                    )
                } else {
                    val catalogReviews = if (ReviewSnsSortType.BEST_PLUS_RECENTLY == sortType) {
                        // 1페이지 : best + recent
                        // 이후 : bestReviewSeqs 제외, 페이징 offset 수정

                        if (defaultPage == page) {
                            self.bestPlusRecentReviews(catalogId, limit, isIncludeParentProd)
                        } else {
                            when (isIncludeParentProd) {
                                true -> tbReviewRepository.searchByCatalogIdSnsWithParentProd(catalogId,
                                                                                              sortType,
                                                                                              page,
                                                                                              limit,
                                                                                              false, // BEST_PLUS_RECENTLY 시 photoReviewOnly 무시됨.
                                                                                              bestReviewSeqs)

                                else -> tbReviewRepository.searchByCatalogIdSns(catalogId,
                                                                                sortType,
                                                                                page,
                                                                                limit,
                                                                                false, // BEST_PLUS_RECENTLY 시 photoReviewOnly 무시됨.
                                                                                bestReviewSeqs)
                            }
                        }
                    } else {
                        when (isIncludeParentProd) {
                            true -> tbReviewRepository.searchByCatalogIdSnsWithParentProd(catalogId,
                                                                                          sortType,
                                                                                          page,
                                                                                          limit,
                                                                                          photoReviewOnly)

                            else -> tbReviewRepository.searchByCatalogIdSns(catalogId,
                                                                            sortType,
                                                                            page,
                                                                            limit,
                                                                            photoReviewOnly)
                        }
                    }

                    getCatalogReviewsSns(totalReviewCount,
                                         mId,
                                         catalogReviews,
                                         page,
                                         limit,
                                         userAgentType)
                }

            }

    fun getCatalogReviewsSns(totalReviewCount: Long, mId: Long, catalogReviews: List<ReviewSns>,
                             page: Long, limit: Long, userAgentType: String?, originTotalReviewCount: Long? = null
    ) =
            ProductReviewSnsList(
                    reviewCount = totalReviewCount,
                    reviews = catalogReviews.let {
                        reviewDtoConverter.convertEntityToReviewDtoSns(mId,
                                                                       it,
                                                                       UserAgentUtils.getUserAgentCd(userAgentType))
                    },
                    pagination = PaginationUtil.createPagination(page, limit, defaultPageCount, totalReviewCount),
                    originReviewCount = originTotalReviewCount
            )

    fun getReviewCountByCatalogIdSns(catalogId: Long, photoReviewOnly: Boolean, isIncludeParentProd: Boolean = false) = if (isIncludeParentProd) {
        tbReviewRepository.countExposingReviewByCatalogIdSnsWithParentProd(catalogId, photoReviewOnly)
    } else {
        tbReviewRepository.countExposingReviewByCatalogIdSns(catalogId, photoReviewOnly)
    }

    @Cacheable(cacheNames = [RedisCacheConfig.CATALOG_IS_EXPOSE_REVIEWS_CACHE_KEY],
               key = "#ctlgSeq.toString() + '-' + #isIncludeParentProd.toString()",
               unless = "#result == null")
    fun getIsExposeReviewByCtlgSeq(ctlgSeq: Long, isIncludeParentProd: Boolean = false) = if (isIncludeParentProd) {
        (wsinCtlgBuycdtSetProdMappingRepository.findIsExposeReviewCountByCtlgSeqWithParentProd(ctlgSeq) > 0L)
    } else {
        (wsinCtlgBuycdtSetProdMappingRepository.findIsExposeReviewCountByCtlgSeq(ctlgSeq) > 0L)
    }


    @Cacheable(cacheNames = [RedisCacheConfig.CATALOG_SATISFACTIONS_CACHE_KEY], key = "#catalogId.toString() + '-' + #isIncludeParentProd.toString()")
    fun getSatisfaction(catalogId: Long, isIncludeParentProd: Boolean = false) = tbReviewProdInfoRepository.avgOriginSatisfactionByCatalogIdWithParentProd(catalogId).ceil(1)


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

    @Cacheable(cacheNames = [RedisCacheConfig.CATALOG_REVIEW_COUNTS_CACHE_KEY], key = "#catalogId")
    fun getTotalReviewCountByCatalogId(catalogId: Long) = tbReviewProdInfoRepository.sumOriginReviewCountByCatalogIdWithParentProd(catalogId)


    @Cacheable(cacheNames = [RedisCacheConfig.CATALOG_ORIGIN_REVIEW_COUNTS_CACHE_KEY], key = "#catalogId")
    fun getOriginTotalReviewCountByCatalogId(catalogId: Long) = tbReviewProdInfoRepository.sumOriginReviewCountByCatalogId(catalogId)
}