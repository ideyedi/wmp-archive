package com.wemakeprice.review.api.survey

import com.nhaarman.mockitokotlin2.whenever
import com.wemakeprice.review.DefaultObjectCreator
import com.wemakeprice.review.abstracts.ReviewTestAbstract
import com.wemakeprice.review.api.survey.dto.SurveyTypes
import com.wemakeprice.review.config.RedisCacheConfig
import com.wemakeprice.review.config.SurveyConfig
import com.wemakeprice.review.dao.wmp_review.entity.custom.SurveyAnswerObjectiveSummary
import com.wemakeprice.review.dao.wmp_review.entity.custom.SurveyAnswerRatingSummary
import com.wemakeprice.review.dao.wmp_review.repository.*
import com.wemakeprice.review.enums.SurveyInputType
import com.wemakeprice.review.enums.SurveyType
import com.wemakeprice.review.enums.YnFlag
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.mock.mockito.MockBean
import org.springframework.data.redis.cache.RedisCacheManager
import java.math.BigInteger
import kotlin.test.assertEquals
import kotlin.test.fail

class SurveyServiceTest : ReviewTestAbstract() {

    @Autowired
    lateinit var tbViewBasicProdInfoRepository: TbViewBasicProdInfoRepository

    @Autowired
    lateinit var tbReviewRepository: TbReviewRepository

    @Autowired
    lateinit var tbSurveyQuestionRepository: TbSurveyQuestionRepository

    @Autowired
    lateinit var tbReviewSurveyAnswerRepository: TbReviewSurveyAnswerRepository

    @Autowired
    lateinit var tbReviewSurveyObjectiveSummaryByProdRepository: TbReviewSurveyObjectiveSummaryByProdRepository

    @Autowired
    lateinit var tbReviewSurveyRatingSummaryByProdRepository: TbReviewSurveyRatingSummaryByProdRepository

    @Autowired
    lateinit var tbViewCategoryLargeRepository: TbViewCategoryLargeRepository

    @Autowired
    lateinit var tbViewCategoryMiddleRepository: TbViewCategoryMiddleRepository

    @Autowired
    lateinit var tbViewCategorySmallRepository: TbViewCategorySmallRepository

    @Autowired
    lateinit var tbViewCategoryDivideRepository: TbViewCategoryDivideRepository

    @Autowired
    lateinit var tbSurveyQuestionCategoryMappingRepository: TbSurveyQuestionCategoryMappingRepository

    @Autowired
    lateinit var tbSurveyQuestionAttrSubjectiveRepository: TbSurveyQuestionAttrSubjectiveRepository

    @Autowired
    lateinit var tbSurveyQuestionAttrObjectiveRepository: TbSurveyQuestionAttrObjectiveRepository

    @Autowired
    lateinit var surveyService: SurveyService

    @Autowired
    private lateinit var redisCacheManager: RedisCacheManager

    @MockBean
    @Autowired
    private lateinit var surveyConfig: SurveyConfig

    @Before
    fun setUp() {
        cleanUp()
    }

    @After
    fun tearDown() {
        cleanUp()
    }

    fun cleanUp() {
        listOf(
                tbViewBasicProdInfoRepository,
                tbReviewRepository,
                tbSurveyQuestionRepository,
                tbReviewSurveyAnswerRepository,
                tbReviewSurveyObjectiveSummaryByProdRepository,
                tbReviewSurveyRatingSummaryByProdRepository,
                tbViewCategoryLargeRepository,
                tbViewCategoryMiddleRepository,
                tbViewCategorySmallRepository,
                tbViewCategoryDivideRepository,
                tbSurveyQuestionCategoryMappingRepository,
                tbSurveyQuestionAttrSubjectiveRepository,
                tbSurveyQuestionAttrObjectiveRepository
        ).forEach {
            it.deleteAllInBatch()
        }
        clearAllCache()
    }

    fun clearAllCache() {
        redisCacheManager.getCache(RedisCacheConfig.SURVEY_SEARCH_FILTERS_CACHE_KEY)?.clear()
        redisCacheManager.getCache(RedisCacheConfig.SURVEY_SUMMARIES_CACHE_KEY)?.clear()
        redisCacheManager.getCache(RedisCacheConfig.SURVEY_ANSWERS_CACHE_KEY)?.clear()
        redisCacheManager.getCache(RedisCacheConfig.SURVEY_MAPPED_CATE_CDS_CACHE_KEY)?.clear()
    }

