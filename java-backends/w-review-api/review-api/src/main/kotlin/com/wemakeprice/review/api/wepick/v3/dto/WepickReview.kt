package com.wemakeprice.review.api.wepick.v3.dto

import com.fasterxml.jackson.annotation.JsonProperty
import com.wemakeprice.review.api.review.v3.dto.ReviewDetailSns
import io.swagger.annotations.ApiModelProperty

data class WepickReview(
        @JsonProperty(required = true)
        @ApiModelProperty(notes = "후기 개수", required = true)
        var reviewCount: Int = 0,

        @JsonProperty(required = true)
        @ApiModelProperty(notes = "후기", required = true)
        var reviews: List<ReviewDetailSns> = emptyList()
)