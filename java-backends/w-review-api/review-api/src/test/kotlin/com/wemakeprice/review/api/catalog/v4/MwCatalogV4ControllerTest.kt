package com.wemakeprice.review.api.catalog.v4

import com.fasterxml.jackson.databind.ObjectMapper
import com.wemakeprice.green.web.client.header.WmpHeaderKey
import com.wemakeprice.review.DefaultObjectCreator
import com.wemakeprice.review.abstracts.ReviewControllerTestAbstract
import com.wemakeprice.review.abstracts.checkData
import com.wemakeprice.review.abstracts.checkSize
import com.wemakeprice.review.abstracts.doesNotExist
import com.wemakeprice.review.api.catalog.v4.dto.CatalogSearchFilter
import com.wemakeprice.review.common.constants.API_VERSION_4_1
import com.wemakeprice.review.common.enums.ApiLinkType
import com.wemakeprice.review.common.enums.ReviewSnsSortType
import com.wemakeprice.review.config.RedisCacheConfig
import com.wemakeprice.review.dao.mongo.entity.EpReview
import com.wemakeprice.review.dao.wmp_review.entity.TbReview
import com.wemakeprice.review.dao.wmp_review.entity.TbViewBasicMemberInfo
import com.wemakeprice.review.dao.wmp_review.entity.TbViewBasicProdInfo
import com.wemakeprice.review.dao.wmp_review.repository.*
import com.wemakeprice.review.dao.wsin.entity.BuycdtSet
import com.wemakeprice.review.dao.wsin.entity.CtlgWsProdMap
import com.wemakeprice.review.dao.wsin.repository.BuycdtSetRepository
import com.wemakeprice.review.dao.wsin.repository.CtlgWsProdMapRepository
import com.wemakeprice.review.lib.DF_GENERAL_DATETIME_PATTERN
import com.wemakeprice.review.lib.toDate
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.data.mongodb.core.ReactiveMongoTemplate
import org.springframework.data.redis.cache.RedisCacheManager
import org.springframework.http.HttpHeaders
import org.springframework.http.MediaType
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders
import org.springframework.test.web.servlet.result.MockMvcResultHandlers
import org.springframework.test.web.servlet.result.MockMvcResultMatchers
import java.math.BigInteger
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.*

internal class MwCatalogV4ControllerTest : ReviewControllerTestAbstract() {

    @Autowired
    private lateinit var tbUserRepository: TbUserRepository

    @Autowired
    private lateinit var tbViewBasicMemberInfoRepository: TbViewBasicMemberInfoRepository

    @Autowired
    private lateinit var tbViewBasicProdInfoRepository: TbViewBasicProdInfoRepository

    @Autowired
    private lateinit var wsinCtlgBuycdtSetProdMappingRepository: WsinCtlgBuycdtSetProdMappingRepository

    @Autowired
    private lateinit var tbReviewRepository: TbReviewRepository

    @Autowired
    private lateinit var tbReviewProdInfoRepository: TbReviewProdInfoRepository

    @Autowired
    private lateinit var ctlgWsProdMapRepository: CtlgWsProdMapRepository

    @Autowired
    private lateinit var buycdtSetRepository: BuycdtSetRepository

    @Autowired
    private lateinit var mongoTemplate: ReactiveMongoTemplate

    @Autowired
    private lateinit var redisCacheManager: RedisCacheManager

    private fun givenMember(mId: Long): TbViewBasicMemberInfo {
        tbUserRepository.save(DefaultObjectCreator.getTbUser.apply {
            this.mId = mId
        })

        return tbViewBasicMemberInfoRepository.save(DefaultObjectCreator.getTbViewBasicMemberInfo.apply {
            this.mId = mId
        })
    }

    private val getHeaders
        get() = HttpHeaders().apply {
            set(WmpHeaderKey.MID, "1111")
        }


    private fun givenProdAndCatalog(prodNo: BigInteger, catalogSeq: Long): TbViewBasicProdInfo {
        return tbViewBasicProdInfoRepository.save(DefaultObjectCreator.getTbViewBasicProdInfo.apply {
            this.prodNo = prodNo
        }).also {
            wsinCtlgBuycdtSetProdMappingRepository.save(DefaultObjectCreator.getWsinCtlgBuycdtSetProdMapping.apply {
                this.prodNo = prodNo
                this.ctlgSeq = catalogSeq
            })
        }
    }

    private val prefix = "/mw/catalog"

    @Before
    fun before() {
        clear()
    }

    @After
    fun after() {
        clear()
    }

    fun clear() {
        tbUserRepository.deleteAllInBatch()
        tbReviewRepository.deleteAllInBatch()
        tbViewBasicMemberInfoRepository.deleteAllInBatch()
        tbViewBasicProdInfoRepository.deleteAllInBatch()
        wsinCtlgBuycdtSetProdMappingRepository.deleteAllInBatch()
        tbReviewProdInfoRepository.deleteAllInBatch()
        mongoTemplate.dropCollection("ep_review").block()
        mongoTemplate.createCollection("ep_review").block()
        clearAllCache()
    }

    fun clearAllCache() {
        redisCacheManager.getCache(RedisCacheConfig.CATALOG_REVIEWS_CACHE_KEY)?.clear()
        redisCacheManager.getCache(RedisCacheConfig.CATALOG_SATISFACTION_RATES_CACHE_KEY)?.clear()
        redisCacheManager.getCache(RedisCacheConfig.CATALOG_REVIEW_COUNTS_CACHE_KEY)?.clear()
        redisCacheManager.getCache(RedisCacheConfig.CATALOG_PHOTO_REVIEW_COUNTS_CACHE_KEY)?.clear()
        redisCacheManager.getCache(RedisCacheConfig.CATALOG_BEST_REVIEWS_SNS_CACHE_KEY)?.clear()
        redisCacheManager.getCache(RedisCacheConfig.CATALOG_REVIEWS_SNS_CACHE_KEY)?.clear()
        redisCacheManager.getCache(RedisCacheConfig.CATALOG_IS_EXPOSE_REVIEWS_CACHE_KEY)?.clear()
    }

    fun createMongoData(prodString: String,
                        catalogSeq: BigInteger,
                        id: String,
                        productSatisfyLevel: Int,
                        registeredDate: Date? = null,
                        epProductNo: String? = null
    ): EpReview {
        val saveEpReview = EpReview(
                pipeId = "testPipe",
                reviewId = id,
                content = "TEST",
                reviewLink = "testLink",
                mallId = "mall1",
                mallReviewId = "111",
                productId = prodString,
                registeredTime = registeredDate ?: Date(),
                productSatisfyLevel = productSatisfyLevel,
                storeUserId = "T*E*S*T",
                mallName = "testMall",
                epProductNo = epProductNo ?: "testStorePid",
                isDeleted = false
        )

        mongoTemplate.insert(saveEpReview, "ep_review").block()

        buycdtSetRepository.save(BuycdtSet(
                buycdtSetSeq = null,
                ctlgSeq = catalogSeq,
                ctlgNm = "Test",
                dfltYn = "Y",
                naverMainType = "A"
        )).also {
            ctlgWsProdMapRepository.save(CtlgWsProdMap(
                    wsProdSeq = prodString,
                    buycdtSetSeq = it.buycdtSetSeq!!,
                    regId = "mongoTest",
                    regDt = Date(),
                    chgId = "mongoTest",
                    chgDt = Date(),
                    validDt = Date(),
                    validYn = "Y"
            ))
        }

        return saveEpReview
    }

