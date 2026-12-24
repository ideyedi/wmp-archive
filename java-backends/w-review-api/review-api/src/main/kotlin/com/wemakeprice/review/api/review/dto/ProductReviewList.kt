package com.wemakeprice.review.api.review.dto

import com.fasterxml.jackson.annotation.JsonInclude
import com.wemakeprice.review.common.dto.Pagination
import io.swagger.annotations.ApiModelProperty

data class ProductReviewList<T>(
        @ApiModelProperty(notes = "구매후기 개수", required = true)
        val reviewCount: Long = 0,

        @JsonInclude(JsonInclude.Include.NON_NULL)
        @ApiModelProperty(notes = "원상품의 구매후기 개수", required = false)
        val originReviewCount: Long? = null,

        @ApiModelProperty(notes = "포토후기 개수", required = true)
        val photoReviewCount: Long = 0,

        @ApiModelProperty(notes = "현재 유저가 신고한 리뷰 수", required = true)
        val reportedReviewCount: Int = 0,

        @ApiModelProperty(notes = "상품에 포함된 리뷰 리스트", required = true)
        val reviews: List<T> = listOf(),

        @ApiModelProperty(notes = "상품 페이지 정보", required = true)
        val pagination: Pagination = Pagination()
)