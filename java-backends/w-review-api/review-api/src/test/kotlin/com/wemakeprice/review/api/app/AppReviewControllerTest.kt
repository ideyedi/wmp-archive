package com.wemakeprice.review.api.app

import com.fasterxml.jackson.databind.ObjectMapper
import com.wemakeprice.green.web.client.header.WmpHeaderKey
import com.wemakeprice.review.DefaultObjectCreator
import com.wemakeprice.review.DefaultObjectCreator.getTbReview
import com.wemakeprice.review.DefaultObjectCreator.getTbReviewAttachFile
import com.wemakeprice.review.DefaultObjectCreator.getTbReviewSurveyAnswer
import com.wemakeprice.review.DefaultObjectCreator.getTbSurveyQuestion
import com.wemakeprice.review.DefaultObjectCreator.getTbSurveyQuestionAttrSubjective
import com.wemakeprice.review.DefaultObjectCreator.getTbSurveyQuestionCategoryMapping
import com.wemakeprice.review.DefaultObjectCreator.getTbViewCategoryDivide
import com.wemakeprice.review.`object`.ReviewDetailTestUtil
import com.wemakeprice.review.abstracts.*
import com.wemakeprice.review.api.review.ReviewControllerTest.Companion.reviewModifyInfoResponseDocument
import com.wemakeprice.review.api.review.ReviewControllerTest.Companion.reviewModifyRequestDocument
import com.wemakeprice.review.api.review.dto.SortedReviewImage
import com.wemakeprice.review.api.survey.answer.dto.SurveyAnswerData
import com.wemakeprice.review.api.survey.answer.dto.SurveyAnswerDataForSave
import com.wemakeprice.review.common.constants.API_VERSION_2_0
import com.wemakeprice.review.common.constants.API_VERSION_2_1
import com.wemakeprice.review.core.ResponseCode
import com.wemakeprice.review.dao.wmp_review.repository.*
import com.wemakeprice.review.enums.ExperienceGroupType
import com.wemakeprice.review.enums.SurveyInputType
import com.wemakeprice.review.enums.SurveyType
import com.wemakeprice.review.enums.YnFlag
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.http.HttpHeaders
import org.springframework.http.MediaType
import org.springframework.restdocs.headers.HeaderDocumentation.headerWithName
import org.springframework.restdocs.headers.HeaderDocumentation.requestHeaders
import org.springframework.restdocs.mockmvc.MockMvcRestDocumentation.document
import org.springframework.restdocs.mockmvc.RestDocumentationRequestBuilders
import org.springframework.restdocs.payload.PayloadDocumentation.fieldWithPath
import org.springframework.restdocs.payload.PayloadDocumentation.responseFields
import org.springframework.restdocs.request.RequestDocumentation.parameterWithName
import org.springframework.restdocs.request.RequestDocumentation.pathParameters
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders
import org.springframework.test.web.servlet.result.MockMvcResultHandlers
import java.math.BigInteger
import org.springframework.test.web.servlet.result.MockMvcResultMatchers as matchers

class AppReviewControllerTest : ReviewControllerTestAbstract() {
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
    private lateinit var tbReviewSurveyAnswerRepository: TbReviewSurveyAnswerRepository

    @Autowired
    private lateinit var tbSurveyQuestionRepository: TbSurveyQuestionRepository

    @Autowired
    private lateinit var tbSurveyQuestionCategoryMappingRepository: TbSurveyQuestionCategoryMappingRepository

    @Autowired
    private lateinit var tbViewCategoryDivideRepository: TbViewCategoryDivideRepository

    @Autowired
    private lateinit var tbViewCategorySmallRepository: TbViewCategorySmallRepository

    @Autowired
    private lateinit var tbViewCategoryMiddleRepository: TbViewCategoryMiddleRepository

    @Autowired
    private lateinit var tbViewCategoryLargeRepository: TbViewCategoryLargeRepository

    @Autowired
    private lateinit var tbSurveyQuestionAttrObjectiveRepository: TbSurveyQuestionAttrObjectiveRepository

    @Autowired
    private lateinit var tbSurveyQuestionAttrSubjectiveRepository: TbSurveyQuestionAttrSubjectiveRepository

    @Autowired
    private lateinit var tbReviewSurveyRatingSummaryByProdRepository: TbReviewSurveyRatingSummaryByProdRepository

    @Autowired
    private lateinit var tbReviewSurveyObjectiveSummaryByProdRepository: TbReviewSurveyObjectiveSummaryByProdRepository

    @Autowired
    private lateinit var tbUserRankingDailyRepository: TbUserRankingDailyRepository

    @Autowired
    private lateinit var objectMapper: ObjectMapper

    @Autowired
    private lateinit var reviewDetailTestUtil: ReviewDetailTestUtil

    fun cleanUp() {
        tbUserRepository.deleteAllInBatch()
        tbReviewRepository.deleteAllInBatch()
        tbReviewAttachFileRepository.deleteAllInBatch()
        tbViewBasicProdInfoRepository.deleteAllInBatch()
        tbViewBasicMemberInfoRepository.deleteAllInBatch()
        tbViewOrderShippingInfoRepository.deleteAllInBatch()
        tbReviewSurveyAnswerRepository.deleteAllInBatch()
        tbSurveyQuestionRepository.deleteAllInBatch()
        tbSurveyQuestionCategoryMappingRepository.deleteAllInBatch()
        tbViewCategoryDivideRepository.deleteAllInBatch()
        tbViewCategorySmallRepository.deleteAllInBatch()
        tbViewCategoryMiddleRepository.deleteAllInBatch()
        tbViewCategoryLargeRepository.deleteAllInBatch()
        tbSurveyQuestionAttrObjectiveRepository.deleteAllInBatch()
        tbSurveyQuestionAttrSubjectiveRepository.deleteAllInBatch()
        tbReviewSurveyRatingSummaryByProdRepository.deleteAllInBatch()
        tbReviewSurveyObjectiveSummaryByProdRepository.deleteAllInBatch()
        tbUserRankingDailyRepository.deleteAllInBatch()
    }

    @Before
    fun dataSetUp() {
        cleanUp()
    }

    @After
    fun tearDown() {
        cleanUp()
    }

    private val prefix = "/app"

    private val mId = 14988815L

    private val getHeaders
        get() = HttpHeaders().apply {
            set(WmpHeaderKey.MID, "73742548")
        }

