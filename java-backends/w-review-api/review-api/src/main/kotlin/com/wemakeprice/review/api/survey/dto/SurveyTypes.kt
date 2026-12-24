package com.wemakeprice.review.api.survey.dto

import com.fasterxml.jackson.annotation.*
import com.wemakeprice.review.config.RedisCacheConfig
import io.swagger.annotations.ApiModelProperty

class SurveyTypes {

    data class AnswerItem(
            @ApiModelProperty(notes = "서베이 질문", required = true)
            val questionText: String,

            @ApiModelProperty(notes = "응답 유형. 텍스트: TEXT, 별점: RATING", required = true)
            val answerType: AnswerType,

            @ApiModelProperty(notes = "서베이 응답 텍스트. 표시 유형이 TEXT 인 경우", required = true)
            val answerTextValue: String,

            @ApiModelProperty(notes = "서베이 응답 값. 표시 유형이 RATING 인 경우", required = true)
            val answerRatingValue: Float
    ) {

        enum class AnswerType {
            TEXT,
            RATING
        }

    }

    data class AnswerSummaryItem(
            @ApiModelProperty(notes = "응답 유형. 텍스트: TEXT, 별점: RATING", required = true)
            val answerType: AnswerType,

            @ApiModelProperty(notes = "서베이 응답 텍스트. 표시 유형이 TEXT 인 경우", required = true)
            val answerTextValue: String,

            @ApiModelProperty(notes = "응답률. 표시 유형이 TEXT 인 경우", required = true)
            val answerTextPct: String,

            @ApiModelProperty(notes = "서베이 평균 응답 값. 표시 유형이 RATING 인 경우", required = true)
            val answerRatingValue: Float
    ) {

        enum class AnswerType {
            TEXT,
            RATING
        }

    }

    data class AnswerSummaryItemWithMaxMark(
            @get:JsonUnwrapped
            val answerItem: AnswerSummaryItem,

            @get:JsonProperty("isMax")
            @ApiModelProperty(notes = "최대 응답을 받은 항목인지 여부", required = true)
            var isMax: Boolean
    )

    data class HighLevelSummaryItem(
            @ApiModelProperty(notes = "질문 텍스트", required = true)
            val questionText: String,

            @get:JsonUnwrapped
            val answerItem: AnswerSummaryItem
    )

    data class LowLevelSummaryItem(
            @ApiModelProperty(notes = "질문 텍스트", required = true)
            val questionText: String,

            @ApiModelProperty(notes = "응답 목록", required = true)
            val answers: List<AnswerSummaryItemWithMaxMark> = listOf(),

            @JsonIgnore
            var maxAnswerItem: AnswerSummaryItemWithMaxMark? = null
    )

    data class SummaryInfo(
            @ApiModelProperty(notes = "상위 요약 정보", required = true)
            val highLevelSummaries: List<HighLevelSummaryItem> = listOf(),

            @ApiModelProperty(notes = "하위 요약 정보", required = true)
            val lowLevelSummaries: List<LowLevelSummaryItem> = listOf()
    ): RedisCacheConfig.DefaultTypeTarget

    data class SearchFilterValueItem(
            val id: Long,
            val value: String
    )

    data class SearchFilterItem(
            @ApiModelProperty(notes = "핕터 식별자", required = true)
            val filterId: Long,

            @ApiModelProperty(notes = "핕터 텍스트", required = true)
            val filterText: String,

            @ApiModelProperty(notes = "필터 유형. 나열: LIST, 범위 선택: RANGE", required = true)
            val filterType: FilterType,

            @ApiModelProperty(notes = "필터 유형이 RANGE 인 경우 범위 시작값", required = true)
            val rangeStart: Int,

            @ApiModelProperty(notes = "필터 유형이 RANGE 인 경우 범위 종료값", required = true)
            val rangeEnd: Int,

            @ApiModelProperty(notes = "필터 유형이 RANGE 인 경우 범위 스텝값", required = true)
            val rangeStep: Int,

            @ApiModelProperty(notes = "필터 유형이 RANGE 인 경우 단위", required = true)
            val rangeUnit: String,

            @ApiModelProperty(notes = "필터 유형이 LIST 인 경우 값 목록", required = true)
            val values: List<SearchFilterValueItem>
    ) {

        companion object {
            const val RANGE_STEP_DEFAULT = 5
        }

        enum class FilterType {
            LIST,
            RANGE
        }

    }

    data class SearchFilterParamItem(
            @ApiModelProperty(notes = "핕터 식별자", required = true)
            val filterId: Long,

            @ApiModelProperty(notes = "필터 유형. 나열: LIST, 범위 선택: RANGE", required = true)
            val filterType: FilterType,

            @ApiModelProperty(notes = "필터 유형이 RANGE 인 경우 범위 시작값", required = true)
            val rangeStart: Int,

            @ApiModelProperty(notes = "필터 유형이 RANGE 인 경우 범위 종료값", required = true)
            val rangeEnd: Int,

            @ApiModelProperty(notes = "필터 유형이 LIST 인 경우 값 ID 목록", required = true)
            val valueIds: List<Long>
    ) {
        enum class FilterType {
            LIST,
            RANGE
        }
    }

}