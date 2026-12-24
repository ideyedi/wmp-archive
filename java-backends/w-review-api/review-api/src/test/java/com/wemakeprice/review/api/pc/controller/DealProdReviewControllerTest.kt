package com.wemakeprice.review.api.pc.controller

import com.wemakeprice.green.web.client.header.WmpHeaderKey
import com.wemakeprice.review.DefaultObjectCreator
import com.wemakeprice.review.DefaultObjectCreator.getTbViewBasicProdInfo
import com.wemakeprice.review.abstracts.ReviewControllerTestAbstract
import com.wemakeprice.review.abstracts.checkData
import com.wemakeprice.review.dao.wmp_public.repository.DealProdRepository
import com.wemakeprice.review.dao.wmp_public.repository.ProdRepository
import com.wemakeprice.review.dao.wmp_review.entity.TbReview
import com.wemakeprice.review.dao.wmp_review.repository.*
import com.wemakeprice.review.lib.toDate
import org.hamcrest.Matchers
import org.junit.Before
import org.junit.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.test.web.servlet.ResultActions
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders
import org.springframework.test.web.servlet.result.MockMvcResultHandlers
import org.springframework.test.web.servlet.result.MockMvcResultMatchers
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.status
import java.time.LocalDate

class DealProdReviewControllerTest : ReviewControllerTestAbstract() {

    @Autowired
    private lateinit var tbReviewProdInfoRepository: TbReviewProdInfoRepository

    @Autowired
    private lateinit var dealProdRepository: DealProdRepository

    @Autowired
    private lateinit var prodRepository: ProdRepository

    @Autowired
    private lateinit var tbReviewRepository: TbReviewRepository

    @Autowired
    private lateinit var tbReviewAttachFileRepository: TbReviewAttachFileRepository

    @Autowired
    private lateinit var tbUserRankingDailyRepository: TbUserRankingDailyRepository

    @Autowired
    lateinit var tbViewBasicProdInfoRepository: TbViewBasicProdInfoRepository

    @Before
    fun setupData() {
        testInit()
    }

    fun testInit() {
        tbReviewProdInfoRepository.deleteAllInBatch()
        dealProdRepository.deleteAllInBatch()
        prodRepository.deleteAllInBatch()
        tbReviewRepository.deleteAllInBatch()
        tbReviewAttachFileRepository.deleteAllInBatch()
        tbUserRankingDailyRepository.deleteAllInBatch()
        tbViewBasicProdInfoRepository.deleteAllInBatch()
    }

    final val prodNo = 10000033.toBigInteger()
    val dealNo = 100000.toBigInteger();

    val tbReviews = mutableListOf<TbReview>()

    fun setBasicDBInfo() {
        val prod = DefaultObjectCreator.getProd.also {
            it.prodNo = prodNo
            prodRepository.save(it)
        }

        DefaultObjectCreator.getDealProd.also {
            it.dealNo = dealNo
            it.prodNo = prod.prodNo
            dealProdRepository.save(it)
        }

        DefaultObjectCreator.getTbReviewProdInfo.also {
            it.prodNo = prod.prodNo
            tbReviewProdInfoRepository.save(it)
        }
    }

    @Test
    fun `구매후기 리스트 조회시 STATUS 200 테스트`() {
        mvc.perform(MockMvcRequestBuilders
                            .get("/deal/{dealNo}/list", dealNo).header(WmpHeaderKey.MID, "0")
                            .param("page", "1")
                            .param("sortCd", "1")
                            .param("outputType", "1")
                            .param("type", "1")
                            .param("offset", "0")
        )
                .andExpect(status().isOk);
    }