    fun setupSurveyData(prodNo: BigInteger, dcateCd: Long) {
        // 세카테고리 정보
        tbViewCategoryDivideRepository.save(
                DefaultObjectCreator.getTbViewCategoryDivide.copy(
                        dcateCd = dcateCd,
                        useYn = YnFlag.Const.Y,
                        dispYn = YnFlag.Const.Y
                )
        )

        // 서베이 상품 질문(선택) 맵핑
        val surveyQuestionProductObjective = tbSurveyQuestionRepository.save(
                DefaultObjectCreator.getTbSurveyQuestion.copy(
                        typeCd = SurveyType.PRODUCT.code,
                        inputTypeCd = SurveyInputType.OBJECTIVE.code,
                        name = "사이즈",
                        managedName = "사이즈",
                        useYn = YnFlag.Const.Y
                )
        ).also { surveyQuestion ->
            tbSurveyQuestionCategoryMappingRepository.save(
                    DefaultObjectCreator.getTbSurveyQuestionCategoryMapping.copy(
                            cateCd = dcateCd,
                            questionSeq = surveyQuestion.questionSeq!!,
                            priority = 2
                    )
            )
        }

        // 서베이 상품 질문(별점) 맵핑
        val surveyQuestionProductRating = tbSurveyQuestionRepository.save(
                DefaultObjectCreator.getTbSurveyQuestion.copy(
                        typeCd = SurveyType.PRODUCT.code,
                        inputTypeCd = SurveyInputType.RATING.code,
                        name = "만족도",
                        managedName = "만족도",
                        useYn = YnFlag.Const.Y
                )
        ).also { surveyQuestion ->
            tbSurveyQuestionCategoryMappingRepository.save(
                    DefaultObjectCreator.getTbSurveyQuestionCategoryMapping.copy(
                            cateCd = dcateCd,
                            questionSeq = surveyQuestion.questionSeq!!,
                            priority = 3
                    )
            )
        }

        // 서베이 고객 주관식 질문 맵핑
        val surveyQuestionCustomerSubjective = tbSurveyQuestionRepository.save(
                DefaultObjectCreator.getTbSurveyQuestion.copy(
                        typeCd = SurveyType.CUSTOMER.code,
                        inputTypeCd = SurveyInputType.SUBJECTIVE.code,
                        name = "키",
                        managedName = "키",
                        useYn = YnFlag.Const.Y
                )
        ).also { surveyQuestion ->
            tbSurveyQuestionCategoryMappingRepository.save(
                    DefaultObjectCreator.getTbSurveyQuestionCategoryMapping.copy(
                            cateCd = dcateCd,
                            questionSeq = surveyQuestion.questionSeq!!,
                            priority = 1
                    )
            )
        }

        // 서베이 객관식 고객 질문 맵핑
        val surveyQuestionCustomerObjective = tbSurveyQuestionRepository.save(
                DefaultObjectCreator.getTbSurveyQuestion.copy(
                        typeCd = SurveyType.CUSTOMER.code,
                        inputTypeCd = SurveyInputType.OBJECTIVE.code,
                        name = "허리 사이즈",
                        managedName = "허리 사이즈",
                        useYn = YnFlag.Const.Y
                )
        ).also { surveyQuestion ->
            tbSurveyQuestionCategoryMappingRepository.save(
                    DefaultObjectCreator.getTbSurveyQuestionCategoryMapping.copy(
                            cateCd = dcateCd,
                            questionSeq = surveyQuestion.questionSeq!!,
                            priority = 2
                    )
            )
        }

        // 사용하지 않음으로 설정된 서베이 고객 질문 맵핑
        val surveyQuestionCustomerUnused = tbSurveyQuestionRepository.save(
                DefaultObjectCreator.getTbSurveyQuestion.copy(
                        typeCd = SurveyType.CUSTOMER.code,
                        inputTypeCd = SurveyInputType.SUBJECTIVE.code,
                        name = "사용안함",
                        managedName = "사용안함",
                        useYn = YnFlag.Const.N
                )
        ).also { surveyQuestion ->
            tbSurveyQuestionCategoryMappingRepository.save(
                    DefaultObjectCreator.getTbSurveyQuestionCategoryMapping.copy(
                            cateCd = dcateCd,
                            questionSeq = surveyQuestion.questionSeq!!,
                            priority = 1
                    )
            )
        }

        // 서베이 객관식 질문 속성
        val surveyQuestionAttrObjective = tbSurveyQuestionAttrObjectiveRepository.saveAll(
                listOf(
                        DefaultObjectCreator.getTbSurveyQuestionAttrObjective.copy(
                                questionSeq = surveyQuestionProductObjective.questionSeq!!,
                                itemValue = "사이즈 응답 항목 1"
                        ),
                        DefaultObjectCreator.getTbSurveyQuestionAttrObjective.copy(
                                questionSeq = surveyQuestionCustomerObjective.questionSeq!!,
                                itemValue = "30"
                        ),
                        DefaultObjectCreator.getTbSurveyQuestionAttrObjective.copy(
                                questionSeq = surveyQuestionCustomerObjective.questionSeq!!,
                                itemValue = "32"
                        ),
                        DefaultObjectCreator.getTbSurveyQuestionAttrObjective.copy(
                                questionSeq = surveyQuestionProductObjective.questionSeq!!,
                                itemValue = "사이즈 응답 항목 2"
                        )
                )
        )

        // 서베이 주관식 질문 속성
        tbSurveyQuestionAttrSubjectiveRepository.saveAll(
                listOf(
                        DefaultObjectCreator.getTbSurveyQuestionAttrSubjective.copy(
                                questionSeq = surveyQuestionCustomerSubjective.questionSeq!!,
                                itemUnit = "cm",
                                validRangeStart = 100,
                                validRangeEnd = 300
                        ),
                        DefaultObjectCreator.getTbSurveyQuestionAttrSubjective.copy(
                                questionSeq = surveyQuestionCustomerUnused.questionSeq!!,
                                itemUnit = "cm",
                                validRangeStart = 100,
                                validRangeEnd = 300
                        )
                )
        )

        tbReviewRepository.save(
                DefaultObjectCreator.getTbReview.apply {
                    this.prodNo = prodNo
                    reviewMId = 101234
                }
        ).also { tbReview ->
            // 서베이 응답 등록
            tbReviewSurveyAnswerRepository.saveAll(
                    listOf(
                            // 객관식 응답
                            DefaultObjectCreator.getTbReviewSurveyAnswer.copy(
                                    prodNo = tbReview.prodNo,
                                    reviewSeq = tbReview.reviewSeq!!,
                                    questionSeq = surveyQuestionProductObjective.questionSeq!!,
                                    chosenObjectiveAttrSeq = surveyQuestionAttrObjective[0].attrSeq
                            ),
                            // 객관식 응답
                            DefaultObjectCreator.getTbReviewSurveyAnswer.copy(
                                    prodNo = tbReview.prodNo,
                                    reviewSeq = tbReview.reviewSeq!!,
                                    questionSeq = surveyQuestionCustomerObjective.questionSeq!!,
                                    chosenObjectiveAttrSeq = surveyQuestionAttrObjective[1].attrSeq
                            ),
                            // 주관식 응답
                            DefaultObjectCreator.getTbReviewSurveyAnswer.copy(
                                    prodNo = tbReview.prodNo,
                                    reviewSeq = tbReview.reviewSeq!!,
                                    questionSeq = surveyQuestionCustomerSubjective.questionSeq!!,
                                    inputValue = 170
                            ),
                            // 주관식 응답
                            DefaultObjectCreator.getTbReviewSurveyAnswer.copy(
                                    prodNo = tbReview.prodNo,
                                    reviewSeq = tbReview.reviewSeq!!,
                                    questionSeq = surveyQuestionCustomerUnused.questionSeq!!,
                                    inputValue = 170
                            ),
                            // 별점 응답
                            DefaultObjectCreator.getTbReviewSurveyAnswer.copy(
                                    prodNo = tbReview.prodNo,
                                    reviewSeq = tbReview.reviewSeq!!,
                                    questionSeq = surveyQuestionProductRating.questionSeq!!,
                                    ratingValue = 3
                            )
                    )
            )

            tbReviewSurveyObjectiveSummaryByProdRepository.save(
                    DefaultObjectCreator.getTbReviewSurveyObjectiveSummaryByProd.copy(
                            prodNo = tbReview.prodNo,
                            questionSeq = surveyQuestionProductObjective.questionSeq!!,
                            chosenObjectiveAttrSeq = surveyQuestionAttrObjective[0].attrSeq!!,
                            totalChosenCount = 30
                    )
            )

            tbReviewSurveyRatingSummaryByProdRepository.save(
                    DefaultObjectCreator.getTbReviewSurveyRatingSummaryByProd.copy(
                            prodNo = tbReview.prodNo,
                            questionSeq = surveyQuestionProductRating.questionSeq!!,
                            ratingValue = 3,
                            totalRatingCount = 33
                    )
            )

            tbViewBasicProdInfoRepository.save(DefaultObjectCreator.getTbViewBasicProdInfo.apply {
                this.prodNo = prodNo
                dealId = 10000
                optionId = 300
                this.dcateCd = dcateCd // 상품 세카테고리: 서베이 질문 맵핑과 연관
            })
        }
    }