    @Test
    fun `v2_0 - 구매후기 상세`() {
        val prodNo = 100017825.toBigInteger()
        val setupResult = reviewDetailTestUtil.setupReviewDetailData(prodNo = prodNo, exposeNameYn = YnFlag.Const.Y)

        mvc.perform(RestDocumentationRequestBuilders.get("$prefix/{reviewSeq}/detail", setupResult.tbReview.reviewSeq)
                            .header(WmpHeaderKey.MID, mId))
                .andDo(MockMvcResultHandlers.print())
                .checkData("isExposeReview", true)
                .checkData("productOption.productNo", 100017825)
                .checkData("productOption.productName", "[TEST]출고일미정 상품4")
                .checkData("productOption.optionName", "옵션명은 이것")
                .checkData("review.reviewSeq", setupResult.tbReview.reviewSeq!!.toInt())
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
                .checkData("review.isUnhelpful", false)
                .checkData("review.isHelpful", false)
                .checkData("review.isReported", false)
                .checkData("review.isBlind", false)
                .doesNotExist("review.badge.hasRealName")

        tbReviewRepository.save(setupResult.tbReview.apply {
            experienceGroupYn = YnFlag.Const.Y
            experienceGroupType = ExperienceGroupType.Constants.BRANDNEW_ITEM
        })

        mvc.perform(RestDocumentationRequestBuilders.get("$prefix/{reviewSeq}/detail", setupResult.tbReview.reviewSeq)
                            .header(WmpHeaderKey.MID, mId))
                .andDo(MockMvcResultHandlers.print())
                .andExpect(matchers.status().isOk)
                .checkData("isExposeReview", true)
                .checkData("helpfulMessage", "명에게 도움이 되었습니다.")
                .checkSize("badgeViewInfo.experienceGroupBadge", 5)
                .checkData("badgeViewInfo.experienceGroupBadge[0].uri",
                           "http://internal.example.com/images/resources_v2/mobile/app/experience_guide_app_1.png")
                .checkData("badgeViewInfo.experienceGroupBadge[0].width", 576)
                .checkData("badgeViewInfo.experienceGroupBadge[0].height", 340)
                .checkData("badgeViewInfo.experienceGroupBadge[1].uri",
                           "http://internal.example.com/images/resources_v2/mobile/app/experience_guide_app_2.png")
                .checkData("badgeViewInfo.experienceGroupBadge[1].width", 576)
                .checkData("badgeViewInfo.experienceGroupBadge[1].height", 330)
                .checkData("badgeViewInfo.experienceGroupBadge[2].uri",
                           "http://internal.example.com/images/resources_v2/mobile/app/experience_guide_app_3.png")
                .checkData("badgeViewInfo.experienceGroupBadge[2].width", 576)
                .checkData("badgeViewInfo.experienceGroupBadge[2].height", 400)
                .checkData("badgeViewInfo.experienceGroupBadge[3].uri",
                           "http://internal.example.com/images/resources_v2/mobile/app/experience_guide_app_4.png")
                .checkData("badgeViewInfo.experienceGroupBadge[3].width", 576)
                .checkData("badgeViewInfo.experienceGroupBadge[3].height", 320)
                .checkData("badgeViewInfo.experienceGroupBadge[4].uri",
                           "http://internal.example.com/images/resources_v2/mobile/app/experience_guide_app_5.png")
                .checkData("badgeViewInfo.experienceGroupBadge[4].width", 576)
                .checkData("badgeViewInfo.experienceGroupBadge[4].height", 355)
                .checkData("badgeViewInfo.brandnewItemExperienceGroupBadge[0].uri",
                           "http://internal.example.com/images/resources_v2/mobile/app/new_prd_guide_app_1.png")
                .checkData("badgeViewInfo.brandnewItemExperienceGroupBadge[0].width", 620)
                .checkData("badgeViewInfo.brandnewItemExperienceGroupBadge[0].height", 245)
                .checkData("badgeViewInfo.brandnewItemExperienceGroupBadge[1].uri",
                           "http://internal.example.com/images/resources_v2/mobile/app/new_prd_guide_app_2.png")
                .checkData("badgeViewInfo.brandnewItemExperienceGroupBadge[1].width", 620)
                .checkData("badgeViewInfo.brandnewItemExperienceGroupBadge[1].height", 460)
                .checkData("badgeViewInfo.brandnewItemExperienceGroupBadge[2].uri",
                           "http://internal.example.com/images/resources_v2/mobile/app/new_prd_guide_app_3.png")
                .checkData("badgeViewInfo.brandnewItemExperienceGroupBadge[2].width", 620)
                .checkData("badgeViewInfo.brandnewItemExperienceGroupBadge[2].height", 270)
                .checkData("badgeViewInfo.brandnewItemExperienceGroupBadge[3].uri",
                           "http://internal.example.com/images/resources_v2/mobile/app/new_prd_guide_app_4.png")
                .checkData("badgeViewInfo.brandnewItemExperienceGroupBadge[3].width", 620)
                .checkData("badgeViewInfo.brandnewItemExperienceGroupBadge[3].height", 365)
                .checkData("badgeViewInfo.brandnewItemExperienceGroupBadge[4].uri",
                           "http://internal.example.com/images/resources_v2/mobile/app/new_prd_guide_app_5.png")
                .checkData("badgeViewInfo.brandnewItemExperienceGroupBadge[4].width", 620)
                .checkData("badgeViewInfo.brandnewItemExperienceGroupBadge[4].height", 345)
                .checkData("badgeViewInfo.brandnewItemExperienceGroupBadge[5].uri",
                           "http://internal.example.com/images/resources_v2/mobile/app/new_prd_guide1_app_6.png")
                .checkData("badgeViewInfo.brandnewItemExperienceGroupBadge[5].width", 620)
                .checkData("badgeViewInfo.brandnewItemExperienceGroupBadge[5].height", 522)
                .checkData("badgeViewInfo.realNameBadge",
                           "<strong>TOP 리뷰어</strong> : 정보성과 신뢰도가 높은 후기들을 작성한 고객들을 대상으로 활동량에 따라 TOP 리뷰어 뱃지가 부여되며 랭킹은 주기적으로 업데이트됩니다.<br/><br/><strong>실명 리뷰어</strong> : 마이페이지 구매후기의 설정 메뉴에서 실명 공개 동의를 한 리뷰어에 한해 뱃지가 부여됩니다. 실명을 사용하면 작성한 후기의 신뢰도를 높일 수 있습니다.")
                .checkData("badgeViewInfo.userRankingBadge",
                           "<strong>TOP 리뷰어</strong> : 정보성과 신뢰도가 높은 후기들을 작성한 고객들을 대상으로 활동량에 따라 TOP 리뷰어 뱃지가 부여되며 랭킹은 주기적으로 업데이트됩니다.<br/><br/><strong>실명 리뷰어</strong> : 마이페이지 구매후기의 설정 메뉴에서 실명 공개 동의를 한 리뷰어에 한해 뱃지가 부여됩니다. 실명을 사용하면 작성한 후기의 신뢰도를 높일 수 있습니다.")
                .checkData("productOption.productNo", 100017825)
                .checkData("productOption.productName", "[TEST]출고일미정 상품4")
                .checkData("productOption.optionName", "옵션명은 이것")
                .checkData("review.reviewSeq", setupResult.tbReview.reviewSeq!!.toInt())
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
                .checkData("review.isUnhelpful", false)
                .checkData("review.isHelpful", false)
                .checkData("review.isReported", false)
                .checkData("review.isBlind", false)
                .checkData("review.badge.userRanking",
                           "http://internal.example.com/images/resources_v2/mobile/app/review/reviewer_type2_top500.png")
                .doesNotExist("review.badge.hasRealName")
                .doesNotExist("review.badge.hasExperienceGroup")
                .doesNotExist("review.badge.hasBrandnewItemExperienceGroup")
                .andDo(
                        document(
                                "app-review-detail-$API_VERSION_2_0",
                                requestHeaders(
                                        headerWithName(WmpHeaderKey.MID).description("MID")
                                ),
                                pathParameters(
                                        parameterWithName("reviewSeq").description("리뷰 시퀀스")
                                ),
                                reviewDetailTestUtil.reviewDetailResponseDocument(version = API_VERSION_2_0,
                                                                                  isApp = true)
                        )
                )
    }

