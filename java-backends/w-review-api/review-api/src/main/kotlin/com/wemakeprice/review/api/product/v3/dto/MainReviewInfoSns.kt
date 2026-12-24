package com.wemakeprice.review.api.product.v3.dto

import com.fasterxml.jackson.annotation.JsonInclude
import com.fasterxml.jackson.annotation.JsonProperty
import com.wemakeprice.review.api.review.v3.dto.ProductReviewSnsList
import com.wemakeprice.review.api.review.v3.dto.ReviewResponseSns
import io.swagger.annotations.ApiModelProperty

data class MainReviewInfoSns(
        @ApiModelProperty(notes = "상품만족도 평균", required = true)
        var satisfactionRate: Float = 0F,

        @ApiModelProperty(notes = "구매후기 노출 여부", required = false)
        @get:JsonProperty("isExposeReview")
        @get:JsonInclude(JsonInclude.Include.NON_NULL)
        var isExposeReview: Boolean? = null,

        @ApiModelProperty(notes = "상품 후기 베스트순 상위 5건", required = true)
        var reviewList: ProductReviewSnsList<ReviewResponseSns> = ProductReviewSnsList()
)