package com.wemakeprice.review.api.review.dto

import com.fasterxml.jackson.annotation.JsonProperty
import io.swagger.annotations.ApiModelProperty

data class ReviewHelpfulResponse(
        @ApiModelProperty(notes = "성공 여부", required = true)
        @get:JsonProperty("isSuccess")
        val isSuccess: Boolean,

        @ApiModelProperty(notes = "도움된 회수", required = true)
        val helpfulCount: Long,

        @ApiModelProperty(notes = "도움이 돼요 버튼 활성화 여부", required = true)
        @get:JsonProperty("isHelpful")
        var isHelpful: Boolean,

        @ApiModelProperty(notes = "도움이 안돼요 버튼 활성화 여부", required = true)
        @get:JsonProperty("isUnhelpful")
        val isUnhelpful: Boolean
)