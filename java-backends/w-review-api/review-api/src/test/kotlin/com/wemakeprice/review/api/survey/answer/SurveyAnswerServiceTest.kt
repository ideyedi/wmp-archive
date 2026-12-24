package com.wemakeprice.review.api.survey.answer

import com.wemakeprice.review.DefaultObjectCreator
import com.wemakeprice.review.DefaultObjectCreator.getTbReview
import com.wemakeprice.review.DefaultObjectCreator.getTbReviewSurveyObjectiveSummaryByChannelProd
import com.wemakeprice.review.DefaultObjectCreator.getTbReviewSurveyObjectiveSummaryByProd
import com.wemakeprice.review.DefaultObjectCreator.getTbReviewSurveyRatingSummaryByChannelProd
import com.wemakeprice.review.DefaultObjectCreator.getTbReviewSurveyRatingSummaryByProd
import com.wemakeprice.review.DefaultObjectCreator.getTbSurveyQuestion
import com.wemakeprice.review.DefaultObjectCreator.getTbSurveyQuestionAttrObjective
import com.wemakeprice.review.DefaultObjectCreator.getTbSurveyQuestionAttrSubjective
import com.wemakeprice.review.DefaultObjectCreator.getTbSurveyQuestionCategoryMapping
import com.wemakeprice.review.DefaultObjectCreator.getTbUser
import com.wemakeprice.review.DefaultObjectCreator.getTbViewBasicProdInfo
import com.wemakeprice.review.abstracts.ReviewTestAbstract
import com.wemakeprice.review.api.admin.AdminService
import com.wemakeprice.review.api.survey.SurveyTestData
import com.wemakeprice.review.api.survey.answer.dto.SurveyAnswerData
import com.wemakeprice.review.api.survey.answer.dto.SurveyAnswerDataForSave
import com.wemakeprice.review.common.enums.PlusMinusSign
import com.wemakeprice.review.core.exception.ReviewSurveyAnswerInvalidInputType
import com.wemakeprice.review.core.exception.ReviewSurveyAnswerInvalidRangeException
import com.wemakeprice.review.core.exception.ReviewSurveyAnswerRequiredException
import com.wemakeprice.review.core.exception.ReviewSurveyQuestionNotFound
import com.wemakeprice.review.dao.wmp_review.repository.*
import com.wemakeprice.review.enums.*
import com.wemakeprice.review.lib.score.ScoreService
import org.junit.Before
import org.junit.Test
import org.springframework.beans.factory.annotation.Autowired
import java.math.BigInteger
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.fail

class SurveyAnswerServiceTest : ReviewTestAbstract() {
    @Autowired
    lateinit var surveyAnswerService: SurveyAnswerService

    @Autowired
    lateinit var tbSurveyQuestionRepository: TbSurveyQuestionRepository

    @Autowired
    lateinit var tbReviewSurveyAnswerRepository: TbReviewSurveyAnswerRepository

    @Autowired
    lateinit var tbSurveyQuestionAttrSubjectiveRepository: TbSurveyQuestionAttrSubjectiveRepository

    @Autowired
    lateinit var tbSurveyQuestionAttrObjectiveRepository: TbSurveyQuestionAttrObjectiveRepository

    @Autowired
    lateinit var tbReviewSurveyObjectiveSummaryByProdRepository: TbReviewSurveyObjectiveSummaryByProdRepository

    @Autowired
    lateinit var tbReviewSurveyRatingSummaryByProdRepository: TbReviewSurveyRatingSummaryByProdRepository

    @Autowired
    lateinit var tbReviewSurveyObjectiveSummaryByChannelProdRepository: TbReviewSurveyObjectiveSummaryByChannelProdRepository

    @Autowired
    lateinit var tbReviewSurveyRatingSummaryByChannelProdRepository: TbReviewSurveyRatingSummaryByChannelProdRepository

    @Autowired
    lateinit var tbReviewRepository: TbReviewRepository

    @Autowired
    lateinit var tbUserRepository: TbUserRepository

    @Autowired
    lateinit var tbReviewSurveyAnswerHistoryRepository: TbReviewSurveyAnswerHistoryRepository

    @Autowired
    lateinit var tbViewBasicProdInfoRepository: TbViewBasicProdInfoRepository

    @Autowired
    lateinit var tbViewCategoryDivideRepository: TbViewCategoryDivideRepository

    @Autowired
    lateinit var tbViewCategorySmallRepository: TbViewCategorySmallRepository

    @Autowired
    lateinit var tbViewCategoryMiddleRepository: TbViewCategoryMiddleRepository

    @Autowired
    lateinit var tbViewCategoryLargeRepository: TbViewCategoryLargeRepository

    @Autowired
    lateinit var tbSurveyQuestionCategoryMappingRepository: TbSurveyQuestionCategoryMappingRepository

    @Autowired
    lateinit var scoreService: ScoreService

    @Autowired
    lateinit var adminService: AdminService

    @Autowired
    lateinit var surveyTestData: SurveyTestData

    @Before
    fun setUp() {
        cleanUp()
        setTbViewCategory()
    }

    fun cleanUp() {
        tbSurveyQuestionRepository.deleteAllInBatch()
        tbReviewSurveyAnswerRepository.deleteAllInBatch()
        tbSurveyQuestionAttrSubjectiveRepository.deleteAllInBatch()
        tbSurveyQuestionAttrObjectiveRepository.deleteAllInBatch()
        tbReviewSurveyObjectiveSummaryByProdRepository.deleteAllInBatch()
        tbReviewSurveyRatingSummaryByProdRepository.deleteAllInBatch()
        tbReviewSurveyObjectiveSummaryByChannelProdRepository.deleteAllInBatch()
        tbReviewSurveyRatingSummaryByChannelProdRepository.deleteAllInBatch()
        tbReviewRepository.deleteAllInBatch()
        tbUserRepository.deleteAllInBatch()
        tbReviewSurveyAnswerHistoryRepository.deleteAllInBatch()
        tbViewBasicProdInfoRepository.deleteAllInBatch()
        tbViewCategoryDivideRepository.deleteAllInBatch()
        tbViewCategorySmallRepository.deleteAllInBatch()
        tbViewCategoryMiddleRepository.deleteAllInBatch()
        tbViewCategoryLargeRepository.deleteAllInBatch()
        tbSurveyQuestionCategoryMappingRepository.deleteAllInBatch()
    }

