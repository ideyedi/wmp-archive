package com.wemakeprice.review.dao.wmp_review.entity.custom

import java.math.BigInteger

interface SurveyAnswer {
    val reviewSeq: BigInteger
    val questionText: String
    val typeCd: String
    val inputTypeCd: String
    val answerTextValue: String
    val answerRatingValue: Float
}

interface SurveyAnswerRatingSummary {
    val questionSeq: Long
    val name: String
    val ratingValue: Long
    val totalRatingCount: Long
}

interface SurveyAnswerObjectiveSummary {
    val questionSeq: Long
    val name: String
    val itemValue: String
    val totalChosenCount: Long
}