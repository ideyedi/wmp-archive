package com.wemakeprice.review.api.review.v3

import com.fasterxml.jackson.databind.ObjectMapper
import com.wemakeprice.green.web.client.header.WmpHeaderKey
import com.wemakeprice.review.DefaultObjectCreator
import com.wemakeprice.review.abstracts.ReviewControllerTestAbstract
import com.wemakeprice.review.abstracts.checkData
import com.wemakeprice.review.abstracts.checkSize
import com.wemakeprice.review.abstracts.doesNotExist
import com.wemakeprice.review.api.review.ReviewControllerTest
import com.wemakeprice.review.api.review.dto.ReviewRequest
import com.wemakeprice.review.common.constants.API_VERSION_3_0
import com.wemakeprice.review.common.constants.RestrictionDivision
import com.wemakeprice.review.common.constants.ReviewExposeFlag
import com.wemakeprice.review.config.RedisCacheConfig
import com.wemakeprice.review.core.exception.v3.ReviewUnauthorizedAdultException
import com.wemakeprice.review.dao.wmp_review.repository.*
import com.wemakeprice.review.enums.AttachType
import com.wemakeprice.review.enums.YnFlag
import com.wemakeprice.review.lib.ValidatorUtil
import org.junit.Before
import org.junit.Test
import org.mockito.Mockito.doNothing
import org.mockito.Mockito.doThrow
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.mock.mockito.SpyBean
import org.springframework.data.redis.cache.RedisCacheManager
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

class ReviewSnsControllerTest : ReviewControllerTestAbstract() {
    @Autowired
    private lateinit var tbUserRepository: TbUserRepository

    @Autowired
    private lateinit var tbReviewRepository: TbReviewRepository

    @Autowired
    private lateinit var tbReviewAttachFileRepository: TbReviewAttachFileRepository

    @Autowired
    private lateinit var tbViewBasicProdInfoRepository: TbViewBasicProdInfoRepository

    @Autowired
    private lateinit var tbViewBasicMemberInfoRepository: TbViewBasicMemberInfoRepository

    @Autowired
    private lateinit var tbViewOrderShippingInfoRepository: TbViewOrderShippingInfoRepository

    @Autowired
    private lateinit var tbViewMngRestrictionInfoRepository: TbViewMngRestrictionInfoRepository

    @Autowired
    private lateinit var tbReviewProdInfoRepository: TbReviewProdInfoRepository

    @Autowired
    private lateinit var objectMapper: ObjectMapper

    @SpyBean
    private lateinit var validatorUtil: ValidatorUtil

    @Autowired
    private lateinit var redisCacheManager: RedisCacheManager

    fun cleanUp() {
        tbUserRepository.deleteAllInBatch()
        tbReviewRepository.deleteAllInBatch()
        tbReviewAttachFileRepository.deleteAllInBatch()
        tbViewBasicMemberInfoRepository.deleteAllInBatch()
        tbViewOrderShippingInfoRepository.deleteAllInBatch()
        tbViewBasicProdInfoRepository.deleteAllInBatch()
        tbViewMngRestrictionInfoRepository.deleteAllInBatch()
        tbReviewProdInfoRepository.deleteAllInBatch()
    }

    @Before
    fun dataSetUp() {
        cleanUp()

        redisCacheManager.getCache(RedisCacheConfig.PRODUCT_BASIC_PROD_INFOS_SNS_CACHE_KEY)?.clear()
    }

    private val mId = 14988815L