    fun setupSurveyCategoryMappingData(prodNo: BigInteger, lcateCd: Long, mcateCd: Long, scateCd: Long, dcateCd: Long) {
        tbViewCategoryLargeRepository.save(
                DefaultObjectCreator.getTbViewCategoryLarge.copy(
                        lcateCd = lcateCd,
                        useYn = YnFlag.Const.Y,
                        dispYn = YnFlag.Const.Y
                )
        ).also { category ->
            tbSurveyQuestionRepository.save(
                    DefaultObjectCreator.getTbSurveyQuestion.copy(
                            typeCd = SurveyType.PRODUCT.code,
                            inputTypeCd = SurveyInputType.OBJECTIVE.code,
                            name = "사이즈",
                            managedName = "사이즈",
                            useYn = YnFlag.Const.Y
                    )
            ).also { surveyQuestion ->
                tbSurveyQuestionCategoryMappingRepository.save(
                        DefaultObjectCreator.getTbSurveyQuestionCategoryMapping.copy(
                                cateCd = category.lcateCd,
                                questionSeq = surveyQuestion.questionSeq!!,
                                priority = 2
                        )
                )
            }
        }

        tbViewCategoryMiddleRepository.save(
                DefaultObjectCreator.getTbViewCategoryMiddle.copy(
                        mcateCd = mcateCd,
                        useYn = YnFlag.Const.Y,
                        dispYn = YnFlag.Const.Y
                )
        )

        tbViewCategorySmallRepository.save(
                DefaultObjectCreator.getTbViewCategorySmall.copy(
                        scateCd = scateCd,
                        useYn = YnFlag.Const.Y,
                        dispYn = YnFlag.Const.Y
                )
        ).also { category ->
            tbSurveyQuestionRepository.save(
                    DefaultObjectCreator.getTbSurveyQuestion.copy(
                            typeCd = SurveyType.PRODUCT.code,
                            inputTypeCd = SurveyInputType.RATING.code,
                            name = "만족도",
                            managedName = "만족도",
                            useYn = YnFlag.Const.Y
                    )
            ).also { surveyQuestion ->
                tbSurveyQuestionCategoryMappingRepository.save(
                        DefaultObjectCreator.getTbSurveyQuestionCategoryMapping.copy(
                                cateCd = category.scateCd,
                                questionSeq = surveyQuestion.questionSeq!!,
                                priority = 2
                        )
                )
            }
        }

        tbViewCategoryDivideRepository.save(
                DefaultObjectCreator.getTbViewCategoryDivide.copy(
                        dcateCd = dcateCd,
                        scateCd = scateCd,
                        mcateCd = mcateCd,
                        lcateCd = lcateCd,
                        useYn = YnFlag.Const.Y,
                        dispYn = YnFlag.Const.Y
                )
        )

        tbViewBasicProdInfoRepository.save(DefaultObjectCreator.getTbViewBasicProdInfo.apply {
            this.prodNo = prodNo
            this.dcateCd = dcateCd // 상품 세카테고리: 서베이 질문 맵핑과 연관
        })
    }

