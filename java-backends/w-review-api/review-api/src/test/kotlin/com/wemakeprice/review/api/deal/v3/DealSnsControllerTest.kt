package com.wemakeprice.review.api.deal.v3

import com.wemakeprice.green.web.client.header.WmpHeaderKey
import com.wemakeprice.review.DefaultObjectCreator
import com.wemakeprice.review.abstracts.*
import com.wemakeprice.review.common.constants.API_VERSION_3_0
import com.wemakeprice.review.common.constants.ReviewExposeFlag
import com.wemakeprice.review.common.enums.ReviewSnsSortType
import com.wemakeprice.review.config.RedisCacheConfig
import com.wemakeprice.review.core.ResponseCode
import com.wemakeprice.review.dao.wmp_public.repository.DealProdRepository
import com.wemakeprice.review.dao.wmp_public.repository.ProdRepository
import com.wemakeprice.review.dao.wmp_review.entity.TbReview
import com.wemakeprice.review.dao.wmp_review.entity.TbReviewAttachFile
import com.wemakeprice.review.dao.wmp_review.repository.*
import com.wemakeprice.review.enums.YnFlag
import com.wemakeprice.review.lib.toDate
import org.junit.Before
import org.junit.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.data.redis.cache.RedisCacheManager
import org.springframework.http.HttpHeaders
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders
import org.springframework.test.web.servlet.result.MockMvcResultHandlers
import org.springframework.test.web.servlet.result.MockMvcResultMatchers
import java.util.*

class DealSnsControllerTest : ReviewControllerTestAbstract() {
    @Autowired
    private lateinit var prodRepository: ProdRepository

    @Autowired
    private lateinit var dealProdRepository: DealProdRepository

    @Autowired
    private lateinit var tbReviewRepository: TbReviewRepository

    @Autowired
    private lateinit var tbReviewProdInfoRepository: TbReviewProdInfoRepository

    @Autowired
    private lateinit var tbReviewProdInfoInheritRepository: TbReviewProdInfoInheritRepository

    @Autowired
    private lateinit var tbReviewAttachFileRepository: TbReviewAttachFileRepository

    @Autowired
    private lateinit var tbUserRepository: TbUserRepository

    @Autowired
    private lateinit var tbViewBasicMemberInfoRepository: TbViewBasicMemberInfoRepository

    @Autowired
    private lateinit var tbViewBasicProdInfoRepository: TbViewBasicProdInfoRepository

    @Autowired
    private lateinit var tbViewMngRestrictionInfoRepository: TbViewMngRestrictionInfoRepository

    @Autowired
    private lateinit var tbUserReportRepository: TbUserReportRepository

    @Autowired
    private lateinit var redisCacheManager: RedisCacheManager

    private val getHeaders
        get() = HttpHeaders().apply {
            set(WmpHeaderKey.MID, "73742548")
        }

    private val prefix = "/deal"

    @Before
    fun before() {
        prodRepository.deleteAllInBatch()
        dealProdRepository.deleteAllInBatch()
        tbReviewRepository.deleteAllInBatch()
        tbReviewProdInfoRepository.deleteAllInBatch()
        tbReviewAttachFileRepository.deleteAllInBatch()
        tbUserRepository.deleteAllInBatch()
        tbViewBasicMemberInfoRepository.deleteAllInBatch()
        tbViewBasicProdInfoRepository.deleteAllInBatch()
        tbViewMngRestrictionInfoRepository.deleteAllInBatch()
        tbUserReportRepository.deleteAllInBatch()

        clearAllCache()
    }

    fun clearAllCache() {
        redisCacheManager.getCache(RedisCacheConfig.DEAL_BEST_REVIEWS_SNS_CACHE_KEY)?.clear()
        redisCacheManager.getCache(RedisCacheConfig.DEAL_REVIEWS_SNS_CACHE_KEY)?.clear()
        redisCacheManager.getCache(RedisCacheConfig.DEAL_SATISFACTIONS_CACHE_KEY)?.clear()
        redisCacheManager.getCache(RedisCacheConfig.DEAL_SATISFACTION_RATES_CACHE_KEY)?.clear()
        redisCacheManager.getCache(RedisCacheConfig.DEAL_REVIEW_COUNTS_CACHE_KEY)?.clear()
        redisCacheManager.getCache(RedisCacheConfig.DEAL_PHOTO_REVIEW_COUNTS_CACHE_KEY)?.clear()
        redisCacheManager.getCache(RedisCacheConfig.PRODUCT_BASIC_PROD_INFOS_SNS_CACHE_KEY)?.clear()
    }

