package com.wemakeprice.review.api.survey

import com.wemakeprice.review.DefaultObjectCreator
import com.wemakeprice.review.DefaultObjectCreator.getTbReview
import com.wemakeprice.review.DefaultObjectCreator.getTbReviewSurveyAnswer
import com.wemakeprice.review.DefaultObjectCreator.getTbSurveyQuestion
import com.wemakeprice.review.DefaultObjectCreator.getTbSurveyQuestionCategoryMapping
import com.wemakeprice.review.dao.wmp_review.entity.TbSurveyQuestion
import com.wemakeprice.review.dao.wmp_review.entity.TbSurveyQuestionAttrObjective
import com.wemakeprice.review.dao.wmp_review.repository.*
import com.wemakeprice.review.enums.SurveyInputType
import com.wemakeprice.review.enums.SurveyType
import com.wemakeprice.review.enums.YnFlag
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.stereotype.Component

@Component
class SurveyTestData {

    @Autowired
    private lateinit var libTbSurveyQuestionRepository: LibTbSurveyQuestionRepository

    @Autowired
    private lateinit var libTbReviewSurveyAnswerRepository: LibTbReviewSurveyAnswerRepository

    @Autowired
    private lateinit var tbReviewRepository: TbReviewRepository

    @Autowired
    private lateinit var tbViewCategoryDivideRepository: TbViewCategoryDivideRepository

    @Autowired
    private lateinit var tbViewCategorySmallRepository: TbViewCategorySmallRepository

    @Autowired
    private lateinit var tbViewCategoryMiddleRepository: TbViewCategoryMiddleRepository

    @Autowired
    private lateinit var tbViewCategoryLargeRepository: TbViewCategoryLargeRepository

    @Autowired
    private lateinit var tbSurveyQuestionRepository: TbSurveyQuestionRepository

    @Autowired
    private lateinit var tbSurveyQuestionAttrSubjectiveRepository: TbSurveyQuestionAttrSubjectiveRepository

    @Autowired
    private lateinit var tbSurveyQuestionAttrObjectiveRepository: TbSurveyQuestionAttrObjectiveRepository

    @Autowired
    private lateinit var tbSurveyQuestionCategoryMappingRepository: TbSurveyQuestionCategoryMappingRepository

    fun cleanUp() {
        libTbSurveyQuestionRepository.deleteAllInBatch()
        libTbReviewSurveyAnswerRepository.deleteAllInBatch()
        tbReviewRepository.deleteAllInBatch()
        tbViewCategoryDivideRepository.deleteAllInBatch()
        tbViewCategorySmallRepository.deleteAllInBatch()
        tbViewCategoryMiddleRepository.deleteAllInBatch()
        tbViewCategoryLargeRepository.deleteAllInBatch()
        tbSurveyQuestionRepository.deleteAllInBatch()
        tbSurveyQuestionAttrSubjectiveRepository.deleteAllInBatch()
        tbSurveyQuestionAttrObjectiveRepository.deleteAllInBatch()
        tbSurveyQuestionCategoryMappingRepository.deleteAllInBatch()
    }

    data class SummaryData(
            val question: Question
    ) {
        data class Question(
                val customerObjective: TbSurveyQuestion,
                val customerSubjective: TbSurveyQuestion,
                val productObjective: TbSurveyQuestion,
                val productRating: TbSurveyQuestion
        )
    }