    @Test
    fun `고수준 객관식 요약정보는 저수준 객관식 요약 정보의 질문당 최상위 응답 값을 1개만 포함하는 목록이어야 한다`() {
        val lowLevelSummary = listOf(
                listOf(
                        SurveyTypes.AnswerSummaryItemWithMaxMark(
                                SurveyTypes.AnswerSummaryItem(
                                        answerType = SurveyTypes.AnswerSummaryItem.AnswerType.TEXT,
                                        answerTextValue = "허리 사이즈가 적당해요",
                                        answerTextPct = "40%",
                                        answerRatingValue = 0.0f
                                ),
                                isMax = false
                        ),
                        SurveyTypes.AnswerSummaryItemWithMaxMark(
                                answerItem = SurveyTypes.AnswerSummaryItem(
                                        answerType = SurveyTypes.AnswerSummaryItem.AnswerType.TEXT,
                                        answerTextValue = "허리 사이즈가 작아요",
                                        answerTextPct = "60%",
                                        answerRatingValue = 0.0f
                                ),
                                isMax = true
                        )
                ).let {
                    SurveyTypes.LowLevelSummaryItem(
                            questionText = "허리 사이즈",
                            answers = it,
                            maxAnswerItem = it[1]
                    )
                },
                listOf(
                        SurveyTypes.AnswerSummaryItemWithMaxMark(
                                SurveyTypes.AnswerSummaryItem(
                                        answerType = SurveyTypes.AnswerSummaryItem.AnswerType.TEXT,
                                        answerTextValue = "생각보다 어두워요",
                                        answerTextPct = "70%",
                                        answerRatingValue = 0.0f
                                ),
                                isMax = true
                        ),
                        SurveyTypes.AnswerSummaryItemWithMaxMark(
                                SurveyTypes.AnswerSummaryItem(
                                        answerType = SurveyTypes.AnswerSummaryItem.AnswerType.TEXT,
                                        answerTextValue = "딱 좋아요",
                                        answerTextPct = "30%",
                                        answerRatingValue = 0.0f
                                ),
                                isMax = false
                        )
                ).let {
                    SurveyTypes.LowLevelSummaryItem(
                            questionText = "색감",
                            answers = it,
                            maxAnswerItem = it[0]
                    )
                }
        )

        surveyService.getHighLevelObjectiveSummaryForProductQuestion(lowLevelSummary).run {
            assertEquals(2, size)

            forEach {
                when (it.questionText) {
                    "허리 사이즈" -> {
                        assertEquals(SurveyTypes.AnswerSummaryItem.AnswerType.TEXT, it.answerItem.answerType)
                        assertEquals(0.0f, it.answerItem.answerRatingValue)
                        assertEquals("60%", it.answerItem.answerTextPct)
                        assertEquals("허리 사이즈가 작아요", it.answerItem.answerTextValue)
                    }
                    "색감"     -> {
                        assertEquals(SurveyTypes.AnswerSummaryItem.AnswerType.TEXT, it.answerItem.answerType)
                        assertEquals(0.0f, it.answerItem.answerRatingValue)
                        assertEquals("70%", it.answerItem.answerTextPct)
                        assertEquals("생각보다 어두워요", it.answerItem.answerTextValue)
                    }
                    else     -> fail()
                }
            }
        }
    }

    @Test
    fun `저수준 객관식 요약 정보가 없다면 고수준 객관식 요약정보는 빈 목록이 되어야 한다`() {
        val lowLevelSummary = listOf<SurveyTypes.LowLevelSummaryItem>()

        surveyService.getHighLevelObjectiveSummaryForProductQuestion(lowLevelSummary).run {
            assertEquals(0, size)
        }
    }

