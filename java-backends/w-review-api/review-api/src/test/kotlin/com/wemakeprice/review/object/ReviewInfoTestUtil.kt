package com.wemakeprice.review.`object`

import com.wemakeprice.review.DefaultObjectCreator.getTbReview
import com.wemakeprice.review.DefaultObjectCreator.getTbReviewAttachFile
import com.wemakeprice.review.DefaultObjectCreator.getTbReviewProdInfo
import com.wemakeprice.review.DefaultObjectCreator.getTbReviewProdInfoInherit
import com.wemakeprice.review.DefaultObjectCreator.getTbReviewSurveyAnswer
import com.wemakeprice.review.DefaultObjectCreator.getTbReviewSurveyObjectiveSummaryByProd
import com.wemakeprice.review.DefaultObjectCreator.getTbReviewSurveyRatingSummaryByProd
import com.wemakeprice.review.DefaultObjectCreator.getTbSurveyQuestion
import com.wemakeprice.review.DefaultObjectCreator.getTbSurveyQuestionAttrObjective
import com.wemakeprice.review.DefaultObjectCreator.getTbSurveyQuestionAttrSubjective
import com.wemakeprice.review.DefaultObjectCreator.getTbSurveyQuestionCategoryMapping
import com.wemakeprice.review.DefaultObjectCreator.getTbUser
import com.wemakeprice.review.DefaultObjectCreator.getTbUserRankingDaily
import com.wemakeprice.review.DefaultObjectCreator.getTbViewBasicMemberInfo
import com.wemakeprice.review.DefaultObjectCreator.getTbViewBasicProdInfo
import com.wemakeprice.review.DefaultObjectCreator.getTbViewCategoryDivide
import com.wemakeprice.review.common.constants.API_VERSION_2_0
import com.wemakeprice.review.common.constants.API_VERSION_2_1
import com.wemakeprice.review.common.constants.API_VERSION_3_0
import com.wemakeprice.review.dao.wmp_review.entity.TbReview
import com.wemakeprice.review.dao.wmp_review.entity.TbReviewAttachFile
import com.wemakeprice.review.dao.wmp_review.entity.TbSurveyQuestion
import com.wemakeprice.review.dao.wmp_review.repository.*
import com.wemakeprice.review.enums.SurveyInputType
import com.wemakeprice.review.enums.SurveyType
import com.wemakeprice.review.enums.YnFlag
import com.wemakeprice.review.isNew
import com.wemakeprice.review.lib.toDate
import com.wemakeprice.review.version
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.restdocs.payload.PayloadDocumentation.fieldWithPath
import org.springframework.restdocs.payload.PayloadDocumentation.responseFields
import org.springframework.restdocs.payload.ResponseFieldsSnippet
import org.springframework.stereotype.Component
import java.math.BigInteger
import java.time.LocalDate
import kotlin.test.fail

@Component
class ReviewInfoTestUtil {

    @Autowired
    private lateinit var tbUserRepository: TbUserRepository

    @Autowired
    private lateinit var tbReviewRepository: TbReviewRepository

    @Autowired
    private lateinit var tbReviewProdInfoRepository: TbReviewProdInfoRepository

    @Autowired
    private lateinit var tbReviewAttachFileRepository: TbReviewAttachFileRepository

    @Autowired
    private lateinit var tbReviewProdInfoInheritRepository: TbReviewProdInfoInheritRepository

    @Autowired
    private lateinit var tbViewBasicProdInfoRepository: TbViewBasicProdInfoRepository

    @Autowired
    private lateinit var tbViewBasicMemberInfoRepository: TbViewBasicMemberInfoRepository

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

    @Autowired
    private lateinit var tbReviewSurveyRatingSummaryByProdRepository: TbReviewSurveyRatingSummaryByProdRepository

    @Autowired
    private lateinit var tbReviewSurveyObjectiveSummaryByProdRepository: TbReviewSurveyObjectiveSummaryByProdRepository

    data class ReviewInfoTestDataSetupResult(
            val tbReviews: List<TbReview>,
            val surveyQuestionCustomerSubjective: TbSurveyQuestion,
            val surveyQuestionCustomerObjective: TbSurveyQuestion,
            val tbReviewAttachFiles: List<TbReviewAttachFile>
    )

