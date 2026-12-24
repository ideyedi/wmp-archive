package com.wemakeprice.review.api.product.dto

import com.wemakeprice.review.common.dto.RateItem
import com.wemakeprice.review.config.RedisCacheConfig
import io.swagger.annotations.ApiModelProperty
import java.io.Serializable

data class SatisfactionRate(
        @ApiModelProperty(notes = "상품 만족도 평균", required = true)
        val satisfaction: Float = 0F,

        @ApiModelProperty(notes = "상품 만족도 비율", required = true)
        val rateItems: List<RateItem> = listOf()
) : Serializable, RedisCacheConfig.DefaultTypeTarget