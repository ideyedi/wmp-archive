package com.wemakeprice.review.api.survey.question.dto

import com.fasterxml.jackson.annotation.JsonInclude
import com.wemakeprice.review.api.survey.answer.dto.SurveyAnswerData
import com.wemakeprice.review.core.exception.ReviewSurveyQuestionInvalidInputType
import com.wemakeprice.review.enums.SurveyInputType
import io.swagger.annotations.ApiModelProperty

data class SurveyQuestionCustomer(
        @ApiModelProperty(notes = "질문 시퀀스", required = true)
        val questionSeq: Long,

        @ApiModelProperty(notes = "질문 순서", required = true)
        val priority: Long,

        @ApiModelProperty(notes = "응답 유형", required = true)
        val answerType: AnswerType,

        @ApiModelProperty(notes = "질문명", required = true)
        val name: String
) {
    @ApiModelProperty(notes = "질문 속성", required = false)
    @get:JsonInclude(JsonInclude.Include.NON_NULL)
    var attrs: List<SurveyQuestionAttrObjective>? = null

    @ApiModelProperty(notes = "질문 속성", required = false)
    @get:JsonInclude(JsonInclude.Include.NON_NULL)
    var attr: SurveyQuestionAttrSubjective? = null

    @ApiModelProperty(notes = "응답 정보 (구매후기 수정화면에서 노출)", required = false)
    @get:JsonInclude(JsonInclude.Include.NON_NULL)
    var answer: SurveyAnswerData? = null
        set(surveyAnswerData) {
            field = surveyAnswerData?.takeUnless {
                it.chosenObjectiveAttrSeq == null
                && it.ratingValue == null
                && it.inputValue == null
            }
        }

    constructor(questionSeq: Long, priority: Long, inputTypeCd: SurveyInputType, name: String) : this(
            questionSeq = questionSeq,
            priority = priority,
            name = name,
            answerType = when (inputTypeCd) {
                SurveyInputType.SUBJECTIVE -> AnswerType.TEXT
                SurveyInputType.OBJECTIVE  -> AnswerType.SELECT
                else                       -> throw ReviewSurveyQuestionInvalidInputType()
            }
    )

    enum class AnswerType {
        TEXT,
        SELECT
    }
}