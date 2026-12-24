package com.wemakeprice.review.`object`

import com.wemakeprice.review.DefaultObjectCreator
import com.wemakeprice.review.DefaultObjectCreator.getTbReviewSurveyAnswer
import com.wemakeprice.review.DefaultObjectCreator.getTbSurveyQuestion
import com.wemakeprice.review.DefaultObjectCreator.getTbSurveyQuestionAttrObjective
import com.wemakeprice.review.DefaultObjectCreator.getTbSurveyQuestionAttrSubjective
import com.wemakeprice.review.DefaultObjectCreator.getTbSurveyQuestionCategoryMapping
import com.wemakeprice.review.DefaultObjectCreator.getTbViewCategoryDivide
import com.wemakeprice.review.common.constants.API_VERSION_2_0
import com.wemakeprice.review.common.constants.API_VERSION_2_1
import com.wemakeprice.review.common.constants.API_VERSION_3_0
import com.wemakeprice.review.dao.wmp_review.entity.TbReview
import com.wemakeprice.review.dao.wmp_review.entity.TbSurveyQuestion
import com.wemakeprice.review.dao.wmp_review.entity.TbSurveyQuestionAttrObjective
import com.wemakeprice.review.dao.wmp_review.repository.*
import com.wemakeprice.review.enums.ExperienceGroupType
import com.wemakeprice.review.enums.SurveyInputType
import com.wemakeprice.review.enums.SurveyType
import com.wemakeprice.review.enums.YnFlag
import com.wemakeprice.review.isNew
import com.wemakeprice.review.lib.toDate
import com.wemakeprice.review.version
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.restdocs.payload.PayloadDocumentation.*
import org.springframework.restdocs.payload.RequestFieldsSnippet
import org.springframework.restdocs.payload.ResponseFieldsSnippet
import org.springframework.stereotype.Component
import java.math.BigInteger
import java.time.LocalDate
import kotlin.test.fail

@Component
class ReviewListTestUtil {

    @Autowired
    private lateinit var tbUserRepository: TbUserRepository

    @Autowired
    private lateinit var tbReviewRepository: TbReviewRepository

    @Autowired
    private lateinit var tbReviewProdInfoRepository: TbReviewProdInfoRepository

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

    data class ReviewListDataSetupResult(
            val tbReviews: List<TbReview>,
            val surveyQuestionCustomerSubjective: TbSurveyQuestion,
            val surveyQuestionCustomerObjective: TbSurveyQuestion,
            val surveyQuestionAttrObjective: List<TbSurveyQuestionAttrObjective>
    )

    fun reviewListDataSetup(prodNo: BigInteger): ReviewListDataSetupResult {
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
            add(DefaultObjectCreator.getTbReview.also {
                it.orderSatisfaction = 3
                tbReviewRepository.save(it)
            })
            add(DefaultObjectCreator.getTbReview.also {
                it.score = 130F
                it.orderSatisfaction = 5
                it.experienceGroupYn = YnFlag.Const.Y
                it.experienceGroupType = ExperienceGroupType.Constants.BRANDNEW_ITEM
                tbReviewRepository.save(it)
            })
            add(DefaultObjectCreator.getTbReview.also {
                it.orderSatisfaction = 4
                tbReviewRepository.save(it)
            })
            add(DefaultObjectCreator.getTbReview.also {
                it.orderSatisfaction = 5
                tbReviewRepository.save(it)
            })
            add(DefaultObjectCreator.getTbReview.also {
                it.orderSatisfaction = 4
                tbReviewRepository.save(it)
            })
            add(DefaultObjectCreator.getTbReview.also {
                it.orderSatisfaction = 5
                tbReviewRepository.save(it)
            })
        }.also { tbReviews ->
            // 서베이 응답 등록
            tbReviewSurveyAnswerRepository.saveAll(
                    listOf(
                            // 상품 질문 객관식 응답
                            getTbReviewSurveyAnswer.copy(
                                    reviewSeq = tbReviews[1].reviewSeq!!,
                                    questionSeq = surveyQuestionProductObjective.questionSeq!!,
                                    chosenObjectiveAttrSeq = surveyQuestionAttrObjective[0].attrSeq
                            ),
                            // 고객 질문 객관식 응답
                            getTbReviewSurveyAnswer.copy(
                                    reviewSeq = tbReviews[1].reviewSeq!!,
                                    questionSeq = surveyQuestionCustomerObjective.questionSeq!!,
                                    chosenObjectiveAttrSeq = surveyQuestionAttrObjective[1].attrSeq
                            ),
                            // 주관식 응답
                            getTbReviewSurveyAnswer.copy(
                                    reviewSeq = tbReviews[1].reviewSeq!!,
                                    questionSeq = surveyQuestionCustomerSubjective.questionSeq!!,
                                    inputValue = 170
                            ),
                            // 주관식 응답
                            getTbReviewSurveyAnswer.copy(
                                    reviewSeq = tbReviews[1].reviewSeq!!,
                                    questionSeq = surveyQuestionCustomerUnused.questionSeq!!,
                                    inputValue = 170
                            ),
                            // 별점 응답
                            getTbReviewSurveyAnswer.copy(
                                    reviewSeq = tbReviews[1].reviewSeq!!,
                                    questionSeq = surveyQuestionProductRating.questionSeq!!,
                                    ratingValue = 4
                            )
                    )
            )
        }

