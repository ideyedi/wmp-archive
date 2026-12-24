package com.wemakeprice.review.api.survey.question.dto

import com.fasterxml.jackson.annotation.JsonInclude
import io.swagger.annotations.ApiModelProperty

data class Survey(
        @ApiModelProperty(notes = "상품정보 질문", required = false)
        @get:JsonInclude(JsonInclude.Include.NON_NULL)
        val productQuestions: List<SurveyQuestionProduct>? = null,

        @ApiModelProperty(notes = "고객정보 질문", required = false)
        @get:JsonInclude(JsonInclude.Include.NON_NULL)
        val customerQuestions: List<SurveyQuestionCustomer>? = null,

        @ApiModelProperty(notes = "메세지 정보 (앱에서만 노출)", required = false)
        @get:JsonInclude(JsonInclude.Include.NON_NULL)
        var messageInfo: SurveyMessageInfo? = null
) {
        constructor(isApp: Boolean,
                    productQuestions: MutableList<SurveyQuestionProduct>,
                    customerQuestions: MutableList<SurveyQuestionCustomer>?
        ) : this(productQuestions, customerQuestions) {
                if (isApp) {
                        messageInfo = SurveyMessageInfo()
                }
        }


}