    fun createReviewData(makeCount: Int,
                         prodNo: BigInteger,
                         mId: Long,
                         catalogSeq: Long,
                         satisfaction: Int
    ): MutableList<TbReview> {
        val reviewList = mutableListOf<TbReview>()

        for (i: Int in 1..makeCount) {
            reviewList.add(
                    DefaultObjectCreator.getTbReview.apply {
                        this.prodNo = prodNo
                        this.reviewMId = mId
                        this.orderSatisfaction = satisfaction
                        this.regDate = LocalDateTime.now().plusMinutes(i.toLong())
                                .format(DateTimeFormatter.ofPattern(DF_GENERAL_DATETIME_PATTERN))
                                .toDate()
                        this.totalSatisfaction = satisfaction * 2
                        this.content = reviewContent
                    })
        }
        tbReviewRepository.saveAll(reviewList)
        tbReviewProdInfoRepository.save(DefaultObjectCreator.getTbReviewProdInfo.apply {
            this.prodNo = prodNo
            this.totalReviewCount = reviewList.size
            this.originTotalReviewCount = reviewList.size
        })

        return reviewList
    }

    @Test
    fun `EP리뷰 + 위메프리뷰 조회(first page) - 최신순 & isIncludeEp = true`() {
        val mId = 1111L
        val prodNo = 1234.toBigInteger()
        val catalogSeq = 11L
        val catalogSearchFilter = CatalogSearchFilter(
                sortType = ReviewSnsSortType.RECENTLY,
                photoReviewOnly = false,
                isIncludeEp = true
        )
        val reviewList = createReviewData(8, prodNo, mId, catalogSeq, 5)
        givenMember(mId)
        givenProdAndCatalog(prodNo, catalogSeq)
        val epReview1 = createMongoData(prodNo.toString(), catalogSeq.toBigInteger(), "1", 4, epProductNo = "test1")
        val epReview2 = createMongoData(prodNo.toString(), catalogSeq.toBigInteger(), "2", 3, epProductNo = "test2")

        mvc.perform(MockMvcRequestBuilders.post("$prefix/$API_VERSION_4_1/{catalogId}/review/search", catalogSeq)
                            .headers(getHeaders)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(ObjectMapper().writeValueAsString(catalogSearchFilter)))
                .andExpect(MockMvcResultMatchers.status().isOk)
                .andDo(MockMvcResultHandlers.print())
                .checkData("reviewCount", 10)
                .checkData("lastReviewSeqWMP", reviewList.first().reviewSeq!!.toInt())
                .checkData("lastReviewSeqEP", "1")
                .checkData("reviews[0].link.type", ApiLinkType.PROD.toString())
                .checkData("reviews[0].link.value", "1234")
                .checkData("reviews[1].link.type", ApiLinkType.PROD.toString())
                .checkData("reviews[1].link.value", "1234")
                .checkData("reviews[8].link.type", ApiLinkType.FULL_WEBVIEW.toString()) //ep
                .checkData("reviews[8].link.value", epReview1.reviewLink) //ep
                .checkData("reviews[9].link.type", ApiLinkType.FULL_WEBVIEW.toString()) //ep
                .checkData("reviews[9].link.value", epReview2.reviewLink) //ep
                .checkSize("reviews", 10)
    }

    @Test
    fun `EP리뷰 + 위메프리뷰 조회 조회(first page) - 평점순 - 내림차순 & isIncludeEp = true`() {
        val mId = 1111L
        val prodNo = 1234.toBigInteger()
        val catalogSeq = 11L
        val catalogSearchFilter = CatalogSearchFilter(
                sortType = ReviewSnsSortType.HIGHER_SATISFACTION,
                photoReviewOnly = false,
                isIncludeEp = true
        )
        val reviewList = createReviewData(8, prodNo, mId, catalogSeq, 5)
        givenMember(mId)
        givenProdAndCatalog(prodNo, catalogSeq)
        val epReview1 = createMongoData(prodNo.toString(), catalogSeq.toBigInteger(), "1", 4, epProductNo = "test1")
        val epReview2 = createMongoData(prodNo.toString(), catalogSeq.toBigInteger(), "2", 3, epProductNo = "test2")


        mvc.perform(MockMvcRequestBuilders.post("$prefix/$API_VERSION_4_1/{catalogId}/review/search", catalogSeq)
                            .headers(getHeaders)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(ObjectMapper().writeValueAsString(catalogSearchFilter)))
                .andExpect(MockMvcResultMatchers.status().isOk)
                .andDo(MockMvcResultHandlers.print())
                .checkData("reviewCount", 10)
                .checkData("lastReviewSeqWMP", reviewList.first().reviewSeq!!.toInt())
                .checkData("lastReviewSeqEP", "2")
                .checkData("reviews[0].link.type", ApiLinkType.PROD.toString())
                .checkData("reviews[0].link.value", "1234")
                .checkData("reviews[2].link.type", ApiLinkType.PROD.toString())
                .checkData("reviews[2].link.value", "1234")
                .checkData("reviews[8].link.type", ApiLinkType.FULL_WEBVIEW.toString()) //ep
                .checkData("reviews[8].link.value", epReview1.reviewLink) //ep
                .checkData("reviews[9].link.type", ApiLinkType.FULL_WEBVIEW.toString()) //ep
                .checkData("reviews[9].link.value", epReview2.reviewLink) //ep
                .checkSize("reviews", 10)
    }

    @Test
    fun `EP리뷰 + 위메프리뷰 조회(first page) - 평점순 - 오름차순 & isIncludeEp = true`() {
        val mId = 1111L
        val prodNo = 1234.toBigInteger()
        val catalogSeq = 11L
        val catalogSearchFilter = CatalogSearchFilter(
                sortType = ReviewSnsSortType.LOWER_SATISFACTION,
                photoReviewOnly = false,
                isIncludeEp = true
        )
        val reviewList = createReviewData(8, prodNo, mId, catalogSeq, 5)
        givenMember(mId)
        givenProdAndCatalog(prodNo, catalogSeq)
        val epReview1 = createMongoData(prodNo.toString(), catalogSeq.toBigInteger(), "1", 4, epProductNo = "test1")
        val epReview2 = createMongoData(prodNo.toString(), catalogSeq.toBigInteger(), "2", 3, epProductNo = "test2")

        mvc.perform(MockMvcRequestBuilders.post("$prefix/$API_VERSION_4_1/{catalogId}/review/search", catalogSeq)
                            .headers(getHeaders)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(ObjectMapper().writeValueAsString(catalogSearchFilter)))
                .andExpect(MockMvcResultMatchers.status().isOk)
                .andDo(MockMvcResultHandlers.print())
                .checkData("reviewCount", 10)
                .checkData("lastReviewSeqWMP", reviewList.first().reviewSeq!!.toInt())
                .checkData("lastReviewSeqEP", "1")
                .checkData("reviews[3].link.type", ApiLinkType.PROD.toString())
                .checkData("reviews[3].link.value", "1234")
                .checkData("reviews[9].link.type", ApiLinkType.PROD.toString())
                .checkData("reviews[9].link.value", "1234")
                .checkData("reviews[0].link.type", ApiLinkType.FULL_WEBVIEW.toString()) //ep
                .checkData("reviews[0].link.value", epReview1.reviewLink) //ep
                .checkData("reviews[1].link.type", ApiLinkType.FULL_WEBVIEW.toString()) //ep
                .checkData("reviews[1].link.value", epReview2.reviewLink) //ep
                .checkSize("reviews", 10)
    }

