package com.wemakeprice.review.api.partner

import com.fasterxml.jackson.databind.ObjectMapper
import com.wemakeprice.green.web.client.header.WmpHeaderKey
import com.wemakeprice.review.DefaultObjectCreator
import com.wemakeprice.review.DefaultObjectCreator.getTbReview
import com.wemakeprice.review.DefaultObjectCreator.getTbReviewAttachFile
import com.wemakeprice.review.DefaultObjectCreator.getTbViewBasicProdInfo
import com.wemakeprice.review.abstracts.ReviewControllerTestAbstract
import com.wemakeprice.review.constants.AdminHeaderKey
import com.wemakeprice.review.core.ResponseCode
import com.wemakeprice.review.dao.wmp_review.repository.*
import com.wemakeprice.review.enums.YnFlag
import org.hamcrest.Matchers
import org.junit.Before
import org.junit.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.http.HttpHeaders
import org.springframework.http.MediaType
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders
import org.springframework.test.web.servlet.result.MockMvcResultHandlers
import org.springframework.test.web.servlet.result.MockMvcResultMatchers
import kotlin.test.assertEquals

class PartnerControllerTest : ReviewControllerTestAbstract() {
    @Autowired
    private lateinit var tbReviewRepository: TbReviewRepository

    @Autowired
    private lateinit var tbReviewAttachFileRepository: TbReviewAttachFileRepository

    @Autowired
    private lateinit var tbReviewProdInfoRepository: TbReviewProdInfoRepository

    @Autowired
    private lateinit var tbReviewViewStatusHistoryRepository: TbReviewViewStatusHistoryRepository

    @Autowired
    private lateinit var tbReviewBlindRequestRepository: TbReviewBlindRequestRepository

    @Autowired
    private lateinit var tbViewBasicMemberInfoRepository: TbViewBasicMemberInfoRepository

    @Autowired
    lateinit var tbViewBasicProdInfoRepository: TbViewBasicProdInfoRepository

    @Before
    fun resetApiMock() {
        tbReviewRepository.deleteAllInBatch()
        tbReviewAttachFileRepository.deleteAllInBatch()
        tbReviewProdInfoRepository.deleteAllInBatch()
        tbReviewViewStatusHistoryRepository.deleteAllInBatch()
        tbReviewBlindRequestRepository.deleteAllInBatch()
        tbViewBasicMemberInfoRepository.deleteAllInBatch()
        tbViewBasicProdInfoRepository.deleteAllInBatch()
    }

    val prodNo = 10000033.toBigInteger()

