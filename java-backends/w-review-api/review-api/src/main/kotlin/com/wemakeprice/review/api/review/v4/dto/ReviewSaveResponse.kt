package com.wemakeprice.review.api.review.v4.dto

import com.fasterxml.jackson.annotation.JsonInclude
import com.fasterxml.jackson.annotation.JsonProperty
import com.wemakeprice.review.api.topic.v4.dto.TopicFeedResponse
import io.swagger.annotations.ApiModelProperty

data class ReviewSaveResponse(
        @ApiModelProperty(notes = "성공 여부", required = true)
        @get:JsonProperty("isSuccess")
        val isSuccess: Boolean,

        @ApiModelProperty(notes = "후기", required = false)
        @JsonInclude(JsonInclude.Include.NON_NULL)
        val review: TopicFeedResponse? = null
)