    @Test
    fun `고수준 별점 요약정보는 질문당 평균 별점을 포함하는 목록이어야 한다`() {
        val ratingSummary = listOf(
                object : SurveyAnswerRatingSummary {
                    override val questionSeq: Long = 1
                    override val name: String = "서비스 만족도"
                    override val ratingValue: Long = 2
                    override val totalRatingCount: Long = 10 // 20
                },
                object : SurveyAnswerRatingSummary {
                    override val questionSeq: Long = 1
                    override val name: String = "서비스 만족도"
                    override val ratingValue: Long = 1
                    override val totalRatingCount: Long = 10 // 10
                },
                object : SurveyAnswerRatingSummary {
                    override val questionSeq: Long = 1
                    override val name: String = "서비스 만족도"
                    override val ratingValue: Long = 3
                    override val totalRatingCount: Long = 10 // 30
                },
                object : SurveyAnswerRatingSummary {
                    override val questionSeq: Long = 1
                    override val name: String = "서비스 만족도"
                    override val ratingValue: Long = 5
                    override val totalRatingCount: Long = 10 // 50
                },
                object : SurveyAnswerRatingSummary {
                    override val questionSeq: Long = 1
                    override val name: String = "서비스 만족도"
                    override val ratingValue: Long = 4
                    override val totalRatingCount: Long = 10 // 40
                }
        )

        surveyService.getHighLevelRatingSummaryForProductQuestion(ratingSummary).run {
            assertEquals(1, size)

            forEach {
                when (it.questionText) {
                    "서비스 만족도" -> {
                        assertEquals(SurveyTypes.AnswerSummaryItem.AnswerType.RATING, it.answerItem.answerType)
                        assertEquals("", it.answerItem.answerTextValue)
                        assertEquals("", it.answerItem.answerTextPct)
                        assertEquals(150f / 50, it.answerItem.answerRatingValue)
                    }
                    else      -> fail()
                }
            }
        }
    }

    @Test
    fun `별점 정보가 없다면 고수준 별점 요약정보는 빈 목록이어야 한다`() {
        val ratingSummary = listOf<SurveyAnswerRatingSummary>()

        surveyService.getHighLevelRatingSummaryForProductQuestion(ratingSummary).run {
            assertEquals(0, size)
        }
    }

    @Test
    fun `저수준 요약정보의 응답 비율이 계산되어야 한다`() {
        val objectiveSummary = listOf(
                object : SurveyAnswerObjectiveSummary {
                    override val questionSeq: Long = 1
                    override val name: String = "허리 사이즈"
                    override val itemValue: String = "허리 사이즈가 작아요"
                    override val totalChosenCount: Long = 10
                },
                object : SurveyAnswerObjectiveSummary {
                    override val questionSeq: Long = 1
                    override val name: String = "허리 사이즈"
                    override val itemValue: String = "허리 사이즈가 적당해요"
                    override val totalChosenCount: Long = 10
                },
                object : SurveyAnswerObjectiveSummary {
                    override val questionSeq: Long = 1
                    override val name: String = "허리 사이즈"
                    override val itemValue: String = "허리 사이즈가 커요"
                    override val totalChosenCount: Long = 10
                }
        )

        surveyService.getLowLevelObjectiveSummaryForProductQuestion(objectiveSummary).run {
            assertEquals(1, size)

            forEach { item ->
                assertEquals(3, item.answers.size)

                when (item.questionText) {
                    "허리 사이즈" -> item.answers.forEach {
                        when (it.answerItem.answerTextValue) {
                            "허리 사이즈가 작아요"  -> {
                                assertEquals(SurveyTypes.AnswerSummaryItem.AnswerType.TEXT, it.answerItem.answerType)
                                assertEquals("33%", it.answerItem.answerTextPct)
                                assertEquals(0.0f, it.answerItem.answerRatingValue)
                                assertEquals(false, it.isMax)
                            }
                            "허리 사이즈가 적당해요" -> {
                                assertEquals(SurveyTypes.AnswerSummaryItem.AnswerType.TEXT, it.answerItem.answerType)
                                assertEquals("33%", it.answerItem.answerTextPct)
                                assertEquals(0.0f, it.answerItem.answerRatingValue)
                                assertEquals(false, it.isMax)
                            }
                            "허리 사이즈가 커요"   -> {
                                assertEquals(SurveyTypes.AnswerSummaryItem.AnswerType.TEXT, it.answerItem.answerType)
                                assertEquals("34%", it.answerItem.answerTextPct)
                                assertEquals(0.0f, it.answerItem.answerRatingValue)
                                assertEquals(true, it.isMax)
                            }
                            else           -> fail()
                        }
                    }
                    else     -> fail()
                }
            }
        }
    }

