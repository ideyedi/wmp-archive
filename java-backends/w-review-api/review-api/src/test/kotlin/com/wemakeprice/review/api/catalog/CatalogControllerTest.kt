package com.wemakeprice.review.api.catalog

import com.wemakeprice.green.web.client.header.WmpHeaderKey
import com.wemakeprice.review.DefaultObjectCreator.getTbReview
import com.wemakeprice.review.DefaultObjectCreator.getTbReviewAttachFile
import com.wemakeprice.review.DefaultObjectCreator.getTbReviewProdInfo
import com.wemakeprice.review.DefaultObjectCreator.getTbReviewProdInfoInherit
import com.wemakeprice.review.DefaultObjectCreator.getTbUser
import com.wemakeprice.review.DefaultObjectCreator.getTbViewBasicMemberInfo
import com.wemakeprice.review.DefaultObjectCreator.getTbViewBasicProdInfo
import com.wemakeprice.review.DefaultObjectCreator.getWsinCtlgBuycdtSetProdMapping
import com.wemakeprice.review.abstracts.ReviewControllerTestAbstract
import com.wemakeprice.review.abstracts.checkData
import com.wemakeprice.review.abstracts.checkSize
import com.wemakeprice.review.abstracts.doesNotExist
import com.wemakeprice.review.config.RedisCacheConfig
import com.wemakeprice.review.dao.wmp_review.repository.*
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.data.redis.cache.RedisCacheManager
import org.springframework.http.HttpHeaders
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders
import org.springframework.test.web.servlet.result.MockMvcResultHandlers
import org.springframework.test.web.servlet.result.MockMvcResultMatchers

class CatalogControllerTest : ReviewControllerTestAbstract() {
    @Autowired
    private lateinit var tbUserRepository: TbUserRepository

    @Autowired
    private lateinit var tbReviewRepository: TbReviewRepository

    @Autowired
    private lateinit var tbReviewAttachFileRepository: TbReviewAttachFileRepository

    @Autowired
    private lateinit var tbReviewProdInfoRepository: TbReviewProdInfoRepository

    @Autowired
    private lateinit var tbReviewProdInfoInheritRepository: TbReviewProdInfoInheritRepository

    @Autowired
    private lateinit var tbViewBasicMemberInfoRepository: TbViewBasicMemberInfoRepository

    @Autowired
    private lateinit var tbViewBasicProdInfoRepository: TbViewBasicProdInfoRepository

    @Autowired
    private lateinit var tbViewMngRestrictionInfoRepository: TbViewMngRestrictionInfoRepository

    @Autowired
    private lateinit var wsinCtlgBuycdtSetProdMappingRepository: WsinCtlgBuycdtSetProdMappingRepository

    @Autowired
    private lateinit var redisCacheManager: RedisCacheManager

    private val getHeaders
        get() = HttpHeaders().apply {
            set(WmpHeaderKey.MID, "1111")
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
        tbReviewProdInfoRepository.deleteAllInBatch()
        tbReviewProdInfoInheritRepository.deleteAllInBatch()
        tbViewBasicMemberInfoRepository.deleteAllInBatch()
        tbViewBasicProdInfoRepository.deleteAllInBatch()
        tbViewMngRestrictionInfoRepository.deleteAllInBatch()
        wsinCtlgBuycdtSetProdMappingRepository.deleteAllInBatch()

        clearAllCache()
    }

    fun clearAllCache() {
        redisCacheManager.getCache(RedisCacheConfig.CATALOG_REVIEWS_CACHE_KEY)?.clear()
        redisCacheManager.getCache(RedisCacheConfig.CATALOG_SATISFACTION_RATES_CACHE_KEY)?.clear()
        redisCacheManager.getCache(RedisCacheConfig.CATALOG_REVIEW_COUNTS_CACHE_KEY)?.clear()
        redisCacheManager.getCache(RedisCacheConfig.CATALOG_PHOTO_REVIEW_COUNTS_CACHE_KEY)?.clear()
    }

    @Test
    fun `본인의 리뷰면 isMine = true 가 돼야 한다`() {
        val mId = 1111L
        val prodNo = 1234.toBigInteger()
        val catalogSeq = 11L

        tbUserRepository.save(getTbUser.apply {
            this.mId = mId
        })
        val tbReview = tbReviewRepository.save(getTbReview.apply {
            this.prodNo = prodNo
            this.reviewMId = mId
            this.orderSatisfaction = 3
        })
        tbReviewAttachFileRepository.saveAll(listOf(
                getTbReviewAttachFile.apply {
                    this.reviewSeq = tbReview.reviewSeq!!
                },
                getTbReviewAttachFile.apply {
                    this.reviewSeq = tbReview.reviewSeq!!
                }
        ))
        tbReviewProdInfoRepository.save(getTbReviewProdInfo.apply {
            this.prodNo = prodNo
            this.orderTotalPoint = 3
            this.totalReviewCount = 1
            this.photoCount = 2

            this.originOrderTotalPoint = 3
            this.originTotalReviewCount = 1
            this.originPhotoCount = 2
        })
        tbReviewProdInfoInheritRepository.save(getTbReviewProdInfoInherit.apply {
            this.prodNo = prodNo
            this.totalReviewCount = 1
        })
        tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo.apply {
            this.mId = mId
        })
        tbViewBasicProdInfoRepository.save(getTbViewBasicProdInfo.apply {
            this.prodNo = prodNo
        })
        wsinCtlgBuycdtSetProdMappingRepository.save(getWsinCtlgBuycdtSetProdMapping.apply {
            this.prodNo = prodNo
            this.ctlgSeq = catalogSeq
        })

