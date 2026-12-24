package com.wemakeprice.review.api.review

import com.fasterxml.jackson.databind.ObjectMapper
import com.wemakeprice.green.web.client.header.WmpHeaderKey
import com.wemakeprice.review.DefaultObjectCreator.getReviewRequest
import com.wemakeprice.review.DefaultObjectCreator.getReviewRequestSurveyAnswer
import com.wemakeprice.review.DefaultObjectCreator.getTbReview
import com.wemakeprice.review.DefaultObjectCreator.getTbReviewAttachFile
import com.wemakeprice.review.DefaultObjectCreator.getTbReviewSurveyAnswer
import com.wemakeprice.review.DefaultObjectCreator.getTbSurveyQuestion
import com.wemakeprice.review.DefaultObjectCreator.getTbSurveyQuestionAttrObjective
import com.wemakeprice.review.DefaultObjectCreator.getTbSurveyQuestionAttrSubjective
import com.wemakeprice.review.DefaultObjectCreator.getTbSurveyQuestionCategoryMapping
import com.wemakeprice.review.DefaultObjectCreator.getTbUser
import com.wemakeprice.review.DefaultObjectCreator.getTbViewBasicMemberInfo
import com.wemakeprice.review.DefaultObjectCreator.getTbViewBasicProdInfo
import com.wemakeprice.review.DefaultObjectCreator.getTbViewCategoryDivide
import com.wemakeprice.review.DefaultObjectCreator.getTbViewCategoryLarge
import com.wemakeprice.review.DefaultObjectCreator.getTbViewCategoryMiddle
import com.wemakeprice.review.DefaultObjectCreator.getTbViewCategorySmall
import com.wemakeprice.review.DefaultObjectCreator.getTbViewOrderShippingInfo
import com.wemakeprice.review.`object`.ReviewDetailTestUtil
import com.wemakeprice.review.abstracts.*
import com.wemakeprice.review.api.mobile.controller.MyPageReviewData
import com.wemakeprice.review.api.review.dto.ReviewRequest
import com.wemakeprice.review.api.survey.answer.dto.SurveyAnswerData
import com.wemakeprice.review.api.survey.answer.dto.SurveyAnswerDataForSave
import com.wemakeprice.review.common.ReviewUtil
import com.wemakeprice.review.common.constants.API_VERSION_2_0
import com.wemakeprice.review.common.constants.API_VERSION_2_1
import com.wemakeprice.review.common.constants.API_VERSION_3_0
import com.wemakeprice.review.common.isLong
import com.wemakeprice.review.core.ResponseCode
import com.wemakeprice.review.dao.wmp_review.repository.*
import com.wemakeprice.review.enums.*
import com.wemakeprice.review.isNew
import com.wemakeprice.review.lib.TestV4
import com.wemakeprice.review.lib.mocker.Upload20ApiMocker
import com.wemakeprice.review.version
import org.hamcrest.Matchers
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.experimental.categories.Category
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.http.HttpStatus
import org.springframework.http.MediaType
import org.springframework.mock.web.MockMultipartFile
import org.springframework.restdocs.headers.HeaderDocumentation.headerWithName
import org.springframework.restdocs.headers.HeaderDocumentation.requestHeaders
import org.springframework.restdocs.mockmvc.MockMvcRestDocumentation.document
import org.springframework.restdocs.mockmvc.RestDocumentationRequestBuilders
import org.springframework.restdocs.payload.JsonFieldType
import org.springframework.restdocs.payload.PayloadDocumentation.*
import org.springframework.restdocs.payload.RequestFieldsSnippet
import org.springframework.restdocs.payload.ResponseFieldsSnippet
import org.springframework.restdocs.request.RequestDocumentation.parameterWithName
import org.springframework.restdocs.request.RequestDocumentation.pathParameters
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders
import org.springframework.test.web.servlet.result.MockMvcResultHandlers
import java.io.File
import java.io.FileInputStream
import java.math.BigInteger
import kotlin.test.assertEquals
import kotlin.test.fail
import org.springframework.test.web.servlet.result.MockMvcResultMatchers as matchers

class ReviewControllerTest : ReviewControllerTestAbstract() {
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
    private lateinit var tbReviewProdInfoRepository: TbReviewProdInfoRepository

    @Autowired
    private lateinit var upload20ApiMocker: Upload20ApiMocker

