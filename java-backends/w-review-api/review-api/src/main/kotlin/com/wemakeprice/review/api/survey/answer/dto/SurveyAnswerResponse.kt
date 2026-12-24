package com.wemakeprice.review.api.survey.answer.dto

import io.swagger.annotations.ApiModelProperty

data class SurveyAnswerResponse(
        @ApiModelProperty(notes = "질문명", required = true)
        val questionText: String,

        @ApiModelProperty(notes = "응답 유형 (RATING|TEXT)", required = true)
        val answerType: AnswerType,

        @ApiModelProperty(notes = "TEXT 응답 값", required = true)
        val answerTextValue: String = "",

        @ApiModelProperty(notes = "RATING 응답 값", required = true)
        val answerRatingValue: Long = 0
) {
    enum class AnswerType {
        RATING,
        TEXT
    }
}


