package com.wemakeprice.review.api.admin.survey.question.dto

import com.fasterxml.jackson.annotation.JsonProperty
import com.wemakeprice.review.dao.wmp_review.entity.custom.SurveyQuestionAttribute
import com.wemakeprice.review.enums.SurveyInputType
import io.swagger.annotations.ApiModelProperty

class SurveyQuestion {
    data class SearchParam(
            var name: String = ""
    )

    data class SearchResult(
            var questionCount: Int,
            var questionList: List<SurveyQuestionAttribute>
    ) {
        constructor(questionList: List<SurveyQuestionAttribute>) : this(
                questionCount = questionList.count(),
                questionList = questionList
        )
    }

    data class DuplicationResult(
            @get:JsonProperty("isExists")
            @ApiModelProperty(notes = "질문명 중복 여부", required = true)
            var exists: Boolean
    )

    data class ProductRegisterParam(
            var name: String,
            var inputType: SurveyInputType,
            var itemValue: List<String>,
            var useYn: String
    )

    data class CustomerRegisterParam(
            var name: String,
            var managedName: String,
            var inputType: SurveyInputType,
            var itemValue: List<String>? = null,
            var itemUnit: String? = null,
            var validRangeStart: Long? = null,
            var validRangeEnd: Long? = null,
            var useYn: String
    )

    data class RegisterResult(
            @get:JsonProperty("isSuccess")
            @ApiModelProperty(notes = "등록 성공 여부", required = true)
            var success: Boolean
    )

    data class UpdateParam(
            var useYn: String = ""
    )

    data class UpdateResult(
            @get:JsonProperty("isSuccess")
            @ApiModelProperty(notes = "업데이트 성공 여부", required = true)
            var success: Boolean
    )
}