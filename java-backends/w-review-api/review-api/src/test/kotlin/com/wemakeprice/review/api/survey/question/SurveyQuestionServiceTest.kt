package com.wemakeprice.review.api.survey.question

import com.wemakeprice.review.DefaultObjectCreator.getTbReviewSurveyAnswer
import com.wemakeprice.review.DefaultObjectCreator.getTbSurveyQuestion
import com.wemakeprice.review.DefaultObjectCreator.getTbSurveyQuestionAttrObjective
import com.wemakeprice.review.DefaultObjectCreator.getTbSurveyQuestionAttrSubjective
import com.wemakeprice.review.DefaultObjectCreator.getTbSurveyQuestionCategoryMapping
import com.wemakeprice.review.DefaultObjectCreator.getTbViewBasicProdInfo
import com.wemakeprice.review.DefaultObjectCreator.getTbViewCategoryDivide
import com.wemakeprice.review.DefaultObjectCreator.getTbViewCategoryLarge
import com.wemakeprice.review.DefaultObjectCreator.getTbViewCategoryMiddle
import com.wemakeprice.review.DefaultObjectCreator.getTbViewCategorySmall
import com.wemakeprice.review.abstracts.ReviewTestAbstract
import com.wemakeprice.review.api.survey.question.dto.SurveyQuestionCustomer
import com.wemakeprice.review.api.survey.question.dto.SurveyQuestionProduct
import com.wemakeprice.review.dao.wmp_review.entity.TbSurveyQuestion
import com.wemakeprice.review.dao.wmp_review.repository.*
import com.wemakeprice.review.enums.SurveyInputType
import com.wemakeprice.review.enums.SurveyType
import com.wemakeprice.review.enums.YnFlag
import org.junit.Before
import org.junit.Test
import org.springframework.beans.factory.annotation.Autowired
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.fail

class SurveyQuestionServiceTest : ReviewTestAbstract() {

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
    lateinit var tbSurveyQuestionRepository: TbSurveyQuestionRepository

    @Autowired
    lateinit var tbSurveyQuestionAttrSubjectiveRepository: TbSurveyQuestionAttrSubjectiveRepository

    @Autowired
    lateinit var tbSurveyQuestionAttrObjectiveRepository: TbSurveyQuestionAttrObjectiveRepository

    @Autowired
    lateinit var tbSurveyQuestionCategoryMappingRepository: TbSurveyQuestionCategoryMappingRepository

    @Autowired
    lateinit var tbReviewSurveyAnswerRepository: TbReviewSurveyAnswerRepository

    @Autowired
    lateinit var surveyQuestionService: SurveyQuestionService

    @Before
    fun setUp() {
        cleanUp()
        setTbViewCategory()
    }

    fun cleanUp() {
        tbViewBasicProdInfoRepository.deleteAllInBatch()
        tbViewCategoryDivideRepository.deleteAllInBatch()
        tbViewCategorySmallRepository.deleteAllInBatch()
        tbViewCategoryMiddleRepository.deleteAllInBatch()
        tbViewCategoryLargeRepository.deleteAllInBatch()
        tbSurveyQuestionRepository.deleteAllInBatch()
        tbSurveyQuestionAttrSubjectiveRepository.deleteAllInBatch()
        tbSurveyQuestionAttrObjectiveRepository.deleteAllInBatch()
        tbSurveyQuestionCategoryMappingRepository.deleteAllInBatch()
        tbReviewSurveyAnswerRepository.deleteAllInBatch()
    }

    fun setTbViewCategory() {
        // 세카테고리 테이블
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
    }

    fun setTbSurveyQuestionProductRating(): TbSurveyQuestion {
        // 상품 별점형
        return tbSurveyQuestionRepository.save(
                getTbSurveyQuestion.apply {
                    typeCd = SurveyType.PRODUCT.code
                    inputTypeCd = SurveyInputType.RATING.code
                    name = "가격"
                    managedName = "가격"
                }
        )
    }

    fun setTbSurveyQuestionProductObjective(): TbSurveyQuestion {
        // 상품 객관식
        return tbSurveyQuestionRepository.save(
                getTbSurveyQuestion.apply {
                    typeCd = SurveyType.PRODUCT.code
                    inputTypeCd = SurveyInputType.OBJECTIVE.code
                    name = "사이즈"
                    managedName = "사이즈"
                }
        ).also {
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
        }
    }

