package com.wemakeprice.review.`object`

import com.wemakeprice.review.DefaultObjectCreator
import com.wemakeprice.review.DefaultObjectCreator.getTbReview
import com.wemakeprice.review.DefaultObjectCreator.getTbReviewSurveyAnswer
import com.wemakeprice.review.DefaultObjectCreator.getTbSurveyQuestion
import com.wemakeprice.review.DefaultObjectCreator.getTbSurveyQuestionAttrObjective
import com.wemakeprice.review.DefaultObjectCreator.getTbSurveyQuestionAttrSubjective
import com.wemakeprice.review.DefaultObjectCreator.getTbSurveyQuestionCategoryMapping
import com.wemakeprice.review.DefaultObjectCreator.getTbUser
import com.wemakeprice.review.DefaultObjectCreator.getTbViewBasicMemberInfo
import com.wemakeprice.review.DefaultObjectCreator.getTbViewBasicProdInfo
import com.wemakeprice.review.DefaultObjectCreator.getTbViewCategoryDivide
import com.wemakeprice.review.DefaultObjectCreator.getTbViewOrderShippingInfo
import com.wemakeprice.review.common.constants.API_VERSION_2_0
import com.wemakeprice.review.common.constants.API_VERSION_2_1
import com.wemakeprice.review.dao.wmp_review.entity.TbReview
import com.wemakeprice.review.dao.wmp_review.repository.*
import com.wemakeprice.review.enums.SurveyInputType
import com.wemakeprice.review.enums.SurveyType
import com.wemakeprice.review.enums.YnFlag
import com.wemakeprice.review.isNew
import com.wemakeprice.review.lib.toDate
import com.wemakeprice.review.version
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.restdocs.payload.JsonFieldType
import org.springframework.restdocs.payload.PayloadDocumentation.fieldWithPath
import org.springframework.restdocs.payload.PayloadDocumentation.responseFields
import org.springframework.restdocs.payload.ResponseFieldsSnippet
import org.springframework.stereotype.Component
import java.math.BigInteger
import java.time.LocalDate
import kotlin.test.fail

@Component
class ReviewDetailTestUtil {

    @Autowired
    private lateinit var tbUserRepository: TbUserRepository

    @Autowired
    private lateinit var tbReviewRepository: TbReviewRepository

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
    private lateinit var tbSurveyQuestionAttrObjectiveRepository: TbSurveyQuestionAttrObjectiveRepository

    @Autowired
    private lateinit var tbSurveyQuestionAttrSubjectiveRepository: TbSurveyQuestionAttrSubjectiveRepository

    @Autowired
    private lateinit var tbUserRankingDailyRepository: TbUserRankingDailyRepository

    data class ReviewDetailDataSetupResult(
            val tbReview: TbReview
    )

