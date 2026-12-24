package com.wemakeprice.review.api.catalog.v4.dto

import com.fasterxml.jackson.annotation.JsonInclude
import io.swagger.annotations.ApiModelProperty
import java.math.BigInteger

data class ReviewCatalogList<T>(
        @ApiModelProperty(notes = "구매후기 개수", required = true)
        val reviewCount: Long = 0,

        @JsonInclude(JsonInclude.Include.NON_NULL)
        @ApiModelProperty(notes = "원상품의 구매후기 개수", required = false)
        val originReviewCount: Long? = null,

        @ApiModelProperty(notes = "상품에 포함된 리뷰 리스트", required = true)
        val reviews: List<T> = listOf(),

        var lastReviewSeqWMP: BigInteger? = null,

        var lastReviewSeqEP: String? = null,

        var lastCommonInfo: Long? = null
)