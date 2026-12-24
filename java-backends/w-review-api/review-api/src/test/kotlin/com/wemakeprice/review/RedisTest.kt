package com.wemakeprice.review

import com.nhaarman.mockitokotlin2.any
import com.nhaarman.mockitokotlin2.anyOrNull
import com.nhaarman.mockitokotlin2.whenever
import com.wemakeprice.review.DefaultObjectCreator.getTbCategory
import com.wemakeprice.review.api.catalog.CatalogService
import com.wemakeprice.review.api.catalog.v3.CatalogSnsService
import com.wemakeprice.review.api.category.v3.CategoryService
import com.wemakeprice.review.api.deal.DealService
import com.wemakeprice.review.api.deal.v3.DealSnsService
import com.wemakeprice.review.api.product.ProductService
import com.wemakeprice.review.api.product.v3.ProductSnsService
import com.wemakeprice.review.api.user.v4.UserServiceV4
import com.wemakeprice.review.common.constants.CatalogExposureUnitType
import com.wemakeprice.review.config.RedisCacheConfig
import com.wemakeprice.review.constants.UserStatus
import com.wemakeprice.review.dao.wmp_review.entity.WsinCtlgBuycdtSetProdMapping
import com.wemakeprice.review.dao.wmp_review.entity.custom.BasicProdInfo
import com.wemakeprice.review.dao.wmp_review.entity.custom.PreSatisfactionRate
import com.wemakeprice.review.dao.wmp_review.entity.custom.Review20
import com.wemakeprice.review.dao.wmp_review.entity.custom.ReviewSns
import com.wemakeprice.review.dao.wmp_review.repository.TbReviewProdInfoRepository
import com.wemakeprice.review.dao.wmp_review.repository.TbReviewRepository
import com.wemakeprice.review.dao.wmp_review.repository.TbViewBasicProdInfoRepository
import com.wemakeprice.review.dao.wmp_review.repository.WsinCtlgBuycdtSetProdMappingRepository
import com.wemakeprice.review.lib.ValidatorUtil
import org.junit.Ignore
import org.junit.Test
import org.junit.runner.RunWith
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.test.mock.mockito.MockBean
import org.springframework.data.redis.cache.RedisCacheManager
import org.springframework.test.context.junit4.SpringRunner
import java.math.BigInteger
import java.util.*

@RunWith(SpringRunner::class)
@SpringBootTest
@Ignore
class RedisTest {
    @MockBean
    lateinit var tbReviewRepository: TbReviewRepository

    @MockBean
    lateinit var tbReviewProdInfoRepository: TbReviewProdInfoRepository

    @MockBean
    lateinit var wsinCtlgBuycdtSetProdMappingRepository: WsinCtlgBuycdtSetProdMappingRepository

    @MockBean
    lateinit var tbViewBasicProdInfoRepository: TbViewBasicProdInfoRepository

    @MockBean
    lateinit var validatorUtil: ValidatorUtil

    @Autowired
    private lateinit var redisCacheManager: RedisCacheManager

    @Autowired
    lateinit var catalogSnsService: CatalogSnsService

    @Autowired
    lateinit var catalogService: CatalogService

    @Autowired
    lateinit var categoryService: CategoryService

    @Autowired
    lateinit var dealService: DealService

    @Autowired
    lateinit var dealSnsService: DealSnsService

    @Autowired
    lateinit var productService: ProductService

    @Autowired
    lateinit var productSnsService: ProductSnsService

    @Autowired
    lateinit var userServiceV4: UserServiceV4

    private val review20 = Review20(
            reviewSeq = BigInteger("18446744073709551615"),
            productNo = BigInteger("18446744073709551615"),
            orderOptNo = BigInteger("9223372036854775807"),
            productName = "강".repeat(100),
            optionName = "강".repeat(900),
            mId = 4294967295,
            blindYn = "n",
            experienceGroupYn = "y",
            satisfaction = 255,
            isAdult = false,
            isExposeReview = false,
            review10Content = "강".repeat(1000),
            review20Content = "한".repeat(21844),
            helpfulCount = 4294967295,
            reviewDate = Date(),
            exposeNameYn = "y",
            nickname = "닉".repeat(50),
            profileImageUri = "필".repeat(90),
            userName = "닉".repeat(50),
            userStatus = UserStatus.NORMAL
    )