    fun setReviewData(exposeReviewProd: String? = ReviewExposeFlag.Expose,
                      exposeReviewMngRestriction: String? = ReviewExposeFlag.ExposeLowerCase
    ): BigInteger {
        val mId = this.mId

        DefaultObjectCreator.getTbReview.apply {
            reviewMId = mId
        }.also {
            tbUserRepository.save(DefaultObjectCreator.getTbUser.apply {
                this.mId = mId
            })

            tbViewBasicMemberInfoRepository.save(DefaultObjectCreator.getTbViewBasicMemberInfo.apply {
                this.mId = mId
            })

            tbViewBasicProdInfoRepository.save(DefaultObjectCreator.getTbViewBasicProdInfo.apply {
                this.prodNo = it.prodNo
                this.reviewDisp = exposeReviewProd
            })

            if (null != exposeReviewMngRestriction) {
                tbViewMngRestrictionInfoRepository.save(DefaultObjectCreator.getTbViewMngRestrictionInfo.apply {
                    restrictionDivision = RestrictionDivision.REVIEW
                    cateCd = 0
                    useYn = exposeReviewMngRestriction
                })
            }

            tbViewOrderShippingInfoRepository.save(DefaultObjectCreator.getTbViewOrderShippingInfo.apply {
                this.orderOptNo = it.orderOptNo!!
                this.prodNo = it.prodNo
                this.orderMId = it.reviewMId
            })

            tbReviewRepository.save(it)
            return it.reviewSeq!!
        }
    }


    @Test
    fun `v3_0 - modifyInfo - 구매후기 수정창에서 필요한 정보 조회`() {
        // given
        val reviewSeq = setReviewData()

        // then
        mvc.perform(RestDocumentationRequestBuilders.get("/$API_VERSION_3_0/{reviewSeq}/modify/info", reviewSeq)
                            .header(WmpHeaderKey.MID, mId)
        )
                .andDo(MockMvcResultHandlers.print())
                .andExpect(MockMvcResultMatchers.status().isOk)
                .andDo(MockMvcRestDocumentation.document(
                        "review-modify-info-$API_VERSION_3_0",
                        HeaderDocumentation.requestHeaders(
                                HeaderDocumentation.headerWithName(WmpHeaderKey.MID).description("MID")
                        ),
                        RequestDocumentation.pathParameters(
                                RequestDocumentation.parameterWithName("reviewSeq").description("리뷰 시퀀스")
                        ),
                        PayloadDocumentation.responseFields(
                                PayloadDocumentation.fieldWithPath("data.productOption").description("상품옵션정보"),
                                PayloadDocumentation.fieldWithPath("data.productOption.optionName").description("옵션명"),
                                PayloadDocumentation.fieldWithPath("data.productOption.productName").description("상품명"),
                                PayloadDocumentation.fieldWithPath("data.productOption.productNo").description("상품번호"),
                                PayloadDocumentation.fieldWithPath("data.productOption.thumbnailUri").description("섬네일 이미지 주소"),
                                PayloadDocumentation.fieldWithPath("data.review").description("작성한 리뷰정보"),
                                PayloadDocumentation.fieldWithPath("data.review.reviewSeq").description("리뷰 시퀀스"),
                                PayloadDocumentation.fieldWithPath("data.review.satisfaction").description("상품 만족도"),
                                PayloadDocumentation.fieldWithPath("data.review.reviewContent").description("리뷰 내용"),
                                PayloadDocumentation.fieldWithPath("data.review.reviewImages").description("리뷰에 포함된 이미지 uri들"),
                                PayloadDocumentation.fieldWithPath("data.isExposeReview").description("구매후기 노출 여부"),
                                PayloadDocumentation.fieldWithPath("data.user.profileImageUri").description("유저 이미지 uri"),
                                PayloadDocumentation.fieldWithPath("data.user.userName").description("유저명(마스킹ID or 닉네임)")
                        )
                ))
    }

    @Test
    fun `v3_0 - modifyInfo - 구매후기 수정창에서 필요한 정보 조회 - 상품 리뷰 비노출 설정시 리뷰 내용 제거`() {
        val reviewSeq = setReviewData(ReviewExposeFlag.UnExpose)

        mvc.perform(RestDocumentationRequestBuilders.get("/$API_VERSION_3_0/{reviewSeq}/modify/info", reviewSeq)
                            .header(WmpHeaderKey.MID, mId))
                .andDo(MockMvcResultHandlers.print())
                .andExpect(MockMvcResultMatchers.status().isOk)
                .checkData("isExposeReview", false)
                .checkData("review.reviewSeq", reviewSeq.toInt())
                .checkData("review.reviewContent", "")
                .checkSize("review.reviewImages", 0)
    }

