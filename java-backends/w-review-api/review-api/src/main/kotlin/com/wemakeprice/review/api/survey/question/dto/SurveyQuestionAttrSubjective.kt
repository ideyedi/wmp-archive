package com.wemakeprice.review.api.survey.question.dto

import com.fasterxml.jackson.annotation.JsonInclude
import io.swagger.annotations.ApiModelProperty

data class SurveyQuestionAttrSubjective(
        @ApiModelProperty(notes = "질문 속성 시퀀스", required = true)
        val attrSeq: Long,

        @ApiModelProperty(notes = "단위 (주관식일 경우 사용)", required = false)
        @get:JsonInclude(JsonInclude.Include.NON_NULL)
        var itemUnit: String? = null,

        @ApiModelProperty(notes = "유효 범위 시작 (주관식일 경우 사용)", required = false)
        @get:JsonInclude(JsonInclude.Include.NON_NULL)
        var validRangeStart: Long? = null,

        @ApiModelProperty(notes = "유효 범위 끝 (주관식일 경우 사용)", required = false)
        @get:JsonInclude(JsonInclude.Include.NON_NULL)
        var validRangeEnd: Long? = null
)