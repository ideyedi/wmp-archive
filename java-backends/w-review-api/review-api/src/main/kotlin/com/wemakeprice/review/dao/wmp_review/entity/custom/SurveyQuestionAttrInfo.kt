package com.wemakeprice.review.dao.wmp_review.entity.custom

interface SurveyQuestionAttrInfo {
    val questionSeq: Long
    val typeCd: String
    val inputTypeCd: String
    val objectiveAttrs: String
    val validRangeStart: Long
    val validRangeEnd: Long
}