    @Test
    fun `v2_1 - 구매후기 상세`() {
        val prodNo = 100017825.toBigInteger()
        val setupResult = reviewDetailTestUtil.setupReviewDetailData(prodNo = prodNo, exposeNameYn = YnFlag.Const.Y)

        mvc.perform(
                RestDocumentationRequestBuilders.get(
                        "$prefix/${API_VERSION_2_1}/{reviewSeq}/detail", setupResult.tbReview.reviewSeq
                ).header(WmpHeaderKey.MID, mId)
        )
                .andDo(MockMvcResultHandlers.print())
                .checkData("isExposeReview", true)
                .checkData("productOption.productNo", 100017825)
                .checkData("productOption.productName", "[TEST]출고일미정 상품4")
                .checkData("productOption.optionName", "옵션명은 이것")
                .checkData("review.reviewSeq", setupResult.tbReview.reviewSeq!!.toInt())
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
                .checkData("review.isUnhelpful", false)
                .checkData("review.isHelpful", false)
                .checkData("review.isReported", false)
                .checkData("review.isBlind", false)
                .doesNotExist("review.badge.hasRealName")
                .doesNotExist("review.badge.hasExperienceGroup")
                .doesNotExist("review.badge.hasBrandnewItemExperienceGroup")
                .doesNotExist("review.influencerPreview")

        tbReviewRepository.save(setupResult.tbReview.apply {
            experienceGroupYn = YnFlag.Const.Y
            experienceGroupType = ExperienceGroupType.Constants.BRANDNEW_ITEM
        })

        // then
        mvc.perform(
                RestDocumentationRequestBuilders.get(
                        "$prefix/${API_VERSION_2_1}/{reviewSeq}/detail",
                        setupResult.tbReview.reviewSeq
                ).header(WmpHeaderKey.MID, mId)
        )
                .andDo(MockMvcResultHandlers.print())
                .andExpect(matchers.status().isOk)
                .checkData("isExposeReview", true)
                .checkData("helpfulMessage", "명에게 도움이 되었습니다.")
                .checkSize("badgeViewInfo.experienceGroupBadge", 5)
                .checkData("badgeViewInfo.experienceGroupBadge[0].uri",
                           "http://internal.example.com/images/resources_v2/mobile/app/experience_guide_app_1.png")
                .checkData("badgeViewInfo.experienceGroupBadge[0].width", 576)
                .checkData("badgeViewInfo.experienceGroupBadge[0].height", 340)
                .checkData("badgeViewInfo.experienceGroupBadge[1].uri",
                           "http://internal.example.com/images/resources_v2/mobile/app/experience_guide_app_2.png")
                .checkData("badgeViewInfo.experienceGroupBadge[1].width", 576)
                .checkData("badgeViewInfo.experienceGroupBadge[1].height", 330)
                .checkData("badgeViewInfo.experienceGroupBadge[2].uri",
                           "http://internal.example.com/images/resources_v2/mobile/app/experience_guide_app_3.png")
                .checkData("badgeViewInfo.experienceGroupBadge[2].width", 576)
                .checkData("badgeViewInfo.experienceGroupBadge[2].height", 400)
                .checkData("badgeViewInfo.experienceGroupBadge[3].uri",
                           "http://internal.example.com/images/resources_v2/mobile/app/experience_guide_app_4.png")
                .checkData("badgeViewInfo.experienceGroupBadge[3].width", 576)
                .checkData("badgeViewInfo.experienceGroupBadge[3].height", 320)
                .checkData("badgeViewInfo.experienceGroupBadge[4].uri",
                           "http://internal.example.com/images/resources_v2/mobile/app/experience_guide_app_5.png")
                .checkData("badgeViewInfo.experienceGroupBadge[4].width", 576)
                .checkData("badgeViewInfo.experienceGroupBadge[4].height", 355)
                .checkData("badgeViewInfo.brandnewItemExperienceGroupBadge[0].uri",
                           "http://internal.example.com/images/resources_v2/mobile/app/new_prd_guide_app_1.png")
                .checkData("badgeViewInfo.brandnewItemExperienceGroupBadge[0].width", 620)
                .checkData("badgeViewInfo.brandnewItemExperienceGroupBadge[0].height", 245)
                .checkData("badgeViewInfo.brandnewItemExperienceGroupBadge[1].uri",
                           "http://internal.example.com/images/resources_v2/mobile/app/new_prd_guide_app_2.png")
                .checkData("badgeViewInfo.brandnewItemExperienceGroupBadge[1].width", 620)
                .checkData("badgeViewInfo.brandnewItemExperienceGroupBadge[1].height", 460)
                .checkData("badgeViewInfo.brandnewItemExperienceGroupBadge[2].uri",
                           "http://internal.example.com/images/resources_v2/mobile/app/new_prd_guide_app_3.png")
                .checkData("badgeViewInfo.brandnewItemExperienceGroupBadge[2].width", 620)
                .checkData("badgeViewInfo.brandnewItemExperienceGroupBadge[2].height", 270)
                .checkData("badgeViewInfo.brandnewItemExperienceGroupBadge[3].uri",
                           "http://internal.example.com/images/resources_v2/mobile/app/new_prd_guide_app_4.png")
                .checkData("badgeViewInfo.brandnewItemExperienceGroupBadge[3].width", 620)
                .checkData("badgeViewInfo.brandnewItemExperienceGroupBadge[3].height", 365)
                .checkData("badgeViewInfo.brandnewItemExperienceGroupBadge[4].uri",
                           "http://internal.example.com/images/resources_v2/mobile/app/new_prd_guide_app_5.png")
                .checkData("badgeViewInfo.brandnewItemExperienceGroupBadge[4].width", 620)
                .checkData("badgeViewInfo.brandnewItemExperienceGroupBadge[4].height", 345)
                .checkData("badgeViewInfo.brandnewItemExperienceGroupBadge[5].uri",
                           "http://internal.example.com/images/resources_v2/mobile/app/new_prd_guide1_app_6.png")
                .checkData("badgeViewInfo.brandnewItemExperienceGroupBadge[5].width", 620)
                .checkData("badgeViewInfo.brandnewItemExperienceGroupBadge[5].height", 522)
                .checkData("badgeViewInfo.realNameBadge",
                           "<strong>TOP 리뷰어</strong> : 정보성과 신뢰도가 높은 후기들을 작성한 고객들을 대상으로 활동량에 따라 TOP 리뷰어 뱃지가 부여되며 랭킹은 주기적으로 업데이트됩니다.<br/><br/><strong>실명 리뷰어</strong> : 마이페이지 구매후기의 설정 메뉴에서 실명 공개 동의를 한 리뷰어에 한해 뱃지가 부여됩니다. 실명을 사용하면 작성한 후기의 신뢰도를 높일 수 있습니다.")
                .checkData("badgeViewInfo.userRankingBadge",
                           "<strong>TOP 리뷰어</strong> : 정보성과 신뢰도가 높은 후기들을 작성한 고객들을 대상으로 활동량에 따라 TOP 리뷰어 뱃지가 부여되며 랭킹은 주기적으로 업데이트됩니다.<br/><br/><strong>실명 리뷰어</strong> : 마이페이지 구매후기의 설정 메뉴에서 실명 공개 동의를 한 리뷰어에 한해 뱃지가 부여됩니다. 실명을 사용하면 작성한 후기의 신뢰도를 높일 수 있습니다.")
                .checkData("productOption.productNo", 100017825)
                .checkData("productOption.productName", "[TEST]출고일미정 상품4")
                .checkData("productOption.optionName", "옵션명은 이것")
                .checkData("review.reviewSeq", setupResult.tbReview.reviewSeq!!.toInt())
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
                .checkData("review.isUnhelpful", false)
                .checkData("review.isHelpful", false)
                .checkData("review.isReported", false)
                .checkData("review.isBlind", false)
               .checkData("review.badge.userRanking",
                           "http://internal.example.com/images/resources_v2/mobile/app/review/reviewer_type2_top500.png")
                .doesNotExist("review.badge.hasRealName")
                .checkSize("surveyAnswers", 4)

                .checkData("surveyAnswers[0].questionText", "사이즈")
                .checkData("surveyAnswers[0].answerType", "TEXT")
                .checkData("surveyAnswers[0].answerTextValue", "사이즈 응답 항목 1")
                .checkData("surveyAnswers[0].answerRatingValue", 0.0)

                .checkData("surveyAnswers[1].questionText", "만족도")
                .checkData("surveyAnswers[1].answerType", "RATING")
                .checkData("surveyAnswers[1].answerTextValue", "")
                .checkData("surveyAnswers[1].answerRatingValue", 4.0)

                .checkData("surveyAnswers[2].questionText", "키")
                .checkData("surveyAnswers[2].answerType", "TEXT")
                .checkData("surveyAnswers[2].answerTextValue", "170cm")
                .checkData("surveyAnswers[2].answerRatingValue", 0.0)

                .checkData("surveyAnswers[3].questionText", "허리 사이즈")
                .checkData("surveyAnswers[3].answerType", "TEXT")
                .checkData("surveyAnswers[3].answerTextValue", "30")
                .checkData("surveyAnswers[3].answerRatingValue", 0.0)
                .andDo(
                        document(
                                "app-review-detail-$API_VERSION_2_1",
                                requestHeaders(
                                        headerWithName(WmpHeaderKey.MID).description("MID")
                                ),
                                pathParameters(
                                        parameterWithName("reviewSeq").description("리뷰 시퀀스")
                                ),
                                reviewDetailTestUtil.reviewDetailResponseDocument(version = API_VERSION_2_1,
                                                                                  isApp = true)
                        )
                )
    }