    @Test
    fun `v3_0 - modifyInfo - 구매후기 수정창에서 필요한 정보 조회 - 카테고리 리뷰 비노출 설정시 리뷰 내용 제거`() {
        val reviewSeq = setReviewData(ReviewExposeFlag.Expose, ReviewExposeFlag.UnExposeLowerCase)

        mvc.perform(RestDocumentationRequestBuilders.get("/$API_VERSION_3_0/{reviewSeq}/modify/info", reviewSeq)
                            .header(WmpHeaderKey.MID, mId))
                .andDo(MockMvcResultHandlers.print())
                .andExpect(MockMvcResultMatchers.status().isOk)
                .checkData("isExposeReview", false)
                .checkData("review.reviewSeq", reviewSeq.toInt())
                .checkData("review.reviewContent", "")
                .checkSize("review.reviewImages", 0)
    }

    @Test
    fun `v3_0 - modify - 구매후기 수정`() {
        // given
        val reviewSeq = setReviewData()

        tbReviewAttachFileRepository.save(DefaultObjectCreator.getTbReviewAttachFile.apply {
            this.reviewSeq = reviewSeq!!
        })

        val attachFileInfo2 = tbReviewAttachFileRepository.save(DefaultObjectCreator.getTbReviewAttachFile.apply {
            this.reviewSeq = reviewSeq!!
            attachUrl = "https://internal.example.com/review/50/201911/25/6s9l7bieg5dsjkvc.png"
        })

        val attachFileInfo3 = tbReviewAttachFileRepository.save(DefaultObjectCreator.getTbReviewAttachFile.apply {
            this.reviewSeq = reviewSeq!!
            attachUrl = "https://internal.example.com/00/aos_sample.mp4"
            attachType = AttachType.VOD.name
        })

        tbReviewRepository.save(tbReviewRepository.findByReviewSeq(reviewSeq)!!.apply {
            this.attachCount = 2
            this.attachVodCount = 1
        })

        // then
        mvc.perform(RestDocumentationRequestBuilders.put("/$API_VERSION_3_0/{reviewSeq}/modify", reviewSeq)
                            .header(WmpHeaderKey.MID, mId)
                            .content(objectMapper.writeValueAsString(
                                    ReviewRequest(
                                            satisfaction = 5,
                                            content = "1379 content",
                                            imageAttachSeqList = listOf(attachFileInfo2.attachSeq!!, attachFileInfo3.attachSeq!!)
                                    ))
                            )
                            .contentType(MediaType.APPLICATION_JSON)
        )
                .andDo(MockMvcResultHandlers.print())
                .andExpect(MockMvcResultMatchers.status().isOk)
                .checkData("isSuccess", true)
                .checkData("review.reviewSeq", reviewSeq.toInt())

        tbReviewRepository.findByReviewSeq(reviewSeq)!!.also {
            assertEquals(1, it.attachCount)
            assertEquals(1, it.attachVodCount)
        }

        tbReviewProdInfoRepository.findByProdNo(10001875.toBigInteger())!!.also {
            assertEquals(1, it.photoCount)
            assertEquals(1, it.vodCount)
        }

        mvc.perform(RestDocumentationRequestBuilders.put("/$API_VERSION_3_0/{reviewSeq}/modify", reviewSeq)
                            .header(WmpHeaderKey.MID, mId)
                            .content(objectMapper.writeValueAsString(
                                    ReviewRequest(
                                            satisfaction = 5,
                                            content = "1379 content",
                                            imageAttachSeqList = listOf(attachFileInfo2.attachSeq!!)
                                    ))
                            )
                            .contentType(MediaType.APPLICATION_JSON)
        )
                .andDo(MockMvcResultHandlers.print())
                .andExpect(MockMvcResultMatchers.status().isOk)
                .checkData("isSuccess", true)
                .checkData("review.reviewSeq", reviewSeq.toInt())
                .andDo(MockMvcRestDocumentation.document(
                        "review-modify-$API_VERSION_3_0",
                        HeaderDocumentation.requestHeaders(
                                HeaderDocumentation.headerWithName(WmpHeaderKey.MID).description("MID")
                        ),
                        RequestDocumentation.pathParameters(
                                RequestDocumentation.parameterWithName("reviewSeq").description("리뷰 시퀀스")
                        ),
                        ReviewControllerTest.reviewModifyRequestDocument(
                                API_VERSION_3_0),
                        PayloadDocumentation.responseFields(
                                PayloadDocumentation.fieldWithPath("data.isSuccess").description("성공 여부"),
                                PayloadDocumentation.fieldWithPath("data.review").description("리뷰정보"),
                                PayloadDocumentation.fieldWithPath("data.review.reviewSeq").description("리뷰 시퀀스"),
                                PayloadDocumentation.fieldWithPath("data.review.productNo").description("상품번호"),
                                PayloadDocumentation.fieldWithPath("data.review.productName").description("상품명"),
                                PayloadDocumentation.fieldWithPath("data.review.optionName").description("옵션명"),
                                PayloadDocumentation.fieldWithPath("data.review.userName").description("유저명(마스킹ID | 실명)"),
                                PayloadDocumentation.fieldWithPath("data.review.profileImageUri").description("유저 이미지 uri"),
                                PayloadDocumentation.fieldWithPath("data.review.satisfaction").description("상품 만족도"),
                                PayloadDocumentation.fieldWithPath("data.review.reviewDate").description("리뷰 작성일"),
                                PayloadDocumentation.fieldWithPath("data.review.reviewContent").description("리뷰 내용"),
                                PayloadDocumentation.fieldWithPath("data.review.helpfulCount").description("도움된 회수"),
                                PayloadDocumentation.fieldWithPath("data.review.reviewImages").description("리뷰에 포함된 이미지 uri들"),
                                PayloadDocumentation.fieldWithPath("data.review.mId").description("암호화 된 리뷰어 m_id"),
                                PayloadDocumentation.fieldWithPath("data.review.isWithdraw").description("탈퇴 여부"),
                                PayloadDocumentation.fieldWithPath("data.review.isAdult").description("성인 상품 여부"),
                                PayloadDocumentation.fieldWithPath("data.review.isMine").description("자신이 작성한 여부"),
                                PayloadDocumentation.fieldWithPath("data.review.isBlind").description("블라인드 여부"),
                                PayloadDocumentation.fieldWithPath("data.review.isHelpful").description("도움이 돼요 눌림 여부"),
                                PayloadDocumentation.fieldWithPath("data.review.isReported").description("본인 신고 여부"),
                                PayloadDocumentation.fieldWithPath("data.review.isBanned").description("차단 여부"),
                                PayloadDocumentation.fieldWithPath("data.review.isWishlist").description("위시 상품 여부"),
                                PayloadDocumentation.fieldWithPath("data.review.thumbnailUri").description("섬네일 이미지 주소"),
                                PayloadDocumentation.fieldWithPath("data.review.badge").description("유저가 가진 배지들"),
                                PayloadDocumentation.fieldWithPath("data.review.linkShareReview.type").description(
                                        "리뷰 공유 타입"),
                                PayloadDocumentation.fieldWithPath("data.review.linkShareReview.value").description(
                                        "리뷰 공유 URL"),
                                PayloadDocumentation.fieldWithPath("data.review.reviewImages").description(
                                        "구매후기에 포함된 이미지 URI 목록"),
                                PayloadDocumentation.fieldWithPath("data.review.reviewImages[].attachSeq").description("첨부파일 시퀀스"),
                                PayloadDocumentation.fieldWithPath("data.review.reviewImages[].sortNo").description("정렬 순번"),
                                PayloadDocumentation.fieldWithPath("data.review.reviewImages[].uri").description("이미지 URI"),
                                PayloadDocumentation.fieldWithPath("data.review.reviewImages[].width").description("이미지 넓이"),
                                PayloadDocumentation.fieldWithPath("data.review.reviewImages[].height").description("이미지 높이"),
                                PayloadDocumentation.fieldWithPath("data.review.reviewImages[].attachType").description(
                                        "첨부파일 종류 (IMG, VOD)"),
                                PayloadDocumentation.fieldWithPath("data.review.isUserReported").description("유저 신고 여부")
                        )
                ))

        tbReviewRepository.findByReviewSeq(reviewSeq)!!.also {
            assertEquals(1, it.attachCount)
            assertEquals(0, it.attachVodCount)
        }

        tbReviewProdInfoRepository.findByProdNo(10001875.toBigInteger())!!.also {
            assertEquals(1, it.photoCount)
            assertEquals(0, it.vodCount)
        }
    }

