package com.wemakeprice.review.api.brandStore.dto

import com.fasterxml.jackson.annotation.JsonProperty
import com.fasterxml.jackson.annotation.JsonUnwrapped
import com.wemakeprice.review.api.review.dto.ReviewResponse
import io.swagger.annotations.ApiModelProperty
import java.math.BigInteger

data class BrandStoreReviewDto(
        @get:JsonUnwrapped
        val reviewResponse: ReviewResponse,

        @JsonProperty(required = true)
        @ApiModelProperty(notes = "상품번호", required = true)
        var productNo: BigInteger = BigInteger.ZERO,

        @JsonProperty(required = true)
        @ApiModelProperty(notes = "상품 섬네일 이미지 uri", required = true)
        var thumbnailUri: String = ""
)