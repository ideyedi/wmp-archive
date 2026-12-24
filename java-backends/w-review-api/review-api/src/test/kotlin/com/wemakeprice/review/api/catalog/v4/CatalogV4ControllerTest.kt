package com.wemakeprice.review.api.catalog.v4

import com.fasterxml.jackson.databind.ObjectMapper
import com.wemakeprice.green.web.client.header.WmpHeaderKey
import com.wemakeprice.review.DefaultObjectCreator
import com.wemakeprice.review.abstracts.ReviewControllerTestAbstract
import com.wemakeprice.review.abstracts.checkData
import com.wemakeprice.review.abstracts.checkSize
import com.wemakeprice.review.api.catalog.v4.dto.CatalogSearchFilter
import com.wemakeprice.review.common.constants.API_VERSION_4_1
import com.wemakeprice.review.common.constants.EpReviewConst
import com.wemakeprice.review.common.enums.ReviewSnsSortType
import com.wemakeprice.review.config.RedisCacheConfig
import com.wemakeprice.review.dao.mongo.entity.EpReview
import com.wemakeprice.review.dao.wmp_review.entity.TbReview
import com.wemakeprice.review.dao.wmp_review.entity.TbReviewAttachFile
import com.wemakeprice.review.dao.wmp_review.entity.TbViewBasicMemberInfo
import com.wemakeprice.review.dao.wmp_review.entity.TbViewBasicProdInfo
import com.wemakeprice.review.dao.wmp_review.repository.*
import com.wemakeprice.review.dao.wsin.entity.BuycdtSet
import com.wemakeprice.review.dao.wsin.entity.CtlgWsProdMap
import com.wemakeprice.review.dao.wsin.repository.BuycdtSetRepository
import com.wemakeprice.review.dao.wsin.repository.CtlgWsProdMapRepository
import com.wemakeprice.review.enums.AttachType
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
import java.util.*

internal class CatalogV4ControllerTest : ReviewControllerTestAbstract() {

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
    private lateinit var tbReviewAttachFileRepository: TbReviewAttachFileRepository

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

    private val prefix = "/catalog"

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
        tbReviewAttachFileRepository.deleteAllInBatch()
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
                        registeredDate: Date? = null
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
                epProductNo = "testStorePid",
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