    @Test
    fun `EP리뷰 + 위메프리뷰 조회(next page) - 최신순 & isIncludeEp = true`() {
        val mId = 1111L
        val prodNo = 1234.toBigInteger()
        val catalogSeq = 11L
        val reviewList = createReviewData(7, prodNo, mId, catalogSeq, 5)
        val catalogSearchFilter = CatalogSearchFilter(
                sortType = ReviewSnsSortType.RECENTLY,
                photoReviewOnly = false,
                lastReviewSeqEP = 20.toString(),
                lastReviewSeqWMP = reviewList[3].reviewSeq,
                lastCommonInfo = LocalDateTime.now().plusDays(20).toDate().time,
                isIncludeEp = true
        )
        givenMember(mId)
        givenProdAndCatalog(prodNo, catalogSeq)
        val epReview1 = createMongoData(prodNo.toString(), catalogSeq.toBigInteger(), "5", 4, epProductNo = "test1")
        val epReview2 = createMongoData(prodNo.toString(), catalogSeq.toBigInteger(), "6", 5, epProductNo = "test2")
        val epReview3 = createMongoData(prodNo.toString(), catalogSeq.toBigInteger(), "7", 5, epProductNo = "test3")

        mvc.perform(MockMvcRequestBuilders.post("$prefix/$API_VERSION_4_1/{catalogId}/review/search", catalogSeq)
                            .headers(getHeaders)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(ObjectMapper().writeValueAsString(catalogSearchFilter)))
                .andExpect(MockMvcResultMatchers.status().isOk)
                .andDo(MockMvcResultHandlers.print())
                .checkData("reviewCount", 10)
                .checkData("lastReviewSeqWMP", reviewList[0].reviewSeq!!.toInt())
                .checkData("lastReviewSeqEP", "5")
                .checkData("reviews[0].link.type", ApiLinkType.PROD.toString())
                .checkData("reviews[0].link.value", "1234")
                .checkData("reviews[2].link.type", ApiLinkType.PROD.toString())
                .checkData("reviews[2].link.value", "1234")
                .checkData("reviews[3].link.type", ApiLinkType.FULL_WEBVIEW.toString()) //ep
                .checkData("reviews[3].link.value", epReview1.reviewLink) //ep
                .checkData("reviews[4].link.type", ApiLinkType.FULL_WEBVIEW.toString()) //ep
                .checkData("reviews[4].link.value", epReview2.reviewLink) //ep
                .checkData("reviews[5].link.type", ApiLinkType.FULL_WEBVIEW.toString()) //ep
                .checkData("reviews[5].link.value", epReview3.reviewLink) //ep
                .checkSize("reviews", 6)
    }

    @Test
    fun `EP리뷰 + 위메프리뷰 조회(next page) - 평점순 - 내림차순 & isIncludeEp = true`() {
        val mId = 1111L
        val prodNo = 1234.toBigInteger()
        val catalogSeq = 11L
        val reviewList = createReviewData(8, prodNo, mId, catalogSeq, 4)
        val catalogSearchFilter = CatalogSearchFilter(
                sortType = ReviewSnsSortType.HIGHER_SATISFACTION,
                photoReviewOnly = false,
                lastReviewSeqEP = 2.toString(),
                lastReviewSeqWMP = reviewList.get(3).reviewSeq,
                lastCommonInfo = 5L,
                isIncludeEp = true
        )
        givenMember(mId)
        givenProdAndCatalog(prodNo, catalogSeq)

        val epReview1 = createMongoData(prodNo.toString(), catalogSeq.toBigInteger(), "5", 4, epProductNo = "test1")
        val epReview2 = createMongoData(prodNo.toString(), catalogSeq.toBigInteger(), "6", 3, epProductNo = "test2")

        mvc.perform(MockMvcRequestBuilders.post("$prefix/$API_VERSION_4_1/{catalogId}/review/search", catalogSeq)
                            .headers(getHeaders)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(ObjectMapper().writeValueAsString(catalogSearchFilter)))
                .andExpect(MockMvcResultMatchers.status().isOk)
                .andDo(MockMvcResultHandlers.print())
                .checkData("reviewCount", 10)
                .checkData("lastReviewSeqWMP", reviewList.first().reviewSeq!!.toInt())
                .checkData("lastReviewSeqEP", "6")
                .checkData("reviews[1].link.type", ApiLinkType.PROD.toString())
                .checkData("reviews[1].link.value", "1234")
                .checkData("reviews[4].link.type", ApiLinkType.PROD.toString())
                .checkData("reviews[4].link.value", "1234")
                .checkData("reviews[0].link.type", ApiLinkType.FULL_WEBVIEW.toString()) //ep
                .checkData("reviews[0].link.value", epReview1.reviewLink) //ep
                .checkData("reviews[9].link.type", ApiLinkType.FULL_WEBVIEW.toString()) //ep
                .checkData("reviews[9].link.value", epReview2.reviewLink) //ep
                .checkSize("reviews", 10)
    }