    @Test
    fun `v3_0 - 구매후기 상세`() {
        // given
        val prodNo = 100017825.toBigInteger()
        val tbViewBasicMemberInfo = tbViewBasicMemberInfoRepository.save(DefaultObjectCreator.getTbViewBasicMemberInfo)

        tbUserRepository.save(DefaultObjectCreator.getTbUser.apply {
            mId = tbViewBasicMemberInfo.mId
            this.exposeNameYn = YnFlag.Const.N
        })

        val tbViewOrderShippingInfo = tbViewOrderShippingInfoRepository.save(
                DefaultObjectCreator.getTbViewOrderShippingInfo.copy(
                        prodNo = prodNo
                )
        )

        val tbReview = tbReviewRepository.save(DefaultObjectCreator.getTbReview.apply {
            this.prodNo = prodNo
            orderOptNo = tbViewOrderShippingInfo.orderOptNo
            reviewMId = tbViewBasicMemberInfo.mId
        })

        tbViewBasicProdInfoRepository.save(DefaultObjectCreator.getTbViewBasicProdInfo.apply {
            this.prodNo = tbReview.prodNo
        })

        // then
        mvc.perform(
                RestDocumentationRequestBuilders.get(
                        "/$API_VERSION_3_0/{reviewSeq}/detail",
                        tbReview.reviewSeq
                ).header(WmpHeaderKey.MID, mId)
        )
                .andDo(MockMvcResultHandlers.print())
                .checkData("isExposeReview", true)
                .checkData("productOption.productNo", 100017825)
                .checkData("productOption.productName", "[TEST]출고일미정 상품4")
                .checkData("productOption.optionName", "옵션명은 이것")
                .checkData("review.reviewSeq", tbReview.reviewSeq!!.toInt())
                .checkData("review.productName", "양말")
                .checkData("review.optionName", "양말 15")
                .checkData("review.userName", "테스터")
                .checkData("review.profileImageUri", "https://internal.example.com/profile/test.jpg")
                .checkData("review.satisfaction", 3)
                .checkData("review.reviewDate", "2019.11.19")
                .checkData("review.reviewContent", "당신이 떠나시던 그 날은 그렇게 비가 왔어요")
                .checkData("review.helpfulCount", 1)
                .checkSize("review.reviewImages", 0)
                .checkData("review.isAdult", false)
                .checkData("review.isMine", false)
                .checkData("review.mId", "NzM3NDI1NDg=")
                .checkData("review.isWithdraw", false)
                .checkData("review.isHelpful", false)
                .checkData("review.isReported", false)
                .checkData("review.isBlind", false)
                .andDo(
                        MockMvcRestDocumentation.document(
                                "review-detail-$API_VERSION_3_0",
                                HeaderDocumentation.requestHeaders(
                                        HeaderDocumentation.headerWithName(WmpHeaderKey.MID).description("MID")
                                ),
                                RequestDocumentation.pathParameters(
                                        RequestDocumentation.parameterWithName("reviewSeq").description("리뷰 시퀀스")
                                ),
                                PayloadDocumentation.responseFields(
                                        PayloadDocumentation.fieldWithPath("data.productOption").description("상품옵션정보"),
                                        PayloadDocumentation.fieldWithPath("data.productOption.optionName").description(
                                                "옵션명"),
                                        PayloadDocumentation.fieldWithPath("data.productOption.productName").description(
                                                "상품명"),
                                        PayloadDocumentation.fieldWithPath("data.productOption.productNo").description("상품번호"),
                                        PayloadDocumentation.fieldWithPath("data.productOption.thumbnailUri").description(
                                                "섬네일 이미지 주소"),
                                        PayloadDocumentation.fieldWithPath("data.review").description("리뷰정보"),
                                        PayloadDocumentation.fieldWithPath("data.review.reviewSeq").description("리뷰 시퀀스"),
                                        PayloadDocumentation.fieldWithPath("data.review.productNo").description("상품번호"),
                                        PayloadDocumentation.fieldWithPath("data.review.productName").description("상품명"),
                                        PayloadDocumentation.fieldWithPath("data.review.optionName").description("옵션명"),
                                        PayloadDocumentation.fieldWithPath("data.review.userName").description("유저명(마스킹ID | 실명)"),
                                        PayloadDocumentation.fieldWithPath("data.review.profileImageUri").description("유저 이미지 uri"),
                                        PayloadDocumentation.fieldWithPath("data.review.satisfaction").description("상품 만족도"),
                                        PayloadDocumentation.fieldWithPath("data.review.reviewDate").description("리뷰 작성일"),
                                        PayloadDocumentation.fieldWithPath("data.review.reviewContent").description("리뷰 내용"),
                                        PayloadDocumentation.fieldWithPath("data.review.helpfulCount").description("도움된 회수"),
                                        PayloadDocumentation.fieldWithPath("data.review.reviewImages").description("리뷰에 포함된 이미지 uri들"),
                                        PayloadDocumentation.fieldWithPath("data.review.mId").description("암호화 된 리뷰어 m_id"),
                                        PayloadDocumentation.fieldWithPath("data.review.isWithdraw").description("탈퇴 여부"),
                                        PayloadDocumentation.fieldWithPath("data.review.isAdult").description("성인 상품 여부"),
                                        PayloadDocumentation.fieldWithPath("data.review.isMine").description("자신이 작성한 여부"),
                                        PayloadDocumentation.fieldWithPath("data.review.isBlind").description("블라인드 여부"),
                                        PayloadDocumentation.fieldWithPath("data.review.isHelpful").description("도움이 돼요 눌림 여부"),
                                        PayloadDocumentation.fieldWithPath("data.review.isReported").description("본인 신고 여부"),
                                        PayloadDocumentation.fieldWithPath("data.review.isBanned").description("차단 여부"),
                                        PayloadDocumentation.fieldWithPath("data.review.isWishlist").description("위시 상품 여부"),
                                        PayloadDocumentation.fieldWithPath("data.isExposeReview").description("구매후기 노출 여부"),
                                        PayloadDocumentation.fieldWithPath("data.review.thumbnailUri").description("섬네일 이미지 주소"),
                                        PayloadDocumentation.fieldWithPath("data.review.badge").description("유저가 가진 배지들"),
                                        PayloadDocumentation.fieldWithPath("data.review.linkShareReview.type").description(
                                                "리뷰 공유 타입"),
                                        PayloadDocumentation.fieldWithPath("data.review.linkShareReview.value").description(
                                                "리뷰 공유 URL"),
                                        PayloadDocumentation.fieldWithPath("data.user.profileImageUri").description("유저 이미지 uri"),
                                        PayloadDocumentation.fieldWithPath("data.user.userName").description("유저명(마스킹ID or 닉네임)"),
                                        PayloadDocumentation.fieldWithPath("data.review.isUserReported").description("유저 신고 여부")
                                )
                        )
                )
    }