    @Test
    fun `v3_0 review 딜 구매후기 리스트 조회 - 리뷰 리스트는 해당 딜 번호로 정렬 방식에 따라 바뀌어야 한다`() {
        val prodNo = 10001875.toBigInteger()

        val tbReviews = mutableListOf<TbReview>().apply {
            add(DefaultObjectCreator.getTbReview.also {
                it.totalSatisfaction = 2
                tbReviewRepository.save(it)
            })
            add(DefaultObjectCreator.getTbReview.also {
                it.score = 130F
                it.totalSatisfaction = 5
                it.regDate = Date()
                tbReviewRepository.save(it)
            })
            add(DefaultObjectCreator.getTbReview.also {
                it.totalSatisfaction = 4
                tbReviewRepository.save(it)
            })
            add(DefaultObjectCreator.getTbReview.also {
                it.totalSatisfaction = 5
                tbReviewRepository.save(it)
            })
            add(DefaultObjectCreator.getTbReview.also {
                it.totalSatisfaction = 4
                tbReviewRepository.save(it)
            })
            add(DefaultObjectCreator.getTbReview.also {
                it.totalSatisfaction = 5
                tbReviewRepository.save(it)
            })
            for (i in 0..4) {
                add(DefaultObjectCreator.getTbReview.also {
                    it.totalSatisfaction = 2
                    tbReviewRepository.save(it)
                })
            }
        }

        tbReviews.apply {
            this.forEach { review ->
                review.content = "당신이 떠나시던 그 날은 그렇게 비가 왔어요"
                review.orderSatisfaction = 4
                tbReviewRepository.save(review)
            }
        }

        tbUserRepository.save(DefaultObjectCreator.getTbUser.apply {
            mId = 1345895
        })
        tbViewBasicMemberInfoRepository.save(DefaultObjectCreator.getTbViewBasicMemberInfo.apply {
            mId = 1345895
        })
        tbViewBasicProdInfoRepository.save(DefaultObjectCreator.getTbViewBasicProdInfo.apply {
            this.prodNo = prodNo
        })
        dealProdRepository.save(DefaultObjectCreator.getDealProd)
        prodRepository.save(DefaultObjectCreator.getProd.apply {
            this.prodNo = prodNo
        })
        tbReviewProdInfoRepository.save(DefaultObjectCreator.getTbReviewProdInfo.apply {
            this.prodNo = prodNo
            this.totalReviewCount = 6
        })

        mvc.perform(MockMvcRequestBuilders.get("$prefix/$API_VERSION_3_0/{dealNo}/review", 1234567890)
                            .headers(getHeaders)
                            .param("page", "1")
                            .param("limit", "2"))
                .andDo(MockMvcResultHandlers.print())
                .checkError(ResponseCode.NOT_RIGHT_RANGE_PARAMETER)

        mvc.perform(MockMvcRequestBuilders.get("$prefix/$API_VERSION_3_0/{dealNo}/review", 1234567890)
                            .headers(getHeaders)
                            .param("page", "1"))
                .andExpect(MockMvcResultMatchers.status().isOk)
                .andDo(MockMvcResultHandlers.print())
                .checkData("reviewCount", 11)
                .checkSize("reviews", 10)
                .checkData("reviews[0].reviewSeq", tbReviews[1].reviewSeq!!.toInt())
                .checkData("reviews[0].isBest", true)
                .checkData("reviews[1].reviewSeq", tbReviews[10].reviewSeq!!.toInt())
                .doesNotExist("reviewList.reviews[5].isBest")
                .checkData("pagination.blockStart", 1)
                .checkData("pagination.blockEnd", 2)
                .checkData("pagination.page", 1)
                .checkData("pagination.limit", 10)
                .checkData("pagination.totalCount", 11)
                .checkData("pagination.totalPage", 2)

        mvc.perform(MockMvcRequestBuilders.get("$prefix/$API_VERSION_3_0/{dealNo}/review", 1234567890)
                            .headers(getHeaders)
                            .param("page", "2")
                            .param("bestReviewSeqs", tbReviews[1].reviewSeq!!.toString()))
                .andExpect(MockMvcResultMatchers.status().isOk)
                .andDo(MockMvcResultHandlers.print())
                .checkData("reviewCount", 11)
                .checkSize("reviews", 1)
                .checkData("reviews[0].reviewSeq", tbReviews[0].reviewSeq!!.toInt())
                .checkData("pagination.blockStart", 1)
                .checkData("pagination.blockEnd", 2)
                .checkData("pagination.page", 2)
                .checkData("pagination.limit", 10)
                .checkData("pagination.totalCount", 11)
                .checkData("pagination.totalPage", 2)

        mvc.perform(MockMvcRequestBuilders.get("$prefix/$API_VERSION_3_0/{dealNo}/review", 1234567890)
                            .headers(getHeaders)
                            .param("page", "1")
                            .param("sortType", ReviewSnsSortType.RECENTLY.name))
                .andExpect(MockMvcResultMatchers.status().isOk)
                .andDo(MockMvcResultHandlers.print())
                .checkData("reviewCount", 11)
                .checkSize("reviews", 10)
                .checkData("reviews[0].reviewSeq", tbReviews[10].reviewSeq!!.toInt())
                .checkData("reviews[1].reviewSeq", tbReviews[9].reviewSeq!!.toInt())
                .checkData("pagination.blockStart", 1)
                .checkData("pagination.blockEnd", 2)
                .checkData("pagination.page", 1)
                .checkData("pagination.limit", 10)
                .checkData("pagination.totalCount", 11)
                .checkData("pagination.totalPage", 2)

        mvc.perform(MockMvcRequestBuilders.get("$prefix/$API_VERSION_3_0/{dealNo}/review", 1234567890)
                            .headers(getHeaders)
                            .param("page", "2")
                            .param("sortType", ReviewSnsSortType.RECENTLY.name))
                .andExpect(MockMvcResultMatchers.status().isOk)
                .andDo(MockMvcResultHandlers.print())
                .checkData("reviewCount", 11)
                .checkSize("reviews", 1)
                .checkData("reviews[0].reviewSeq", tbReviews[0].reviewSeq!!.toInt())
                .checkData("pagination.blockStart", 1)
                .checkData("pagination.blockEnd", 2)
                .checkData("pagination.page", 2)
                .checkData("pagination.limit", 10)
                .checkData("pagination.totalCount", 11)
                .checkData("pagination.totalPage", 2)

        mvc.perform(MockMvcRequestBuilders.get("$prefix/$API_VERSION_3_0/{dealNo}/review", 1234567890)
                            .headers(getHeaders)
                            .param("page", "1")
                            .param("sortType", ReviewSnsSortType.HIGHER_SATISFACTION.name))
                .andExpect(MockMvcResultMatchers.status().isOk)
                .andDo(MockMvcResultHandlers.print())
                .checkData("reviewCount", 11)
                .checkSize("reviews", 10)
                .checkData("reviews[0].reviewSeq", tbReviews[5].reviewSeq!!.toInt())
                .checkData("reviews[1].reviewSeq", tbReviews[3].reviewSeq!!.toInt())
                .checkData("pagination.blockStart", 1)
                .checkData("pagination.blockEnd", 2)
                .checkData("pagination.page", 1)
                .checkData("pagination.limit", 10)
                .checkData("pagination.totalCount", 11)
                .checkData("pagination.totalPage", 2)

        mvc.perform(MockMvcRequestBuilders.get("$prefix/$API_VERSION_3_0/{dealNo}/review", 1234567890)
                            .headers(getHeaders)
                            .param("page", "1")
                            .param("sortType", ReviewSnsSortType.LOWER_SATISFACTION.name))
                .andExpect(MockMvcResultMatchers.status().isOk)
                .andDo(MockMvcResultHandlers.print())
                .checkData("reviewCount", 11)
                .checkSize("reviews", 10)
                .checkData("reviews[0].reviewSeq", tbReviews[10].reviewSeq!!.toInt())
                .checkData("reviews[1].reviewSeq", tbReviews[9].reviewSeq!!.toInt())
                .checkData("pagination.blockStart", 1)
                .checkData("pagination.blockEnd", 2)
                .checkData("pagination.page", 1)
                .checkData("pagination.limit", 10)
                .checkData("pagination.totalCount", 11)
                .checkData("pagination.totalPage", 2)
    }

