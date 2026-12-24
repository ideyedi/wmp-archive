package com.wemakeprice.review.api.user.v3.dto

import com.fasterxml.jackson.annotation.JsonInclude
import com.fasterxml.jackson.annotation.JsonProperty
import io.swagger.annotations.ApiModelProperty

data class WritableReviewList (
    @ApiModelProperty(notes = "작성가능 후기 3개 초과 여부", required = true)
    @get:ApiModelProperty(notes = "작성가능 후기 3개 초과 여부", required = true)
    @get:JsonProperty("isWritableReviewOver3")
    var isWritableReviewOver3: Boolean? = null,

    @get:JsonInclude(JsonInclude.Include.NON_NULL)
    @ApiModelProperty(notes = "작성가능 후기 썸네일", required = false)
    var writableReviewThumbnails: List<String>? = null
)