    @Test
    fun `v3_0 - 구매후기 상세 - 상품 리뷰 비노출 설정시 리뷰 내용 제거`() {
        // given
        val prodNo = 100017825.toBigInteger()
        val tbViewBasicMemberInfo = tbViewBasicMemberInfoRepository.save(DefaultObjectCreator.getTbViewBasicMemberInfo)

        tbUserRepository.save(DefaultObjectCreator.getTbUser.apply {
            mId = tbViewBasicMemberInfo.mId
            this.exposeNameYn = YnFlag.Const.N
        })

        val tbViewOrderShippingInfo = tbViewOrderShippingInfoRepository.save(
                DefaultObjectCreator.getTbViewOrderShippingInfo.copy(
                        prodNo = prodNo
                )
        )

        val tbReview = tbReviewRepository.save(DefaultObjectCreator.getTbReview.apply {
            this.prodNo = prodNo
            orderOptNo = tbViewOrderShippingInfo.orderOptNo
            reviewMId = tbViewBasicMemberInfo.mId
        })

        tbViewBasicProdInfoRepository.save(DefaultObjectCreator.getTbViewBasicProdInfo.apply {
            this.prodNo = tbReview.prodNo
            this.reviewDisp = ReviewExposeFlag.UnExpose
        })

        // then
        mvc.perform(
                RestDocumentationRequestBuilders.get(
                        "/$API_VERSION_3_0/{reviewSeq}/detail",
                        tbReview.reviewSeq
                ).header(WmpHeaderKey.MID, mId)
        )
                .andDo(MockMvcResultHandlers.print())
                .checkData("isExposeReview", false)
                .checkData("review.reviewSeq", tbReview.reviewSeq!!.toInt())
                .checkData("review.reviewContent", "")
                .checkSize("review.reviewImages", 0)
    }