    @Test
    fun `EP리뷰 + 위메프리뷰 조회(next page) - 평점순 - 오름차순 & isIncludeEp = true`() {
        val mId = 1111L
        val prodNo = 1234.toBigInteger()
        val catalogSeq = 11L
        val reviewList = createReviewData(8, prodNo, mId, catalogSeq, 3)
        val catalogSearchFilter = CatalogSearchFilter(
                sortType = ReviewSnsSortType.LOWER_SATISFACTION,
                photoReviewOnly = false,
                lastReviewSeqEP = 2.toString(),
                lastReviewSeqWMP = reviewList.get(3).reviewSeq,
                lastCommonInfo = 3L,
                isIncludeEp = true
        )
        givenMember(mId)
        givenProdAndCatalog(prodNo, catalogSeq)
        val epReview1 = createMongoData(prodNo.toString(), catalogSeq.toBigInteger(), "5", 4, epProductNo = "test1")
        val epReview2 = createMongoData(prodNo.toString(), catalogSeq.toBigInteger(), "6", 3, epProductNo = "test2")
        val epReview3 = createMongoData(prodNo.toString(), catalogSeq.toBigInteger(), "7", 3, epProductNo = "test3")
        val epReview4 = createMongoData(prodNo.toString(), catalogSeq.toBigInteger(), "8", 5, epProductNo = "test4")
        val epReview5 = createMongoData(prodNo.toString(), catalogSeq.toBigInteger(), "9", 4, epProductNo = "test5")

        mvc.perform(MockMvcRequestBuilders.post("$prefix/$API_VERSION_4_1/{catalogId}/review/search", catalogSeq)
                            .headers(getHeaders)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(ObjectMapper().writeValueAsString(catalogSearchFilter)))
                .andExpect(MockMvcResultMatchers.status().isOk)
                .andDo(MockMvcResultHandlers.print())
                .checkData("reviewCount", 13)
                .checkData("lastReviewSeqWMP", reviewList.first().reviewSeq!!.toInt())
                .checkData("lastReviewSeqEP", "8")
                .checkData("reviews[1].link.type", ApiLinkType.PROD.toString())
                .checkData("reviews[1].link.value", "1234")
                .checkData("reviews[2].link.type", ApiLinkType.PROD.toString())
                .checkData("reviews[2].link.value", "1234")
                .checkData("reviews[3].link.type", ApiLinkType.FULL_WEBVIEW.toString()) //ep
                .checkData("reviews[3].link.value", epReview4.reviewLink) //ep
                .checkData("reviews[4].link.type", ApiLinkType.FULL_WEBVIEW.toString()) //ep
                .checkData("reviews[4].link.value", epReview1.reviewLink) //ep
                .checkData("reviews[5].link.type", ApiLinkType.FULL_WEBVIEW.toString()) //ep
                .checkData("reviews[5].link.value", epReview5.reviewLink) //ep
                .checkSize("reviews", 6)
    }

    @Test
    fun `위메프리뷰 조회(first page) - 최신순 & isIncludeEp = true`() {
        val mId = 1111L
        val prodNo = 1234.toBigInteger()
        val catalogSeq = 11L
        val catalogSearchFilter = CatalogSearchFilter(
                sortType = ReviewSnsSortType.RECENTLY,
                photoReviewOnly = false,
                isIncludeEp = true
        )
        val reviewList = createReviewData(8, prodNo, mId, catalogSeq, 5)
        givenMember(mId)
        givenProdAndCatalog(prodNo, catalogSeq)

        mvc.perform(MockMvcRequestBuilders.post("$prefix/$API_VERSION_4_1/{catalogId}/review/search", catalogSeq)
                            .headers(getHeaders)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(ObjectMapper().writeValueAsString(catalogSearchFilter)))
                .andExpect(MockMvcResultMatchers.status().isOk)
                .andDo(MockMvcResultHandlers.print())
                .checkData("reviewCount", 8)
                .checkData("lastReviewSeqWMP", reviewList.first().reviewSeq!!.toInt())
                .checkData("reviews[1].link.type", ApiLinkType.PROD.toString())
                .checkData("reviews[1].link.value", "1234")
                .checkData("reviews[2].link.type", ApiLinkType.PROD.toString())
                .checkData("reviews[2].link.value", "1234")
                .checkData("lastReviewSeqEP", "-1")
                .checkSize("reviews", 8)
    }


    @Test
    fun `위메프리뷰 조회(first page) - 평점순 - 내림차순 & isIncludeEp = true`() {
        val mId = 1111L
        val prodNo = 1234.toBigInteger()
        val catalogSeq = 11L
        val catalogSearchFilter = CatalogSearchFilter(
                sortType = ReviewSnsSortType.HIGHER_SATISFACTION,
                photoReviewOnly = false,
                isIncludeEp = true
        )
        val reviewList = createReviewData(8, prodNo, mId, catalogSeq, 5)
        givenMember(mId)
        givenProdAndCatalog(prodNo, catalogSeq)

        mvc.perform(MockMvcRequestBuilders.post("$prefix/$API_VERSION_4_1/{catalogId}/review/search", catalogSeq)
                            .headers(getHeaders)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(ObjectMapper().writeValueAsString(catalogSearchFilter)))
                .andExpect(MockMvcResultMatchers.status().isOk)
                .andDo(MockMvcResultHandlers.print())
                .checkData("reviewCount", 8)
                .checkData("lastReviewSeqWMP", reviewList.first().reviewSeq!!.toInt())
                .checkData("reviews[1].link.type", ApiLinkType.PROD.toString())
                .checkData("reviews[1].link.value", "1234")
                .checkData("reviews[2].link.type", ApiLinkType.PROD.toString())
                .checkData("reviews[2].link.value", "1234")
                .checkData("lastReviewSeqEP", "-1")
                .checkSize("reviews", 8)
    }

    @Test
    fun `위메프리뷰 조회(first page) - 평점순 - 오름차순 & isIncludeEp = true`() {
        val mId = 1111L
        val prodNo = 1234.toBigInteger()
        val catalogSeq = 11L
        val catalogSearchFilter = CatalogSearchFilter(
                sortType = ReviewSnsSortType.LOWER_SATISFACTION,
                photoReviewOnly = false,
                isIncludeEp = true
        )
        val reviewList = createReviewData(9, prodNo, mId, catalogSeq, 5)
        givenMember(mId)
        givenProdAndCatalog(prodNo, catalogSeq)

        mvc.perform(MockMvcRequestBuilders.post("$prefix/$API_VERSION_4_1/{catalogId}/review/search", catalogSeq)
                            .headers(getHeaders)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(ObjectMapper().writeValueAsString(catalogSearchFilter)))
                .andExpect(MockMvcResultMatchers.status().isOk)
                .andDo(MockMvcResultHandlers.print())
                .checkData("reviewCount", 9)
                .checkData("lastReviewSeqWMP", reviewList.first().reviewSeq!!.toInt())
                .checkData("lastReviewSeqEP", "-1")
                .checkData("reviews[1].link.type", ApiLinkType.PROD.toString())
                .checkData("reviews[1].link.value", "1234")
                .checkData("reviews[2].link.type", ApiLinkType.PROD.toString())
                .checkData("reviews[2].link.value", "1234")
                .checkData("lastReviewSeqEP", "-1")
                .checkSize("reviews", 9)
    }

    @Test
    fun `위메프리뷰 조회(next page) - 최신순 & isIncludeEp = true`() {
        val mId = 1111L
        val prodNo = 1234.toBigInteger()
        val catalogSeq = 11L
        val reviewList = createReviewData(9, prodNo, mId, catalogSeq, 5)
        val catalogSearchFilter = CatalogSearchFilter(
                sortType = ReviewSnsSortType.RECENTLY,
                photoReviewOnly = false,
                lastReviewSeqWMP = reviewList[3].reviewSeq,
                lastCommonInfo = LocalDateTime.now().plusDays(20).toDate().time,
                isIncludeEp = true
        )
        givenMember(mId)
        givenProdAndCatalog(prodNo, catalogSeq)

        mvc.perform(MockMvcRequestBuilders.post("$prefix/$API_VERSION_4_1/{catalogId}/review/search", catalogSeq)
                            .headers(getHeaders)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(ObjectMapper().writeValueAsString(catalogSearchFilter)))
                .andExpect(MockMvcResultMatchers.status().isOk)
                .andDo(MockMvcResultHandlers.print())
                .checkData("reviewCount", 9)
                .checkData("lastReviewSeqWMP", reviewList[0].reviewSeq!!.toInt())
                .checkData("reviews[1].link.type", ApiLinkType.PROD.toString())
                .checkData("reviews[1].link.value", "1234")
                .checkData("reviews[2].link.type", ApiLinkType.PROD.toString())
                .checkData("reviews[2].link.value", "1234")
                .checkData("lastReviewSeqEP", "-1")
                .checkSize("reviews", 3)
    }

