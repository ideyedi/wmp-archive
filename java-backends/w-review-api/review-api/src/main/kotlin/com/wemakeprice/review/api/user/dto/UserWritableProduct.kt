package com.wemakeprice.review.api.user.dto

import com.fasterxml.jackson.annotation.JsonProperty
import com.wemakeprice.review.dao.wmp_review.entity.TbViewOrderShippingInfo
import io.swagger.annotations.ApiModelProperty
import java.math.BigInteger
import java.util.*

data class UserWritableProduct(
        @JsonProperty(required = true)
        @ApiModelProperty(notes = "주문 식별 번호", required = true)
        var orderOptionNo: BigInteger = BigInteger.valueOf(-1),

        @JsonProperty(required = true)
        @ApiModelProperty(notes = "주문번호", required = true)
        var orderNo: BigInteger = BigInteger.valueOf(-1),

        @JsonProperty(required = true)
        @ApiModelProperty(notes = "상품번호", required = true)
        var productNo: BigInteger = BigInteger.valueOf(-1),

        @JsonProperty(required = true)
        @ApiModelProperty(notes = "옵션번호", required = true)
        var optionNo: BigInteger = BigInteger.valueOf(-1),

        @JsonProperty(required = true)
        @ApiModelProperty(notes = "섬네일 이미지 uri", required = true)
        var thumbnailUri: String = "",

        @JsonProperty(required = true)
        @ApiModelProperty(notes = "상품명", required = true)
        var productName: String = "",

        @JsonProperty(required = true)
        @ApiModelProperty(notes = "옵션명", required = true)
        var optionName: String = "",

        @JsonProperty(required = true)
        @ApiModelProperty(notes = "구매일", required = true)
        var paymentDate: Date = Date(),

        @JsonProperty(required = false)
        @get:JsonProperty("isExposeReview")
        @ApiModelProperty(notes = "리뷰 노출 여부", required = false)
        var isExposeReview: Boolean = true
) {
    companion object {
        fun makeFromTbViewOrderShippingInfo(
                tbViewOrderShippingInfo: TbViewOrderShippingInfo,
                thumbnailUri: String,
                optionName: String,
                isExposeReview: Boolean = true
        ) =
                UserWritableProduct(
                        orderOptionNo = tbViewOrderShippingInfo.orderOptNo,
                        orderNo = tbViewOrderShippingInfo.orderNo,
                        productNo = tbViewOrderShippingInfo.prodNo,
                        optionNo = tbViewOrderShippingInfo.optNo,
                        thumbnailUri = thumbnailUri,
                        productName = tbViewOrderShippingInfo.prodNm.trim(),
                        optionName = optionName,
                        paymentDate = tbViewOrderShippingInfo.orderDt,
                        isExposeReview = isExposeReview
                )
    }
}