package com.wemakeprice.review.api.admin.survey.question

import com.wemakeprice.review.config.db.WmpReviewDbConfiguration
import com.wemakeprice.review.core.exception.ReviewSurveyQuestionDuplicateManagedName
import com.wemakeprice.review.core.exception.ReviewSurveyQuestionInvalidInputType
import com.wemakeprice.review.core.exception.ReviewSurveyQuestionNotFound
import com.wemakeprice.review.core.exception.ReviewSurveyQuestionObjectiveMissingItem
import com.wemakeprice.review.dao.wmp_review.entity.TbSurveyQuestion
import com.wemakeprice.review.dao.wmp_review.entity.TbSurveyQuestionAttrObjective
import com.wemakeprice.review.dao.wmp_review.entity.TbSurveyQuestionAttrSubjective
import com.wemakeprice.review.dao.wmp_review.entity.TbSurveyQuestionHistory
import com.wemakeprice.review.dao.wmp_review.entity.custom.SurveyQuestionAttribute
import com.wemakeprice.review.dao.wmp_review.repository.TbSurveyQuestionAttrObjectiveRepository
import com.wemakeprice.review.dao.wmp_review.repository.TbSurveyQuestionAttrSubjectiveRepository
import com.wemakeprice.review.dao.wmp_review.repository.TbSurveyQuestionHistoryRepository
import com.wemakeprice.review.dao.wmp_review.repository.TbSurveyQuestionRepository
import com.wemakeprice.review.enums.HistoryAction
import com.wemakeprice.review.enums.SurveyInputType
import com.wemakeprice.review.enums.SurveyType
import com.wemakeprice.review.enums.YnFlag
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Propagation
import org.springframework.transaction.annotation.Transactional
import java.util.*

@Transactional(transactionManager = WmpReviewDbConfiguration.TRANSACTION_MANAGER,
               propagation = Propagation.REQUIRES_NEW,
               readOnly = true)