    @Test
    fun `위메프리뷰 조회(next page) - 평점순 - 내림차순 & isIncludeEp = true`() {
        val mId = 1111L
        val prodNo = 1234.toBigInteger()
        val catalogSeq = 11L
        val reviewList = createReviewData(8, prodNo, mId, catalogSeq, 4)
        val catalogSearchFilter = CatalogSearchFilter(
                sortType = ReviewSnsSortType.HIGHER_SATISFACTION,
                photoReviewOnly = false,
                lastReviewSeqWMP = reviewList.get(3).reviewSeq,
                lastCommonInfo = 5L,
                isIncludeEp = true
        )
        givenMember(mId)
        givenProdAndCatalog(prodNo, catalogSeq)

        mvc.perform(MockMvcRequestBuilders.post("$prefix/$API_VERSION_4_1/{catalogId}/review/search", catalogSeq)
                            .headers(getHeaders)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(ObjectMapper().writeValueAsString(catalogSearchFilter)))
                .andExpect(MockMvcResultMatchers.status().isOk)
                .andDo(MockMvcResultHandlers.print())
                .checkData("reviewCount", 8)
                .checkData("lastReviewSeqWMP", reviewList.first().reviewSeq!!.toInt())
                .checkData("lastReviewSeqEP", "-1")
                .checkSize("reviews", 8)
    }

    @Test
    fun `위메프리뷰 조회(next page) - 평점순 - 오름차순 & isIncludeEp = true`() {
        val mId = 1111L
        val prodNo = 1234.toBigInteger()
        val catalogSeq = 11L
        val reviewList = createReviewData(11, prodNo, mId, catalogSeq, 5)
        val catalogSearchFilter = CatalogSearchFilter(
                sortType = ReviewSnsSortType.LOWER_SATISFACTION,
                photoReviewOnly = false,
                lastReviewSeqWMP = reviewList.get(3).reviewSeq,
                lastCommonInfo = 5L,
                isIncludeEp = true
        )
        givenMember(mId)
        givenProdAndCatalog(prodNo, catalogSeq)

        mvc.perform(MockMvcRequestBuilders.post("$prefix/$API_VERSION_4_1/{catalogId}/review/search", catalogSeq)
                            .headers(getHeaders)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(ObjectMapper().writeValueAsString(catalogSearchFilter)))
                .andExpect(MockMvcResultMatchers.status().isOk)
                .andDo(MockMvcResultHandlers.print())
                .checkData("reviewCount", 11)
                .checkData("lastReviewSeqWMP", reviewList.first().reviewSeq!!.toInt())
                .checkData("reviews[1].link.type", ApiLinkType.PROD.toString())
                .checkData("reviews[1].link.value", "1234")
                .checkData("reviews[2].link.type", ApiLinkType.PROD.toString())
                .checkData("reviews[2].link.value", "1234")
                .checkData("lastReviewSeqEP", "-1")
                .checkSize("reviews", 3)
    }

    @Test
    fun `EP리뷰 조회(first page) - 최신순 & isIncludeEp = true`() {
        val mId = 1111L
        val prodNo = 1234.toBigInteger()
        val catalogSeq = 11L
        val catalogSearchFilter = CatalogSearchFilter(
                sortType = ReviewSnsSortType.RECENTLY,
                photoReviewOnly = false,
                isIncludeEp = true
        )
        givenMember(mId)
        givenProdAndCatalog(prodNo, catalogSeq)

        val epReview1 = createMongoData(prodNo.toString(), catalogSeq.toBigInteger(), "1", 4, epProductNo = "test1")
        val epReview2 = createMongoData(prodNo.toString(), catalogSeq.toBigInteger(), "2", 3, epProductNo = "test2")
        val epReview3 = createMongoData(prodNo.toString(), catalogSeq.toBigInteger(), "3", 3, epProductNo = "test3")
        val epReview4 = createMongoData(prodNo.toString(), catalogSeq.toBigInteger(), "4", 3, epProductNo = "test4")
        val epReview5 = createMongoData(prodNo.toString(), catalogSeq.toBigInteger(), "5", 3, epProductNo = "test5")

        mvc.perform(MockMvcRequestBuilders.post("$prefix/$API_VERSION_4_1/{catalogId}/review/search", catalogSeq)
                            .headers(getHeaders)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(ObjectMapper().writeValueAsString(catalogSearchFilter)))
                .andExpect(MockMvcResultMatchers.status().isOk)
                .andDo(MockMvcResultHandlers.print())
                .checkData("reviewCount", 5)
                .checkData("lastReviewSeqEP", "1")
                .checkData("reviews[0].link.type", ApiLinkType.FULL_WEBVIEW.toString()) //ep
                .checkData("reviews[0].link.value", epReview1.reviewLink) //ep
                .checkData("reviews[1].link.type", ApiLinkType.FULL_WEBVIEW.toString()) //ep
                .checkData("reviews[1].link.value", epReview1.reviewLink) //ep
                .checkData("reviews[2].link.type", ApiLinkType.FULL_WEBVIEW.toString()) //ep
                .checkData("reviews[2].link.value", epReview2.reviewLink) //ep
                .checkData("reviews[4].link.type", ApiLinkType.FULL_WEBVIEW.toString()) //ep
                .checkData("reviews[4].link.value", epReview5.reviewLink) //ep
                .checkData("lastReviewSeqWMP", -1)
                .checkSize("reviews", 5)
    }