    @Test
    fun `총 응답 수가 10 회 이상일 경우에만 상품 질문에 대한 서베이 요약정보가 조회되어야 한다`() {
        setupSurveyData(prodNo = 100.toBigInteger(), dcateCd = 1)

        whenever(
                surveyConfig.summaryImpressionMinimumAnswer
        ).then {
            10L // 최소 응답 갯수 변경
        }

        surveyService.getSummaryInfoForProductQuestion(productNo = 100.toBigInteger(), surveyMappedCateCd = 1).run {
            assertEquals(1, highLevelSummaries.size)

            highLevelSummaries.forEach {
                when (it.questionText) {
                    "사이즈" -> {
                        assertEquals(SurveyTypes.AnswerSummaryItem.AnswerType.TEXT, it.answerItem.answerType)
                        assertEquals("사이즈 응답 항목 1", it.answerItem.answerTextValue)
                        assertEquals("100%", it.answerItem.answerTextPct)
                        assertEquals(0.0f, it.answerItem.answerRatingValue)
                    }
                    else  -> fail()
                }
            }

            assertEquals(1, lowLevelSummaries.size)

            lowLevelSummaries.forEach { item ->
                assertEquals(2, item.answers.size)

                when (item.questionText) {
                    "사이즈" -> {
                        item.answers.forEach {
                            when (it.answerItem.answerTextValue) {
                                "사이즈 응답 항목 1" -> {
                                    assertEquals(SurveyTypes.AnswerSummaryItem.AnswerType.TEXT,
                                                 it.answerItem.answerType)
                                    assertEquals("100%", it.answerItem.answerTextPct)
                                    assertEquals(0.0f, it.answerItem.answerRatingValue)
                                    assertEquals(true, it.isMax)
                                }
                                "사이즈 응답 항목 2" -> {
                                    assertEquals(SurveyTypes.AnswerSummaryItem.AnswerType.TEXT,
                                                 it.answerItem.answerType)
                                    assertEquals("0%", it.answerItem.answerTextPct)
                                    assertEquals(0.0f, it.answerItem.answerRatingValue)
                                    assertEquals(false, it.isMax)
                                }
                                else          -> fail()
                            }
                        }
                    }
                    else  -> fail()
                }
            }
        }

        tbReviewSurveyObjectiveSummaryByProdRepository.deleteAllInBatch()
        tbReviewSurveyRatingSummaryByProdRepository.deleteAllInBatch()

        surveyService.getSummaryInfoForProductQuestion(productNo = 100.toBigInteger(), surveyMappedCateCd = 1).run {
            assertEquals(0, highLevelSummaries.size)
            assertEquals(0, lowLevelSummaries.size)
        }
    }

    @Test
    fun `별점 질문만 존재하는 경우 총 응답 수가 10 회 이상일 경우에만 상품 질문에 대한 서베이 요약정보가 조회되어야 한다`() {
        setupSurveyData(prodNo = 100.toBigInteger(), dcateCd = 1)

        tbSurveyQuestionRepository.findAll().run {
            forEach {
                if (it.inputTypeCd == SurveyInputType.OBJECTIVE.code) {
                    tbSurveyQuestionRepository.delete(it)
                }
            }
        }

        whenever(
                surveyConfig.summaryImpressionMinimumAnswer
        ).then {
            10L // 최소 응답 갯수 변경
        }

        surveyService.getSummaryInfoForProductQuestion(productNo = 100.toBigInteger(), surveyMappedCateCd = 1).run {
            assertEquals(1, highLevelSummaries.size)

            highLevelSummaries.forEach {
                when (it.questionText) {
                    "만족도" -> {
                        assertEquals(SurveyTypes.AnswerSummaryItem.AnswerType.RATING, it.answerItem.answerType)
                        assertEquals("", it.answerItem.answerTextValue)
                        assertEquals("", it.answerItem.answerTextPct)
                        assertEquals(3.0f, it.answerItem.answerRatingValue)
                    }
                    else  -> fail()
                }
            }

            assertEquals(0, lowLevelSummaries.size)
        }

        tbReviewSurveyObjectiveSummaryByProdRepository.deleteAllInBatch()
        tbReviewSurveyRatingSummaryByProdRepository.deleteAllInBatch()

        surveyService.getSummaryInfoForProductQuestion(productNo = 100.toBigInteger(), surveyMappedCateCd = 1).run {
            assertEquals(0, highLevelSummaries.size)
            assertEquals(0, lowLevelSummaries.size)
        }
    }

    @Test
    fun `질문과 카테고리의 맵핑 관계가 설정되지 않았다면 서베이 요약정보가 조회되지 않아야 한다`() {
        setupSurveyData(prodNo = 100.toBigInteger(), dcateCd = 1)

        tbSurveyQuestionCategoryMappingRepository.deleteAllInBatch()

        surveyService.getSummaryInfoForProductQuestion(productNo = 100.toBigInteger(), surveyMappedCateCd = 1).run {
            assertEquals(0, highLevelSummaries.size)
            assertEquals(0, lowLevelSummaries.size)
        }
    }

    @Test
    fun `질문과 맵핑된 카테고리의 사용여부가 사용하지 않음이면 서베이 요약정보가 조회되지 않아야 한다`() {
        setupSurveyData(prodNo = 100.toBigInteger(), dcateCd = 1)

        tbSurveyQuestionRepository.findAll().run {
            forEach {
                tbSurveyQuestionRepository.save(it.copy(useYn = YnFlag.Const.N))
            }
        }

        surveyService.getSummaryInfoForProductQuestion(productNo = 100.toBigInteger(), surveyMappedCateCd = 1).run {
            assertEquals(0, highLevelSummaries.size)
            assertEquals(0, lowLevelSummaries.size)
        }
    }