    @Test
    fun `v3_0 - 구매후기 상세 - 카테고리 리뷰 비노출 설정시 리뷰 내용 제거`() {
        // given
        val prodNo = 100017825.toBigInteger()
        val tbViewBasicMemberInfo = tbViewBasicMemberInfoRepository.save(DefaultObjectCreator.getTbViewBasicMemberInfo)

        tbUserRepository.save(DefaultObjectCreator.getTbUser.apply {
            mId = tbViewBasicMemberInfo.mId
            this.exposeNameYn = YnFlag.Const.N
        })

        val tbViewOrderShippingInfo = tbViewOrderShippingInfoRepository.save(
                DefaultObjectCreator.getTbViewOrderShippingInfo.copy(
                        prodNo = prodNo
                )
        )

        val tbReview = tbReviewRepository.save(DefaultObjectCreator.getTbReview.apply {
            this.prodNo = prodNo
            orderOptNo = tbViewOrderShippingInfo.orderOptNo
            reviewMId = tbViewBasicMemberInfo.mId
        })

        tbViewBasicProdInfoRepository.save(DefaultObjectCreator.getTbViewBasicProdInfo.apply {
            this.prodNo = tbReview.prodNo
        })

        tbViewMngRestrictionInfoRepository.save(DefaultObjectCreator.getTbViewMngRestrictionInfo.apply {
            cateCd = 0
            useYn = ReviewExposeFlag.UnExposeLowerCase
        })


        // then
        mvc.perform(
                RestDocumentationRequestBuilders.get(
                        "/$API_VERSION_3_0/{reviewSeq}/detail",
                        tbReview.reviewSeq
                ).header(WmpHeaderKey.MID, mId)
        )
                .andDo(MockMvcResultHandlers.print())
                .checkData("isExposeReview", false)
                .checkData("review.reviewSeq", tbReview.reviewSeq!!.toInt())
                .checkData("review.reviewContent", "")
                .checkSize("review.reviewImages", 0)
    }