    @Test
    fun `EP리뷰 조회(first page) - 평점순 - 내림차순 & isIncludeEp = true`() {
        val mId = 1111L
        val prodNo = 1234.toBigInteger()
        val catalogSeq = 11L
        val catalogSearchFilter = CatalogSearchFilter(
                sortType = ReviewSnsSortType.HIGHER_SATISFACTION,
                photoReviewOnly = false,
                isIncludeEp = true
        )
        givenMember(mId)
        givenProdAndCatalog(prodNo, catalogSeq)
        val epReview1 = createMongoData(prodNo.toString(), catalogSeq.toBigInteger(), "1", 4, epProductNo = "test1")
        val epReview2 = createMongoData(prodNo.toString(), catalogSeq.toBigInteger(), "2", 3, epProductNo = "test2")
        val epReview3 = createMongoData(prodNo.toString(), catalogSeq.toBigInteger(), "3", 2, epProductNo = "test3")
        val epReview4 = createMongoData(prodNo.toString(), catalogSeq.toBigInteger(), "4", 1, epProductNo = "test4")

        mvc.perform(MockMvcRequestBuilders.post("$prefix/$API_VERSION_4_1/{catalogId}/review/search", catalogSeq)
                            .headers(getHeaders)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(ObjectMapper().writeValueAsString(catalogSearchFilter)))
                .andExpect(MockMvcResultMatchers.status().isOk)
                .andDo(MockMvcResultHandlers.print())
                .checkData("reviewCount", 4)
                .checkData("lastReviewSeqEP", "4")
                .checkData("lastReviewSeqWMP", -1)
                .checkData("reviews[0].link.type", ApiLinkType.FULL_WEBVIEW.toString()) //ep
                .checkData("reviews[0].link.value", epReview4.reviewLink) //ep
                .checkData("reviews[1].link.type", ApiLinkType.FULL_WEBVIEW.toString()) //ep
                .checkData("reviews[1].link.value", epReview3.reviewLink) //ep
                .checkData("reviews[2].link.type", ApiLinkType.FULL_WEBVIEW.toString()) //ep
                .checkData("reviews[2].link.value", epReview2.reviewLink) //ep
                .checkData("reviews[3].link.type", ApiLinkType.FULL_WEBVIEW.toString()) //ep
                .checkData("reviews[3].link.value", epReview1.reviewLink) //ep
                .checkSize("reviews", 4)
    }

    @Test
    fun `EP리뷰 조회(first page) - 평점순 - 오름차순 & isIncludeEp = true`() {
        val mId = 1111L
        val prodNo = 1234.toBigInteger()
        val catalogSeq = 11L
        val catalogSearchFilter = CatalogSearchFilter(
                sortType = ReviewSnsSortType.LOWER_SATISFACTION,
                photoReviewOnly = false,
                isIncludeEp = true
        )
        givenMember(mId)
        givenProdAndCatalog(prodNo, catalogSeq)
        val epReview1 = createMongoData(prodNo.toString(), catalogSeq.toBigInteger(), "1", 4, epProductNo = "test1")
        val epReview2 = createMongoData(prodNo.toString(), catalogSeq.toBigInteger(), "2", 5, epProductNo = "test2")
        val epReview3 = createMongoData(prodNo.toString(), catalogSeq.toBigInteger(), "3", 3, epProductNo = "test3")
        val epReview4 = createMongoData(prodNo.toString(), catalogSeq.toBigInteger(), "4", 2, epProductNo = "test4")
        val epReview5 = createMongoData(prodNo.toString(), catalogSeq.toBigInteger(), "5", 1, epProductNo = "test5")

        mvc.perform(MockMvcRequestBuilders.post("$prefix/$API_VERSION_4_1/{catalogId}/review/search", catalogSeq)
                            .headers(getHeaders)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(ObjectMapper().writeValueAsString(catalogSearchFilter)))
                .andExpect(MockMvcResultMatchers.status().isOk)
                .andDo(MockMvcResultHandlers.print())
                .checkData("reviewCount", 5)
                .checkData("lastReviewSeqEP", "2")
                .checkData("reviews[0].link.type", ApiLinkType.FULL_WEBVIEW.toString()) //ep
                .checkData("reviews[0].link.value", epReview1.reviewLink) //ep
                .checkData("reviews[1].link.type", ApiLinkType.FULL_WEBVIEW.toString()) //ep
                .checkData("reviews[1].link.value", epReview2.reviewLink) //ep
                .checkData("reviews[2].link.type", ApiLinkType.FULL_WEBVIEW.toString()) //ep
                .checkData("reviews[2].link.value", epReview3.reviewLink) //ep
                .checkData("reviews[3].link.type", ApiLinkType.FULL_WEBVIEW.toString()) //ep
                .checkData("reviews[3].link.value", epReview4.reviewLink) //ep
                .checkData("reviews[4].link.type", ApiLinkType.FULL_WEBVIEW.toString()) //ep
                .checkData("reviews[4].link.value", epReview5.reviewLink) //ep
                .checkData("lastReviewSeqWMP", -1)
                .checkSize("reviews", 5)
    }

    @Test
    fun `EP리뷰 조회(next page) - 최신순 & isIncludeEp = true`() {
        val mId = 1111L
        val prodNo = 1234.toBigInteger()
        val catalogSeq = 11L
        val catalogSearchFilter = CatalogSearchFilter(
                sortType = ReviewSnsSortType.RECENTLY,
                photoReviewOnly = false,
                lastReviewSeqEP = 20.toString(),
                lastCommonInfo = LocalDateTime.now().plusDays(20).toDate().time,
                isIncludeEp = true
        )
        givenMember(mId)
        givenProdAndCatalog(prodNo, catalogSeq)
        val epReview1 = createMongoData(prodNo.toString(), catalogSeq.toBigInteger(), "5", 4, epProductNo = "test1")
        val epReview2 = createMongoData(prodNo.toString(), catalogSeq.toBigInteger(), "6", 3, epProductNo = "test2")
        val epReview3 = createMongoData(prodNo.toString(), catalogSeq.toBigInteger(), "7", 3, epProductNo = "test3")


        mvc.perform(MockMvcRequestBuilders.post("$prefix/$API_VERSION_4_1/{catalogId}/review/search", catalogSeq)
                            .headers(getHeaders)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(ObjectMapper().writeValueAsString(catalogSearchFilter)))
                .andExpect(MockMvcResultMatchers.status().isOk)
                .andDo(MockMvcResultHandlers.print())
                .checkData("reviewCount", 3)
                .checkData("lastReviewSeqEP", "5")
                .checkData("reviews[0].link.type", ApiLinkType.FULL_WEBVIEW.toString()) //ep
                .checkData("reviews[0].link.value", epReview3.reviewLink) //ep
                .checkData("reviews[1].link.type", ApiLinkType.FULL_WEBVIEW.toString()) //ep
                .checkData("reviews[1].link.value", epReview2.reviewLink) //ep
                .checkData("reviews[2].link.type", ApiLinkType.FULL_WEBVIEW.toString()) //ep
                .checkData("reviews[2].link.value", epReview1.reviewLink) //ep
                .checkData("lastReviewSeqWMP", -1)
                .checkSize("reviews", 3)
    }

