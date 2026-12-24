package com.wemakeprice.review.api.app.v3

import com.fasterxml.jackson.databind.ObjectMapper
import com.nhaarman.mockitokotlin2.whenever
import com.wemakeprice.green.web.client.header.WmpHeaderKey
import com.wemakeprice.review.DefaultObjectCreator
import com.wemakeprice.review.DefaultObjectCreator.getTbReviewReport
import com.wemakeprice.review.abstracts.ReviewControllerTestAbstract
import com.wemakeprice.review.abstracts.checkData
import com.wemakeprice.review.abstracts.checkSize
import com.wemakeprice.review.api.ranking.RankingService
import com.wemakeprice.review.api.review.ReviewControllerTest
import com.wemakeprice.review.api.review.dto.ReviewRequest
import com.wemakeprice.review.common.constants.API_VERSION_3_0
import com.wemakeprice.review.common.constants.EmptyProduct
import com.wemakeprice.review.common.constants.ReviewExposeFlag
import com.wemakeprice.review.dao.wmp_review.repository.*
import com.wemakeprice.review.enums.YnFlag
import com.wemakeprice.review.lib.toDate
import com.wemakeprice.review.lib.toLocalDate
import org.junit.Before
import org.junit.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.mock.mockito.SpyBean
import org.springframework.http.MediaType
import org.springframework.restdocs.headers.HeaderDocumentation
import org.springframework.restdocs.mockmvc.MockMvcRestDocumentation
import org.springframework.restdocs.mockmvc.RestDocumentationRequestBuilders
import org.springframework.restdocs.payload.PayloadDocumentation
import org.springframework.restdocs.request.RequestDocumentation
import org.springframework.test.web.servlet.result.MockMvcResultHandlers
import org.springframework.test.web.servlet.result.MockMvcResultMatchers
import java.math.BigInteger
import java.time.LocalDateTime

class AppReviewSnsControllerTest : ReviewControllerTestAbstract() {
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
    private lateinit var tbUserRankingRepository: TbUserRankingRepository

    @Autowired
    private lateinit var tbUserRankingDailyRepository: TbUserRankingDailyRepository

    @Autowired
    private lateinit var tbViewMngRestrictionInfoRepository: TbViewMngRestrictionInfoRepository

    @Autowired
    private lateinit var tbUserBanRepository: TbUserBanRepository

    @Autowired
    private lateinit var tbReviewReportRepository: TbReviewReportRepository

    @Autowired
    private lateinit var objectMapper: ObjectMapper

    @SpyBean
    @Autowired
    private lateinit var rankingService: RankingService

    fun cleanUp() {
        tbUserRepository.deleteAllInBatch()
        tbReviewRepository.deleteAllInBatch()
        tbReviewAttachFileRepository.deleteAllInBatch()
        tbViewBasicProdInfoRepository.deleteAllInBatch()
        tbViewBasicMemberInfoRepository.deleteAllInBatch()
        tbViewOrderShippingInfoRepository.deleteAllInBatch()
        tbUserRankingRepository.deleteAllInBatch()
        tbUserRankingDailyRepository.deleteAllInBatch()
        tbViewMngRestrictionInfoRepository.deleteAllInBatch()
        tbUserBanRepository.deleteAllInBatch()
    }

    @Before
    fun dataSetUp() {
        cleanUp()
    }

    private val prefix = "/app"

    private val mId = 14988815L

