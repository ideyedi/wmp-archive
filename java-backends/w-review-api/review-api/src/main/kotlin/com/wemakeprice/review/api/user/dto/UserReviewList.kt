package com.wemakeprice.review.api.user.dto

import com.fasterxml.jackson.annotation.JsonInclude
import com.fasterxml.jackson.annotation.JsonProperty
import com.wemakeprice.review.common.dto.Pagination
import io.swagger.annotations.ApiModelProperty

data class UserReviewList(
        @JsonProperty(required = true)
        @ApiModelProperty(notes = "작성한 후기 개수", required = true)
        var reviewCount: Long = -1L,

        @JsonProperty(required = true)
        @ApiModelProperty(notes = "작성한 후기", required = true)
        var userReviews: List<UserReview> = emptyList(),

        @ApiModelProperty(notes = "페이지 정보", required = true)
        @get:JsonInclude(JsonInclude.Include.NON_NULL)
        val pagination: Pagination? = null
)