        tbUserRepository.save(DefaultObjectCreator.getTbUser.apply {
            mId = 1345895
        })
        tbViewBasicMemberInfoRepository.save(DefaultObjectCreator.getTbViewBasicMemberInfo.apply {
            mId = 1345895
        })
        tbReviewProdInfoRepository.save(DefaultObjectCreator.getTbReviewProdInfo.apply {
            this.prodNo = prodNo
        })
        tbViewBasicProdInfoRepository.save(DefaultObjectCreator.getTbViewBasicProdInfo.apply {
            this.prodNo = prodNo
            dcateCd = 1 // 상품 세카테고리: 서베이 질문 맵핑과 연관
        })
        tbReviewProdInfoRepository.save(DefaultObjectCreator.getTbReviewProdInfo.apply {
            this.prodNo = prodNo
            this.totalReviewCount = 6
        })

        tbUserRankingDailyRepository.save(
                DefaultObjectCreator.getTbUserRankingDaily.copy(rankingDate = LocalDate.now().toDate(),
                                                                mId = 1345895,
                                                                ranking = 10)
        )

        return ReviewListDataSetupResult(
                tbReviews,
                surveyQuestionCustomerSubjective,
                surveyQuestionCustomerObjective,
                surveyQuestionAttrObjective
        )
    }

    fun reviewListRequestDocument(version: String): RequestFieldsSnippet {
        if (version != API_VERSION_2_1) fail()

        return requestFields(
                fieldWithPath("page").description("페이지 번호").version(version).isNew(true),
                fieldWithPath("limit").description("리턴 개수(기본값: 10)").version(version)
                        .isNew(true).optional(),
                fieldWithPath("sortType").description("정렬 타입. 최신순: RECENTLY, 베스트순(기본값): BEST")
                        .version(version).isNew(true).optional(),
                fieldWithPath("viewScoreType")
                        .description("평점 조건 필터. 전체(기본값): TOTAL, 1점: SCORE1, 2점: SCORE2, 3점: SCORE3, 4점: SCORE4, 5점: SCORE5")
                        .version(version).isNew(true).optional(),
                fieldWithPath("surveySearchFilterParams[]").description("서베이 검색 핕터 목록")
                        .version(version).isNew(true),
                fieldWithPath("surveySearchFilterParams[].filterId").description("핕터 식별자")
                        .version(version).isNew(true),
                fieldWithPath("surveySearchFilterParams[].filterType")
                        .description("필터 유형. 나열: LIST, 범위 선택: RANGE")
                        .version(version).isNew(true),
                fieldWithPath("surveySearchFilterParams[].rangeStart")
                        .description("필터 유형이 RANGE 인 경우 범위 시작값")
                        .version(version).isNew(true),
                fieldWithPath("surveySearchFilterParams[].rangeEnd")
                        .description("필터 유형이 RANGE 인 경우 범위 종료값")
                        .version(version).isNew(true),
                fieldWithPath("surveySearchFilterParams[].valueIds")
                        .description("필터 유형이 LIST 인 경우 값 ID 목록")
                        .version(version).isNew(true)
        )
    }

    fun reviewListResponseDocument(version: String): ResponseFieldsSnippet {
        val surveyAnswer = when (version) {
            API_VERSION_2_0 -> listOf()
            API_VERSION_2_1 -> listOf(
                    fieldWithPath("data.reviews[].surveyAnswers[]").description("서베이 응답")
                            .version(version).isNew(true),
                    fieldWithPath("data.reviews[].surveyAnswers[].questionText").description("질문 텍스트")
                            .version(version).isNew(true),
                    fieldWithPath("data.reviews[].surveyAnswers[].answerType")
                            .description("응답 유형. 텍스트: TEXT, 별점: RATING").version(version).isNew(true),
                    fieldWithPath("data.reviews[].surveyAnswers[].answerTextValue")
                            .description("서베이 응답 텍스트. 응답 유형이 TEXT 인 경우").version(version).isNew(true),
                    fieldWithPath("data.reviews[].surveyAnswers[].answerRatingValue")
                            .description("서베이 응답 별점 값. 응답 유형이 RATING 인 경우").version(version).isNew(true)
            )
            API_VERSION_3_0 -> listOf()
            else            -> fail()
        }

        return responseFields(
                fieldWithPath("data.reviewCount").description("구매후기 개수"),
                fieldWithPath("data.reportedReviewCount").description("현재 유저가 신고한 리뷰 수"),
                fieldWithPath("data.photoReviewCount").description("포토후기 개수"),
                fieldWithPath("data.reviews[]").description("구매후기 목록"),
                fieldWithPath("data.reviews[].reviewSeq").description("구매후기 시퀀스"),
                fieldWithPath("data.reviews[].productName").description("상품명"),
                fieldWithPath("data.reviews[].optionName").description("옵션명"),
                fieldWithPath("data.reviews[].userName").description("유저명(마스킹ID or 실명)"),
                fieldWithPath("data.reviews[].profileImageUri").description("유저 프로필 이미지 URI"),
                fieldWithPath("data.reviews[].satisfaction").description("상품 만족도"),
                fieldWithPath("data.reviews[].reviewDate").description("구매후기 작성일"),
                fieldWithPath("data.reviews[].badge").description("유저가 가진 배지들"),
                fieldWithPath("data.reviews[].badge.hasRealName")
                        .description("(PC 사용) 실명노출 배지 사용 여부")
                        .optional(),
                fieldWithPath("data.reviews[].badge.userRanking")
                        .description("유저 랭킹 배지 (top1,top2 ... top10, top50, top100, top500, top1000)")
                        .optional(),
                fieldWithPath("data.reviews[].reviewContent").description("구매후기 내용"),
                fieldWithPath("data.reviews[].helpfulCount").description("도움된 횟수"),
                fieldWithPath("data.reviews[].reviewImages[]").description("구매후기에 포함된 이미지 URI 목록"),
                fieldWithPath("data.reviews[].mId").description("암호화된 작성자 MID"),
                fieldWithPath("data.reviews[].isAdult").description("성인 상품 여부"),
                fieldWithPath("data.reviews[].isWithdraw").description("탈퇴 여부"),
                fieldWithPath("data.reviews[].isMine").description("본인 구매후기 여부"),
                fieldWithPath("data.reviews[].isBlind").description("블라인드 여부"),
                fieldWithPath("data.reviews[].isUnhelpful").description("도움이 안돼요 눌림 여부"),
                fieldWithPath("data.reviews[].isHelpful").description("도움이 돼요 눌림 여부"),
                fieldWithPath("data.reviews[].isReported").description("본인 신고 여부"),

                *surveyAnswer.toTypedArray(),

                fieldWithPath("data.pagination").description("구매후기 페이지 정보"),
                fieldWithPath("data.pagination.blockStart").description("블럭 시작 번호"),
                fieldWithPath("data.pagination.blockEnd").description("블럭 끝 번호"),
                fieldWithPath("data.pagination.page").description("현재 페이지"),
                fieldWithPath("data.pagination.limit").description("페이지당 게시물 수"),
                fieldWithPath("data.pagination.totalCount").description("페이지당 게시물 수"),
                fieldWithPath("data.pagination.totalPage").description("전체 페이지 수")
        )
    }

}