    @Test
    fun `v3_0 - 구매후기 상세 - 성인 인증을 하지 않은 사용자는 성인 제한 상품 후기를 조회할 수 없어야 한다`() {
        val prodNo = 100017825.toBigInteger()
        val tbViewBasicMemberInfo = tbViewBasicMemberInfoRepository.save(DefaultObjectCreator.getTbViewBasicMemberInfo)

        tbUserRepository.save(DefaultObjectCreator.getTbUser.apply {
            this.mId = tbViewBasicMemberInfo.mId
            exposeNameYn = YnFlag.Const.N
        })

        val tbViewOrderShippingInfo = tbViewOrderShippingInfoRepository.save(
                DefaultObjectCreator.getTbViewOrderShippingInfo.copy(
                        prodNo = prodNo
                )
        )

        val tbReview = tbReviewRepository.save(DefaultObjectCreator.getTbReview.apply {
            this.prodNo = prodNo
            orderOptNo = tbViewOrderShippingInfo.orderOptNo
            reviewMId = tbViewBasicMemberInfo.mId
        })

        tbViewBasicProdInfoRepository.save(DefaultObjectCreator.getTbViewBasicProdInfo.apply {
            this.prodNo = tbReview.prodNo
            adultLimitYn = YnFlag.Const.Y
        })

        mvc.perform(
                RestDocumentationRequestBuilders.get(
                        "/$API_VERSION_3_0/{reviewSeq}/detail",
                        tbReview.reviewSeq
                )
        )
                .andDo(MockMvcResultHandlers.print())
                .andExpect(MockMvcResultMatchers.status().isBadRequest)

        doThrow(ReviewUnauthorizedAdultException())
                .`when`(validatorUtil)
                .validateAdultOrThrowException(tbViewBasicMemberInfo.mId)

        mvc.perform(
                RestDocumentationRequestBuilders.get(
                        "/$API_VERSION_3_0/{reviewSeq}/detail",
                        tbReview.reviewSeq
                ).header(WmpHeaderKey.MID, tbViewBasicMemberInfo.mId)
        )
                .andDo(MockMvcResultHandlers.print())
                .andExpect(MockMvcResultMatchers.status().isBadRequest)

        doNothing().`when`(validatorUtil).validateAdultOrThrowException(tbViewBasicMemberInfo.mId)

        mvc.perform(
                RestDocumentationRequestBuilders.get(
                        "/$API_VERSION_3_0/{reviewSeq}/detail",
                        tbReview.reviewSeq
                ).header(WmpHeaderKey.MID, tbViewBasicMemberInfo.mId)
        )
                .andDo(MockMvcResultHandlers.print())
                .andExpect(MockMvcResultMatchers.status().isOk)
    }