    @Test
    fun `구매후기 관리 상세`() {
        tbViewBasicProdInfoRepository.save(getTbViewBasicProdInfo.also { it.prodNo = prodNo })
        
        setApiGetOptionData()

        val tbReview = getTbReview.also {
            it.prodNo = prodNo
        }.also {
            tbReviewRepository.save(it)
        }

        getTbReviewAttachFile.also {
            it.reviewSeq = tbReview.reviewSeq!!
            it.sortNo = 1
        }.also {
            tbReviewAttachFileRepository.save(it)
        }
        getTbReviewAttachFile.also {
            it.reviewSeq = tbReview.reviewSeq!!
            it.sortNo = 2
        }.also {
            tbReviewAttachFileRepository.save(it)
        }

        mvc.perform(MockMvcRequestBuilders.get("/biz/detail/{reviewSeq}",
                                               tbReview.reviewSeq))
                .andExpect(MockMvcResultMatchers.status().isOk)
                .andDo(MockMvcResultHandlers.print())
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.reviewSeq",
                                                          Matchers.`is`(tbReview.reviewSeq!!.toInt())))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.orderNo", Matchers.`is`(1111)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.prodNo", Matchers.`is`(10000033)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.optNo", Matchers.`is`(403778341)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.optTitle",
                                                          Matchers.`is`("1 | 2 | 테스트 t옵션 1 : 3 | 테스트 t옵션 2 : 4")))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.reviewContent",
                                                          Matchers.`is`("당신이 떠나시던 그 날은 그렇게 비가 왔어요")))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.reviewUserId", Matchers.`is`("hip*********")))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.companyId", Matchers.`is`("daiso123")))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.helpfulCount", Matchers.`is`(1)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.likeCount", Matchers.`is`(10)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.reviewFileInfoDtoList[0].imageUrl",
                                                          Matchers.`is`("https://internal.example.com/review/24/201706/28/k72cvtnzg6f0t8sk.jpeg")))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.reviewFileInfoDtoList[0].pcThumbImageWidth",
                                                          Matchers.`is`(180)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.reviewFileInfoDtoList[0].mobileThumbImageWidth",
                                                          Matchers.`is`(450)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.reviewFileInfoDtoList[1].imageUrl",
                                                          Matchers.`is`("https://internal.example.com/review/24/201706/28/k72cvtnzg6f0t8sk.jpeg")))
    }

    @Test
    fun `구매후기 관리 상세, content 데이터에 후기가 있을 경우, 해당 데이터로 후기를 보여줌`() {
        tbViewBasicProdInfoRepository.save(getTbViewBasicProdInfo.also { it.prodNo = prodNo })

        setApiGetOptionData()

        val tbReview = getTbReview.also {
            it.content = "새 후기 데이터 등럭 됨"
            it.prodNo = prodNo
        }.also {
            tbReviewRepository.save(it)
        }

        getTbReviewAttachFile.also {
            it.reviewSeq = tbReview.reviewSeq!!
            it.sortNo = 1
        }.also {
            tbReviewAttachFileRepository.save(it)
        }
        getTbReviewAttachFile.also {
            it.reviewSeq = tbReview.reviewSeq!!
            it.sortNo = 2
        }.also {
            tbReviewAttachFileRepository.save(it)
        }

        mvc.perform(MockMvcRequestBuilders.get("/biz/detail/{reviewSeq}",
                                               tbReview.reviewSeq))
                .andExpect(MockMvcResultMatchers.status().isOk)
                .andDo(MockMvcResultHandlers.print())
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.reviewContent",
                                                          Matchers.`is`("새 후기 데이터 등럭 됨")))
    }

    val header = HttpHeaders().apply {
        add("Accept", "application/json")
        add(WmpHeaderKey.MID, "0")
        add(AdminHeaderKey.COMPANY_ID, "ferrari")
        add(AdminHeaderKey.COMPANY_NAME, "테스트이름")
    }

    val param = mutableMapOf(
            "blindReason" to "처리 잘 되나 테스트로 블라인드 요청함.",
            "companyId" to "ferrari",
            "companyName" to "테스트이름",
            "mId" to "0",
            "reviewSeq" to ""
    )

    val y = YnFlag.Const.Y
    val n = YnFlag.Const.N

    @Test
    fun `블라인드 요청 시, 블라인드 요청 데이터가 등록 되어야 한다`() {
        val prodNo = 101006545.toBigInteger()
        val review = getTbReview.also {
            it.prodNo = prodNo
            it.blindYn = n
            it.exposureYn = y
            it.companyId = "ferrari"
        }.also {
            tbReviewRepository.save(it)
        }
        DefaultObjectCreator.getTbReviewProdInfo.also {
            it.prodNo = prodNo
        }.also {
            tbReviewProdInfoRepository.save(it)
        }

        assertEquals(null, tbReviewBlindRequestRepository.findByReviewSeq(review.reviewSeq!!), "미 존재")

        mvc.perform(MockMvcRequestBuilders
                            .post("/biz/request/blind")
                            .contentType(MediaType.APPLICATION_JSON)
                            .headers(header)
                            .content(ObjectMapper().writeValueAsString(param.also {
                                it.set("reviewSeq",
                                       review.reviewSeq!!.toString())
                            })
                            ))
                .andExpect(MockMvcResultMatchers.status().is2xxSuccessful)
                .andExpect(MockMvcResultMatchers.jsonPath(
                        "$.data",
                        Matchers.`is`(ResponseCode.SUCCESS.name.toLowerCase())
                ))

        tbReviewBlindRequestRepository.findByReviewSeq(review.reviewSeq!!).run {
            assertEquals(review.reviewSeq, this!!.reviewSeq, "요청된 reviewSeq")
            assertEquals(param.get("blindReason"), this.blindReason, "요청 사유")
        }
    }

    @Test
    fun `블라인드 요청 시, 요청자와 후기의 companyId가 다를 경우, 등록 거부 된다`() {
        val prodNo = 101006545.toBigInteger()
        val review = getTbReview.also {
            it.prodNo = prodNo
            it.blindYn = n
            it.exposureYn = y
            it.companyId = "hyundai"
        }.also {
            tbReviewRepository.save(it)
        }
        DefaultObjectCreator.getTbReviewProdInfo.also {
            it.prodNo = prodNo
        }.also {
            tbReviewProdInfoRepository.save(it)
        }

        assertEquals(null, tbReviewBlindRequestRepository.findByReviewSeq(review.reviewSeq!!), "미 존재")

        mvc.perform(MockMvcRequestBuilders
                            .post("/biz/request/blind")
                            .contentType(MediaType.APPLICATION_JSON)
                            .headers(header)
                            .content(ObjectMapper().writeValueAsString(param.also {
                                it.set("reviewSeq",
                                       review.reviewSeq!!.toString())
                            })
                            ))
                .andExpect(MockMvcResultMatchers.status().is4xxClientError)
                .andExpect(MockMvcResultMatchers.jsonPath(
                        "$.errors[0].detail",
                        Matchers.`is`("블라인드 요청 권한이 없습니다.")
                ))

        assertEquals(null, tbReviewBlindRequestRepository.findByReviewSeq(review.reviewSeq!!), "미 존재")
    }
}