    fun setTbSurveyQuestionCustomerSubjective(): TbSurveyQuestion {
        // 내정보 질문 주관식
        return tbSurveyQuestionRepository.save(
                getTbSurveyQuestion.apply {
                    typeCd = SurveyType.CUSTOMER.code
                    inputTypeCd = SurveyInputType.SUBJECTIVE.code
                    name = "키"
                    managedName = "키"
                }
        ).also {
            tbSurveyQuestionAttrSubjectiveRepository.save(
                    getTbSurveyQuestionAttrSubjective.apply {
                        questionSeq = it.questionSeq!!
                        itemUnit = "Cm"
                        validRangeStart = 0
                        validRangeEnd = 300
                    }
            )
        }
    }

    fun setTbSurveyQuestionCustomerObjective(): TbSurveyQuestion {
        // 내정보 질문 객관식
        return tbSurveyQuestionRepository.save(
                getTbSurveyQuestion.apply {
                    typeCd = SurveyType.CUSTOMER.code
                    inputTypeCd = SurveyInputType.OBJECTIVE.code
                    name = "평소 사이즈"
                    managedName = "평소 사이즈"
                }
        ).also {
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
                    )
            )
        }
    }

    @Test
    fun `상품번호로 맵핑된 질문을 가져온다 (상품질문, 고객질문 모든 유형)`() {
        // given
        val productRating = setTbSurveyQuestionProductRating()
        val productObjective = setTbSurveyQuestionProductObjective()
        val customerSubjective = setTbSurveyQuestionCustomerSubjective()
        val customerObjective = setTbSurveyQuestionCustomerObjective()

        tbSurveyQuestionCategoryMappingRepository.saveAll(
                listOf(
                        getTbSurveyQuestionCategoryMapping.apply {
                            this.cateCd = 4104849
                            this.questionSeq = productRating.questionSeq!!    // 상품질문 별점형
                            this.priority = 1
                        },
                        getTbSurveyQuestionCategoryMapping.apply {
                            this.cateCd = 4104849
                            this.questionSeq = productObjective.questionSeq!!   // 상품질문 객관식
                            this.priority = 2
                        },
                        getTbSurveyQuestionCategoryMapping.apply {
                            this.cateCd = 4104849
                            this.questionSeq = customerSubjective.questionSeq!!   // 내정보 질문 주관식
                            this.priority = 3
                        },
                        getTbSurveyQuestionCategoryMapping.apply {
                            this.cateCd = 4104849
                            this.questionSeq = customerObjective.questionSeq!!   // 내정보 질문 객관식
                            this.priority = 4
                        }
                )
        )

        val prodInfo = tbViewBasicProdInfoRepository.save(
                getTbViewBasicProdInfo.apply { prodNo = 1.toBigInteger(); dcateCd = 4104849 }
        )

        // then
        surveyQuestionService.getSurveyQuestion(prodInfo.prodNo, isApp = false, isExposeReview = true).run {
            this.productQuestions?.let { productQuestions ->
                assertEquals(2, productQuestions.count(), "상품질문(product) 조회 실패")
                assertEquals(productRating.questionSeq, productQuestions[0].questionSeq, "상품질문 별점형 맵핑 불일치")
                assertEquals(SurveyQuestionProduct.AnswerType.RATING,
                             productQuestions[0].answerType,
                             "상품질문 별점형 입력 유형 불일치")
                assertEquals(productRating.name, productQuestions[0].name, "상품질문 별점형 질문명 불일치")
                assertEquals(productObjective.questionSeq, productQuestions[1].questionSeq, "상품질문 객관식 맵핑 불일치")
                assertEquals(SurveyQuestionProduct.AnswerType.RADIO,
                             productQuestions[1].answerType,
                             "상품질문 객관식 입력 유형 불일치")
                assertEquals(productObjective.name, productQuestions[1].name, "상품질문 객관식 질문명 불일치")

                productQuestions[1].attrs?.let { attrs ->
                    assertEquals("커요", attrs[0].itemValue, "상품질문 객관식 속성명 불일치")
                    assertEquals("정사이즈에요", attrs[1].itemValue, "상품질문 객관식 속성명 불일치")
                    assertEquals("작아요", attrs[2].itemValue, "상품질문 객관식 속성명 불일치")
                } ?: fail("상품질문 객관식 속성 조회 실패")

            } ?: fail("상품질문(product) 조회 실패")

            this.customerQuestions?.let { customerQuestions ->
                assertEquals(2, customerQuestions.count(), "고객질문(customer) 조회 실패")
                assertEquals(customerSubjective.questionSeq, customerQuestions[0].questionSeq, "고객질문 주관식 맵핑 불일치")
                assertEquals(SurveyQuestionCustomer.AnswerType.TEXT,
                             customerQuestions[0].answerType,
                             "고객질문 주관식 입력 유형 불일치")
                assertEquals(customerSubjective.name, customerQuestions[0].name, "고개질문 주관식 질문명 불일치")
                assertEquals(customerObjective.questionSeq, customerQuestions[1].questionSeq, "고객질문 객관식 맵핑 불일치")
                assertEquals(SurveyQuestionCustomer.AnswerType.SELECT,
                             customerQuestions[1].answerType,
                             "고객질문 객관식 입력 유형 불일치")
                assertEquals(customerObjective.name, customerQuestions[1].name, "고개질문 객관식 질문명 불일치")
                customerQuestions[1].attrs?.let { attrs ->
                    assertEquals("44", attrs[0].itemValue, "고객질문 객관식 속성명 불일치")
                    assertEquals("55", attrs[1].itemValue, "고객질문 객관식 속성명 불일치")
                    assertEquals("66", attrs[2].itemValue, "고객질문 객관식 속성명 불일치")
                } ?: fail("고객질문 객관식 속성 조회 실패")
            } ?: fail("고객질문(product) 조회 실패")
        }
    }

    @Test
    fun `세카테고리 모두 n일 경우 상위 카테고리 맵핑된 질문을 가져온다`() {
        // given
        val dCateCd = 4104849L
        val mCateCd = 2100400L

        val productRating = setTbSurveyQuestionProductRating().also {
            tbSurveyQuestionCategoryMappingRepository.save(
                    getTbSurveyQuestionCategoryMapping.apply {
                        this.cateCd = dCateCd
                        this.questionSeq = it.questionSeq!!
                        this.priority = 1
                    })
        }

        val customerObj = setTbSurveyQuestionCustomerObjective().also {
            tbSurveyQuestionCategoryMappingRepository.save(
                    getTbSurveyQuestionCategoryMapping.apply {
                        this.cateCd = mCateCd
                        this.questionSeq = it.questionSeq!!
                        this.priority = 1
                    })
        }

        val prodInfo = tbViewBasicProdInfoRepository.save(
                getTbViewBasicProdInfo.apply { prodNo = 1.toBigInteger(); dcateCd = dCateCd }
        )

        surveyQuestionService.getSurveyQuestion(prodInfo.prodNo, isApp = false, isExposeReview = true).run {
            assertEquals(productRating.questionSeq, this.productQuestions!![0].questionSeq, "맵핑 질문 불일치")
            assertEquals(SurveyQuestionProduct.AnswerType.RATING, this.productQuestions!![0].answerType, "질문 입력 유형 불일치")
        }

        // when
        tbSurveyQuestionRepository.findByQuestionSeq(productRating.questionSeq!!)?.apply {
            this.useYn = YnFlag.Const.N
        }?.also {
            tbSurveyQuestionRepository.save(it)
        }

        // then
        surveyQuestionService.getSurveyQuestion(prodInfo.prodNo, isApp = false, isExposeReview = true).run {
            assertEquals(customerObj.questionSeq, this.customerQuestions!![0].questionSeq, "맵핑 질문 불일치")
            assertEquals(SurveyQuestionCustomer.AnswerType.SELECT,
                         this.customerQuestions!![0].answerType,
                         "질문 입력 유형 불일치")
        }
    }

    @Test
    fun `상품번호로 맵핑된 질문과 응답값을 함께 가져온다 - 상품 질문 별점형`() {
        // given
        val productQuestion = setTbSurveyQuestionProductRating()

        tbSurveyQuestionCategoryMappingRepository.saveAll(
                listOf(
                        getTbSurveyQuestionCategoryMapping.apply {
                            this.cateCd = 4104849
                            this.questionSeq = productQuestion.questionSeq!!
                            this.priority = 1
                        })
        )

        val prodList = tbViewBasicProdInfoRepository.saveAll(
                listOf(
                        getTbViewBasicProdInfo.apply { prodNo = 1.toBigInteger(); dcateCd = 4104849 },
                        getTbViewBasicProdInfo.apply { prodNo = 2.toBigInteger(); dcateCd = 4104849 }
                )
        )

        // when
        // do answer
        val reviewSeq = 1.toBigInteger()
        val answerValue = 3L
        tbReviewSurveyAnswerRepository.saveAll(listOf(
                getTbReviewSurveyAnswer.apply {
                    this.reviewSeq = reviewSeq
                    questionSeq = productQuestion.questionSeq!!
                    ratingValue = answerValue
                }
        ))

        // then
        surveyQuestionService.getSurveyQuestion(prodList[0].prodNo, reviewSeq, isApp = false, isExposeReview = true)
                .run {
                    assertEquals(1, this.productQuestions!!.count(), "상품질문(product) 조회 실패")
                    assertEquals(productQuestion.questionSeq, this.productQuestions!![0].questionSeq, "맵핑 질문 불일치")
                    assertEquals(SurveyQuestionProduct.AnswerType.RATING,
                                 this.productQuestions!![0].answerType,
                                 "질문 입력 유형 불일치")
                    assertEquals(answerValue, this.productQuestions!![0].answer!!.ratingValue, "질문 응답 불일치")
                }
    }

    @Test
    fun `상품번호로 맵핑된 질문과 응답값을 함께 가져온다 - 상품 질문 지문형`() {
        // given
        val productQuestion = setTbSurveyQuestionProductObjective()

        tbSurveyQuestionCategoryMappingRepository.saveAll(
                listOf(
                        getTbSurveyQuestionCategoryMapping.apply {
                            this.cateCd = 4104849
                            this.questionSeq = productQuestion.questionSeq!!
                            this.priority = 1
                        })
        )

        val prodList = tbViewBasicProdInfoRepository.saveAll(
                listOf(
                        getTbViewBasicProdInfo.apply { prodNo = 1.toBigInteger(); dcateCd = 4104849 },
                        getTbViewBasicProdInfo.apply { prodNo = 2.toBigInteger(); dcateCd = 4104849 }
                )
        )

        // when
        // do answer
        val reviewSeq = 1.toBigInteger()
        val answerValue = 3L
        tbReviewSurveyAnswerRepository.saveAll(listOf(
                getTbReviewSurveyAnswer.apply {
                    this.reviewSeq = reviewSeq
                    questionSeq = productQuestion.questionSeq!!
                    chosenObjectiveAttrSeq = answerValue
                }
        ))

        // then
        surveyQuestionService.getSurveyQuestion(prodList[0].prodNo, reviewSeq, isApp = false, isExposeReview = true)
                .run {
                    assertEquals(1, this.productQuestions!!.count(), "상품질문(product) 조회 실패")
                    assertEquals(productQuestion.questionSeq, this.productQuestions!![0].questionSeq, "맵핑 질문 불일치")
                    assertEquals(SurveyQuestionProduct.AnswerType.RADIO,
                                 this.productQuestions!![0].answerType,
                                 "질문 입력 유형 불일치")
                    assertEquals(answerValue, this.productQuestions!![0].answer!!.chosenObjectiveAttrSeq, "질문 응답 불일치")
                }
    }

    @Test
    fun `상품번호로 맵핑된 질문과 응답값을 함께 가져온다 - 내정보 질문 주관식`() {
        // given
        val customerQuestion = setTbSurveyQuestionCustomerSubjective()

        tbSurveyQuestionCategoryMappingRepository.saveAll(
                listOf(
                        getTbSurveyQuestionCategoryMapping.apply {
                            this.cateCd = 2100400
                            this.questionSeq = customerQuestion.questionSeq!!   // 내정보 질문 주관식
                            this.priority = 1
                        })
        )

        val prodList = tbViewBasicProdInfoRepository.saveAll(
                listOf(
                        getTbViewBasicProdInfo.apply { prodNo = 1.toBigInteger(); dcateCd = 4104849 },
                        getTbViewBasicProdInfo.apply { prodNo = 2.toBigInteger(); dcateCd = 4104849 }
                )
        )

        // when
        // do answer
        val reviewSeq = 1.toBigInteger()
        val answerValue = 3L
        tbReviewSurveyAnswerRepository.saveAll(listOf(
                getTbReviewSurveyAnswer.apply {
                    this.reviewSeq = reviewSeq
                    questionSeq = customerQuestion.questionSeq!!
                    inputValue = answerValue
                }
        ))

        // then
        surveyQuestionService.getSurveyQuestion(prodList[1].prodNo, reviewSeq, isApp = false, isExposeReview = true)
                .run {
                    assertNotNull(this.customerQuestions, "내정보 질문(customer) 조회 실패")
                    assertEquals(1, this.customerQuestions!!.count(), "내정보 질문(customer) 조회 실패")
                    assertEquals(customerQuestion.questionSeq, this.customerQuestions!![0].questionSeq, "맵핑 질문 불일치")
                    assertEquals(SurveyQuestionCustomer.AnswerType.TEXT,
                                 this.customerQuestions!![0].answerType,
                                 "질문 입력 유형 불일치")
                    assertEquals(answerValue, this.customerQuestions!![0].answer!!.inputValue, "질문 응답 불일치")
                }
    }

    @Test
    fun `상품번호로 맵핑된 질문과 응답값을 함께 가져온다 - 내정보 질문 객관식`() {
        // given
        val customerQuestion = setTbSurveyQuestionCustomerObjective()

        tbSurveyQuestionCategoryMappingRepository.saveAll(
                listOf(
                        getTbSurveyQuestionCategoryMapping.apply {
                            this.cateCd = 2100400
                            this.questionSeq = customerQuestion.questionSeq!!
                            this.priority = 1
                        })
        )

        val prodList = tbViewBasicProdInfoRepository.saveAll(
                listOf(
                        getTbViewBasicProdInfo.apply { prodNo = 1.toBigInteger(); dcateCd = 4104849 },
                        getTbViewBasicProdInfo.apply { prodNo = 2.toBigInteger(); dcateCd = 4104849 }
                )
        )

        // when
        // do answer
        val reviewSeq = 1.toBigInteger()
        val answerValue = 3L
        tbReviewSurveyAnswerRepository.saveAll(listOf(
                getTbReviewSurveyAnswer.apply {
                    this.reviewSeq = reviewSeq
                    questionSeq = customerQuestion.questionSeq!!
                    chosenObjectiveAttrSeq = answerValue
                }
        ))

        // then
        surveyQuestionService.getSurveyQuestion(prodList[1].prodNo, reviewSeq, isApp = false, isExposeReview = true)
                .run {
                    assertNotNull(this.customerQuestions, "내정보 질문(customer) 조회 실패")
                    assertEquals(1, this.customerQuestions!!.count(), "내정보 질문(customer) 조회 실패")
                    assertEquals(customerQuestion.questionSeq, this.customerQuestions!![0].questionSeq, "맵핑 질문 불일치")
                    assertEquals(SurveyQuestionCustomer.AnswerType.SELECT,
                                 this.customerQuestions!![0].answerType,
                                 "질문 입력 유형 불일치")
                    assertEquals(answerValue, this.customerQuestions!![0].answer!!.chosenObjectiveAttrSeq, "질문 응답 불일치")
                }
    }

    @Test
    fun `isExposeReview=false 이면, 질문은 빈 array다`() {
        // given
        val productQuestion = setTbSurveyQuestionProductRating()
        val customerQuestion = setTbSurveyQuestionCustomerSubjective()
        tbSurveyQuestionCategoryMappingRepository.saveAll(
                listOf(
                        getTbSurveyQuestionCategoryMapping.apply {
                            this.cateCd = 4104849
                            this.questionSeq = productQuestion.questionSeq!!
                            this.priority = 1
                        },
                        getTbSurveyQuestionCategoryMapping.apply {
                            this.cateCd = 4104849
                            this.questionSeq = customerQuestion.questionSeq!!
                            this.priority = 2
                        })
        )

        val prodInfo = tbViewBasicProdInfoRepository.save(
                getTbViewBasicProdInfo.apply { prodNo = 1.toBigInteger(); dcateCd = 4104849 }
        )

        // then
        surveyQuestionService.getSurveyQuestion(prodInfo.prodNo, isApp = false, isExposeReview = false).run {
            assertEquals(0, this.productQuestions!!.count(), "질문 항목은 빈 array 이어야 한다")
            assertEquals(0, this.customerQuestions!!.count(), "질문 항목은 빈 array 이어야 한다")
        }

        // when
        // do answer
        val reviewSeq = 1.toBigInteger()
        tbReviewSurveyAnswerRepository.saveAll(
                listOf(
                        getTbReviewSurveyAnswer.apply {
                            this.reviewSeq = reviewSeq
                            questionSeq = productQuestion.questionSeq!!
                            inputValue = 3L
                        },
                        getTbReviewSurveyAnswer.apply {
                            this.reviewSeq = reviewSeq
                            questionSeq = customerQuestion.questionSeq!!
                            inputValue = 160
                        }
                ))

        // then
        surveyQuestionService.getSurveyQuestion(prodInfo.prodNo, reviewSeq, isApp = false, isExposeReview = false).run {
            assertEquals(0, this.productQuestions!!.count(), "질문 항목은 빈 array 이어야 한다")
            assertEquals(0, this.customerQuestions!!.count(), "질문 항목은 빈 array 이어야 한다")
        }
    }
}
