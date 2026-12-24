package com.wemakeprice.review.api.product.dto

import io.swagger.annotations.ApiModelProperty
import java.math.BigInteger

data class ProdReviewSummaryInfo(
        @ApiModelProperty(notes = "상품 번호", required = true)
        var prodNo: BigInteger,

        @ApiModelProperty(notes = "상품만족도 평균", required = true)
        var satisfactionRate: Float = 0F,

        @ApiModelProperty(notes = "리뷰 갯수", required = true)
        var reviewCount: Int = 0
)

interface ProdReviewSummaryInfoInterface {
    var prodNo: BigInteger
    var satisfactionRate: Float
    var reviewCount: Int
}