    private val reviewSns = ReviewSns(
            reviewSeq = BigInteger("18446744073709551615"),
            productNo = BigInteger("18446744073709551615"),
            orderOptNo = BigInteger("9223372036854775807"),
            productName = "강".repeat(100),
            optionName = "강".repeat(900),
            mId = 4294967295,
            blindYn = "n",
            experienceGroupYn = "y",
            satisfaction = 255,
            isAdult = false,
            isExposeReview = false,
            review10Content = "강".repeat(1000),
            review20Content = "한".repeat(21844),
            helpfulCount = 4294967295,
            reviewDate = Date(),
            exposeNameYn = "y",
            nickname = "닉".repeat(50),
            profileImageUri = "필".repeat(90),
            userName = "닉".repeat(50),
            userStatus = UserStatus.NORMAL,
            isBest = false
    )

    private val basicProdInfo = BasicProdInfo(
            prodNo = BigInteger("18446744073709551615"),
            prodNm = "강".repeat(100),
            dcateCd = 4294967295,
            companyId = "컴".repeat(20),
            brandNo = BigInteger("18446744073709551615"),
            prodStatus = "A",
            saleStatus = "A",
            salePrice = 4294967295,
            saleStartDt = Date(),
            saleEndDt = Date(),
            dispYn = "y",
            adultLimitYn = "n",
            reviewDisp = "y",
            optionId = 4294967295,
            dealId = 4294967295,
            specialPriceTypeSeq = BigInteger("18446744073709551615"),
            mainImgChgDt = Date(),
            regDt = Date(),
            chgDt = Date(),
            isExposeReview = false
    )

    private val wsinCtlgBuycdtSetProdMapping = WsinCtlgBuycdtSetProdMapping(
            prodNo = BigInteger("18446744073709551615"),
            ctlgSeq = Long.MAX_VALUE,
            buycdtSetSeq = Long.MAX_VALUE,
            useYn = "y",
            chgDt = Date(),
            exposureUnitType = CatalogExposureUnitType.PRODUCT
    )

    @Test
    fun testCatalogReviewsCache() {
        redisCacheManager.getCache(RedisCacheConfig.CATALOG_BEST_REVIEWS_SNS_CACHE_KEY)?.clear()
        redisCacheManager.getCache(RedisCacheConfig.CATALOG_REVIEWS_CACHE_KEY)?.clear()
        redisCacheManager.getCache(RedisCacheConfig.CATALOG_REVIEWS_SNS_CACHE_KEY)?.clear()
        redisCacheManager.getCache(RedisCacheConfig.CATALOG_SATISFACTIONS_CACHE_KEY)?.clear()
        redisCacheManager.getCache(RedisCacheConfig.CATALOG_SATISFACTION_RATES_CACHE_KEY)?.clear()
        redisCacheManager.getCache(RedisCacheConfig.CATALOG_REVIEW_COUNTS_CACHE_KEY)?.clear()
        redisCacheManager.getCache(RedisCacheConfig.CATALOG_PHOTO_REVIEW_COUNTS_CACHE_KEY)?.clear()
        redisCacheManager.getCache(RedisCacheConfig.CATALOG_IS_EXPOSE_REVIEWS_CACHE_KEY)?.clear()

        whenever(tbReviewRepository.searchByCatalogIdSns(any(), any(), any(), any(), any(), anyOrNull()))
                .thenReturn(List(5) { reviewSns })
        catalogSnsService.getCachedBestReviewsSns(1L)

        whenever(tbReviewRepository.searchByCatalogId(any(), any(), any(), any(), any()))
                .thenReturn(List(10) { review20 })
        catalogService.getCachedCatalogReviews(1L)

        whenever(tbReviewRepository.searchByCatalogIdSns(any(), any(), any(), any(), any(), anyOrNull()))
                .thenReturn(List(10) { reviewSns })
        catalogSnsService.bestPlusRecentReviews(1L, 10)

        whenever(tbReviewProdInfoRepository.avgOriginSatisfactionByCatalogIdWithParentProd(any()))
                .thenReturn(5.0f)
        catalogSnsService.getSatisfaction(1L)

        whenever(tbReviewRepository.avgSatisfactionPercentageByCatalogId(any()))
                .thenReturn(PreSatisfactionRate(20, 20, 20, 20, 20))
        catalogSnsService.getSatisfactionRate(1L)

        whenever(tbReviewProdInfoRepository.sumOriginReviewCountByCatalogIdWithParentProd(any()))
                .thenReturn(Long.MAX_VALUE)
        catalogSnsService.getTotalReviewCountByCatalogId(1L)

        whenever(tbReviewProdInfoRepository.sumOriginPhotoCountByCatalogIdWithParentProd(1L))
                .thenReturn(Long.MAX_VALUE)
        catalogService.getPhotoCountByCatalogId(1L)

        whenever(wsinCtlgBuycdtSetProdMappingRepository.findIsExposeReviewCountByCtlgSeq(any()))
                .thenReturn(0)
        catalogSnsService.getIsExposeReviewByCtlgSeq(1L)
    }

