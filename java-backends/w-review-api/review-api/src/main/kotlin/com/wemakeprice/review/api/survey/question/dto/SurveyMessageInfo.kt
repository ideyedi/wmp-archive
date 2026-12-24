package com.wemakeprice.review.api.survey.question.dto

import io.swagger.annotations.ApiModelProperty

data class SurveyMessageInfo(
        @ApiModelProperty(notes = "상품질문 제목", required = true)
        val productQuestionTitle: String = "상품에 대한 정보를 입력해 주세요.",
        
        @ApiModelProperty(notes = "고객질문 제목", required = true)
        val customerQuestionTitle: String = "내 정보를 입력해 주세요 <font color='#999999'>(선택)</font>"
)