    fun setReviewData(): BigInteger {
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
            })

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
        mvc.perform(RestDocumentationRequestBuilders.get("$prefix/$API_VERSION_3_0/{reviewSeq}/modify/info",
                                                         reviewSeq)
                            .header(WmpHeaderKey.MID, mId))
                .andExpect(MockMvcResultMatchers.status().isOk)
                .andDo(MockMvcResultHandlers.print())
                .andDo(MockMvcRestDocumentation.document(
                        "app-review-modify-info-$API_VERSION_3_0",
                        HeaderDocumentation.requestHeaders(
                                HeaderDocumentation.headerWithName(WmpHeaderKey.MID).description("MID")
                        ),
                        RequestDocumentation.pathParameters(
                                RequestDocumentation.parameterWithName("reviewSeq").description("리뷰 시퀀스")
                        ),
                        PayloadDocumentation.responseFields(
                                PayloadDocumentation.fieldWithPath("data.contentDefaultMessage").description("내용 기본 메세지 (앱에서만 쓰임)"),
                                PayloadDocumentation.fieldWithPath("data.contentTitleMessage").description("내용 제목 (앱에서만 쓰임)"),
                                PayloadDocumentation.fieldWithPath("data.satisfactionMessage").description("상품만족도 메세지 (앱에서만 쓰임)"),
                                PayloadDocumentation.fieldWithPath("data.satisfactionScore").description("상품만족도 별점 메세지 (앱에서만 쓰임)"),
                                PayloadDocumentation.fieldWithPath("data.satisfactionScore[].content").description(""),
                                PayloadDocumentation.fieldWithPath("data.satisfactionScore[].text").description(""),
                                PayloadDocumentation.fieldWithPath("data.warning").description("작성시 유의사항 (앱에서만 쓰임)"),
                                PayloadDocumentation.fieldWithPath("data.warning.content").description(""),
                                PayloadDocumentation.fieldWithPath("data.warning.text").description(""),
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
    fun `v3_0 - modify - 구매후기 수정`() {
        // given
        val reviewSeq = setReviewData()

        // then
        mvc.perform(RestDocumentationRequestBuilders.put("$prefix/$API_VERSION_3_0/{reviewSeq}/modify", reviewSeq)
                            .header(WmpHeaderKey.MID, mId)
                            .content(objectMapper.writeValueAsString(ReviewRequest(
                                    satisfaction = 5,
                                    content = "1379 content",
                                    imageAttachSeqList = listOf()
                            )))
                            .contentType(MediaType.APPLICATION_JSON))
                .andDo(MockMvcResultHandlers.print())
                .andExpect(MockMvcResultMatchers.status().isOk)
                .checkData("isSuccess", true)
                .andDo(MockMvcRestDocumentation.document(
                        "app-review-modify-$API_VERSION_3_0",
                        HeaderDocumentation.requestHeaders(
                                HeaderDocumentation.headerWithName(WmpHeaderKey.MID).description("MID")
                        ),
                        RequestDocumentation.pathParameters(
                                RequestDocumentation.parameterWithName("reviewSeq").description("리뷰 시퀀스")
                        ),
                        ReviewControllerTest.reviewModifyRequestDocument(API_VERSION_3_0),
                        PayloadDocumentation.responseFields(
                                PayloadDocumentation.fieldWithPath("data.isSuccess").description("성공 여부")
                        )
                ))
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
                        "$prefix/$API_VERSION_3_0/{reviewSeq}/detail",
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
                .checkData("review.isBlind", false)
                .checkData("user.profileImageUri", "https://internal.example.com/profile/test.jpg")
                .checkData("user.userName", "테스터")
                .checkData("reviewReportType[0].key", "ABUSE")
                .checkData("reviewReportType[0].value", "욕설 또는 비방")
                .checkData("reviewReportType[1].key", "ADVERTISE")
                .checkData("reviewReportType[1].value", "부적절한 홍보, 광고")
                .checkData("reviewReportType[2].key", "SEXUAL")
                .checkData("reviewReportType[2].value", "음란성 및 청소년에게 부적합한 내용")
                .checkData("reviewReportType[3].key", "COPYRIGHT")
                .checkData("reviewReportType[3].value", "저작권 침해 및 기타 사유")
                .andDo(
                        MockMvcRestDocumentation.document(
                                "app-review-detail-$API_VERSION_3_0",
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
                                        PayloadDocumentation.fieldWithPath("data.review.badge").description("유저가 가진 배지들"),
                                        PayloadDocumentation.fieldWithPath("data.review.thumbnailUri").description(
                                                "섬네일 이미지 주소"),
                                        PayloadDocumentation.fieldWithPath("data.review.linkShareReview.type").description(
                                                "리뷰 공유 타입"),
                                        PayloadDocumentation.fieldWithPath("data.review.linkShareReview.value").description(
                                                "리뷰 공유 URL"),
                                        PayloadDocumentation.fieldWithPath("data.review.isUserReported").description("유저 신고 여부"),
                                        PayloadDocumentation.fieldWithPath("data.isExposeReview").description("구매후기 노출 여부"),
                                        PayloadDocumentation.fieldWithPath("data.helpfulMessage").description("도움됨 메세지"),
                                        PayloadDocumentation.fieldWithPath("data.badgeViewInfo").description("배지 마우스 오버 중 보일 메세지들"),
                                        PayloadDocumentation.fieldWithPath("data.badgeViewInfo.userRankingBadge").description(
                                                ""),
                                        PayloadDocumentation.fieldWithPath("data.user.profileImageUri").description("유저 이미지 uri"),
                                        PayloadDocumentation.fieldWithPath("data.user.userName").description("유저명(마스킹ID or 닉네임)"),
                                        PayloadDocumentation.fieldWithPath("data.reviewReportType[]").description("신고사유"),
                                        PayloadDocumentation.fieldWithPath("data.reviewReportType[].key").description("신고사유 key"),
                                        PayloadDocumentation.fieldWithPath("data.reviewReportType[].value").description(
                                                "신고사유 value")
                                )
                        )
                )
    }

    @Test
    fun `v3_0 - 구매후기 상세, 사용자가 차단한 리뷰어의 리뷰는 내용이 비노출되어야 한다`() {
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

        tbUserBanRepository.save(DefaultObjectCreator.getTbUserBan.apply {
            bannedMId = tbViewBasicMemberInfo.mId
            banMId = mId
        })

        // then
        mvc.perform(
                RestDocumentationRequestBuilders.get(
                        "$prefix/$API_VERSION_3_0/{reviewSeq}/detail",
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
                .checkData("review.reviewContent", "내가 차단한 유저입니다.")
                .checkData("review.helpfulCount", 1)
                .checkSize("review.reviewImages", 0)
                .checkData("review.isAdult", false)
                .checkData("review.isMine", false)
                .checkData("review.mId", "NzM3NDI1NDg=")
                .checkData("review.isWithdraw", false)
                .checkData("review.isHelpful", false)
                .checkData("review.isReported", false)
                .checkData("review.isBlind", false)
                .checkData("review.isBanned", true)
                .checkData("user.profileImageUri", "https://internal.example.com/profile/test.jpg")
                .checkData("user.userName", "테스터")
                .checkData("reviewReportType[0].key", "ABUSE")
                .checkData("reviewReportType[0].value", "욕설 또는 비방")
                .checkData("reviewReportType[1].key", "ADVERTISE")
                .checkData("reviewReportType[1].value", "부적절한 홍보, 광고")
                .checkData("reviewReportType[2].key", "SEXUAL")
                .checkData("reviewReportType[2].value", "음란성 및 청소년에게 부적합한 내용")
                .checkData("reviewReportType[3].key", "COPYRIGHT")
                .checkData("reviewReportType[3].value", "저작권 침해 및 기타 사유")
    }

    @Test
    fun `v3_0 - 구매후기 상세, 사용자가 신고한 리뷰어의 리뷰는 내용이 비노출되어야 한다`() {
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

        tbReviewReportRepository.save(getTbReviewReport.apply {
            reviewSeq = tbReview.reviewSeq!!
            reportMId = mId
        })

        // then
        mvc.perform(
                RestDocumentationRequestBuilders.get(
                        "$prefix/$API_VERSION_3_0/{reviewSeq}/detail",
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
                .checkData("review.reviewContent", "내가 신고한 리뷰입니다.")
                .checkData("review.helpfulCount", 1)
                .checkSize("review.reviewImages", 0)
                .checkData("review.isAdult", false)
                .checkData("review.isMine", false)
                .checkData("review.mId", "NzM3NDI1NDg=")
                .checkData("review.isWithdraw", false)
                .checkData("review.isHelpful", false)
                .checkData("review.isReported", true)
                .checkData("review.isBlind", false)
                .checkData("review.isBanned", false)
                .checkData("user.profileImageUri", "https://internal.example.com/profile/test.jpg")
                .checkData("user.userName", "테스터")
                .checkData("reviewReportType[0].key", "ABUSE")
                .checkData("reviewReportType[0].value", "욕설 또는 비방")
                .checkData("reviewReportType[1].key", "ADVERTISE")
                .checkData("reviewReportType[1].value", "부적절한 홍보, 광고")
                .checkData("reviewReportType[2].key", "SEXUAL")
                .checkData("reviewReportType[2].value", "음란성 및 청소년에게 부적합한 내용")
                .checkData("reviewReportType[3].key", "COPYRIGHT")
                .checkData("reviewReportType[3].value", "저작권 침해 및 기타 사유")
    }

    @Test
    fun `v3_0 - 구매후기 상세, 사용자가 차단하고 신고한 리뷰어의 리뷰 내용은 차단 관련 문구가 노출되어야 한다`() {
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

        tbReviewReportRepository.save(getTbReviewReport.apply {
            reviewSeq = tbReview.reviewSeq!!
            reportMId = mId
        })

        tbUserBanRepository.save(DefaultObjectCreator.getTbUserBan.apply {
            bannedMId = tbViewBasicMemberInfo.mId
            banMId = mId
        })

        // then
        mvc.perform(
                RestDocumentationRequestBuilders.get(
                        "$prefix/$API_VERSION_3_0/{reviewSeq}/detail",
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
                .checkData("review.reviewContent", "내가 차단한 유저입니다.")
                .checkData("review.helpfulCount", 1)
                .checkSize("review.reviewImages", 0)
                .checkData("review.isAdult", false)
                .checkData("review.isMine", false)
                .checkData("review.mId", "NzM3NDI1NDg=")
                .checkData("review.isWithdraw", false)
                .checkData("review.isHelpful", false)
                .checkData("review.isReported", true)
                .checkData("review.isBlind", false)
                .checkData("review.isBanned", true)
                .checkData("user.profileImageUri", "https://internal.example.com/profile/test.jpg")
                .checkData("user.userName", "테스터")
                .checkData("reviewReportType[0].key", "ABUSE")
                .checkData("reviewReportType[0].value", "욕설 또는 비방")
                .checkData("reviewReportType[1].key", "ADVERTISE")
                .checkData("reviewReportType[1].value", "부적절한 홍보, 광고")
                .checkData("reviewReportType[2].key", "SEXUAL")
                .checkData("reviewReportType[2].value", "음란성 및 청소년에게 부적합한 내용")
                .checkData("reviewReportType[3].key", "COPYRIGHT")
                .checkData("reviewReportType[3].value", "저작권 침해 및 기타 사유")
    }

    @Test
    fun `v3_0 - 구매후기 상세, 상품이 연결되지 않는 게시물의 경우 해당 문구를 보여주어야 한다`() {
        // given
        val emptyValue = BigInteger.valueOf(0)
        val tbViewBasicMemberInfo = tbViewBasicMemberInfoRepository.save(DefaultObjectCreator.getTbViewBasicMemberInfo)

        tbUserRepository.save(DefaultObjectCreator.getTbUser.apply {
            mId = tbViewBasicMemberInfo.mId
            this.exposeNameYn = YnFlag.Const.N
        })

        val tbReview = tbReviewRepository.save(DefaultObjectCreator.getTbReview.apply {
            this.prodNo = emptyValue
            orderOptNo = emptyValue
            reviewMId = tbViewBasicMemberInfo.mId
        })

        // then
        mvc.perform(
                RestDocumentationRequestBuilders.get(
                        "$prefix/$API_VERSION_3_0/{reviewSeq}/detail",
                        tbReview.reviewSeq
                ).header(WmpHeaderKey.MID, mId)
        )
                .andDo(MockMvcResultHandlers.print())
                .checkData("isExposeReview", true)
                .checkData("productOption.productNo", emptyValue.toInt())
                .checkData("productOption.productName", EmptyProduct.PRODUCT_NAME)
                .checkData("productOption.optionName", EmptyProduct.OPTION_NAME)
                .checkData("productOption.thumbnailUri", EmptyProduct.THUMBNAIL_URI)
                .checkData("review.productNo", emptyValue.toInt())
                .checkData("review.productName", EmptyProduct.PRODUCT_NAME)
                .checkData("review.optionName", EmptyProduct.OPTION_NAME)
                .checkData("review.thumbnailUri", EmptyProduct.THUMBNAIL_URI)
    }

    @Test
    fun `v3_0 - 구매후기 신고 해제, 구매후기를 신고 해제하면 해당 구매후기를 재조회해야 한다`() {
        // given
        val prodNo = 100017825.toBigInteger()
        val targetRankingDate = LocalDateTime.now().toDate()
        val tbViewBasicMemberInfo = tbViewBasicMemberInfoRepository.save(DefaultObjectCreator.getTbViewBasicMemberInfo)

        tbViewBasicMemberInfoRepository.save(DefaultObjectCreator.getTbViewBasicMemberInfo.apply {
            this.mId = 14988815L
        })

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

        tbReviewReportRepository.save(getTbReviewReport.apply {
            reviewSeq = tbReview.reviewSeq!!
            reportMId = mId
        })

        tbUserRankingDailyRepository.save(DefaultObjectCreator.getTbUserRankingDaily.copy(
                mId = 73742548,
                ranking = 1,
                rankingDate = targetRankingDate
        ))

        whenever(
                rankingService.determineRankingDate()
        ).then {
            targetRankingDate.toLocalDate()
        }

        whenever(
                rankingService.mayNeedInvalidate(targetRankingDate.toLocalDate())
        ).then {
            false
        }

        // then
        mvc.perform(
                RestDocumentationRequestBuilders.put(
                        "$prefix/$API_VERSION_3_0/{reviewSeq}/report/cancel",
                        tbReview.reviewSeq
                ).header(WmpHeaderKey.MID, mId)
        )
                .andDo(MockMvcResultHandlers.print())
                .checkData("isSuccess", true)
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
                .checkData("review.isBanned", false)
                .checkData("review.badge.userRanking",
                           "https://internal.example.com/images/resources_v2/mobile/app/review/reviewer_top_1.png")
    }

    @Test
    fun `v3_0 - 구매후기 신고 해제, 노출제한된 구매후기를 신고 해제해도 정상적으로 처리되어야 한다`() {
        // given
        val prodNo = 100017825.toBigInteger()
        val targetRankingDate = LocalDateTime.now().toDate()
        val tbViewBasicMemberInfo = tbViewBasicMemberInfoRepository.save(DefaultObjectCreator.getTbViewBasicMemberInfo)

        tbViewBasicMemberInfoRepository.save(DefaultObjectCreator.getTbViewBasicMemberInfo.apply {
            this.mId = 14988815L
        })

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
            reviewDisp = ReviewExposeFlag.UnExpose
        })

        tbReviewReportRepository.save(getTbReviewReport.apply {
            reviewSeq = tbReview.reviewSeq!!
            reportMId = mId
        })

        tbUserRankingDailyRepository.save(DefaultObjectCreator.getTbUserRankingDaily.copy(
                mId = 73742548,
                ranking = 1,
                rankingDate = targetRankingDate
        ))

        whenever(
                rankingService.determineRankingDate()
        ).then {
            targetRankingDate.toLocalDate()
        }

        whenever(
                rankingService.mayNeedInvalidate(targetRankingDate.toLocalDate())
        ).then {
            false
        }

        // then
        mvc.perform(
                RestDocumentationRequestBuilders.put(
                        "$prefix/$API_VERSION_3_0/{reviewSeq}/report/cancel",
                        tbReview.reviewSeq
                ).header(WmpHeaderKey.MID, mId)
        )
                .andDo(MockMvcResultHandlers.print())
                .checkData("isSuccess", true)
                .checkData("review.reviewSeq", tbReview.reviewSeq!!.toInt())
                .checkData("review.productName", "양말")
                .checkData("review.optionName", "양말 15")
                .checkData("review.userName", "테스터")
                .checkData("review.profileImageUri", "https://internal.example.com/profile/test.jpg")
                .checkData("review.satisfaction", 3)
                .checkData("review.reviewDate", "2019.11.19")
                .checkData("review.reviewContent", "")
                .checkData("review.helpfulCount", 1)
                .checkSize("review.reviewImages", 0)
                .checkData("review.isAdult", false)
                .checkData("review.isMine", false)
                .checkData("review.mId", "NzM3NDI1NDg=")
                .checkData("review.isWithdraw", false)
                .checkData("review.isHelpful", false)
                .checkData("review.isReported", false)
                .checkData("review.isBlind", false)
                .checkData("review.isBanned", false)
                .checkData("review.badge.userRanking",
                           "https://internal.example.com/images/resources_v2/mobile/app/review/reviewer_top_1.png")
    }
}