    fun setupReviewDetailData(prodNo: BigInteger, exposeNameYn: String): ReviewDetailDataSetupResult {
        // 세카테고리 정보
        tbViewCategoryDivideRepository.save(
                getTbViewCategoryDivide.copy(
                        dcateCd = 1,
                        useYn = YnFlag.Const.Y,
                        dispYn = YnFlag.Const.Y
                )
        )

        // 서베이 상품 질문(선택) 맵핑
        val surveyQuestionProductObjective = tbSurveyQuestionRepository.save(
                getTbSurveyQuestion.copy(
                        typeCd = SurveyType.PRODUCT.code,
                        inputTypeCd = SurveyInputType.OBJECTIVE.code,
                        name = "사이즈",
                        managedName = "사이즈",
                        useYn = YnFlag.Const.Y
                )
        ).also { surveyQuestion ->
            tbSurveyQuestionCategoryMappingRepository.save(
                    getTbSurveyQuestionCategoryMapping.copy(
                            cateCd = 1,
                            questionSeq = surveyQuestion.questionSeq!!,
                            priority = 2
                    )
            )
        }

        // 서베이 상품 질문(별점) 맵핑
        val surveyQuestionProductRating = tbSurveyQuestionRepository.save(
                getTbSurveyQuestion.copy(
                        typeCd = SurveyType.PRODUCT.code,
                        inputTypeCd = SurveyInputType.RATING.code,
                        name = "만족도",
                        managedName = "만족도",
                        useYn = YnFlag.Const.Y
                )
        ).also { surveyQuestion ->
            tbSurveyQuestionCategoryMappingRepository.save(
                    getTbSurveyQuestionCategoryMapping.copy(
                            cateCd = 1,
                            questionSeq = surveyQuestion.questionSeq!!,
                            priority = 3
                    )
            )
        }

        // 서베이 고객 주관식 질문 맵핑
        val surveyQuestionCustomerSubjective = tbSurveyQuestionRepository.save(
                getTbSurveyQuestion.copy(
                        typeCd = SurveyType.CUSTOMER.code,
                        inputTypeCd = SurveyInputType.SUBJECTIVE.code,
                        name = "키",
                        managedName = "키",
                        useYn = YnFlag.Const.Y
                )
        ).also { surveyQuestion ->
            tbSurveyQuestionCategoryMappingRepository.save(
                    getTbSurveyQuestionCategoryMapping.copy(
                            cateCd = 1,
                            questionSeq = surveyQuestion.questionSeq!!,
                            priority = 1
                    )
            )
        }

        // 서베이 객관식 고객 질문 맵핑
        val surveyQuestionCustomerObjective = tbSurveyQuestionRepository.save(
                getTbSurveyQuestion.copy(
                        typeCd = SurveyType.CUSTOMER.code,
                        inputTypeCd = SurveyInputType.OBJECTIVE.code,
                        name = "허리 사이즈",
                        managedName = "허리 사이즈",
                        useYn = YnFlag.Const.Y
                )
        ).also { surveyQuestion ->
            tbSurveyQuestionCategoryMappingRepository.save(
                    getTbSurveyQuestionCategoryMapping.copy(
                            cateCd = 1,
                            questionSeq = surveyQuestion.questionSeq!!,
                            priority = 2
                    )
            )
        }

        // 사용하지 않음으로 설정된 서베이 고객 질문 맵핑
        val surveyQuestionCustomerUnused = tbSurveyQuestionRepository.save(
                getTbSurveyQuestion.copy(
                        typeCd = SurveyType.CUSTOMER.code,
                        inputTypeCd = SurveyInputType.SUBJECTIVE.code,
                        name = "사용안함",
                        managedName = "사용안함",
                        useYn = YnFlag.Const.N
                )
        ).also { surveyQuestion ->
            tbSurveyQuestionCategoryMappingRepository.save(
                    getTbSurveyQuestionCategoryMapping.copy(
                            cateCd = 1,
                            questionSeq = surveyQuestion.questionSeq!!,
                            priority = 1
                    )
            )
        }

        // 서베이 객관식 질문 속성
        val surveyQuestionAttrObjective = tbSurveyQuestionAttrObjectiveRepository.saveAll(
                listOf(
                        getTbSurveyQuestionAttrObjective.copy(
                                questionSeq = surveyQuestionProductObjective.questionSeq!!,
                                itemValue = "사이즈 응답 항목 1"
                        ),
                        getTbSurveyQuestionAttrObjective.copy(
                                questionSeq = surveyQuestionCustomerObjective.questionSeq!!,
                                itemValue = "30"
                        ),
                        getTbSurveyQuestionAttrObjective.copy(
                                questionSeq = surveyQuestionCustomerObjective.questionSeq!!,
                                itemValue = "32"
                        )
                )
        )

        // 서베이 주관식 질문 속성
        tbSurveyQuestionAttrSubjectiveRepository.saveAll(
                listOf(
                        getTbSurveyQuestionAttrSubjective.copy(
                                questionSeq = surveyQuestionCustomerSubjective.questionSeq!!,
                                itemUnit = "cm",
                                validRangeStart = 100,
                                validRangeEnd = 300
                        ),
                        getTbSurveyQuestionAttrSubjective.copy(
                                questionSeq = surveyQuestionCustomerUnused.questionSeq!!,
                                itemUnit = "cm",
                                validRangeStart = 100,
                                validRangeEnd = 300
                        )
                )
        )

        val tbViewBasicMemberInfo = tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo)

        tbUserRepository.save(getTbUser.apply {
            mId = tbViewBasicMemberInfo.mId
            this.exposeNameYn = exposeNameYn
        })

