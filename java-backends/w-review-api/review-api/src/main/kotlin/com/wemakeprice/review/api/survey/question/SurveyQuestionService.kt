package com.wemakeprice.review.api.survey.question

import com.wemakeprice.review.api.survey.answer.dto.SurveyAnswerData
import com.wemakeprice.review.api.survey.question.dto.*
import com.wemakeprice.review.config.db.WmpReviewDbConfiguration
import com.wemakeprice.review.core.exception.ReviewSurveyQuestionInvalidInputType
import com.wemakeprice.review.dao.wmp_review.entity.custom.SurveyQuestionMappedCateCd
import com.wemakeprice.review.dao.wmp_review.repository.TbSurveyQuestionAttrObjectiveRepository
import com.wemakeprice.review.dao.wmp_review.repository.TbSurveyQuestionAttrSubjectiveRepository
import com.wemakeprice.review.dao.wmp_review.repository.TbSurveyQuestionRepository
import com.wemakeprice.review.enums.SurveyInputType
import com.wemakeprice.review.enums.SurveyType
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Propagation
import org.springframework.transaction.annotation.Transactional
import java.math.BigInteger

@Transactional(transactionManager = WmpReviewDbConfiguration.TRANSACTION_MANAGER,
               propagation = Propagation.REQUIRES_NEW,
               readOnly = true)
@Service
class SurveyQuestionService(
        private val tbSurveyQuestionRepository: TbSurveyQuestionRepository,
        private val tbSurveyQuestionAttrObjectiveRepository: TbSurveyQuestionAttrObjectiveRepository,
        private val tbSurveyQuestionAttrSubjectiveRepository: TbSurveyQuestionAttrSubjectiveRepository
) {
    fun getSurveyQuestion(prodNo: BigInteger, isApp: Boolean, isExposeReview: Boolean): Survey {
        val product = mutableListOf<SurveyQuestionProduct>()
        val customer = mutableListOf<SurveyQuestionCustomer>()

        if (isExposeReview) {
            extractByTopCateCd(tbSurveyQuestionRepository.findByProdNo(prodNo))
                    .forEach { surveyQuestion ->
                        when (SurveyType.from(surveyQuestion.typeCd)) {
                            SurveyType.PRODUCT  ->
                                getSurveyQuestionProduct(surveyQuestion.questionSeq,
                                                         surveyQuestion.priority,
                                                         SurveyInputType.from(surveyQuestion.inputTypeCd),
                                                         surveyQuestion.name
                                ).also { item ->
                                    product.add(item)
                                }
                            SurveyType.CUSTOMER ->
                                getSurveyQuestionCustomer(surveyQuestion.questionSeq,
                                                          surveyQuestion.priority,
                                                          SurveyInputType.from(surveyQuestion.inputTypeCd),
                                                          surveyQuestion.name
                                ).also { item ->
                                    customer.add(item)
                                }
                        }
                    }
        }

        return Survey(isApp,
                      productQuestions = product,
                      customerQuestions = customer
        )
    }

    fun <T : SurveyQuestionMappedCateCd> extractByTopCateCd(surveyQuestions: List<T>): MutableList<T> {
        return mutableListOf<T>().also {
            surveyQuestions.forEachIndexed { index, item ->
                if (index > 0 && surveyQuestions[index - 1].cateCd != surveyQuestions[index].cateCd) return@also
                it.add(item)
            }
        }
    }

    private fun getSurveyQuestionProduct(questionSeq: Long, priority: Long, inputTypeCd: SurveyInputType, name: String
    ) = SurveyQuestionProduct(questionSeq = questionSeq,
                              priority = priority,
                              inputTypeCd = inputTypeCd,
                              name = name
    ).apply {
        if (inputTypeCd == SurveyInputType.OBJECTIVE) {
            this.attrs = getSurveyQuestionAttrObjective(questionSeq)
        }
    }

    private fun getSurveyQuestionCustomer(questionSeq: Long, priority: Long, inputTypeCd: SurveyInputType, name: String
    ) = SurveyQuestionCustomer(
            questionSeq = questionSeq,
            priority = priority,
            inputTypeCd = inputTypeCd,
            name = name
    ).apply {
        when (inputTypeCd) {
            SurveyInputType.SUBJECTIVE -> this.attr = getSurveyQuestionAttrSubjective(questionSeq)
            SurveyInputType.OBJECTIVE  -> this.attrs = getSurveyQuestionAttrObjective(questionSeq)
            else                       -> throw ReviewSurveyQuestionInvalidInputType()
        }
    }

    private fun getSurveyQuestionAttrSubjective(questionSeq: Long): SurveyQuestionAttrSubjective? {
        return tbSurveyQuestionAttrSubjectiveRepository.findByQuestionSeq(questionSeq)
                ?.let {
                    SurveyQuestionAttrSubjective(
                            attrSeq = it.attrSeq!!,
                            itemUnit = it.itemUnit,
                            validRangeStart = it.validRangeStart,
                            validRangeEnd = it.validRangeEnd
                    )
                }
    }

    private fun getSurveyQuestionAttrObjective(questionSeq: Long): List<SurveyQuestionAttrObjective> {
        return tbSurveyQuestionAttrObjectiveRepository.findByQuestionSeqOrderByAttrSeqAsc(questionSeq)
                .map {
                    SurveyQuestionAttrObjective(
                            attrSeq = it.attrSeq!!,
                            itemValue = it.itemValue
                    )
                }
    }

    fun getSurveyQuestion(prodNo: BigInteger, reviewSeq: BigInteger, isApp: Boolean, isExposeReview: Boolean): Survey {
        val product = mutableListOf<SurveyQuestionProduct>()
        val customer = mutableListOf<SurveyQuestionCustomer>()

        if (isExposeReview) {
            extractByTopCateCd(tbSurveyQuestionRepository.findByProdNoAndReviewSeq(prodNo, reviewSeq))
                    .forEach { surveyQuestion ->
                        when (SurveyType.from(surveyQuestion.typeCd)) {
                            SurveyType.PRODUCT  ->
                                getSurveyQuestionProduct(surveyQuestion.questionSeq,
                                                         surveyQuestion.priority,
                                                         SurveyInputType.from(surveyQuestion.inputTypeCd),
                                                         surveyQuestion.name
                                ).apply {
                                    this.answer = SurveyAnswerData(surveyQuestion.chosenObjectiveAttrSeq,
                                                                   surveyQuestion.ratingValue,
                                                                   surveyQuestion.inputValue)
                                }.also { item ->
                                    product.add(item)
                                }
                            SurveyType.CUSTOMER ->
                                getSurveyQuestionCustomer(surveyQuestion.questionSeq,
                                                          surveyQuestion.priority,
                                                          SurveyInputType.from(surveyQuestion.inputTypeCd),
                                                          surveyQuestion.name
                                ).apply {
                                    this.answer = SurveyAnswerData(surveyQuestion.chosenObjectiveAttrSeq,
                                                                   surveyQuestion.ratingValue,
                                                                   surveyQuestion.inputValue)
                                }.also { item ->
                                    customer.add(item)
                                }
                        }
                    }
        }

        return Survey(isApp,
                      productQuestions = product,
                      customerQuestions = customer
        )
    }
}