    @Test
    fun `EP리뷰 조회(next page) - 평점순 - 내림차순 & isIncludeEp = true`() {
        val mId = 1111L
        val prodNo = 1234.toBigInteger()
        val catalogSeq = 11L
        val catalogSearchFilter = CatalogSearchFilter(
                sortType = ReviewSnsSortType.HIGHER_SATISFACTION,
                photoReviewOnly = false,
                lastReviewSeqEP = 2.toString(),
                lastCommonInfo = 5L,
                isIncludeEp = true
        )
        givenMember(mId)
        givenProdAndCatalog(prodNo, catalogSeq)

        val epReview1 = createMongoData(prodNo.toString(), catalogSeq.toBigInteger(), "5", 4, epProductNo = "test1")
        val epReview2 = createMongoData(prodNo.toString(), catalogSeq.toBigInteger(), "6", 3, epProductNo = "test2")

        mvc.perform(MockMvcRequestBuilders.post("$prefix/$API_VERSION_4_1/{catalogId}/review/search", catalogSeq)
                            .headers(getHeaders)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(ObjectMapper().writeValueAsString(catalogSearchFilter)))
                .andExpect(MockMvcResultMatchers.status().isOk)
                .andDo(MockMvcResultHandlers.print())
                .checkData("reviewCount", 2)
                .checkData("lastReviewSeqEP", "6")
                .checkData("lastReviewSeqWMP", -1)
                .checkData("reviews[0].link.type", ApiLinkType.FULL_WEBVIEW.toString()) //ep
                .checkData("reviews[0].link.value", epReview2.reviewLink) //ep
                .checkData("reviews[1].link.type", ApiLinkType.FULL_WEBVIEW.toString()) //ep
                .checkData("reviews[1].link.value", epReview1.reviewLink) //ep
                .checkSize("reviews", 2)
    }

    @Test
    fun `EP리뷰 조회(next page) - 평점순 - 오름차순 & isIncludeEp = true`() {
        val mId = 1111L
        val prodNo = 1234.toBigInteger()
        val catalogSeq = 11L
        val catalogSearchFilter = CatalogSearchFilter(
                sortType = ReviewSnsSortType.LOWER_SATISFACTION,
                photoReviewOnly = false,
                lastReviewSeqEP = 2.toString(),
                lastCommonInfo = 3L,
                isIncludeEp = true
        )
        givenMember(mId)
        givenProdAndCatalog(prodNo, catalogSeq)

        val epReview1 = createMongoData(prodNo.toString(), catalogSeq.toBigInteger(), "5", 5, epProductNo = "test1")
        val epReview2 = createMongoData(prodNo.toString(), catalogSeq.toBigInteger(), "6", 3, epProductNo = "test2")
        val epReview3 = createMongoData(prodNo.toString(), catalogSeq.toBigInteger(), "7", 3, epProductNo = "test3")
        val epReview4 = createMongoData(prodNo.toString(), catalogSeq.toBigInteger(), "8", 5, epProductNo = "test4")
        val epReview5 = createMongoData(prodNo.toString(), catalogSeq.toBigInteger(), "9", 4, epProductNo = "test5")

        mvc.perform(MockMvcRequestBuilders.post("$prefix/$API_VERSION_4_1/{catalogId}/review/search", catalogSeq)
                            .headers(getHeaders)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(ObjectMapper().writeValueAsString(catalogSearchFilter)))
                .andExpect(MockMvcResultMatchers.status().isOk)
                .andDo(MockMvcResultHandlers.print())
                .checkData("reviewCount", 5)
                .checkData("lastReviewSeqEP", "5")
                .checkData("reviews[0].link.type", ApiLinkType.FULL_WEBVIEW.toString()) //ep
                .checkData("reviews[0].link.value", epReview5.reviewLink) //ep
                .checkData("reviews[1].link.type", ApiLinkType.FULL_WEBVIEW.toString()) //ep
                .checkData("reviews[1].link.value", epReview4.reviewLink) //ep
                .checkData("reviews[2].link.type", ApiLinkType.FULL_WEBVIEW.toString()) //ep
                .checkData("reviews[2].link.value", epReview1.reviewLink) //ep
                .checkData("lastReviewSeqWMP", -1)
                .checkSize("reviews", 3)
    }


    @Test
    fun `search, EP조회 - 최신순 (registered_date 시분초) & isIncludeEp = true`() {
        val mId = 1111L
        val prodNo = 1234.toBigInteger()
        val catalogSeq = 11L

        val registeredDate = listOf("2022-10-17 00:00:11".toDate(),
                                    "2022-10-17 00:00:12".toDate(),
                                    "2022-10-17 00:00:13".toDate(),
                                    "2022-10-17 00:00:14".toDate(),
                                    "2022-10-17 00:00:15".toDate(),
                                    "2022-10-17 00:00:16".toDate(),
                                    "2022-10-17 00:00:17".toDate(),
                                    "2022-10-17 00:00:18".toDate(),
                                    "2022-10-17 00:00:19".toDate(),
                                    "2022-10-17 00:00:20".toDate(),
                                    "2022-10-17 00:00:21".toDate(),
                                    "2022-10-17 00:00:22".toDate())

        var catalogSearchFilter = CatalogSearchFilter(
                sortType = ReviewSnsSortType.RECENTLY,
                photoReviewOnly = false,
                lastReviewSeqEP = registeredDate.lastIndex.toString(),
                lastCommonInfo = registeredDate.get(registeredDate.lastIndex).time,
                limit = 5,
                isIncludeEp = true
        )
        givenMember(mId)
        givenProdAndCatalog(prodNo, catalogSeq)

        for (i in 1..registeredDate.size) {
            createMongoData(prodNo.toString(), catalogSeq.toBigInteger(), i.toString(), 4, registeredDate.get(i - 1))
        }

        mvc.perform(MockMvcRequestBuilders.post("$prefix/$API_VERSION_4_1/{catalogId}/review/search", catalogSeq)
                            .headers(getHeaders)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(ObjectMapper().writeValueAsString(catalogSearchFilter)))
                .andExpect(MockMvcResultMatchers.status().isOk)
                .andDo(MockMvcResultHandlers.print())
                .checkData("reviewCount", 12)
                .checkData("lastReviewSeqEP", "7")
                .checkData("lastCommonInfo", registeredDate.get(6).time)
                .checkSize("reviews", 5)

        catalogSearchFilter = CatalogSearchFilter(
                sortType = ReviewSnsSortType.RECENTLY,
                photoReviewOnly = false,
                lastReviewSeqEP = "7",
                lastCommonInfo = registeredDate.get(6).time,
                isIncludeEp = true
        )
        mvc.perform(MockMvcRequestBuilders.post("$prefix/$API_VERSION_4_1/{catalogId}/review/search", catalogSeq)
                            .headers(getHeaders)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(ObjectMapper().writeValueAsString(catalogSearchFilter)))
                .andExpect(MockMvcResultMatchers.status().isOk)
                .andDo(MockMvcResultHandlers.print())
                .checkData("reviewCount", 12)
                .checkData("lastReviewSeqEP", "1")
                .checkData("lastCommonInfo", registeredDate.get(0).time)
                .checkSize("reviews", 6)
    }