        val tbViewOrderShippingInfo = tbViewOrderShippingInfoRepository.save(
                getTbViewOrderShippingInfo.copy(
                        prodNo = prodNo
                )
        )
        val tbReview = tbReviewRepository.save(getTbReview.apply {
            this.prodNo = prodNo
            orderOptNo = tbViewOrderShippingInfo.orderOptNo
            reviewMId = tbViewBasicMemberInfo.mId
        })
        tbViewBasicProdInfoRepository.save(getTbViewBasicProdInfo.apply {
            this.prodNo = tbReview.prodNo
            this.dcateCd = 1 // 상품 세카테고리: 서베이 질문 맵핑과 연관
        })

        tbUserRankingDailyRepository.save(
                DefaultObjectCreator.getTbUserRankingDaily.copy(
                        rankingDate = LocalDate.now().toDate(),
                        mId = tbViewBasicMemberInfo.mId,
                        ranking = 500
                )
        )

        tbReview.also { review ->
            // 서베이 응답 등록
            tbReviewSurveyAnswerRepository.saveAll(
                    listOf(
                            // 상품 질문 객관식 응답
                            getTbReviewSurveyAnswer.copy(
                                    reviewSeq = review.reviewSeq!!,
                                    questionSeq = surveyQuestionProductObjective.questionSeq!!,
                                    chosenObjectiveAttrSeq = surveyQuestionAttrObjective[0].attrSeq
                            ),
                            // 고객 질문 객관식 응답
                            getTbReviewSurveyAnswer.copy(
                                    reviewSeq = review.reviewSeq!!,
                                    questionSeq = surveyQuestionCustomerObjective.questionSeq!!,
                                    chosenObjectiveAttrSeq = surveyQuestionAttrObjective[1].attrSeq
                            ),
                            // 주관식 응답
                            getTbReviewSurveyAnswer.copy(
                                    reviewSeq = review.reviewSeq!!,
                                    questionSeq = surveyQuestionCustomerSubjective.questionSeq!!,
                                    inputValue = 170
                            ),
                            // 주관식 응답
                            getTbReviewSurveyAnswer.copy(
                                    reviewSeq = review.reviewSeq!!,
                                    questionSeq = surveyQuestionCustomerUnused.questionSeq!!,
                                    inputValue = 170
                            ),
                            // 별점 응답
                            getTbReviewSurveyAnswer.copy(
                                    reviewSeq = review.reviewSeq!!,
                                    questionSeq = surveyQuestionProductRating.questionSeq!!,
                                    ratingValue = 4
                            )
                    )
            )
        }