    fun setReviewData(cateCd: Long = 0): BigInteger {
        val mId = this.mId

        getTbReview.apply {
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
                this.dcateCd = cateCd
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
    fun `포토후기 - 리뷰가 없으면 에러가 발생해야 한다`() {
        mvc.perform(MockMvcRequestBuilders.get("$prefix/{reviewSeq}/photo", 11)
                            .header(WmpHeaderKey.MID, mId))
                .andDo(MockMvcResultHandlers.print())
                .checkError(ResponseCode.NOT_FOUND_REVIEW)
    }

    @Test
    fun `포토후기 - 삭제된 리뷰 조회는 에러가 발생해야 한다`() {
        val tbReview = tbReviewRepository.save(getTbReview.apply {
            delYn = YnFlag.Const.Y
        })

        mvc.perform(MockMvcRequestBuilders.get("$prefix/{reviewSeq}/photo", tbReview.reviewSeq)
                            .header(WmpHeaderKey.MID, mId))
                .andDo(MockMvcResultHandlers.print())
                .checkError(ResponseCode.NOT_FOUND_REVIEW)
    }

    @Test
    fun `포토후기 - 타인이 블라인드 리뷰를 조회하면 에러가 발생해야 한다`() {
        val tbReview = tbReviewRepository.save(getTbReview.apply {
            blindYn = YnFlag.Const.Y
        })

        mvc.perform(MockMvcRequestBuilders.get("$prefix/{reviewSeq}/photo", tbReview.reviewSeq)
                            .header(WmpHeaderKey.MID, mId))
                .andDo(MockMvcResultHandlers.print())
                .checkError(ResponseCode.NOT_FOUND_REVIEW)
    }

    @Test
    fun `포토후기 - 타인이 노출중지 리뷰를 조회하면 에러가 발생해야 한다`() {
        val tbReview = tbReviewRepository.save(getTbReview.apply {
            exposureYn = YnFlag.Const.N
        })

        mvc.perform(MockMvcRequestBuilders.get("$prefix/{reviewSeq}/photo", tbReview.reviewSeq)
                            .header(WmpHeaderKey.MID, mId))
                .andDo(MockMvcResultHandlers.print())
                .checkError(ResponseCode.NOT_FOUND_REVIEW)
    }

    @Test
    fun `포토후기 - 본인은 블라인드 리뷰를 조회할 수 있어야 한다 - 데이터 0건`() {
        val tbReview = tbReviewRepository.save(getTbReview.apply {
            reviewMId = mId
            blindYn = YnFlag.Const.Y
        })

        mvc.perform(MockMvcRequestBuilders.get("$prefix/{reviewSeq}/photo", tbReview.reviewSeq)
                            .header(WmpHeaderKey.MID, mId))
                .andDo(MockMvcResultHandlers.print())
                .andExpect(matchers.status().isOk)
                .checkSize("", 0)
    }

    @Test
    fun `포토후기 - 본인은 블라인드 리뷰를 조회할 수 있어야 한다`() {
        val tbReview = getTbReview.apply {
            reviewMId = mId
            blindYn = YnFlag.Const.Y
        }.also {
            tbReviewRepository.save(it)
        }

        val attachSeqs = mutableListOf<Int>().apply {
            add(tbReviewAttachFileRepository.save(getTbReviewAttachFile.apply {
                reviewSeq = tbReview.reviewSeq!!
            }).attachSeq!!.toInt())
            add(tbReviewAttachFileRepository.save(getTbReviewAttachFile.apply {
                reviewSeq = tbReview.reviewSeq!!
            }).attachSeq!!.toInt())
        }

        mvc.perform(MockMvcRequestBuilders.get("$prefix/{reviewSeq}/photo", tbReview.reviewSeq)
                            .header(WmpHeaderKey.MID, mId))
                .andDo(MockMvcResultHandlers.print())
                .andExpect(matchers.status().isOk)
                .checkSize("", 2)
                .checkData("[0].attachSeq", attachSeqs[0])
                .checkData("[1].attachSeq", attachSeqs[1])
    }

    @Test
    fun `포토후기 - 본인도 노출중지 리뷰를 조회할 수 없어야 한다`() {
        val tbReview = tbReviewRepository.save(getTbReview.apply {
            reviewMId = mId
            exposureYn = YnFlag.Const.N
        })

        mvc.perform(MockMvcRequestBuilders.get("$prefix/{reviewSeq}/photo", tbReview.reviewSeq)
                            .header(WmpHeaderKey.MID, mId))
                .andDo(MockMvcResultHandlers.print())
                .checkError(ResponseCode.NOT_FOUND_REVIEW)
    }

    @Test
    fun `포토후기 - 일반 리뷰는 비회원도 조건없이 조회할 수 있어야 한다`() {
        val tbReview = tbReviewRepository.save(getTbReview)

        val attachSeqs = mutableListOf<Int>().apply {
            add(tbReviewAttachFileRepository.save(getTbReviewAttachFile.apply {
                reviewSeq = tbReview.reviewSeq!!
            }).attachSeq!!.toInt())
            add(tbReviewAttachFileRepository.save(getTbReviewAttachFile.apply {
                reviewSeq = tbReview.reviewSeq!!
            }).attachSeq!!.toInt())
        }

        mvc.perform(MockMvcRequestBuilders.get("$prefix/{reviewSeq}/photo", tbReview.reviewSeq))
                .andDo(MockMvcResultHandlers.print())
                .andExpect(matchers.status().isOk)
                .checkSize("", 2)
                .checkData("[0].attachSeq", attachSeqs[0])
                .checkData("[1].attachSeq", attachSeqs[1])
    }

    @Test
    fun `구매후기 수정창 - 정상 조회`() {
        val tbViewBasicMemberInfo = tbViewBasicMemberInfoRepository.save(DefaultObjectCreator.getTbViewBasicMemberInfo)
        tbUserRepository.save(DefaultObjectCreator.getTbUser.apply {
            mId = tbViewBasicMemberInfo.mId
            exposeNameYn = YnFlag.Const.Y
        })

        val tbViewOrderShippingInfo =
                tbViewOrderShippingInfoRepository.save(DefaultObjectCreator.getTbViewOrderShippingInfo)

        tbViewBasicProdInfoRepository.save(DefaultObjectCreator.getTbViewBasicProdInfo.apply {
            prodNo = tbViewOrderShippingInfo.prodNo
        })

        val tbReview = tbReviewRepository.save(getTbReview.apply {
            orderOptNo = tbViewOrderShippingInfo.orderOptNo
            prodNo = tbViewOrderShippingInfo.prodNo
            optNo = tbViewOrderShippingInfo.optNo
            reviewMId = tbViewBasicMemberInfo.mId
        })

        mvc.perform(MockMvcRequestBuilders.get("$prefix/{reviewSeq}/modify/info", tbReview.reviewSeq!!)
                            .headers(getHeaders.apply {
                                set(WmpHeaderKey.MID, tbViewBasicMemberInfo.mId.toString())
                            }))
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.status().isOk)
                .andDo(MockMvcResultHandlers.print())
                .checkData("productOption.productNo", tbViewOrderShippingInfo.prodNo.toInt())
                .checkData("productOption.thumbnailUri",
                           "https://internal.example.com/wmp-product/5/782/100017825/100017825_small.jpg")
                .checkData("review.reviewSeq", tbReview.reviewSeq!!.toInt())
                .checkData("review.reviewContent", "당신이 떠나시던 그 날은 그렇게 비가 왔어요")
                .checkData("review.reviewImages", emptyList<SortedReviewImage>())
                .checkData("satisfactionMessage", "별점을 눌러 상품을 평가해주세요.")
                .checkData("satisfactionScore[0].text", "그저 그래요")
                .checkData("satisfactionScore[0].content", 1)
                .checkData("satisfactionScore[1].text", "조금 아쉬워요")
                .checkData("satisfactionScore[1].content", 2)
                .checkData("satisfactionScore[2].text", "보통이에요")
                .checkData("satisfactionScore[2].content", 3)
                .checkData("satisfactionScore[3].text", "아주 좋아요!")
                .checkData("satisfactionScore[3].content", 4)
                .checkData("satisfactionScore[4].text", "강추 최고에요!")
                .checkData("satisfactionScore[4].content", 5)
                .checkData("contentTitleMessage", "후기를 작성해 주세요.")
                .checkData("contentDefaultMessage", "위메프 사용자 분들에게 도움이 되는 리뷰를 남겨주세요.")
                .checkData("warning.text", "작성시 유의사항")
                .checkData("warning.content[0]", "작성한 구매후기가 운영원칙에 위배될 경우 노출되지 않습니다.")
                .checkData("warning.content[1]", "구매후기 내용에 대한 책임은 작성자에게 있으며, 등록된 상품 페이지에 노출될 수 있습니다.")
                .checkData("warning.content[2]",
                           "본인이 작성하지 않았거나, 상품과 관련없는 이미지, 판매자가 등록한 상품 이미지, 광고, 비방, 무의미한 단어 반복의 경우 통보없이 비공개로 변경될 수 있습니다.")
                .checkData("warning.content[3]", "특정 성분에 관한 효능에 있어 오해의 소지가 있는 내용은 비공개로 변경될 수 있으며, 법적 처벌 대상이 될 수 있습니다.")
                .checkData("warning.content[4]",
                           "주민번호, 카드번호, 전화번호 등은 제 3자에게 노출되면 악용될 수 있으므로 개인정보 노출 시 통보없이 비공개 될 수 있습니다.")
                .checkData("productOption.productName", "[TEST]출고일미정 상품4")
                .checkData("productOption.optionName", "옵션명은 이것")
                .checkData("productOption.thumbnailUri",
                           "https://internal.example.com/wmp-product/5/782/100017825/100017825_small.jpg")
                .checkData("isExposeReview", true)
                .checkData("isBrandnewItemExperienceGroupTarget", false)
    }

    @Test
    fun `구매후기 수정창 - 정상 조회(신상체험단 상품)`() {
        val tbViewBasicMemberInfo = tbViewBasicMemberInfoRepository.save(DefaultObjectCreator.getTbViewBasicMemberInfo)
        tbUserRepository.save(DefaultObjectCreator.getTbUser.apply {
            mId = tbViewBasicMemberInfo.mId
            exposeNameYn = YnFlag.Const.Y
        })

        val tbViewOrderShippingInfo =
                tbViewOrderShippingInfoRepository.save(DefaultObjectCreator.getTbViewOrderShippingInfo)
        val tbReview = tbReviewRepository.save(getTbReview.apply {
            orderOptNo = tbViewOrderShippingInfo.orderOptNo
            reviewMId = tbViewBasicMemberInfo.mId
            experienceGroupYn = YnFlag.Const.Y
            experienceGroupType = ExperienceGroupType.Constants.BRANDNEW_ITEM
        })
        tbViewBasicProdInfoRepository.save(DefaultObjectCreator.getTbViewBasicProdInfo.apply {
            prodNo = tbReview.prodNo
        })

        mvc.perform(MockMvcRequestBuilders.get("$prefix/{reviewSeq}/modify/info", tbReview.reviewSeq!!)
                            .headers(getHeaders.apply {
                                set(WmpHeaderKey.MID, tbViewBasicMemberInfo.mId.toString())
                            }))
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.status().isOk)
                .andDo(MockMvcResultHandlers.print())
                .checkData("isExposeReview", true)
                .checkData("isBrandnewItemExperienceGroupTarget", true)
                .checkData("influencerUriFirstMessage", "이 후기가 등록된 외부 페이지 (블로그나 인스타 등)가 있다면 URL을 입력해주세요.")
                .checkData("influencerUriSecondMessage", "외부 링크는 비노출될 수도 있습니다.")
    }

