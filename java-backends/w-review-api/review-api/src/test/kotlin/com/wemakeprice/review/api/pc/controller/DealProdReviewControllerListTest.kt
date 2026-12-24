package com.wemakeprice.review.api.pc.controller

import com.wemakeprice.review.DefaultObjectCreator
import com.wemakeprice.review.DefaultObjectCreator.getTbViewBasicProdInfo
import com.wemakeprice.review.abstracts.ReviewControllerTestAbstract
import com.wemakeprice.review.abstracts.checkEmpty
import com.wemakeprice.review.abstracts.checkError
import com.wemakeprice.review.api.constants.ReviewConstants
import com.wemakeprice.review.common.constants.ReviewExposeFlag
import com.wemakeprice.review.core.ResponseCode
import com.wemakeprice.review.dao.wmp_public.repository.DealProdRepository
import com.wemakeprice.review.dao.wmp_public.repository.ProdRepository
import com.wemakeprice.review.dao.wmp_review.entity.TbReview
import com.wemakeprice.review.dao.wmp_review.repository.*
import com.wemakeprice.review.lib.toDate
import org.hamcrest.Matchers
import org.junit.Before
import org.junit.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders
import org.springframework.test.web.servlet.result.MockMvcResultHandlers
import org.springframework.test.web.servlet.result.MockMvcResultMatchers
import java.time.LocalDate

class DealProdReviewControllerListTest : ReviewControllerTestAbstract() {

    @Autowired
    private lateinit var tbReviewProdInfoRepository: TbReviewProdInfoRepository

    @Autowired
    private lateinit var tbReviewRepository: TbReviewRepository

    @Autowired
    private lateinit var tbReviewAttachFileRepository: TbReviewAttachFileRepository

    @Autowired
    private lateinit var tbUserRepository: TbUserRepository

    @Autowired
    private lateinit var tbViewBasicMemberInfoRepository: TbViewBasicMemberInfoRepository

    @Autowired
    private lateinit var tbUserRankingDailyRepository: TbUserRankingDailyRepository

    @Autowired
    lateinit var tbViewBasicProdInfoRepository: TbViewBasicProdInfoRepository

    @Autowired
    private lateinit var dealProdRepository: DealProdRepository

    @Autowired
    private lateinit var prodRepository: ProdRepository

    @Before
    fun setupData() {
        tbReviewRepository.deleteAllInBatch()
        tbReviewAttachFileRepository.deleteAllInBatch()
        tbReviewProdInfoRepository.deleteAllInBatch()
        tbUserRepository.deleteAllInBatch()
        tbViewBasicMemberInfoRepository.deleteAllInBatch()
        tbUserRankingDailyRepository.deleteAllInBatch()
        tbViewBasicProdInfoRepository.deleteAllInBatch()
        dealProdRepository.deleteAllInBatch()
        prodRepository.deleteAllInBatch()
    }

    final val prodNo = 10000033.toBigInteger()
    val dealNo = 100000.toBigInteger()
    val mIdTest = 1345895.toLong()
    val tbReviews = mutableListOf<TbReview>()

    @Test
    fun `딜 구매후기 리스트 API, api 결과가 null`() {
        val prod = DefaultObjectCreator.getProd.also {
            it.prodNo = prodNo
        }.also {
            prodRepository.save(it)
        }
        val deal = DefaultObjectCreator.getDeal.also {
            it.dealNo = dealNo
        }
        DefaultObjectCreator.getDealProd.also {
            it.dealNo = deal.dealNo
            it.prodNo = prod.prodNo
            dealProdRepository.save(it)
        }
        DefaultObjectCreator.getTbReviewProdInfo.also {
            it.prodNo = prod.prodNo
            tbReviewProdInfoRepository.save(it)
        }
        tbReviews.add(DefaultObjectCreator.getTbReview.also {
            it.prodNo = prodNo
            it.totalSatisfaction = 5
            it.score = 130F
            it.reviewMId = mIdTest
            it.regDate = LocalDate.now().toDate()
            tbReviewRepository.save(it)
        })

        mvc.perform(MockMvcRequestBuilders
                            .get("/deal/{dealNo}/list?page=1&sortCd=3&outputType=1&type=1", dealNo))
                .andDo(MockMvcResultHandlers.print())
                .checkError(ResponseCode.UNKNOWN_EXCEPTION, "java.lang.NullPointerException")
    }

    @Test
    fun `딜 구매후기 리스트 API, 랭킹이 없을 경우`() {
        tbViewBasicProdInfoRepository.save(getTbViewBasicProdInfo.also { it.prodNo = prodNo })

        val prod = DefaultObjectCreator.getProd.also {
            it.prodNo = prodNo
        }.also {
            prodRepository.save(it)
        }
        val deal = DefaultObjectCreator.getDeal.also {
            it.dealNo = dealNo
        }
        DefaultObjectCreator.getDealProd.also {
            it.dealNo = deal.dealNo
            it.prodNo = prod.prodNo
            dealProdRepository.save(it)
        }
        DefaultObjectCreator.getTbReviewProdInfo.also {
            it.prodNo = prod.prodNo
            tbReviewProdInfoRepository.save(it)
        }
        tbReviews.add(DefaultObjectCreator.getTbReview.also {
            it.prodNo = prodNo
            it.totalSatisfaction = 5
            it.score = 130F
            it.reviewMId = mIdTest
            it.regDate = LocalDate.now().toDate()
            tbReviewRepository.save(it)
        })
        DefaultObjectCreator.getTbReviewAttachFile.also {
            it.reviewSeq = tbReviews[0].reviewSeq!!
            tbReviewAttachFileRepository.save(it)
        }

        val resultPrefix = "$.data.reviewList.list[0]."

        mvc.perform(MockMvcRequestBuilders.get("/deal/{dealId}/list", dealNo)
                            .param("page", "1")
                            .param("sortCd", "3")
                            .param("outputType", "1")
                            .param("type", "1"))
                .andExpect(MockMvcResultMatchers.status().isOk)
                .andDo(MockMvcResultHandlers.print())
                .andExpect(MockMvcResultMatchers.jsonPath("${resultPrefix}content",
                                                          Matchers.`is`("당신이 떠나시던 그 날은 그렇게 비가 왔어요")))
                .andExpect(MockMvcResultMatchers.jsonPath("${resultPrefix}totalSatisfaction", Matchers.`is`(5)))
                .andExpect(MockMvcResultMatchers.jsonPath("${resultPrefix}totalSatisfactionPoint", Matchers.`is`(2.5)))
                .andExpect(MockMvcResultMatchers.jsonPath("${resultPrefix}reviewLikeCount", Matchers.`is`(10)))
                .andExpect(MockMvcResultMatchers.jsonPath("${resultPrefix}orderInfo.optNo", Matchers.`is`(403778341)))
                .andExpect(MockMvcResultMatchers.jsonPath("${resultPrefix}orderInfo.prodNo", Matchers.`is`(10000033)))
                .andExpect(MockMvcResultMatchers.jsonPath("${resultPrefix}orderInfo.orderNo", Matchers.`is`(1111)))
                .andExpect(MockMvcResultMatchers.jsonPath("${resultPrefix}image.url",
                                                          Matchers.`is`("https://internal.example.com/review/24/201706/28/k72cvtnzg6f0t8sk.jpeg")))
                .andExpect(MockMvcResultMatchers.jsonPath("${resultPrefix}image.width", Matchers.`is`(640)))
                .andExpect(MockMvcResultMatchers.jsonPath("${resultPrefix}image.height", Matchers.`is`(358)))
                .andExpect(MockMvcResultMatchers.jsonPath("${resultPrefix}thumbImage.url",
                                                          Matchers.`is`("https://internal.example.com/review/24/201706/28/k72cvtnzg6f0t8sk_pc.jpeg")))
                .andExpect(MockMvcResultMatchers.jsonPath("${resultPrefix}thumbImage.width", Matchers.`is`(180)))
                .andExpect(MockMvcResultMatchers.jsonPath("${resultPrefix}thumbImage.height", Matchers.`is`(180)))
                .andExpect(MockMvcResultMatchers.jsonPath("${resultPrefix}mobileThumbImage.url",
                                                          Matchers.`is`("https://internal.example.com/review/24/201706/28/k72cvtnzg6f0t8sk_mobile.jpeg")))
                .andExpect(MockMvcResultMatchers.jsonPath("${resultPrefix}mobileThumbImage.width", Matchers.`is`(450)))
                .andExpect(MockMvcResultMatchers.jsonPath("${resultPrefix}mobileThumbImage.height", Matchers.`is`(450)))
                .andExpect(MockMvcResultMatchers.jsonPath("${resultPrefix}isFavorited", Matchers.`is`(false)))
                .andExpect(MockMvcResultMatchers.jsonPath("${resultPrefix}isMine", Matchers.`is`(false)))
                .andExpect(MockMvcResultMatchers.jsonPath("${resultPrefix}isReported", Matchers.`is`(false)))
                .andExpect(MockMvcResultMatchers.jsonPath("${resultPrefix}userId", Matchers.`is`("hip*********")))
                .andExpect(MockMvcResultMatchers.jsonPath("${resultPrefix}isExperienceGroup", Matchers.`is`(false)))
                .andExpect(MockMvcResultMatchers.jsonPath("${resultPrefix}rankingBadge", Matchers.nullValue()))
                .andExpect(MockMvcResultMatchers.jsonPath("${resultPrefix}isAdult", Matchers.`is`(false)))
    }