    @Test
    fun `v3_0 review info 구매후기 전체 조회 - 정상 조회`() {
        val prodNo = 10001875.toBigInteger()

        val tbReviews = mutableListOf<TbReview>().apply {
            add(DefaultObjectCreator.getTbReview.also {
                it.attachCount = 3
                it.orderSatisfaction = 1
                it.regDate = Date()
                tbReviewRepository.save(it)
            })
            add(DefaultObjectCreator.getTbReview.also {
                it.attachCount = 2
                it.orderSatisfaction = 1
                it.regDate = "2019-11-30 18:52:30".toDate()
                tbReviewRepository.save(it)
            })
            add(DefaultObjectCreator.getTbReview.also {
                it.attachCount = 5
                it.orderSatisfaction = 3
                tbReviewRepository.save(it)
            })
            add(DefaultObjectCreator.getTbReview.also {
                it.prodNo = 1000.toBigInteger()
                it.attachCount = 1
                it.orderSatisfaction = 4
                tbReviewRepository.save(it)
            })
        }

        tbReviews.apply {
            this.forEach { review ->
                review.content = "당신이 떠나시던 그 날은 그렇게 비가 왔어요"
                review.orderSatisfaction = 4
                tbReviewRepository.save(review)
            }
        }


        tbUserRepository.save(DefaultObjectCreator.getTbUser.apply {
            mId = 1345895
        })

        mutableListOf<TbReviewAttachFile>().apply {
            add(DefaultObjectCreator.getTbReviewAttachFile.also {
                it.reviewSeq = tbReviews[0].reviewSeq!!
                it.sortNo = 1
                tbReviewAttachFileRepository.save(it)
            })
            add(DefaultObjectCreator.getTbReviewAttachFile.also {
                it.reviewSeq = tbReviews[0].reviewSeq!!
                it.sortNo = 2
                it.delYn = YnFlag.Const.Y
                tbReviewAttachFileRepository.save(it)
            })
            add(DefaultObjectCreator.getTbReviewAttachFile.also {
                it.reviewSeq = tbReviews[1].reviewSeq!!
                it.sortNo = 1
                tbReviewAttachFileRepository.save(it)
            })
            add(DefaultObjectCreator.getTbReviewAttachFile.also {
                it.reviewSeq = tbReviews[0].reviewSeq!!
                it.sortNo = 2
                tbReviewAttachFileRepository.save(it)
            })
            add(DefaultObjectCreator.getTbReviewAttachFile.also {
                it.reviewSeq = tbReviews[1].reviewSeq!!
                it.sortNo = 2
                tbReviewAttachFileRepository.save(it)
            })
            add(DefaultObjectCreator.getTbReviewAttachFile.also {
                it.reviewSeq = tbReviews[2].reviewSeq!!
                it.sortNo = 1
                tbReviewAttachFileRepository.save(it)
            })
            add(DefaultObjectCreator.getTbReviewAttachFile.also {
                it.reviewSeq = tbReviews[2].reviewSeq!!
                it.sortNo = 2
                tbReviewAttachFileRepository.save(it)
            })
            add(DefaultObjectCreator.getTbReviewAttachFile.also {
                it.reviewSeq = tbReviews[3].reviewSeq!!
                it.sortNo = 1
                tbReviewAttachFileRepository.save(it)
            })
        }
        tbReviewProdInfoInheritRepository.save(DefaultObjectCreator.getTbReviewProdInfoInherit.apply {
            this.prodNo = prodNo
        })

        tbReviewProdInfoRepository.save(DefaultObjectCreator.getTbReviewProdInfo.apply {
            this.prodNo = prodNo
            this.photoCount = 6
            this.totalReviewCount = 3
            this.orderTotalPoint = 5

            this.originPhotoCount = 6
            this.originTotalReviewCount = 3
            this.originOrderTotalPoint = 5
        })
        tbReviewProdInfoRepository.save(DefaultObjectCreator.getTbReviewProdInfo.apply {
            this.prodNo = 1000.toBigInteger()
            this.photoCount = 1
            this.totalReviewCount = 1
            this.orderTotalPoint = 4

            this.originPhotoCount = 1
            this.originTotalReviewCount = 1
            this.originOrderTotalPoint = 4
        })

        dealProdRepository.save(DefaultObjectCreator.getDealProd.apply {
            this.prodNo = prodNo
            this.dealNo = 111.toBigInteger()
        }).also {
            prodRepository.save(DefaultObjectCreator.getProd.apply {
                this.prodNo = it.prodNo
            })
        }
        tbUserRepository.save(DefaultObjectCreator.getTbUser.apply {
            mId = 1345895
        })
        tbViewBasicProdInfoRepository.save(DefaultObjectCreator.getTbViewBasicProdInfo.apply {
            this.prodNo = prodNo
        })
        tbViewBasicMemberInfoRepository.save(DefaultObjectCreator.getTbViewBasicMemberInfo.apply {
            mId = 1345895
        })

        mvc.perform(MockMvcRequestBuilders.get("$prefix/$API_VERSION_3_0/{dealNo}/review/info", 111)
                            .headers(getHeaders.apply {
                                set(WmpHeaderKey.MID, "1111")
                            }))
                .andExpect(MockMvcResultMatchers.status().isOk)
                .andDo(MockMvcResultHandlers.print())

                .checkData("legacyReviewCount", 0)

                .checkData("satisfactionRate.satisfaction", 1.7)
                .checkData("satisfactionRate.rateItems[0].itemName", "5점")
                .checkData("satisfactionRate.rateItems[0].percentage", 0)
                .checkData("satisfactionRate.rateItems[1].itemName", "4점")
                .checkData("satisfactionRate.rateItems[1].percentage", 100)
                .checkData("satisfactionRate.rateItems[2].itemName", "3점")
                .checkData("satisfactionRate.rateItems[2].percentage", 0)
                .checkData("satisfactionRate.rateItems[3].itemName", "2점")
                .checkData("satisfactionRate.rateItems[3].percentage", 0)
                .checkData("satisfactionRate.rateItems[4].itemName", "1점")
                .checkData("satisfactionRate.rateItems[4].percentage", 0)

                .checkData("reviewList.reviewCount", 3)
                .checkSize("reviewList.reviews", 3)
                .checkData("reviewList.reviews[0].reviewSeq", tbReviews[0].reviewSeq!!.toInt())
                .checkData("reviewList.reviews[0].reviewContent", tbReviews[0].reviewContent)
                .checkData("reviewList.reviews[1].reviewSeq", tbReviews[2].reviewSeq!!.toInt())
                .checkData("reviewList.reviews[2].reviewSeq", tbReviews[1].reviewSeq!!.toInt())
                .checkData("reviewList.pagination.blockStart", 1)
                .checkData("reviewList.pagination.blockEnd", 1)
                .checkData("reviewList.pagination.page", 1)
                .checkData("reviewList.pagination.limit", 10)
                .checkData("reviewList.pagination.totalCount", 3)
                .checkData("reviewList.pagination.totalPage", 1)

        mvc.perform(MockMvcRequestBuilders.get("$prefix/$API_VERSION_3_0/{dealNo}/review/info", 111)
                            .headers(getHeaders.apply {
                                set(WmpHeaderKey.MID, "1111")
                            })
                            .param("limit", "2"))
                .andDo(MockMvcResultHandlers.print())
                .checkError(ResponseCode.NOT_RIGHT_RANGE_PARAMETER)
    }

