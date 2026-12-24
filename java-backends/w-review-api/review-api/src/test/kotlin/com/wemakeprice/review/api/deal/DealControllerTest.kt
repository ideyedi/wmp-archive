package com.wemakeprice.review.api.deal

import com.wemakeprice.green.web.client.header.WmpHeaderKey
import com.wemakeprice.review.DefaultObjectCreator.getDealProd
import com.wemakeprice.review.DefaultObjectCreator.getProd
import com.wemakeprice.review.DefaultObjectCreator.getTbReview
import com.wemakeprice.review.DefaultObjectCreator.getTbReviewAttachFile
import com.wemakeprice.review.DefaultObjectCreator.getTbReviewProdInfo
import com.wemakeprice.review.DefaultObjectCreator.getTbReviewProdInfoInherit
import com.wemakeprice.review.DefaultObjectCreator.getTbUser
import com.wemakeprice.review.DefaultObjectCreator.getTbViewBasicMemberInfo
import com.wemakeprice.review.DefaultObjectCreator.getTbViewBasicProdInfo
import com.wemakeprice.review.DefaultObjectCreator.getTbViewMngRestrictionInfo
import com.wemakeprice.review.abstracts.ReviewControllerTestAbstract
import com.wemakeprice.review.abstracts.checkData
import com.wemakeprice.review.abstracts.checkEmpty
import com.wemakeprice.review.abstracts.checkSize
import com.wemakeprice.review.common.enums.Review20SortType
import com.wemakeprice.review.common.enums.Review20ViewScoreType
import com.wemakeprice.review.config.RedisCacheConfig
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
import java.math.BigInteger

class DealControllerTest : ReviewControllerTestAbstract() {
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
    private lateinit var tbReviewReportRepository: TbReviewReportRepository

    @Autowired
    private lateinit var tbReviewAttachFileRepository: TbReviewAttachFileRepository

    @Autowired
    private lateinit var tbUserRepository: TbUserRepository

    @Autowired
    private lateinit var tbUserRankingDailyRepository: TbUserRankingDailyRepository

    @Autowired
    private lateinit var tbViewBasicMemberInfoRepository: TbViewBasicMemberInfoRepository

    @Autowired
    private lateinit var tbViewBasicProdInfoRepository: TbViewBasicProdInfoRepository

    @Autowired
    private lateinit var tbViewMngRestrictionInfoRepository: TbViewMngRestrictionInfoRepository

    @Autowired
    private lateinit var tbViewOrderShippingInfoRepository: TbViewOrderShippingInfoRepository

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
        tbReviewReportRepository.deleteAllInBatch()
        tbReviewAttachFileRepository.deleteAllInBatch()
        tbUserRepository.deleteAllInBatch()
        tbUserRankingDailyRepository.deleteAllInBatch()
        tbViewBasicMemberInfoRepository.deleteAllInBatch()
        tbViewBasicProdInfoRepository.deleteAllInBatch()
        tbViewMngRestrictionInfoRepository.deleteAllInBatch()
        tbViewOrderShippingInfoRepository.deleteAllInBatch()