    @Test
    fun `딜 구매후기 리스트 API, content 데이터에 후기가 있을 경우, 해당 데이터로 후기를 보여줌`() {
        tbViewBasicProdInfoRepository.save(getTbViewBasicProdInfo.also { it.prodNo = prodNo })

        val prod = DefaultObjectCreator.getProd.also {
            it.prodNo = prodNo
        }.also {
            prodRepository.save(it)
        }
        val deal = DefaultObjectCreator.getDeal.also {
            it.dealNo = dealNo
        }
        DefaultObjectCreator.getDealProd.also {
            it.dealNo = deal.dealNo
            it.prodNo = prod.prodNo
            dealProdRepository.save(it)
        }
        DefaultObjectCreator.getTbReviewProdInfo.also {
            it.prodNo = prod.prodNo
            tbReviewProdInfoRepository.save(it)
        }
        tbReviews.add(DefaultObjectCreator.getTbReview.also {
            it.content = "새 후기 데이터 등럭 됨"
            it.prodNo = prodNo
            it.totalSatisfaction = 5
            it.score = 130F
            it.reviewMId = mIdTest
            it.regDate = LocalDate.now().toDate()
            tbReviewRepository.save(it)
        })

        val resultPrefix = "$.data.reviewList.list[0]."

        mvc.perform(MockMvcRequestBuilders.get("/deal/{dealId}/list", dealNo)
                            .param("page", "1")
                            .param("sortCd", "3")
                            .param("outputType", "1")
                            .param("type", "1"))
                .andExpect(MockMvcResultMatchers.status().isOk)
                .andDo(MockMvcResultHandlers.print())
                .andExpect(MockMvcResultMatchers.jsonPath("${resultPrefix}content",
                                                          Matchers.`is`("새 후기 데이터 등럭 됨")))
    }

    @Test
    fun `딜 구매후기 리스트 API, 랭킹 등수별 뱃지 테스트`() {
        tbViewBasicProdInfoRepository.save(getTbViewBasicProdInfo.also { it.prodNo = prodNo })

        val prod = DefaultObjectCreator.getProd.also {
            it.prodNo = prodNo
        }.also {
            prodRepository.save(it)
        }
        val deal = DefaultObjectCreator.getDeal.also {
            it.dealNo = dealNo
        }
        DefaultObjectCreator.getDealProd.also {
            it.dealNo = deal.dealNo
            it.prodNo = prod.prodNo
            dealProdRepository.save(it)
        }
        DefaultObjectCreator.getTbReviewProdInfo.also {
            it.prodNo = prod.prodNo
            tbReviewProdInfoRepository.save(it)
        }
        tbReviews.add(DefaultObjectCreator.getTbReview.also {
            it.prodNo = prodNo
            it.totalSatisfaction = 5
            it.score = 130F
            it.reviewMId = mIdTest
            it.regDate = LocalDate.now().toDate()
            tbReviewRepository.save(it)
        })

        val resultPrefix = "$.data.reviewList.list[0]."

        (1L..10L).forEach {
            tbUserRankingDailyRepository.save(DefaultObjectCreator.getTbUserRankingDaily.apply {
                ranking = it
                mId = mIdTest
            })
            mvc.perform(MockMvcRequestBuilders.get("/deal/{dealId}/list", dealNo)
                                .param("page", "1")
                                .param("sortCd", "3")
                                .param("outputType", "1")
                                .param("type", "1"))
                    .andExpect(MockMvcResultMatchers.status().isOk)
                    .andDo(MockMvcResultHandlers.print())
                    .andExpect(MockMvcResultMatchers.jsonPath("${resultPrefix}rankingBadge", Matchers.`is`("top${it}")))
        }

        listOf<Long>(11, 50).forEach {
            tbUserRankingDailyRepository.save(DefaultObjectCreator.getTbUserRankingDaily.apply {
                ranking = it
                mId = mIdTest
            })

            mvc.perform(MockMvcRequestBuilders.get("/deal/{dealId}/list", dealNo)
                                .param("page", "1")
                                .param("sortCd", "3")
                                .param("outputType", "1")
                                .param("type", "1"))
                    .andExpect(MockMvcResultMatchers.status().isOk)
                    .andDo(MockMvcResultHandlers.print())
                    .andExpect(MockMvcResultMatchers.jsonPath("${resultPrefix}rankingBadge", Matchers.`is`("top50")))
        }

        listOf<Long>(51, 100).forEach {
            tbUserRankingDailyRepository.save(DefaultObjectCreator.getTbUserRankingDaily.apply {
                ranking = it
                mId = mIdTest
            })

            mvc.perform(MockMvcRequestBuilders.get("/deal/{dealId}/list", dealNo)
                                .param("page", "1")
                                .param("sortCd", "3")
                                .param("outputType", "1")
                                .param("type", "1"))
                    .andExpect(MockMvcResultMatchers.status().isOk)
                    .andDo(MockMvcResultHandlers.print())
                    .andExpect(MockMvcResultMatchers.jsonPath("${resultPrefix}rankingBadge", Matchers.`is`("top100")))
        }

        listOf<Long>(101, 500).forEach {
            tbUserRankingDailyRepository.save(DefaultObjectCreator.getTbUserRankingDaily.apply {
                ranking = it
                mId = mIdTest
            })

            mvc.perform(MockMvcRequestBuilders.get("/deal/{dealId}/list", dealNo)
                                .param("page", "1")
                                .param("sortCd", "3")
                                .param("outputType", "1")
                                .param("type", "1"))
                    .andExpect(MockMvcResultMatchers.status().isOk)
                    .andDo(MockMvcResultHandlers.print())
                    .andExpect(MockMvcResultMatchers.jsonPath("${resultPrefix}rankingBadge", Matchers.`is`("top500")))
        }

        listOf<Long>(501, 1000).forEach {
            tbUserRankingDailyRepository.save(DefaultObjectCreator.getTbUserRankingDaily.apply {
                ranking = it
                mId = mIdTest
            })

            mvc.perform(MockMvcRequestBuilders.get("/deal/{dealId}/list", dealNo)
                                .param("page", "1")
                                .param("sortCd", "3")
                                .param("outputType", "1")
                                .param("type", "1"))
                    .andExpect(MockMvcResultMatchers.status().isOk)
                    .andDo(MockMvcResultHandlers.print())
                    .andExpect(MockMvcResultMatchers.jsonPath("${resultPrefix}rankingBadge", Matchers.`is`("top1000")))
        }

        listOf<Long>(1001, 2000).forEach {
            tbUserRankingDailyRepository.save(DefaultObjectCreator.getTbUserRankingDaily.apply {
                ranking = it
                mId = mIdTest
            })

            mvc.perform(MockMvcRequestBuilders.get("/deal/{dealId}/list", dealNo)
                                .param("page", "1")
                                .param("sortCd", "3")
                                .param("outputType", "1")
                                .param("type", "1"))
                    .andExpect(MockMvcResultMatchers.status().isOk)
                    .andDo(MockMvcResultHandlers.print())
                    .andExpect(MockMvcResultMatchers.jsonPath("${resultPrefix}rankingBadge", Matchers.nullValue()))
        }
    }