    @Test
    fun `v2_1 - modifyInfo - 구매후기 수정창에서 필요한 정보 조회`() {
        // given
        val cateCd = 4104849L
        val reviewSeq = setReviewData(cateCd)

        tbViewCategoryDivideRepository.save(getTbViewCategoryDivide.apply {
            dcateCd = 4104849
            lcateCd = 1100024
            mcateCd = 2100400
            scateCd = 3101949
            dcateNm = "스키니진"
            priority = 36
        })
        tbViewCategorySmallRepository.save(DefaultObjectCreator.getTbViewCategorySmall)
        tbViewCategoryMiddleRepository.save(DefaultObjectCreator.getTbViewCategoryMiddle)
        tbViewCategoryLargeRepository.save(DefaultObjectCreator.getTbViewCategoryLarge)

        // 상품 별점형
        tbSurveyQuestionRepository.save(
                getTbSurveyQuestion.apply {
                    typeCd = SurveyType.PRODUCT.code
                    inputTypeCd = SurveyInputType.RATING.code
                    name = "가격"
                    managedName = "가격"
                }
        ).also {
            getTbSurveyQuestionCategoryMapping.apply {
                this.cateCd = cateCd
                this.questionSeq = it.questionSeq!!
                this.priority = 1
            }.also {
                tbSurveyQuestionCategoryMappingRepository.save(it)
            }
        }.also {
            tbReviewSurveyAnswerRepository.save(
                    getTbReviewSurveyAnswer.apply {
                        this.reviewSeq = reviewSeq
                        questionSeq = it.questionSeq!!
                        ratingValue = 3
                    }
            )
        }

        // 상품 객관식
        tbSurveyQuestionRepository.save(
                getTbSurveyQuestion.apply {
                    typeCd = SurveyType.PRODUCT.code
                    inputTypeCd = SurveyInputType.OBJECTIVE.code
                    name = "사이즈"
                    managedName = "사이즈"
                }
        ).also {
            getTbSurveyQuestionCategoryMapping.apply {
                this.cateCd = cateCd
                this.questionSeq = it.questionSeq!!
                this.priority = 2
            }.also {
                tbSurveyQuestionCategoryMappingRepository.save(it)
            }
        }.let {
            tbSurveyQuestionAttrObjectiveRepository.saveAll(
                    listOf(
                            DefaultObjectCreator.getTbSurveyQuestionAttrObjective.apply {
                                questionSeq = it.questionSeq!!
                                itemValue = "커요"
                            },
                            DefaultObjectCreator.getTbSurveyQuestionAttrObjective.apply {
                                questionSeq = it.questionSeq!!
                                itemValue = "정사이즈에요"
                            },
                            DefaultObjectCreator.getTbSurveyQuestionAttrObjective.apply {
                                questionSeq = it.questionSeq!!
                                itemValue = "작아요"
                            }
                    ))
        }.also { attr ->
            tbReviewSurveyAnswerRepository.save(
                    getTbReviewSurveyAnswer.apply {
                        this.reviewSeq = reviewSeq
                        questionSeq = attr[0].questionSeq
                        chosenObjectiveAttrSeq = attr[0].attrSeq
                    }
            )
        }

        // 내정보 질문 객관식
        tbSurveyQuestionRepository.save(
                getTbSurveyQuestion.apply {
                    typeCd = SurveyType.CUSTOMER.code
                    inputTypeCd = SurveyInputType.OBJECTIVE.code
                    name = "평소 사이즈"
                    managedName = "평소 사이즈"
                }
        ).also {
            getTbSurveyQuestionCategoryMapping.apply {
                this.cateCd = cateCd
                this.questionSeq = it.questionSeq!!
                this.priority = 3
            }.also {
                tbSurveyQuestionCategoryMappingRepository.save(it)
            }
        }.let {
            tbSurveyQuestionAttrObjectiveRepository.saveAll(
                    listOf(
                            DefaultObjectCreator.getTbSurveyQuestionAttrObjective.apply {
                                questionSeq = it.questionSeq!!
                                itemValue = "44"
                            },
                            DefaultObjectCreator.getTbSurveyQuestionAttrObjective.apply {
                                questionSeq = it.questionSeq!!
                                itemValue = "55"
                            },
                            DefaultObjectCreator.getTbSurveyQuestionAttrObjective.apply {
                                questionSeq = it.questionSeq!!
                                itemValue = "66"
                            }
                    ))
        }.also { attr ->
            tbReviewSurveyAnswerRepository.save(
                    getTbReviewSurveyAnswer.apply {
                        this.reviewSeq = reviewSeq
                        questionSeq = attr[0].questionSeq
                        chosenObjectiveAttrSeq = attr[0].attrSeq
                    }
            )
        }

        // 내정보 질문 주관식
        tbSurveyQuestionRepository.save(
                getTbSurveyQuestion.apply {
                    questionSeq = 21L
                    typeCd = SurveyType.CUSTOMER.code
                    inputTypeCd = SurveyInputType.SUBJECTIVE.code
                    name = "키"
                    managedName = "키"
                }
        ).also {
            getTbSurveyQuestionCategoryMapping.apply {
                this.cateCd = cateCd
                this.questionSeq = it.questionSeq!!
                this.priority = 4
            }.also {
                tbSurveyQuestionCategoryMappingRepository.save(it)
            }
        }.let {
            tbSurveyQuestionAttrSubjectiveRepository.saveAll(
                    listOf(
                            getTbSurveyQuestionAttrSubjective.apply {
                                questionSeq = it.questionSeq!!
                                itemUnit = "Cm"
                                validRangeStart = 0
                                validRangeEnd = 300
                            }
                    ))
        }.also { attr ->
            tbReviewSurveyAnswerRepository.save(
                    getTbReviewSurveyAnswer.apply {
                        this.reviewSeq = reviewSeq
                        questionSeq = attr[0].questionSeq
                        inputValue = 160
                    }
            )
        }

        // then
        mvc.perform(RestDocumentationRequestBuilders.get("$prefix/${API_VERSION_2_1}/{reviewSeq}/modify/info",
                                                         reviewSeq)
                            .header(WmpHeaderKey.MID, mId)
        )
                .andExpect(matchers.status().isOk)
                .andDo(MockMvcResultHandlers.print())
                .checkSize("survey.productQuestions", 2)
                .checkSize("survey.customerQuestions", 2)
                .andDo(document(
                        "app-review-modify-info-$API_VERSION_2_1",
                        requestHeaders(
                                headerWithName(WmpHeaderKey.MID).description("MID")
                        ),
                        pathParameters(
                                parameterWithName("reviewSeq").description("리뷰 시퀀스")
                        ),
                        reviewModifyInfoResponseDocument(API_VERSION_2_1, isApp = true)
                ))
    }

