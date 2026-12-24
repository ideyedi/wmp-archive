package com.wemakeprice.review.dao.wmp_review.entity.custom

interface SurveyQuestionMappedCateCdAnswer : SurveyQuestionMappedCateCd {
    val chosenObjectiveAttrSeq: Long?
    val inputValue: Long?
    val ratingValue: Long?
}