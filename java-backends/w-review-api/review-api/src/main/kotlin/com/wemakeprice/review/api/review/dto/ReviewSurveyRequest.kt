package com.wemakeprice.review.api.review.dto

import com.fasterxml.jackson.annotation.JsonInclude
import com.wemakeprice.review.api.survey.answer.dto.SurveyAnswerDataForSave
import io.swagger.annotations.ApiModelProperty
import java.math.BigInteger

data class ReviewSurveyRequest(
        @ApiModelProperty(notes = "상품 만족도", required = true)
        val satisfaction: Int?,

        @ApiModelProperty(notes = "리뷰 내용", required = true)
        val content: String,

        @ApiModelProperty(notes = "첨부 이미지 리스트", required = true)
        var imageAttachSeqList: List<BigInteger>,

        @ApiModelProperty(notes = "(v2.1) 서베이 응답값", required = false)
        @get:JsonInclude(JsonInclude.Include.NON_NULL)
        val surveyAnswers: List<SurveyAnswerDataForSave>?
)