@Service
class AdminSurveyQuestionService(
        private val tbSurveyQuestionRepository: TbSurveyQuestionRepository,
        private val tbSurveyQuestionHistoryRepository: TbSurveyQuestionHistoryRepository,
        private val tbSurveyQuestionAttrObjectiveRepository: TbSurveyQuestionAttrObjectiveRepository,
        private val tbSurveyQuestionAttrSubjectiveRepository: TbSurveyQuestionAttrSubjectiveRepository
) {

    fun searchByName(surveyType: SurveyType,
                     name: String
    ): List<SurveyQuestionAttribute> =
            tbSurveyQuestionRepository.findSurveyQuestionAttributeByTypeCdAndName(surveyType.code, name)

    fun isExistsQuestion(surveyType: SurveyType, managedName: String): Boolean =
            tbSurveyQuestionRepository.findByTypeCdAndManagedName(surveyType.code, managedName) !== null

    @Transactional
    fun updateQuestionUsableYn(empNo: String, questionSeq: Long, useYn: String): Boolean =
            tbSurveyQuestionRepository.findByQuestionSeq(questionSeq)?.let { tbSurveyQuestion ->

                tbSurveyQuestion.apply {
                    this.useYn = YnFlag.from(useYn).code
                    chgEmpNo = empNo
                    chgDt = Date()
                }.also {
                    tbSurveyQuestionRepository.save(it)
                }.also {
                    registerQuestionHistory(it, HistoryAction.UPDATE, empNo)
                }
                return true

            } ?: throw ReviewSurveyQuestionNotFound()

    @Transactional
    fun registerProductQuestion(empNo: String,
                                name: String,
                                inputType: SurveyInputType,
                                itemValue: List<String>,
                                useYn: String
    ): Boolean =
            tbSurveyQuestionRepository.findByManagedName(name)?.let {
                throw ReviewSurveyQuestionDuplicateManagedName()
            } ?: run {
                when (inputType) {
                    SurveyInputType.OBJECTIVE -> {
                        registerObjectiveQuestion(surveyType = SurveyType.PRODUCT,
                                                  empNo = empNo,
                                                  name = name,
                                                  managedName = name,
                                                  itemValue = itemValue,
                                                  useYn = YnFlag.from(useYn))
                    }
                    SurveyInputType.RATING    -> {
                        registerRatingQuestion(surveyType = SurveyType.PRODUCT,
                                               empNo = empNo,
                                               name = name,
                                               managedName = name,
                                               useYn = YnFlag.from(useYn))
                    }
                    else                      -> {
                        throw ReviewSurveyQuestionInvalidInputType()
                    }
                }

                true
            }

    @Transactional
    fun registerCustomerQuestion(empNo: String,
                                 name: String,
                                 managedName: String,
                                 inputType: SurveyInputType,
                                 itemValue: List<String>? = null,
                                 itemUnit: String? = null,
                                 validRangeStart: Long? = null,
                                 validRangeEnd: Long? = null,
                                 useYn: String
    ): Boolean =
            tbSurveyQuestionRepository.findByManagedName(managedName)?.let {
                throw ReviewSurveyQuestionDuplicateManagedName()
            } ?: run {
                when (inputType) {
                    SurveyInputType.OBJECTIVE  -> {
                        registerObjectiveQuestion(surveyType = SurveyType.CUSTOMER,
                                                  empNo = empNo,
                                                  name = name,
                                                  managedName = managedName,
                                                  itemValue = itemValue!!,
                                                  useYn = YnFlag.from(useYn))
                    }
                    SurveyInputType.SUBJECTIVE -> {
                        registerSubjectiveQuestion(surveyType = SurveyType.CUSTOMER,
                                                   empNo = empNo,
                                                   name = name,
                                                   managedName = managedName,
                                                   itemUnit = itemUnit!!,
                                                   validRangeStart = validRangeStart!!,
                                                   validRangeEnd = validRangeEnd!!,
                                                   useYn = YnFlag.from(useYn))
                    }
                    else                       -> {
                        throw ReviewSurveyQuestionInvalidInputType()
                    }
                }

                true
            }

    private fun registerObjectiveQuestion(surveyType: SurveyType,
                                          empNo: String,
                                          name: String,
                                          managedName: String,
                                          itemValue: List<String>,
                                          useYn: YnFlag
    ): Boolean {
        TbSurveyQuestion(
                questionSeq = null,
                name = name,
                managedName = managedName,
                typeCd = surveyType.code,
                inputTypeCd = SurveyInputType.OBJECTIVE.code,
                useYn = useYn.code,
                regEmpNo = empNo,
                regDt = Date(),
                chgEmpNo = empNo,
                chgDt = Date()
        ).also {
            tbSurveyQuestionRepository.save(it)
        }.also { tbSurveyQuestion ->
            itemValue.find {
                it == ""
            }?.let {
                throw ReviewSurveyQuestionObjectiveMissingItem()
            }

            itemValue.forEach { itemValue ->
                tbSurveyQuestionAttrObjectiveRepository.save(TbSurveyQuestionAttrObjective(
                        attrSeq = null,
                        questionSeq = tbSurveyQuestion.questionSeq!!,
                        itemValue = itemValue,
                        regDt = Date(),
                        chgDt = Date()
                ))
            }
        }.also {
            registerQuestionHistory(it, HistoryAction.CREATE, empNo)
        }

        return true
    }

    private fun registerSubjectiveQuestion(surveyType: SurveyType,
                                           empNo: String,
                                           name: String,
                                           managedName: String,
                                           itemUnit: String,
                                           validRangeStart: Long,
                                           validRangeEnd: Long,
                                           useYn: YnFlag
    ): Boolean {
        TbSurveyQuestion(
                questionSeq = null,
                name = name,
                managedName = managedName,
                typeCd = surveyType.code,
                inputTypeCd = SurveyInputType.SUBJECTIVE.code,
                useYn = useYn.code,
                regEmpNo = empNo,
                regDt = Date(),
                chgEmpNo = empNo,
                chgDt = Date()
        ).also {
            tbSurveyQuestionRepository.save(it)
        }.also { tbSurveyQuestion ->
            tbSurveyQuestionAttrSubjectiveRepository.save(TbSurveyQuestionAttrSubjective(
                    attrSeq = null,
                    questionSeq = tbSurveyQuestion.questionSeq!!,
                    itemUnit = itemUnit,
                    validRangeStart = validRangeStart,
                    validRangeEnd = validRangeEnd,
                    regDt = Date(),
                    chgDt = Date()
            ))
        }.also {
            registerQuestionHistory(it, HistoryAction.CREATE, empNo)
        }

        return true
    }

    private fun registerRatingQuestion(surveyType: SurveyType,
                                       empNo: String,
                                       name: String,
                                       managedName: String,
                                       useYn: YnFlag
    ): Boolean {
        TbSurveyQuestion(
                questionSeq = null,
                name = name,
                managedName = managedName,
                typeCd = surveyType.code,
                inputTypeCd = SurveyInputType.RATING.code,
                useYn = useYn.code,
                regEmpNo = empNo,
                regDt = Date(),
                chgEmpNo = empNo,
                chgDt = Date()
        ).also {
            tbSurveyQuestionRepository.save(it)
        }.also {
            registerQuestionHistory(it, HistoryAction.CREATE, empNo)
        }

        return true
    }

    private fun registerQuestionHistory(tbSurveyQuestion: TbSurveyQuestion,
                                        historyAction: HistoryAction,
                                        empNo: String
    ) {
        tbSurveyQuestionHistoryRepository.save(TbSurveyQuestionHistory(
                historyNo = null,
                actionCd = historyAction.code,
                questionSeq = tbSurveyQuestion.questionSeq!!,
                name = tbSurveyQuestion.name,
                managedName = tbSurveyQuestion.managedName,
                typeCd = tbSurveyQuestion.typeCd,
                inputTypeCd = tbSurveyQuestion.inputTypeCd,
                useYn = tbSurveyQuestion.useYn,
                regEmpNo = empNo,
                regDt = Date()
        ))
    }
}