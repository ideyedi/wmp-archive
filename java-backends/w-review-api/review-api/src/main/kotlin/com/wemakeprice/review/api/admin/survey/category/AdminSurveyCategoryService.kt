package com.wemakeprice.review.api.admin.survey.category

import com.wemakeprice.review.api.admin.survey.category.dto.MappingQuestionSeqList
import com.wemakeprice.review.config.db.WmpReviewDbConfiguration
import com.wemakeprice.review.core.exception.ReviewNotAllowedMixQuestionException
import com.wemakeprice.review.core.exception.ReviewSurveyNotValidProductQuestionRating
import com.wemakeprice.review.core.exception.ReviewSurveyQuestionInvalidInputType
import com.wemakeprice.review.dao.wmp_review.entity.TbSurveyQuestionCategoryMapping
import com.wemakeprice.review.dao.wmp_review.entity.custom.CategoryItem
import com.wemakeprice.review.dao.wmp_review.entity.custom.CategoryQuestion
import com.wemakeprice.review.dao.wmp_review.entity.custom.SurveyQuestionAttribute
import com.wemakeprice.review.dao.wmp_review.repository.TbSurveyQuestionCategoryMappingHistoryRepository
import com.wemakeprice.review.dao.wmp_review.repository.TbSurveyQuestionCategoryMappingRepository
import com.wemakeprice.review.dao.wmp_review.repository.TbSurveyQuestionRepository
import com.wemakeprice.review.enums.CategoryGroup
import com.wemakeprice.review.enums.HistoryAction
import com.wemakeprice.review.enums.SurveyInputType
import com.wemakeprice.review.enums.SurveyType
import com.wemakeprice.review.lib.makeHistory
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Propagation
import org.springframework.transaction.annotation.Transactional
import java.util.*

@Transactional(transactionManager = WmpReviewDbConfiguration.TRANSACTION_MANAGER,
               propagation = Propagation.REQUIRES_NEW,
               readOnly = true)
@Service
class AdminSurveyCategoryService(
        private val tbSurveyQuestionRepository: TbSurveyQuestionRepository,
        private val tbSurveyQuestionCategoryMappingRepository: TbSurveyQuestionCategoryMappingRepository,
        private val tbSurveyQuestionCategoryMappingHistoryRepository: TbSurveyQuestionCategoryMappingHistoryRepository
) {

    fun retrieveCategory(categoryGroup: String, cateCd: Long): List<CategoryItem> =
            tbSurveyQuestionCategoryMappingRepository.findCategoryItemByCategoryGroup(CategoryGroup.from(categoryGroup),
                                                                                      cateCd)

    fun retrieveQuestion(cateCd: Long): List<SurveyQuestionAttribute> =
            tbSurveyQuestionRepository.findSurveyQuestionAttributeByCateCd(cateCd)

    @Transactional
    fun mappingQuestion(empNo: String, cateCd: Long, mappingQuestionSeqList: MappingQuestionSeqList): Boolean {
        val now = Date()
        val tbSurveyQuestionCategoryMappingList = tbSurveyQuestionCategoryMappingRepository.findByCateCd(cateCd)
        val questionSeqs = mutableListOf<Long>().apply {
            addAll(mappingQuestionSeqList.customerQuestionSeqs)
            addAll(mappingQuestionSeqList.productQuestionSeqs)
        }

        // 유효성 검증
        tbSurveyQuestionRepository.findByQuestionSeqIn(mappingQuestionSeqList.customerQuestionSeqs).find {
            it.typeCd != SurveyType.CUSTOMER.code
        }?.also {
            throw ReviewSurveyQuestionInvalidInputType().apply {
                addPostMessage(" (${SurveyType.CUSTOMER.text})")
            }
        }

        tbSurveyQuestionRepository.findByQuestionSeqIn(mappingQuestionSeqList.productQuestionSeqs).also { questions ->
            questions.find { it.typeCd != SurveyType.PRODUCT.code }?.also {
                throw ReviewSurveyQuestionInvalidInputType().apply {
                    addPostMessage(" (${SurveyType.PRODUCT.text})")
                }
            }

            val ratingQuestion = questions.find { it.inputTypeCd == SurveyInputType.RATING.code }
            val objectiveQuestion = questions.find { it.inputTypeCd == SurveyInputType.OBJECTIVE.code }

            if (ratingQuestion != null) {
                if (objectiveQuestion != null) {
                    throw ReviewNotAllowedMixQuestionException()
                }

                if (mappingQuestionSeqList.customerQuestionSeqs.isNotEmpty()) {
                    throw ReviewSurveyNotValidProductQuestionRating()
                }
            }
        }

        // 삭제
        tbSurveyQuestionCategoryMappingList.filter {
            !questionSeqs.contains(it.questionSeq)
        }.forEach {
            tbSurveyQuestionCategoryMappingRepository.delete(it)
            tbSurveyQuestionCategoryMappingHistoryRepository.save(
                    it.makeHistory(HistoryAction.DELETE, empNo)
            )
        }

        // 등록/수정 항목들
        questionSeqs.forEachIndexed { index, questionSeq ->
            val priority = index.toLong()
            val entity = tbSurveyQuestionCategoryMappingList.find {
                it.questionSeq == questionSeq
            }

            // 수정
            entity?.also {
                // 변경사항이 있을때만 수정
                if (it.priority != priority) {
                    it.priority = priority
                    it.chgEmpNo = empNo
                    it.chgDt = now

                    tbSurveyQuestionCategoryMappingRepository.save(it)
                    tbSurveyQuestionCategoryMappingHistoryRepository.save(
                            it.makeHistory(HistoryAction.UPDATE, empNo)
                    )
                }
            }
            // 등록
            ?: TbSurveyQuestionCategoryMapping(
                    mappingSeq = null,
                    cateCd = cateCd,
                    priority = priority,
                    questionSeq = questionSeq,
                    regEmpNo = empNo,
                    regDt = now,
                    chgEmpNo = empNo,
                    chgDt = now
            ).also {
                tbSurveyQuestionCategoryMappingRepository.save(it)
                tbSurveyQuestionCategoryMappingHistoryRepository.save(
                        it.makeHistory(HistoryAction.CREATE, empNo)
                )
            }
        }

        return true
    }

    fun getCategoryQuestionList(): List<CategoryQuestion> =
            tbSurveyQuestionCategoryMappingRepository.findCategoryQuestion()

}