    fun surveySummaryDataSetup(): SummaryData {
        val summaryData = SummaryData(
                question = SummaryData.Question(
                        customerObjective = libTbSurveyQuestionRepository.save(getTbSurveyQuestion.apply {
                            questionSeq = null
                            name = "사이즈"
                            managedName = "사이즈_여성의류"
                            typeCd = SurveyType.Constants.CUSTOMER
                            inputTypeCd = SurveyInputType.Constants.OBJECTIVE
                            useYn = YnFlag.Const.Y
                        }),

                        customerSubjective = libTbSurveyQuestionRepository.save(getTbSurveyQuestion.apply {
                            questionSeq = null
                            name = "키"
                            managedName = "키"
                            typeCd = SurveyType.Constants.CUSTOMER
                            inputTypeCd = SurveyInputType.Constants.SUBJECTIVE
                            useYn = YnFlag.Const.Y
                        }),
                        productObjective = libTbSurveyQuestionRepository.save(getTbSurveyQuestion.apply {
                            questionSeq = null
                            name = "사이즈"
                            managedName = "사이즈"
                            typeCd = SurveyType.Constants.PRODUCT
                            inputTypeCd = SurveyInputType.Constants.OBJECTIVE
                            useYn = YnFlag.Const.Y
                        }),
                        productRating = libTbSurveyQuestionRepository.save(getTbSurveyQuestion.apply {
                            questionSeq = null
                            name = "시설"
                            managedName = "시설"
                            typeCd = SurveyType.Constants.PRODUCT
                            inputTypeCd = SurveyInputType.Constants.RATING
                            useYn = YnFlag.Const.Y
                        })
                ))


        val tbReview1 = tbReviewRepository.save(getTbReview.apply {
            orderNo = 91712188.toBigInteger()
            prodNo = 152845341.toBigInteger()
            prodNm = "[25-26번 코디팬티] M(90)-3XL(110) 면스판 밴딩팬티"
            optNo = 446776342.toBigInteger()
            orderOptNo = 97858536.toBigInteger()
            optTitle = "블랙 | L"
            reviewContent = "배송도 빠르고 좋아요"
            reviewMId = 6649755L
            reviewUserId = "jun*****@daum.net"
            reviewUserName = "박*해"
            companyId = "wmpp52447"
            companyName = "노블리제_이너샵"
        })

        val tbReview2 = tbReviewRepository.save(getTbReview.apply {
            orderNo = 91920838.toBigInteger()
            prodNo = 258972042.toBigInteger()
            prodNm = "특가_파스퇴르 뉴위드맘 1/3단계 3캔 + 생유산균 30봉 증정"
            optNo = 724153487.toBigInteger()
            orderOptNo = 98083173.toBigInteger()
            optTitle = "뉴위드맘 3단계 3캔 + 생유산균 30봉 증정"
            reviewContent = "유산균도 받고 님도보고 뽕도따고 좋아요"
            reviewMId = 2492487L
            reviewUserId = "sou******"
            reviewUserName = "박*지"
            companyId = "hnai1479"
            companyName = "㈜성진리테일"
        })

        libTbReviewSurveyAnswerRepository.saveAll(listOf(
                getTbReviewSurveyAnswer.apply {
                    reviewSeq = tbReview1.reviewSeq!!
                    prodNo = tbReview1.prodNo
                    questionSeq = summaryData.question.customerObjective.questionSeq!!
                    chosenObjectiveAttrSeq = 1
                    ratingValue = null
                    inputValue = null
                },
                getTbReviewSurveyAnswer.apply {
                    reviewSeq = tbReview2.reviewSeq!!
                    prodNo = tbReview2.prodNo
                    questionSeq = summaryData.question.customerObjective.questionSeq!!
                    chosenObjectiveAttrSeq = 2
                    ratingValue = null
                    inputValue = null
                },
                getTbReviewSurveyAnswer.apply {
                    reviewSeq = tbReview1.reviewSeq!!
                    prodNo = tbReview1.prodNo
                    questionSeq = summaryData.question.productObjective.questionSeq!!
                    chosenObjectiveAttrSeq = 3
                    ratingValue = null
                    inputValue = null
                },
                getTbReviewSurveyAnswer.apply {
                    reviewSeq = tbReview2.reviewSeq!!
                    prodNo = tbReview2.prodNo
                    questionSeq = summaryData.question.productObjective.questionSeq!!
                    chosenObjectiveAttrSeq = 4
                    ratingValue = null
                    inputValue = null
                },
                getTbReviewSurveyAnswer.apply {
                    reviewSeq = tbReview1.reviewSeq!!
                    prodNo = tbReview1.prodNo
                    questionSeq = summaryData.question.customerSubjective.questionSeq!!
                    chosenObjectiveAttrSeq = null
                    ratingValue = null
                    inputValue = 100
                },
                getTbReviewSurveyAnswer.apply {
                    reviewSeq = tbReview1.reviewSeq!!
                    prodNo = tbReview1.prodNo
                    questionSeq = summaryData.question.productRating.questionSeq!!
                    chosenObjectiveAttrSeq = null
                    ratingValue = 3
                    inputValue = null
                },
                getTbReviewSurveyAnswer.apply {
                    reviewSeq = tbReview2.reviewSeq!!
                    prodNo = tbReview2.prodNo
                    questionSeq = summaryData.question.productRating.questionSeq!!
                    chosenObjectiveAttrSeq = null
                    ratingValue = 5
                    inputValue = null
                }
        ))

        return summaryData
    }

    fun setTbViewCategory() {
        // 세카테고리 테이블
        tbViewCategoryLargeRepository.save(DefaultObjectCreator.getTbViewCategoryLarge)
        tbViewCategoryMiddleRepository.save(DefaultObjectCreator.getTbViewCategoryMiddle)
        tbViewCategorySmallRepository.save(DefaultObjectCreator.getTbViewCategorySmall)
        tbViewCategoryDivideRepository.save(DefaultObjectCreator.getTbViewCategoryDivide.apply {
            dcateCd = 4104849
            lcateCd = 1100024
            mcateCd = 2100400
            scateCd = 3101949
            dcateNm = "스키니진"
            priority = 36
        })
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

    fun setTbSurveyQuestionProductObjective(): Pair<TbSurveyQuestion, List<TbSurveyQuestionAttrObjective>> {
        // 상품 객관식
        var tbSurveyQuestionAttrObjectives: List<TbSurveyQuestionAttrObjective>
        val tbSurveyQuestion = tbSurveyQuestionRepository.save(
                getTbSurveyQuestion.apply {
                    typeCd = SurveyType.PRODUCT.code
                    inputTypeCd = SurveyInputType.OBJECTIVE.code
                    name = "사이즈"
                    managedName = "사이즈"
                }
        ).also {
            tbSurveyQuestionAttrObjectives = tbSurveyQuestionAttrObjectiveRepository.saveAll(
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
        }

        return Pair(tbSurveyQuestion, tbSurveyQuestionAttrObjectives)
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
                    DefaultObjectCreator.getTbSurveyQuestionAttrSubjective.apply {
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
                    )
            )
        }
    }

    fun setTbSurveyQuestionCategoryMapping(cateCd: Long, vararg questionSeq: Long) {
        questionSeq.forEachIndexed { i, seq ->
            tbSurveyQuestionCategoryMappingRepository.saveAll(
                    listOf(
                            getTbSurveyQuestionCategoryMapping.apply {
                                this.cateCd = cateCd
                                this.questionSeq = seq
                                this.priority = i.toLong()
                            })
            )
        }
    }
}