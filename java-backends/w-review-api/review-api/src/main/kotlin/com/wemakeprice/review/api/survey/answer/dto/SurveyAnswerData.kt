package com.wemakeprice.review.api.survey.answer.dto

import com.fasterxml.jackson.annotation.JsonInclude
import io.swagger.annotations.ApiModelProperty

data class SurveyAnswerData(
        @ApiModelProperty(notes = "선택한 객관식 속성 시퀀스", required = false)
        @get:JsonInclude(JsonInclude.Include.NON_NULL)
        var chosenObjectiveAttrSeq: Long?,

        @ApiModelProperty(notes = "별점 값", required = false)
        @get:JsonInclude(JsonInclude.Include.NON_NULL)
        var ratingValue: Long?,

        @ApiModelProperty(notes = "주관식 입력 값", required = false)
        @get:JsonInclude(JsonInclude.Include.NON_NULL)
        var inputValue: Long?
)