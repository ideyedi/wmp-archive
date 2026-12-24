package com.wemakeprice.review.api.app.v3

import com.fasterxml.jackson.databind.ObjectMapper
import com.nhaarman.mockitokotlin2.any
import com.nhaarman.mockitokotlin2.doNothing
import com.wemakeprice.green.web.client.header.WmpHeaderKey
import com.wemakeprice.review.DefaultObjectCreator
import com.wemakeprice.review.abstracts.ReviewControllerTestAbstract
import com.wemakeprice.review.abstracts.checkData
import com.wemakeprice.review.abstracts.checkError
import com.wemakeprice.review.api.product.ProductControllerTest
import com.wemakeprice.review.common.MessageService
import com.wemakeprice.review.common.constants.API_VERSION_3_0
import com.wemakeprice.review.config.RedisCacheConfig
import com.wemakeprice.review.core.ResponseCode
import com.wemakeprice.review.dao.wmp_review.repository.*
import com.wemakeprice.review.enums.YnFlag
import org.junit.Before
import org.junit.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.mock.mockito.MockBean
import org.springframework.data.redis.cache.RedisCacheManager
import org.springframework.http.HttpHeaders
import org.springframework.http.MediaType
import org.springframework.restdocs.headers.HeaderDocumentation
import org.springframework.restdocs.mockmvc.MockMvcRestDocumentation
import org.springframework.restdocs.mockmvc.RestDocumentationRequestBuilders
import org.springframework.restdocs.payload.PayloadDocumentation
import org.springframework.restdocs.request.RequestDocumentation
import org.springframework.test.web.servlet.result.MockMvcResultHandlers
import org.springframework.test.web.servlet.result.MockMvcResultMatchers
import java.math.BigInteger
import kotlin.test.assertEquals

class AppProductSnsControllerTest : ReviewControllerTestAbstract() {
    @Autowired
    private lateinit var tbReviewRepository: TbReviewRepository

    @Autowired
    private lateinit var tbReviewAttachFileRepository: TbReviewAttachFileRepository

    @Autowired
    private lateinit var tbReviewProdInfoRepository: TbReviewProdInfoRepository

    @Autowired
    private lateinit var tbUserRepository: TbUserRepository

    @Autowired
    private lateinit var tbViewOrderShippingInfoRepository: TbViewOrderShippingInfoRepository

    @Autowired
    private lateinit var tbViewBasicProdInfoRepository: TbViewBasicProdInfoRepository

    @Autowired
    private lateinit var tbViewMngRestrictionInfoRepository: TbViewMngRestrictionInfoRepository

    @Autowired
    private lateinit var tbViewBasicMemberInfoRepository: TbViewBasicMemberInfoRepository

    @Autowired
    private lateinit var tbViewCategoryDivideRepository: TbViewCategoryDivideRepository

    @Autowired
    private lateinit var tbViewCategorySmallRepository: TbViewCategorySmallRepository

    @Autowired
    private lateinit var tbViewCategoryMiddleRepository: TbViewCategoryMiddleRepository

    @Autowired
    private lateinit var tbViewCategoryLargeRepository: TbViewCategoryLargeRepository

    @Autowired
    private lateinit var tbSurveyQuestionRepository: TbSurveyQuestionRepository

    @Autowired
    private lateinit var tbSurveyQuestionAttrObjectiveRepository: TbSurveyQuestionAttrObjectiveRepository

    @Autowired
    private lateinit var tbSurveyQuestionAttrSubjectiveRepository: TbSurveyQuestionAttrSubjectiveRepository

    @Autowired
    private lateinit var tbSurveyQuestionCategoryMappingRepository: TbSurveyQuestionCategoryMappingRepository

    @Autowired
    private lateinit var redisCacheManager: RedisCacheManager

    @Autowired
    private lateinit var objectMapper: ObjectMapper

    @MockBean
    private lateinit var messageService: MessageService

    @Before
    fun before() {
        doNothing().`when`(messageService).sendMessageNewFeed(any())

        tbReviewRepository.deleteAllInBatch()
        tbReviewAttachFileRepository.deleteAllInBatch()
        tbReviewProdInfoRepository.deleteAllInBatch()
        tbUserRepository.deleteAllInBatch()
        tbViewOrderShippingInfoRepository.deleteAllInBatch()
        tbViewBasicProdInfoRepository.deleteAllInBatch()
        tbViewMngRestrictionInfoRepository.deleteAllInBatch()
        tbViewBasicMemberInfoRepository.deleteAllInBatch()
        tbViewCategoryDivideRepository.deleteAllInBatch()
        tbViewCategorySmallRepository.deleteAllInBatch()
        tbViewCategoryMiddleRepository.deleteAllInBatch()
        tbViewCategoryLargeRepository.deleteAllInBatch()
        tbSurveyQuestionRepository.deleteAllInBatch()
        tbSurveyQuestionAttrObjectiveRepository.deleteAllInBatch()
        tbSurveyQuestionAttrSubjectiveRepository.deleteAllInBatch()
        tbSurveyQuestionCategoryMappingRepository.deleteAllInBatch()

        redisCacheManager.getCache(RedisCacheConfig.PRODUCT_BEST_REVIEWS_CACHE_KEY)?.clear()
        redisCacheManager.getCache(RedisCacheConfig.PRODUCT_REVIEWS_CACHE_KEY)?.clear()
    }

