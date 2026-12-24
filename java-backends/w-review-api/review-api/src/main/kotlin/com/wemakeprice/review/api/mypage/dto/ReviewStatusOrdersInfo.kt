package com.wemakeprice.review.api.mypage.dto

import com.fasterxml.jackson.annotation.JsonInclude
import com.wemakeprice.review.common.enums.ReviewStatusOrders
import io.swagger.annotations.ApiModelProperty
import java.math.BigInteger

data class ReviewStatusOrdersInfo(
        @ApiModelProperty(notes = "orderOptNo", required = false)
        @get:JsonInclude(JsonInclude.Include.NON_NULL)
        var orderOptNo: BigInteger = (-1).toBigInteger(),

        @ApiModelProperty(notes = "리뷰 상태", required = false)
        @get:JsonInclude(JsonInclude.Include.NON_NULL)
        var reviewStatusOrders: ReviewStatusOrders = ReviewStatusOrders.UNABLE_TO_WRITE,

        @ApiModelProperty(notes = "리뷰 키", required = false)
        var reviewSeq: BigInteger? = null
)