    @Test
    fun `v3_0 - 구매후기 상세 - 첨부파일의 종류가 vod일 때만 vod 정보를 보여주어야 한다`() {
        // given
        val prodNo = 100017825.toBigInteger()
        val tbViewBasicMemberInfo = tbViewBasicMemberInfoRepository.save(DefaultObjectCreator.getTbViewBasicMemberInfo)

        tbUserRepository.save(DefaultObjectCreator.getTbUser.apply {
            mId = tbViewBasicMemberInfo.mId
            this.exposeNameYn = YnFlag.Const.N
        })

        val tbViewOrderShippingInfo = tbViewOrderShippingInfoRepository.save(
                DefaultObjectCreator.getTbViewOrderShippingInfo.copy(
                        prodNo = prodNo
                )
        )

        val tbReview = tbReviewRepository.save(DefaultObjectCreator.getTbReview.apply {
            this.prodNo = prodNo
            orderOptNo = tbViewOrderShippingInfo.orderOptNo
            reviewMId = tbViewBasicMemberInfo.mId
        })

        tbReviewAttachFileRepository.save(DefaultObjectCreator.getTbReviewAttachFile.apply {
            this.reviewSeq = tbReview.reviewSeq!!
        })

        val attachVod = tbReviewAttachFileRepository.save(DefaultObjectCreator.getTbReviewAttachFile.apply {
            this.reviewSeq = tbReview.reviewSeq!!
            attachUrl = "https://internal.example.com/00/aos_sample.mp4"
            attachType = AttachType.VOD.name
            vodDuration = 10
        })

        tbViewBasicProdInfoRepository.save(DefaultObjectCreator.getTbViewBasicProdInfo.apply {
            this.prodNo = tbReview.prodNo
        })

        // then
        mvc.perform(
                RestDocumentationRequestBuilders.get(
                        "/$API_VERSION_3_0/{reviewSeq}/detail",
                        tbReview.reviewSeq
                ).header(WmpHeaderKey.MID, mId)
        )
                .andDo(MockMvcResultHandlers.print())
                .checkData("review.reviewSeq", tbReview.reviewSeq!!.toInt())
                .checkSize("review.reviewImages", 2)
                .checkData("review.reviewImages[0].attachType", AttachType.IMG.name)
                .doesNotExist("review.reviewImages[0].vod")
                .checkData("review.reviewImages[1].attachType", AttachType.VOD.name)
                .checkData("review.reviewImages[1].vod.uri", attachVod.attachUrl)
                .checkData("review.reviewImages[1].vod.duration", "00:10")
    }
}