    private val getHeaders
        get() = HttpHeaders().apply {
            set(WmpHeaderKey.MID, "73742548")
        }

    private val prefix = "/app/product"

    @Test
    fun `v3_0 구매후기 등록 - 조건에 이상이 없으면 성공해야 한다`() {
        val prodNo = 10001875.toBigInteger()

        tbViewBasicProdInfoRepository.save(DefaultObjectCreator.getTbViewBasicProdInfo.apply {
            this.prodNo = prodNo
        })

        tbViewBasicMemberInfoRepository.save(DefaultObjectCreator.getTbViewBasicMemberInfo.apply {
            mId = 1111
        })

        tbViewOrderShippingInfoRepository.save(DefaultObjectCreator.getTbViewOrderShippingInfo.apply {
            this.orderNo = 1111.toBigInteger()
            this.prodNo = prodNo
            this.optNo = 403778341.toBigInteger()
            this.orderMId = 1111
        })

        val imageAttachSeqs = mutableListOf<BigInteger>().apply {
            add(tbReviewAttachFileRepository.save(DefaultObjectCreator.getTbReviewAttachFile).attachSeq!!)
            add(tbReviewAttachFileRepository.save(DefaultObjectCreator.getTbReviewAttachFile).attachSeq!!)
        }

        mvc.perform(
                RestDocumentationRequestBuilders.post("$prefix/$API_VERSION_3_0/{orderOptionNo}/review", 64528)
                        .headers(getHeaders.apply {
                            set(WmpHeaderKey.MID, "1111")
                            set(WmpHeaderKey.USER_AGENT_TYPE, "MWEB")
                        })
                        .content(objectMapper.writeValueAsString(DefaultObjectCreator.getReviewRequest.copy(
                                satisfaction = 4,
                                imageAttachSeqList = imageAttachSeqs
                        )))
                        .contentType(MediaType.APPLICATION_JSON)
        )
                .andDo(MockMvcResultHandlers.print())
                .andExpect(MockMvcResultMatchers.status().isOk)
                .checkData("isSuccess", true)
                .andDo(
                        MockMvcRestDocumentation.document(
                                "app-product-review-write-$API_VERSION_3_0",
                                HeaderDocumentation.requestHeaders(
                                        HeaderDocumentation.headerWithName(WmpHeaderKey.MID).description("MID"),
                                        HeaderDocumentation.headerWithName(WmpHeaderKey.USER_AGENT_TYPE).description("유저 에이전트 유형")
                                ),
                                RequestDocumentation.pathParameters(
                                        RequestDocumentation.parameterWithName("orderOptionNo").description("주문옵션번호")
                                ),
                                ProductControllerTest.reviewWriteRequestDocument(API_VERSION_3_0),
                                PayloadDocumentation.responseFields(
                                        PayloadDocumentation.fieldWithPath("data.isSuccess").description("등록 성공 여부")
                                )
                        )
                )

        tbUserRepository.findByMId(1111)!!.also {
            assertEquals("mor*****", it.nickname)
            assertEquals("", it.profileImageUri)
            assertEquals(YnFlag.Const.N, it.exposeNameYn)
            assertEquals(0, it.helpfulCount)
            assertEquals(1, it.reviewCount)
            assertEquals(60.9F, it.reviewScore)
            assertEquals(0F, it.feedbackScore)
            assertEquals(60.9F, it.totalScore)
        }

        tbReviewRepository.findByOrderOptNo(64528.toBigInteger())!!.also {
            assertEquals(1111.toBigInteger(), it.orderNo)
            assertEquals(10001875.toBigInteger(), it.prodNo)
            assertEquals(403778341.toBigInteger(), it.optNo)
            assertEquals(1111, it.reviewMId)
            assertEquals("[TEST]출고일미정 상품4", it.prodNm)
            assertEquals(8, it.totalSatisfaction)
            assertEquals(4, it.orderSatisfaction)
            assertEquals(4, it.shipSatisfaction)
            assertEquals("", it.reviewContent)
            assertEquals("1379 content", it.content)
            assertEquals("mor*****", it.reviewUserId)
            assertEquals("유*호", it.reviewUserName)
            assertEquals(3, it.userAgentCd)
            assertEquals(1, it.serviceCd)
            assertEquals(60.9F, it.score)

            tbReviewAttachFileRepository.findByReviewSeqOrderByAttachSeq(it.reviewSeq!!).also { attachFiles ->
                assertEquals(imageAttachSeqs[0], attachFiles[0].attachSeq)
                assertEquals(imageAttachSeqs[1], attachFiles[1].attachSeq)
            }
        }
    }