    @Test
    fun `PC API 의 경우 위메프 리뷰 중 동영상은 제외 한다`() {
        val mId = 1111L
        val prodNo = 1234.toBigInteger()
        val catalogSeq = 11L

        givenMember(mId)
        givenProdAndCatalog(prodNo, catalogSeq)

        // save wmp reviews
        val tbReviews = mutableListOf<TbReview>()
        val tbReviewAttachFiles = mutableListOf<TbReviewAttachFile>()

        val nowDateTime = LocalDateTime.now()
        tbReviews.add(DefaultObjectCreator.getTbReview.apply {
            this.reviewSeq = 1.toBigInteger()
            this.prodNo = prodNo
            this.reviewMId = mId
            this.orderSatisfaction = 3
            this.content = "WMP REVIEW"
            this.regDate = nowDateTime.minusDays(4).minusHours(-1).toDate()
            this.attachCount = 0
            this.attachVodCount = 0
        })
        tbReviews.add(DefaultObjectCreator.getTbReview.apply {
            this.prodNo = prodNo
            this.reviewMId = mId
            this.orderSatisfaction = 3
            this.content = "WMP REVIEW"
            this.regDate = nowDateTime.minusDays(3).minusHours(-1).toDate()
            this.attachCount = 1
            this.attachVodCount = 0
        })
        tbReviews.add(DefaultObjectCreator.getTbReview.apply {
            this.prodNo = prodNo
            this.reviewMId = mId
            this.orderSatisfaction = 3
            this.content = "WMP REVIEW"
            this.regDate = nowDateTime.minusDays(2).minusHours(-1).toDate()
            this.attachCount = 0
            this.attachVodCount = 1
        })
        tbReviews.add(DefaultObjectCreator.getTbReview.apply {
            this.prodNo = prodNo
            this.reviewMId = mId
            this.orderSatisfaction = 3
            this.content = "WMP REVIEW"
            this.regDate = nowDateTime.minusDays(1).minusHours(-1).toDate()
            this.attachCount = 1
            this.attachVodCount = 1
        })

        val reviews = tbReviewRepository.saveAll(tbReviews).onEach { review ->
            repeat(review.attachCount) {
                tbReviewAttachFiles.add(DefaultObjectCreator.getTbReviewAttachFile.apply {
                    this.reviewSeq = review.reviewSeq!!
                    this.attachType = AttachType.IMG.name
                })
            }
            repeat(review.attachVodCount) {
                tbReviewAttachFiles.add(DefaultObjectCreator.getTbReviewAttachFile.apply {
                    this.reviewSeq = review.reviewSeq!!
                    this.attachType = AttachType.VOD.name
                })
            }
        }
        tbReviewAttachFileRepository.saveAll(tbReviewAttachFiles)

        tbReviewProdInfoRepository.save(DefaultObjectCreator.getTbReviewProdInfo.apply {
            this.prodNo = prodNo
            this.orderTotalPoint = 3
            this.totalReviewCount = tbReviewRepository.findAll().size

            this.originOrderTotalPoint = 3
            this.originTotalReviewCount = tbReviewRepository.findAll().size
        })

        val epReviewId = "000000"  // 위메프 reviewSeq Auto Increment 라서 여러번 테스트 할때 정렬 순서가 바뀌는 것 방지
        for (i in 1..20) {  // 숫자가 클수록 과거 데이터
            createMongoData(prodNo.toString(), catalogSeq.toBigInteger(), epReviewId, 4,
                            nowDateTime.minusDays(i.toLong()).toDate())
        }

        // PC - info
        mvc.perform(MockMvcRequestBuilders.get("$prefix/$API_VERSION_4_1/{catalogId}/review/info", catalogSeq)
                            .headers(getHeaders)
                            .contentType(MediaType.APPLICATION_JSON)
                            .param("limit", "20")
                            .param("isIncludeEp", "true"))
                .andDo(MockMvcResultHandlers.print())
                .andExpect(MockMvcResultMatchers.status().isOk)
                .checkData("reviewList.lastReviewSeqWMP", reviews.first().reviewSeq!!.toInt())
                .checkData("reviewList.lastReviewSeqEP", epReviewId)
                .checkData("reviewList.reviewCount", 24)
                .checkSize("reviewList.reviews", 20)
                .checkData("reviewList.reviews[0].mallId", EpReviewConst.WMP_REVIEW)
                .checkData("reviewList.reviews[0].reviewImages[0].attachType", "IMG")
                .checkData("reviewList.reviews[1].reviewSeqEp", epReviewId) // ep
                .checkData("reviewList.reviews[2].mallId", EpReviewConst.WMP_REVIEW) // ep
                .checkSize("reviewList.reviews[2].reviewImages", 0)
                .checkData("reviewList.reviews[3].reviewSeqEp", epReviewId) // ep
                .checkData("reviewList.reviews[4].mallId", EpReviewConst.WMP_REVIEW)
                .checkData("reviewList.reviews[4].reviewImages[0].attachType", "IMG")
                .checkData("reviewList.reviews[5].reviewSeqEp", epReviewId) // ep
                .checkData("reviewList.reviews[6].mallId", EpReviewConst.WMP_REVIEW)
                .checkSize("reviewList.reviews[6].reviewImages", 0)
                .checkData("reviewList.reviews[7].reviewSeqEp", epReviewId) // ep
                .checkData("reviewList.reviews[8].reviewSeqEp", epReviewId)

        // PC - search
        val catalogSearchFilter = CatalogSearchFilter(
                limit = 20,
                sortType = ReviewSnsSortType.RECENTLY,
                photoReviewOnly = false,
                isIncludeEp = true)
        mvc.perform(MockMvcRequestBuilders.post("$prefix/$API_VERSION_4_1/{catalogId}/review/search", catalogSeq)
                            .headers(getHeaders)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(ObjectMapper().writeValueAsString(catalogSearchFilter)))
                .andDo(MockMvcResultHandlers.print())
                .andExpect(MockMvcResultMatchers.status().isOk)
                .checkData("lastReviewSeqWMP", reviews.first().reviewSeq!!.toInt())
                .checkData("lastReviewSeqEP", epReviewId)
                .checkData("reviewCount", 24)
                .checkSize("reviews", 20)
                .checkData("reviews[0].mallId", EpReviewConst.WMP_REVIEW)
                .checkData("reviews[0].reviewImages[0].attachType", "IMG")
                .checkData("reviews[1].reviewSeqEp", epReviewId) // ep
                .checkData("reviews[2].mallId", EpReviewConst.WMP_REVIEW) // ep
                .checkSize("reviews[2].reviewImages", 0)
                .checkData("reviews[3].reviewSeqEp", epReviewId) // ep
                .checkData("reviews[4].mallId", EpReviewConst.WMP_REVIEW)
                .checkData("reviews[4].reviewImages[0].attachType", "IMG")
                .checkData("reviews[5].reviewSeqEp", epReviewId) // ep
                .checkData("reviews[6].mallId", EpReviewConst.WMP_REVIEW)
                .checkSize("reviews[6].reviewImages", 0)
                .checkData("reviews[7].reviewSeqEp", epReviewId) // ep
                .checkData("reviews[8].reviewSeqEp", epReviewId)
    }
}