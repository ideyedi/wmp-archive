package com.wemakeprice.review.api.review.v4.dto

import com.fasterxml.jackson.annotation.JsonInclude
import com.fasterxml.jackson.annotation.JsonProperty
import io.swagger.annotations.ApiModelProperty

data class ReplyResponse(
        @ApiModelProperty(notes = "성공 여부", required = true)
        @get:JsonProperty("isSuccess")
        val isSuccess: Boolean,

        @ApiModelProperty(notes = "댓글/답글", required = false)
        @JsonInclude(JsonInclude.Include.NON_NULL)
        val reply: ReplyDetail?
)