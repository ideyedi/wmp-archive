package com.wemakeprice.review.api.brandStore.v3.dto

import com.wemakeprice.review.common.dto.Pagination
import io.swagger.annotations.ApiModelProperty

data class BrandStoreReviewResponse(
        @ApiModelProperty(notes = "리뷰 리스트", required = true)
        var reviews: List<BrandStoreReviewDto> = listOf(),

        @ApiModelProperty(notes = "상품 페이지 정보", required = true)
        val pagination: Pagination = Pagination()
)