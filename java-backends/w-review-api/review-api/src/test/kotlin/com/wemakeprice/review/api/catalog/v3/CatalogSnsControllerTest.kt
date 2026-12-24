package com.wemakeprice.review.api.catalog.v3

import com.wemakeprice.green.web.client.header.WmpHeaderKey
import com.wemakeprice.review.DefaultObjectCreator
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
import com.wemakeprice.review.common.constants.API_VERSION_3_0
import com.wemakeprice.review.common.constants.ReviewExposeFlag
import com.wemakeprice.review.common.enums.ReviewSnsSortType
import com.wemakeprice.review.config.RedisCacheConfig
import com.wemakeprice.review.dao.wmp_review.entity.TbReview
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
import java.util.*

class CatalogSnsControllerTest : ReviewControllerTestAbstract() {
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
        redisCacheManager.getCache(RedisCacheConfig.CATALOG_REVIEWS_SNS_CACHE_KEY)?.clear()
        redisCacheManager.getCache(RedisCacheConfig.CATALOG_SATISFACTION_RATES_CACHE_KEY)?.clear()
        redisCacheManager.getCache(RedisCacheConfig.CATALOG_REVIEW_COUNTS_CACHE_KEY)?.clear()
        redisCacheManager.getCache(RedisCacheConfig.CATALOG_BEST_REVIEWS_SNS_CACHE_KEY)?.clear()
        redisCacheManager.getCache(RedisCacheConfig.CATALOG_IS_EXPOSE_REVIEWS_CACHE_KEY)?.clear()
    }

    @Test
    fun `본인의 리뷰면 isMine = true 가 돼야 한다`() {
        val mId = 1111L
        val prodNo = 1234.toBigInteger()
        val catalogId = 11L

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
            this.ctlgSeq = catalogId
        })

        mvc.perform(MockMvcRequestBuilders.get("$prefix/$API_VERSION_3_0/{catalogId}/review/info", catalogId)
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
                .checkSize("reviewList.reviews", 1)
                .checkData("reviewList.reviews[0].isMine", true)
    }

    @Test
    fun `info - 베스트 + 최신순 조회`() {
        val mId = 1345895L
        val prodNo = 1234.toBigInteger()
        val catalogId = 11L

        tbUserRepository.save(getTbUser.apply {
            this.mId = mId
        })
        val tbReviews = mutableListOf<TbReview>().apply {
            add(tbReviewRepository.save(getTbReview.apply {
                this.prodNo = prodNo
            }))
            add(tbReviewRepository.save(getTbReview.apply {
                this.prodNo = prodNo
                this.regDate = Date()
            }))
            for (i in 0..8) {
                add(tbReviewRepository.save(getTbReview.apply {
                    this.prodNo = prodNo
                }))
            }
        }

        tbReviewAttachFileRepository.saveAll(listOf(
                getTbReviewAttachFile.apply {
                    this.reviewSeq = tbReviews[0].reviewSeq!!
                },
                getTbReviewAttachFile.apply {
                    this.reviewSeq = tbReviews[0].reviewSeq!!
                }
        ))
        tbReviewProdInfoRepository.save(getTbReviewProdInfo.apply {
            this.prodNo = prodNo
            this.orderTotalPoint = 3
            this.totalReviewCount = 11
            this.photoCount = 2

            this.originOrderTotalPoint = 3
            this.originTotalReviewCount = 11
            this.originPhotoCount = 2
        })
        tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo.apply {
            this.mId = mId
        })
        tbViewBasicProdInfoRepository.save(getTbViewBasicProdInfo.apply {
            this.prodNo = prodNo
        })
        wsinCtlgBuycdtSetProdMappingRepository.save(getWsinCtlgBuycdtSetProdMapping.apply {
            this.prodNo = prodNo
            this.ctlgSeq = catalogId
        })

        tbReviews.apply {
            this.forEach { review ->
                review.content = "당신이 떠나시던 그 날은 그렇게 비가 왔어요"
                review.orderSatisfaction = 4
                tbReviewRepository.save(review)
            }
        }

        mvc.perform(MockMvcRequestBuilders.get("$prefix/$API_VERSION_3_0/{catalogId}/review/info", catalogId)
                            .headers(getHeaders))
                .andExpect(MockMvcResultMatchers.status().isOk)
                .andDo(MockMvcResultHandlers.print())
                .checkData("reviewList.reviewCount", 11)
                .checkSize("reviewList.reviews", 10)
                .checkData("reviewList.reviews[0].reviewSeq", tbReviews[1].reviewSeq!!.toInt())
                .checkData("reviewList.reviews[0].isBest", true)
                .checkData("reviewList.reviews[1].reviewSeq", tbReviews[10].reviewSeq!!.toInt())
                .doesNotExist("reviewList.reviews[5].isBest")
    }

    @Test
    fun `리뷰 리스트 호출은 성공해야 한다`() {
        val mId = 1111L
        val prodNo = 1234.toBigInteger()
        val catalogId = 11L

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
            this.ctlgSeq = catalogId
        })

        mvc.perform(MockMvcRequestBuilders.get("$prefix/$API_VERSION_3_0/{catalogId}/review", catalogId)
                            .headers(getHeaders)
                            .param("sortType", ReviewSnsSortType.LOWER_SATISFACTION.name)
        )
                .andExpect(MockMvcResultMatchers.status().isOk)
                .andDo(MockMvcResultHandlers.print())
                .checkData("reviewCount", 1)
                .checkSize("reviews", 1)
                .checkData("reviews[0].isMine", true)
    }

    @Test
    fun `review - 1page 는 베스트 + 최신순, 2페이지는 최신순(- 베스트 리뷰)`() {
        val mId = 1111L
        val prodNo = 1234.toBigInteger()
        val catalogId = 11L

        tbUserRepository.save(getTbUser.apply {
            this.mId = mId
        })
        val tbReviews = mutableListOf<TbReview>().apply {
            add(tbReviewRepository.save(getTbReview.apply {
                this.prodNo = prodNo
                this.reviewMId = mId
            }))
            add(tbReviewRepository.save(getTbReview.apply {
                this.prodNo = prodNo
                this.reviewMId = mId
                this.regDate = Date()
            }))
            for (i in 0..8) {
                add(tbReviewRepository.save(getTbReview.apply {
                    this.prodNo = prodNo
                    this.reviewMId = mId
                }))
            }
        }

        tbReviewProdInfoRepository.save(getTbReviewProdInfo.apply {
            this.prodNo = prodNo
            this.orderTotalPoint = 3
            this.totalReviewCount = 1
            this.photoCount = 2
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
            this.ctlgSeq = catalogId
        })

        tbReviews.apply {
            this.forEach { review ->
                review.content = "당신이 떠나시던 그 날은 그렇게 비가 왔어요"
                review.orderSatisfaction = 4
                tbReviewRepository.save(review)
            }
        }

        mvc.perform(MockMvcRequestBuilders.get("$prefix/$API_VERSION_3_0/{catalogId}/review", catalogId)
                            .headers(getHeaders)
                            .param("sortType", ReviewSnsSortType.BEST_PLUS_RECENTLY.name)
        )
                .andExpect(MockMvcResultMatchers.status().isOk)
                .andDo(MockMvcResultHandlers.print())
                .checkData("reviewCount", 11)
                .checkSize("reviews", 10)
                .checkData("reviews[0].reviewSeq", tbReviews[1].reviewSeq!!.toInt())
                .checkData("reviews[1].reviewSeq", tbReviews[10].reviewSeq!!.toInt())

        mvc.perform(MockMvcRequestBuilders.get("$prefix/$API_VERSION_3_0/{catalogId}/review", catalogId)
                            .headers(getHeaders)
                            .param("sortType", ReviewSnsSortType.BEST_PLUS_RECENTLY.name)
                            .param("page", "2")
                            .param("bestReviewSeqs", tbReviews[1].reviewSeq!!.toString())
        )
                .andExpect(MockMvcResultMatchers.status().isOk)
                .andDo(MockMvcResultHandlers.print())
                .checkData("reviewCount", 11)
                .checkSize("reviews", 1)
                .checkData("reviews[0].reviewSeq", tbReviews[0].reviewSeq!!.toInt())

        mvc.perform(MockMvcRequestBuilders.get("$prefix/$API_VERSION_3_0/{catalogId}/review", catalogId)
                            .headers(getHeaders)
                            .param("sortType", ReviewSnsSortType.RECENTLY.name)
        )
                .andExpect(MockMvcResultMatchers.status().isOk)
                .andDo(MockMvcResultHandlers.print())
                .checkData("reviewCount", 11)
                .checkSize("reviews", 10)
                .checkData("reviews[0].reviewSeq", tbReviews[10].reviewSeq!!.toInt())
    }

    @Test
    fun `포토리뷰 리스트 호출은 성공해야 한다`() {
        val mId = 1111L
        val prodNo = 1234.toBigInteger()
        val catalogId = 11L

        tbUserRepository.save(getTbUser.apply {
            this.mId = mId
        })
        val tbReview = tbReviewRepository.save(getTbReview.apply {
            this.prodNo = prodNo
            this.reviewMId = mId
            this.orderSatisfaction = 3
            this.attachCount = 2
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
        })
        tbReviewProdInfoInheritRepository.save(getTbReviewProdInfoInherit.apply {
            this.prodNo = prodNo
            this.totalReviewCount = 1
        })
        tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo.apply {
            this.mId = mId
        })
        val tbViewBasicProdInfo = tbViewBasicProdInfoRepository.save(getTbViewBasicProdInfo.apply {
            this.prodNo = prodNo
        })
        wsinCtlgBuycdtSetProdMappingRepository.save(getWsinCtlgBuycdtSetProdMapping.apply {
            this.prodNo = prodNo
            this.ctlgSeq = catalogId
        })

        mvc.perform(MockMvcRequestBuilders.get("$prefix/$API_VERSION_3_0/{catalogId}/review/", catalogId)
                            .headers(getHeaders)
                            .param("sortType", ReviewSnsSortType.HIGHER_SATISFACTION.name)
                            .param("photoReviewOnly", "true")
        )
                .andExpect(MockMvcResultMatchers.status().isOk)
                .andDo(MockMvcResultHandlers.print())
                .checkData("reviewCount", 1)
                .checkSize("reviews", 1)


        tbViewMngRestrictionInfoRepository.save(DefaultObjectCreator.getTbViewMngRestrictionInfo.apply {
            this.prodNo = tbViewBasicProdInfo.prodNo
            cateCd = tbViewBasicProdInfo.dcateCd
            useYn = ReviewExposeFlag.UnExposeLowerCase
        })

        // 리뷰노출제한된 상품의 리뷰는 조회되면 안된다
        mvc.perform(MockMvcRequestBuilders.get("$prefix/$API_VERSION_3_0/{catalogId}/review/", catalogId)
                            .headers(getHeaders)
                            .param("sortType", ReviewSnsSortType.HIGHER_SATISFACTION.name)
                            .param("photoReviewOnly", "true")
        )
                .andExpect(MockMvcResultMatchers.status().isOk)
                .andDo(MockMvcResultHandlers.print())
                .checkData("reviewCount", 0)
                .checkSize("reviews", 0)
    }
}