    @Test
    fun testCategoryReviewsCache() {
        redisCacheManager.getCache(RedisCacheConfig.CATEGORY_REVIEWS_CACHE_KEY)?.clear()

        whenever(tbReviewRepository.searchByGCateCdAndLastReviewSeq(any(), anyOrNull(), any(), any()))
                .thenReturn(List(20) { reviewSns })

        categoryService.getCategoryReviewByLastSeqCache(getTbCategory.gcateCd, -1, 20)
    }

    @Test
    fun testDealReviewsCache() {
        redisCacheManager.getCache(RedisCacheConfig.DEAL_BEST_REVIEWS_CACHE_KEY)?.clear()
        redisCacheManager.getCache(RedisCacheConfig.DEAL_BEST_REVIEWS_SNS_CACHE_KEY)?.clear()
        redisCacheManager.getCache(RedisCacheConfig.DEAL_REVIEWS_CACHE_KEY)?.clear()
        redisCacheManager.getCache(RedisCacheConfig.DEAL_REVIEWS_SNS_CACHE_KEY)?.clear()
        redisCacheManager.getCache(RedisCacheConfig.DEAL_SATISFACTIONS_CACHE_KEY)?.clear()
        redisCacheManager.getCache(RedisCacheConfig.DEAL_SATISFACTION_RATES_CACHE_KEY)?.clear()
        redisCacheManager.getCache(RedisCacheConfig.DEAL_REVIEW_COUNTS_CACHE_KEY)?.clear()
        redisCacheManager.getCache(RedisCacheConfig.DEAL_PHOTO_REVIEW_COUNTS_CACHE_KEY)?.clear()

        whenever(tbReviewRepository.searchByDealNo(any(), any(), any(), any(), any()))
                .thenReturn(List(3) { review20 })
        dealService.getCachedBestReviews(BigInteger.ONE)

        whenever(tbReviewRepository.searchByDealNoSns(any(), any(), any(), any(), any(), anyOrNull()))
                .thenReturn(List(5) { reviewSns })
        dealSnsService.getCachedBestReviewsSns(BigInteger.ONE)

        whenever(tbReviewRepository.searchByDealNo(any(), any(), any(), any(), any()))
                .thenReturn(List(10) { review20 })
        dealService.getCachedDealReviews(BigInteger.ONE)

        whenever(tbReviewRepository.searchByDealNoSns(any(), any(), any(), any(), any(), anyOrNull()))
                .thenReturn(List(10) { reviewSns })
        dealSnsService.bestPlusRecentReviews(BigInteger.ONE, 10)

        whenever(tbReviewProdInfoRepository.avgOriginSatisfactionByDealNoWithParentProd(any())) //.ceil(1))
                .thenReturn(5.0f)
        dealSnsService.getSatisfaction(BigInteger.ONE)

        whenever(tbReviewRepository.avgSatisfactionPercentageByDealNo(any()))
                .thenReturn(PreSatisfactionRate(20, 20, 20, 20, 20))
        dealSnsService.getSatisfactionRate(BigInteger.ONE)

        whenever(tbReviewProdInfoRepository.sumOriginReviewCountByDealNoWithParentProd(BigInteger.ONE))
                .thenReturn(Long.MAX_VALUE)
        dealSnsService.getTotalReviewCountByDealNo(BigInteger.ONE)

        whenever(tbReviewProdInfoRepository.sumOriginPhotoCountByDealNoWithParentProd(any()))
                .thenReturn(Long.MAX_VALUE)
        dealService.getPhotoCountByDealNo(BigInteger.ONE)
    }