        mvc.perform(MockMvcRequestBuilders.get("$prefix/{catalogSeq}/review/info", catalogSeq)
                            .headers(getHeaders))
                .andExpect(MockMvcResultMatchers.status().isOk)
                .andDo(MockMvcResultHandlers.print())

                .doesNotExist("isExposeLegacyReview")
                .checkData("isExposeReview", true)
                .checkData("legacyReviewCount", 0)
                .checkData("satisfactionRate.satisfaction", 3.0)
                .checkData("satisfactionRate.rateItems[0].itemName", "5점")
                .checkData("satisfactionRate.rateItems[0].percentage", 0)
                .checkData("satisfactionRate.rateItems[1].itemName", "4점")
                .checkData("satisfactionRate.rateItems[1].percentage", 0)
                .checkData("satisfactionRate.rateItems[2].itemName", "3점")
                .checkData("satisfactionRate.rateItems[2].percentage", 100)
                .checkData("satisfactionRate.rateItems[3].itemName", "2점")
                .checkData("satisfactionRate.rateItems[3].percentage", 0)
                .checkData("satisfactionRate.rateItems[4].itemName", "1점")
                .checkData("satisfactionRate.rateItems[4].percentage", 0)
                .checkData("reviewList.reviewCount", 1)
                .checkData("reviewList.photoReviewCount", 2)
                .checkSize("reviewList.reviews", 1)
                .checkData("reviewList.reviews[0].isMine", true)
                .checkData("photoReviewList.photoReviewCount", 2)
                .checkSize("photoReviewList.photoReviewImages", 2)
    }

    @Test
    fun `리뷰 리스트 호출은 성공해야 한다`() {
        val mId = 1111L
        val prodNo = 1234.toBigInteger()
        val catalogSeq = 11L

        tbUserRepository.save(getTbUser.apply {
            this.mId = mId
        })
        tbReviewRepository.save(getTbReview.apply {
            this.prodNo = prodNo
            this.reviewMId = mId
            this.orderSatisfaction = 3
        })
        tbReviewProdInfoRepository.save(getTbReviewProdInfo.apply {
            this.prodNo = prodNo
            this.orderTotalPoint = 3
            this.totalReviewCount = 1
            this.photoCount = 2

            this.originOrderTotalPoint = 3
            this.originTotalReviewCount = 1
            this.originPhotoCount = 2
        })
        tbReviewProdInfoInheritRepository.save(getTbReviewProdInfoInherit.apply {
            this.prodNo = prodNo
            this.totalReviewCount = 1
        })
        tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo.apply {
            this.mId = mId
        })
        tbViewBasicProdInfoRepository.save(getTbViewBasicProdInfo.apply {
            this.prodNo = prodNo
        })
        wsinCtlgBuycdtSetProdMappingRepository.save(getWsinCtlgBuycdtSetProdMapping.apply {
            this.prodNo = prodNo
            this.ctlgSeq = catalogSeq
        })

        mvc.perform(MockMvcRequestBuilders.get("$prefix/{catalogSeq}/review", catalogSeq)
                            .headers(getHeaders))
                .andExpect(MockMvcResultMatchers.status().isOk)
                .andDo(MockMvcResultHandlers.print())
                .checkData("reviewCount", 1)
                .checkData("photoReviewCount", 2)
                .checkSize("reviews", 1)
                .checkData("reviews[0].isMine", true)
    }

    @Test
    fun `포토리뷰 리스트 호출은 성공해야 한다`() {
        val mId = 1111L
        val prodNo = 1234.toBigInteger()
        val catalogSeq = 11L

        tbUserRepository.save(getTbUser.apply {
            this.mId = mId
        })
        val tbReview = tbReviewRepository.save(getTbReview.apply {
            this.prodNo = prodNo
            this.reviewMId = mId
            this.orderSatisfaction = 3
        })
        tbReviewAttachFileRepository.saveAll(listOf(
                getTbReviewAttachFile.apply {
                    this.reviewSeq = tbReview.reviewSeq!!
                },
                getTbReviewAttachFile.apply {
                    this.reviewSeq = tbReview.reviewSeq!!
                }
        ))
        tbReviewProdInfoRepository.save(getTbReviewProdInfo.apply {
            this.prodNo = prodNo
            this.orderTotalPoint = 3
            this.totalReviewCount = 1
            this.photoCount = 2

            this.originOrderTotalPoint = 3
            this.originTotalReviewCount = 1
            this.originPhotoCount = 2
        })
        tbReviewProdInfoInheritRepository.save(getTbReviewProdInfoInherit.apply {
            this.prodNo = prodNo
            this.totalReviewCount = 1
        })
        tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo.apply {
            this.mId = mId
        })
        tbViewBasicProdInfoRepository.save(getTbViewBasicProdInfo.apply {
            this.prodNo = prodNo
        })
        wsinCtlgBuycdtSetProdMappingRepository.save(getWsinCtlgBuycdtSetProdMapping.apply {
            this.prodNo = prodNo
            this.ctlgSeq = catalogSeq
        })

        mvc.perform(MockMvcRequestBuilders.get("$prefix/{catalogSeq}/review/photo", catalogSeq)
                            .headers(getHeaders))
                .andExpect(MockMvcResultMatchers.status().isOk)
                .andDo(MockMvcResultHandlers.print())
                .checkData("photoReviewCount", 2)
                .checkSize("photoReviewImages", 2)
    }
}