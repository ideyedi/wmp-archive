package com.wemakeprice.review.api.survey.question.dto

import com.fasterxml.jackson.annotation.JsonInclude
import io.swagger.annotations.ApiModelProperty

data class SurveyQuestionAttrObjective(
        @ApiModelProperty(notes = "질문 속성 시퀀스", required = true)
        val attrSeq: Long,

        @ApiModelProperty(notes = "속성 값 (객관식일 경우 사용)", required = false)
        @get:JsonInclude(JsonInclude.Include.NON_NULL)
        var itemValue: String? = null
)