    @Test
    fun `v2_1 - modify - 구매후기 수정`() {
        // given
        val cateCd = 4104849L
        val reviewSeq = setReviewData(cateCd)

        val surveyAnswers = mutableListOf<SurveyAnswerDataForSave>()

        tbViewCategoryDivideRepository.save(getTbViewCategoryDivide.apply {
            dcateCd = 4104849
            lcateCd = 1100024
            mcateCd = 2100400
            scateCd = 3101949
            dcateNm = "스키니진"
            priority = 36
        })
        tbViewCategorySmallRepository.save(DefaultObjectCreator.getTbViewCategorySmall)
        tbViewCategoryMiddleRepository.save(DefaultObjectCreator.getTbViewCategoryMiddle)
        tbViewCategoryLargeRepository.save(DefaultObjectCreator.getTbViewCategoryLarge)

        // 상품 별점형
        tbSurveyQuestionRepository.save(
                getTbSurveyQuestion.apply {
                    typeCd = SurveyType.PRODUCT.code
                    inputTypeCd = SurveyInputType.RATING.code
                    name = "가격"
                    managedName = "가격"
                }
        ).also {
            getTbSurveyQuestionCategoryMapping.apply {
                this.cateCd = cateCd
                this.questionSeq = it.questionSeq!!
                this.priority = 1
            }.also {
                tbSurveyQuestionCategoryMappingRepository.save(it)
            }
        }.also {
            tbReviewSurveyAnswerRepository.save(
                    getTbReviewSurveyAnswer.apply {
                        this.reviewSeq = reviewSeq
                        questionSeq = it.questionSeq!!
                        ratingValue = 3
                    }
            )

            surveyAnswers.add(SurveyAnswerDataForSave(
                    questionSeq = it.questionSeq!!,
                    answer = SurveyAnswerData(
                            chosenObjectiveAttrSeq = null,
                            inputValue = null,
                            ratingValue = 5
                    )
            ))
        }

        // 상품 객관식
        tbSurveyQuestionRepository.save(
                getTbSurveyQuestion.apply {
                    typeCd = SurveyType.PRODUCT.code
                    inputTypeCd = SurveyInputType.OBJECTIVE.code
                    name = "사이즈"
                    managedName = "사이즈"
                }
        ).also {
            getTbSurveyQuestionCategoryMapping.apply {
                this.cateCd = cateCd
                this.questionSeq = it.questionSeq!!
                this.priority = 2
            }.also {
                tbSurveyQuestionCategoryMappingRepository.save(it)
            }
        }.let {
            tbSurveyQuestionAttrObjectiveRepository.saveAll(
                    listOf(
                            DefaultObjectCreator.getTbSurveyQuestionAttrObjective.apply {
                                questionSeq = it.questionSeq!!
                                itemValue = "커요"
                            },
                            DefaultObjectCreator.getTbSurveyQuestionAttrObjective.apply {
                                questionSeq = it.questionSeq!!
                                itemValue = "정사이즈에요"
                            },
                            DefaultObjectCreator.getTbSurveyQuestionAttrObjective.apply {
                                questionSeq = it.questionSeq!!
                                itemValue = "작아요"
                            }
                    ))
        }.also { attr ->
            tbReviewSurveyAnswerRepository.save(
                    getTbReviewSurveyAnswer.apply {
                        this.reviewSeq = reviewSeq
                        questionSeq = attr[0].questionSeq
                        chosenObjectiveAttrSeq = attr[0].attrSeq
                    }
            )

            surveyAnswers.add(SurveyAnswerDataForSave(
                    questionSeq = attr[0].questionSeq,
                    answer = SurveyAnswerData(
                            chosenObjectiveAttrSeq = attr[0].attrSeq,
                            inputValue = null,
                            ratingValue = null
                    )
            ))
        }

        // 내정보 질문 객관식
        tbSurveyQuestionRepository.save(
                getTbSurveyQuestion.apply {
                    typeCd = SurveyType.CUSTOMER.code
                    inputTypeCd = SurveyInputType.OBJECTIVE.code
                    name = "평소 사이즈"
                    managedName = "평소 사이즈"
                }
        ).also {
            getTbSurveyQuestionCategoryMapping.apply {
                this.cateCd = cateCd
                this.questionSeq = it.questionSeq!!
                this.priority = 3
            }.also {
                tbSurveyQuestionCategoryMappingRepository.save(it)
            }
        }.let {
            tbSurveyQuestionAttrObjectiveRepository.saveAll(
                    listOf(
                            DefaultObjectCreator.getTbSurveyQuestionAttrObjective.apply {
                                questionSeq = it.questionSeq!!
                                itemValue = "44"
                            },
                            DefaultObjectCreator.getTbSurveyQuestionAttrObjective.apply {
                                questionSeq = it.questionSeq!!
                                itemValue = "55"
                            },
                            DefaultObjectCreator.getTbSurveyQuestionAttrObjective.apply {
                                questionSeq = it.questionSeq!!
                                itemValue = "66"
                            }
                    ))
        }.also { attr ->
            tbReviewSurveyAnswerRepository.save(
                    getTbReviewSurveyAnswer.apply {
                        this.reviewSeq = reviewSeq
                        questionSeq = attr[0].questionSeq
                        chosenObjectiveAttrSeq = attr[0].attrSeq
                    }
            )

            surveyAnswers.add(SurveyAnswerDataForSave(
                    questionSeq = attr[0].questionSeq,
                    answer = SurveyAnswerData(
                            chosenObjectiveAttrSeq = attr[0].attrSeq,
                            inputValue = null,
                            ratingValue = null
                    )
            ))
        }

        // 내정보 질문 주관식
        tbSurveyQuestionRepository.save(
                getTbSurveyQuestion.apply {
                    questionSeq = 21L
                    typeCd = SurveyType.CUSTOMER.code
                    inputTypeCd = SurveyInputType.SUBJECTIVE.code
                    name = "키"
                    managedName = "키"
                }
        ).also {
            getTbSurveyQuestionCategoryMapping.apply {
                this.cateCd = cateCd
                this.questionSeq = it.questionSeq!!
                this.priority = 4
            }.also {
                tbSurveyQuestionCategoryMappingRepository.save(it)
            }
        }.let {
            tbSurveyQuestionAttrSubjectiveRepository.saveAll(
                    listOf(
                            getTbSurveyQuestionAttrSubjective.apply {
                                questionSeq = it.questionSeq!!
                                itemUnit = "Cm"
                                validRangeStart = 0
                                validRangeEnd = 300
                            }
                    ))
        }.also { attr ->
            tbReviewSurveyAnswerRepository.save(
                    getTbReviewSurveyAnswer.apply {
                        this.reviewSeq = reviewSeq
                        questionSeq = attr[0].questionSeq
                        inputValue = 160
                    }
            )

            surveyAnswers.add(SurveyAnswerDataForSave(
                    questionSeq = attr[0].questionSeq,
                    answer = SurveyAnswerData(
                            chosenObjectiveAttrSeq = null,
                            inputValue = null,
                            ratingValue = 170
                    )
            ))
        }

        // then
        mvc.perform(RestDocumentationRequestBuilders.put("$prefix/$API_VERSION_2_1/{reviewSeq}/modify", reviewSeq)
                            .header(WmpHeaderKey.MID, mId)
                            .content(objectMapper.writeValueAsString(DefaultObjectCreator.getReviewRequestSurveyAnswer.copy(
                                    surveyAnswers = surveyAnswers
                            )))
                            .contentType(MediaType.APPLICATION_JSON)
        )
                .andDo(MockMvcResultHandlers.print())
                .andExpect(matchers.status().isOk)
                .checkData("isSuccess", true)
                .andDo(document(
                        "app-review-modify-$API_VERSION_2_1",
                        requestHeaders(
                                headerWithName(WmpHeaderKey.MID).description("MID")
                        ),
                        pathParameters(
                                parameterWithName("reviewSeq").description("리뷰 시퀀스")
                        ),
                        reviewModifyRequestDocument(API_VERSION_2_1),
                        responseFields(
                                fieldWithPath("data.isSuccess").description("성공 여부")
                        )
                ))
    }
}