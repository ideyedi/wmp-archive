package com.wemakeprice.review.api.survey.answer.dto

import io.swagger.annotations.ApiModelProperty

data class SurveyAnswerDataForSave(
        @ApiModelProperty(notes = "질문 시퀀스 값", required = true)
        val questionSeq: Long,

        @ApiModelProperty(notes = "응답 내용", required = true)
        val answer: SurveyAnswerData
)