    @Test
    fun `v3_0 review info 구매후기 전체 조회 - 상품 리뷰 비노출 설정시 리뷰 내용 삭제`() {
        val prodNo = 10001875.toBigInteger()

        val tbReviews = mutableListOf<TbReview>().apply {
            add(DefaultObjectCreator.getTbReview.also {
                it.attachCount = 3
                it.orderSatisfaction = 1
                tbReviewRepository.save(it)
            })
            add(DefaultObjectCreator.getTbReview.also {
                it.attachCount = 2
                it.orderSatisfaction = 1
                it.regDate = "2019-11-30 18:52:30".toDate()
                tbReviewRepository.save(it)
            })
            add(DefaultObjectCreator.getTbReview.also {
                it.attachCount = 5
                it.orderSatisfaction = 3
                tbReviewRepository.save(it)
            })
            add(DefaultObjectCreator.getTbReview.also {
                it.prodNo = 1000.toBigInteger()
                it.attachCount = 1
                it.orderSatisfaction = 4
                tbReviewRepository.save(it)
            })
        }

        tbUserRepository.save(DefaultObjectCreator.getTbUser.apply {
            mId = 1345895
        })

        mutableListOf<TbReviewAttachFile>().apply {
            add(DefaultObjectCreator.getTbReviewAttachFile.also {
                it.reviewSeq = tbReviews[0].reviewSeq!!
                it.sortNo = 1
                tbReviewAttachFileRepository.save(it)
            })
            add(DefaultObjectCreator.getTbReviewAttachFile.also {
                it.reviewSeq = tbReviews[0].reviewSeq!!
                it.sortNo = 2
                it.delYn = YnFlag.Const.Y
                tbReviewAttachFileRepository.save(it)
            })
            add(DefaultObjectCreator.getTbReviewAttachFile.also {
                it.reviewSeq = tbReviews[1].reviewSeq!!
                it.sortNo = 1
                tbReviewAttachFileRepository.save(it)
            })
            add(DefaultObjectCreator.getTbReviewAttachFile.also {
                it.reviewSeq = tbReviews[0].reviewSeq!!
                it.sortNo = 2
                tbReviewAttachFileRepository.save(it)
            })
            add(DefaultObjectCreator.getTbReviewAttachFile.also {
                it.reviewSeq = tbReviews[1].reviewSeq!!
                it.sortNo = 2
                tbReviewAttachFileRepository.save(it)
            })
            add(DefaultObjectCreator.getTbReviewAttachFile.also {
                it.reviewSeq = tbReviews[2].reviewSeq!!
                it.sortNo = 1
                tbReviewAttachFileRepository.save(it)
            })
            add(DefaultObjectCreator.getTbReviewAttachFile.also {
                it.reviewSeq = tbReviews[2].reviewSeq!!
                it.sortNo = 2
                tbReviewAttachFileRepository.save(it)
            })
            add(DefaultObjectCreator.getTbReviewAttachFile.also {
                it.reviewSeq = tbReviews[3].reviewSeq!!
                it.sortNo = 1
                tbReviewAttachFileRepository.save(it)
            })
        }
        tbReviewProdInfoInheritRepository.save(DefaultObjectCreator.getTbReviewProdInfoInherit.apply {
            this.prodNo = prodNo
        })

        tbReviewProdInfoRepository.save(DefaultObjectCreator.getTbReviewProdInfo.apply {
            this.prodNo = prodNo
            this.photoCount = 6
            this.totalReviewCount = 3
            this.orderTotalPoint = 5

            this.originPhotoCount = 6
            this.originTotalReviewCount = 3
            this.originOrderTotalPoint = 5
        })
        tbReviewProdInfoRepository.save(DefaultObjectCreator.getTbReviewProdInfo.apply {
            this.prodNo = 1000.toBigInteger()
            this.photoCount = 1
            this.totalReviewCount = 1
            this.orderTotalPoint = 4

            this.originPhotoCount = 1
            this.originTotalReviewCount = 1
            this.originOrderTotalPoint = 4
        })

        dealProdRepository.save(DefaultObjectCreator.getDealProd.apply {
            this.prodNo = prodNo
            this.dealNo = 111.toBigInteger()
        }).also {
            prodRepository.save(DefaultObjectCreator.getProd.apply {
                this.prodNo = it.prodNo
            })
        }
        tbUserRepository.save(DefaultObjectCreator.getTbUser.apply {
            mId = 1345895
        })
        tbViewBasicProdInfoRepository.save(DefaultObjectCreator.getTbViewBasicProdInfo.apply {
            this.prodNo = prodNo
            this.reviewDisp = ReviewExposeFlag.UnExpose
        })
        tbViewBasicMemberInfoRepository.save(DefaultObjectCreator.getTbViewBasicMemberInfo.apply {
            mId = 1345895
        })

        mvc.perform(MockMvcRequestBuilders.get("$prefix/$API_VERSION_3_0/{dealNo}/review/info", 111)
                            .headers(getHeaders.apply {
                                set(WmpHeaderKey.MID, "1111")
                            }))
                .andExpect(MockMvcResultMatchers.status().isOk)
                .andDo(MockMvcResultHandlers.print())

                .checkData("legacyReviewCount", 0)
                .checkData("satisfactionRate.satisfaction", 1.7)
                .checkData("reviewList.reviewCount", 3)
                .checkSize("reviewList.reviews", 3)
                .checkData("reviewList.reviews[0].reviewSeq", tbReviews[2].reviewSeq!!.toInt())
                .checkData("reviewList.reviews[0].isUserReported", false)
                .checkData("reviewList.reviews[0].reviewContent", "")
                .checkData("reviewList.reviews[1].reviewSeq", tbReviews[1].reviewSeq!!.toInt())
                .checkData("reviewList.reviews[1].isUserReported", false)
                .checkData("reviewList.reviews[1].reviewContent", "")
                .checkData("reviewList.reviews[2].reviewSeq", tbReviews[0].reviewSeq!!.toInt())
                .checkData("reviewList.reviews[2].isUserReported", false)
                .checkData("reviewList.reviews[2].reviewContent", "")
    }

