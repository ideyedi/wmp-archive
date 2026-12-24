package com.wemakeprice.review.api.product.v3.dto

import com.fasterxml.jackson.annotation.JsonInclude
import com.fasterxml.jackson.annotation.JsonProperty
import com.wemakeprice.review.api.product.dto.SatisfactionRate
import com.wemakeprice.review.api.review.v3.dto.ProductReviewSnsList
import io.swagger.annotations.ApiModelProperty

data class AllReviewSnsInfo<T>(
        @ApiModelProperty(notes = "이전 구매후기 노출 여부", required = true)
        @get:JsonProperty("isExposeLegacyReview")
        @get:JsonInclude(JsonInclude.Include.NON_NULL)
        var isExposeLegacyReview: Boolean? = null,

        @ApiModelProperty(notes = "이전 구매후기 개수", required = true)
        @get:JsonInclude(JsonInclude.Include.NON_NULL)
        var legacyReviewCount: Long? = null,

        @ApiModelProperty(notes = "이전 구매후기 딜 아이디", required = true)
        @get:JsonInclude(JsonInclude.Include.NON_NULL)
        var dealId: Long? = null,

        @ApiModelProperty(notes = "이전 구매후기 옵션 아이디", required = true)
        @get:JsonInclude(JsonInclude.Include.NON_NULL)
        var optionId: Long? = null,

        @ApiModelProperty(notes = "구매후기 노출 여부", required = false)
        @get:JsonProperty("isExposeReview")
        @get:JsonInclude(JsonInclude.Include.NON_NULL)
        var isExposeReview: Boolean? = null,

        @ApiModelProperty(notes = "상품만족도 평균 및 비율", required = true)
        var satisfactionRate: SatisfactionRate = SatisfactionRate(),

        @ApiModelProperty(notes = "카탈로그 번호", required = false)
        @get:JsonProperty("catalogId")
        @get:JsonInclude(JsonInclude.Include.NON_NULL)
        var catalogId: Long? = null,

        @ApiModelProperty(notes = "후기 리스트", required = true)
        var reviewList: ProductReviewSnsList<T> = ProductReviewSnsList()
)