        clearAllCache()
    }

    fun clearAllCache() {
        redisCacheManager.getCache(RedisCacheConfig.DEAL_BEST_REVIEWS_CACHE_KEY)?.clear()
        redisCacheManager.getCache(RedisCacheConfig.DEAL_REVIEWS_CACHE_KEY)?.clear()
        redisCacheManager.getCache(RedisCacheConfig.DEAL_SATISFACTIONS_CACHE_KEY)?.clear()
        redisCacheManager.getCache(RedisCacheConfig.DEAL_SATISFACTION_RATES_CACHE_KEY)?.clear()
        redisCacheManager.getCache(RedisCacheConfig.DEAL_REVIEW_COUNTS_CACHE_KEY)?.clear()
        redisCacheManager.getCache(RedisCacheConfig.DEAL_PHOTO_REVIEW_COUNTS_CACHE_KEY)?.clear()
    }

    @Test
    fun `구매후기 리스트 조회 - 해당 딜의 리뷰가 없음`() {
        mutableListOf<TbReview>().apply {
            add(getTbReview.also {
                tbReviewRepository.save(it)
            })
        }

        dealProdRepository.save(getDealProd).also {
            prodRepository.save(getProd.apply {
                this.prodNo = it.prodNo
            })
        }

        mvc.perform(MockMvcRequestBuilders.get("$prefix/{dealNo}/review", 11)
                            .headers(getHeaders)
                            .param("page", "1"))
                .andExpect(MockMvcResultMatchers.status().isOk)
                .andDo(MockMvcResultHandlers.print())
                .checkData("reviewCount", 0)
                .checkEmpty("reviews")
                .checkData("pagination.blockStart", 1)
                .checkData("pagination.blockEnd", 1)
                .checkData("pagination.page", 1)
                .checkData("pagination.limit", 10)
                .checkData("pagination.totalCount", 0)
                .checkData("pagination.totalPage", 0)
    }

    @Test
    fun `구매후기 리스트 조회 - 리뷰 리스트는 해당 딜 번호로 기본 정렬 순서에 따라야 한다`() {
        val prodNo = 10001875.toBigInteger()
        val prodNo2 = 111.toBigInteger()

        val tbReviews = mutableListOf<TbReview>().apply {
            for (i in (0..14)) {
                add(getTbReview.also {
                    tbReviewRepository.save(it)
                })
            }

            for (i in (0..3)) {
                add(getTbReview.also {
                    it.prodNo = prodNo2
                    tbReviewRepository.save(it)
                })
            }
        }

        dealProdRepository.save(getDealProd)
        prodRepository.save(getProd.apply {
            this.prodNo = prodNo
        })
        tbReviewProdInfoRepository.save(getTbReviewProdInfo.apply {
            this.prodNo = prodNo
            this.totalReviewCount = 15

            this.originTotalReviewCount = 15
        })

        dealProdRepository.save(getDealProd.apply {
            this.dealNo = 12341234.toBigInteger()
            this.prodNo = prodNo2
        })
        prodRepository.save(getProd.apply {
            this.prodNo = prodNo2
        })
        tbReviewProdInfoRepository.save(getTbReviewProdInfo.apply {
            this.prodNo = prodNo2
            this.totalReviewCount = 4

            this.originTotalReviewCount = 4
        })

        dealProdRepository.save(getDealProd.apply {
            this.prodNo = 112.toBigInteger()
            this.useYn = YnFlag.Const.N
        })
        prodRepository.save(getProd.apply {
            this.prodNo = 112.toBigInteger()
        })


        tbUserRepository.save(getTbUser.apply {
            mId = 1345895
        })
        tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo.apply {
            mId = 1345895
        })
        tbViewBasicProdInfoRepository.save(getTbViewBasicProdInfo)
        tbViewBasicProdInfoRepository.save(getTbViewBasicProdInfo.apply {
            this.prodNo = prodNo2
        })
        tbViewMngRestrictionInfoRepository.save(getTbViewMngRestrictionInfo)
        tbViewMngRestrictionInfoRepository.save(getTbViewMngRestrictionInfo.apply {
            this.prodNo = prodNo2
        })
        tbReviewRepository.save(
                tbReviewRepository.findByReviewSeq(tbReviews[4].reviewSeq!!)!!.apply {
                    score = 130F
                }
        )

        mvc.perform(MockMvcRequestBuilders.get("$prefix/{dealNo}/review", 1234567890)
                            .headers(getHeaders)
                            .param("page", "1"))
                .andExpect(MockMvcResultMatchers.status().isOk)
                .andDo(MockMvcResultHandlers.print())
                .checkData("reviewCount", 15)
                .checkSize("reviews", 10)
                .checkData("reviews[0].reviewSeq", tbReviews[4].reviewSeq!!.toInt())
                .checkData("reviews[1].reviewSeq", tbReviews[14].reviewSeq!!.toInt())
                .checkData("pagination.blockStart", 1)
                .checkData("pagination.blockEnd", 2)
                .checkData("pagination.page", 1)
                .checkData("pagination.limit", 10)
                .checkData("pagination.totalCount", 15)
                .checkData("pagination.totalPage", 2)

        mvc.perform(MockMvcRequestBuilders.get("$prefix/{dealNo}/review", 1234567890)
                            .headers(getHeaders)
                            .param("page", "2"))
                .andExpect(MockMvcResultMatchers.status().isOk)
                .andDo(MockMvcResultHandlers.print())
                .checkData("reviewCount", 15)
                .checkSize("reviews", 5)
                .checkData("reviews[0].reviewSeq", tbReviews[5].reviewSeq!!.toInt())
                .checkData("reviews[1].reviewSeq", tbReviews[3].reviewSeq!!.toInt())
                .checkData("pagination.blockStart", 1)
                .checkData("pagination.blockEnd", 2)
                .checkData("pagination.page", 2)
                .checkData("pagination.limit", 10)
                .checkData("pagination.totalCount", 15)
                .checkData("pagination.totalPage", 2)

        mvc.perform(MockMvcRequestBuilders.get("$prefix/{dealNo}/review", 12341234)
                            .headers(getHeaders)
                            .param("page", "1"))
                .andExpect(MockMvcResultMatchers.status().isOk)
                .andDo(MockMvcResultHandlers.print())
                .checkData("reviewCount", 4)
    }

    @Test
    fun `구매후기 리스트 조회 - 리뷰 리스트는 해당 딜 번호로 정렬 방식에 따라 바뀌어야 한다`() {
        val prodNo = 10001875.toBigInteger()

        val tbReviews = mutableListOf<TbReview>().apply {
            add(getTbReview.also {
                it.orderSatisfaction = 2
                tbReviewRepository.save(it)
            })
            add(getTbReview.also {
                it.score = 130F
                it.orderSatisfaction = 5
                tbReviewRepository.save(it)
            })
            add(getTbReview.also {
                it.orderSatisfaction = 4
                tbReviewRepository.save(it)
            })
            add(getTbReview.also {
                it.orderSatisfaction = 5
                tbReviewRepository.save(it)
            })
            add(getTbReview.also {
                it.orderSatisfaction = 4
                tbReviewRepository.save(it)
            })
            add(getTbReview.also {
                it.orderSatisfaction = 5
                tbReviewRepository.save(it)
            })
        }

        tbUserRepository.save(getTbUser.apply {
            mId = 1345895
        })
        tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo.apply {
            mId = 1345895
        })
        tbViewBasicProdInfoRepository.save(getTbViewBasicProdInfo.apply {
            this.prodNo = prodNo
        })
        tbViewMngRestrictionInfoRepository.save(getTbViewMngRestrictionInfo)
        dealProdRepository.save(getDealProd)
        prodRepository.save(getProd.apply {
            this.prodNo = prodNo
        })
        tbReviewProdInfoRepository.save(getTbReviewProdInfo.apply {
            this.prodNo = prodNo
            this.totalReviewCount = 6
            this.originOrderTotalPoint = 6

            this.originOrderTotalPoint = 6
            this.originTotalReviewCount = 6
        })

        mvc.perform(MockMvcRequestBuilders.get("$prefix/{dealNo}/review", 1234567890)
                            .headers(getHeaders)
                            .param("page", "1")
                            .param("limit", "2"))
                .andExpect(MockMvcResultMatchers.status().isOk)
                .andDo(MockMvcResultHandlers.print())
                .checkData("reviewCount", 6)
                .checkSize("reviews", 2)
                .checkData("reviews[0].reviewSeq", tbReviews[1].reviewSeq!!.toInt())
                .checkData("reviews[1].reviewSeq", tbReviews[5].reviewSeq!!.toInt())
                .checkData("pagination.blockStart", 1)
                .checkData("pagination.blockEnd", 3)
                .checkData("pagination.page", 1)
                .checkData("pagination.limit", 2)
                .checkData("pagination.totalCount", 6)
                .checkData("pagination.totalPage", 3)

        mvc.perform(MockMvcRequestBuilders.get("$prefix/{dealNo}/review", 1234567890)
                            .headers(getHeaders)
                            .param("page", "1")
                            .param("limit", "2")
                            .param("sortType", Review20SortType.RECENTLY.name))
                .andExpect(MockMvcResultMatchers.status().isOk)
                .andDo(MockMvcResultHandlers.print())
                .checkData("reviewCount", 6)
                .checkSize("reviews", 2)
                .checkData("reviews[0].reviewSeq", tbReviews[5].reviewSeq!!.toInt())
                .checkData("reviews[1].reviewSeq", tbReviews[4].reviewSeq!!.toInt())
                .checkData("pagination.blockStart", 1)
                .checkData("pagination.blockEnd", 3)
                .checkData("pagination.page", 1)
                .checkData("pagination.limit", 2)
                .checkData("pagination.totalCount", 6)
                .checkData("pagination.totalPage", 3)

        mvc.perform(MockMvcRequestBuilders.get("$prefix/{dealNo}/review", 1234567890)
                            .headers(getHeaders)
                            .param("page", "1")
                            .param("limit", "2")
                            .param("sortType", Review20SortType.RECENTLY.name)
                            .param("viewScoreType", Review20ViewScoreType.SCORE4.name))
                .andExpect(MockMvcResultMatchers.status().isOk)
                .andDo(MockMvcResultHandlers.print())
                .checkData("reviewCount", 2)
                .checkSize("reviews", 2)
                .checkData("reviews[0].reviewSeq", tbReviews[4].reviewSeq!!.toInt())
                .checkData("reviews[1].reviewSeq", tbReviews[2].reviewSeq!!.toInt())
                .checkData("pagination.blockStart", 1)
                .checkData("pagination.blockEnd", 1)
                .checkData("pagination.page", 1)
                .checkData("pagination.limit", 2)
                .checkData("pagination.totalCount", 2)
                .checkData("pagination.totalPage", 1)

        mvc.perform(MockMvcRequestBuilders.get("$prefix/{dealNo}/review", 1234567890)
                            .headers(getHeaders)
                            .param("page", "1")
                            .param("limit", "2")
                            .param("sortType", Review20SortType.BEST.name)
                            .param("viewScoreType", Review20ViewScoreType.SCORE5.name))
                .andExpect(MockMvcResultMatchers.status().isOk)
                .andDo(MockMvcResultHandlers.print())
                .checkData("reviewCount", 3)
                .checkSize("reviews", 2)
                .checkData("reviews[0].reviewSeq", tbReviews[1].reviewSeq!!.toInt())
                .checkData("reviews[1].reviewSeq", tbReviews[5].reviewSeq!!.toInt())
                .checkData("pagination.blockStart", 1)
                .checkData("pagination.blockEnd", 2)
                .checkData("pagination.page", 1)
                .checkData("pagination.limit", 2)
                .checkData("pagination.totalCount", 3)
                .checkData("pagination.totalPage", 2)
    }

    @Test
    fun `구매후기 사진 전체 조회 - 등록되지 않은 딜`() {
        dealProdRepository.save(getDealProd)

        mutableListOf<TbReviewAttachFile>().apply {
            getTbReview.also {
                tbReviewRepository.save(it)
            }.also {
                tbUserRepository.save(getTbUser.apply {
                    mId = it.reviewMId
                })
                tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo.apply {
                    mId = it.reviewMId
                })
            }.let { tbReview ->
                add(getTbReviewAttachFile.also {
                    it.reviewSeq = tbReview.reviewSeq!!
                    tbReviewAttachFileRepository.save(it)
                })
            }
        }

        mvc.perform(MockMvcRequestBuilders.get("$prefix/{dealNo}/review/photo", 2222)
                            .headers(getHeaders.apply {
                                set(WmpHeaderKey.MID, "1111")
                            })
                            .param("page", "1"))
                .andExpect(MockMvcResultMatchers.status().isOk)
                .andDo(MockMvcResultHandlers.print())
                .checkData("photoReviewCount", 0)
                .checkEmpty("photoReviewImages")
    }

    @Test
    fun `구매후기 사진 전체 조회 - 정상 조회`() {
        getDealProd.also {
            dealProdRepository.save(it)
        }.also {
            prodRepository.save(getProd.apply {
                this.prodNo = it.prodNo
            })
        }
        getDealProd.also {
            it.dealNo = BigInteger.valueOf(1111)
            it.prodNo = BigInteger.valueOf(1000)
            dealProdRepository.save(it)
        }.also {
            prodRepository.save(getProd.apply {
                this.prodNo = it.prodNo
            })
        }

        val tbReviews = mutableListOf<TbReview>().apply {
            add(getTbReview.also {
                tbReviewRepository.save(it)
            })
            add(getTbReview.also {
                it.regDate = "2019-11-30 18:52:30".toDate()
                tbReviewRepository.save(it)
            })
            add(getTbReview.also {
                tbReviewRepository.save(it)
            })
            add(getTbReview.also {
                it.prodNo = 1000.toBigInteger()
                tbReviewRepository.save(it)
            })
        }

        tbUserRepository.save(getTbUser.apply {
            mId = 1345895
        })

        tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo.apply {
            mId = 1345895
        })

        val tbReviewAttachFiles = mutableListOf<TbReviewAttachFile>().apply {
            add(getTbReviewAttachFile.also {
                it.reviewSeq = tbReviews[0].reviewSeq!!
                it.sortNo = 1
                tbReviewAttachFileRepository.save(it)
            })
            add(getTbReviewAttachFile.also {
                it.reviewSeq = tbReviews[0].reviewSeq!!
                it.sortNo = 2
                it.delYn = YnFlag.Const.Y
                tbReviewAttachFileRepository.save(it)
            })
            add(getTbReviewAttachFile.also {
                it.reviewSeq = tbReviews[1].reviewSeq!!
                it.sortNo = 1
                tbReviewAttachFileRepository.save(it)
            })
            add(getTbReviewAttachFile.also {
                it.reviewSeq = tbReviews[0].reviewSeq!!
                it.sortNo = 2
                tbReviewAttachFileRepository.save(it)
            })
            add(getTbReviewAttachFile.also {
                it.reviewSeq = tbReviews[1].reviewSeq!!
                it.sortNo = 2
                tbReviewAttachFileRepository.save(it)
            })
            add(getTbReviewAttachFile.also {
                it.reviewSeq = tbReviews[2].reviewSeq!!
                it.sortNo = 1
                tbReviewAttachFileRepository.save(it)
            })
            add(getTbReviewAttachFile.also {
                it.reviewSeq = tbReviews[2].reviewSeq!!
                it.sortNo = 2
                tbReviewAttachFileRepository.save(it)
            })
            add(getTbReviewAttachFile.also {
                it.reviewSeq = tbReviews[3].reviewSeq!!
                it.sortNo = 1
                tbReviewAttachFileRepository.save(it)
            })
        }

        val prodNo = 10001875.toBigInteger()

        tbReviewProdInfoRepository.save(getTbReviewProdInfo.apply {
            this.prodNo = prodNo
            this.photoCount = 6
            this.originPhotoCount = 6
        })
        tbViewBasicProdInfoRepository.save(getTbViewBasicProdInfo.apply {
            this.prodNo = prodNo
        })
        tbViewMngRestrictionInfoRepository.save(getTbViewMngRestrictionInfo.apply {
            this.prodNo = prodNo
        })
        tbReviewProdInfoRepository.save(getTbReviewProdInfo.apply {
            this.prodNo = 1000.toBigInteger()
            this.photoCount = 1

            this.originPhotoCount = 1
        })

        mvc.perform(MockMvcRequestBuilders.get("$prefix/{dealNo}/review/photo", 1234567890)
                            .headers(getHeaders.apply {
                                set(WmpHeaderKey.MID, "1111")
                            })
                            .param("page", "1"))
                .andExpect(MockMvcResultMatchers.status().isOk)
                .andDo(MockMvcResultHandlers.print())
                .checkData("photoReviewCount", 6)
                .checkSize("photoReviewImages", 6)
                .checkData("photoReviewImages[0].mId", "MTM0NTg5NQ==")
                .checkData("photoReviewImages[0].reviewSeq", tbReviews[2].reviewSeq!!.toInt())
                .checkData("photoReviewImages[0].attachSeq", tbReviewAttachFiles[5].attachSeq!!.toInt())
                .checkData("photoReviewImages[1].reviewSeq", tbReviews[2].reviewSeq!!.toInt())
                .checkData("photoReviewImages[1].attachSeq", tbReviewAttachFiles[6].attachSeq!!.toInt())
                .checkData("photoReviewImages[2].reviewSeq", tbReviews[1].reviewSeq!!.toInt())
                .checkData("photoReviewImages[2].attachSeq", tbReviewAttachFiles[2].attachSeq!!.toInt())
                .checkData("photoReviewImages[3].reviewSeq", tbReviews[1].reviewSeq!!.toInt())
                .checkData("photoReviewImages[3].attachSeq", tbReviewAttachFiles[4].attachSeq!!.toInt())
                .checkData("photoReviewImages[4].reviewSeq", tbReviews[0].reviewSeq!!.toInt())
                .checkData("photoReviewImages[4].attachSeq", tbReviewAttachFiles[0].attachSeq!!.toInt())
                .checkData("photoReviewImages[5].reviewSeq", tbReviews[0].reviewSeq!!.toInt())
                .checkData("photoReviewImages[5].attachSeq", tbReviewAttachFiles[3].attachSeq!!.toInt())
    }

    @Test
    fun `구매후기 전체 조회 - 정상 조회`() {
        val prodNo = 10001875.toBigInteger()

        val tbReviews = mutableListOf<TbReview>().apply {
            add(getTbReview.also {
                it.attachCount = 3
                it.orderSatisfaction = 1
                tbReviewRepository.save(it)
            })
            add(getTbReview.also {
                it.attachCount = 2
                it.orderSatisfaction = 1
                it.regDate = "2019-11-30 18:52:30".toDate()
                tbReviewRepository.save(it)
            })
            add(getTbReview.also {
                it.attachCount = 5
                it.orderSatisfaction = 3
                tbReviewRepository.save(it)
            })
            add(getTbReview.also {
                it.prodNo = 1000.toBigInteger()
                it.attachCount = 1
                it.orderSatisfaction = 4
                tbReviewRepository.save(it)
            })
        }

        tbUserRepository.save(getTbUser.apply {
            mId = 1345895
        })

        val tbReviewAttachFiles = mutableListOf<TbReviewAttachFile>().apply {
            add(getTbReviewAttachFile.also {
                it.reviewSeq = tbReviews[0].reviewSeq!!
                it.sortNo = 1
                tbReviewAttachFileRepository.save(it)
            })
            add(getTbReviewAttachFile.also {
                it.reviewSeq = tbReviews[0].reviewSeq!!
                it.sortNo = 2
                it.delYn = YnFlag.Const.Y
                tbReviewAttachFileRepository.save(it)
            })
            add(getTbReviewAttachFile.also {
                it.reviewSeq = tbReviews[1].reviewSeq!!
                it.sortNo = 1
                tbReviewAttachFileRepository.save(it)
            })
            add(getTbReviewAttachFile.also {
                it.reviewSeq = tbReviews[0].reviewSeq!!
                it.sortNo = 2
                tbReviewAttachFileRepository.save(it)
            })
            add(getTbReviewAttachFile.also {
                it.reviewSeq = tbReviews[1].reviewSeq!!
                it.sortNo = 2
                tbReviewAttachFileRepository.save(it)
            })
            add(getTbReviewAttachFile.also {
                it.reviewSeq = tbReviews[2].reviewSeq!!
                it.sortNo = 1
                tbReviewAttachFileRepository.save(it)
            })
            add(getTbReviewAttachFile.also {
                it.reviewSeq = tbReviews[2].reviewSeq!!
                it.sortNo = 2
                tbReviewAttachFileRepository.save(it)
            })
            add(getTbReviewAttachFile.also {
                it.reviewSeq = tbReviews[3].reviewSeq!!
                it.sortNo = 1
                tbReviewAttachFileRepository.save(it)
            })
        }
        tbReviewProdInfoInheritRepository.save(getTbReviewProdInfoInherit.apply {
            this.prodNo = prodNo
        })

        tbReviewProdInfoRepository.save(getTbReviewProdInfo.apply {
            this.prodNo = prodNo
            this.photoCount = 6
            this.totalReviewCount = 3
            this.orderTotalPoint = 5

            this.originPhotoCount = 6
            this.originTotalReviewCount = 3
            this.originOrderTotalPoint = 5
        })
        tbReviewProdInfoRepository.save(getTbReviewProdInfo.apply {
            this.prodNo = 1000.toBigInteger()
            this.photoCount = 1
            this.totalReviewCount = 1
            this.orderTotalPoint = 4

            this.originPhotoCount = 1
            this.originTotalReviewCount = 1
            this.originOrderTotalPoint = 4
        })

        dealProdRepository.save(getDealProd.apply {
            this.prodNo = prodNo
            this.dealNo = 111.toBigInteger()
        }).also {
            prodRepository.save(getProd.apply {
                this.prodNo = it.prodNo
            })
        }
        tbUserRepository.save(getTbUser.apply {
            mId = 1345895
        })
        tbViewBasicProdInfoRepository.save(getTbViewBasicProdInfo.apply {
            this.prodNo = prodNo
        })
        tbViewMngRestrictionInfoRepository.save(getTbViewMngRestrictionInfo.apply {
            this.prodNo = prodNo
        })
        tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo.apply {
            mId = 1345895
        })

        mvc.perform(MockMvcRequestBuilders.get("$prefix/{prodNo}/review/info", 111)
                            .headers(getHeaders.apply {
                                set(WmpHeaderKey.MID, "1111")
                            })
                            .param("page", "1"))
                .andExpect(MockMvcResultMatchers.status().isOk)
                .andDo(MockMvcResultHandlers.print())

                .checkData("legacyReviewCount", 0)

                .checkData("satisfactionRate.satisfaction", 1.7)
                .checkData("satisfactionRate.rateItems[0].itemName", "5점")
                .checkData("satisfactionRate.rateItems[0].percentage", 0)
                .checkData("satisfactionRate.rateItems[1].itemName", "4점")
                .checkData("satisfactionRate.rateItems[1].percentage", 0)
                .checkData("satisfactionRate.rateItems[2].itemName", "3점")
                .checkData("satisfactionRate.rateItems[2].percentage", 34)
                .checkData("satisfactionRate.rateItems[3].itemName", "2점")
                .checkData("satisfactionRate.rateItems[3].percentage", 0)
                .checkData("satisfactionRate.rateItems[4].itemName", "1점")
                .checkData("satisfactionRate.rateItems[4].percentage", 66)

                .checkData("reviewList.reviewCount", 3)
                .checkSize("reviewList.reviews", 3)
                .checkData("reviewList.reviews[0].reviewSeq", tbReviews[2].reviewSeq!!.toInt())
                .checkData("reviewList.reviews[1].reviewSeq", tbReviews[1].reviewSeq!!.toInt())
                .checkData("reviewList.reviews[2].reviewSeq", tbReviews[0].reviewSeq!!.toInt())
                .checkData("reviewList.pagination.blockStart", 1)
                .checkData("reviewList.pagination.blockEnd", 1)
                .checkData("reviewList.pagination.page", 1)
                .checkData("reviewList.pagination.limit", 10)
                .checkData("reviewList.pagination.totalCount", 3)
                .checkData("reviewList.pagination.totalPage", 1)

                .checkData("photoReviewList.photoReviewCount", 6)
                .checkSize("photoReviewList.photoReviewImages", 6)
                .checkData("photoReviewList.photoReviewImages[0].mId", "MTM0NTg5NQ==")
                .checkData("photoReviewList.photoReviewImages[0].reviewSeq", tbReviews[2].reviewSeq!!.toInt())
                .checkData("photoReviewList.photoReviewImages[0].attachSeq", tbReviewAttachFiles[5].attachSeq!!.toInt())
                .checkData("photoReviewList.photoReviewImages[1].reviewSeq", tbReviews[2].reviewSeq!!.toInt())
                .checkData("photoReviewList.photoReviewImages[1].attachSeq", tbReviewAttachFiles[6].attachSeq!!.toInt())
                .checkData("photoReviewList.photoReviewImages[2].reviewSeq", tbReviews[1].reviewSeq!!.toInt())
                .checkData("photoReviewList.photoReviewImages[2].attachSeq", tbReviewAttachFiles[2].attachSeq!!.toInt())
                .checkData("photoReviewList.photoReviewImages[3].reviewSeq", tbReviews[1].reviewSeq!!.toInt())
                .checkData("photoReviewList.photoReviewImages[3].attachSeq", tbReviewAttachFiles[4].attachSeq!!.toInt())
                .checkData("photoReviewList.photoReviewImages[4].reviewSeq", tbReviews[0].reviewSeq!!.toInt())
                .checkData("photoReviewList.photoReviewImages[4].attachSeq", tbReviewAttachFiles[0].attachSeq!!.toInt())
                .checkData("photoReviewList.photoReviewImages[5].reviewSeq", tbReviews[0].reviewSeq!!.toInt())
                .checkData("photoReviewList.photoReviewImages[5].attachSeq", tbReviewAttachFiles[3].attachSeq!!.toInt())
                .checkData("photoReviewList.pagination.blockStart", 1)
                .checkData("photoReviewList.pagination.blockEnd", 1)
                .checkData("photoReviewList.pagination.page", 1)
                .checkData("photoReviewList.pagination.limit", 20)
                .checkData("photoReviewList.pagination.totalCount", 6)
                .checkData("photoReviewList.pagination.totalPage", 1)

        mvc.perform(MockMvcRequestBuilders.get("$prefix/{prodNo}/review/info", 111)
                            .headers(getHeaders.apply {
                                set(WmpHeaderKey.MID, "1111")
                            })
                            .param("page", "1")
                            .param("limit", "2"))
                .andExpect(MockMvcResultMatchers.status().isOk)
                .andDo(MockMvcResultHandlers.print())

                .checkData("satisfactionRate.satisfaction", 1.7)
                .checkData("satisfactionRate.rateItems[0].itemName", "5점")
                .checkData("satisfactionRate.rateItems[0].percentage", 0)
                .checkData("satisfactionRate.rateItems[1].itemName", "4점")
                .checkData("satisfactionRate.rateItems[1].percentage", 0)
                .checkData("satisfactionRate.rateItems[2].itemName", "3점")
                .checkData("satisfactionRate.rateItems[2].percentage", 34)
                .checkData("satisfactionRate.rateItems[3].itemName", "2점")
                .checkData("satisfactionRate.rateItems[3].percentage", 0)
                .checkData("satisfactionRate.rateItems[4].itemName", "1점")
                .checkData("satisfactionRate.rateItems[4].percentage", 66)

                .checkData("reviewList.reviewCount", 3)
                .checkSize("reviewList.reviews", 2)
                .checkData("reviewList.reviews[0].reviewSeq", tbReviews[2].reviewSeq!!.toInt())
                .checkData("reviewList.reviews[1].reviewSeq", tbReviews[1].reviewSeq!!.toInt())
                .checkData("reviewList.pagination.blockStart", 1)
                .checkData("reviewList.pagination.blockEnd", 2)
                .checkData("reviewList.pagination.page", 1)
                .checkData("reviewList.pagination.limit", 2)
                .checkData("reviewList.pagination.totalCount", 3)
                .checkData("reviewList.pagination.totalPage", 2)

                .checkData("photoReviewList.photoReviewCount", 6)
                .checkSize("photoReviewList.photoReviewImages", 6)
                .checkData("photoReviewList.photoReviewImages[0].mId", "MTM0NTg5NQ==")
                .checkData("photoReviewList.photoReviewImages[0].reviewSeq", tbReviews[2].reviewSeq!!.toInt())
                .checkData("photoReviewList.photoReviewImages[0].attachSeq", tbReviewAttachFiles[5].attachSeq!!.toInt())
                .checkData("photoReviewList.photoReviewImages[1].reviewSeq", tbReviews[2].reviewSeq!!.toInt())
                .checkData("photoReviewList.photoReviewImages[1].attachSeq", tbReviewAttachFiles[6].attachSeq!!.toInt())
                .checkData("photoReviewList.pagination.blockStart", 1)
                .checkData("photoReviewList.pagination.blockEnd", 1)
                .checkData("photoReviewList.pagination.page", 1)
                .checkData("photoReviewList.pagination.limit", 20)
                .checkData("photoReviewList.pagination.totalCount", 6)
                .checkData("photoReviewList.pagination.totalPage", 1)
    }
}