    @Test
    fun `v3_0 review info 구매후기 전체 조회 - 유저 신고시 리뷰 내용 변경`() {
        val prodNo = 10001875.toBigInteger()

        val tbReviews = mutableListOf<TbReview>().apply {
            add(DefaultObjectCreator.getTbReview.also {
                it.attachCount = 3
                it.orderSatisfaction = 1
                tbReviewRepository.save(it)
            })
            add(DefaultObjectCreator.getTbReview.also {
                it.attachCount = 2
                it.orderSatisfaction = 1
                it.regDate = "2019-11-30 18:52:30".toDate()
                tbReviewRepository.save(it)
            })
            add(DefaultObjectCreator.getTbReview.also {
                it.attachCount = 5
                it.orderSatisfaction = 3
                tbReviewRepository.save(it)
            })
            add(DefaultObjectCreator.getTbReview.also {
                it.prodNo = 1000.toBigInteger()
                it.attachCount = 1
                it.orderSatisfaction = 4
                tbReviewRepository.save(it)
            })
        }

        tbUserRepository.save(DefaultObjectCreator.getTbUser.apply {
            mId = 1345895
        })

        mutableListOf<TbReviewAttachFile>().apply {
            add(DefaultObjectCreator.getTbReviewAttachFile.also {
                it.reviewSeq = tbReviews[0].reviewSeq!!
                it.sortNo = 1
                tbReviewAttachFileRepository.save(it)
            })
            add(DefaultObjectCreator.getTbReviewAttachFile.also {
                it.reviewSeq = tbReviews[0].reviewSeq!!
                it.sortNo = 2
                it.delYn = YnFlag.Const.Y
                tbReviewAttachFileRepository.save(it)
            })
            add(DefaultObjectCreator.getTbReviewAttachFile.also {
                it.reviewSeq = tbReviews[1].reviewSeq!!
                it.sortNo = 1
                tbReviewAttachFileRepository.save(it)
            })
            add(DefaultObjectCreator.getTbReviewAttachFile.also {
                it.reviewSeq = tbReviews[0].reviewSeq!!
                it.sortNo = 2
                tbReviewAttachFileRepository.save(it)
            })
            add(DefaultObjectCreator.getTbReviewAttachFile.also {
                it.reviewSeq = tbReviews[1].reviewSeq!!
                it.sortNo = 2
                tbReviewAttachFileRepository.save(it)
            })
            add(DefaultObjectCreator.getTbReviewAttachFile.also {
                it.reviewSeq = tbReviews[2].reviewSeq!!
                it.sortNo = 1
                tbReviewAttachFileRepository.save(it)
            })
            add(DefaultObjectCreator.getTbReviewAttachFile.also {
                it.reviewSeq = tbReviews[2].reviewSeq!!
                it.sortNo = 2
                tbReviewAttachFileRepository.save(it)
            })
            add(DefaultObjectCreator.getTbReviewAttachFile.also {
                it.reviewSeq = tbReviews[3].reviewSeq!!
                it.sortNo = 1
                tbReviewAttachFileRepository.save(it)
            })
        }
        tbReviewProdInfoInheritRepository.save(DefaultObjectCreator.getTbReviewProdInfoInherit.apply {
            this.prodNo = prodNo
        })

        tbReviewProdInfoRepository.save(DefaultObjectCreator.getTbReviewProdInfo.apply {
            this.prodNo = prodNo
            this.photoCount = 6
            this.totalReviewCount = 3
            this.orderTotalPoint = 5
            this.originPhotoCount = 6
            this.originTotalReviewCount = 3
            this.originOrderTotalPoint = 5
        })
        tbReviewProdInfoRepository.save(DefaultObjectCreator.getTbReviewProdInfo.apply {
            this.prodNo = 1000.toBigInteger()
            this.photoCount = 1
            this.totalReviewCount = 1
            this.orderTotalPoint = 4

            this.originPhotoCount = 1
            this.originTotalReviewCount = 1
            this.originOrderTotalPoint = 4
        })

        dealProdRepository.save(DefaultObjectCreator.getDealProd.apply {
            this.prodNo = prodNo
            this.dealNo = 111.toBigInteger()
        }).also {
            prodRepository.save(DefaultObjectCreator.getProd.apply {
                this.prodNo = it.prodNo
            })
        }
        tbUserRepository.save(DefaultObjectCreator.getTbUser.apply {
            mId = 1345895
        })
        tbViewBasicProdInfoRepository.save(DefaultObjectCreator.getTbViewBasicProdInfo.apply {
            this.prodNo = prodNo
            this.reviewDisp = ReviewExposeFlag.UnExpose
        })
        tbViewBasicMemberInfoRepository.save(DefaultObjectCreator.getTbViewBasicMemberInfo.apply {
            mId = 1345895
        })

        tbUserReportRepository.save(DefaultObjectCreator.getTbUserReport.apply {
            this.reportedMId = tbReviews.get(0).reviewMId
            this.reportMId = 1111L
        })

        mvc.perform(MockMvcRequestBuilders.get("$prefix/$API_VERSION_3_0/{dealNo}/review/info", 111)
                            .headers(getHeaders.apply {
                                set(WmpHeaderKey.MID, "1111")
                            }))
                .andExpect(MockMvcResultMatchers.status().isOk)
                .andDo(MockMvcResultHandlers.print())

                .checkData("legacyReviewCount", 0)
                .checkData("satisfactionRate.satisfaction", 1.7)
                .checkData("reviewList.reviewCount", 3)
                .checkSize("reviewList.reviews", 3)
                .checkData("reviewList.reviews[0].reviewSeq", tbReviews[2].reviewSeq!!.toInt())
                .checkData("reviewList.reviews[0].isUserReported", true)
                .checkData("reviewList.reviews[1].reviewSeq", tbReviews[1].reviewSeq!!.toInt())
                .checkData("reviewList.reviews[1].isUserReported", true)
                .checkData("reviewList.reviews[2].reviewSeq", tbReviews[0].reviewSeq!!.toInt())
                .checkData("reviewList.reviews[2].isUserReported", true)
    }