    @Test
    fun `구매후기 리스트 데이터 입력후 확인 테스트`() {

        setBasicDBInfo()

        tbReviews.add(DefaultObjectCreator.getTbReview.also {
            it.prodNo = prodNo
            it.totalSatisfaction = 5
            it.score = 130F
            it.regDate = LocalDate.now().toDate()
            tbReviewRepository.save(it)
        })

        DefaultObjectCreator.getTbReviewAttachFile.also {
            it.reviewSeq = tbReviews[0].reviewSeq!!
            tbReviewAttachFileRepository.save(it)
        }

        tbViewBasicProdInfoRepository.save(getTbViewBasicProdInfo.also { it.prodNo = prodNo })

        val resultPrefix = "reviewList.list[0]."

        dealinforeviewlistUrlTemplate()
                .checkData("${resultPrefix}content", "당신이 떠나시던 그 날은 그렇게 비가 왔어요")
                .checkData("${resultPrefix}totalSatisfaction", 5)
                .checkData("${resultPrefix}totalSatisfactionPoint", 2.5)
                .checkData("${resultPrefix}reviewLikeCount", 10)
                .checkData("${resultPrefix}orderInfo.optNo", 403778341)
                .checkData("${resultPrefix}orderInfo.prodNo", 10000033)
                .checkData("${resultPrefix}orderInfo.orderNo", 1111)
                .checkData("${resultPrefix}image.url",
                           "https://internal.example.com/review/24/201706/28/k72cvtnzg6f0t8sk.jpeg")
                .checkData("${resultPrefix}image.width", 640)
                .checkData("${resultPrefix}image.height", 358)
                .checkData("${resultPrefix}thumbImage.url",
                           "https://internal.example.com/review/24/201706/28/k72cvtnzg6f0t8sk_pc.jpeg")
                .checkData("${resultPrefix}thumbImage.width", 180)
                .checkData("${resultPrefix}thumbImage.height", 180)
                .checkData("${resultPrefix}mobileThumbImage.url",
                           "https://internal.example.com/review/24/201706/28/k72cvtnzg6f0t8sk_mobile.jpeg")
                .checkData("${resultPrefix}mobileThumbImage.width", 450)
                .checkData("${resultPrefix}mobileThumbImage.height", 450)
                .checkData("${resultPrefix}isFavorited", false)
                .checkData("${resultPrefix}isMine", false)
                .checkData("${resultPrefix}isReported", false)
                .checkData("${resultPrefix}userId", "hip*********")
                .checkData("${resultPrefix}isExperienceGroup", false)
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.${resultPrefix}rankingBadge", Matchers.nullValue()))
                .checkData("${resultPrefix}isAdult", false)
    }

    @Test
    fun `구매후기 리스트 검색 조건 페이지(page),정렬 코드(sortCd),출력타입(outputType) 별 테스트`() {

        setBasicDBInfo()

        for (i in 0..19) {
            tbReviews.add(DefaultObjectCreator.getTbReview.also {
                it.content = "NEW CONTENT WRITE !!$i"
                it.attachCount = if (i % 2 == 0) 1 else 0
                it.prodNo = prodNo
                it.totalSatisfaction = i
                it.score = 10F + i
                it.prodNm = "양말$i"
                it.regDate = LocalDate.now().toDate()
                tbReviewRepository.save(it)
            })
        }

        tbViewBasicProdInfoRepository.save(getTbViewBasicProdInfo.also { it.prodNo = prodNo })

        /**
         * page = 1
         * sortCd = 1 (평점순)
         * */
        dealinforeviewlistUrlTemplate(page = "1", sortCd = "1")
                .checkData("reviewList.list[0].reviewSeq",
                           tbReviews[19].reviewSeq!!.toInt())
                .checkData("reviewList.list[0].content",
                           "NEW CONTENT WRITE !!19")
                .checkData("reviewList.list[0].orderInfo.prodNm",
                           "양말19")

        /**
         * page = 1
         * sortCd = 2(최신순)
         * */
        dealinforeviewlistUrlTemplate(page = "1", sortCd = "2")
                .checkData("reviewList.list[0].reviewSeq",
                           tbReviews[19].reviewSeq!!.toInt())
                .checkData("reviewList.list[0].content",
                           "NEW CONTENT WRITE !!19")
                .checkData("reviewList.list[0].orderInfo.prodNm",
                           "양말19")

        /**
         * page = 1
         * sortCd = 3(베스트순)
         * */
        dealinforeviewlistUrlTemplate(page = "1", sortCd = "3")
                .checkData("reviewList.list[0].reviewSeq",
                           tbReviews[19].reviewSeq!!.toInt())
                .checkData("reviewList.list[0].content",
                           "NEW CONTENT WRITE !!19")
                .checkData("reviewList.list[0].orderInfo.prodNm",
                           "양말19")

        /**
         * page = 2
         * sortCd = 1(베스트순)
         * */
        dealinforeviewlistUrlTemplate(page = "2", sortCd = "1")
                .checkData("reviewList.list[0].reviewSeq",
                           tbReviews[9].reviewSeq!!.toInt())
                .checkData("reviewList.list[0].content",
                           "NEW CONTENT WRITE !!9")
                .checkData("reviewList.list[0].orderInfo.prodNm",
                           "양말9")

        /**
         * page = 2
         * sortCd = 2(최신순)
         * */
        dealinforeviewlistUrlTemplate(page = "2", sortCd = "2")
                .checkData("reviewList.list[0].reviewSeq",
                           tbReviews[9].reviewSeq!!.toInt())
                .checkData("reviewList.list[0].content",
                           "NEW CONTENT WRITE !!9")
                .checkData("reviewList.list[0].orderInfo.prodNm",
                           "양말9")

        /**
         * page = 2
         * sortCd = 3(베스트순)
         * */
        dealinforeviewlistUrlTemplate(page = "2", sortCd = "3")
                .checkData("reviewList.list[0].reviewSeq",
                           tbReviews[9].reviewSeq!!.toInt())
                .checkData("reviewList.list[0].content",
                           "NEW CONTENT WRITE !!9")
                .checkData("reviewList.list[0].orderInfo.prodNm",
                           "양말9")

        /**
         * page = 1
         * sortCd = 3(베스트순)
         * outputType = 2 (포토)
         * */
        dealinforeviewlistUrlTemplate(page = "1", sortCd = "3", outputType = "2")
                .checkData("reviewList.list[0].reviewSeq",
                           tbReviews[18].reviewSeq!!.toInt())
                .checkData("reviewList.list[0].content",
                           "NEW CONTENT WRITE !!18")
                .checkData("reviewList.list[0].orderInfo.prodNm",
                           "양말18")
    }