    data class ReviewSnsInfoTestDataSetupResult(
            val tbReviews: List<TbReview>,
            val tbReviewAttachFiles: List<TbReviewAttachFile>
    )

    fun setupReviewInfoTestData(prodNo: BigInteger): ReviewInfoTestDataSetupResult {
        val prodNo2 = 1000.toBigInteger()
        val mId = 1345895L
        val mId2 = 1111L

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

        val tbReviews = mutableListOf<TbReview>().apply {
            add(getTbReview.also {
                it.attachCount = 3
                it.orderSatisfaction = 1
                it.reviewMId = mId2
                tbReviewRepository.save(it)
            })
            add(getTbReview.also {
                it.attachCount = 2
                it.orderSatisfaction = 1
                tbReviewRepository.save(it)
            })
            add(getTbReview.also {
                it.attachCount = 5
                it.orderSatisfaction = 3
                tbReviewRepository.save(it)
            })
            add(getTbReview.also {
                it.prodNo = prodNo2
                it.attachCount = 1
                it.orderSatisfaction = 4
                tbReviewRepository.save(it)
            })
        }.also { tbReviews ->
            // 서베이 응답 등록
            tbReviewSurveyAnswerRepository.saveAll(
                    listOf(
                            // 객관식 응답
                            getTbReviewSurveyAnswer.copy(
                                    prodNo = tbReviews[2].prodNo,
                                    reviewSeq = tbReviews[2].reviewSeq!!,
                                    questionSeq = surveyQuestionProductObjective.questionSeq!!,
                                    chosenObjectiveAttrSeq = surveyQuestionAttrObjective[0].attrSeq
                            ),
                            // 객관식 응답
                            getTbReviewSurveyAnswer.copy(
                                    prodNo = tbReviews[2].prodNo,
                                    reviewSeq = tbReviews[2].reviewSeq!!,
                                    questionSeq = surveyQuestionCustomerObjective.questionSeq!!,
                                    chosenObjectiveAttrSeq = surveyQuestionAttrObjective[1].attrSeq
                            ),
                            // 주관식 응답
                            getTbReviewSurveyAnswer.copy(
                                    prodNo = tbReviews[2].prodNo,
                                    reviewSeq = tbReviews[2].reviewSeq!!,
                                    questionSeq = surveyQuestionCustomerSubjective.questionSeq!!,
                                    inputValue = 170
                            ),
                            // 주관식 응답
                            getTbReviewSurveyAnswer.copy(
                                    prodNo = tbReviews[2].prodNo,
                                    reviewSeq = tbReviews[2].reviewSeq!!,
                                    questionSeq = surveyQuestionCustomerUnused.questionSeq!!,
                                    inputValue = 170
                            ),
                            // 별점 응답
                            getTbReviewSurveyAnswer.copy(
                                    prodNo = tbReviews[2].prodNo,
                                    reviewSeq = tbReviews[2].reviewSeq!!,
                                    questionSeq = surveyQuestionProductRating.questionSeq!!,
                                    ratingValue = 4
                            )
                    )
            )

            tbReviewSurveyObjectiveSummaryByProdRepository.save(
                    getTbReviewSurveyObjectiveSummaryByProd.copy(
                            prodNo = tbReviews[2].prodNo,
                            questionSeq = surveyQuestionProductObjective.questionSeq!!,
                            chosenObjectiveAttrSeq = surveyQuestionAttrObjective[0].attrSeq!!,
                            totalChosenCount = 30
                    )
            )

            tbReviewSurveyRatingSummaryByProdRepository.save(
                    getTbReviewSurveyRatingSummaryByProd.copy(
                            prodNo = tbReviews[2].prodNo,
                            questionSeq = surveyQuestionProductRating.questionSeq!!,
                            ratingValue = 3,
                            totalRatingCount = 33
                    )
            )
        }

        val tbReviewAttachFiles = mutableListOf<TbReviewAttachFile>().apply {
            add(getTbReviewAttachFile.also {
                it.reviewSeq = tbReviews[0].reviewSeq!!
                it.sortNo = 1
                tbReviewAttachFileRepository.save(it)
            })
            add(getTbReviewAttachFile.also {
                it.reviewSeq = tbReviews[0].reviewSeq!!
                it.sortNo = 2
                it.delYn = YnFlag.Const.Y
                tbReviewAttachFileRepository.save(it)
            })
            add(getTbReviewAttachFile.also {
                it.reviewSeq = tbReviews[1].reviewSeq!!
                it.sortNo = 1
                tbReviewAttachFileRepository.save(it)
            })
            add(getTbReviewAttachFile.also {
                it.reviewSeq = tbReviews[0].reviewSeq!!
                it.sortNo = 2
                tbReviewAttachFileRepository.save(it)
            })
            add(getTbReviewAttachFile.also {
                it.reviewSeq = tbReviews[1].reviewSeq!!
                it.sortNo = 2
                tbReviewAttachFileRepository.save(it)
            })
            add(getTbReviewAttachFile.also {
                it.reviewSeq = tbReviews[2].reviewSeq!!
                it.sortNo = 1
                tbReviewAttachFileRepository.save(it)
            })
            add(getTbReviewAttachFile.also {
                it.reviewSeq = tbReviews[2].reviewSeq!!
                it.sortNo = 2
                tbReviewAttachFileRepository.save(it)
            })
            add(getTbReviewAttachFile.also {
                it.reviewSeq = tbReviews[3].reviewSeq!!
                it.sortNo = 1
                tbReviewAttachFileRepository.save(it)
            })
        }

        tbReviewProdInfoRepository.save(getTbReviewProdInfo.apply {
            this.prodNo = prodNo
            photoCount = 6
            totalReviewCount = 3
            orderTotalPoint = 5
        })
        tbReviewProdInfoRepository.save(getTbReviewProdInfo.apply {
            this.prodNo = prodNo2
            photoCount = 1
            totalReviewCount = 1
            orderTotalPoint = 4
        })
        tbViewBasicProdInfoRepository.save(getTbViewBasicProdInfo.apply {
            this.prodNo = prodNo
            dealId = 10000
            optionId = 300
            dcateCd = 1 // 상품 세카테고리: 서베이 질문 맵핑과 연관
        })

        tbUserRepository.save(getTbUser.apply {
            this.mId = mId
        })
        tbUserRepository.save(getTbUser.apply {
            this.mId = mId2
        })
        tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo.apply {
            this.mId = mId
        })
        tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo.apply {
            this.mId = mId2
        })
        tbReviewProdInfoInheritRepository.save(getTbReviewProdInfoInherit.apply {
            this.prodNo = prodNo
        })

        tbUserRankingDailyRepository.save(
                getTbUserRankingDaily.copy(rankingDate = LocalDate.now().toDate(), mId = mId2, ranking = 10)
        )

        return ReviewInfoTestDataSetupResult(
                tbReviews,
                surveyQuestionCustomerSubjective,
                surveyQuestionCustomerObjective,
                tbReviewAttachFiles
        )
    }

    fun reviewInfoResponseDocument(version: String): ResponseFieldsSnippet {
        val surveyAnswer = when (version) {
            API_VERSION_2_0 -> listOf()
            API_VERSION_2_1 -> listOf(
                    fieldWithPath("data.reviewList.reviews[].surveyAnswers[]").description("서베이 응답")
                            .version(version).isNew(true),
                    fieldWithPath("data.reviewList.reviews[].surveyAnswers[].questionText")
                            .description("질문 텍스트")
                            .version(version).isNew(true),
                    fieldWithPath("data.reviewList.reviews[].surveyAnswers[].answerType")
                            .description("응답 유형. 텍스트: TEXT, 별점: RATING")
                            .version(version).isNew(true),
                    fieldWithPath("data.reviewList.reviews[].surveyAnswers[].answerTextValue")
                            .description("서베이 응답 텍스트. 응답 유형이 TEXT 인 경우")
                            .version(version).isNew(true),
                    fieldWithPath("data.reviewList.reviews[].surveyAnswers[].answerRatingValue")
                            .description("서베이 응답 별점 값. 응답 유형이 RATING 인 경우")
                            .version(version).isNew(true)
            )

            API_VERSION_3_0 -> listOf()
            else            -> fail()
        }

        val surveySummary = when (version) {
            API_VERSION_2_0 -> listOf()
            API_VERSION_2_1 -> listOf(
                    fieldWithPath("data.surveySummary")
                            .description("서베이 요약").version(API_VERSION_2_1).isNew(true),

                    fieldWithPath("data.surveySummary.highLevelSummaries[]").description("상위 요약 정보")
                            .version(API_VERSION_2_1).isNew(true),
                    fieldWithPath("data.surveySummary.highLevelSummaries[].questionText")
                            .description("질문 텍스트")
                            .version(API_VERSION_2_1).isNew(true),
                    fieldWithPath("data.surveySummary.highLevelSummaries[].answerType")
                            .description("응답 유형. 텍스트: TEXT, 별점: RATING")
                            .version(API_VERSION_2_1).isNew(true),
                    fieldWithPath("data.surveySummary.highLevelSummaries[].answerTextValue")
                            .description("서베이 응답 텍스트. 응답 유형이 TEXT 인 경우")
                            .version(API_VERSION_2_1).isNew(true),
                    fieldWithPath("data.surveySummary.highLevelSummaries[].answerTextPct")
                            .description("응답률. 응답 유형이 TEXT 인 경우")
                            .version(API_VERSION_2_1).isNew(true),
                    fieldWithPath("data.surveySummary.highLevelSummaries[].answerRatingValue")
                            .description("서베이 응답 평균 별점 값. 응답 유형이 RATING 인 경우")
                            .version(API_VERSION_2_1).isNew(true),

                    fieldWithPath("data.surveySummary.lowLevelSummaries[]").description("하위 요약 정보")
                            .version(API_VERSION_2_1).isNew(true),
                    fieldWithPath("data.surveySummary.lowLevelSummaries[].questionText")
                            .description("질문 텍스트")
                            .version(API_VERSION_2_1).isNew(true),

                    fieldWithPath("data.surveySummary.lowLevelSummaries[].answers[]").description("선택 응답 목록")
                            .version(API_VERSION_2_1).isNew(true),
                    fieldWithPath("data.surveySummary.lowLevelSummaries[].answers[].answerType").description(
                            "응답 유형. 텍스트: TEXT, 별점: RATING").version(API_VERSION_2_1).isNew(true),
                    fieldWithPath("data.surveySummary.lowLevelSummaries[].answers[].answerTextValue")
                            .description(
                                    "서베이 응답 텍스트. 응답 유형이 TEXT 인 경우").version(API_VERSION_2_1).isNew(true),
                    fieldWithPath("data.surveySummary.lowLevelSummaries[].answers[].answerTextPct")
                            .description(
                                    "응답률. 응답 유형이 TEXT 인 경우").version(API_VERSION_2_1).isNew(true),
                    fieldWithPath("data.surveySummary.lowLevelSummaries[].answers[].answerRatingValue")
                            .description(
                                    "서베이 응답 평균 별점 값. 응답 유형이 RATING 인 경우").version(API_VERSION_2_1).isNew(true),
                    fieldWithPath("data.surveySummary.lowLevelSummaries[].answers[].isMax")
                            .description(
                                    "최대 응답을 받은 응답인지 여부").version(API_VERSION_2_1).isNew(true)
            )

            API_VERSION_3_0 -> listOf()
            else            -> fail()
        }

        val surveyFilterList = when (version) {
            API_VERSION_2_0 -> listOf()
            API_VERSION_2_1 -> listOf(
                    fieldWithPath("data.reviewListFilter")
                            .description("구매후기 목록 필터").version(API_VERSION_2_1)
                            .isNew(true),

                    fieldWithPath("data.reviewListFilter.surveySearchFilters[]")
                            .description("서베이 필터 목록").version(API_VERSION_2_1).isNew(true),
                    fieldWithPath("data.reviewListFilter.surveySearchFilters[].filterId")
                            .description("핕터 식별자").version(API_VERSION_2_1).isNew(true),
                    fieldWithPath("data.reviewListFilter.surveySearchFilters[].filterText")
                            .description("핕터 텍스트").version(API_VERSION_2_1).isNew(true),
                    fieldWithPath("data.reviewListFilter.surveySearchFilters[].filterType")
                            .description("필터 유형. 목록: LIST, 범위: RANGE").version(API_VERSION_2_1).isNew(true),
                    fieldWithPath("data.reviewListFilter.surveySearchFilters[].rangeStart")
                            .description("필터 유형이 RANGE 인 경우 정수 범위 시작값").version(API_VERSION_2_1).isNew(true),
                    fieldWithPath("data.reviewListFilter.surveySearchFilters[].rangeEnd")
                            .description("필터 유형이 RANGE 인 경우 정수 범위 종료값").version(API_VERSION_2_1).isNew(true),
                    fieldWithPath("data.reviewListFilter.surveySearchFilters[].rangeStep")
                            .description("필터 유형이 RANGE 인 경우 정수 범위 스텝값").version(API_VERSION_2_1).isNew(true),
                    fieldWithPath("data.reviewListFilter.surveySearchFilters[].rangeUnit")
                            .description("필터 유형이 RANGE 인 경우 단위").version(API_VERSION_2_1).isNew(true),
                    fieldWithPath("data.reviewListFilter.surveySearchFilters[].values[]")
                            .description("필터 유형이 LIST 인 경우 값 목록").version(API_VERSION_2_1).isNew(true),
                    fieldWithPath("data.reviewListFilter.surveySearchFilters[].values[].id")
                            .description("필터 유형이 LIST 인 경우 값에 대한 식별자").version(API_VERSION_2_1).isNew(true),
                    fieldWithPath("data.reviewListFilter.surveySearchFilters[].values[].value")
                            .description("필터 유형이 LIST 인 경우 필터링 가능한 값").version(API_VERSION_2_1).isNew(true)
            )

            API_VERSION_3_0 -> listOf()
            else            -> fail()
        }

        return responseFields(
                fieldWithPath("data.legacyReviewCount").description("레거시 구매후기 개수"),
                fieldWithPath("data.isExposeReview").description("구매후기 노출 여부").optional(),
                fieldWithPath("data.isExposeLegacyReview").description("레거시 구매후기 노출 여부")
                        .optional(),
                fieldWithPath("data.satisfactionRate").description("상품만족도 평균 및 비율"),
                fieldWithPath("data.satisfactionRate.satisfaction").description("상품 만족도 평균"),
                fieldWithPath("data.satisfactionRate.rateItems").description("상품 만족도 비율"),
                fieldWithPath("data.satisfactionRate.rateItems[].itemName").description("만족도 항목"),
                fieldWithPath("data.satisfactionRate.rateItems[].percentage")
                        .description("만족도 항목의 비율"),
                fieldWithPath("data.photoReviewList").description("포토후기"),
                fieldWithPath("data.photoReviewList.photoReviewCount").description("포토후기 개수"),
                fieldWithPath("data.photoReviewList.photoReviewImages").description("포토후기 이미지 목록"),
                fieldWithPath("data.photoReviewList.photoReviewImages[].attachSeq")
                        .description("첨부파일 시퀀스"),
                fieldWithPath("data.photoReviewList.photoReviewImages[].reviewSeq")
                        .description("구매후기 시퀀스"),
                fieldWithPath("data.photoReviewList.photoReviewImages[].profileImageUri")
                        .description("유저 이미지 uri"),
                fieldWithPath("data.photoReviewList.photoReviewImages[].userName")
                        .description("유저명(마스킹ID or 실명)"),
                fieldWithPath("data.photoReviewList.photoReviewImages[].uri")
                        .description("이미지 URI"),
                fieldWithPath("data.photoReviewList.photoReviewImages[].width")
                        .description("이미지 넓이"),
                fieldWithPath("data.photoReviewList.photoReviewImages[].height")
                        .description("이미지 높이"),
                fieldWithPath("data.photoReviewList.photoReviewImages[].isWithdraw")
                        .description("탈퇴 여부"),
                fieldWithPath("data.photoReviewList.photoReviewImages[].mId")
                        .description("암호화 된 작성자 MID"),
                fieldWithPath("data.photoReviewList.photoReviewImages[].isMine")
                        .description("본인 구매후기 여부")
                        .optional(),
                fieldWithPath("data.photoReviewList.pagination").description("포토후기 페이지 정보"),
                fieldWithPath("data.photoReviewList.pagination.blockStart")
                        .description("블럭 시작 번호"),
                fieldWithPath("data.photoReviewList.pagination.blockEnd").description("블럭 끝 번호"),
                fieldWithPath("data.photoReviewList.pagination.page").description("현재 페이지"),
                fieldWithPath("data.photoReviewList.pagination.limit").description("페이지당 게시물 수"),
                fieldWithPath("data.photoReviewList.pagination.totalCount")
                        .description("페이지당 게시물 수"),
                fieldWithPath("data.photoReviewList.pagination.totalPage").description("전체 페이지 수"),
                fieldWithPath("data.reviewList").description("구매후기 목록"),
                fieldWithPath("data.reviewList.reviewCount").description("구매후기 개수"),
                fieldWithPath("data.reviewList.reportedReviewCount").description("현재 유저가 신고한 리뷰 수"),
                fieldWithPath("data.reviewList.photoReviewCount").description("포토후기 개수"),
                fieldWithPath("data.reviewList.reviews").description("상품에 포함된 구매후기 목록"),
                fieldWithPath("data.reviewList.reviews[].reviewSeq").description("구매후기 시퀀스"),
                fieldWithPath("data.reviewList.reviews[].productName").description("상품명"),
                fieldWithPath("data.reviewList.reviews[].optionName").description("옵션명"),
                fieldWithPath("data.reviewList.reviews[].userName")
                        .description("유저명(마스킹ID or 실명)"),
                fieldWithPath("data.reviewList.reviews[].profileImageUri")
                        .description("유저 이미지 URI"),
                fieldWithPath("data.reviewList.reviews[].satisfaction").description("상품 만족도"),
                fieldWithPath("data.reviewList.reviews[].reviewDate").description("구매후기 작성일"),
                fieldWithPath("data.reviewList.reviews[].badge").description("유저가 가진 배지들"),
                fieldWithPath("data.reviewList.reviews[].badge.hasRealName")
                        .description("(PC 사용) 실명노출 배지 사용 여부")
                        .optional(),
                fieldWithPath("data.reviewList.reviews[].badge.userRanking")
                        .description("유저 랭킹 배지 (top1,top2 ... top10, top50, top100, top500, top1000)")
                        .optional(),
                fieldWithPath("data.reviewList.reviews[].reviewContent").description("구매후기 내용"),
                fieldWithPath("data.reviewList.reviews[].helpfulCount").description("도움된 횟수"),
                fieldWithPath("data.reviewList.reviews[].reviewImages")
                        .description("구매후기에 포함된 이미지 URI 목록"),
                fieldWithPath("data.reviewList.reviews[].reviewImages[].attachSeq")
                        .description("첨부파일 시퀀스"),
                fieldWithPath("data.reviewList.reviews[].reviewImages[].sortNo")
                        .description("정렬 순번"),
                fieldWithPath("data.reviewList.reviews[].reviewImages[].uri")
                        .description("이미지 URI"),
                fieldWithPath("data.reviewList.reviews[].reviewImages[].width")
                        .description("이미지 넓이"),
                fieldWithPath("data.reviewList.reviews[].reviewImages[].height")
                        .description("이미지 높이"),
                fieldWithPath("data.reviewList.reviews[].isUnhelpful")
                        .description("도움이 안돼요 눌림 여부"),
                fieldWithPath("data.reviewList.reviews[].isHelpful").description("도움이 돼요 눌림 여부"),
                fieldWithPath("data.reviewList.reviews[].isReported").description("본인 신고 여부"),
                fieldWithPath("data.reviewList.reviews[].isWithdraw").description("탈퇴 여부"),
                fieldWithPath("data.reviewList.reviews[].isMine").description("자신이 작성한 여부"),
                fieldWithPath("data.reviewList.reviews[].mId").description("암호화 된 구매후기 작성자 MID"),
                fieldWithPath("data.reviewList.reviews[].isAdult").description("성인 상품 여부"),
                fieldWithPath("data.reviewList.reviews[].isBlind").description("블라인드 여부"),

                *surveyAnswer.toTypedArray(),

                fieldWithPath("data.reviewList.pagination").description("구매후기 페이지 정보"),
                fieldWithPath("data.reviewList.pagination.blockStart").description("블럭 시작 번호"),
                fieldWithPath("data.reviewList.pagination.blockEnd").description("블럭 끝 번호"),
                fieldWithPath("data.reviewList.pagination.page").description("현재 페이지"),
                fieldWithPath("data.reviewList.pagination.limit").description("페이지당 게시물 수"),
                fieldWithPath("data.reviewList.pagination.totalCount").description("페이지당 게시물 수"),
                fieldWithPath("data.reviewList.pagination.totalPage").description("전체 페이지 수"),

                *surveySummary.toTypedArray(),
                *surveyFilterList.toTypedArray()
        )
    }

}