    @Test
    fun `EP리뷰 조회(first page) - 최신순, PC & isIncludeEp = true`() {
        val mId = 1111L
        val prodNo = 1234.toBigInteger()
        val catalogSeq = 11L
        val reviewList = createReviewData(8, prodNo, mId, catalogSeq, 5)

        givenMember(mId)
        givenProdAndCatalog(prodNo, catalogSeq)

        val epReview1 = createMongoData(prodNo.toString(), catalogSeq.toBigInteger(), "1", 4, epProductNo = "test1")
        val epReview2 = createMongoData(prodNo.toString(), catalogSeq.toBigInteger(), "2", 3, epProductNo = "test2")

        mvc.perform(MockMvcRequestBuilders.get("/catalog/$API_VERSION_4_1/{catalogId}/review/info", catalogSeq)
                            .headers(getHeaders))
                .andExpect(MockMvcResultMatchers.status().isOk)
                .andDo(MockMvcResultHandlers.print())
                .checkData("reviewList.reviewCount", 10)
                .checkData("reviewList.lastReviewSeqWMP", reviewList.first().reviewSeq!!.toInt())
                .checkData("reviewList.lastReviewSeqEP", "1")
                .checkData("reviewList.reviews[9].link.type", ApiLinkType.FULL_WEBVIEW.toString()) //ep
                .checkData("reviewList.reviews[9].link.value", epReview2.reviewLink) //ep
                .checkData("reviewList.reviews[8].link.type", ApiLinkType.FULL_WEBVIEW.toString()) //ep
                .checkData("reviewList.reviews[8].link.value", epReview1.reviewLink) //ep
                .checkSize("reviewList.reviews", 10)
    }

    @Test
    fun `위메프리뷰 조회- 최신순 & isIncludeEp = false`() {
        val mId = 1111L
        val prodNo = 1234.toBigInteger()
        val catalogSeq = 11L
        val catalogSearchFilter = CatalogSearchFilter(
                sortType = ReviewSnsSortType.RECENTLY,
                photoReviewOnly = false,
                isIncludeEp = false
        )
        val reviewList = createReviewData(8, prodNo, mId, catalogSeq, 5)
        givenMember(mId)
        givenProdAndCatalog(prodNo, catalogSeq)
        createMongoData(prodNo.toString(), catalogSeq.toBigInteger(), "1", 4)
        createMongoData(prodNo.toString(), catalogSeq.toBigInteger(), "2", 3)

        mvc.perform(MockMvcRequestBuilders.post("$prefix/$API_VERSION_4_1/{catalogId}/review/search", catalogSeq)
                            .headers(getHeaders)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(ObjectMapper().writeValueAsString(catalogSearchFilter)))
                .andExpect(MockMvcResultMatchers.status().isOk)
                .andDo(MockMvcResultHandlers.print())
                .checkData("reviewCount", 8)
                .checkData("lastReviewSeqWMP", reviewList.first().reviewSeq!!.toInt())
                .checkData("lastReviewSeqEP", "-1")
                .checkData("reviews[0].link.type", ApiLinkType.PROD.toString())
                .checkData("reviews[0].link.value", "1234")
                .checkData("reviews[6].link.type", ApiLinkType.PROD.toString())
                .checkData("reviews[6].link.value", "1234")
                .checkSize("reviews", 8)
    }

    @Test
    fun `위메프리뷰 조회 - 평점순 - 오름차순 & isIncludeEp = false`() {
        val mId = 1111L
        val prodNo = 1234.toBigInteger()
        val catalogSeq = 11L
        val catalogSearchFilter = CatalogSearchFilter(
                sortType = ReviewSnsSortType.LOWER_SATISFACTION,
                photoReviewOnly = false,
                isIncludeEp = false
        )
        val reviewList = createReviewData(8, prodNo, mId, catalogSeq, 5)
        givenMember(mId)
        givenProdAndCatalog(prodNo, catalogSeq)
        createMongoData(prodNo.toString(), catalogSeq.toBigInteger(), "1", 4)
        createMongoData(prodNo.toString(), catalogSeq.toBigInteger(), "2", 3)

        mvc.perform(MockMvcRequestBuilders.post("$prefix/$API_VERSION_4_1/{catalogId}/review/search", catalogSeq)
                            .headers(getHeaders)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(ObjectMapper().writeValueAsString(catalogSearchFilter)))
                .andExpect(MockMvcResultMatchers.status().isOk)
                .andDo(MockMvcResultHandlers.print())
                .checkData("reviewCount", 8)
                .checkData("lastReviewSeqWMP", reviewList.first().reviewSeq!!.toInt())
                .checkData("lastReviewSeqEP", "-1")
                .checkData("reviews[0].link.type", ApiLinkType.PROD.toString())
                .checkData("reviews[0].link.value", "1234")
                .checkData("reviews[6].link.type", ApiLinkType.PROD.toString())
                .checkData("reviews[6].link.value", "1234")
                .checkSize("reviews", 8)
    }


    @Test
    fun `위메프리뷰 조회 - 평점순 - 내림차순 & isIncludeEp = false`() {
        val mId = 1111L
        val prodNo = 1234.toBigInteger()
        val catalogSeq = 11L
        val catalogSearchFilter = CatalogSearchFilter(
                sortType = ReviewSnsSortType.LOWER_SATISFACTION,
                photoReviewOnly = false,
                isIncludeEp = false
        )
        val reviewList = createReviewData(8, prodNo, mId, catalogSeq, 5)
        givenMember(mId)
        givenProdAndCatalog(prodNo, catalogSeq)
        createMongoData(prodNo.toString(), catalogSeq.toBigInteger(), "1", 4)
        createMongoData(prodNo.toString(), catalogSeq.toBigInteger(), "2", 3)

        mvc.perform(MockMvcRequestBuilders.post("$prefix/$API_VERSION_4_1/{catalogId}/review/search", catalogSeq)
                            .headers(getHeaders)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(ObjectMapper().writeValueAsString(catalogSearchFilter)))
                .andExpect(MockMvcResultMatchers.status().isOk)
                .andDo(MockMvcResultHandlers.print())
                .checkData("reviewCount", 8)
                .checkData("lastReviewSeqWMP", reviewList.first().reviewSeq!!.toInt())
                .checkData("lastReviewSeqEP", "-1")
                .checkData("reviews[0].link.type", ApiLinkType.PROD.toString())
                .checkData("reviews[0].link.value", "1234")
                .checkData("reviews[6].link.type", ApiLinkType.PROD.toString())
                .checkData("reviews[6].link.value", "1234")
                .checkSize("reviews", 8)
    }

    @Test
    fun `위메프리뷰 조회(first page) - 베스트+최신순`() {
        val mId = 1111L
        val prodNo = 1234.toBigInteger()
        val catalogSeq = 11L
        val catalogSearchFilter = CatalogSearchFilter(
                photoReviewOnly = false,
                isIncludeEp = true
        )
        val reviewList = createReviewData(8, prodNo, mId, catalogSeq, 5)
        givenMember(mId)
        givenProdAndCatalog(prodNo, catalogSeq)

        mvc.perform(MockMvcRequestBuilders.post("$prefix/$API_VERSION_4_1/{catalogId}/review/search", catalogSeq)
                            .headers(getHeaders)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(ObjectMapper().writeValueAsString(catalogSearchFilter)))
                .andExpect(MockMvcResultMatchers.status().isOk)
                .andDo(MockMvcResultHandlers.print())
                .checkData("reviewCount", 8)
                .checkData("lastReviewSeqWMP", reviewList.first().reviewSeq!!.toInt())
                .checkData("lastReviewSeqEP", "-1")
                .checkSize("reviews", 8)
                .checkData("reviews[4].isBest", true)
                .doesNotExist("reviews[5].isBest")
    }
}