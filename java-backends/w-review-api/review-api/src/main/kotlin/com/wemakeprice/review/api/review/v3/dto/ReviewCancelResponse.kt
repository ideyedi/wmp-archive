package com.wemakeprice.review.api.review.v3.dto

import com.fasterxml.jackson.annotation.JsonInclude
import com.fasterxml.jackson.annotation.JsonProperty
import io.swagger.annotations.ApiModelProperty

data class ReviewModifyResponse(
        @ApiModelProperty(notes = "성공 여부", required = true)
        @get:JsonProperty("isSuccess")
        val isSuccess: Boolean,

        @ApiModelProperty(notes = "후기", required = false)
        @JsonInclude(JsonInclude.Include.NON_NULL)
        val review: ReviewResponseSns?
)