        return ReviewDetailDataSetupResult(
                tbReview
        )
    }

    fun reviewDetailResponseDocument(version: String, isApp: Boolean = false): ResponseFieldsSnippet {
        val surveyAnswer = when (version) {
            API_VERSION_2_0 -> listOf()
            API_VERSION_2_1 -> listOf(
                    fieldWithPath("data.surveyAnswers").description("서베이 응답 정보")
                            .version(version).isNew(true),
                    fieldWithPath("data.surveyAnswers[].questionText").description("질문명")
                            .version(version).isNew(true),
                    fieldWithPath("data.surveyAnswers[].answerType")
                            .description("응답 유형 (RATING|TEXT)")
                            .version(version).isNew(true),
                    fieldWithPath("data.surveyAnswers[].answerRatingValue")
                            .description("RATING 응답 값")
                            .version(version).isNew(true),
                    fieldWithPath("data.surveyAnswers[].answerTextValue").description("TEXT 응답 값")
                            .version(version).isNew(true)
            )
            else            -> fail()
        }

        val appPart = if (isApp) {
            listOf(
                    fieldWithPath("data.helpfulMessage").description("도움됨 메세지"),
                    fieldWithPath("data.badgeViewInfo").description("배지 마우스 오버 중 보일 메세지들"),
                    fieldWithPath("data.badgeViewInfo.experienceGroupBadge").description(""),
                    fieldWithPath("data.badgeViewInfo.experienceGroupBadge[].uri").description(""),
                    fieldWithPath("data.badgeViewInfo.experienceGroupBadge[].width")
                            .description(""),
                    fieldWithPath("data.badgeViewInfo.experienceGroupBadge[].height")
                            .description(""),
                    fieldWithPath("data.badgeViewInfo.realNameBadge").description(""),
                    fieldWithPath("data.badgeViewInfo.userRankingBadge").description(""),
                    fieldWithPath("data.badgeViewInfo.brandnewItemExperienceGroupBadge[].uri")
                            .description(""),
                    fieldWithPath("data.badgeViewInfo.brandnewItemExperienceGroupBadge[].width")
                            .description(""),
                    fieldWithPath("data.badgeViewInfo.brandnewItemExperienceGroupBadge[].height")
                            .description("")
            )
        } else listOf()

        val badgeAppPart = if (isApp) {
            listOf(
                    fieldWithPath("data.review.badge.sortedBadge")
                            .description("(앱에서 사용) 순서가 보장된 배지"),
                    fieldWithPath("data.review.badge.sortedBadge[].badgeName").description("")
                            .optional().type(JsonFieldType.STRING),
                    fieldWithPath("data.review.badge.sortedBadge[].type").description("")
                            .optional().type(JsonFieldType.STRING),
                    fieldWithPath("data.review.badge.sortedBadge[].uri").description("")
                            .optional().type(JsonFieldType.STRING),
                    fieldWithPath("data.review.badge.sortedBadge[].width").description("")
                            .optional().type(JsonFieldType.STRING),
                    fieldWithPath("data.review.badge.sortedBadge[].height").description("")
                            .optional().type(JsonFieldType.STRING)
            )
        } else listOf()

        val badgePcPart = if (!isApp) {
            listOf(
                    fieldWithPath("data.review.badge.hasRealName")
                            .description("(PC 사용) 실명노출 배지 사용 여부")
            )
        } else listOf()

        return responseFields(
                *appPart.toTypedArray(),

                fieldWithPath("data.productOption").description("상품옵션정보"),
                fieldWithPath("data.productOption.optionName").description("옵션명"),
                fieldWithPath("data.productOption.productName").description("상품명"),
                fieldWithPath("data.productOption.productNo").description("상품번호"),
                fieldWithPath("data.productOption.thumbnailUri").description("섬네일 이미지 주소"),
                fieldWithPath("data.review").description("리뷰정보"),
                fieldWithPath("data.review.reviewSeq").description("리뷰 시퀀스"),
                fieldWithPath("data.review.productName").description("상품명"),
                fieldWithPath("data.review.optionName").description("옵션명"),
                fieldWithPath("data.review.userName").description("유저명(마스킹ID | 실명)"),
                fieldWithPath("data.review.profileImageUri").description("유저 이미지 uri"),
                fieldWithPath("data.review.satisfaction").description("상품 만족도"),
                fieldWithPath("data.review.reviewDate").description("리뷰 작성일"),
                fieldWithPath("data.review.badge").description("유저가 가진 배지들"),

                *badgeAppPart.toTypedArray(),
                *badgePcPart.toTypedArray(),

                fieldWithPath("data.review.badge.userRanking").description(""),
                fieldWithPath("data.review.reviewContent").description("리뷰 내용"),
                fieldWithPath("data.review.helpfulCount").description("도움된 회수"),
                fieldWithPath("data.review.reviewImages").description("리뷰에 포함된 이미지 uri들"),
                fieldWithPath("data.review.mId").description("암호화 된 리뷰어 m_id"),
                fieldWithPath("data.review.isWithdraw").description("탈퇴 여부"),
                fieldWithPath("data.review.isAdult").description("성인 상품 여부"),
                fieldWithPath("data.review.isMine").description("자신이 작성한 여부"),
                fieldWithPath("data.review.isBlind").description("블라인드 여부"),
                fieldWithPath("data.review.isHelpful").description("도움이 돼요 눌림 여부"),
                fieldWithPath("data.review.isReported").description("본인 신고 여부"),
                fieldWithPath("data.review.isUnhelpful").description("도움이 안돼요 눌림 여부"),
                fieldWithPath("data.isExposeReview").description("구매후기 노출 여부"),

                *surveyAnswer.toTypedArray()
        )
    }

}