    @Test
    fun `v3_0 review info 구매후기 전체 조회 - 카테고리 리뷰 비노출 설정시 리뷰 내용 삭제`() {
        val prodNo = 10001875.toBigInteger()

        val tbReviews = mutableListOf<TbReview>().apply {
            add(DefaultObjectCreator.getTbReview.also {
                it.attachCount = 3
                it.orderSatisfaction = 1
                tbReviewRepository.save(it)
            })
            add(DefaultObjectCreator.getTbReview.also {
                it.attachCount = 2
                it.orderSatisfaction = 1
                it.regDate = "2019-11-30 18:52:30".toDate()
                tbReviewRepository.save(it)
            })
            add(DefaultObjectCreator.getTbReview.also {
                it.attachCount = 5
                it.orderSatisfaction = 3
                tbReviewRepository.save(it)
            })
            add(DefaultObjectCreator.getTbReview.also {
                it.prodNo = 1000.toBigInteger()
                it.attachCount = 1
                it.orderSatisfaction = 4
                tbReviewRepository.save(it)
            })
        }

        tbUserRepository.save(DefaultObjectCreator.getTbUser.apply {
            mId = 1345895
        })

        mutableListOf<TbReviewAttachFile>().apply {
            add(DefaultObjectCreator.getTbReviewAttachFile.also {
                it.reviewSeq = tbReviews[0].reviewSeq!!
                it.sortNo = 1
                tbReviewAttachFileRepository.save(it)
            })
            add(DefaultObjectCreator.getTbReviewAttachFile.also {
                it.reviewSeq = tbReviews[0].reviewSeq!!
                it.sortNo = 2
                it.delYn = YnFlag.Const.Y
                tbReviewAttachFileRepository.save(it)
            })
            add(DefaultObjectCreator.getTbReviewAttachFile.also {
                it.reviewSeq = tbReviews[1].reviewSeq!!
                it.sortNo = 1
                tbReviewAttachFileRepository.save(it)
            })
            add(DefaultObjectCreator.getTbReviewAttachFile.also {
                it.reviewSeq = tbReviews[0].reviewSeq!!
                it.sortNo = 2
                tbReviewAttachFileRepository.save(it)
            })
            add(DefaultObjectCreator.getTbReviewAttachFile.also {
                it.reviewSeq = tbReviews[1].reviewSeq!!
                it.sortNo = 2
                tbReviewAttachFileRepository.save(it)
            })
            add(DefaultObjectCreator.getTbReviewAttachFile.also {
                it.reviewSeq = tbReviews[2].reviewSeq!!
                it.sortNo = 1
                tbReviewAttachFileRepository.save(it)
            })
            add(DefaultObjectCreator.getTbReviewAttachFile.also {
                it.reviewSeq = tbReviews[2].reviewSeq!!
                it.sortNo = 2
                tbReviewAttachFileRepository.save(it)
            })
            add(DefaultObjectCreator.getTbReviewAttachFile.also {
                it.reviewSeq = tbReviews[3].reviewSeq!!
                it.sortNo = 1
                tbReviewAttachFileRepository.save(it)
            })
        }
        tbReviewProdInfoInheritRepository.save(DefaultObjectCreator.getTbReviewProdInfoInherit.apply {
            this.prodNo = prodNo
        })

        tbReviewProdInfoRepository.save(DefaultObjectCreator.getTbReviewProdInfo.apply {
            this.prodNo = prodNo
            this.photoCount = 6
            this.totalReviewCount = 3
            this.orderTotalPoint = 5

            this.originPhotoCount = 6
            this.originTotalReviewCount = 3
            this.originOrderTotalPoint = 5
        })
        tbReviewProdInfoRepository.save(DefaultObjectCreator.getTbReviewProdInfo.apply {
            this.prodNo = 1000.toBigInteger()
            this.photoCount = 1
            this.totalReviewCount = 1
            this.orderTotalPoint = 4

            this.originPhotoCount = 1
            this.originTotalReviewCount = 1
            this.originOrderTotalPoint = 4
        })

        dealProdRepository.save(DefaultObjectCreator.getDealProd.apply {
            this.prodNo = prodNo
            this.dealNo = 111.toBigInteger()
        }).also {
            prodRepository.save(DefaultObjectCreator.getProd.apply {
                this.prodNo = it.prodNo
            })
        }
        tbUserRepository.save(DefaultObjectCreator.getTbUser.apply {
            mId = 1345895
        })
        tbViewBasicProdInfoRepository.save(DefaultObjectCreator.getTbViewBasicProdInfo.apply {
            this.prodNo = prodNo
            this.reviewDisp = ReviewExposeFlag.Expose
        })
        tbViewMngRestrictionInfoRepository.save(DefaultObjectCreator.getTbViewMngRestrictionInfo.apply {
            cateCd = 0
            useYn = ReviewExposeFlag.UnExposeLowerCase
        })

        tbViewBasicMemberInfoRepository.save(DefaultObjectCreator.getTbViewBasicMemberInfo.apply {
            mId = 1345895
        })

        mvc.perform(MockMvcRequestBuilders.get("$prefix/$API_VERSION_3_0/{dealNo}/review/info", 111)
                            .headers(getHeaders.apply {
                                set(WmpHeaderKey.MID, "1111")
                            }))
                .andExpect(MockMvcResultMatchers.status().isOk)
                .andDo(MockMvcResultHandlers.print())

                .checkData("legacyReviewCount", 0)
                .checkData("satisfactionRate.satisfaction", 1.7)
                .checkData("reviewList.reviewCount", 3)
                .checkSize("reviewList.reviews", 3)
                .checkData("reviewList.reviews[0].reviewSeq", tbReviews[2].reviewSeq!!.toInt())
                .checkData("reviewList.reviews[0].reviewContent", "")
                .checkData("reviewList.reviews[1].reviewSeq", tbReviews[1].reviewSeq!!.toInt())
                .checkData("reviewList.reviews[1].reviewContent", "")
                .checkData("reviewList.reviews[2].reviewSeq", tbReviews[0].reviewSeq!!.toInt())
                .checkData("reviewList.reviews[2].reviewContent", "")
    }

