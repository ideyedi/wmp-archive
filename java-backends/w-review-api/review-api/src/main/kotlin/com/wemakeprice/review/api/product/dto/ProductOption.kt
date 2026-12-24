package com.wemakeprice.review.api.product.dto

import com.wemakeprice.review.common.constants.EmptyProduct
import com.wemakeprice.review.dao.wmp_review.entity.TbViewOrderShippingInfo
import com.wemakeprice.review.lib.optTitle
import io.swagger.annotations.ApiModelProperty
import java.math.BigInteger

data class ProductOption(
        @ApiModelProperty(notes = "상품번호", required = true)
        val productNo: BigInteger,

        @ApiModelProperty(notes = "상품명", required = true)
        val productName: String,

        @ApiModelProperty(notes = "옵션명", required = true)
        val optionName: String,

        @ApiModelProperty(notes = "섬네일 이미지 주소", required = true)
        val thumbnailUri: String
) {
    /**
     * 상품이미지는 19금 등의 실시간 데이터에 의해서 변경될 수 있으므로, CDC에서 Capture 한 당시의 데이터를 사용하지 않고
     * 상품API 를 호출해서 받은 결과 값을 이용한다.
     */
    constructor(tbViewOrderShippingInfo: TbViewOrderShippingInfo, thumbnailUri: String) : this(
            productNo = tbViewOrderShippingInfo.prodNo,
            productName = tbViewOrderShippingInfo.prodNm.trim(),
            optionName = tbViewOrderShippingInfo.optTitle(false),
            thumbnailUri = thumbnailUri
    )

    companion object {
        fun fromEmptyProduct()= ProductOption (
            productNo = BigInteger.ZERO,
            productName = EmptyProduct.PRODUCT_NAME,
            optionName = EmptyProduct.OPTION_NAME,
            thumbnailUri = EmptyProduct.THUMBNAIL_URI
        )
    }
}