    @Autowired
    private lateinit var objectMapper: ObjectMapper

    @Autowired
    private lateinit var reviewDetailTestUtil: ReviewDetailTestUtil

    fun cleanUp() {
        tbUserRepository.deleteAllInBatch()
        tbReviewRepository.deleteAllInBatch()
        tbReviewAttachFileRepository.deleteAllInBatch()
        tbViewBasicMemberInfoRepository.deleteAllInBatch()
        tbViewOrderShippingInfoRepository.deleteAllInBatch()
        tbViewBasicProdInfoRepository.deleteAllInBatch()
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
        tbReviewProdInfoRepository.deleteAllInBatch()
    }

    @Before
    fun dataSetUp() {
        cleanUp()

        upload20ApiMocker.reset()
    }

    @After
    fun tearDown() {
        cleanUp()
    }

    private val mId = 14988815L

    fun setReviewData(cateCd: Long = 0): BigInteger {
        val mId = this.mId

        getTbReview.apply {
            reviewMId = mId
        }.also {
            tbUserRepository.save(getTbUser.apply {
                this.mId = mId
            })

            tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo.apply {
                this.mId = mId
            })

            tbViewBasicProdInfoRepository.save(getTbViewBasicProdInfo.apply {
                this.prodNo = it.prodNo
                this.dcateCd = cateCd
            })

            tbViewOrderShippingInfoRepository.save(getTbViewOrderShippingInfo.apply {
                this.orderOptNo = it.orderOptNo!!
                this.prodNo = it.prodNo
                this.orderMId = it.reviewMId
            })

            tbReviewRepository.save(it)
            return it.reviewSeq!!
        }
    }

    /**
     * 의존성이 있는 외부 호출 API
     * http://wmpReview-Dev-ELB-55381410.ap-northeast-2.elb.amazonaws.com/image
     */
    @Category(TestV4::class)
    @Test
    fun `리뷰 이미지 업로드 - reviewImageUpload20`() {
        upload20ApiMocker.setMyPageReviewGetUploadFileSeq(
                HttpStatus.OK,
                MyPageReviewData.getReviewImageUpload20AWSResponse
        )
        tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo.apply {
            this.mId = 14988815L
        })

        mvc
                .perform(MockMvcRequestBuilders
                                 .multipart("/image")
                                 .file(MockMultipartFile("file",
                                                         FileInputStream(File("src/test/resources/data/mobile/dog_image_sample.jpg"))
                                 ))
                                 .contentType("application/x-www-form-urlencoded;application/json;charset=UTF-8")
                                 .header("Accept", "application/json")
                                 .header(WmpHeaderKey.MID, mId))
                .andExpect(matchers.status().isOk)
                .andExpect(matchers.jsonPath("$.data.attachSeq",
                                             isLong(tbReviewAttachFileRepository.findTopByOrderByAttachSeqDesc()!!.attachSeq!!.toLong())!!))
                .andExpect(matchers.jsonPath("$.data.uri",
                                             Matchers.`is`(ReviewUtil.getRoutedReviewImageUrl("58/202002/14/vcj65ptnu5xoxed1.jpg",
                                                                                              1))))
                .andExpect(matchers.jsonPath("$.data.width", Matchers.`is`(320)))
                .andExpect(matchers.jsonPath("$.data.height", Matchers.`is`(332)))
    }

    @Test
    fun `v2_0 - 구매후기 상세`() {
        val prodNo = 100017825.toBigInteger()
        val setupResult = reviewDetailTestUtil.setupReviewDetailData(prodNo = prodNo, exposeNameYn = YnFlag.Const.N)

        mvc.perform(RestDocumentationRequestBuilders.get("/{reviewSeq}/detail", setupResult.tbReview.reviewSeq)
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
                .checkData("review.badge.hasRealName", false)
                .doesNotExist("review.badge.sortedBadge")
                .doesNotExist("review.influencerPreview")

        tbReviewRepository.save(setupResult.tbReview.apply {
            experienceGroupYn = YnFlag.Const.Y
            experienceGroupType = ExperienceGroupType.Constants.BRANDNEW_ITEM
        })

        mvc.perform(RestDocumentationRequestBuilders.get("/{reviewSeq}/detail", setupResult.tbReview.reviewSeq)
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
                .checkData("review.badge.hasRealName", false)
                .doesNotExist("review.badge.sortedBadge")
                .andDo(
                        document(
                                "review-detail-$API_VERSION_2_0",
                                requestHeaders(
                                        headerWithName(WmpHeaderKey.MID).description("MID")
                                ),
                                pathParameters(
                                        parameterWithName("reviewSeq").description("리뷰 시퀀스")
                                ),
                                reviewDetailTestUtil.reviewDetailResponseDocument(API_VERSION_2_0)
                        )
                )
    }

    @Test
    fun `v2_1 - 구매후기 상세`() {
        // given
        val prodNo = 100017825.toBigInteger()
        val setupResult = reviewDetailTestUtil.setupReviewDetailData(prodNo = prodNo, exposeNameYn = YnFlag.Const.N)

        // then
        mvc.perform(
                RestDocumentationRequestBuilders.get(
                        "/${API_VERSION_2_1}/{reviewSeq}/detail",
                        setupResult.tbReview.reviewSeq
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
                .checkData("review.badge.hasRealName", false)
                .doesNotExist("review.badge.sortedBadge")
                .doesNotExist("review.influencerPreview")

        tbReviewRepository.save(setupResult.tbReview.apply {
            experienceGroupYn = YnFlag.Const.Y
            experienceGroupType = ExperienceGroupType.Constants.BRANDNEW_ITEM
        })

        mvc.perform(
                RestDocumentationRequestBuilders.get(
                        "/${API_VERSION_2_1}/{reviewSeq}/detail",
                        setupResult.tbReview.reviewSeq
                ).header(WmpHeaderKey.MID, mId)
        )
                .andDo(MockMvcResultHandlers.print())
                .checkData("isExposeReview", true)
                .checkData("productOption.productNo", 100017825)
                .checkData("productOption.productName", "[TEST]출고일미정 상품4")
                .checkData("productOption.optionName", "옵션명은 이것")
                .checkData("productOption.thumbnailUri",
                           "https://internal.example.com/wmp-product/5/782/100017825/100017825_small.jpg")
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
                .checkData("review.badge.hasRealName", false)
                .doesNotExist("review.badge.sortedBadge")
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
                                "review-detail-$API_VERSION_2_1",
                                requestHeaders(
                                        headerWithName(WmpHeaderKey.MID).description("MID")
                                ),
                                pathParameters(
                                        parameterWithName("reviewSeq").description("리뷰 시퀀스")
                                ),
                                reviewDetailTestUtil.reviewDetailResponseDocument(API_VERSION_2_1)
                        )
                )
    }

    @Test
    fun `v2_1 - 구매후기 상세 - 첨부파일의 종류가 사진인 첨부파일 정보만 보여주어야 한다`() {
        // given
        val prodNo = 100017825.toBigInteger()
        val setupResult = reviewDetailTestUtil.setupReviewDetailData(prodNo = prodNo, exposeNameYn = YnFlag.Const.N)

        val attachFileInfo = tbReviewAttachFileRepository.save(getTbReviewAttachFile.apply {
            this.reviewSeq = setupResult.tbReview.reviewSeq!!
        })

        tbReviewAttachFileRepository.save(getTbReviewAttachFile.apply {
            this.reviewSeq = setupResult.tbReview.reviewSeq!!
            attachUrl = "https://internal.example.com/00/aos_sample.mp4"
            attachType = AttachType.VOD.name
        })

        // then
        mvc.perform(
                RestDocumentationRequestBuilders.get(
                        "/${API_VERSION_2_1}/{reviewSeq}/detail",
                        setupResult.tbReview.reviewSeq
                ).header(WmpHeaderKey.MID, mId)
        )
                .andDo(MockMvcResultHandlers.print())
                .checkData("review.reviewSeq", setupResult.tbReview.reviewSeq!!.toInt())
                .checkSize("review.reviewImages", 1)
                .checkData("review.reviewImages[0].uri", attachFileInfo.attachUrl)
    }

    @Test
    fun `포토후기 - 리뷰가 없으면 에러가 발생해야 한다`() {
        mvc.perform(MockMvcRequestBuilders.get("/{reviewSeq}/photo", 11)
                            .header(WmpHeaderKey.MID, mId))
                .andDo(MockMvcResultHandlers.print())
                .checkError(ResponseCode.NOT_FOUND_REVIEW)
    }

    @Test
    fun `포토후기 - 삭제된 리뷰 조회는 에러가 발생해야 한다`() {
        val tbReview = tbReviewRepository.save(getTbReview.apply {
            delYn = YnFlag.Const.Y
        })

        mvc.perform(MockMvcRequestBuilders.get("/{reviewSeq}/photo", tbReview.reviewSeq)
                            .header(WmpHeaderKey.MID, mId))
                .andDo(MockMvcResultHandlers.print())
                .checkError(ResponseCode.NOT_FOUND_REVIEW)
    }

    @Test
    fun `포토후기 - 타인이 블라인드 리뷰를 조회하면 에러가 발생해야 한다`() {
        val tbReview = tbReviewRepository.save(getTbReview.apply {
            blindYn = YnFlag.Const.Y
        })

        mvc.perform(MockMvcRequestBuilders.get("/{reviewSeq}/photo", tbReview.reviewSeq)
                            .header(WmpHeaderKey.MID, mId))
                .andDo(MockMvcResultHandlers.print())
                .checkError(ResponseCode.NOT_FOUND_REVIEW)
    }

    @Test
    fun `포토후기 - 타인이 노출중지 리뷰를 조회하면 에러가 발생해야 한다`() {
        val tbReview = tbReviewRepository.save(getTbReview.apply {
            exposureYn = YnFlag.Const.N
        })

        mvc.perform(MockMvcRequestBuilders.get("/{reviewSeq}/photo", tbReview.reviewSeq)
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

        mvc.perform(MockMvcRequestBuilders.get("/{reviewSeq}/photo", tbReview.reviewSeq)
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

        mvc.perform(MockMvcRequestBuilders.get("/{reviewSeq}/photo", tbReview.reviewSeq)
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

        mvc.perform(MockMvcRequestBuilders.get("/{reviewSeq}/photo", tbReview.reviewSeq)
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

        mvc.perform(MockMvcRequestBuilders.get("/{reviewSeq}/photo", tbReview.reviewSeq))
                .andDo(MockMvcResultHandlers.print())
                .andExpect(matchers.status().isOk)
                .checkSize("", 2)
                .checkData("[0].attachSeq", attachSeqs[0])
                .checkData("[1].attachSeq", attachSeqs[1])
    }

    @Test
    fun `구매후기 수정 - 헤더에 mId가 없다`() {
        mvc.perform(MockMvcRequestBuilders.put("/{reviewSeq}/modify", "1111"))
                .andDo(MockMvcResultHandlers.print())
                .checkError(ResponseCode.REQUIRE_LOGIN)
    }

    @Test
    fun `putReview - 구매후기 업데이트 - ReviewInActiveUserException`() {
        val mId = MyPageReviewData.wmpMId
        val reviewSeq: BigInteger
        val reviewRequest = ReviewRequest(satisfaction = 3,
                                          content = "구매후기  업데이트",
                                          imageAttachSeqList = listOf())

        // 구매후기 등록
        getTbReview.apply {
            reviewMId = mId
            delYn = YnFlag.Const.N
        }.also {
            tbReviewRepository.save(it)
            reviewSeq = it.reviewSeq!!
        }

        // 구매후기 작성자 등록하지 않는다.

        // 구매후기 이미지 등록
        getTbReviewAttachFile.apply {
            this.reviewSeq = reviewSeq
            delYn = YnFlag.Const.N
        }.also {
            tbReviewAttachFileRepository.save(it)
        }

        mvc.perform(MockMvcRequestBuilders.put("/{reviewSeq}/modify", reviewSeq)
                            .header(WmpHeaderKey.MID, mId)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(reviewRequest)))
                .andDo(MockMvcResultHandlers.print())
                .checkError(ResponseCode.INACTIVE_USER)
    }

    @Test
    fun `구매후기 삭제 - 헤더에 mId가 없다`() {
        mvc.perform(MockMvcRequestBuilders.delete("/{reviewSeq}/delete", "1111"))
                .andDo(MockMvcResultHandlers.print())
                .checkError(ResponseCode.REQUIRE_LOGIN)
    }

    @Test
    fun `deleteReview - 구매후기 삭제 - ReviewInActiveUserException`() {
        val mId = MyPageReviewData.wmpMId
        val reviewSeq: BigInteger

        // 구매후기 등록
        getTbReview.apply {
            reviewMId = mId
            delYn = YnFlag.Const.N
        }.also {
            tbReviewRepository.save(it)
            reviewSeq = it.reviewSeq!!
        }

        // 현재 유저 정보 등록하지 않는다.

        mvc.perform(MockMvcRequestBuilders.delete("/{reviewSeq}/delete", reviewSeq)
                            .contentType(MediaType.APPLICATION_JSON)
                            .header(WmpHeaderKey.MID, mId))
                .andDo(MockMvcResultHandlers.print())
                .checkError(ResponseCode.INACTIVE_USER)
    }

    companion object {

        fun reviewModifyInfoResponseDocument(version: String, isApp: Boolean = false): ResponseFieldsSnippet {
            val appPart = if (isApp) {
                listOf(
                        fieldWithPath("data.contentDefaultMessage").description("내용 기본 메세지 (앱에서만 쓰임)"),
                        fieldWithPath("data.contentTitleMessage").description("내용 제목 (앱에서만 쓰임)"),
                        fieldWithPath("data.satisfactionMessage").description("상품만족도 메세지 (앱에서만 쓰임)"),
                        fieldWithPath("data.satisfactionScore").description("상품만족도 별점 메세지 (앱에서만 쓰임)"),
                        fieldWithPath("data.satisfactionScore[].content").description(""),
                        fieldWithPath("data.satisfactionScore[].text").description(""),
                        fieldWithPath("data.warning").description("작성시 유의사항 (앱에서만 쓰임)"),
                        fieldWithPath("data.warning.content").description(""),
                        fieldWithPath("data.warning.text").description("")
                )
            } else {
                listOf()
            }

            val surveyAppPart = if (isApp) {
                listOf(
                        fieldWithPath("data.survey.messageInfo").description("메세지 정보")
                                .optional().version(version).isNew(true),
                        fieldWithPath("data.survey.messageInfo.productQuestionTitle").description("상품질문 제목")
                                .optional().version(version).isNew(true),
                        fieldWithPath("data.survey.messageInfo.customerQuestionTitle").description("고객질문 제목")
                                .optional().version(version).isNew(true)
                )
            } else {
                listOf()
            }

            val surveyPart = when (version) {
                API_VERSION_2_0 -> listOf()
                API_VERSION_2_1 -> listOf(
                        fieldWithPath("data.survey").description("서베이 질문/응답 정보")
                                .version(API_VERSION_2_1).isNew(true),
                        fieldWithPath("data.survey.productQuestions[]").description("상품정보 질문")
                                .optional().version(API_VERSION_2_1).isNew(true),
                        fieldWithPath("data.survey.productQuestions[].questionSeq").description("질문 시퀀스")
                                .optional().version(API_VERSION_2_1).isNew(true),
                        fieldWithPath("data.survey.productQuestions[].priority").description("질문 순서")
                                .optional().version(API_VERSION_2_1).isNew(true),
                        fieldWithPath("data.survey.productQuestions[].answerType").description("응답 유형 = ['RATING', 'RADIO']")
                                .optional().version(API_VERSION_2_1).isNew(true),
                        fieldWithPath("data.survey.productQuestions[].name").description("질문명")
                                .optional().version(API_VERSION_2_1).isNew(true),
                        fieldWithPath("data.survey.productQuestions[].attrs[]").description("질문 속성 (객관식일 경우 사용)")
                                .optional().version(API_VERSION_2_1).isNew(true),
                        fieldWithPath("data.survey.productQuestions[].attrs[].attrSeq").description("질문 속성 시퀀스")
                                .optional().version(API_VERSION_2_1).isNew(true),
                        fieldWithPath("data.survey.productQuestions[].attrs[].itemValue").description("속성 값 (객관식일 경우 사용)")
                                .optional().version(API_VERSION_2_1).isNew(true),
                        fieldWithPath("data.survey.productQuestions[].answer").description("응답 정보 (구매후기 수정화면에서 노출)")
                                .optional().version(API_VERSION_2_1).isNew(true),
                        fieldWithPath("data.survey.productQuestions[].answer.chosenObjectiveAttrSeq").description(
                                "선택한 객관식 속성 시퀀스")
                                .optional().version(API_VERSION_2_1).isNew(true),
                        fieldWithPath("data.survey.productQuestions[].answer.ratingValue").description("별점 값")
                                .optional().version(API_VERSION_2_1).isNew(true),
                        fieldWithPath("data.survey.customerQuestions[]").description("고객정보 질문")
                                .optional().version(API_VERSION_2_1).isNew(true),
                        fieldWithPath("data.survey.customerQuestions[].questionSeq").description("질문 시퀀스")
                                .optional().version(API_VERSION_2_1).isNew(true),
                        fieldWithPath("data.survey.customerQuestions[].priority").description("질문 순서")
                                .optional().version(API_VERSION_2_1).isNew(true),
                        fieldWithPath("data.survey.customerQuestions[].answerType").description("응답 유형")
                                .optional().version(API_VERSION_2_1).isNew(true),
                        fieldWithPath("data.survey.customerQuestions[].name").description("질문명 ")
                                .optional().version(API_VERSION_2_1).isNew(true),
                        fieldWithPath("data.survey.customerQuestions[].attrs[]").description("질문 속성 (객관식일 경우 사용)")
                                .optional().version(API_VERSION_2_1).isNew(true),
                        fieldWithPath("data.survey.customerQuestions[].attrs[].attrSeq").description("질문 속성 시퀀스")
                                .optional().version(API_VERSION_2_1).isNew(true),
                        fieldWithPath("data.survey.customerQuestions[].attrs[].itemValue").description("속성 값 (객관식일 경우 사용)")
                                .optional().version(API_VERSION_2_1).isNew(true),
                        fieldWithPath("data.survey.customerQuestions[].attr").description("질문 속성 (주관식일 경우 사용)")
                                .optional().version(API_VERSION_2_1).isNew(true),
                        fieldWithPath("data.survey.customerQuestions[].attr.attrSeq").description("질문 속성 시퀀스")
                                .optional().version(API_VERSION_2_1).isNew(true),
                        fieldWithPath("data.survey.customerQuestions[].attr.itemUnit").description("단위 (주관식일 경우 사용)")
                                .optional().version(API_VERSION_2_1).isNew(true),
                        fieldWithPath("data.survey.customerQuestions[].attr.validRangeEnd").description("유효 범위 끝 (주관식일 경우 사용)")
                                .optional().version(API_VERSION_2_1).isNew(true),
                        fieldWithPath("data.survey.customerQuestions[].attr.validRangeStart").description("유효 범위 시작 (주관식일 경우 사용)")
                                .optional().version(API_VERSION_2_1).isNew(true),
                        fieldWithPath("data.survey.customerQuestions[].answer").description("응답 정보")
                                .optional().version(API_VERSION_2_1).isNew(true),
                        fieldWithPath("data.survey.customerQuestions[].answer.chosenObjectiveAttrSeq").description(
                                "선택한 객관식 속성 시퀀스")
                                .optional().version(API_VERSION_2_1).isNew(true),
                        fieldWithPath("data.survey.customerQuestions[].answer.inputValue").description("주관식 입력 값")
                                .optional().version(API_VERSION_2_1).isNew(true),
                        *surveyAppPart.toTypedArray()
                )
                API_VERSION_3_0 -> listOf()
                else            -> fail()
            }

            return responseFields(
                    fieldWithPath("data.productOption").description("상품옵션정보"),
                    fieldWithPath("data.productOption.optionName").description("옵션명"),
                    fieldWithPath("data.productOption.productName").description("상품명"),
                    fieldWithPath("data.productOption.productNo").description("상품번호"),
                    fieldWithPath("data.productOption.thumbnailUri").description("섬네일 이미지 주소"),
                    fieldWithPath("data.review").description("작성한 리뷰정보"),
                    fieldWithPath("data.review.reviewSeq").description("리뷰 시퀀스"),
                    fieldWithPath("data.review.satisfaction").description("상품 만족도"),
                    fieldWithPath("data.review.reviewContent").description("리뷰 내용"),
                    fieldWithPath("data.review.reviewImages").description("리뷰에 포함된 이미지 uri들"),
                    fieldWithPath("data.isBrandnewItemExperienceGroupTarget").description("신상체험단 상품 여부"),
                    fieldWithPath("data.isExposeReview").description("구매후기 노출 여부"),
                    *appPart.toTypedArray(),
                    *surveyPart.toTypedArray()
            )
        }

        fun reviewModifyRequestDocument(version: String): RequestFieldsSnippet? {
            val surveyAnswerPart = when (version) {
                API_VERSION_2_0 -> listOf()
                API_VERSION_2_1 ->
                    listOf(
                            fieldWithPath("surveyAnswers[]").description("서베이 응답값. 질문이 없을 경우, null로 전송.")
                                    .optional().type(JsonFieldType.ARRAY).version(API_VERSION_2_1).isNew(true),
                            fieldWithPath("surveyAnswers[].questionSeq").description("질문 시퀀스 값")
                                    .optional().type(JsonFieldType.NUMBER).version(API_VERSION_2_1).isNew(true),
                            fieldWithPath("surveyAnswers[].answer").description("응답 내용")
                                    .optional().type(JsonFieldType.OBJECT).version(API_VERSION_2_1).isNew(true),
                            fieldWithPath("surveyAnswers[].answer.chosenObjectiveAttrSeq").description("선택한 객관식 속성 시퀀스")
                                    .optional().type(JsonFieldType.NUMBER).version(API_VERSION_2_1).isNew(true),
                            fieldWithPath("surveyAnswers[].answer.inputValue").description("주관식 입력 값")
                                    .optional().type(JsonFieldType.NUMBER).version(API_VERSION_2_1).isNew(true),
                            fieldWithPath("surveyAnswers[].answer.ratingValue").description("별점 값")
                                    .optional().type(JsonFieldType.NUMBER).version(API_VERSION_2_1).isNew(true)
                    )
                API_VERSION_3_0 ->
                    listOf()
                else            -> fail()
            }

            return requestFields(
                    fieldWithPath("content").description("리뷰 내용"),
                    fieldWithPath("imageAttachSeqList[]").description("첨부 이미지 리스트"),
                    fieldWithPath("satisfaction").description("상품 만족도"),
                    *surveyAnswerPart.toTypedArray()
            )
        }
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
        tbViewCategorySmallRepository.save(getTbViewCategorySmall)
        tbViewCategoryMiddleRepository.save(getTbViewCategoryMiddle)
        tbViewCategoryLargeRepository.save(getTbViewCategoryLarge)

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
                            getTbSurveyQuestionAttrObjective.apply {
                                questionSeq = it.questionSeq!!
                                itemValue = "커요"
                            },
                            getTbSurveyQuestionAttrObjective.apply {
                                questionSeq = it.questionSeq!!
                                itemValue = "정사이즈에요"
                            },
                            getTbSurveyQuestionAttrObjective.apply {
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
                            getTbSurveyQuestionAttrObjective.apply {
                                questionSeq = it.questionSeq!!
                                itemValue = "44"
                            },
                            getTbSurveyQuestionAttrObjective.apply {
                                questionSeq = it.questionSeq!!
                                itemValue = "55"
                            },
                            getTbSurveyQuestionAttrObjective.apply {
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
        mvc.perform(RestDocumentationRequestBuilders.get("/${API_VERSION_2_1}/{reviewSeq}/modify/info", reviewSeq)
                            .header(WmpHeaderKey.MID, mId)
        )
                .andDo(MockMvcResultHandlers.print())
                .andExpect(matchers.status().isOk)
                .checkSize("survey.productQuestions", 2)
                .checkSize("survey.customerQuestions", 2)
                .andDo(document(
                        "review-modify-info-$API_VERSION_2_1",
                        requestHeaders(
                                headerWithName(WmpHeaderKey.MID).description("MID")
                        ),
                        pathParameters(
                                parameterWithName("reviewSeq").description("리뷰 시퀀스")
                        ),
                        reviewModifyInfoResponseDocument(API_VERSION_2_1)
                ))
    }

    @Test
    fun `v2_1 - modifyInfo - 첨부파일의 종류가 사진인 첨부파일 정보만 보여주어야 한다`() {
        val reviewSeq = setReviewData()

        val attachFileInfo = tbReviewAttachFileRepository.save(getTbReviewAttachFile.apply {
            this.reviewSeq = reviewSeq!!
        })

        tbReviewAttachFileRepository.save(getTbReviewAttachFile.apply {
            this.reviewSeq = reviewSeq!!
            attachUrl = "https://internal.example.com/00/aos_sample.mp4"
            attachType = AttachType.VOD.name
        })

        // then
        mvc.perform(RestDocumentationRequestBuilders.get("/${API_VERSION_2_1}/{reviewSeq}/modify/info", reviewSeq)
                            .header(WmpHeaderKey.MID, mId)
        )
                .andDo(MockMvcResultHandlers.print())
                .andExpect(matchers.status().isOk)
                .checkData("review.reviewSeq", reviewSeq!!.toInt())
                .checkSize("review.reviewImages", 1)
                .checkData("review.reviewImages[0].uri", attachFileInfo.attachUrl)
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
        tbViewCategorySmallRepository.save(getTbViewCategorySmall)
        tbViewCategoryMiddleRepository.save(getTbViewCategoryMiddle)
        tbViewCategoryLargeRepository.save(getTbViewCategoryLarge)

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
                            getTbSurveyQuestionAttrObjective.apply {
                                questionSeq = it.questionSeq!!
                                itemValue = "커요"
                            },
                            getTbSurveyQuestionAttrObjective.apply {
                                questionSeq = it.questionSeq!!
                                itemValue = "정사이즈에요"
                            },
                            getTbSurveyQuestionAttrObjective.apply {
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
                            getTbSurveyQuestionAttrObjective.apply {
                                questionSeq = it.questionSeq!!
                                itemValue = "44"
                            },
                            getTbSurveyQuestionAttrObjective.apply {
                                questionSeq = it.questionSeq!!
                                itemValue = "55"
                            },
                            getTbSurveyQuestionAttrObjective.apply {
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
        mvc.perform(RestDocumentationRequestBuilders.put("/$API_VERSION_2_1/{reviewSeq}/modify", reviewSeq)
                            .header(WmpHeaderKey.MID, mId)
                            .content(objectMapper.writeValueAsString(
                                    getReviewRequestSurveyAnswer.copy(
                                            surveyAnswers = surveyAnswers
                                    ))
                            )
                            .contentType(MediaType.APPLICATION_JSON)
        )
                .andDo(MockMvcResultHandlers.print())
                .andExpect(matchers.status().isOk)
                .checkData("isSuccess", true)
                .andDo(document(
                        "review-modify-$API_VERSION_2_1",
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

    @Test
    fun `v2_1 - modify - 리뷰 수정 시 첨부파일의 종류가 사진인 첨부파일만 삭제되어야 한다`() {
        val reviewSeq = setReviewData()

        val attachFileInfo1 = tbReviewAttachFileRepository.save(getTbReviewAttachFile.apply {
            this.reviewSeq = reviewSeq!!
        })

        val attachFileInfo2 = tbReviewAttachFileRepository.save(getTbReviewAttachFile.apply {
            this.reviewSeq = reviewSeq!!
            attachUrl = "https://internal.example.com/review/50/201911/25/6s9l7bieg5dsjkvc.png"
        })

        val attachFileInfo3 = tbReviewAttachFileRepository.save(getTbReviewAttachFile.apply {
            this.reviewSeq = reviewSeq!!
            attachUrl = "https://internal.example.com/00/aos_sample.mp4"
            attachType = AttachType.VOD.name
        })

        tbReviewRepository.save(tbReviewRepository.findByReviewSeq(reviewSeq)!!.apply {
            this.attachCount = 2
            this.attachVodCount = 1
        })

        // then
        mvc.perform(RestDocumentationRequestBuilders.put("/$API_VERSION_2_1/{reviewSeq}/modify", reviewSeq)
                            .header(WmpHeaderKey.MID, mId)
                            .content(objectMapper.writeValueAsString(
                                    getReviewRequest.copy(
                                            imageAttachSeqList = listOf(attachFileInfo2.attachSeq!!)
                                    ))
                            )
                            .contentType(MediaType.APPLICATION_JSON)
        )
                .andDo(MockMvcResultHandlers.print())
                .andExpect(matchers.status().isOk)
                .checkData("isSuccess", true)

        tbReviewAttachFileRepository.findByAttachSeq(attachFileInfo1.attachSeq!!).also {
            it!!.delYn = YnFlag.Const.Y
        }
        tbReviewAttachFileRepository.findByAttachSeq(attachFileInfo2.attachSeq!!).also {
            it!!.delYn = YnFlag.Const.N
        }
        tbReviewAttachFileRepository.findByAttachSeq(attachFileInfo3.attachSeq!!).also {
            it!!.delYn = YnFlag.Const.N
        }

        tbReviewRepository.findByReviewSeq(reviewSeq)!!.also {
            assertEquals(1, it.attachCount)
            assertEquals(1, it.attachVodCount)
        }

        tbReviewProdInfoRepository.findByProdNo(10001875.toBigInteger())!!.also {
            assertEquals(1, it.photoCount)
            assertEquals(1, it.vodCount)
        }
    }
}