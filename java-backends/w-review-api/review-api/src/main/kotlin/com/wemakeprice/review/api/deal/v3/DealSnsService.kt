package com.wemakeprice.review.api.deal.v3

import com.wemakeprice.review.api.product.dto.ProdReviewSummaryInfo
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
import com.wemakeprice.review.core.exception.ReviewNotFoundProductException
import com.wemakeprice.review.core.exception.v3.ReviewNotRightRangeParameterException
import com.wemakeprice.review.dao.wmp_review.entity.custom.ReviewSns
import com.wemakeprice.review.dao.wmp_review.repository.TbReviewProdInfoRepository
import com.wemakeprice.review.dao.wmp_review.repository.TbReviewRepository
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
class DealSnsService(
        private val applicationContext: ApplicationContext,
        private val tbReviewRepository: TbReviewRepository,
        private val tbReviewProdInfoRepository: TbReviewProdInfoRepository,
        private val reviewDtoConverter: ReviewDtoConverter
) {
    private val bestReviewSnsLimitCount = 5L
    private val defaultPage = 1L
    private val defaultPageCount = 10L
    val defaultReviewLimit = 10L

    private lateinit var self: DealSnsService

    @PostConstruct
    fun init() {
        self = applicationContext.getBean(DealSnsService::class.java)
    }

    fun getBestReviewsSns(mId: Long, dealNo: BigInteger, userAgentType: String?, isIncludeParentProd: Boolean = false) =
            self.getTotalReviewCountByDealNo(dealNo).let { totalReviewCount ->
                if (totalReviewCount == 0L) {
                    MainReviewInfoSns(isExposeReview = true)
                } else {
                    MainReviewInfoSns(
                            isExposeReview = true,
                            satisfactionRate = self.getSatisfaction(dealNo, isIncludeParentProd),
                            reviewList = getDealReviewsSns(
                                    totalReviewCount,
                                    mId,
                                    self.getCachedBestReviewsSns(dealNo, isIncludeParentProd),
                                    defaultPage,
                                    bestReviewSnsLimitCount,
                                    userAgentType,
                                    originTotalReviewCount = self.getOriginTotalReviewCountByDealNo(dealNo))
                    )
                }
            }

    @Cacheable(cacheNames = [RedisCacheConfig.DEAL_PROD_SUMMARY_INFOS_CACHE_KEY],
               key = "#dealNo",
               unless = "#result.size() == 0")
    fun getProdReviewSummaryInfo(dealNo: BigInteger): List<ProdReviewSummaryInfo> =
            tbReviewProdInfoRepository.findListByDealNo(dealNo)?.map {
                ProdReviewSummaryInfo(
                        prodNo = it.prodNo,
                        satisfactionRate = it.satisfactionRate.ceil(1),
                        reviewCount = it.reviewCount
                )
            } ?: throw ReviewNotFoundProductException()

    @Cacheable(cacheNames = [RedisCacheConfig.DEAL_BEST_REVIEWS_SNS_CACHE_KEY],
               key = "#dealNo.toString() + '-' + #isIncludeParentProd.toString()",
               unless = "#result.size() == 0")
    fun getCachedBestReviewsSns(dealNo: BigInteger, isIncludeParentProd: Boolean = false) =
            if (isIncludeParentProd) {
                tbReviewRepository.searchByDealNoSnsWithParentProd(dealNo,
                                                                   ReviewSnsSortType.BEST,
                                                                   defaultPage,
                                                                   bestReviewSnsLimitCount,
                                                                   false)
            } else {
                tbReviewRepository.searchByDealNoSns(dealNo,
                                                     ReviewSnsSortType.BEST,
                                                     defaultPage,
                                                     bestReviewSnsLimitCount,
                                                     false)
            }

    fun getAllReviewsSns(mId: Long,
                         dealNo: BigInteger,
                         limit: Long,
                         userAgentType: String?,
                         isIncludeParentProd: Boolean = false
    ): AllReviewSnsInfo<ReviewResponseSns> {
        if (defaultReviewLimit > limit) throw ReviewNotRightRangeParameterException()
        return AllReviewSnsInfo<ReviewResponseSns>().apply {
            this.isExposeReview = true
            this.legacyReviewCount = 0

            val totalReviewCount = getReviewCountByDealNoSns(dealNo, false, isIncludeParentProd)
            if (totalReviewCount == 0L) {
                return@apply
            }

            val bestPlusRecentReviews = self.bestPlusRecentReviews(dealNo, limit, isIncludeParentProd)

            this.satisfactionRate = self.getSatisfactionRate(dealNo, isIncludeParentProd)
            this.reviewList =
                    getDealReviewsSns(totalReviewCount,
                                      mId,
                                      bestPlusRecentReviews,
                                      defaultPage,
                                      limit,
                                      userAgentType)
        }
    }

    @Cacheable(cacheNames = [RedisCacheConfig.DEAL_REVIEWS_SNS_CACHE_KEY],
               key = "#dealNo",
               condition = "#limit == 10",
               unless = "#result.size() == 0")
    fun bestPlusRecentReviews(dealNo: BigInteger, limit: Long, isIncludeParentProd: Boolean = false): List<ReviewSns> {
        val best = self.getCachedBestReviewsSns(dealNo, isIncludeParentProd)
        val recent = tbReviewRepository.searchByDealNoSns(dealNo,
                                                          ReviewSnsSortType.RECENTLY,
                                                          defaultPage,
                                                          limit,
                                                          false,
                                                          best.map { it.reviewSeq })

        return expressToBest(best) + recent.take((limit - best.size).toInt())
    }

    fun expressToBest(bestReviews: List<ReviewSns>): List<ReviewSns> {
        return bestReviews.onEach {
            it.isBest = true
        }
    }

    fun getDealReviewsSns(mId: Long, dealNo: BigInteger,
                          sortType: ReviewSnsSortType,
                          page: Long, limit: Long,
                          userAgentType: String?,
                          photoReviewOnly: Boolean,
                          bestReviewSeqs: List<BigInteger>? = null,
                          isIncludeParentProd: Boolean = false
    ): ProductReviewSnsList<ReviewResponseSns> {
        if (defaultReviewLimit > limit) throw ReviewNotRightRangeParameterException()
        return getReviewCountByDealNoSns(dealNo, photoReviewOnly, isIncludeParentProd).let { totalReviewCount ->
            if (totalReviewCount == 0L) {
                ProductReviewSnsList(
                        pagination = PaginationUtil.createPagination(page,
                                                                     limit,
                                                                     defaultPageCount,
                                                                     totalReviewCount)
                )
            } else {
                val dealReviews = if (ReviewSnsSortType.BEST_PLUS_RECENTLY == sortType) {
                    // 1페이지 : best + recent
                    // 이후 : bestReviewSeqs 제외, 페이징 offset 수정

                    if (defaultPage == page) {
                        self.bestPlusRecentReviews(dealNo, limit, isIncludeParentProd)
                    } else {
                        when (isIncludeParentProd) {
                            true ->
                                tbReviewRepository.searchByDealNoSnsWithParentProd(dealNo,
                                                                                   sortType,
                                                                                   page,
                                                                                   limit,
                                                                                   false, // BEST_PLUS_RECENTLY 시 photoReviewOnly 무시됨.
                                                                                   bestReviewSeqs)

                            else ->
                                tbReviewRepository.searchByDealNoSns(dealNo,
                                                                     sortType,
                                                                     page,
                                                                     limit,
                                                                     false, // BEST_PLUS_RECENTLY 시 photoReviewOnly 무시됨.
                                                                     bestReviewSeqs)
                        }
                    }
                } else {
                    when (isIncludeParentProd) {
                        true ->
                            tbReviewRepository.searchByDealNoSnsWithParentProd(dealNo,
                                                                               sortType,
                                                                               page,
                                                                               limit,
                                                                               photoReviewOnly)

                        else ->
                            tbReviewRepository.searchByDealNoSns(dealNo,
                                                                 sortType,
                                                                 page,
                                                                 limit,
                                                                 photoReviewOnly)
                    }
                }

                getDealReviewsSns(totalReviewCount,
                                  mId,
                                  dealReviews,
                                  page,
                                  limit,
                                  userAgentType)
            }
        }
    }

    private fun getDealReviewsSns(totalReviewCount: Long, mId: Long, dealReviews: List<ReviewSns>,
                                  page: Long, limit: Long, userAgentType: String?, originTotalReviewCount : Long? = null
    ) =
            ProductReviewSnsList(
                    reviewCount = totalReviewCount,
                    reviews = dealReviews.let {
                        reviewDtoConverter.convertEntityToReviewDtoSns(mId,
                                                                       it,
                                                                       UserAgentUtils.getUserAgentCd(userAgentType))
                    },
                    pagination = PaginationUtil.createPagination(page, limit, defaultPageCount, totalReviewCount),
                    originReviewCount = originTotalReviewCount
            )

    fun getReviewCountByDealNoSns(dealNo: BigInteger, photoReviewOnly: Boolean, isIncludeParentProd: Boolean = false) = if (isIncludeParentProd) {
        tbReviewRepository.countExposingReviewByDealNoSnsWithParentProd(dealNo, photoReviewOnly)
    } else {
        tbReviewRepository.countExposingReviewByDealNoSns(dealNo, photoReviewOnly)
    }

    @Cacheable(cacheNames = [RedisCacheConfig.DEAL_REVIEW_COUNTS_CACHE_KEY], key = "#dealNo")
    fun getTotalReviewCountByDealNo(dealNo: BigInteger) = tbReviewProdInfoRepository.sumOriginReviewCountByDealNoWithParentProd(dealNo)

    @Cacheable(cacheNames = [RedisCacheConfig.DEAL_ORIGIN_REVIEW_COUNTS_CACHE_KEY], key = "#dealNo")
    fun getOriginTotalReviewCountByDealNo(dealNo: BigInteger) = tbReviewProdInfoRepository.sumOriginReviewCountByDealNo(dealNo)

    @Cacheable(cacheNames = [RedisCacheConfig.DEAL_SATISFACTIONS_CACHE_KEY], key = "#dealNo")
    fun getSatisfaction(dealNo: BigInteger, isIncludeParentProd: Boolean = false) = tbReviewProdInfoRepository.avgOriginSatisfactionByDealNoWithParentProd(dealNo).ceil(1)

    @Cacheable(cacheNames = [RedisCacheConfig.DEAL_SATISFACTION_RATES_CACHE_KEY], key = "#dealNo.toString() + '-' + #isIncludeParentProd.toString()")
    fun getSatisfactionRate(dealNo: BigInteger, isIncludeParentProd: Boolean = false) =
            SatisfactionRate(
                    satisfaction = tbReviewProdInfoRepository.avgOriginSatisfactionByDealNoWithParentProd(dealNo).ceil(1),
                    rateItems = when (isIncludeParentProd) {
                        true -> ProductUtil.convertSatisfactionRate(tbReviewRepository.avgSatisfactionPercentageByDealNoWithParentProd(dealNo))

                        else -> ProductUtil.convertSatisfactionRate(tbReviewRepository.avgSatisfactionPercentageByDealNo(dealNo))
                    }
            )
}