    @Test
    fun `딜 구매후기 리스트 랭킹 등수별 테스트`() {
        setBasicDBInfo()

        tbReviews.add(DefaultObjectCreator.getTbReview.also {
            it.prodNo = prodNo
            it.totalSatisfaction = 5
            it.score = 130F
            it.regDate = LocalDate.now().toDate()
            tbReviewRepository.save(it)
        })

        tbViewBasicProdInfoRepository.save(getTbViewBasicProdInfo.also { it.prodNo = prodNo })

        val resultPrefix = "reviewList.list[0]."

        (1L..10L).forEach {
            tbUserRankingDailyRepository.save(DefaultObjectCreator.getTbUserRankingDaily.apply {
                ranking = it
                mId = DefaultObjectCreator.getTbReview.reviewMId
            })

            dealinforeviewlistUrlTemplate(page = "1", sortCd = "3")
                    .checkData("${resultPrefix}rankingBadge", "top${it}")
        }

        listOf<Long>(11, 50).forEach {
            tbUserRankingDailyRepository.save(DefaultObjectCreator.getTbUserRankingDaily.apply {
                ranking = it
                mId = DefaultObjectCreator.getTbReview.reviewMId
            })

            dealinforeviewlistUrlTemplate(page = "1", sortCd = "3")
                    .checkData("${resultPrefix}rankingBadge", "top50")
        }

        listOf<Long>(51, 100).forEach {
            tbUserRankingDailyRepository.save(DefaultObjectCreator.getTbUserRankingDaily.apply {
                ranking = it
                mId = DefaultObjectCreator.getTbReview.reviewMId
            })

            dealinforeviewlistUrlTemplate(page = "1", sortCd = "3")
                    .checkData("${resultPrefix}rankingBadge", "top100")
        }

        listOf<Long>(101, 500).forEach {
            tbUserRankingDailyRepository.save(DefaultObjectCreator.getTbUserRankingDaily.apply {
                ranking = it
                mId = DefaultObjectCreator.getTbReview.reviewMId
            })

            dealinforeviewlistUrlTemplate(page = "1", sortCd = "3")
                    .checkData("${resultPrefix}rankingBadge", "top500")
        }

        listOf<Long>(501, 1000).forEach {
            tbUserRankingDailyRepository.save(DefaultObjectCreator.getTbUserRankingDaily.apply {
                ranking = it
                mId = DefaultObjectCreator.getTbReview.reviewMId
            })

            dealinforeviewlistUrlTemplate(page = "1", sortCd = "3")
                    .checkData("${resultPrefix}rankingBadge", "top1000")
        }

        listOf<Long>(1001, 2000).forEach {
            tbUserRankingDailyRepository.save(DefaultObjectCreator.getTbUserRankingDaily.apply {
                ranking = it
                mId = DefaultObjectCreator.getTbReview.reviewMId
            })

            dealinforeviewlistUrlTemplate(page = "1", sortCd = "3")
                    .andExpect(MockMvcResultMatchers.jsonPath("$.data.${resultPrefix}rankingBadge",
                                                              Matchers.nullValue()))
        }

    }

    fun dealinforeviewlistUrlTemplate(page: String = "1",
                                      sortCd: String = "1",
                                      outputType: String = "1",
                                      type: String = "1",
                                      wmpMid: String = "0",
                                      offset: String = "0"
    ): ResultActions {
        return mvc.perform(MockMvcRequestBuilders.get("/deal/{dealId}/list", dealNo)
                                   .header(WmpHeaderKey.MID, wmpMid)
                                   .param("page", page)
                                   .param("sortCd", sortCd)
                                   .param("outputType", outputType)
                                   .param("type", type)
                                   .param("offset", offset))
                .andDo(MockMvcResultHandlers.print())
                .andExpect(MockMvcResultMatchers.status().isOk)

    }

}