    @Test
    fun `질문이 맵핑된 카테고리 중 상품의 상세 카테고리와 가장 근접하게 상향 맵핑된 카테고리의 코드를 조회할 수 있어야 한다`() {
        setupSurveyCategoryMappingData(prodNo = 100.toBigInteger(), lcateCd = 1, mcateCd = 2, scateCd = 3, dcateCd = 4)

        assertEquals(3, surveyService.getSurveyMappedCateCd(productNo = 100.toBigInteger()))
    }

    @Test
    fun `질문이 맵핑된 카테고리 중 사용 가능한 카테고리애 상향 맵핑된 카테고리 코드를 조회할 수 있어야 한다`() {
        setupSurveyCategoryMappingData(prodNo = 100.toBigInteger(), lcateCd = 1, mcateCd = 2, scateCd = 3, dcateCd = 4)

        tbViewCategorySmallRepository.findAll().run {
            forEach {
                tbViewCategorySmallRepository.save(it.copy(useYn = YnFlag.Const.N, dispYn = YnFlag.Const.N))
            }
        }

        assertEquals(1, surveyService.getSurveyMappedCateCd(productNo = 100.toBigInteger()))
    }

    @Test
    fun `질문이 맵핑된 카테고리 중 사용 가능한 질문애 상향 맵핑된 카테고리 코드를 조회할 수 있어야 한다`() {
        setupSurveyCategoryMappingData(prodNo = 100.toBigInteger(), lcateCd = 1, mcateCd = 2, scateCd = 3, dcateCd = 4)

        tbSurveyQuestionRepository.findAll().run {
            forEach {
                if (it.name == "만족도") {
                    tbSurveyQuestionRepository.save(it.copy(useYn = YnFlag.Const.N))
                }
            }
        }

        assertEquals(1, surveyService.getSurveyMappedCateCd(productNo = 100.toBigInteger()))
    }

    @Test
    fun `상품의 카테고리에 맵핑된 고객 질문 기준으로 서베이 검색필터 정보를 조회할 수 있어야 한다`() {
        setupSurveyData(prodNo = 100.toBigInteger(), dcateCd = 1)

        whenever(
                surveyConfig.summaryImpressionMinimumAnswer
        ).then {
            1L // 최소 응답 갯수 변경
        }

        surveyService.getSurveySearchFilter(productNo = 100.toBigInteger(), surveyMappedCateCd = 1).run {
            assertEquals(2, size)

            forEach {
                when (it.filterText) {
                    "키"      -> {
                        assertEquals(SurveyTypes.SearchFilterItem.FilterType.RANGE, it.filterType)
                        assertEquals(100, it.rangeStart)
                        assertEquals(300, it.rangeEnd)
                        assertEquals(5, it.rangeStep)
                        assertEquals("cm", it.rangeUnit)
                        assertEquals(0, it.values.size)
                    }
                    "허리 사이즈" -> {
                        assertEquals(SurveyTypes.SearchFilterItem.FilterType.LIST, it.filterType)
                        assertEquals(0, it.rangeStart)
                        assertEquals(0, it.rangeEnd)
                        assertEquals(0, it.rangeStep)
                        assertEquals("", it.rangeUnit)
                        assertEquals(2, it.values.size)
                        assertEquals("30", it.values[0].value)
                        assertEquals("32", it.values[1].value)
                    }
                    else     -> fail()
                }
            }
        }
    }

    @Test
    fun `상품의 카테고리에 맵핑된 고객 질문 기준으로 서베이 검색필터 정보를 조회할 수 없어야 한다`() {
        setupSurveyData(prodNo = 100.toBigInteger(), dcateCd = 1)

        whenever(
                surveyConfig.summaryImpressionMinimumAnswer
        ).then {
            10L // 최소 응답 갯수 변경
        }

        surveyService.getSurveySearchFilter(productNo = 100.toBigInteger(), surveyMappedCateCd = 1).run {
            assertEquals(0, size)
        }
    }

    @Test
    fun `특정 리뷰의 서베이 응답 결과를 질문 우선 순위에 따라 모두 조회할 수 있어야 한다`() {
        setupSurveyData(prodNo = 100.toBigInteger(), dcateCd = 1)

        val tbReview = tbReviewRepository.findAll()[0]

        surveyService.getSurveyAnswer(tbReview.reviewSeq!!, 1).run {
            assertEquals(4, size)

            forEach {
                when (it.questionText) {
                    "키"      -> {
                        assertEquals(SurveyTypes.AnswerItem.AnswerType.TEXT, it.answerType)
                        assertEquals("170cm", it.answerTextValue)
                        assertEquals(0.0f, it.answerRatingValue)
                    }
                    "사이즈"    -> {
                        assertEquals(SurveyTypes.AnswerItem.AnswerType.TEXT, it.answerType)
                        assertEquals("사이즈 응답 항목 1", it.answerTextValue)
                        assertEquals(0.0f, it.answerRatingValue)
                    }
                    "만족도"    -> {
                        assertEquals(SurveyTypes.AnswerItem.AnswerType.RATING, it.answerType)
                        assertEquals("", it.answerTextValue)
                        assertEquals(3.0f, it.answerRatingValue)
                    }
                    "허리 사이즈" -> {
                        assertEquals(SurveyTypes.AnswerItem.AnswerType.TEXT, it.answerType)
                        assertEquals("30", it.answerTextValue)
                        assertEquals(0.0f, it.answerRatingValue)
                    }
                    else     -> fail()
                }
            }
        }
    }