    fun setTbViewCategory() {
        // 세카테고리 테이블
        tbViewCategoryDivideRepository.save(DefaultObjectCreator.getTbViewCategoryDivide.apply {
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
    }

    fun setProdInfoAndCategoryMapping(prodNo: BigInteger, cateCd: Long, vararg questionSeqs: Long) {
        tbViewBasicProdInfoRepository.save(getTbViewBasicProdInfo.apply {
            this.prodNo = prodNo
            dcateCd = cateCd
        })

        questionSeqs.forEach {
            tbSurveyQuestionCategoryMappingRepository.save(getTbSurveyQuestionCategoryMapping.apply {
                this.questionSeq = it
                this.cateCd = cateCd
            })
        }
    }

    @Test
    fun `서베이 응답 등록,수정 - 존재하지 않는 질문이면 등록 불가`() {
        // given
        val reviewSeq = 1.toBigInteger()
        val prodNo = 1.toBigInteger()

        // when
        try {
            val surveyAnswers = surveyAnswerService.getValidSurveyAnswer(
                    listOf(SurveyAnswerDataForSave(
                            questionSeq = 1,
                            answer = SurveyAnswerData(
                                    chosenObjectiveAttrSeq = 1,
                                    inputValue = null,
                                    ratingValue = null
                            ))), prodNo)
            surveyAnswerService.saveSurveyAnswer(reviewSeq, prodNo, surveyAnswers, ReviewChannel.Constants.WMP)
            fail("ReviewSurveyQuestionNotFound 이 발생해야 한다.")
        } catch (e: Exception) {
            assertEquals(ReviewSurveyQuestionNotFound::class.java, e::class.java)
        }
    }

    @Test
    fun `서베이 응답 등록 - 별점형의 경우 값이 1 ~ 5 아니면 Exception`() {
        // given
        val reviewSeq = 1.toBigInteger()
        val prodNo = 1.toBigInteger()
        val cateCd = 4104849L

        val questionSeq: Long = tbSurveyQuestionRepository.save(
                getTbSurveyQuestion.apply {
                    typeCd = SurveyType.PRODUCT.code
                    inputTypeCd = SurveyInputType.RATING.code
                    name = "가격"
                    managedName = "가격"
                }).questionSeq!!

        setProdInfoAndCategoryMapping(prodNo, cateCd, questionSeq)

        // then
        try {
            val surveyAnswers = surveyAnswerService.getValidSurveyAnswer(
                    listOf(SurveyAnswerDataForSave(
                            questionSeq = questionSeq,
                            answer = SurveyAnswerData(
                                    chosenObjectiveAttrSeq = null,
                                    inputValue = null,
                                    ratingValue = 6
                            ))), prodNo)
            surveyAnswerService.saveSurveyAnswer(reviewSeq, prodNo, surveyAnswers, ReviewChannel.Constants.WMP)
            fail("ReviewSurveyAnswerInvalidInputType 이 발생해야 한다.")
        } catch (e: Exception) {
            assertEquals(ReviewSurveyAnswerInvalidInputType::class.java, e::class.java)
        }
    }

    @Test
    fun `서베이 응답 등록 - 객관식일 경우 값이 질문 속성에 없으면 Exception`() {
        // given
        val reviewSeq = 1.toBigInteger()
        val prodNo = 1.toBigInteger()
        val cateCd = 4104849L
        val questionSeq: Long

        tbSurveyQuestionRepository.save(
                getTbSurveyQuestion.apply {
                    typeCd = SurveyType.CUSTOMER.code
                    inputTypeCd = SurveyInputType.OBJECTIVE.code
                    name = "평소 사이즈"
                    managedName = "평소 사이즈"
                }
        ).also {
            questionSeq = it.questionSeq!!
            tbSurveyQuestionAttrObjectiveRepository.saveAll(
                    listOf(
                            getTbSurveyQuestionAttrObjective.apply {
                                this.questionSeq = it.questionSeq!!
                                itemValue = "44"
                            },
                            getTbSurveyQuestionAttrObjective.apply {
                                this.questionSeq = it.questionSeq!!
                                itemValue = "55"
                            },
                            getTbSurveyQuestionAttrObjective.apply {
                                this.questionSeq = it.questionSeq!!
                                itemValue = "66"
                            }
                    )
            )
        }

        setProdInfoAndCategoryMapping(prodNo, cateCd, questionSeq)

        // then
        try {
            val surveyAnswers = surveyAnswerService.getValidSurveyAnswer(
                    listOf(SurveyAnswerDataForSave(
                            questionSeq = questionSeq,
                            answer = SurveyAnswerData(
                                    chosenObjectiveAttrSeq = 0,
                                    inputValue = null,
                                    ratingValue = null
                            ))), prodNo)
            surveyAnswerService.saveSurveyAnswer(reviewSeq, prodNo, surveyAnswers, ReviewChannel.Constants.WMP)
            fail("ReviewSurveyAnswerInvalidInputType 이 발생해야 한다.")
        } catch (e: Exception) {
            assertEquals(ReviewSurveyAnswerInvalidInputType::class.java, e::class.java)
        }
    }

    @Test
    fun `서베이 응답 등록 - 주관식일 경우 값이 허용 범위 안에 없으면 Exception`() {
        // given
        val reviewSeq = 1.toBigInteger()
        val prodNo = 1.toBigInteger()
        val cateCd = 4104849L
        val questionSeq: Long

        tbSurveyQuestionRepository.save(
                getTbSurveyQuestion.apply {
                    typeCd = SurveyType.CUSTOMER.code
                    inputTypeCd = SurveyInputType.SUBJECTIVE.code
                    name = "키"
                    managedName = "키"
                }

        ).also {
            questionSeq = it.questionSeq!!
            tbSurveyQuestionAttrSubjectiveRepository.save(
                    getTbSurveyQuestionAttrSubjective.apply {
                        this.questionSeq = it.questionSeq!!
                        itemUnit = "Cm"
                        validRangeStart = 0
                        validRangeEnd = 300
                    }
            )
        }

        setProdInfoAndCategoryMapping(prodNo, cateCd, questionSeq)

        // then
        try {
            val surveyAnswers = surveyAnswerService.getValidSurveyAnswer(
                    listOf(SurveyAnswerDataForSave(
                            questionSeq = questionSeq,
                            answer = SurveyAnswerData(
                                    chosenObjectiveAttrSeq = 0,
                                    inputValue = 500,
                                    ratingValue = null
                            ))), prodNo)
            surveyAnswerService.saveSurveyAnswer(reviewSeq, prodNo, surveyAnswers, ReviewChannel.Constants.WMP)
            fail("ReviewSurveyAnswerInvalidRangeException 이 발생해야 한다.")
        } catch (e: Exception) {
            assertEquals(ReviewSurveyAnswerInvalidRangeException::class.java, e::class.java)
        }
    }

    @Test
    fun `서베이 응답 등록 - 상품질문에 대한 응답은 필수입니다 Exception`() {
        // given
        val reviewSeq = 1.toBigInteger()
        val prodNo = 1.toBigInteger()
        val cateCd = 4104849L
        val questionSeq1: Long = tbSurveyQuestionRepository.save(
                getTbSurveyQuestion.apply {
                    typeCd = SurveyType.PRODUCT.code
                    inputTypeCd = SurveyInputType.RATING.code
                    name = "가격"
                    managedName = "가격"
                }).questionSeq!!

        val questionSeq2: Long = tbSurveyQuestionRepository.save(
                getTbSurveyQuestion.apply {
                    typeCd = SurveyType.PRODUCT.code
                    inputTypeCd = SurveyInputType.RATING.code
                    name = "서비스"
                    managedName = "서비스"
                }).questionSeq!!

        setProdInfoAndCategoryMapping(prodNo, cateCd, questionSeq1, questionSeq2)

        // then
        try {
            val surveyAnswers = surveyAnswerService.getValidSurveyAnswer(listOf(SurveyAnswerDataForSave(
                    questionSeq = questionSeq1,
                    answer = SurveyAnswerData(
                            chosenObjectiveAttrSeq = null,
                            inputValue = null,
                            ratingValue = 3
                    ))), prodNo)
            surveyAnswerService.saveSurveyAnswer(reviewSeq, prodNo, surveyAnswers, ReviewChannel.Constants.WMP)
            fail("ReviewSurveyAnswerRequiredException 이 발행해야 한다.")
        } catch (e: Exception) {
            assertEquals(ReviewSurveyAnswerRequiredException::class.java, e::class.java)
        }
    }

    @Test
    fun `서베이 응답 등록 - 정상`() {
        // given
        val reviewSeq = 1.toBigInteger()
        val prodNo = 1.toBigInteger()
        val cateCd = 4104849L

        val questionSeqProduct = tbSurveyQuestionRepository.save(
                getTbSurveyQuestion.apply {
                    typeCd = SurveyType.PRODUCT.code
                    inputTypeCd = SurveyInputType.RATING.code
                    name = "가격"
                    managedName = "가격"
                }).questionSeq!!

        val questionSeqCustomer = tbSurveyQuestionRepository.save(
                getTbSurveyQuestion.apply {
                    typeCd = SurveyType.CUSTOMER.code
                    inputTypeCd = SurveyInputType.SUBJECTIVE.code
                    name = "키"
                    managedName = "키"
                })
                .also {
                    tbSurveyQuestionAttrSubjectiveRepository.save(
                            getTbSurveyQuestionAttrSubjective.apply {
                                this.questionSeq = it.questionSeq!!
                                itemUnit = "Cm"
                                validRangeStart = 0
                                validRangeEnd = 300
                            }
                    )
                }.questionSeq!!

        setProdInfoAndCategoryMapping(prodNo, cateCd, questionSeqProduct, questionSeqCustomer)

        // 상위 카테고리에도 질문도 저장하여 하위 카테고리 질문만 가져올수 있는지 체크하기 위함
        val questionSeqProduct2 = tbSurveyQuestionRepository.save(
                getTbSurveyQuestion.apply {
                    typeCd = SurveyType.PRODUCT.code
                    inputTypeCd = SurveyInputType.RATING.code
                    name = "서비스"
                    managedName = "서비스"
                }).questionSeq!!
        setProdInfoAndCategoryMapping(2.toBigInteger(), 2100400, questionSeqProduct2)

        // when
        surveyAnswerService.saveSurveyAnswer(reviewSeq, prodNo,
                                             listOf(SurveyAnswerDataForSave(
                                                     questionSeq = questionSeqProduct,
                                                     answer = SurveyAnswerData(
                                                             chosenObjectiveAttrSeq = null,
                                                             inputValue = null,
                                                             ratingValue = 3
                                                     )),
                                                    SurveyAnswerDataForSave(
                                                            questionSeq = questionSeqCustomer,
                                                            answer = SurveyAnswerData(
                                                                    chosenObjectiveAttrSeq = null,
                                                                    inputValue = 150,
                                                                    ratingValue = null
                                                            ))
                                             ), ReviewChannel.Constants.WMP)

        // then
        with(tbReviewSurveyAnswerRepository.findByReviewSeqAndQuestionSeq(reviewSeq, questionSeqProduct)) {
            assertNotNull(this)
            assertEquals(3, this.ratingValue)
        }
        with(tbReviewSurveyAnswerRepository.findByReviewSeqAndQuestionSeq(reviewSeq, questionSeqCustomer)) {
            assertNotNull(this)
            assertEquals(150, this.inputValue)
        }
        with(tbReviewSurveyAnswerHistoryRepository.findAll()) {
            assertEquals(2, this.count(), "히스토리 저장 실패")
            assertEquals(reviewSeq, this[0].reviewSeq, "히스토리 reviewSeq 불일치")
            assertEquals(questionSeqProduct, this[0].questionSeq, "히스토리 questionSeq 불일치")
            assertEquals(HistoryAction.CREATE.code, this[0].actionCd, "히스토리 action 불일치")
            assertEquals(SurveyInputType.RATING.code, this[0].inputTypeCd, "히스토리 inputTypeCd 불일치")
            assertEquals(3, this[0].answerValue, "히스토리 answerValue 불일치")
            assertEquals(reviewSeq, this[1].reviewSeq, "히스토리 reviewSeq 불일치")
            assertEquals(questionSeqCustomer, this[1].questionSeq, "히스토리 questionSeq 불일치")
            assertEquals(HistoryAction.CREATE.code, this[1].actionCd, "히스토리 action 불일치")
            assertEquals(SurveyInputType.SUBJECTIVE.code, this[1].inputTypeCd, "히스토리 inputTypeCd 불일치")
            assertEquals(150, this[1].answerValue, "히스토리 answerValue 불일치")
        }
    }

    @Test
    fun `서베이 응답 수정 - 별점형의 경우 값이 1 ~ 5 아니면 Exception`() {
        // given
        val reviewSeq = 1.toBigInteger()
        val prodNo = 1.toBigInteger()
        val cateCd = 4104849L
        val questionSeq: Long = tbSurveyQuestionRepository.save(
                getTbSurveyQuestion.apply {
                    typeCd = SurveyType.PRODUCT.code
                    inputTypeCd = SurveyInputType.RATING.code
                    name = "가격"
                    managedName = "가격"
                }).questionSeq!!

        setProdInfoAndCategoryMapping(prodNo, cateCd, questionSeq)

        surveyAnswerService.saveSurveyAnswer(reviewSeq, prodNo,
                                             listOf(SurveyAnswerDataForSave(
                                                     questionSeq = questionSeq,
                                                     answer = SurveyAnswerData(
                                                             chosenObjectiveAttrSeq = 0,
                                                             inputValue = null,
                                                             ratingValue = 3
                                                     )
                                             )), ReviewChannel.Constants.WMP)

        try {
            // when
            val surveyAnswers = surveyAnswerService.getValidSurveyAnswer(
                    listOf(SurveyAnswerDataForSave(
                            questionSeq = questionSeq,
                            answer = SurveyAnswerData(
                                    chosenObjectiveAttrSeq = null,
                                    inputValue = null,
                                    ratingValue = 6
                            ))), prodNo)
            surveyAnswerService.saveSurveyAnswer(reviewSeq, prodNo, surveyAnswers, ReviewChannel.Constants.WMP)
            fail("ReviewSurveyAnswerInvalidInputTypeException 이 발생해야 한다.")
        } catch (e: Exception) {
            // then
            assertEquals(ReviewSurveyAnswerInvalidInputType::class.java, e::class.java)
        }
    }

    @Test
    fun `서베이 응답 수정 - 객관식일 경우 값이 질문 속성에 없으면 Exception`() {
        // given
        val reviewSeq = 1.toBigInteger()
        val prodNo = 1.toBigInteger()
        val cateCd = 4104849L
        val questionSeq: Long

        val attrs = tbSurveyQuestionRepository.save(
                getTbSurveyQuestion.apply {
                    typeCd = SurveyType.CUSTOMER.code
                    inputTypeCd = SurveyInputType.OBJECTIVE.code
                    name = "평소 사이즈"
                    managedName = "평소 사이즈"
                }
        ).let {
            questionSeq = it.questionSeq!!
            tbSurveyQuestionAttrObjectiveRepository.saveAll(
                    listOf(
                            getTbSurveyQuestionAttrObjective.apply {
                                this.questionSeq = it.questionSeq!!
                                itemValue = "44"
                            },
                            getTbSurveyQuestionAttrObjective.apply {
                                this.questionSeq = it.questionSeq!!
                                itemValue = "55"
                            },
                            getTbSurveyQuestionAttrObjective.apply {
                                this.questionSeq = it.questionSeq!!
                                itemValue = "66"
                            }
                    )
            )
        }

        setProdInfoAndCategoryMapping(prodNo, cateCd, questionSeq)

        surveyAnswerService.saveSurveyAnswer(reviewSeq, prodNo,
                                             listOf(SurveyAnswerDataForSave(
                                                     questionSeq = questionSeq,
                                                     answer = SurveyAnswerData(
                                                             chosenObjectiveAttrSeq = attrs[0].attrSeq,
                                                             inputValue = null,
                                                             ratingValue = null
                                                     )
                                             )), ReviewChannel.Constants.WMP)

        try {
            // when
            val surveyAnswers = surveyAnswerService.getValidSurveyAnswer(
                    listOf(SurveyAnswerDataForSave(
                            questionSeq = questionSeq,
                            answer = SurveyAnswerData(
                                    chosenObjectiveAttrSeq = 0,
                                    inputValue = null,
                                    ratingValue = null
                            ))), prodNo)
            surveyAnswerService.saveSurveyAnswer(reviewSeq, prodNo, surveyAnswers, ReviewChannel.Constants.WMP)
            fail("ReviewSurveyAnswerInvalidInputType 이 발생해야 한다.")
        } catch (e: Exception) {
            assertEquals(ReviewSurveyAnswerInvalidInputType::class.java, e::class.java)
        }
    }

    @Test
    fun `서베이 응답 수정 - 주관식일 경우 값이 허용 범위 안에 없으면 Exception`() {
        // given
        val reviewSeq = 1.toBigInteger()
        val prodNo = 1.toBigInteger()
        val cateCd = 4104849L
        val questionSeq: Long

        tbSurveyQuestionRepository.save(
                getTbSurveyQuestion.apply {
                    typeCd = SurveyType.CUSTOMER.code
                    inputTypeCd = SurveyInputType.SUBJECTIVE.code
                    name = "키"
                    managedName = "키"
                }

        ).also {
            questionSeq = it.questionSeq!!
            tbSurveyQuestionAttrSubjectiveRepository.save(
                    getTbSurveyQuestionAttrSubjective.apply {
                        this.questionSeq = it.questionSeq!!
                        itemUnit = "Cm"
                        validRangeStart = 0
                        validRangeEnd = 300
                    }
            )
        }

        setProdInfoAndCategoryMapping(prodNo, cateCd, questionSeq)

        surveyAnswerService.saveSurveyAnswer(reviewSeq, prodNo,
                                             listOf(SurveyAnswerDataForSave(
                                                     questionSeq = questionSeq,
                                                     answer = SurveyAnswerData(
                                                             chosenObjectiveAttrSeq = 0,
                                                             inputValue = 150,
                                                             ratingValue = null
                                                     )
                                             )), ReviewChannel.Constants.WMP)

        // then
        try {
            val surveyAnswers = surveyAnswerService.getValidSurveyAnswer(
                    listOf(SurveyAnswerDataForSave(
                            questionSeq = questionSeq,
                            answer = SurveyAnswerData(
                                    chosenObjectiveAttrSeq = 0,
                                    inputValue = 500,
                                    ratingValue = null
                            ))), prodNo)
            surveyAnswerService.saveSurveyAnswer(reviewSeq, prodNo, surveyAnswers, ReviewChannel.Constants.WMP)
            fail("ReviewSurveyAnswerInvalidRangeException 이 발생해야 한다.")
        } catch (e: Exception) {
            assertEquals(ReviewSurveyAnswerInvalidRangeException::class.java, e::class.java)
        }
    }

    @Test
    fun `서베이 응답 수정 - 정상`() {
        // given
        val reviewSeq = 1.toBigInteger()
        val prodNo = 1.toBigInteger()
        val cateCd = 4104849L

        val questionSeqProduct = tbSurveyQuestionRepository.save(
                getTbSurveyQuestion.apply {
                    typeCd = SurveyType.PRODUCT.code
                    inputTypeCd = SurveyInputType.RATING.code
                    name = "가격"
                    managedName = "가격"
                }).questionSeq!!

        val questionSeqCustomer = tbSurveyQuestionRepository.save(
                getTbSurveyQuestion.apply {
                    typeCd = SurveyType.CUSTOMER.code
                    inputTypeCd = SurveyInputType.SUBJECTIVE.code
                    name = "키"
                    managedName = "키"
                })
                .also {
                    tbSurveyQuestionAttrSubjectiveRepository.save(
                            getTbSurveyQuestionAttrSubjective.apply {
                                this.questionSeq = it.questionSeq!!
                                itemUnit = "Cm"
                                validRangeStart = 0
                                validRangeEnd = 300
                            }
                    )
                }.questionSeq!!

        setProdInfoAndCategoryMapping(prodNo, cateCd, questionSeqProduct, questionSeqCustomer)

        // 상위 카테고리에도 질문도 저장하여 하위 카테고리 질문만 가져올수 있는지 체크하기 위함
        val questionSeqProduct2 = tbSurveyQuestionRepository.save(
                getTbSurveyQuestion.apply {
                    typeCd = SurveyType.PRODUCT.code
                    inputTypeCd = SurveyInputType.RATING.code
                    name = "서비스"
                    managedName = "서비스"
                }).questionSeq!!
        setProdInfoAndCategoryMapping(2.toBigInteger(), 2100400, questionSeqProduct2)

        // when
        val surveyAnswers1 = surveyAnswerService.getValidSurveyAnswer(
                listOf(SurveyAnswerDataForSave(
                        questionSeq = questionSeqProduct,
                        answer = SurveyAnswerData(
                                chosenObjectiveAttrSeq = null,
                                inputValue = null,
                                ratingValue = 3
                        )),
                       SurveyAnswerDataForSave(
                               questionSeq = questionSeqCustomer,
                               answer = SurveyAnswerData(
                                       chosenObjectiveAttrSeq = null,
                                       inputValue = 150,
                                       ratingValue = null
                               ))), prodNo)
        surveyAnswerService.saveSurveyAnswer(reviewSeq, prodNo, surveyAnswers1, ReviewChannel.Constants.WMP)

        // then
        with(tbReviewSurveyAnswerRepository.findByReviewSeqAndQuestionSeq(reviewSeq, questionSeqProduct)) {
            assertNotNull(this)
            assertEquals(3, this.ratingValue)
        }
        with(tbReviewSurveyAnswerRepository.findByReviewSeqAndQuestionSeq(reviewSeq, questionSeqCustomer)) {
            assertNotNull(this)
            assertEquals(150, this.inputValue)
        }

        // when
        val surveyAnswers2 = surveyAnswerService.getValidSurveyAnswer(
                listOf(SurveyAnswerDataForSave(
                        questionSeq = questionSeqProduct,
                        answer = SurveyAnswerData(
                                chosenObjectiveAttrSeq = null,
                                inputValue = null,
                                ratingValue = 1
                        )),
                       SurveyAnswerDataForSave(
                               questionSeq = questionSeqCustomer,
                               answer = SurveyAnswerData(
                                       chosenObjectiveAttrSeq = null,
                                       inputValue = 180,
                                       ratingValue = null
                               ))), prodNo)
        surveyAnswerService.saveSurveyAnswer(reviewSeq, prodNo, surveyAnswers2, ReviewChannel.Constants.WMP)

        // then
        with(tbReviewSurveyAnswerRepository.findByReviewSeqAndQuestionSeq(reviewSeq, questionSeqProduct)) {
            assertNotNull(this)
            assertEquals(1, this.ratingValue)
        }
        with(tbReviewSurveyAnswerRepository.findByReviewSeqAndQuestionSeq(reviewSeq, questionSeqCustomer)) {
            assertNotNull(this)
            assertEquals(180, this.inputValue)
        }
        with(tbReviewSurveyAnswerHistoryRepository.findAll()) {
            assertEquals(4, this.count(), "히스토리 저장 실패")
            assertEquals(reviewSeq, this[0].reviewSeq, "히스토리 reviewSeq 불일치")
            assertEquals(questionSeqProduct, this[0].questionSeq, "히스토리 questionSeq 불일치")
            assertEquals(HistoryAction.CREATE.code, this[0].actionCd, "히스토리 action 불일치")
            assertEquals(SurveyInputType.RATING.code, this[0].inputTypeCd, "히스토리 inputTypeCd 불일치")
            assertEquals(3, this[0].answerValue, "히스토리 answerValue 불일치")
            assertEquals(reviewSeq, this[1].reviewSeq, "히스토리 reviewSeq 불일치")
            assertEquals(questionSeqCustomer, this[1].questionSeq, "히스토리 questionSeq 불일치")
            assertEquals(HistoryAction.CREATE.code, this[1].actionCd, "히스토리 action 불일치")
            assertEquals(SurveyInputType.SUBJECTIVE.code, this[1].inputTypeCd, "히스토리 inputTypeCd 불일치")
            assertEquals(150, this[1].answerValue, "히스토리 answerValue 불일치")
            assertEquals(reviewSeq, this[2].reviewSeq, "히스토리 reviewSeq 불일치")
            assertEquals(questionSeqProduct, this[2].questionSeq, "히스토리 questionSeq 불일치")
            assertEquals(HistoryAction.UPDATE.code, this[2].actionCd, "히스토리 action 불일치")
            assertEquals(SurveyInputType.RATING.code, this[2].inputTypeCd, "히스토리 inputTypeCd 불일치")
            assertEquals(1, this[2].answerValue, "히스토리 answerValue 불일치")
            assertEquals(reviewSeq, this[3].reviewSeq, "히스토리 reviewSeq 불일치")
            assertEquals(questionSeqCustomer, this[3].questionSeq, "히스토리 questionSeq 불일치")
            assertEquals(HistoryAction.UPDATE.code, this[3].actionCd, "히스토리 action 불일치")
            assertEquals(SurveyInputType.SUBJECTIVE.code, this[3].inputTypeCd, "히스토리 inputTypeCd 불일치")
            assertEquals(180, this[3].answerValue, "히스토리 answerValue 불일치")
        }
    }

    @Test
    fun `서베이 응답 수정 - 리뷰가 블라인드 상태이면 요약정보는 갱신되지 않는다`() {
        // given
        val reviewSeq: BigInteger
        val prodNo = 1.toBigInteger()
        val cateCd = 4104849L

        surveyTestData.cleanUp()
        surveyTestData.setTbViewCategory()

        val (surveyQuestion, surveyQuestionAttrObjectives) = surveyTestData.setTbSurveyQuestionProductObjective()
        surveyTestData.setTbSurveyQuestionCategoryMapping(cateCd, surveyQuestion.questionSeq!!)

        tbViewBasicProdInfoRepository.save(getTbViewBasicProdInfo.apply {
            this.prodNo = prodNo
            this.dcateCd = cateCd
        })

        // 구매후기 등록
        tbReviewRepository.save(getTbReview.apply {
            this.prodNo = prodNo
        }).apply {
            reviewSeq = this.reviewSeq!!
            tbUserRepository.save(getTbUser.apply { this.mId = reviewMId })
        }

        // when
        val surveyAnswers1 = surveyAnswerService.getValidSurveyAnswer(
                listOf(SurveyAnswerDataForSave(
                        questionSeq = surveyQuestion.questionSeq!!,
                        answer = SurveyAnswerData(
                                chosenObjectiveAttrSeq = surveyQuestionAttrObjectives[0].attrSeq,
                                inputValue = null,
                                ratingValue = null
                        ))), prodNo)

        surveyAnswerService.saveSurveyAnswer(reviewSeq, prodNo, surveyAnswers1, ReviewChannel.Constants.WMP)

        // then : 구매후기 등록시 summary 반영
        tbReviewSurveyAnswerRepository.findByReviewSeqAndQuestionSeq(reviewSeq, surveyQuestion.questionSeq!!)?.let {
            assertEquals(it.chosenObjectiveAttrSeq, surveyQuestionAttrObjectives[0].attrSeq)
        }
        tbReviewSurveyObjectiveSummaryByProdRepository.findAll().also {
            assertEquals(it[0].prodNo, prodNo)
            assertEquals(it[0].questionSeq, surveyQuestion.questionSeq)
            assertEquals(it[0].chosenObjectiveAttrSeq, surveyQuestionAttrObjectives[0].attrSeq)
            assertEquals(it[0].totalChosenCount, 1)
        }

        val surveyAnswers2 = surveyAnswerService.getValidSurveyAnswer(
                listOf(SurveyAnswerDataForSave(
                        questionSeq = surveyQuestion.questionSeq!!,
                        answer = SurveyAnswerData(
                                chosenObjectiveAttrSeq = surveyQuestionAttrObjectives[1].attrSeq!!,
                                inputValue = null,
                                ratingValue = null
                        ))), prodNo)

        surveyAnswerService.saveSurveyAnswer(reviewSeq, prodNo, surveyAnswers2, ReviewChannel.Constants.WMP)

        // then : 구매후기 수정 시 summary 반영
        tbReviewSurveyAnswerRepository.findByReviewSeqAndQuestionSeq(reviewSeq, surveyQuestion.questionSeq!!)?.let {
            assertEquals(it.chosenObjectiveAttrSeq, surveyQuestionAttrObjectives[1].attrSeq)
        }
        tbReviewSurveyObjectiveSummaryByProdRepository.findAll().also {
            assertEquals(it[0].prodNo, prodNo)
            assertEquals(it[0].questionSeq, surveyQuestion.questionSeq)
            assertEquals(it[0].chosenObjectiveAttrSeq, surveyQuestionAttrObjectives[0].attrSeq)
            assertEquals(it[0].totalChosenCount, 0)
            assertEquals(it[1].chosenObjectiveAttrSeq, surveyQuestionAttrObjectives[1].attrSeq)
            assertEquals(it[1].totalChosenCount, 1)
        }

        // when : Admin에서 블라인드로 변경
        adminService.modifyReviewDetail(DefaultObjectCreator.getReviewAdminModifyParam.apply {
            this.reviewSeq = reviewSeq.toLong()
            viewStatusCd = 2
        })

        val surveyAnswersBlind = surveyAnswerService.getValidSurveyAnswer(
                listOf(SurveyAnswerDataForSave(
                        questionSeq = surveyQuestion.questionSeq!!,
                        answer = SurveyAnswerData(
                                chosenObjectiveAttrSeq = surveyQuestionAttrObjectives[0].attrSeq!!,
                                inputValue = null,
                                ratingValue = null
                        ))), prodNo)

        surveyAnswerService.saveSurveyAnswer(reviewSeq, prodNo, surveyAnswersBlind, ReviewChannel.Constants.WMP)

        // then : 블라인드 상태에서 수정시 summary 미반영
        tbReviewSurveyAnswerRepository.findByReviewSeqAndQuestionSeq(reviewSeq, surveyQuestion.questionSeq!!)?.let {
            assertEquals(it.chosenObjectiveAttrSeq, surveyQuestionAttrObjectives[0].attrSeq)
        }
        tbReviewSurveyObjectiveSummaryByProdRepository.findAll().also {
            assertEquals(it[0].prodNo, prodNo)
            assertEquals(it[0].questionSeq, surveyQuestion.questionSeq)
            assertEquals(it[0].chosenObjectiveAttrSeq, surveyQuestionAttrObjectives[0].attrSeq)
            assertEquals(it[0].totalChosenCount, 0)
            assertEquals(it[1].chosenObjectiveAttrSeq, surveyQuestionAttrObjectives[1].attrSeq)
            assertEquals(it[1].totalChosenCount, 0)
        }

        // when : 다시 노출로 변경
        adminService.modifyReviewDetail(DefaultObjectCreator.getReviewAdminModifyParam.apply {
            this.reviewSeq = reviewSeq.toLong()
            viewStatusCd = 1
        })

        // then : 다시 노출 중이면 기존 답변 summary 반영
        tbReviewSurveyAnswerRepository.findByReviewSeqAndQuestionSeq(reviewSeq, surveyQuestion.questionSeq!!)?.let {
            assertEquals(it.chosenObjectiveAttrSeq, surveyQuestionAttrObjectives[0].attrSeq)
        }
        tbReviewSurveyObjectiveSummaryByProdRepository.findAll().also {
            assertEquals(it[0].prodNo, prodNo)
            assertEquals(it[0].questionSeq, surveyQuestion.questionSeq)
            assertEquals(it[0].chosenObjectiveAttrSeq, surveyQuestionAttrObjectives[0].attrSeq)
            assertEquals(it[0].totalChosenCount, 1)
            assertEquals(it[1].chosenObjectiveAttrSeq, surveyQuestionAttrObjectives[1].attrSeq)
            assertEquals(it[1].totalChosenCount, 0)
        }
    }

    @Test
    fun `서베이 응답 수정 - 리뷰가 노출중지 상태이면 요약정보는 갱신되지 않는다`() {
        // given
        val reviewSeq: BigInteger
        val prodNo = 1.toBigInteger()
        val cateCd = 4104849L

        surveyTestData.cleanUp()
        surveyTestData.setTbViewCategory()

        val (surveyQuestion, surveyQuestionAttrObjectives) = surveyTestData.setTbSurveyQuestionProductObjective()
        surveyTestData.setTbSurveyQuestionCategoryMapping(cateCd, surveyQuestion.questionSeq!!)

        tbViewBasicProdInfoRepository.save(getTbViewBasicProdInfo.apply {
            this.prodNo = prodNo
            this.dcateCd = cateCd
        })

        // 구매후기 등록
        tbReviewRepository.save(getTbReview.apply {
            this.prodNo = prodNo
        }).apply {
            reviewSeq = this.reviewSeq!!
            tbUserRepository.save(getTbUser.apply { this.mId = reviewMId })
        }

        // when
        val surveyAnswers1 = surveyAnswerService.getValidSurveyAnswer(
                listOf(SurveyAnswerDataForSave(
                        questionSeq = surveyQuestion.questionSeq!!,
                        answer = SurveyAnswerData(
                                chosenObjectiveAttrSeq = surveyQuestionAttrObjectives[0].attrSeq,
                                inputValue = null,
                                ratingValue = null
                        ))), prodNo)

        surveyAnswerService.saveSurveyAnswer(reviewSeq, prodNo, surveyAnswers1, ReviewChannel.Constants.WMP)

        // then : 구매후기 등록시 summary 반영
        tbReviewSurveyAnswerRepository.findByReviewSeqAndQuestionSeq(reviewSeq, surveyQuestion.questionSeq!!)?.let {
            assertEquals(it.chosenObjectiveAttrSeq, surveyQuestionAttrObjectives[0].attrSeq)
        }
        tbReviewSurveyObjectiveSummaryByProdRepository.findAll().also {
            assertEquals(it[0].prodNo, prodNo)
            assertEquals(it[0].questionSeq, surveyQuestion.questionSeq)
            assertEquals(it[0].chosenObjectiveAttrSeq, surveyQuestionAttrObjectives[0].attrSeq)
            assertEquals(it[0].totalChosenCount, 1)
        }

        val surveyAnswers2 = surveyAnswerService.getValidSurveyAnswer(
                listOf(SurveyAnswerDataForSave(
                        questionSeq = surveyQuestion.questionSeq!!,
                        answer = SurveyAnswerData(
                                chosenObjectiveAttrSeq = surveyQuestionAttrObjectives[1].attrSeq!!,
                                inputValue = null,
                                ratingValue = null
                        ))), prodNo)

        surveyAnswerService.saveSurveyAnswer(reviewSeq, prodNo, surveyAnswers2, ReviewChannel.Constants.WMP)

        // then : 구매후기 수정 시 summary 반영
        tbReviewSurveyAnswerRepository.findByReviewSeqAndQuestionSeq(reviewSeq, surveyQuestion.questionSeq!!)?.let {
            assertEquals(it.chosenObjectiveAttrSeq, surveyQuestionAttrObjectives[1].attrSeq)
        }
        tbReviewSurveyObjectiveSummaryByProdRepository.findAll().also {
            assertEquals(it[0].prodNo, prodNo)
            assertEquals(it[0].questionSeq, surveyQuestion.questionSeq)
            assertEquals(it[0].chosenObjectiveAttrSeq, surveyQuestionAttrObjectives[0].attrSeq)
            assertEquals(it[0].totalChosenCount, 0)
            assertEquals(it[1].chosenObjectiveAttrSeq, surveyQuestionAttrObjectives[1].attrSeq)
            assertEquals(it[1].totalChosenCount, 1)
        }

        // when : Admin에서 노출중지로 변경
        adminService.modifyReviewDetail(DefaultObjectCreator.getReviewAdminModifyParam.apply {
            this.reviewSeq = reviewSeq.toLong()
            viewStatusCd = 3
        })

        val surveyAnswersBlind = surveyAnswerService.getValidSurveyAnswer(
                listOf(SurveyAnswerDataForSave(
                        questionSeq = surveyQuestion.questionSeq!!,
                        answer = SurveyAnswerData(
                                chosenObjectiveAttrSeq = surveyQuestionAttrObjectives[0].attrSeq!!,
                                inputValue = null,
                                ratingValue = null
                        ))), prodNo)

        surveyAnswerService.saveSurveyAnswer(reviewSeq, prodNo, surveyAnswersBlind, ReviewChannel.Constants.WMP)

        // then : 노출중 상태에서 수정시 summary 미반영
        tbReviewSurveyAnswerRepository.findByReviewSeqAndQuestionSeq(reviewSeq, surveyQuestion.questionSeq!!)?.let {
            assertEquals(it.chosenObjectiveAttrSeq, surveyQuestionAttrObjectives[0].attrSeq)
        }
        tbReviewSurveyObjectiveSummaryByProdRepository.findAll().also {
            assertEquals(it[0].prodNo, prodNo)
            assertEquals(it[0].questionSeq, surveyQuestion.questionSeq)
            assertEquals(it[0].chosenObjectiveAttrSeq, surveyQuestionAttrObjectives[0].attrSeq)
            assertEquals(it[0].totalChosenCount, 0)
            assertEquals(it[1].chosenObjectiveAttrSeq, surveyQuestionAttrObjectives[1].attrSeq)
            assertEquals(it[1].totalChosenCount, 0)
        }
    }

    @Test
    fun `서베이 응답 삭제 - 상품질문 별점형에 대한 응답은 필수입니다 Exception`() {
        // given
        val reviewSeq = 1.toBigInteger()
        val prodNo = 1.toBigInteger()
        val cateCd = 4104849L

        val questionProductRating = tbSurveyQuestionRepository.save(
                getTbSurveyQuestion.apply {
                    typeCd = SurveyType.PRODUCT.code
                    inputTypeCd = SurveyInputType.RATING.code
                    name = "가격"
                    managedName = "가격"
                })
        val questionProductRatingSeq = questionProductRating.questionSeq!!

        setProdInfoAndCategoryMapping(prodNo, cateCd, questionProductRatingSeq)

        surveyAnswerService.saveSurveyAnswer(reviewSeq, prodNo,
                                             listOf(SurveyAnswerDataForSave(
                                                     questionSeq = questionProductRatingSeq,
                                                     answer = SurveyAnswerData(
                                                             chosenObjectiveAttrSeq = null,
                                                             inputValue = null,
                                                             ratingValue = 3
                                                     ))), ReviewChannel.Constants.WMP)
        // then
        try {
            val surveyAnswers = surveyAnswerService.getValidSurveyAnswer(
                    listOf(SurveyAnswerDataForSave(
                            questionSeq = questionProductRatingSeq,
                            answer = SurveyAnswerData(
                                    chosenObjectiveAttrSeq = null,
                                    inputValue = null,
                                    ratingValue = null
                            ))), prodNo)
            surveyAnswerService.saveSurveyAnswer(reviewSeq, prodNo, surveyAnswers, ReviewChannel.Constants.WMP)
            fail("ReviewSurveyAnswerRequiredException 이 발생해야 한다.")
        } catch (e: Exception) {
            assertEquals(ReviewSurveyAnswerRequiredException::class.java, e::class.java)
        }
    }

    @Test
    fun `서베이 응답 삭제 - 상품질문 객관식에 대한 응답은 필수입니다 Exception`() {
        // given
        val reviewSeq = 1.toBigInteger()
        val prodNo = 1.toBigInteger()
        val cateCd = 4104849L

        val questionProductObj = tbSurveyQuestionRepository.save(
                getTbSurveyQuestion.apply {
                    typeCd = SurveyType.PRODUCT.code
                    inputTypeCd = SurveyInputType.OBJECTIVE.code
                    name = "사이즈"
                    managedName = "사이즈"
                })
        val questionProductObjSeq = questionProductObj.questionSeq!!
        val questionProductObjAttr = tbSurveyQuestionAttrObjectiveRepository.saveAll(
                listOf(
                        getTbSurveyQuestionAttrObjective.apply {
                            questionSeq = questionProductObjSeq
                            itemValue = "커요"
                        },
                        getTbSurveyQuestionAttrObjective.apply {
                            questionSeq = questionProductObjSeq
                            itemValue = "정사이즈에요"
                        },
                        getTbSurveyQuestionAttrObjective.apply {
                            questionSeq = questionProductObjSeq
                            itemValue = "작아요"
                        }
                ))

        setProdInfoAndCategoryMapping(prodNo, cateCd, questionProductObjSeq)

        surveyAnswerService.saveSurveyAnswer(reviewSeq, prodNo,
                                             listOf(SurveyAnswerDataForSave(
                                                     questionSeq = questionProductObjSeq,
                                                     answer = SurveyAnswerData(
                                                             chosenObjectiveAttrSeq = questionProductObjAttr[0].attrSeq,
                                                             inputValue = null,
                                                             ratingValue = null
                                                     )
                                             )), ReviewChannel.Constants.WMP)
        // then
        try {
            val surveyAnswers = surveyAnswerService.getValidSurveyAnswer(
                    listOf(SurveyAnswerDataForSave(
                            questionSeq = questionProductObjSeq,
                            answer = SurveyAnswerData(
                                    chosenObjectiveAttrSeq = null,
                                    inputValue = null,
                                    ratingValue = null
                            ))), prodNo)
            surveyAnswerService.saveSurveyAnswer(reviewSeq, prodNo, surveyAnswers, ReviewChannel.Constants.WMP)
            fail("ReviewSurveyAnswerRequiredException 이 발생해야 한다.")
        } catch (e: Exception) {
            assertEquals(ReviewSurveyAnswerRequiredException::class.java, e::class.java)
        }
    }

    @Test
    fun `서베이 응답 삭제 - 정상`() {
        // given
        val reviewSeq = 1.toBigInteger()
        val prodNo = 1.toBigInteger()
        val cateCd = 4104849L

        val questionCustomerObj = tbSurveyQuestionRepository.save(
                getTbSurveyQuestion.apply {
                    typeCd = SurveyType.CUSTOMER.code
                    inputTypeCd = SurveyInputType.OBJECTIVE.code
                    name = "평소 사이즈"
                    managedName = "평소 사이즈"
                }
        )
        val questionCustomerObjSeq = questionCustomerObj.questionSeq!!
        val questionCustomerObjAttr = tbSurveyQuestionAttrObjectiveRepository.saveAll(
                listOf(
                        getTbSurveyQuestionAttrObjective.apply {
                            this.questionSeq = questionCustomerObjSeq
                            itemValue = "44"
                        },
                        getTbSurveyQuestionAttrObjective.apply {
                            this.questionSeq = questionCustomerObjSeq
                            itemValue = "55"
                        },
                        getTbSurveyQuestionAttrObjective.apply {
                            this.questionSeq = questionCustomerObjSeq
                            itemValue = "66"
                        }
                )
        )

        val questionCustomerSub = tbSurveyQuestionRepository.save(
                getTbSurveyQuestion.apply {
                    typeCd = SurveyType.CUSTOMER.code
                    inputTypeCd = SurveyInputType.SUBJECTIVE.code
                    name = "키"
                    managedName = "키"
                }
        ).also {
            tbSurveyQuestionAttrSubjectiveRepository.save(
                    getTbSurveyQuestionAttrSubjective.apply {
                        this.questionSeq = it.questionSeq!!
                        itemUnit = "Cm"
                        validRangeStart = 0
                        validRangeEnd = 300
                    }
            )
        }
        val questionCustomerSubSeq = questionCustomerSub.questionSeq!!

        setProdInfoAndCategoryMapping(prodNo, cateCd, questionCustomerObjSeq, questionCustomerSubSeq)

        // when
        surveyAnswerService.saveSurveyAnswer(reviewSeq, prodNo,
                                             listOf(SurveyAnswerDataForSave(
                                                     questionSeq = questionCustomerObjSeq,
                                                     answer = SurveyAnswerData(
                                                             chosenObjectiveAttrSeq = questionCustomerObjAttr[0].attrSeq,
                                                             inputValue = null,
                                                             ratingValue = null
                                                     )),
                                                    SurveyAnswerDataForSave(
                                                            questionSeq = questionCustomerSubSeq,
                                                            answer = SurveyAnswerData(
                                                                    chosenObjectiveAttrSeq = null,
                                                                    inputValue = 150,
                                                                    ratingValue = null
                                                            ))
                                             ), ReviewChannel.Constants.WMP)

        surveyAnswerService.saveSurveyAnswer(reviewSeq, prodNo,
                                             listOf(SurveyAnswerDataForSave(
                                                     questionSeq = questionCustomerObjSeq,
                                                     answer = SurveyAnswerData(
                                                             chosenObjectiveAttrSeq = null,
                                                             inputValue = null,
                                                             ratingValue = null
                                                     )),
                                                    SurveyAnswerDataForSave(
                                                            questionSeq = questionCustomerSubSeq,
                                                            answer = SurveyAnswerData(
                                                                    chosenObjectiveAttrSeq = null,
                                                                    inputValue = null,
                                                                    ratingValue = null
                                                            )
                                                    )), ReviewChannel.Constants.WMP)

        // then
        with(tbReviewSurveyAnswerRepository.findByReviewSeqAndQuestionSeq(reviewSeq, questionCustomerObjSeq)) {
            assertNull(this)
        }
        with(tbReviewSurveyAnswerRepository.findByReviewSeqAndQuestionSeq(reviewSeq, questionCustomerSubSeq)) {
            assertNull(this)
        }
        with(tbReviewSurveyAnswerHistoryRepository.findAll()) {
            assertEquals(4, this.count(), "히스토리 저장 실패")
            assertEquals(reviewSeq, this[0].reviewSeq, "히스토리 reviewSeq 불일치")
            assertEquals(questionCustomerObjSeq, this[0].questionSeq, "히스토리 questionSeq 불일치")
            assertEquals(HistoryAction.CREATE.code, this[0].actionCd, "히스토리 action 불일치")
            assertEquals(SurveyInputType.OBJECTIVE.code, this[0].inputTypeCd, "히스토리 inputTypeCd 불일치")
            assertEquals(questionCustomerObjAttr[0].attrSeq, this[0].answerValue, "히스토리 answerValue 불일치")
            assertEquals(reviewSeq, this[1].reviewSeq, "히스토리 reviewSeq 불일치")
            assertEquals(questionCustomerSubSeq, this[1].questionSeq, "히스토리 questionSeq 불일치")
            assertEquals(HistoryAction.CREATE.code, this[1].actionCd, "히스토리 action 불일치")
            assertEquals(SurveyInputType.SUBJECTIVE.code, this[1].inputTypeCd, "히스토리 inputTypeCd 불일치")
            assertEquals(150, this[1].answerValue, "히스토리 answerValue 불일치")
            assertEquals(reviewSeq, this[2].reviewSeq, "히스토리 reviewSeq 불일치")
            assertEquals(questionCustomerObjSeq, this[2].questionSeq, "히스토리 questionSeq 불일치")
            assertEquals(HistoryAction.DELETE.code, this[2].actionCd, "히스토리 action 불일치")
            assertEquals(SurveyInputType.OBJECTIVE.code, this[2].inputTypeCd, "히스토리 inputTypeCd 불일치")
            assertNull(this[2].answerValue, "히스토리 answerValue 불일치")
            assertEquals(reviewSeq, this[3].reviewSeq, "히스토리 reviewSeq 불일치")
            assertEquals(questionCustomerSubSeq, this[3].questionSeq, "히스토리 questionSeq 불일치")
            assertEquals(HistoryAction.DELETE.code, this[3].actionCd, "히스토리 action 불일치")
            assertEquals(SurveyInputType.SUBJECTIVE.code, this[3].inputTypeCd, "히스토리 inputTypeCd 불일치")
            assertNull(this[3].answerValue, "히스토리 answerValue 불일치")
        }
    }

    @Test
    fun `응답한 질문에 대해 리뷰 스코어 가산`() {
        // given
        val reviewSeq: BigInteger
        var prodNo: BigInteger
        val mId = getTbReview.reviewMId
        val cateCd = 4104849L

        tbUserRepository.save(getTbUser.apply { this.mId = mId })
        tbReviewRepository.save(getTbReview).let {
            reviewSeq = it.reviewSeq!!
            prodNo = it.prodNo
        }

        val questionSeqProduct = tbSurveyQuestionRepository.save(
                getTbSurveyQuestion.apply {
                    typeCd = SurveyType.PRODUCT.code
                    inputTypeCd = SurveyInputType.RATING.code
                    name = "가격"
                    managedName = "가격"
                }).questionSeq!!

        val questionSeqCustomer = tbSurveyQuestionRepository.save(
                getTbSurveyQuestion.apply {
                    typeCd = SurveyType.CUSTOMER.code
                    inputTypeCd = SurveyInputType.SUBJECTIVE.code
                    name = "키"
                    managedName = "키"
                })
                .also {
                    tbSurveyQuestionAttrSubjectiveRepository.save(
                            getTbSurveyQuestionAttrSubjective.apply {
                                this.questionSeq = it.questionSeq!!
                                itemUnit = "Cm"
                                validRangeStart = 0
                                validRangeEnd = 300
                            }
                    )
                }.questionSeq!!

        setProdInfoAndCategoryMapping(prodNo, cateCd, questionSeqProduct, questionSeqCustomer)

        // when
        surveyAnswerService.saveSurveyAnswer(reviewSeq, prodNo,
                                             listOf(SurveyAnswerDataForSave(
                                                     questionSeq = questionSeqProduct,
                                                     answer = SurveyAnswerData(
                                                             chosenObjectiveAttrSeq = null,
                                                             inputValue = null,
                                                             ratingValue = 3
                                                     )),
                                                    SurveyAnswerDataForSave(
                                                            questionSeq = questionSeqCustomer,
                                                            answer = SurveyAnswerData(
                                                                    chosenObjectiveAttrSeq = null,
                                                                    inputValue = 150,
                                                                    ratingValue = null
                                                            ))
                                             ), ReviewChannel.Constants.WMP)
        scoreService.saveCalculateScore(mId, reviewSeq)

        // then
        with(tbReviewRepository.findByReviewSeq(reviewSeq)) {
            assertNotNull(this)
            assertEquals(3.8f, this.score, "등록시 응답 점수 가산 불일치")
        }

        surveyAnswerService.saveSurveyAnswer(reviewSeq, prodNo,
                                             listOf(SurveyAnswerDataForSave(
                                                     questionSeq = questionSeqProduct,
                                                     answer = SurveyAnswerData(
                                                             chosenObjectiveAttrSeq = null,
                                                             inputValue = null,
                                                             ratingValue = 1
                                                     )),
                                                    SurveyAnswerDataForSave(
                                                            questionSeq = questionSeqCustomer,
                                                            answer = SurveyAnswerData(
                                                                    chosenObjectiveAttrSeq = null,
                                                                    inputValue = null,
                                                                    ratingValue = null
                                                            ))
                                             ), ReviewChannel.Constants.WMP)
        scoreService.saveCalculateScore(mId, reviewSeq)

        // then
        with(tbReviewRepository.findByReviewSeq(reviewSeq)) {
            assertNotNull(this)
            assertEquals(2.8f, this.score, "수정시 응답 점수 가산 불일치")
        }
    }

    @Test
    fun `객관식 질문에 응답시 요약정보 반영`() {
        // given
        val reviewSeq1: BigInteger
        val reviewSeq2: BigInteger
        val prodNo = 1.toBigInteger()
        val cateCd = 4104849L
        var questionSeq: Long

        // 구매후기 등록
        tbReviewRepository.saveAll(listOf(
                getTbReview.apply {
                    this.prodNo = prodNo
                },
                getTbReview.apply {
                    this.prodNo = prodNo
                }
        )).apply {
            reviewSeq1 = this[0].reviewSeq!!
            reviewSeq2 = this[1].reviewSeq!!
        }

        val attrs = tbSurveyQuestionRepository.save(
                getTbSurveyQuestion.apply {
                    typeCd = SurveyType.CUSTOMER.code
                    inputTypeCd = SurveyInputType.OBJECTIVE.code
                    name = "평소 사이즈"
                    managedName = "평소 사이즈"
                }
        ).let {
            questionSeq = it.questionSeq!!
            tbSurveyQuestionAttrObjectiveRepository.saveAll(
                    listOf(
                            getTbSurveyQuestionAttrObjective.apply {
                                this.questionSeq = it.questionSeq!!
                                itemValue = "44"
                            },
                            getTbSurveyQuestionAttrObjective.apply {
                                this.questionSeq = it.questionSeq!!
                                itemValue = "55"
                            },
                            getTbSurveyQuestionAttrObjective.apply {
                                this.questionSeq = it.questionSeq!!
                                itemValue = "66"
                            }
                    )
            )
        }

        setProdInfoAndCategoryMapping(prodNo, cateCd, questionSeq)

        // when : 등록
        surveyAnswerService.saveSurveyAnswer(reviewSeq1, prodNo,
                                             listOf(SurveyAnswerDataForSave(
                                                     questionSeq = questionSeq,
                                                     answer = SurveyAnswerData(
                                                             chosenObjectiveAttrSeq = attrs[2].attrSeq,
                                                             inputValue = null,
                                                             ratingValue = null
                                                     ))
                                             ), ReviewChannel.Constants.WMP)
        surveyAnswerService.saveSurveyAnswer(reviewSeq2, prodNo,
                                             listOf(SurveyAnswerDataForSave(
                                                     questionSeq = questionSeq,
                                                     answer = SurveyAnswerData(
                                                             chosenObjectiveAttrSeq = attrs[2].attrSeq,
                                                             inputValue = null,
                                                             ratingValue = null
                                                     ))
                                             ), ReviewChannel.Constants.WMP)

        // then
        with(tbReviewSurveyObjectiveSummaryByProdRepository.findAll()) {
            assertEquals(1, this.count())
            assertEquals(prodNo, this[0].prodNo, "객관식 요약정보 prodNo 불일치")
            assertEquals(questionSeq, this[0].questionSeq, "객관식 요약정보 questionSeq 불일치")
            assertEquals(attrs[2].attrSeq, this[0].chosenObjectiveAttrSeq, "객관식 요약정보 chosenObjectiveAttrSeq 불일치")
            assertEquals(2, this[0].totalChosenCount, "등록시 객관식 속성을 선택한 총 횟수 불일치")
        }
        with(tbReviewSurveyObjectiveSummaryByChannelProdRepository.findAll()) {
            assertEquals(1, this.count())
            assertEquals(prodNo, this[0].prodNo, "객관식 요약정보 prodNo 불일치")
            assertEquals(ReviewChannel.Constants.WMP, this[0].reviewChannel, "객관식 요약정보 reviewChannel 불일치")
            assertEquals(questionSeq, this[0].questionSeq, "객관식 요약정보 questionSeq 불일치")
            assertEquals(attrs[2].attrSeq, this[0].chosenObjectiveAttrSeq, "객관식 요약정보 chosenObjectiveAttrSeq 불일치")
            assertEquals(2, this[0].totalChosenCount, "등록시 객관식 속성을 선택한 총 횟수 불일치")
        }

        // when : 수정
        surveyAnswerService.saveSurveyAnswer(reviewSeq2, prodNo,
                                             listOf(SurveyAnswerDataForSave(
                                                     questionSeq = questionSeq,
                                                     answer = SurveyAnswerData(
                                                             chosenObjectiveAttrSeq = attrs[0].attrSeq,
                                                             inputValue = null,
                                                             ratingValue = null
                                                     ))
                                             ), ReviewChannel.Constants.WMP)

        // then
        with(tbReviewSurveyObjectiveSummaryByProdRepository.findAll()) {
            assertEquals(2, this.count())
            assertEquals(prodNo, this[0].prodNo, "객관식 요약정보 prodNo 불일치")
            assertEquals(questionSeq, this[0].questionSeq, "객관식 요약정보 questionSeq 불일치")
            assertEquals(attrs[0].attrSeq, this[0].chosenObjectiveAttrSeq, "객관식 요약정보 chosenObjectiveAttrSeq 불일치")
            assertEquals(1, this[0].totalChosenCount, "수정시 객관식 속성을 선택한 총 횟수 불일치")
            assertEquals(prodNo, this[1].prodNo, "객관식 요약정보 prodNo 불일치")
            assertEquals(questionSeq, this[1].questionSeq, "객관식 요약정보 questionSeq 불일치")
            assertEquals(attrs[2].attrSeq, this[1].chosenObjectiveAttrSeq, "객관식 요약정보 chosenObjectiveAttrSeq 불일치")
            assertEquals(1, this[1].totalChosenCount, "수정시 객관식 속성을 선택한 총 횟수 불일치")
        }
        with(tbReviewSurveyObjectiveSummaryByChannelProdRepository.findAll()) {
            assertEquals(2, this.count())
            assertEquals(prodNo, this[0].prodNo, "객관식 요약정보 prodNo 불일치")
            assertEquals(ReviewChannel.Constants.WMP, this[0].reviewChannel, "객관식 요약정보 reviewChannel 불일치")
            assertEquals(questionSeq, this[0].questionSeq, "객관식 요약정보 questionSeq 불일치")
            assertEquals(attrs[0].attrSeq, this[0].chosenObjectiveAttrSeq, "객관식 요약정보 chosenObjectiveAttrSeq 불일치")
            assertEquals(1, this[0].totalChosenCount, "수정시 객관식 속성을 선택한 총 횟수 불일치")
            assertEquals(prodNo, this[1].prodNo, "객관식 요약정보 prodNo 불일치")
            assertEquals(ReviewChannel.Constants.WMP, this[1].reviewChannel, "객관식 요약정보 reviewChannel 불일치")
            assertEquals(questionSeq, this[1].questionSeq, "객관식 요약정보 questionSeq 불일치")
            assertEquals(attrs[2].attrSeq, this[1].chosenObjectiveAttrSeq, "객관식 요약정보 chosenObjectiveAttrSeq 불일치")
            assertEquals(1, this[1].totalChosenCount, "수정시 객관식 속성을 선택한 총 횟수 불일치")
        }
    }

    @Test
    fun `별점 질문에 응답시 요약정보 반영`() {
        // given
        val reviewSeq1: BigInteger
        val reviewSeq2: BigInteger
        val prodNo = 1.toBigInteger()

        // 구매후기 등록
        tbReviewRepository.saveAll(listOf(
                getTbReview.apply {
                    this.prodNo = prodNo
                },
                getTbReview.apply {
                    this.prodNo = prodNo
                }
        )).apply {
            reviewSeq1 = this[0].reviewSeq!!
            reviewSeq2 = this[1].reviewSeq!!
        }

        val questionSeqProduct = tbSurveyQuestionRepository.save(
                getTbSurveyQuestion.apply {
                    typeCd = SurveyType.PRODUCT.code
                    inputTypeCd = SurveyInputType.RATING.code
                    name = "가격"
                    managedName = "가격"
                }).questionSeq!!

        // when : 등록
        surveyAnswerService.saveSurveyAnswer(reviewSeq1, prodNo,
                                             listOf(SurveyAnswerDataForSave(
                                                     questionSeq = questionSeqProduct,
                                                     answer = SurveyAnswerData(
                                                             chosenObjectiveAttrSeq = null,
                                                             inputValue = null,
                                                             ratingValue = 3
                                                     ))
                                             ), ReviewChannel.Constants.WMP)
        surveyAnswerService.saveSurveyAnswer(reviewSeq2, prodNo,
                                             listOf(SurveyAnswerDataForSave(
                                                     questionSeq = questionSeqProduct,
                                                     answer = SurveyAnswerData(
                                                             chosenObjectiveAttrSeq = null,
                                                             inputValue = null,
                                                             ratingValue = 3
                                                     ))
                                             ), ReviewChannel.Constants.WMP)

        // then
        with(tbReviewSurveyRatingSummaryByProdRepository.findAll()) {
            assertEquals(1, this.count())
            assertEquals(prodNo, this[0].prodNo, "")
            assertEquals(questionSeqProduct, this[0].questionSeq, "")
            assertEquals(3, this[0].ratingValue, "")
            assertEquals(2, this[0].totalRatingCount, "별점 총 횟수 불일치")
        }
        with(tbReviewSurveyRatingSummaryByChannelProdRepository.findAll()) {
            assertEquals(1, this.count())
            assertEquals(prodNo, this[0].prodNo, "")
            assertEquals(ReviewChannel.Constants.WMP, this[0].reviewChannel)
            assertEquals(questionSeqProduct, this[0].questionSeq, "")
            assertEquals(3, this[0].ratingValue, "")
            assertEquals(2, this[0].totalRatingCount, "별점 총 횟수 불일치")
        }

        // when : 수정
        surveyAnswerService.saveSurveyAnswer(reviewSeq2, prodNo,
                                             listOf(SurveyAnswerDataForSave(
                                                     questionSeq = questionSeqProduct,
                                                     answer = SurveyAnswerData(
                                                             chosenObjectiveAttrSeq = null,
                                                             inputValue = null,
                                                             ratingValue = 5
                                                     ))
                                             ), ReviewChannel.Constants.WMP)

        // then
        with(tbReviewSurveyRatingSummaryByProdRepository.findAll()) {
            assertEquals(2, this.count())
            assertEquals(prodNo, this[0].prodNo, "별점 요약정보 prodNo 불일치")
            assertEquals(questionSeqProduct, this[0].questionSeq, "별점 요약정보 questionSeq 불일치")
            assertEquals(3, this[0].ratingValue, "별점 요약정보 ratingValue 불일치")
            assertEquals(1, this[0].totalRatingCount, "별점 요약정보 totalRatingCount 불일치")
            assertEquals(prodNo, this[1].prodNo, "별점 요약정보 prodNo 불일치")
            assertEquals(questionSeqProduct, this[1].questionSeq, "별점 요약정보 questionSeq 불일치")
            assertEquals(5, this[1].ratingValue, "별점 요약정보 ratingValue 불일치")
            assertEquals(1, this[1].totalRatingCount, "별점 요약정보 totalRatingCount 불일치")
        }
        with(tbReviewSurveyRatingSummaryByChannelProdRepository.findAll()) {
            assertEquals(2, this.count())
            assertEquals(prodNo, this[0].prodNo, "별점 요약정보 prodNo 불일치")
            assertEquals(ReviewChannel.Constants.WMP, this[0].reviewChannel)
            assertEquals(questionSeqProduct, this[0].questionSeq, "별점 요약정보 questionSeq 불일치")
            assertEquals(3, this[0].ratingValue, "별점 요약정보 ratingValue 불일치")
            assertEquals(1, this[0].totalRatingCount, "별점 요약정보 totalRatingCount 불일치")
            assertEquals(prodNo, this[1].prodNo, "별점 요약정보 prodNo 불일치")
            assertEquals(ReviewChannel.Constants.WMP, this[1].reviewChannel)
            assertEquals(questionSeqProduct, this[1].questionSeq, "별점 요약정보 questionSeq 불일치")
            assertEquals(5, this[1].ratingValue, "별점 요약정보 ratingValue 불일치")
            assertEquals(1, this[1].totalRatingCount, "별점 요약정보 totalRatingCount 불일치")
        }
    }

    @Test
    fun `서베이 요약정보 갱신, 서베이 데이터가 없으면 Summary 데이터는 생성되지 않는다`() {
        surveyTestData.cleanUp()

        surveyAnswerService.setCalculatedSurveyProdInfo(152845341.toBigInteger())
        surveyAnswerService.setCalculatedSurveyProdInfo(258972042.toBigInteger())

        tbReviewSurveyObjectiveSummaryByProdRepository.findAll().run {
            assertEquals(0, count(), "상품별 객관식 응답 개수")
        }

        tbReviewSurveyRatingSummaryByProdRepository.findAll().run {
            assertEquals(0, count(), "상품별 별점형 응답 개수")
        }

        tbReviewSurveyObjectiveSummaryByChannelProdRepository.findAll().run {
            assertEquals(0, count(), "채널 상품별 객관식 응답 개수")
        }
        tbReviewSurveyRatingSummaryByChannelProdRepository.findAll().run {
            assertEquals(0, count(), "채널 상품별 별점형 응답 개수")
        }
    }

    @Test
    fun `서베이 요약정보 갱신, 서베이 데이터가 있으면 Summary 데이터는 갱신되어야 한다`() {
        surveyTestData.cleanUp()
        val summaryData = surveyTestData.surveySummaryDataSetup()

        // 정상 갱신 되는지 확인용 오 데이터
        tbReviewSurveyObjectiveSummaryByProdRepository.save(getTbReviewSurveyObjectiveSummaryByProd.apply {
            prodNo = 152845341.toBigInteger()
            questionSeq = summaryData.question.productObjective.questionSeq!!
            chosenObjectiveAttrSeq = 3.toLong()
            totalChosenCount = 100L
        })

        tbReviewSurveyRatingSummaryByProdRepository.save(getTbReviewSurveyRatingSummaryByProd.apply {
            prodNo = 152845341.toBigInteger()
            questionSeq = summaryData.question.productRating.questionSeq!!
            ratingValue = 3.toLong()
            totalRatingCount = 100L
        })

        surveyAnswerService.setCalculatedSurveyProdInfo(152845341.toBigInteger())
        surveyAnswerService.setCalculatedSurveyProdInfo(258972042.toBigInteger())

        tbReviewSurveyObjectiveSummaryByProdRepository.findAll().run {
            assertEquals(2, count(), "상품별 객관식 응답 개수")

            forEach {
                when (it.prodNo) {
                    152845341.toBigInteger() -> {
                        assertEquals(summaryData.question.productObjective.questionSeq, it.questionSeq, "questionSeq")
                        assertEquals(3L, it.chosenObjectiveAttrSeq, "chosenObjectiveAttrSeq")
                        assertEquals(1L, it.totalChosenCount, "totalChosenCount")
                    }
                    258972042.toBigInteger() -> {
                        assertEquals(summaryData.question.productObjective.questionSeq, it.questionSeq, "questionSeq")
                        assertEquals(4L, it.chosenObjectiveAttrSeq, "chosenObjectiveAttrSeq")
                        assertEquals(1L, it.totalChosenCount, "totalChosenCount")
                    }
                    else                     -> {
                        fail("unexpected prodNo")
                    }
                }
            }
        }

        tbReviewSurveyRatingSummaryByProdRepository.findAll().run {
            assertEquals(2, count(), "상품별 별점형 응답 개수")

            forEach {
                when (it.prodNo) {
                    152845341.toBigInteger() -> {
                        assertEquals(summaryData.question.productRating.questionSeq, it.questionSeq, "questionSeq")
                        assertEquals(3L, it.ratingValue, "ratingValue")
                        assertEquals(1L, it.totalRatingCount, "totalRatingCount")
                    }
                    258972042.toBigInteger() -> {
                        assertEquals(summaryData.question.productRating.questionSeq, it.questionSeq, "questionSeq")
                        assertEquals(5L, it.ratingValue, "ratingValue")
                        assertEquals(1L, it.totalRatingCount, "totalRatingCount")
                    }
                    else                     -> {
                        fail("unexpected prodNo")
                    }
                }
            }
        }
    }

    @Test
    fun `서베이 채널 요약정보 갱신, 서베이 데이터가 있으면 Summary 채널 데이터는 갱신되어야 한다`() {
        surveyTestData.cleanUp()
        val summaryData = surveyTestData.surveySummaryDataSetup()

        // 정상 갱신 되는지 확인용 오 데이터
        tbReviewSurveyObjectiveSummaryByChannelProdRepository.save(getTbReviewSurveyObjectiveSummaryByChannelProd.apply {
            prodNo = 152845341.toBigInteger()
            reviewChannel = ReviewChannel.WMP.constant
            questionSeq = summaryData.question.productObjective.questionSeq!!
            chosenObjectiveAttrSeq = 3.toLong()
            totalChosenCount = 100L
        })

        tbReviewSurveyRatingSummaryByChannelProdRepository.save(getTbReviewSurveyRatingSummaryByChannelProd.apply {
            prodNo = 152845341.toBigInteger()
            reviewChannel = ReviewChannel.WMP.constant
            questionSeq = summaryData.question.productRating.questionSeq!!
            ratingValue = 3.toLong()
            totalRatingCount = 100L
        })

        surveyAnswerService.setCalculatedSurveyChannelProdInfo(152845341.toBigInteger(), ReviewChannel.WMP.constant)
        surveyAnswerService.setCalculatedSurveyChannelProdInfo(258972042.toBigInteger(), ReviewChannel.WMP.constant)

        tbReviewSurveyObjectiveSummaryByChannelProdRepository.findAll().run {
            assertEquals(2, count(), "채널 상품별 객관식 응답 개수")

            forEach {
                when (it.prodNo) {
                    152845341.toBigInteger() -> {
                        assertEquals(ReviewChannel.WMP.constant, it.reviewChannel, "reviewChannel")
                        assertEquals(summaryData.question.productObjective.questionSeq, it.questionSeq, "questionSeq")
                        assertEquals(3L, it.chosenObjectiveAttrSeq, "chosenObjectiveAttrSeq")
                        assertEquals(1L, it.totalChosenCount, "totalChosenCount")
                    }
                    258972042.toBigInteger() -> {
                        assertEquals(ReviewChannel.WMP.constant, it.reviewChannel, "reviewChannel")
                        assertEquals(summaryData.question.productObjective.questionSeq, it.questionSeq, "questionSeq")
                        assertEquals(4L, it.chosenObjectiveAttrSeq, "chosenObjectiveAttrSeq")
                        assertEquals(1L, it.totalChosenCount, "totalChosenCount")
                    }
                    else                     -> {
                        fail("unexpected prodNo")
                    }
                }
            }
        }

        tbReviewSurveyRatingSummaryByChannelProdRepository.findAll().run {
            assertEquals(2, count(), "채널 상품별 별점형 응답 개수")

            forEach {
                when (it.prodNo) {
                    152845341.toBigInteger() -> {
                        assertEquals(ReviewChannel.WMP.constant, it.reviewChannel, "reviewChannel")
                        assertEquals(summaryData.question.productRating.questionSeq, it.questionSeq, "questionSeq")
                        assertEquals(3L, it.ratingValue, "ratingValue")
                        assertEquals(1L, it.totalRatingCount, "totalRatingCount")
                    }
                    258972042.toBigInteger() -> {
                        assertEquals(ReviewChannel.WMP.constant, it.reviewChannel, "reviewChannel")
                        assertEquals(summaryData.question.productRating.questionSeq, it.questionSeq, "questionSeq")
                        assertEquals(5L, it.ratingValue, "ratingValue")
                        assertEquals(1L, it.totalRatingCount, "totalRatingCount")
                    }
                    else                     -> {
                        fail("unexpected prodNo")
                    }
                }
            }
        }
    }

    @Test
    fun `서베이 요약정보 갱신, 안쓰게된 질문 포함하여, 서베이 데이터가 있으면 Summary 데이터는 갱신되어야 한다`() {
        surveyTestData.cleanUp()
        val summaryData = surveyTestData.surveySummaryDataSetup()

        tbReviewSurveyObjectiveSummaryByProdRepository.save(getTbReviewSurveyObjectiveSummaryByProd.apply {
            prodNo = 152845341.toBigInteger()
            questionSeq = summaryData.question.productObjective.questionSeq!!
            chosenObjectiveAttrSeq = 3.toLong()
        })

        tbReviewSurveyRatingSummaryByProdRepository.save(getTbReviewSurveyRatingSummaryByProd.apply {
            prodNo = 152845341.toBigInteger()
            questionSeq = summaryData.question.productRating.questionSeq!!
            ratingValue = 3.toLong()
        })

        tbSurveyQuestionRepository.findAll().forEach {
            it.useYn = YnFlag.Const.N
            tbSurveyQuestionRepository.save(it)
        }

        surveyAnswerService.setCalculatedSurveyProdInfo(152845341.toBigInteger())
        surveyAnswerService.setCalculatedSurveyProdInfo(258972042.toBigInteger())

        tbReviewSurveyObjectiveSummaryByProdRepository.findAll().run {
            assertEquals(2, count(), "상품별 객관식 응답 개수")

            forEach {
                when (it.prodNo) {
                    152845341.toBigInteger() -> {
                        assertEquals(summaryData.question.productObjective.questionSeq, it.questionSeq, "questionSeq")
                        assertEquals(3L, it.chosenObjectiveAttrSeq, "chosenObjectiveAttrSeq")
                        assertEquals(1L, it.totalChosenCount, "totalChosenCount")
                    }
                    258972042.toBigInteger() -> {
                        assertEquals(summaryData.question.productObjective.questionSeq, it.questionSeq, "questionSeq")
                        assertEquals(4L, it.chosenObjectiveAttrSeq, "chosenObjectiveAttrSeq")
                        assertEquals(1L, it.totalChosenCount, "totalChosenCount")
                    }
                    else                     -> {
                        fail("unexpected prodNo")
                    }
                }
            }
        }

        tbReviewSurveyRatingSummaryByProdRepository.findAll().run {
            assertEquals(2, count(), "상품별 별점형 응답 개수")

            forEach {
                when (it.prodNo) {
                    152845341.toBigInteger() -> {
                        assertEquals(summaryData.question.productRating.questionSeq, it.questionSeq, "questionSeq")
                        assertEquals(3L, it.ratingValue, "ratingValue")
                        assertEquals(1L, it.totalRatingCount, "totalRatingCount")
                    }
                    258972042.toBigInteger() -> {
                        assertEquals(summaryData.question.productRating.questionSeq, it.questionSeq, "questionSeq")
                        assertEquals(5L, it.ratingValue, "ratingValue")
                        assertEquals(1L, it.totalRatingCount, "totalRatingCount")
                    }
                    else                     -> {
                        fail("unexpected prodNo")
                    }
                }
            }
        }
    }

    @Test
    fun `서베이 요약정보 갱신, 대답이 없어진 잔여 Summary 데이터는 갱신되어야 한다`() {
        surveyTestData.cleanUp()
        val summaryData = surveyTestData.surveySummaryDataSetup()

        // dirty summary data
        tbReviewSurveyObjectiveSummaryByProdRepository.save(getTbReviewSurveyObjectiveSummaryByProd.apply {
            prodNo = 152845341.toBigInteger()
            questionSeq = 111
            chosenObjectiveAttrSeq = 222.toLong()
            totalChosenCount = 100L
        })
        tbReviewSurveyRatingSummaryByProdRepository.save(getTbReviewSurveyRatingSummaryByProd.apply {
            prodNo = 152845341.toBigInteger()
            questionSeq = 222
            ratingValue = 333.toLong()
            totalRatingCount = 100L
        })

        surveyAnswerService.setCalculatedSurveyProdInfo(152845341.toBigInteger())
        surveyAnswerService.setCalculatedSurveyProdInfo(258972042.toBigInteger())

        tbReviewSurveyObjectiveSummaryByProdRepository.findAll().run {
            assertEquals(3, count(), "상품별 객관식 응답 개수")

            forEach {
                if (it.questionSeq == summaryData.question.productObjective.questionSeq) {
                    when (it.prodNo) {
                        152845341.toBigInteger() -> {
                            assertEquals(3L, it.chosenObjectiveAttrSeq, "chosenObjectiveAttrSeq")
                            assertEquals(1L, it.totalChosenCount, "totalChosenCount")
                        }
                        258972042.toBigInteger() -> {
                            assertEquals(4L, it.chosenObjectiveAttrSeq, "chosenObjectiveAttrSeq")
                            assertEquals(1L, it.totalChosenCount, "totalChosenCount")
                        }
                        else                     -> {
                            fail("unexpected prodNo")
                        }
                    }
                } else {
                    when (it.prodNo) {
                        152845341.toBigInteger() -> {
                            assertEquals(222L, it.chosenObjectiveAttrSeq, "chosenObjectiveAttrSeq")
                            assertEquals(0L, it.totalChosenCount, "totalChosenCount")
                        }
                        else                     -> {
                            fail("unexpected prodNo")
                        }
                    }
                }
            }
        }

        tbReviewSurveyRatingSummaryByProdRepository.findAll().run {
            assertEquals(3, count(), "상품별 별점형 응답 개수")

            forEach {
                if (it.questionSeq == summaryData.question.productRating.questionSeq) {
                    when (it.prodNo) {
                        152845341.toBigInteger() -> {
                            assertEquals(3L, it.ratingValue, "ratingValue")
                            assertEquals(1L, it.totalRatingCount, "totalRatingCount")
                        }
                        258972042.toBigInteger() -> {
                            assertEquals(5L, it.ratingValue, "ratingValue")
                            assertEquals(1L, it.totalRatingCount, "totalRatingCount")
                        }
                        else                     -> {
                            fail("unexpected prodNo")
                        }
                    }
                } else {
                    when (it.prodNo) {
                        152845341.toBigInteger() -> {
                            assertEquals(333L, it.ratingValue, "ratingValue")
                            assertEquals(0L, it.totalRatingCount, "totalRatingCount")
                        }
                        else                     -> {
                            fail("unexpected prodNo")
                        }
                    }
                }
            }
        }
    }

    @Test
    fun `채널 서베이 요약정보 갱신, 안쓰게된 질문 포함하여, 서베이 데이터가 있으면 Summary 채널 데이터는 갱신되어야 한다`() {
        surveyTestData.cleanUp()
        val summaryData = surveyTestData.surveySummaryDataSetup()

        tbReviewSurveyObjectiveSummaryByChannelProdRepository.save(getTbReviewSurveyObjectiveSummaryByChannelProd.apply {
            prodNo = 152845341.toBigInteger()
            questionSeq = summaryData.question.productObjective.questionSeq!!
            chosenObjectiveAttrSeq = 3.toLong()
        })

        tbReviewSurveyRatingSummaryByChannelProdRepository.save(getTbReviewSurveyRatingSummaryByChannelProd.apply {
            prodNo = 152845341.toBigInteger()
            questionSeq = summaryData.question.productRating.questionSeq!!
            ratingValue = 3.toLong()
        })

        tbSurveyQuestionRepository.findAll().forEach {
            it.useYn = YnFlag.Const.N
            tbSurveyQuestionRepository.save(it)
        }

        surveyAnswerService.setCalculatedSurveyChannelProdInfo(152845341.toBigInteger(), ReviewChannel.WMP.constant)
        surveyAnswerService.setCalculatedSurveyChannelProdInfo(258972042.toBigInteger(), ReviewChannel.WMP.constant)

        tbReviewSurveyObjectiveSummaryByChannelProdRepository.findAll().run {
            assertEquals(2, count(), "상품별 객관식 응답 개수")

            forEach {
                when (it.prodNo) {
                    152845341.toBigInteger() -> {
                        assertEquals(ReviewChannel.WMP.constant, it.reviewChannel, "reviewChannel")
                        assertEquals(summaryData.question.productObjective.questionSeq, it.questionSeq, "questionSeq")
                        assertEquals(3L, it.chosenObjectiveAttrSeq, "chosenObjectiveAttrSeq")
                        assertEquals(1L, it.totalChosenCount, "totalChosenCount")
                    }
                    258972042.toBigInteger() -> {
                        assertEquals(ReviewChannel.WMP.constant, it.reviewChannel, "reviewChannel")
                        assertEquals(summaryData.question.productObjective.questionSeq, it.questionSeq, "questionSeq")
                        assertEquals(4L, it.chosenObjectiveAttrSeq, "chosenObjectiveAttrSeq")
                        assertEquals(1L, it.totalChosenCount, "totalChosenCount")
                    }
                    else                     -> {
                        fail("unexpected prodNo")
                    }
                }
            }
        }

        tbReviewSurveyRatingSummaryByChannelProdRepository.findAll().run {
            assertEquals(2, count(), "상품별 별점형 응답 개수")

            forEach {
                when (it.prodNo) {
                    152845341.toBigInteger() -> {
                        assertEquals(ReviewChannel.WMP.constant, it.reviewChannel, "reviewChannel")
                        assertEquals(summaryData.question.productRating.questionSeq, it.questionSeq, "questionSeq")
                        assertEquals(3L, it.ratingValue, "ratingValue")
                        assertEquals(1L, it.totalRatingCount, "totalRatingCount")
                    }
                    258972042.toBigInteger() -> {
                        assertEquals(ReviewChannel.WMP.constant, it.reviewChannel, "reviewChannel")
                        assertEquals(summaryData.question.productRating.questionSeq, it.questionSeq, "questionSeq")
                        assertEquals(5L, it.ratingValue, "ratingValue")
                        assertEquals(1L, it.totalRatingCount, "totalRatingCount")
                    }
                    else                     -> {
                        fail("unexpected prodNo")
                    }
                }
            }
        }
    }

    @Test
    fun `채널 서베이 요약정보 갱신, 대답이 없어진 잔여 Summary 채널 데이터는 갱신되어야 한다`() {
        surveyTestData.cleanUp()
        val summaryData = surveyTestData.surveySummaryDataSetup()

        // dirty summary data
        tbReviewSurveyObjectiveSummaryByChannelProdRepository.save(getTbReviewSurveyObjectiveSummaryByChannelProd.apply {
            prodNo = 152845341.toBigInteger()
            questionSeq = 111
            chosenObjectiveAttrSeq = 222.toLong()
            totalChosenCount = 100L
        })

        tbReviewSurveyRatingSummaryByChannelProdRepository.save(getTbReviewSurveyRatingSummaryByChannelProd.apply {
            prodNo = 152845341.toBigInteger()
            questionSeq = 222
            ratingValue = 333.toLong()
            totalRatingCount = 100L
        })

        surveyAnswerService.setCalculatedSurveyChannelProdInfo(152845341.toBigInteger(), ReviewChannel.WMP.constant)
        surveyAnswerService.setCalculatedSurveyChannelProdInfo(258972042.toBigInteger(), ReviewChannel.WMP.constant)

        tbReviewSurveyObjectiveSummaryByChannelProdRepository.findAll().run {
            assertEquals(3, count(), "상품별 객관식 응답 개수")

            forEach {
                if (it.questionSeq == summaryData.question.productObjective.questionSeq) {
                    when (it.prodNo) {
                        152845341.toBigInteger() -> {
                            assertEquals(ReviewChannel.WMP.constant, it.reviewChannel, "reviewChannel")
                            assertEquals(3L, it.chosenObjectiveAttrSeq, "chosenObjectiveAttrSeq")
                            assertEquals(1L, it.totalChosenCount, "totalChosenCount")
                        }
                        258972042.toBigInteger() -> {
                            assertEquals(ReviewChannel.WMP.constant, it.reviewChannel, "reviewChannel")
                            assertEquals(4L, it.chosenObjectiveAttrSeq, "chosenObjectiveAttrSeq")
                            assertEquals(1L, it.totalChosenCount, "totalChosenCount")
                        }
                        else                     -> {
                            fail("unexpected prodNo")
                        }
                    }
                } else {
                    when (it.prodNo) {
                        152845341.toBigInteger() -> {
                            assertEquals(ReviewChannel.WMP.constant, it.reviewChannel, "reviewChannel")
                            assertEquals(222L, it.chosenObjectiveAttrSeq, "chosenObjectiveAttrSeq")
                            assertEquals(0L, it.totalChosenCount, "totalChosenCount")
                        }
                        else                     -> {
                            fail("unexpected prodNo")
                        }
                    }
                }
            }
        }

        tbReviewSurveyRatingSummaryByChannelProdRepository.findAll().run {
            assertEquals(3, count(), "상품별 별점형 응답 개수")

            forEach {
                if (it.questionSeq == summaryData.question.productRating.questionSeq) {
                    when (it.prodNo) {
                        152845341.toBigInteger() -> {
                            assertEquals(ReviewChannel.WMP.constant, it.reviewChannel, "reviewChannel")
                            assertEquals(3L, it.ratingValue, "ratingValue")
                            assertEquals(1L, it.totalRatingCount, "totalRatingCount")
                        }
                        258972042.toBigInteger() -> {
                            assertEquals(ReviewChannel.WMP.constant, it.reviewChannel, "reviewChannel")
                            assertEquals(5L, it.ratingValue, "ratingValue")
                            assertEquals(1L, it.totalRatingCount, "totalRatingCount")
                        }
                        else                     -> {
                            fail("unexpected prodNo")
                        }
                    }
                } else {
                    when (it.prodNo) {
                        152845341.toBigInteger() -> {
                            assertEquals(ReviewChannel.WMP.constant, it.reviewChannel, "reviewChannel")
                            assertEquals(333L, it.ratingValue, "ratingValue")
                            assertEquals(0L, it.totalRatingCount, "totalRatingCount")
                        }
                        else                     -> {
                            fail("unexpected prodNo")
                        }
                    }
                }


            }
        }
    }

    @Test
    fun `서베이 요약정보 갱신, 가감 가능으로 Summary 데이터가 갱신돠어야 한다`() {
        surveyTestData.cleanUp()
        val summaryData = surveyTestData.surveySummaryDataSetup()

        tbReviewSurveyObjectiveSummaryByProdRepository.save(getTbReviewSurveyObjectiveSummaryByProd.apply {
            prodNo = 152845341.toBigInteger()
            questionSeq = summaryData.question.productObjective.questionSeq!!
            chosenObjectiveAttrSeq = 3.toLong()
        })

        tbReviewSurveyRatingSummaryByProdRepository.save(getTbReviewSurveyRatingSummaryByProd.apply {
            prodNo = 152845341.toBigInteger()
            questionSeq = summaryData.question.productRating.questionSeq!!
            ratingValue = 3.toLong()
        })

        surveyAnswerService.setCalculatedSurveyProdInfo(152845341.toBigInteger())
        surveyAnswerService.setCalculatedSurveyProdInfo(258972042.toBigInteger())

        tbReviewSurveyObjectiveSummaryByProdRepository.findAll().run {
            assertEquals(2, count(), "상품별 객관식 응답 개수")

            forEach {
                when (it.prodNo) {
                    152845341.toBigInteger() -> {
                        assertEquals(summaryData.question.productObjective.questionSeq, it.questionSeq, "questionSeq")
                        assertEquals(3L, it.chosenObjectiveAttrSeq, "chosenObjectiveAttrSeq")
                        assertEquals(1L, it.totalChosenCount, "totalChosenCount")
                    }
                    258972042.toBigInteger() -> {
                        assertEquals(summaryData.question.productObjective.questionSeq, it.questionSeq, "questionSeq")
                        assertEquals(4L, it.chosenObjectiveAttrSeq, "chosenObjectiveAttrSeq")
                        assertEquals(1L, it.totalChosenCount, "totalChosenCount")
                    }
                    else                     -> {
                        fail("unexpected prodNo")
                    }
                }
            }
        }

        tbReviewSurveyRatingSummaryByProdRepository.findAll().run {
            assertEquals(2, count(), "상품별 별점형 응답 개수")

            forEach {
                when (it.prodNo) {
                    152845341.toBigInteger() -> {
                        assertEquals(summaryData.question.productRating.questionSeq, it.questionSeq, "questionSeq")
                        assertEquals(3L, it.ratingValue, "ratingValue")
                        assertEquals(1L, it.totalRatingCount, "totalRatingCount")
                    }
                    258972042.toBigInteger() -> {
                        assertEquals(summaryData.question.productRating.questionSeq, it.questionSeq, "questionSeq")
                        assertEquals(5L, it.ratingValue, "ratingValue")
                        assertEquals(1L, it.totalRatingCount, "totalRatingCount")
                    }
                    else                     -> {
                        fail("unexpected prodNo")
                    }
                }
            }
        }

        val tbReviewListOfProd1 = tbReviewRepository.findByProdNoIn(listOf(152845341.toBigInteger()))
        val tbReviewListOfProd2 = tbReviewRepository.findByProdNoIn(listOf(258972042.toBigInteger()))

        // 블라인드 된 리뷰 계산 확인용 블라인드 처리
        tbReviewRepository.save(tbReviewListOfProd1[0].apply { blindYn = YnFlag.Const.N })

        surveyAnswerService.setCalculatedSurveyProdInfo(152845341.toBigInteger(),
                                                        tbReviewListOfProd1[0].reviewSeq!!,
                                                        PlusMinusSign.MINUS)
        surveyAnswerService.setCalculatedSurveyProdInfo(258972042.toBigInteger(),
                                                        tbReviewListOfProd2[0].reviewSeq!!,
                                                        PlusMinusSign.MINUS)

        tbReviewSurveyObjectiveSummaryByProdRepository.findAll().run {
            assertEquals(2, count(), "상품별 객관식 응답 개수")

            forEach {
                when (it.prodNo) {
                    152845341.toBigInteger() -> {
                        assertEquals(summaryData.question.productObjective.questionSeq, it.questionSeq, "questionSeq")
                        assertEquals(3L, it.chosenObjectiveAttrSeq, "chosenObjectiveAttrSeq")
                        assertEquals(0L, it.totalChosenCount, "totalChosenCount")
                    }
                    258972042.toBigInteger() -> {
                        assertEquals(summaryData.question.productObjective.questionSeq, it.questionSeq, "questionSeq")
                        assertEquals(4L, it.chosenObjectiveAttrSeq, "chosenObjectiveAttrSeq")
                        assertEquals(0L, it.totalChosenCount, "totalChosenCount")
                    }
                    else                     -> {
                        fail("unexpected prodNo")
                    }
                }
            }
        }

        tbReviewSurveyRatingSummaryByProdRepository.findAll().run {
            assertEquals(2, count(), "상품별 별점형 응답 개수")

            forEach {
                when (it.prodNo) {
                    152845341.toBigInteger() -> {
                        assertEquals(summaryData.question.productRating.questionSeq, it.questionSeq, "questionSeq")
                        assertEquals(3L, it.ratingValue, "ratingValue")
                        assertEquals(0L, it.totalRatingCount, "totalRatingCount")
                    }
                    258972042.toBigInteger() -> {
                        assertEquals(summaryData.question.productRating.questionSeq, it.questionSeq, "questionSeq")
                        assertEquals(5L, it.ratingValue, "ratingValue")
                        assertEquals(0L, it.totalRatingCount, "totalRatingCount")
                    }
                    else                     -> {
                        fail("unexpected prodNo")
                    }
                }
            }
        }

        surveyAnswerService.setCalculatedSurveyProdInfo(152845341.toBigInteger(),
                                                        tbReviewListOfProd1[0].reviewSeq!!,
                                                        PlusMinusSign.PLUS)
        surveyAnswerService.setCalculatedSurveyProdInfo(258972042.toBigInteger(),
                                                        tbReviewListOfProd2[0].reviewSeq!!,
                                                        PlusMinusSign.PLUS)

        tbReviewSurveyObjectiveSummaryByProdRepository.findAll().run {
            assertEquals(2, count(), "상품별 객관식 응답 개수")

            forEach {
                when (it.prodNo) {
                    152845341.toBigInteger() -> {
                        assertEquals(summaryData.question.productObjective.questionSeq, it.questionSeq, "questionSeq")
                        assertEquals(3L, it.chosenObjectiveAttrSeq, "chosenObjectiveAttrSeq")
                        assertEquals(1L, it.totalChosenCount, "totalChosenCount")
                    }
                    258972042.toBigInteger() -> {
                        assertEquals(summaryData.question.productObjective.questionSeq, it.questionSeq, "questionSeq")
                        assertEquals(4L, it.chosenObjectiveAttrSeq, "chosenObjectiveAttrSeq")
                        assertEquals(1L, it.totalChosenCount, "totalChosenCount")
                    }
                    else                     -> {
                        fail("unexpected prodNo")
                    }
                }
            }
        }

        tbReviewSurveyRatingSummaryByProdRepository.findAll().run {
            assertEquals(2, count(), "상품별 별점형 응답 개수")

            forEach {
                when (it.prodNo) {
                    152845341.toBigInteger() -> {
                        assertEquals(summaryData.question.productRating.questionSeq, it.questionSeq, "questionSeq")
                        assertEquals(3L, it.ratingValue, "ratingValue")
                        assertEquals(1L, it.totalRatingCount, "totalRatingCount")
                    }
                    258972042.toBigInteger() -> {
                        assertEquals(summaryData.question.productRating.questionSeq, it.questionSeq, "questionSeq")
                        assertEquals(5L, it.ratingValue, "ratingValue")
                        assertEquals(1L, it.totalRatingCount, "totalRatingCount")
                    }
                    else                     -> {
                        fail("unexpected prodNo")
                    }
                }
            }
        }
    }

    @Test
    fun `채널 서베이 요약정보 갱신, 가감 가능으로 Summary 채널 데이터가 갱신돠어야 한다`() {
        surveyTestData.cleanUp()
        val summaryData = surveyTestData.surveySummaryDataSetup()

        tbReviewSurveyObjectiveSummaryByChannelProdRepository.save(getTbReviewSurveyObjectiveSummaryByChannelProd.apply {
            prodNo = 152845341.toBigInteger()
            questionSeq = summaryData.question.productObjective.questionSeq!!
            chosenObjectiveAttrSeq = 3.toLong()
        })

        tbReviewSurveyRatingSummaryByChannelProdRepository.save(getTbReviewSurveyRatingSummaryByChannelProd.apply {
            prodNo = 152845341.toBigInteger()
            questionSeq = summaryData.question.productRating.questionSeq!!
            ratingValue = 3.toLong()
        })

        surveyAnswerService.setCalculatedSurveyChannelProdInfo(152845341.toBigInteger(), ReviewChannel.WMP.constant)
        surveyAnswerService.setCalculatedSurveyChannelProdInfo(258972042.toBigInteger(), ReviewChannel.WMP.constant)

        tbReviewSurveyObjectiveSummaryByChannelProdRepository.findAll().run {
            assertEquals(2, count(), "채널 상품별 객관식 응답 개수")

            forEach {
                when (it.prodNo) {
                    152845341.toBigInteger() -> {
                        assertEquals(ReviewChannel.WMP.constant, it.reviewChannel, "reviewChannel")
                        assertEquals(summaryData.question.productObjective.questionSeq, it.questionSeq, "questionSeq")
                        assertEquals(3L, it.chosenObjectiveAttrSeq, "chosenObjectiveAttrSeq")
                        assertEquals(1L, it.totalChosenCount, "totalChosenCount")
                    }
                    258972042.toBigInteger() -> {
                        assertEquals(ReviewChannel.WMP.constant, it.reviewChannel, "reviewChannel")
                        assertEquals(summaryData.question.productObjective.questionSeq, it.questionSeq, "questionSeq")
                        assertEquals(4L, it.chosenObjectiveAttrSeq, "chosenObjectiveAttrSeq")
                        assertEquals(1L, it.totalChosenCount, "totalChosenCount")
                    }
                    else                     -> {
                        fail("unexpected prodNo")
                    }
                }
            }
        }

        tbReviewSurveyRatingSummaryByChannelProdRepository.findAll().run {
            assertEquals(2, count(), "채널 상품별 별점형 응답 개수")

            forEach {
                when (it.prodNo) {
                    152845341.toBigInteger() -> {
                        assertEquals(ReviewChannel.WMP.constant, it.reviewChannel, "reviewChannel")
                        assertEquals(summaryData.question.productRating.questionSeq, it.questionSeq, "questionSeq")
                        assertEquals(3L, it.ratingValue, "ratingValue")
                        assertEquals(1L, it.totalRatingCount, "totalRatingCount")
                    }
                    258972042.toBigInteger() -> {
                        assertEquals(ReviewChannel.WMP.constant, it.reviewChannel, "reviewChannel")
                        assertEquals(summaryData.question.productRating.questionSeq, it.questionSeq, "questionSeq")
                        assertEquals(5L, it.ratingValue, "ratingValue")
                        assertEquals(1L, it.totalRatingCount, "totalRatingCount")
                    }
                    else                     -> {
                        fail("unexpected prodNo")
                    }
                }
            }
        }

        val tbReviewListOfProd1 = tbReviewRepository.findByProdNoIn(listOf(152845341.toBigInteger()))
        val tbReviewListOfProd2 = tbReviewRepository.findByProdNoIn(listOf(258972042.toBigInteger()))

        // 블라인드 된 리뷰 계산 확인용 블라인드 처리
        tbReviewRepository.save(tbReviewListOfProd1[0].apply { blindYn = YnFlag.Const.N })

        surveyAnswerService.setCalculatedSurveyChannelProdInfo(152845341.toBigInteger(),
                                                               tbReviewListOfProd1[0].reviewSeq!!,
                                                               PlusMinusSign.MINUS,
                                                               ReviewChannel.WMP.constant)
        surveyAnswerService.setCalculatedSurveyChannelProdInfo(258972042.toBigInteger(),
                                                               tbReviewListOfProd2[0].reviewSeq!!,
                                                               PlusMinusSign.MINUS,
                                                               ReviewChannel.WMP.constant)

        tbReviewSurveyObjectiveSummaryByChannelProdRepository.findAll().run {
            assertEquals(2, count(), "채널 상품별 객관식 응답 개수")

            forEach {
                when (it.prodNo) {
                    152845341.toBigInteger() -> {
                        assertEquals(ReviewChannel.WMP.constant, it.reviewChannel, "reviewChannel")
                        assertEquals(summaryData.question.productObjective.questionSeq, it.questionSeq, "questionSeq")
                        assertEquals(3L, it.chosenObjectiveAttrSeq, "chosenObjectiveAttrSeq")
                        assertEquals(0L, it.totalChosenCount, "totalChosenCount")
                    }
                    258972042.toBigInteger() -> {
                        assertEquals(ReviewChannel.WMP.constant, it.reviewChannel, "reviewChannel")
                        assertEquals(summaryData.question.productObjective.questionSeq, it.questionSeq, "questionSeq")
                        assertEquals(4L, it.chosenObjectiveAttrSeq, "chosenObjectiveAttrSeq")
                        assertEquals(0L, it.totalChosenCount, "totalChosenCount")
                    }
                    else                     -> {
                        fail("unexpected prodNo")
                    }
                }
            }
        }

        tbReviewSurveyRatingSummaryByChannelProdRepository.findAll().run {
            assertEquals(2, count(), "채널 상품별 별점형 응답 개수")

            forEach {
                when (it.prodNo) {
                    152845341.toBigInteger() -> {
                        assertEquals(ReviewChannel.WMP.constant, it.reviewChannel, "reviewChannel")
                        assertEquals(summaryData.question.productRating.questionSeq, it.questionSeq, "questionSeq")
                        assertEquals(3L, it.ratingValue, "ratingValue")
                        assertEquals(0L, it.totalRatingCount, "totalRatingCount")
                    }
                    258972042.toBigInteger() -> {
                        assertEquals(ReviewChannel.WMP.constant, it.reviewChannel, "reviewChannel")
                        assertEquals(summaryData.question.productRating.questionSeq, it.questionSeq, "questionSeq")
                        assertEquals(5L, it.ratingValue, "ratingValue")
                        assertEquals(0L, it.totalRatingCount, "totalRatingCount")
                    }
                    else                     -> {
                        fail("unexpected prodNo")
                    }
                }
            }
        }

        surveyAnswerService.setCalculatedSurveyChannelProdInfo(152845341.toBigInteger(),
                                                               tbReviewListOfProd1[0].reviewSeq!!,
                                                               PlusMinusSign.PLUS,
                                                               ReviewChannel.WMP.constant)
        surveyAnswerService.setCalculatedSurveyChannelProdInfo(258972042.toBigInteger(),
                                                               tbReviewListOfProd2[0].reviewSeq!!,
                                                               PlusMinusSign.PLUS,
                                                               ReviewChannel.WMP.constant)

        tbReviewSurveyObjectiveSummaryByChannelProdRepository.findAll().run {
            assertEquals(2, count(), "채널 상품별 객관식 응답 개수")

            forEach {
                when (it.prodNo) {
                    152845341.toBigInteger() -> {
                        assertEquals(ReviewChannel.WMP.constant, it.reviewChannel, "reviewChannel")
                        assertEquals(summaryData.question.productObjective.questionSeq, it.questionSeq, "questionSeq")
                        assertEquals(3L, it.chosenObjectiveAttrSeq, "chosenObjectiveAttrSeq")
                        assertEquals(1L, it.totalChosenCount, "totalChosenCount")
                    }
                    258972042.toBigInteger() -> {
                        assertEquals(ReviewChannel.WMP.constant, it.reviewChannel, "reviewChannel")
                        assertEquals(summaryData.question.productObjective.questionSeq, it.questionSeq, "questionSeq")
                        assertEquals(4L, it.chosenObjectiveAttrSeq, "chosenObjectiveAttrSeq")
                        assertEquals(1L, it.totalChosenCount, "totalChosenCount")
                    }
                    else                     -> {
                        fail("unexpected prodNo")
                    }
                }
            }
        }

        tbReviewSurveyRatingSummaryByChannelProdRepository.findAll().run {
            assertEquals(2, count(), "채널 상품별 별점형 응답 개수")

            forEach {
                when (it.prodNo) {
                    152845341.toBigInteger() -> {
                        assertEquals(ReviewChannel.WMP.constant, it.reviewChannel, "reviewChannel")
                        assertEquals(summaryData.question.productRating.questionSeq, it.questionSeq, "questionSeq")
                        assertEquals(3L, it.ratingValue, "ratingValue")
                        assertEquals(1L, it.totalRatingCount, "totalRatingCount")
                    }
                    258972042.toBigInteger() -> {
                        assertEquals(ReviewChannel.WMP.constant, it.reviewChannel, "reviewChannel")
                        assertEquals(summaryData.question.productRating.questionSeq, it.questionSeq, "questionSeq")
                        assertEquals(5L, it.ratingValue, "ratingValue")
                        assertEquals(1L, it.totalRatingCount, "totalRatingCount")
                    }
                    else                     -> {
                        fail("unexpected prodNo")
                    }
                }
            }
        }
    }

    @Test
    fun `서베이 요약정보 갱신, 신상체험단의 리뷰 이관, 서베이 정보가 이관 되어야 한다`() {
        surveyTestData.cleanUp()
        surveyTestData.surveySummaryDataSetup()

        val tbReviewListOfProd1 = tbReviewRepository.findByProdNoIn(listOf(152845341.toBigInteger()))

        tbReviewSurveyAnswerRepository.findAll().run {
            this.filter {
                tbReviewListOfProd1[0].prodNo == it.prodNo
            }.run {
                assertEquals(4, count(), "before count of prodNo fed")
            }
        }
        tbReviewSurveyAnswerHistoryRepository.findAll().run {
            assertEquals(0, count(), "before count of history fed")
        }

        surveyAnswerService.migSurvey(tbReviewListOfProd1[0].reviewSeq!!,
                                      152845341.toBigInteger(),
                                      1.toBigInteger())

        tbReviewSurveyAnswerRepository.findAll().run {
            this.filter {
                1.toBigInteger() == it.prodNo
            }.run {
                assertEquals(4, count(), "after coount of prodNo = 1")
            }
        }
        tbReviewSurveyAnswerHistoryRepository.findAll().run {
            assertEquals(4, count(), "after coount of history inserted")
        }
    }

    @Test
    fun `서베이 요약정보 갱신, 신상체험단의 리뷰 이관, 서베이 서머리 정보는 0원 상품, 원 상품 모두 갱신 되어야 한다`() {
        surveyTestData.cleanUp()
        val summaryData = surveyTestData.surveySummaryDataSetup()

        val fromProdNo = 152845341.toBigInteger()
        val toProdNo = 258972042.toBigInteger()

        surveyAnswerService.setCalculatedSurveyProdInfo(fromProdNo)

        tbReviewSurveyObjectiveSummaryByProdRepository.findAll().run {
            assertEquals(1, count(), "상품별 객관식 응답 개수")

            forEach {
                when (it.prodNo) {
                    fromProdNo -> {
                        assertEquals(summaryData.question.productObjective.questionSeq, it.questionSeq, "questionSeq")
                        assertEquals(3L, it.chosenObjectiveAttrSeq, "chosenObjectiveAttrSeq")
                        assertEquals(1L, it.totalChosenCount, "totalChosenCount")
                    }
                    else       -> {
                        fail("unexpected prodNo")
                    }
                }
            }
        }

        tbReviewSurveyRatingSummaryByProdRepository.findAll().run {
            assertEquals(1, count(), "상품별 별점형 응답 개수")

            forEach {
                when (it.prodNo) {
                    fromProdNo -> {
                        assertEquals(summaryData.question.productRating.questionSeq, it.questionSeq, "questionSeq")
                        assertEquals(3L, it.ratingValue, "ratingValue")
                        assertEquals(1L, it.totalRatingCount, "totalRatingCount")
                    }
                    else       -> {
                        fail("unexpected prodNo")
                    }
                }
            }
        }

        // 간이 후기 및 서베이 응답 정보 이관
        tbReviewRepository.findAll().apply {
            assertEquals(2, count(), "후기 개수")

            forEach {
                tbReviewRepository.save(it.apply {
                    prodNo = toProdNo
                })

                surveyAnswerService.migSurvey(it.reviewSeq!!, fromProdNo, toProdNo)
            }
        }

        // 서베이 서머리 정보 갱신
        surveyAnswerService.setCalculatedSurveyProdInfo(fromProdNo)
        surveyAnswerService.setCalculatedSurveyProdInfo(toProdNo)

        tbReviewSurveyObjectiveSummaryByProdRepository.findAll().run {
            assertEquals(3, count(), "상품별 객관식 응답 개수")

            forEach {
                when ("${it.prodNo}${it.questionSeq}${it.chosenObjectiveAttrSeq}") {
                    "$fromProdNo${summaryData.question.productObjective.questionSeq}3" -> {
                        assertEquals(0L, it.totalChosenCount, "totalChosenCount")
                    }
                    "$toProdNo${summaryData.question.productObjective.questionSeq}3"   -> {
                        assertEquals(1L, it.totalChosenCount, "totalChosenCount")
                    }
                    "$toProdNo${summaryData.question.productObjective.questionSeq}4"   -> {
                        assertEquals(1L, it.totalChosenCount, "totalChosenCount")
                    }
                    else                                                               -> {
                        fail("unexpected data")
                    }
                }
            }
        }

        tbReviewSurveyRatingSummaryByProdRepository.findAll().run {
            assertEquals(3, count(), "상품별 별점형 응답 개수")

            forEach {
                when ("${it.prodNo}${it.questionSeq}${it.ratingValue}") {
                    "$fromProdNo${summaryData.question.productRating.questionSeq}3" -> {
                        assertEquals(0L, it.totalRatingCount, "totalChosenCount")
                    }
                    "$toProdNo${summaryData.question.productRating.questionSeq}3"   -> {
                        assertEquals(1L, it.totalRatingCount, "totalChosenCount")
                    }
                    "$toProdNo${summaryData.question.productRating.questionSeq}5"   -> {
                        assertEquals(1L, it.totalRatingCount, "totalChosenCount")
                    }
                    else                                                            -> {
                        fail("unexpected data")
                    }
                }
            }
        }
    }

    @Test
    fun `서베이 채널 요약정보 갱신, 신상체험단의 리뷰 이관, 서베이 채널 서머리 정보는 0원 상품, 원 상품 모두 갱신 되어야 한다`() {
        surveyTestData.cleanUp()
        val summaryData = surveyTestData.surveySummaryDataSetup()

        val fromProdNo = 152845341.toBigInteger()
        val toProdNo = 258972042.toBigInteger()

        surveyAnswerService.setCalculatedSurveyChannelProdInfo(fromProdNo, ReviewChannel.WMP.constant)

        tbReviewSurveyObjectiveSummaryByChannelProdRepository.findAll().run {
            assertEquals(1, count(), "상품별 객관식 응답 개수")

            forEach {
                when (it.prodNo) {
                    fromProdNo -> {
                        assertEquals(ReviewChannel.WMP.constant, it.reviewChannel, "reviewChannel")
                        assertEquals(summaryData.question.productObjective.questionSeq, it.questionSeq, "questionSeq")
                        assertEquals(3L, it.chosenObjectiveAttrSeq, "chosenObjectiveAttrSeq")
                        assertEquals(1L, it.totalChosenCount, "totalChosenCount")
                    }
                    else       -> {
                        fail("unexpected prodNo")
                    }
                }
            }
        }

        tbReviewSurveyRatingSummaryByChannelProdRepository.findAll().run {
            assertEquals(1, count(), "상품별 별점형 응답 개수")

            forEach {
                when (it.prodNo) {
                    fromProdNo -> {
                        assertEquals(ReviewChannel.WMP.constant, it.reviewChannel, "reviewChannel")
                        assertEquals(summaryData.question.productRating.questionSeq, it.questionSeq, "questionSeq")
                        assertEquals(3L, it.ratingValue, "ratingValue")
                        assertEquals(1L, it.totalRatingCount, "totalRatingCount")
                    }
                    else       -> {
                        fail("unexpected prodNo")
                    }
                }
            }
        }

        // 간이 후기 및 서베이 응답 정보 이관
        tbReviewRepository.findAll().apply {
            assertEquals(2, count(), "후기 개수")

            forEach {
                tbReviewRepository.save(it.apply {
                    prodNo = toProdNo
                })

                surveyAnswerService.migSurvey(it.reviewSeq!!, fromProdNo, toProdNo)
            }
        }

        // 서베이 채널 서머리 정보 갱신
        surveyAnswerService.setCalculatedSurveyChannelProdInfo(fromProdNo, ReviewChannel.WMP.constant)
        surveyAnswerService.setCalculatedSurveyChannelProdInfo(toProdNo, ReviewChannel.WMP.constant)

        tbReviewSurveyObjectiveSummaryByChannelProdRepository.findAll().run {
            assertEquals(3, count(), "채널 상품별 객관식 응답 개수")

            forEach {
                when ("${it.prodNo}${it.reviewChannel}${it.questionSeq}${it.chosenObjectiveAttrSeq}") {
                    "$fromProdNo${ReviewChannel.WMP.constant}${summaryData.question.productObjective.questionSeq}3" -> {
                        assertEquals(0L, it.totalChosenCount, "totalChosenCount")
                    }
                    "$toProdNo${ReviewChannel.WMP.constant}${summaryData.question.productObjective.questionSeq}3"   -> {
                        assertEquals(1L, it.totalChosenCount, "totalChosenCount")
                    }
                    "$toProdNo${ReviewChannel.WMP.constant}${summaryData.question.productObjective.questionSeq}4"   -> {
                        assertEquals(1L, it.totalChosenCount, "totalChosenCount")
                    }
                    else                                                                                            -> {
                        fail("unexpected data")
                    }
                }
            }
        }

        tbReviewSurveyRatingSummaryByChannelProdRepository.findAll().run {
            assertEquals(3, count(), "채널 상품별 별점형 응답 개수")

            forEach {
                when ("${it.prodNo}${it.reviewChannel}${it.questionSeq}${it.ratingValue}") {
                    "$fromProdNo${ReviewChannel.WMP.constant}${summaryData.question.productRating.questionSeq}3" -> {
                        assertEquals(0L, it.totalRatingCount, "totalChosenCount")
                    }
                    "$toProdNo${ReviewChannel.WMP.constant}${summaryData.question.productRating.questionSeq}3"   -> {
                        assertEquals(1L, it.totalRatingCount, "totalChosenCount")
                    }
                    "$toProdNo${ReviewChannel.WMP.constant}${summaryData.question.productRating.questionSeq}5"   -> {
                        assertEquals(1L, it.totalRatingCount, "totalChosenCount")
                    }
                    else                                                                                         -> {
                        fail("unexpected data")
                    }
                }
            }
        }
    }
}