    @Test
    fun `v3_0 - 구매후기 작성창 - 정상 조회`() {
        val prodNo = 100017825.toBigInteger()
        val orderOptNo =
                tbViewOrderShippingInfoRepository.save(DefaultObjectCreator.getTbViewOrderShippingInfo).orderOptNo
        tbViewBasicMemberInfoRepository.save(DefaultObjectCreator.getTbViewBasicMemberInfo.apply {
            mId = 73742548
        })
        val cateCd = 4104849L
        tbViewBasicProdInfoRepository.save(DefaultObjectCreator.getTbViewBasicProdInfo.apply {
            this.prodNo = prodNo
            this.dcateCd = cateCd
        })

        mvc.perform(
                RestDocumentationRequestBuilders.get("$prefix/$API_VERSION_3_0/{orderOptionNo}/writable", orderOptNo)
                        .headers(getHeaders)
        )
                .andDo(MockMvcResultHandlers.print())
                .andExpect(MockMvcResultMatchers.status().isOk)
                .checkData("productOption.productName", "[TEST]출고일미정 상품4")
                .checkData("productOption.optionName", "옵션명은 이것")
                .checkData("productOption.thumbnailUri",
                           "https://internal.example.com/wmp-product/5/782/100017825/100017825_small.jpg")
                .checkData("isExposeReview", true)
    }

    @Test
    fun `v3_0 - 구매후기 작성창 - 기 작성된 리뷰가 있을 경우 에러가 아닌 리뷰 수정에 필요한 데이터 리턴`() {
        val prodNo = 100017825.toBigInteger()
        val mId = 73742548L
        val orderOptNo =
                tbViewOrderShippingInfoRepository.save(DefaultObjectCreator.getTbViewOrderShippingInfo).orderOptNo

        tbUserRepository.save(DefaultObjectCreator.getTbUser.apply {
            this.mId = mId
        })
        tbViewBasicMemberInfoRepository.save(DefaultObjectCreator.getTbViewBasicMemberInfo.apply {
            this.mId = mId
        })
        val cateCd = 4104849L
        tbViewBasicProdInfoRepository.save(DefaultObjectCreator.getTbViewBasicProdInfo.apply {
            this.prodNo = prodNo
            this.dcateCd = cateCd
        })

        val tbReview = tbReviewRepository.save(DefaultObjectCreator.getTbReview.apply {
            this.orderOptNo = orderOptNo
            this.prodNo = prodNo
            reviewMId = mId
        })

        mvc.perform(
                RestDocumentationRequestBuilders.get("$prefix/$API_VERSION_3_0/{orderOptionNo}/writable", orderOptNo)
                        .headers(getHeaders)
        )
                .andDo(MockMvcResultHandlers.print())
                .andExpect(MockMvcResultMatchers.status().isOk)
                .checkData("productOption.productName", "[TEST]출고일미정 상품4")
                .checkData("productOption.optionName", "옵션명은 이것")
                .checkData("productOption.thumbnailUri",
                           "https://internal.example.com/wmp-product/5/782/100017825/100017825_small.jpg")
                .checkData("review.reviewSeq", tbReview.reviewSeq!!.toInt())
                .checkData("review.satisfaction", 3)
                .checkData("review.reviewContent", "당신이 떠나시던 그 날은 그렇게 비가 왔어요")
    }

    @Test
    fun `v3_0 - 구매후기 작성창 - 기 작성된 리뷰가 있는데 삭제 되었을 경우 ReviewNotFoundReviewException`() {
        val prodNo = 100017825.toBigInteger()
        val mId = 73742548L
        val orderOptNo =
                tbViewOrderShippingInfoRepository.save(DefaultObjectCreator.getTbViewOrderShippingInfo).orderOptNo

        tbUserRepository.save(DefaultObjectCreator.getTbUser.apply {
            this.mId = mId
        })
        tbViewBasicMemberInfoRepository.save(DefaultObjectCreator.getTbViewBasicMemberInfo.apply {
            this.mId = mId
        })
        val cateCd = 4104849L
        tbViewBasicProdInfoRepository.save(DefaultObjectCreator.getTbViewBasicProdInfo.apply {
            this.prodNo = prodNo
            this.dcateCd = cateCd
        })

        tbReviewRepository.save(DefaultObjectCreator.getTbReview.apply {
            this.orderOptNo = orderOptNo
            this.prodNo = prodNo
            this.delYn = YnFlag.Const.Y
            reviewMId = mId
        })

        mvc.perform(
                RestDocumentationRequestBuilders.get("$prefix/$API_VERSION_3_0/{orderOptionNo}/writable", orderOptNo)
                        .headers(getHeaders)
        )
                .andDo(MockMvcResultHandlers.print())
                .checkError(ResponseCode.NOT_FOUND_REVIEW)
    }
}