    @Test
    fun `특정 리뷰의 서베이 응답 결과에서 사용하지 않는 질문을 제외하고 질문 우선 순위에 따라 모두 조회할 수 있어야 한다`() {
        setupSurveyData(prodNo = 100.toBigInteger(), dcateCd = 1)

        val tbReview = tbReviewRepository.findAll()[0]

        tbSurveyQuestionRepository.findAll().run {
            forEach {
                if (it.inputTypeCd == SurveyInputType.RATING.code) {
                    tbSurveyQuestionRepository.save(it.copy(useYn = YnFlag.Const.N))
                }
            }
        }

        surveyService.getSurveyAnswer(tbReview.reviewSeq!!, 1).run {
            assertEquals(3, size)

            forEach {
                when (it.questionText) {
                    "키"      -> {
                        assertEquals(SurveyTypes.AnswerItem.AnswerType.TEXT, it.answerType)
                        assertEquals("170cm", it.answerTextValue)
                        assertEquals(0.0f, it.answerRatingValue)
                    }
                    "사이즈"    -> {
                        assertEquals(SurveyTypes.AnswerItem.AnswerType.TEXT, it.answerType)
                        assertEquals("사이즈 응답 항목 1", it.answerTextValue)
                        assertEquals(0.0f, it.answerRatingValue)
                    }
                    "허리 사이즈" -> {
                        assertEquals(SurveyTypes.AnswerItem.AnswerType.TEXT, it.answerType)
                        assertEquals("30", it.answerTextValue)
                        assertEquals(0.0f, it.answerRatingValue)
                    }
                    else     -> fail()
                }
            }
        }
    }

    @Test
    fun `캐싱 테스트 1 - Return Type이 DefaultTypeTarget을 상속할 경우 DefaultTyping이 적용되어야 한다`() {
        setupSurveyData(prodNo = 100.toBigInteger(), dcateCd = 1)

        surveyService.getCachedSummaryInfoForProductQuestion(productNo = 100.toBigInteger(), surveyMappedCateCd = 1).run {
            assertEquals(1, highLevelSummaries.size)
            assertEquals(1, lowLevelSummaries.size)
        }

        tbSurveyQuestionCategoryMappingRepository.deleteAllInBatch()

        surveyService.getCachedSummaryInfoForProductQuestion(productNo = 100.toBigInteger(), surveyMappedCateCd = 1).run {
            assertEquals(1, highLevelSummaries.size)
            assertEquals(1, lowLevelSummaries.size)
        }

        Thread.sleep(5000)

        surveyService.getCachedSummaryInfoForProductQuestion(productNo = 100.toBigInteger(), surveyMappedCateCd = 1).run {
            assertEquals(0, highLevelSummaries.size)
            assertEquals(0, lowLevelSummaries.size)
        }
    }

    @Test
    fun `캐싱 테스트 2 - Return Type이 HashMap인 경우 Key가 String이 아닌 원래 Class로 역직렬화되어야 한다`() {
        setupSurveyData(prodNo = 100.toBigInteger(), dcateCd = 1)

        val reviewSeq: List<BigInteger> = tbReviewRepository.findAll().mapNotNull { item -> item.reviewSeq }

        surveyService.getCachedSurveyAnswer(reviewSeq!!, 1).get(reviewSeq.get(0))?.let { assertEquals(4, it.size) }

        tbSurveyQuestionRepository.findAll().run {
            forEach {
                if (it.inputTypeCd == SurveyInputType.RATING.code) {
                    tbSurveyQuestionRepository.save(it.copy(useYn = YnFlag.Const.N))
                }
            }
        }

        surveyService.getCachedSurveyAnswer(reviewSeq!!, 1)[reviewSeq[0]]?.let { assertEquals(4, it.size) }

        Thread.sleep(5000)

        surveyService.getCachedSurveyAnswer(reviewSeq!!, 1)[reviewSeq[0]]?.let { assertEquals(3, it.size) }
    }

    @Test
    fun `캐싱 테스트 3 - Return Type의 SuperType이 Number인 경우 Number가 아닌 원래 Class로 역직렬화되어야 한다`(){
        setupSurveyCategoryMappingData(prodNo = 100.toBigInteger(), lcateCd = 1, mcateCd = 2, scateCd = 3, dcateCd = 4)

        assertEquals(3L, surveyService.getCachedSurveyMappedCateCd(productNo = 100.toBigInteger()))

        tbViewCategorySmallRepository.findAll().run {
            forEach {
                tbViewCategorySmallRepository.save(it.copy(useYn = YnFlag.Const.N, dispYn = YnFlag.Const.N))
            }
        }

        assertEquals(3L, surveyService.getCachedSurveyMappedCateCd(productNo = 100.toBigInteger()))

        Thread.sleep(5000)

        assertEquals(1L, surveyService.getCachedSurveyMappedCateCd(productNo = 100.toBigInteger()))
    }
}