package com.wemakeprice.review.api.survey.answer

import com.wemakeprice.review.api.survey.answer.dto.SurveyAnswerDataForSave
import com.wemakeprice.review.api.survey.question.SurveyQuestionService
import com.wemakeprice.review.common.enums.PlusMinusSign
import com.wemakeprice.review.core.exception.ReviewSurveyAnswerInvalidInputType
import com.wemakeprice.review.core.exception.ReviewSurveyAnswerInvalidRangeException
import com.wemakeprice.review.core.exception.ReviewSurveyAnswerRequiredException
import com.wemakeprice.review.core.exception.ReviewSurveyQuestionNotFound
import com.wemakeprice.review.dao.wmp_review.entity.TbReviewSurveyAnswer
import com.wemakeprice.review.dao.wmp_review.entity.TbReviewSurveyAnswerHistory
import com.wemakeprice.review.dao.wmp_review.repository.*
import com.wemakeprice.review.enums.HistoryAction
import com.wemakeprice.review.enums.ReviewChannel
import com.wemakeprice.review.enums.SurveyInputType
import com.wemakeprice.review.enums.SurveyType
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.math.BigInteger
import java.util.*

@Service
class SurveyAnswerService(
        private val tbReviewRepository: TbReviewRepository,
        private val tbSurveyQuestionRepository: TbSurveyQuestionRepository,
        private val tbReviewSurveyAnswerRepository: TbReviewSurveyAnswerRepository,
        private val tbReviewSurveyAnswerHistoryRepository: TbReviewSurveyAnswerHistoryRepository,
        private val tbReviewSurveyObjectiveSummaryByChannelProdRepository: TbReviewSurveyObjectiveSummaryByChannelProdRepository,
        private val tbReviewSurveyObjectiveSummaryByProdRepository: TbReviewSurveyObjectiveSummaryByProdRepository,
        private val tbReviewSurveyRatingSummaryByProdRepository: TbReviewSurveyRatingSummaryByProdRepository,
        private val tbReviewSurveyRatingSummaryByChannelProdRepository: TbReviewSurveyRatingSummaryByChannelProdRepository,
        private val surveyQuestionService: SurveyQuestionService
) {

    @Transactional
    fun saveSurveyAnswer(reviewSeq: BigInteger,
                         prodNo: BigInteger,
                         surveyAnswers: List<SurveyAnswerDataForSave>,
                         reviewChannel: String
    ): Boolean {
        surveyAnswers.forEach { answerForSave ->
            tbReviewSurveyAnswerRepository.findByReviewSeqAndQuestionSeq(
                    reviewSeq, answerForSave.questionSeq
            )?.let { originAnswer ->
                if (!(answerForSave.answer.chosenObjectiveAttrSeq == originAnswer.chosenObjectiveAttrSeq
                      && answerForSave.answer.ratingValue == originAnswer.ratingValue
                      && answerForSave.answer.inputValue == originAnswer.inputValue)
                ) {
                    // something changed
                    modifySurveyAnswer(reviewSeq, prodNo, originAnswer, answerForSave, reviewChannel)
                }
            } ?: registerSurveyAnswer(reviewSeq, prodNo, answerForSave, reviewChannel)
        }
        return true
    }

    @Transactional
    fun modifySurveyAnswer(reviewSeq: BigInteger,
                           prodNo: BigInteger,
                           originAnswer: TbReviewSurveyAnswer,
                           answerForSave: SurveyAnswerDataForSave,
                           reviewChannel: String
    ) {
        // subtraction of the origin answer
        saveSummaryByProd(
                reviewSeq,
                prodNo,
                originAnswer.questionSeq,
                originAnswer.chosenObjectiveAttrSeq,
                originAnswer.ratingValue,
                -1
        )

        saveSummaryByChannelProd(reviewSeq, prodNo,
                                 originAnswer.questionSeq,
                                 originAnswer.chosenObjectiveAttrSeq,
                                 originAnswer.ratingValue,
                                 -1,
                                 reviewChannel)

        val (questionSeq, answer) = answerForSave

        val questionInfo = tbSurveyQuestionRepository.findByQuestionSeq(originAnswer.questionSeq)
                           ?: throw ReviewSurveyQuestionNotFound()

        originAnswer.apply {
            chosenObjectiveAttrSeq = answer.chosenObjectiveAttrSeq
            inputValue = answer.inputValue
            ratingValue = answer.ratingValue
            chgDt = Date()
        }.also {
            val historyAction =
                    if (it.chosenObjectiveAttrSeq == null
                        && it.ratingValue == null
                        && it.inputValue == null) {
                        tbReviewSurveyAnswerRepository.deleteById(
                                TbReviewSurveyAnswer.Companion.CompositeId(it.reviewSeq, it.questionSeq))
                        HistoryAction.DELETE.code
                    } else {
                        tbReviewSurveyAnswerRepository.save(it)
                        saveSummaryByProd(reviewSeq,
                                          prodNo,
                                          it.questionSeq,
                                          it.chosenObjectiveAttrSeq,
                                          it.ratingValue,
                                          1)
                        saveSummaryByChannelProd(reviewSeq, prodNo,
                                                 it.questionSeq,
                                                 it.chosenObjectiveAttrSeq,
                                                 it.ratingValue,
                                                 1,
                                                 reviewChannel)
                        HistoryAction.UPDATE.code
                    }

            // save history
            tbReviewSurveyAnswerHistoryRepository.save(TbReviewSurveyAnswerHistory(
                    actionCd = historyAction,
                    reviewSeq = reviewSeq,
                    questionSeq = questionSeq,
                    inputTypeCd = questionInfo.inputTypeCd,
                    answerValue = answer.ratingValue
                                  ?: answer.chosenObjectiveAttrSeq
                                  ?: answer.inputValue,
                    regDt = Date()
            ))
        }
    }

    @Transactional
    fun registerSurveyAnswer(reviewSeq: BigInteger,
                             prodNo: BigInteger,
                             answerForSave: SurveyAnswerDataForSave,
                             reviewChannel: String
    ) {
        val (questionSeq, answer) = answerForSave

        TbReviewSurveyAnswer(
                reviewSeq = reviewSeq,
                prodNo = prodNo,
                questionSeq = questionSeq,
                chosenObjectiveAttrSeq = answer.chosenObjectiveAttrSeq,
                inputValue = answer.inputValue,
                ratingValue = answer.ratingValue,
                regDt = Date(),
                chgDt = Date()
        ).takeUnless { item ->
            item.chosenObjectiveAttrSeq == null
            && item.ratingValue == null
            && item.inputValue == null
        }?.also {
            val questionInfo = tbSurveyQuestionRepository.findByQuestionSeq(questionSeq)
                               ?: throw ReviewSurveyQuestionNotFound()

            // insert
            tbReviewSurveyAnswerRepository.save(it)
            saveSummaryByProd(reviewSeq, prodNo, it.questionSeq, it.chosenObjectiveAttrSeq, it.ratingValue, 1)
            saveSummaryByChannelProd(reviewSeq,
                                     prodNo,
                                     it.questionSeq,
                                     it.chosenObjectiveAttrSeq,
                                     it.ratingValue,
                                     1,
                                     reviewChannel)

            // save history
            tbReviewSurveyAnswerHistoryRepository.save(TbReviewSurveyAnswerHistory(
                    actionCd = HistoryAction.CREATE.code,
                    reviewSeq = reviewSeq,
                    questionSeq = questionSeq,
                    inputTypeCd = questionInfo.inputTypeCd,
                    answerValue = answer.ratingValue
                                  ?: answer.chosenObjectiveAttrSeq
                                  ?: answer.inputValue,
                    regDt = Date()
            ))
        }
    }

    private fun saveSummaryByProd(reviewSeq: BigInteger, prodNo: BigInteger, questionSeq: Long,
                                  chosenObjectiveAttrSeq: Long? = null,
                                  ratingValue: Long? = null,
                                  addCount: Long
    ) {
        // 리뷰 노출 여부 확인. 노출중인 것들만 summary update.
        val isExposure = tbReviewRepository.findExposingByReviewSeq(reviewSeq) != null

        if (isExposure) {
            chosenObjectiveAttrSeq?.let { it ->
                saveSurveyObjectiveSummary(prodNo, questionSeq, it, addCount)
            }
            ratingValue?.let { it ->
                saveSurveyRatingSummary(prodNo, questionSeq, it, addCount)
            }
        }
    }

    private fun saveSummaryByChannelProd(reviewSeq: BigInteger, prodNo: BigInteger,
                                         questionSeq: Long,
                                         chosenObjectiveAttrSeq: Long? = null,
                                         ratingValue: Long? = null,
                                         addCount: Long,
                                         reviewChannel: String
    ) {
        // 리뷰 노출 여부 확인. 노출중인 것들만 summary update.
        val isExposure = tbReviewRepository.findExposingByReviewSeq(reviewSeq) != null

        if (isExposure) {
            chosenObjectiveAttrSeq?.let { it ->
                saveSurveyChannelObjectiveSummary(prodNo, questionSeq, it, addCount, reviewChannel)
            }
            ratingValue?.let { it ->
                saveSurveyChannelRatingSummary(prodNo, questionSeq, it, addCount, reviewChannel)
            }
        }
    }

    fun saveSurveyObjectiveSummary(
            prodNo: BigInteger, questionSeq: Long, chosenObjectiveAttrSeq: Long, chosenCount: Long
    ) {
        return tbReviewSurveyObjectiveSummaryByProdRepository.upsertTotalChosenCount(
                prodNo = prodNo,
                questionSeq = questionSeq,
                chosenObjectiveAttrSeq = chosenObjectiveAttrSeq,
                chosenCount = chosenCount,
                regDt = Date(),
                chgDt = Date()
        )
    }

    fun saveSurveyChannelObjectiveSummary(
            prodNo: BigInteger,
            questionSeq: Long,
            chosenObjectiveAttrSeq: Long,
            chosenCount: Long,
            reviewChannel: String
    ) {
        tbReviewSurveyObjectiveSummaryByChannelProdRepository.upsertTotalChosenCount(
                prodNo = prodNo,
                reviewChannel = reviewChannel,
                questionSeq = questionSeq,
                chosenObjectiveAttrSeq = chosenObjectiveAttrSeq,
                chosenCount = chosenCount,
                regDt = Date(),
                chgDt = Date()
        )
    }

    fun saveSurveyRatingSummary(
            prodNo: BigInteger, questionSeq: Long, ratingValue: Long, ratingValueCount: Long
    ) {
        return tbReviewSurveyRatingSummaryByProdRepository.upsertTotalRatingCount(
                prodNo = prodNo,
                questionSeq = questionSeq,
                ratingValue = ratingValue,
                ratingValueCount = ratingValueCount,
                regDt = Date(),
                chgDt = Date()
        )
    }

    fun saveSurveyChannelRatingSummary(
            prodNo: BigInteger,
            questionSeq: Long,
            ratingValue: Long,
            ratingValueCount: Long,
            reviewChannel: String
    ) {
        tbReviewSurveyRatingSummaryByChannelProdRepository.upsertTotalRatingCount(
                prodNo = prodNo,
                reviewChannel = reviewChannel,
                questionSeq = questionSeq,
                ratingValue = ratingValue,
                ratingValueCount = ratingValueCount,
                regDt = Date(),
                chgDt = Date()
        )
    }

    fun getValidSurveyAnswer(surveyAnswers: List<SurveyAnswerDataForSave>,
                             prodNo: BigInteger
    ): List<SurveyAnswerDataForSave> {
        val surveyQuestions = surveyQuestionService.extractByTopCateCd(tbSurveyQuestionRepository.findByProdNo(prodNo))
        val productQuestionsSeq = surveyQuestions
                .filter {
                    SurveyType.from(it.typeCd) == SurveyType.PRODUCT
                }.map {
                    it.questionSeq
                }

        val surveyAnswersSeq = surveyAnswers.map { it.questionSeq }

        if (!surveyAnswersSeq.containsAll(productQuestionsSeq)) {
            throw ReviewSurveyAnswerRequiredException()
        }

        return surveyAnswers.apply {
            val questionMap = surveyQuestions.map { it.questionSeq to it }.toMap()
            forEach { (questionSeq, answer) ->
                questionMap[questionSeq]?.let {
                    val question = tbSurveyQuestionRepository.findWithAttrByQuestionSeq(it.questionSeq)!!
                    val isOptional = question.typeCd == SurveyType.CUSTOMER.code

                    when (SurveyInputType.from(question.inputTypeCd)) {
                        SurveyInputType.RATING     -> {
                            answer.ratingValue?.let { rating ->
                                if (rating !in 1..5) {
                                    throw ReviewSurveyAnswerInvalidInputType()
                                } else {
                                    answer.ratingValue = rating
                                    answer.inputValue = null
                                    answer.chosenObjectiveAttrSeq = null
                                }
                            } ?: if (!isOptional) {
                                throw ReviewSurveyAnswerRequiredException()
                            }
                        }
                        SurveyInputType.OBJECTIVE  -> {
                            answer.chosenObjectiveAttrSeq?.let { attrSeq ->
                                if (attrSeq.toString() !in question.objectiveAttrs.split(",")) {
                                    throw ReviewSurveyAnswerInvalidInputType()
                                } else {
                                    answer.ratingValue = null
                                    answer.inputValue = null
                                    answer.chosenObjectiveAttrSeq = attrSeq
                                }
                            } ?: if (!isOptional) {
                                throw ReviewSurveyAnswerRequiredException()
                            }
                        }
                        SurveyInputType.SUBJECTIVE -> {
                            answer.inputValue?.let { input ->
                                if (input !in question.validRangeStart..question.validRangeEnd) {
                                    throw ReviewSurveyAnswerInvalidRangeException()
                                } else {
                                    answer.ratingValue = null
                                    answer.inputValue = input
                                    answer.chosenObjectiveAttrSeq = null
                                }
                            } ?: if (!isOptional) {
                                throw ReviewSurveyAnswerRequiredException()
                            }
                        }
                    }
                } ?: throw ReviewSurveyQuestionNotFound()
            }
        }
    }

    @Transactional
    fun setCalculatedSurveyProdInfo(prodNo: BigInteger, reviewSeq: BigInteger, sign: PlusMinusSign) {
        tbReviewSurveyObjectiveSummaryByProdRepository.findObjectiveSummaryByProdNoAndReviewSeq(prodNo, reviewSeq)
                .forEach {
                    saveSurveyObjectiveSummary(it.prodNo,
                                               it.questionSeq,
                                               it.chosenObjectiveAttrSeq,
                                               it.totalChosenCount * sign.value)
                }
        tbReviewSurveyRatingSummaryByProdRepository.findRatingSummaryByProdNoAndReviewSeq(prodNo, reviewSeq)
                .forEach {
                    saveSurveyRatingSummary(it.prodNo,
                                            it.questionSeq,
                                            it.ratingValue,
                                            it.totalRatingCount * sign.value)
                }
    }

    @Transactional
    fun setCalculatedSurveyChannelProdInfo(prodNo: BigInteger,
                                           reviewSeq: BigInteger,
                                           sign: PlusMinusSign,
                                           reviewChannel: String?
    ) {
        val reviewChannel = reviewChannel ?: ReviewChannel.Constants.WMP
        tbReviewSurveyObjectiveSummaryByProdRepository.findObjectiveSummaryByProdNoAndReviewSeq(prodNo, reviewSeq)
                .forEach {
                    saveSurveyChannelObjectiveSummary(it.prodNo,
                                                      it.questionSeq,
                                                      it.chosenObjectiveAttrSeq,
                                                      it.totalChosenCount * sign.value,
                                                      reviewChannel)
                }
        tbReviewSurveyRatingSummaryByProdRepository.findRatingSummaryByProdNoAndReviewSeq(prodNo, reviewSeq)
                .forEach {
                    saveSurveyChannelRatingSummary(it.prodNo,
                                                   it.questionSeq,
                                                   it.ratingValue,
                                                   it.totalRatingCount * sign.value,
                                                   reviewChannel)
                }
    }

    @Transactional
    fun setCalculatedSurveyProdInfo(prodNo: BigInteger) {

        tbReviewSurveyObjectiveSummaryByProdRepository.updateSummaryZeroByProdNo(prodNo, Date())
        tbReviewSurveyRatingSummaryByProdRepository.updateSummaryZeroByProdNo(prodNo, Date())

        tbReviewSurveyObjectiveSummaryByProdRepository.findObjectiveSummaryByProdNo(prodNo).run {
            forEach {
                tbReviewSurveyObjectiveSummaryByProdRepository.upsertTotalChosenCountAbsolutely(
                        prodNo = it.prodNo,
                        questionSeq = it.questionSeq,
                        chosenObjectiveAttrSeq = it.chosenObjectiveAttrSeq,
                        chosenCount = it.totalChosenCount,
                        regDt = Date(),
                        chgDt = Date())
            }
        }
        tbReviewSurveyRatingSummaryByProdRepository.findRatingSummaryByProdNo(prodNo).run {
            forEach {
                tbReviewSurveyRatingSummaryByProdRepository.upsertTotalRatingCountAbsolutely(
                        prodNo = it.prodNo,
                        questionSeq = it.questionSeq,
                        ratingValue = it.ratingValue,
                        ratingValueCount = it.totalRatingCount,
                        regDt = Date(),
                        chgDt = Date())
            }
        }
    }

    @Transactional
    fun setCalculatedSurveyChannelProdInfo(productNo: BigInteger, reviewChannel: String?) {
        val reviewChannel = reviewChannel ?: ReviewChannel.Constants.WMP

        tbReviewSurveyObjectiveSummaryByChannelProdRepository.updateSummaryZeroByProdNo(productNo,
                                                                                        reviewChannel,
                                                                                        Date())
        tbReviewSurveyRatingSummaryByChannelProdRepository.updateSummaryZeroByProdNo(productNo,
                                                                                     reviewChannel,
                                                                                     Date())

        tbReviewSurveyObjectiveSummaryByChannelProdRepository.findObjectiveSummaryByChannelProdNo(productNo,
                                                                                                  reviewChannel)
                .run {
                    forEach {
                        tbReviewSurveyObjectiveSummaryByChannelProdRepository.upsertTotalChosenCountAbsolutely(
                                prodNo = it.prodNo,
                                reviewChannel = it.reviewChannel,
                                questionSeq = it.questionSeq,
                                chosenObjectiveAttrSeq = it.chosenObjectiveAttrSeq,
                                chosenCount = it.totalChosenCount,
                                regDt = Date(),
                                chgDt = Date())
                    }
                }
        tbReviewSurveyRatingSummaryByChannelProdRepository.findRatingSummaryByChannelProdNo(productNo, reviewChannel)
                .run {
                    forEach {
                        tbReviewSurveyRatingSummaryByChannelProdRepository.upsertTotalRatingCountAbsolutely(
                                prodNo = it.prodNo,
                                reviewChannel = it.reviewChannel,
                                questionSeq = it.questionSeq,
                                ratingValue = it.ratingValue,
                                ratingValueCount = it.totalRatingCount,
                                regDt = Date(),
                                chgDt = Date())
                    }
                }
    }

    @Transactional
    fun migSurvey(reviewSeq: BigInteger, prodNo: BigInteger, orgProdNo: BigInteger) {
        tbReviewSurveyAnswerRepository.updateSurveyAnswerProdNoByReviewSeqAndProdNo(
                reviewSeq, prodNo, orgProdNo, Date())
        tbReviewSurveyAnswerHistoryRepository.insertBySelect(reviewSeq, Date(), HistoryAction.UPDATE.code)
    }
}
