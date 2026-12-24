package com.wemakeprice.review.api.user.v3.dto

import com.fasterxml.jackson.annotation.JsonProperty
import com.wemakeprice.review.api.category.v3.dto.CategoryResponse
import com.wemakeprice.review.api.review.v3.dto.ReviewResponseSns
import io.swagger.annotations.ApiModelProperty

data class UserCategoryReviewList (
        @JsonProperty(required = true)
        @ApiModelProperty(notes = "모아보기 분류", required = true)
        var categories: List<CategoryResponse> = emptyList(),

        @JsonProperty(required = true)
        @ApiModelProperty(notes = "모아보기 후기", required = true)
        var categoryReviews: List<ReviewResponseSns> = emptyList()
)