    @Test
    fun `v3_0 review info best 딜 구매후기 리스트 조회 - 리뷰 리스트는 해당 딜 번호로 정렬 방식에 따라 바뀌어야 한다`() {
        val prodNo = 10001875.toBigInteger()

        val tbReviews = mutableListOf<TbReview>().apply {
            add(DefaultObjectCreator.getTbReview.also {
                it.totalSatisfaction = 2
                tbReviewRepository.save(it)
            })
            add(DefaultObjectCreator.getTbReview.also {
                it.score = 130F
                it.totalSatisfaction = 5
                tbReviewRepository.save(it)
            })
            add(DefaultObjectCreator.getTbReview.also {
                it.totalSatisfaction = 4
                tbReviewRepository.save(it)
            })
            add(DefaultObjectCreator.getTbReview.also {
                it.totalSatisfaction = 5
                tbReviewRepository.save(it)
            })
            add(DefaultObjectCreator.getTbReview.also {
                it.totalSatisfaction = 4
                tbReviewRepository.save(it)
            })
            add(DefaultObjectCreator.getTbReview.also {
                it.totalSatisfaction = 5
                tbReviewRepository.save(it)
            })
        }.apply {
            forEach {
                it.regDate = Date()
            }
        }.run {
            tbReviewRepository.saveAll(this)
        }

        tbUserRepository.save(DefaultObjectCreator.getTbUser.apply {
            mId = 1345895
        })
        tbViewBasicMemberInfoRepository.save(DefaultObjectCreator.getTbViewBasicMemberInfo.apply {
            mId = 1345895
        })
        tbViewBasicProdInfoRepository.save(DefaultObjectCreator.getTbViewBasicProdInfo.apply {
            this.prodNo = prodNo
        })
        tbViewMngRestrictionInfoRepository.save(DefaultObjectCreator.getTbViewMngRestrictionInfo)
        dealProdRepository.save(DefaultObjectCreator.getDealProd)
        prodRepository.save(DefaultObjectCreator.getProd.apply {
            this.prodNo = prodNo
        })
        tbReviewProdInfoRepository.save(DefaultObjectCreator.getTbReviewProdInfo.apply {
            this.prodNo = prodNo
            this.totalReviewCount = 6
            this.originTotalReviewCount = 6
        })

        tbReviews.apply {
            this.forEach { review ->
                review.content = "당신이 떠나시던 그 날은 그렇게 비가 왔어요"
                review.orderSatisfaction = 4
                tbReviewRepository.save(review)
            }
        }

        mvc.perform(MockMvcRequestBuilders.get("$prefix/$API_VERSION_3_0/{dealNo}/review/info/best", 1234567890)
                            .headers(getHeaders))
                .andExpect(MockMvcResultMatchers.status().isOk)
                .andDo(MockMvcResultHandlers.print())
                .checkData("reviewList.reviewCount", 6)
                .checkSize("reviewList.reviews", 5)
                .checkData("reviewList.reviews[0].reviewSeq", tbReviews[1].reviewSeq!!.toInt())
                .checkData("reviewList.reviews[1].reviewSeq", tbReviews[5].reviewSeq!!.toInt())
                .checkData("reviewList.pagination.blockStart", 1)
                .checkData("reviewList.pagination.blockEnd", 2)
                .checkData("reviewList.pagination.page", 1)
                .checkData("reviewList.pagination.limit", 5)
                .checkData("reviewList.pagination.totalCount", 6)
                .checkData("reviewList.pagination.totalPage", 2)
    }
}