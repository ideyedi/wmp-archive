package com.wemakeprice.review.dao.wmp_review.repository

import com.wemakeprice.review.dao.wmp_review.entity.TbSurveyQuestionCategoryMappingHistory
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository

@Repository
interface TbSurveyQuestionCategoryMappingHistoryRepository :
        JpaRepository<TbSurveyQuestionCategoryMappingHistory, Long> {
    fun findByCateCd(cateCd: Long): List<TbSurveyQuestionCategoryMappingHistory>
}