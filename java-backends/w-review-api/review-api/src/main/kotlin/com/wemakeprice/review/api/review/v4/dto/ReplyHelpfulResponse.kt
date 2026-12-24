package com.wemakeprice.review.api.review.v4.dto

import com.fasterxml.jackson.annotation.JsonProperty
import io.swagger.annotations.ApiModelProperty

data class ReplyHelpfulResponse(
        @ApiModelProperty(notes = "성공 여부", required = true)
        @get:JsonProperty("isSuccess")
        val isSuccess: Boolean,

        @ApiModelProperty(notes = "도움된 회수", required = true)
        val helpfulCount: Long,

        @ApiModelProperty(notes = "도움이 돼요 버튼 활성화 여부", required = true)
        @get:JsonProperty("isHelpful")
        var isHelpful: Boolean
)