    @Test
    fun testProductReviewsCache() {
        redisCacheManager.getCache(RedisCacheConfig.PRODUCT_BEST_REVIEWS_CACHE_KEY)?.clear()
        redisCacheManager.getCache(RedisCacheConfig.PRODUCT_BEST_REVIEWS_SNS_CACHE_KEY)?.clear()
        redisCacheManager.getCache(RedisCacheConfig.PRODUCT_REVIEWS_CACHE_KEY)?.clear()
        redisCacheManager.getCache(RedisCacheConfig.PRODUCT_REVIEWS_SNS_CACHE_KEY)?.clear()
        redisCacheManager.getCache(RedisCacheConfig.PRODUCT_BASIC_PROD_INFOS_CACHE_KEY)?.clear()
        redisCacheManager.getCache(RedisCacheConfig.PRODUCT_BASIC_PROD_INFOS_SNS_CACHE_KEY)?.clear()
        redisCacheManager.getCache(RedisCacheConfig.PRODUCT_SATISFACTIONS_CACHE_KEY)?.clear()
        redisCacheManager.getCache(RedisCacheConfig.PRODUCT_SATISFACTION_RATES_CACHE_KEY)?.clear()
        redisCacheManager.getCache(RedisCacheConfig.PRODUCT_REVIEW_COUNTS_CACHE_KEY)?.clear()
        redisCacheManager.getCache(RedisCacheConfig.PRODUCT_PHOTO_REVIEW_COUNTS_CACHE_KEY)?.clear()
        redisCacheManager.getCache(RedisCacheConfig.PRODUCT_CATALOG_IDS_CACHE_KEY)?.clear()

        whenever(tbReviewRepository.searchByProdNo(any(), any(), any(), any(), any()))
                .thenReturn(List(3) { review20 })
        productService.getCachedBestReviews(BigInteger.ONE)

        whenever(tbReviewRepository.searchByProdNoSns(any(), any(), any(), any(), anyOrNull()))
                .thenReturn(List(5) { reviewSns })
        productSnsService.getCachedBestReviewsSns(BigInteger.ONE)

        whenever(tbReviewRepository.searchByProdNo(any(), any(), any(), any(), any()))
                .thenReturn(List(10) { review20 })
        productService.getCachedProductReviews(BigInteger.ONE)

        whenever(tbReviewRepository.searchByProdNoSns(any(), any(), any(), any(), anyOrNull()))
                .thenReturn(List(10) { reviewSns })
        productSnsService.bestPlusRecentReviews(BigInteger.ONE, 10)

        whenever(tbViewBasicProdInfoRepository.searchByProdNo(any()))
                .thenReturn(basicProdInfo)
        productService.getBasicProdInfo(BigInteger.ONE)

        whenever(tbViewBasicProdInfoRepository.searchByProdNoSns(any()))
                .thenReturn(basicProdInfo)
        productSnsService.getBasicProdInfoSns(BigInteger.ONE)

        whenever(tbReviewProdInfoRepository.avgSatisfactionByProdNo(any()))
                .thenReturn(5.0f)
        productSnsService.getSatisfaction(BigInteger.ONE)

        whenever(tbReviewRepository.avgSatisfactionPercentageByProdNo(any()))
                .thenReturn(PreSatisfactionRate(20, 20, 20, 20, 20))
        productSnsService.getSatisfactionRate(BigInteger.ONE)

        whenever(tbReviewProdInfoRepository.findReviewCountByProdNo(any()))
                .thenReturn(Long.MAX_VALUE)
        productSnsService.getTotalReviewCountByProductNo(BigInteger.ONE)

        whenever(tbReviewProdInfoRepository.findPhotoCountByProdNo(any()))
                .thenReturn(Long.MAX_VALUE)
        productService.getPhotoReviewCountByProductNo(BigInteger.ONE)

        whenever(wsinCtlgBuycdtSetProdMappingRepository.findByProdNoAndUseYnAndExposureUnitTypeNot(
                any(), any(), any()))
                .thenReturn(wsinCtlgBuycdtSetProdMapping)
        productSnsService.getCatalogId(BigInteger.ONE)
    }

    @Test
    fun testMessageCache() {
        redisCacheManager.getCache(RedisCacheConfig.MESSAGE_FOLLOW_KEY)?.clear()
        redisCacheManager.getCache(RedisCacheConfig.MESSAGE_NEW_FEED_KEY)?.clear()
        redisCacheManager.getCache(RedisCacheConfig.MESSAGE_REPLY_KEY)?.clear()
        redisCacheManager.getCache(RedisCacheConfig.MESSAGE_REVIEW_LIKE_KEY)?.clear()
        redisCacheManager.getCache(RedisCacheConfig.MESSAGE_REPLY_LIKE_KEY)?.clear()

        redisCacheManager.getCache(RedisCacheConfig.MESSAGE_FOLLOW_KEY)?.put(4294967295, 0)
        redisCacheManager.getCache(RedisCacheConfig.MESSAGE_NEW_FEED_KEY)?.put(4294967295, 0)
        redisCacheManager.getCache(RedisCacheConfig.MESSAGE_REPLY_KEY)?.put("4294967295-${BigInteger("18446744073709551615")}", 0)
        redisCacheManager.getCache(RedisCacheConfig.MESSAGE_REVIEW_LIKE_KEY)?.put("4294967295-${BigInteger("18446744073709551615")}", 0)
        redisCacheManager.getCache(RedisCacheConfig.MESSAGE_REPLY_LIKE_KEY)?.put("4294967295-${BigInteger("18446744073709551615")}", 0)
    }

    @Test
    fun testChannelCache() {
        redisCacheManager.getCache(RedisCacheConfig.CHANNEL_HASNEW_CACHE_KEY)?.clear()

        userServiceV4.putHasNewByMId(4294967295)
    }
}