package com.wemakeprice.review.api.mypage

import com.wemakeprice.green.web.client.header.WmpHeaderKey
import com.wemakeprice.review.DefaultObjectCreator.getTbReview
import com.wemakeprice.review.DefaultObjectCreator.getTbViewBasicMemberInfo
import com.wemakeprice.review.DefaultObjectCreator.getTbViewOrderShippingInfo
import com.wemakeprice.review.abstracts.ReviewControllerTestAbstract
import com.wemakeprice.review.abstracts.checkData
import com.wemakeprice.review.abstracts.checkError
import com.wemakeprice.review.constants.UserStatus
import com.wemakeprice.review.core.ResponseCode
import com.wemakeprice.review.dao.wmp_review.repository.TbReviewRepository
import com.wemakeprice.review.dao.wmp_review.repository.TbViewBasicMemberInfoRepository
import com.wemakeprice.review.dao.wmp_review.repository.TbViewOrderShippingInfoRepository
import org.hamcrest.Matchers
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.http.HttpHeaders
import org.springframework.restdocs.headers.HeaderDocumentation.headerWithName
import org.springframework.restdocs.headers.HeaderDocumentation.requestHeaders
import org.springframework.restdocs.mockmvc.MockMvcRestDocumentation.document
import org.springframework.restdocs.payload.PayloadDocumentation.fieldWithPath
import org.springframework.restdocs.payload.PayloadDocumentation.responseFields
import org.springframework.restdocs.request.RequestDocumentation.parameterWithName
import org.springframework.restdocs.request.RequestDocumentation.requestParameters
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders
import org.springframework.test.web.servlet.result.MockMvcResultHandlers
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath
import org.springframework.test.web.servlet.result.MockMvcResultMatchers as matchers

class MypageControllerTest : ReviewControllerTestAbstract() {
    @Autowired
    private lateinit var tbReviewRepository: TbReviewRepository

    @Autowired
    private lateinit var tbViewBasicMemberInfoRepository: TbViewBasicMemberInfoRepository

    @Autowired
    private lateinit var tbViewOrderShippingInfoRepository: TbViewOrderShippingInfoRepository

    fun cleanUp() {
        tbReviewRepository.deleteAllInBatch()
        tbViewBasicMemberInfoRepository.deleteAllInBatch()
        tbViewOrderShippingInfoRepository.deleteAllInBatch()
    }

    @Before
    fun dataSetUp() {
        cleanUp()
    }

    @After
    fun tearDown() {
        cleanUp()
    }

    private val prefix = "/mypage"

    private val getHeaders
        get() = HttpHeaders().apply {
            set(WmpHeaderKey.MID, "14988815")
        }

    @Test
    fun `getReviewStatus - 주문배송조회 orderOptNo 별 리뷰 작성가능 상태"`() {
        // No param orderOptNos
        mvc.perform(MockMvcRequestBuilders.get("$prefix/orders/reviewStatus")
                            .headers(getHeaders))
                .andDo(MockMvcResultHandlers.print())
                .checkError(ResponseCode.HAVE_NOT_REQUIRE_PARAMETER)

        // mId 이상
        tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo.apply {
            mId = 14988815L
            userStatus = UserStatus.WITHDRAW_DONE
        })

        mvc.perform(MockMvcRequestBuilders.get("$prefix/orders/reviewStatus")
                            .headers(getHeaders)
                            .param("orderOptNos", "1", "2"))
                .andDo(MockMvcResultHandlers.print())
                .checkError(ResponseCode.INACTIVE_USER)

        tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo.apply {
            mId = 14988815L
            userStatus = UserStatus.NORMAL
        })

        tbViewOrderShippingInfoRepository.saveAll(listOf(
                getTbViewOrderShippingInfo.apply {
                    orderOptNo = 11111.toBigInteger()
                    shippingCode = "D4"
                    orderMId = 14988815L
                },
                getTbViewOrderShippingInfo.apply {
                    orderOptNo = 22222.toBigInteger()
                    shippingCode = "D4"
                    orderMId = 14988815L
                })
        )
        val tbReview = tbReviewRepository.save(
                getTbReview.apply {
                    orderOptNo = 11111.toBigInteger()
                    reviewMId = 14988815L
                }
        )
        mvc.perform(MockMvcRequestBuilders.get("$prefix/orders/reviewStatus")
                            .headers(getHeaders)
                            .param("orderOptNos", "11111", "22222", "33333"))
                .andDo(MockMvcResultHandlers.print())
                .andExpect(matchers.status().isOk)
                .checkData("[0].orderOptNo", 11111)
                .checkData("[0].reviewStatusOrders", "WRITTEN")
                .checkData("[0].reviewSeq", tbReview.reviewSeq!!.toInt())
                .checkData("[1].orderOptNo", 22222)
                .checkData("[1].reviewStatusOrders", "WRITABLE")
                .andExpect(jsonPath("$.data[1].reviewSeq", Matchers.nullValue()))
                .checkData("[2].orderOptNo", 33333)
                .checkData("[2].reviewStatusOrders", "UNABLE_TO_WRITE")
                .andExpect(jsonPath("$.data[2].reviewSeq", Matchers.nullValue()))
                .andDo(document(
                        "mypage-orders-review-status",
                        requestHeaders(
                                headerWithName(WmpHeaderKey.MID).description("MID")
                        ),
                        requestParameters(
                                parameterWithName("orderOptNos").description("orderOptNo 리스트")
                        ),
                        responseFields(
                                fieldWithPath("data[].orderOptNo").description("orderOptNo"),
                                fieldWithPath("data[].reviewStatusOrders").description("reviewStatusOrders"),
                                fieldWithPath("data[].reviewSeq").description("리뷰 키").optional()
                        )
                ))
    }
}