    @Test
    fun `딜 구매후기 리스트 API, sortCd = 3(베스트순)`() {
        tbViewBasicProdInfoRepository.save(getTbViewBasicProdInfo.also { it.prodNo = prodNo })

        val prod = DefaultObjectCreator.getProd.also {
            it.prodNo = prodNo
        }.also {
            prodRepository.save(it)
        }
        val deal = DefaultObjectCreator.getDeal.also {
            it.dealNo = dealNo
        }
        DefaultObjectCreator.getDealProd.also {
            it.dealNo = deal.dealNo
            it.prodNo = prod.prodNo
            dealProdRepository.save(it)
        }
        DefaultObjectCreator.getTbReviewProdInfo.also {
            it.prodNo = prod.prodNo
            tbReviewProdInfoRepository.save(it)
        }
        tbReviews.add(DefaultObjectCreator.getTbReview.also {
            it.prodNo = prodNo
            it.totalSatisfaction = 5
            it.score = 130F
            it.reviewMId = mIdTest
            it.regDate = LocalDate.now().toDate()
            tbReviewRepository.save(it)
        })
        tbReviews.add(DefaultObjectCreator.getTbReview.also {
            it.prodNo = prodNo
            it.totalSatisfaction = 9
            it.score = 120F
            it.regDate = LocalDate.now().toDate()
            tbReviewRepository.save(it)
        })
        tbReviews.add(DefaultObjectCreator.getTbReview.also {
            it.prodNo = prodNo
            it.totalSatisfaction = 4
            it.score = 110F
            it.regDate = LocalDate.now().toDate()
            tbReviewRepository.save(it)
        })
        tbReviews.add(DefaultObjectCreator.getTbReview.also {
            it.prodNo = prodNo
            it.totalSatisfaction = 10
            it.score = 100F
            it.regDate = LocalDate.now().toDate()
            tbReviewRepository.save(it)
        })
        tbReviews.add(DefaultObjectCreator.getTbReview.also {
            it.prodNo = prodNo
            it.totalSatisfaction = 7
            it.score = 90F
            it.regDate = LocalDate.now().toDate()
            tbReviewRepository.save(it)
        })
        DefaultObjectCreator.getTbReviewAttachFile.also {
            it.reviewSeq = tbReviews[0].reviewSeq!!
            tbReviewAttachFileRepository.save(it)
        }

        mvc.perform(MockMvcRequestBuilders
                            .get("/deal/{dealNo}/list?page=1&sortCd=3&outputType=1&type=1", dealNo))
                .andExpect(MockMvcResultMatchers.status().isOk)
                .andDo(MockMvcResultHandlers.print())
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.reviewList.list[0].reviewSeq",
                                                          Matchers.`is`(tbReviews[0].reviewSeq!!.toInt())))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.reviewList.list[1].reviewSeq",
                                                          Matchers.`is`(tbReviews[1].reviewSeq!!.toInt())))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.reviewList.list[2].reviewSeq",
                                                          Matchers.`is`(tbReviews[2].reviewSeq!!.toInt())))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.reviewList.list[3].reviewSeq",
                                                          Matchers.`is`(tbReviews[3].reviewSeq!!.toInt())))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.reviewList.list[4].reviewSeq",
                                                          Matchers.`is`(tbReviews[4].reviewSeq!!.toInt())))
    }

    @Test
    fun `딜 구매후기 리스트 API, sortCd = 1(평점순)`() {
        tbViewBasicProdInfoRepository.save(getTbViewBasicProdInfo.also { it.prodNo = prodNo })

        val prod = DefaultObjectCreator.getProd.also {
            it.prodNo = prodNo
        }.also {
            prodRepository.save(it)
        }
        val deal = DefaultObjectCreator.getDeal.also {
            it.dealNo = dealNo
        }
        DefaultObjectCreator.getDealProd.also {
            it.dealNo = deal.dealNo
            it.prodNo = prod.prodNo
            dealProdRepository.save(it)
        }
        DefaultObjectCreator.getTbReviewProdInfo.also {
            it.prodNo = prod.prodNo
            tbReviewProdInfoRepository.save(it)
        }
        tbReviews.add(DefaultObjectCreator.getTbReview.also {
            it.prodNo = prodNo
            it.totalSatisfaction = 5
            it.score = 130F
            it.reviewMId = mIdTest
            it.regDate = LocalDate.now().toDate()
            tbReviewRepository.save(it)
        })
        tbReviews.add(DefaultObjectCreator.getTbReview.also {
            it.prodNo = prodNo
            it.totalSatisfaction = 9
            it.score = 120F
            it.regDate = LocalDate.now().toDate()
            tbReviewRepository.save(it)
        })
        tbReviews.add(DefaultObjectCreator.getTbReview.also {
            it.prodNo = prodNo
            it.totalSatisfaction = 4
            it.score = 110F
            it.regDate = LocalDate.now().toDate()
            tbReviewRepository.save(it)
        })
        tbReviews.add(DefaultObjectCreator.getTbReview.also {
            it.prodNo = prodNo
            it.totalSatisfaction = 10
            it.score = 100F
            it.regDate = LocalDate.now().toDate()
            tbReviewRepository.save(it)
        })
        tbReviews.add(DefaultObjectCreator.getTbReview.also {
            it.prodNo = prodNo
            it.totalSatisfaction = 7
            it.score = 90F
            it.regDate = LocalDate.now().toDate()
            tbReviewRepository.save(it)
        })
        DefaultObjectCreator.getTbReviewAttachFile.also {
            it.reviewSeq = tbReviews[0].reviewSeq!!
            tbReviewAttachFileRepository.save(it)
        }

        mvc.perform(MockMvcRequestBuilders
                            .get("/deal/{dealNo}/list?page=1&sortCd=1&outputType=1&type=1", dealNo))
                .andExpect(MockMvcResultMatchers.status().isOk)
                .andDo(MockMvcResultHandlers.print())
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.reviewList.list[0].reviewSeq",
                                                          Matchers.`is`(tbReviews[3].reviewSeq!!.toInt())))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.reviewList.list[1].reviewSeq",
                                                          Matchers.`is`(tbReviews[1].reviewSeq!!.toInt())))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.reviewList.list[2].reviewSeq",
                                                          Matchers.`is`(tbReviews[4].reviewSeq!!.toInt())))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.reviewList.list[3].reviewSeq",
                                                          Matchers.`is`(tbReviews[0].reviewSeq!!.toInt())))
    }

    @Test
    fun `딜 구매후기 리스트 API, sortCd = 2(최신순)`() {
        tbViewBasicProdInfoRepository.save(getTbViewBasicProdInfo.also { it.prodNo = prodNo })

        val prod = DefaultObjectCreator.getProd.also {
            it.prodNo = prodNo
        }.also {
            prodRepository.save(it)
        }
        val deal = DefaultObjectCreator.getDeal.also {
            it.dealNo = dealNo
        }
        DefaultObjectCreator.getDealProd.also {
            it.dealNo = deal.dealNo
            it.prodNo = prod.prodNo
            dealProdRepository.save(it)
        }
        DefaultObjectCreator.getTbReviewProdInfo.also {
            it.prodNo = prod.prodNo
            tbReviewProdInfoRepository.save(it)
        }
        tbReviews.add(DefaultObjectCreator.getTbReview.also {
            it.prodNo = prodNo
            it.totalSatisfaction = 5
            it.score = 130F
            it.reviewMId = mIdTest
            it.regDate = LocalDate.now().toDate()
            tbReviewRepository.save(it)
        })
        tbReviews.add(DefaultObjectCreator.getTbReview.also {
            it.prodNo = prodNo
            it.totalSatisfaction = 9
            it.score = 120F
            it.regDate = LocalDate.now().toDate()
            tbReviewRepository.save(it)
        })
        tbReviews.add(DefaultObjectCreator.getTbReview.also {
            it.prodNo = prodNo
            it.totalSatisfaction = 4
            it.score = 110F
            it.regDate = LocalDate.now().toDate()
            tbReviewRepository.save(it)
        })
        tbReviews.add(DefaultObjectCreator.getTbReview.also {
            it.prodNo = prodNo
            it.totalSatisfaction = 10
            it.score = 100F
            it.regDate = LocalDate.now().toDate()
            tbReviewRepository.save(it)
        })
        tbReviews.add(DefaultObjectCreator.getTbReview.also {
            it.prodNo = prodNo
            it.totalSatisfaction = 7
            it.score = 90F
            it.regDate = LocalDate.now().toDate()
            tbReviewRepository.save(it)
        })
        DefaultObjectCreator.getTbReviewAttachFile.also {
            it.reviewSeq = tbReviews[0].reviewSeq!!
            tbReviewAttachFileRepository.save(it)
        }

        mvc.perform(MockMvcRequestBuilders
                            .get("/deal/{dealNo}/list?page=1&sortCd=2&outputType=1&type=1", dealNo))
                .andExpect(MockMvcResultMatchers.status().isOk)
                .andDo(MockMvcResultHandlers.print())
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.reviewList.list[0].reviewSeq",
                                                          Matchers.`is`(tbReviews[4].reviewSeq!!.toInt())))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.reviewList.list[1].reviewSeq",
                                                          Matchers.`is`(tbReviews[3].reviewSeq!!.toInt())))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.reviewList.list[2].reviewSeq",
                                                          Matchers.`is`(tbReviews[2].reviewSeq!!.toInt())))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.reviewList.list[3].reviewSeq",
                                                          Matchers.`is`(tbReviews[1].reviewSeq!!.toInt())))
    }

    @Test
    fun `딜 구매후기 리스트 API, sortCd = 3(베스트순), 페이지 2`() {
        tbViewBasicProdInfoRepository.save(getTbViewBasicProdInfo.also { it.prodNo = prodNo })

        val prod = DefaultObjectCreator.getProd.also {
            it.prodNo = prodNo
        }.also {
            prodRepository.save(it)
        }
        val deal = DefaultObjectCreator.getDeal.also {
            it.dealNo = dealNo
        }
        DefaultObjectCreator.getDealProd.also {
            it.dealNo = deal.dealNo
            it.prodNo = prod.prodNo
            dealProdRepository.save(it)
        }
        DefaultObjectCreator.getTbReviewProdInfo.also {
            it.prodNo = prod.prodNo
            tbReviewProdInfoRepository.save(it)
        }
        tbReviews.add(DefaultObjectCreator.getTbReview.also {
            it.prodNo = prodNo
            it.totalSatisfaction = 5
            it.score = 130F
            it.reviewMId = mIdTest
            it.regDate = LocalDate.now().toDate()
            tbReviewRepository.save(it)
        })
        tbReviews.add(DefaultObjectCreator.getTbReview.also {
            it.prodNo = prodNo
            it.totalSatisfaction = 9
            it.score = 120F
            it.regDate = LocalDate.now().toDate()
            tbReviewRepository.save(it)
        })
        tbReviews.add(DefaultObjectCreator.getTbReview.also {
            it.prodNo = prodNo
            it.totalSatisfaction = 4
            it.score = 110F
            it.regDate = LocalDate.now().toDate()
            tbReviewRepository.save(it)
        })
        tbReviews.add(DefaultObjectCreator.getTbReview.also {
            it.prodNo = prodNo
            it.totalSatisfaction = 10
            it.score = 100F
            it.regDate = LocalDate.now().toDate()
            tbReviewRepository.save(it)
        })
        tbReviews.add(DefaultObjectCreator.getTbReview.also {
            it.prodNo = prodNo
            it.totalSatisfaction = 7
            it.score = 90F
            it.regDate = LocalDate.now().toDate()
            tbReviewRepository.save(it)
        })
        tbReviews.add(DefaultObjectCreator.getTbReview.also {
            it.prodNo = prodNo
            it.totalSatisfaction = 6
            it.score = 80F
            it.regDate = LocalDate.now().toDate()
            tbReviewRepository.save(it)
        })
        tbReviews.add(DefaultObjectCreator.getTbReview.also {
            it.prodNo = prodNo
            it.totalSatisfaction = 1
            it.score = 10F
            it.regDate = LocalDate.now().toDate()
            tbReviewRepository.save(it)
        })
        tbReviews.add(DefaultObjectCreator.getTbReview.also {
            it.prodNo = prodNo
            it.totalSatisfaction = 1
            it.score = 10F
            it.regDate = LocalDate.now().toDate()
            tbReviewRepository.save(it)
        })
        tbReviews.add(DefaultObjectCreator.getTbReview.also {
            it.prodNo = prodNo
            it.totalSatisfaction = 1
            it.score = 10F
            it.regDate = LocalDate.now().toDate()
            tbReviewRepository.save(it)
        })
        tbReviews.add(DefaultObjectCreator.getTbReview.also {
            it.prodNo = prodNo
            it.totalSatisfaction = 1
            it.score = 10F
            it.regDate = LocalDate.now().toDate()
            tbReviewRepository.save(it)
        })
        tbReviews.add(DefaultObjectCreator.getTbReview.also {
            it.prodNo = prodNo
            it.totalSatisfaction = 1
            it.score = 9F
            it.regDate = LocalDate.now().toDate()
            tbReviewRepository.save(it)
        })

        mvc.perform(MockMvcRequestBuilders
                            .get("/deal/{dealNo}/list?page=2&sortCd=3&outputType=1&type=1", dealNo))
                .andExpect(MockMvcResultMatchers.status().isOk)
                .andDo(MockMvcResultHandlers.print())
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.reviewList.list[0].reviewSeq",
                                                          Matchers.`is`(tbReviews[10].reviewSeq!!.toInt())))
    }

    @Test
    fun `상품 구매후기 리스트 API, api 결과가 null`() {
        val prod = DefaultObjectCreator.getProd.also {
            it.prodNo = prodNo
        }.also {
            prodRepository.save(it)
        }
        val deal = DefaultObjectCreator.getDeal.also {
            it.dealNo = dealNo
        }
        DefaultObjectCreator.getDealProd.also {
            it.dealNo = deal.dealNo
            it.prodNo = prod.prodNo
            dealProdRepository.save(it)
        }
        DefaultObjectCreator.getTbReviewProdInfo.also {
            it.prodNo = prod.prodNo
            tbReviewProdInfoRepository.save(it)
        }
        tbReviews.add(DefaultObjectCreator.getTbReview.also {
            it.prodNo = prodNo
            it.totalSatisfaction = 5
            it.score = 130F
            it.reviewMId = mIdTest
            it.regDate = LocalDate.now().toDate()
            tbReviewRepository.save(it)
        })

        mvc.perform(MockMvcRequestBuilders
                            .get("/prod/{prodNo}/list?page=1&sortCd=3&outputType=1&type=1", prodNo))
                .andExpect(MockMvcResultMatchers.status().isBadRequest)
                .andDo(MockMvcResultHandlers.print())
                .andExpect(MockMvcResultMatchers.jsonPath("$.errors[0].status", Matchers.`is`("400")))
                .andExpect(MockMvcResultMatchers.jsonPath("$.errors[0].code", Matchers.`is`("100401")))
                .andExpect(MockMvcResultMatchers.jsonPath("$.errors[0].detail", Matchers.`is`("상품 정보가 없습니다")))
    }

    @Test
    fun `상품 구매후기 리스트 API, sortCd = 1(평점순) `() {
        tbViewBasicProdInfoRepository.save(getTbViewBasicProdInfo.also { it.prodNo = prodNo })

        val prod = DefaultObjectCreator.getProd.also {
            it.prodNo = prodNo
        }.also {
            prodRepository.save(it)
        }
        val deal = DefaultObjectCreator.getDeal.also {
            it.dealNo = dealNo
        }
        DefaultObjectCreator.getDealProd.also {
            it.dealNo = deal.dealNo
            it.prodNo = prod.prodNo
            dealProdRepository.save(it)
        }
        DefaultObjectCreator.getTbReviewProdInfo.also {
            it.prodNo = prod.prodNo
            tbReviewProdInfoRepository.save(it)
        }
        tbReviews.add(DefaultObjectCreator.getTbReview.also {
            it.prodNo = prodNo
            it.totalSatisfaction = 5
            it.score = 130F
            it.reviewMId = mIdTest
            it.regDate = LocalDate.now().toDate()
            tbReviewRepository.save(it)
        })
        tbReviews.add(DefaultObjectCreator.getTbReview.also {
            it.prodNo = prodNo
            it.totalSatisfaction = 9
            it.score = 120F
            it.regDate = LocalDate.now().toDate()
            tbReviewRepository.save(it)
        })
        tbReviews.add(DefaultObjectCreator.getTbReview.also {
            it.prodNo = prodNo
            it.totalSatisfaction = 4
            it.score = 110F
            it.regDate = LocalDate.now().toDate()
            tbReviewRepository.save(it)
        })
        tbReviews.add(DefaultObjectCreator.getTbReview.also {
            it.prodNo = prodNo
            it.totalSatisfaction = 10
            it.score = 100F
            it.regDate = LocalDate.now().toDate()
            tbReviewRepository.save(it)
        })
        tbReviews.add(DefaultObjectCreator.getTbReview.also {
            it.prodNo = prodNo
            it.totalSatisfaction = 7
            it.score = 90F
            it.regDate = LocalDate.now().toDate()
            tbReviewRepository.save(it)
        })
        DefaultObjectCreator.getTbReviewAttachFile.also {
            it.reviewSeq = tbReviews[0].reviewSeq!!
            tbReviewAttachFileRepository.save(it)
        }

        mvc.perform(MockMvcRequestBuilders
                            .get("/prod/{prodNo}/list?page=1&sortCd=1&outputType=1&type=1", prodNo))
                .andExpect(MockMvcResultMatchers.status().isOk)
                .andDo(MockMvcResultHandlers.print())
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.reviewList.list[0].reviewSeq",
                                                          Matchers.`is`(tbReviews[3].reviewSeq!!.toInt())))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.reviewList.list[1].reviewSeq",
                                                          Matchers.`is`(tbReviews[1].reviewSeq!!.toInt())))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.reviewList.list[2].reviewSeq",
                                                          Matchers.`is`(tbReviews[4].reviewSeq!!.toInt())))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.reviewList.list[3].reviewSeq",
                                                          Matchers.`is`(tbReviews[0].reviewSeq!!.toInt())))
    }

    @Test
    fun `상품 구매후기 리스트 API, sortCd = 3(베스트순) `() {
        tbViewBasicProdInfoRepository.save(getTbViewBasicProdInfo.also { it.prodNo = prodNo })

        val prod = DefaultObjectCreator.getProd.also {
            it.prodNo = prodNo
        }.also {
            prodRepository.save(it)
        }
        val deal = DefaultObjectCreator.getDeal.also {
            it.dealNo = dealNo
        }
        DefaultObjectCreator.getDealProd.also {
            it.dealNo = deal.dealNo
            it.prodNo = prod.prodNo
            dealProdRepository.save(it)
        }
        DefaultObjectCreator.getTbReviewProdInfo.also {
            it.prodNo = prod.prodNo
            tbReviewProdInfoRepository.save(it)
        }
        tbReviews.add(DefaultObjectCreator.getTbReview.also {
            it.prodNo = prodNo
            it.totalSatisfaction = 5
            it.score = 130F
            it.reviewMId = mIdTest
            it.regDate = LocalDate.now().toDate()
            tbReviewRepository.save(it)
        })
        tbReviews.add(DefaultObjectCreator.getTbReview.also {
            it.prodNo = prodNo
            it.totalSatisfaction = 9
            it.score = 120F
            it.regDate = LocalDate.now().toDate()
            tbReviewRepository.save(it)
        })
        tbReviews.add(DefaultObjectCreator.getTbReview.also {
            it.prodNo = prodNo
            it.totalSatisfaction = 4
            it.score = 110F
            it.regDate = LocalDate.now().toDate()
            tbReviewRepository.save(it)
        })
        tbReviews.add(DefaultObjectCreator.getTbReview.also {
            it.prodNo = prodNo
            it.totalSatisfaction = 10
            it.score = 100F
            it.regDate = LocalDate.now().toDate()
            tbReviewRepository.save(it)
        })
        tbReviews.add(DefaultObjectCreator.getTbReview.also {
            it.prodNo = prodNo
            it.totalSatisfaction = 7
            it.score = 90F
            it.regDate = LocalDate.now().toDate()
            tbReviewRepository.save(it)
        })
        DefaultObjectCreator.getTbReviewAttachFile.also {
            it.reviewSeq = tbReviews[0].reviewSeq!!
            tbReviewAttachFileRepository.save(it)
        }

        mvc.perform(MockMvcRequestBuilders
                            .get("/prod/{prodNo}/list?page=1&sortCd=3&outputType=1&type=1", prodNo))
                .andExpect(MockMvcResultMatchers.status().isOk)
                .andDo(MockMvcResultHandlers.print())
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.reviewList.list[0].reviewSeq",
                                                          Matchers.`is`(tbReviews[0].reviewSeq!!.toInt())))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.reviewList.list[1].reviewSeq",
                                                          Matchers.`is`(tbReviews[1].reviewSeq!!.toInt())))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.reviewList.list[2].reviewSeq",
                                                          Matchers.`is`(tbReviews[2].reviewSeq!!.toInt())))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.reviewList.list[3].reviewSeq",
                                                          Matchers.`is`(tbReviews[3].reviewSeq!!.toInt())))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.reviewList.list[4].reviewSeq",
                                                          Matchers.`is`(tbReviews[4].reviewSeq!!.toInt())))
    }

    @Test
    fun `상품 구매후기 리스트 API, sortCd = 2(최신순) `() {
        tbViewBasicProdInfoRepository.save(getTbViewBasicProdInfo.also { it.prodNo = prodNo })

        val prod = DefaultObjectCreator.getProd.also {
            it.prodNo = prodNo
        }.also {
            prodRepository.save(it)
        }
        val deal = DefaultObjectCreator.getDeal.also {
            it.dealNo = dealNo
        }
        DefaultObjectCreator.getDealProd.also {
            it.dealNo = deal.dealNo
            it.prodNo = prod.prodNo
            dealProdRepository.save(it)
        }
        DefaultObjectCreator.getTbReviewProdInfo.also {
            it.prodNo = prod.prodNo
            tbReviewProdInfoRepository.save(it)
        }
        tbReviews.add(DefaultObjectCreator.getTbReview.also {
            it.prodNo = prodNo
            it.totalSatisfaction = 5
            it.score = 130F
            it.reviewMId = mIdTest
            it.regDate = LocalDate.now().toDate()
            tbReviewRepository.save(it)
        })
        tbReviews.add(DefaultObjectCreator.getTbReview.also {
            it.prodNo = prodNo
            it.totalSatisfaction = 9
            it.score = 120F
            it.regDate = LocalDate.now().toDate()
            tbReviewRepository.save(it)
        })
        tbReviews.add(DefaultObjectCreator.getTbReview.also {
            it.prodNo = prodNo
            it.totalSatisfaction = 4
            it.score = 110F
            it.regDate = LocalDate.now().toDate()
            tbReviewRepository.save(it)
        })
        tbReviews.add(DefaultObjectCreator.getTbReview.also {
            it.prodNo = prodNo
            it.totalSatisfaction = 10
            it.score = 100F
            it.regDate = LocalDate.now().toDate()
            tbReviewRepository.save(it)
        })
        tbReviews.add(DefaultObjectCreator.getTbReview.also {
            it.prodNo = prodNo
            it.totalSatisfaction = 7
            it.score = 90F
            it.regDate = LocalDate.now().toDate()
            tbReviewRepository.save(it)
        })
        DefaultObjectCreator.getTbReviewAttachFile.also {
            it.reviewSeq = tbReviews[0].reviewSeq!!
            tbReviewAttachFileRepository.save(it)
        }

        mvc.perform(MockMvcRequestBuilders
                            .get("/prod/{prodNo}/list?page=1&sortCd=2&outputType=1&type=1", prodNo))
                .andExpect(MockMvcResultMatchers.status().isOk)
                .andDo(MockMvcResultHandlers.print())
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.reviewList.list[0].reviewSeq",
                                                          Matchers.`is`(tbReviews[4].reviewSeq!!.toInt())))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.reviewList.list[1].reviewSeq",
                                                          Matchers.`is`(tbReviews[3].reviewSeq!!.toInt())))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.reviewList.list[2].reviewSeq",
                                                          Matchers.`is`(tbReviews[2].reviewSeq!!.toInt())))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.reviewList.list[3].reviewSeq",
                                                          Matchers.`is`(tbReviews[1].reviewSeq!!.toInt())))
    }

    @Test
    fun `상품 구매후기 리스트 API, sortCd = 3(베스트순), 페이지 2`() {
        tbViewBasicProdInfoRepository.save(getTbViewBasicProdInfo.also { it.prodNo = prodNo })

        val prod = DefaultObjectCreator.getProd.also {
            it.prodNo = prodNo
        }.also {
            prodRepository.save(it)
        }
        val deal = DefaultObjectCreator.getDeal.also {
            it.dealNo = dealNo
        }
        DefaultObjectCreator.getDealProd.also {
            it.dealNo = deal.dealNo
            it.prodNo = prod.prodNo
            dealProdRepository.save(it)
        }
        DefaultObjectCreator.getTbReviewProdInfo.also {
            it.prodNo = prod.prodNo
            tbReviewProdInfoRepository.save(it)
        }
        tbReviews.add(DefaultObjectCreator.getTbReview.also {
            it.prodNo = prodNo
            it.totalSatisfaction = 5
            it.score = 130F
            it.reviewMId = mIdTest
            it.regDate = LocalDate.now().toDate()
            tbReviewRepository.save(it)
        })
        tbReviews.add(DefaultObjectCreator.getTbReview.also {
            it.prodNo = prodNo
            it.totalSatisfaction = 9
            it.score = 120F
            it.regDate = LocalDate.now().toDate()
            tbReviewRepository.save(it)
        })
        tbReviews.add(DefaultObjectCreator.getTbReview.also {
            it.prodNo = prodNo
            it.totalSatisfaction = 4
            it.score = 110F
            it.regDate = LocalDate.now().toDate()
            tbReviewRepository.save(it)
        })
        tbReviews.add(DefaultObjectCreator.getTbReview.also {
            it.prodNo = prodNo
            it.totalSatisfaction = 10
            it.score = 100F
            it.regDate = LocalDate.now().toDate()
            tbReviewRepository.save(it)
        })
        tbReviews.add(DefaultObjectCreator.getTbReview.also {
            it.prodNo = prodNo
            it.totalSatisfaction = 7
            it.score = 90F
            it.regDate = LocalDate.now().toDate()
            tbReviewRepository.save(it)
        })
        tbReviews.add(DefaultObjectCreator.getTbReview.also {
            it.prodNo = prodNo
            it.totalSatisfaction = 6
            it.score = 80F
            it.regDate = LocalDate.now().toDate()
            tbReviewRepository.save(it)
        })
        tbReviews.add(DefaultObjectCreator.getTbReview.also {
            it.prodNo = prodNo
            it.totalSatisfaction = 1
            it.score = 10F
            it.regDate = LocalDate.now().toDate()
            tbReviewRepository.save(it)
        })
        tbReviews.add(DefaultObjectCreator.getTbReview.also {
            it.prodNo = prodNo
            it.totalSatisfaction = 1
            it.score = 10F
            it.regDate = LocalDate.now().toDate()
            tbReviewRepository.save(it)
        })
        tbReviews.add(DefaultObjectCreator.getTbReview.also {
            it.prodNo = prodNo
            it.totalSatisfaction = 1
            it.score = 10F
            it.regDate = LocalDate.now().toDate()
            tbReviewRepository.save(it)
        })
        tbReviews.add(DefaultObjectCreator.getTbReview.also {
            it.prodNo = prodNo
            it.totalSatisfaction = 1
            it.score = 10F
            it.regDate = LocalDate.now().toDate()
            tbReviewRepository.save(it)
        })
        tbReviews.add(DefaultObjectCreator.getTbReview.also {
            it.prodNo = prodNo
            it.totalSatisfaction = 1
            it.score = 9F
            it.regDate = LocalDate.now().toDate()
            tbReviewRepository.save(it)
        })

        mvc.perform(MockMvcRequestBuilders
                            .get("/prod/{prodNo}/list?page=2&sortCd=3&outputType=1&type=1", prodNo))
                .andExpect(MockMvcResultMatchers.status().isOk)
                .andDo(MockMvcResultHandlers.print())
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.reviewList.list[0].reviewSeq",
                                                          Matchers.`is`(tbReviews[10].reviewSeq!!.toInt())))
    }

    @Test
    fun `상품 구매후기 리스트 API, sortCd = 3(베스트순), 오프셋 첫번째`() {
        tbViewBasicProdInfoRepository.save(getTbViewBasicProdInfo.also { it.prodNo = prodNo })

        val prod = DefaultObjectCreator.getProd.also {
            it.prodNo = prodNo
        }.also {
            prodRepository.save(it)
        }
        val deal = DefaultObjectCreator.getDeal.also {
            it.dealNo = dealNo
        }
        DefaultObjectCreator.getDealProd.also {
            it.dealNo = deal.dealNo
            it.prodNo = prod.prodNo
            dealProdRepository.save(it)
        }
        DefaultObjectCreator.getTbReviewProdInfo.also {
            it.prodNo = prod.prodNo
            tbReviewProdInfoRepository.save(it)
        }
        tbReviews.add(DefaultObjectCreator.getTbReview.also {
            it.prodNo = prodNo
            it.totalSatisfaction = 5
            it.score = 130F
            it.reviewMId = mIdTest
            it.regDate = LocalDate.now().toDate()
            tbReviewRepository.save(it)
        })
        tbReviews.add(DefaultObjectCreator.getTbReview.also {
            it.prodNo = prodNo
            it.totalSatisfaction = 9
            it.score = 120F
            it.regDate = LocalDate.now().toDate()
            tbReviewRepository.save(it)
        })
        tbReviews.add(DefaultObjectCreator.getTbReview.also {
            it.prodNo = prodNo
            it.totalSatisfaction = 4
            it.score = 110F
            it.regDate = LocalDate.now().toDate()
            tbReviewRepository.save(it)
        })
        tbReviews.add(DefaultObjectCreator.getTbReview.also {
            it.prodNo = prodNo
            it.totalSatisfaction = 10
            it.score = 100F
            it.regDate = LocalDate.now().toDate()
            tbReviewRepository.save(it)
        })
        tbReviews.add(DefaultObjectCreator.getTbReview.also {
            it.prodNo = prodNo
            it.totalSatisfaction = 7
            it.score = 90F
            it.regDate = LocalDate.now().toDate()
            tbReviewRepository.save(it)
        })
        DefaultObjectCreator.getTbReviewAttachFile.also {
            it.reviewSeq = tbReviews[0].reviewSeq!!
            tbReviewAttachFileRepository.save(it)
        }

        mvc.perform(MockMvcRequestBuilders
                            .get("/prod/{prodNo}/list?page=1&sortCd=3&outputType=1&type=1&offset={offset}",
                                 prodNo,
                                 tbReviews[0].reviewSeq!!.toInt()))
                .andExpect(MockMvcResultMatchers.status().isOk)
                .andDo(MockMvcResultHandlers.print())
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.reviewList.list[0].reviewSeq",
                                                          Matchers.`is`(tbReviews[1].reviewSeq!!.toInt())))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.reviewList.list[1].reviewSeq",
                                                          Matchers.`is`(tbReviews[2].reviewSeq!!.toInt())))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.reviewList.list[2].reviewSeq",
                                                          Matchers.`is`(tbReviews[3].reviewSeq!!.toInt())))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.reviewList.list[3].reviewSeq",
                                                          Matchers.`is`(tbReviews[4].reviewSeq!!.toInt())))
    }

    @Test
    fun `상품 구매후기 리스트 API, sortCd = 1(평점순), 오프셋 첫번쨰`() {
        tbViewBasicProdInfoRepository.save(getTbViewBasicProdInfo.also { it.prodNo = prodNo })

        val prod = DefaultObjectCreator.getProd.also {
            it.prodNo = prodNo
        }.also {
            prodRepository.save(it)
        }
        val deal = DefaultObjectCreator.getDeal.also {
            it.dealNo = dealNo
        }
        DefaultObjectCreator.getDealProd.also {
            it.dealNo = deal.dealNo
            it.prodNo = prod.prodNo
            dealProdRepository.save(it)
        }
        DefaultObjectCreator.getTbReviewProdInfo.also {
            it.prodNo = prod.prodNo
            tbReviewProdInfoRepository.save(it)
        }
        tbReviews.add(DefaultObjectCreator.getTbReview.also {
            it.prodNo = prodNo
            it.totalSatisfaction = 5
            it.score = 130F
            it.reviewMId = mIdTest
            it.regDate = LocalDate.now().toDate()
            tbReviewRepository.save(it)
        })
        tbReviews.add(DefaultObjectCreator.getTbReview.also {
            it.prodNo = prodNo
            it.totalSatisfaction = 9
            it.score = 120F
            it.regDate = LocalDate.now().toDate()
            tbReviewRepository.save(it)
        })
        tbReviews.add(DefaultObjectCreator.getTbReview.also {
            it.prodNo = prodNo
            it.totalSatisfaction = 4
            it.score = 110F
            it.regDate = LocalDate.now().toDate()
            tbReviewRepository.save(it)
        })
        tbReviews.add(DefaultObjectCreator.getTbReview.also {
            it.prodNo = prodNo
            it.totalSatisfaction = 10
            it.score = 100F
            it.regDate = LocalDate.now().toDate()
            tbReviewRepository.save(it)
        })
        tbReviews.add(DefaultObjectCreator.getTbReview.also {
            it.prodNo = prodNo
            it.totalSatisfaction = 7
            it.score = 90F
            it.regDate = LocalDate.now().toDate()
            tbReviewRepository.save(it)
        })
        DefaultObjectCreator.getTbReviewAttachFile.also {
            it.reviewSeq = tbReviews[0].reviewSeq!!
            tbReviewAttachFileRepository.save(it)
        }

        mvc.perform(MockMvcRequestBuilders
                            .get("/prod/{prodNi}/list?page=1&sortCd=1&outputType=1&type=1&offset={offset}",
                                 prodNo,
                                 tbReviews[3].reviewSeq!!.toInt()))
                .andExpect(MockMvcResultMatchers.status().isOk)
                .andDo(MockMvcResultHandlers.print())
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.reviewList.list[0].reviewSeq",
                                                          Matchers.`is`(tbReviews[1].reviewSeq!!.toInt())))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.reviewList.list[1].reviewSeq",
                                                          Matchers.`is`(tbReviews[4].reviewSeq!!.toInt())))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.reviewList.list[2].reviewSeq",
                                                          Matchers.`is`(tbReviews[0].reviewSeq!!.toInt())))
    }

    @Test
    fun `상품 구매후기 리스트 API, 후기가 없을 경우, 기본상품정보가 없다고 Exception 이 발생하면 안된다`() {
        mvc.perform(MockMvcRequestBuilders
                            .get("/prod/{prodNo}/list?page=1&sortCd=1&outputType=1&type=1", prodNo))
                .andExpect(MockMvcResultMatchers.status().isOk)
                .andDo(MockMvcResultHandlers.print())
                .checkEmpty("reviewList.list")
    }

    @Test
    fun `딜 구매후기 리스트 API, 후기가 없을 경우, 기본상품정보가 없다고 Exception 이 발생하면 안된다`() {
        mvc.perform(MockMvcRequestBuilders
                            .get("/deal/{dealNo}/list?page=1&sortCd=3&outputType=1&type=1", dealNo))
                .andExpect(MockMvcResultMatchers.status().isOk)
                .andDo(MockMvcResultHandlers.print())
                .checkEmpty("reviewList.list")
    }

    @Test
    fun `상품 구매후기 리스트 API, 후기가 없고, 기본상품정보가 없을 경우(배송완료된 주문이 없어서), 레거시 관련 정보는 기본값이다`() {
        mvc.perform(MockMvcRequestBuilders
                            .get("/prod/{prodNo}/list?page=1&sortCd=1&outputType=1&type=1", prodNo))
                .andExpect(MockMvcResultMatchers.status().isOk)
                .andDo(MockMvcResultHandlers.print())
                .checkEmpty("reviewList.list")
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.satisfactionInfo.satisfaction",
                                                          Matchers.`is`(0.0)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.satisfactionInfo.total",
                                                          Matchers.`is`(0)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.reviewDispYn",
                                                          Matchers.`is`(ReviewExposeFlag.Expose)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.legacyProdYn",
                                                          Matchers.`is`(ReviewConstants.BOOL_FLAG_N)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.dealId",
                                                          Matchers.`is`(0)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.optionId",
                                                          Matchers.`is`(0)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.legacyReviewCount",
                                                          Matchers.`is`(0)))
    }

    @Test
    fun `딜 구매후기 리스트 API, 후기가 없고, 기본상품정보가 없을 경우(배송완료된 주문이 없어서), 레거시 관련 정보는 기본값이다`() {
        mvc.perform(MockMvcRequestBuilders
                            .get("/deal/{dealNo}/list?page=1&sortCd=3&outputType=1&type=1", dealNo))
                .andExpect(MockMvcResultMatchers.status().isOk)
                .andDo(MockMvcResultHandlers.print())
                .checkEmpty("reviewList.list")
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.satisfactionInfo.satisfaction",
                                                          Matchers.`is`(0.0)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.satisfactionInfo.total",
                                                          Matchers.`is`(0)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.reviewDispYn",
                                                          Matchers.`is`(ReviewExposeFlag.Expose)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.legacyReviewCount",
                                                          Matchers.`is`(0)))
    }

    @Test
    fun `상품 구매후기 리스트 API, 후기가 없고, 기본상품정보가 있을 경우, 레거시 관련 정보는 기본상품정보를 따른다`() {
        val tbViewBasicProdInfo = tbViewBasicProdInfoRepository.save(DefaultObjectCreator.getTbViewBasicProdInfo.also {
            it.prodNo = prodNo
        })

        mvc.perform(MockMvcRequestBuilders
                            .get("/prod/{prodNo}/list?page=1&sortCd=1&outputType=1&type=1", prodNo))
                .andExpect(MockMvcResultMatchers.status().isOk)
                .andDo(MockMvcResultHandlers.print())
                .checkEmpty("reviewList.list")
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.satisfactionInfo.satisfaction",
                                                          Matchers.`is`(0.0)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.satisfactionInfo.total",
                                                          Matchers.`is`(0)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.reviewDispYn",
                                                          Matchers.`is`(ReviewExposeFlag.Expose)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.legacyProdYn",
                                                          Matchers.`is`(ReviewConstants.BOOL_FLAG_Y)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.dealId",
                                                          Matchers.`is`(tbViewBasicProdInfo.dealId!!.toInt())))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.optionId",
                                                          Matchers.`is`(tbViewBasicProdInfo.optionId!!.toInt())))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.legacyReviewCount",
                                                          Matchers.`is`(0)))
    }

    @Test
    fun `상품 구매후기 리스트 API, 후기가 있는데, 기본상품정보가 없을 경우, Exception 이 발생해야 한다`() {
        val prod = DefaultObjectCreator.getProd.also {
            it.prodNo = prodNo
        }.also {
            prodRepository.save(it)
        }
        DefaultObjectCreator.getTbReviewProdInfo.also {
            it.prodNo = prod.prodNo
            tbReviewProdInfoRepository.save(it)
        }
        tbReviews.add(DefaultObjectCreator.getTbReview.also {
            it.prodNo = prodNo
            it.totalSatisfaction = 5
            it.score = 130F
            it.reviewMId = mIdTest
            it.regDate = LocalDate.now().toDate()
            tbReviewRepository.save(it)
        })

        mvc.perform(MockMvcRequestBuilders
                            .get("/prod/{prodNo}/list?page=1&sortCd=1&outputType=1&type=1", prodNo))
                .andExpect(MockMvcResultMatchers.status().isBadRequest)
                .andDo(MockMvcResultHandlers.print())
                .andExpect(MockMvcResultMatchers.jsonPath("$.errors[0].status", Matchers.`is`("400")))
                .andExpect(MockMvcResultMatchers.jsonPath("$.errors[0].code", Matchers.`is`("100401")))
                .andExpect(MockMvcResultMatchers.jsonPath("$.errors[0].detail", Matchers.`is`("상품 정보가 없습니다")))
    }
}
