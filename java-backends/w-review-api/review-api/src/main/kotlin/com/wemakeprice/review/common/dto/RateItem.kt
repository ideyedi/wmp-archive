package com.wemakeprice.review.common.dto

import io.swagger.annotations.ApiModelProperty
import java.io.Serializable

data class RateItem(
        @ApiModelProperty(notes = "조사 항목", required = true)
        val itemName: String,

        @ApiModelProperty(notes = "조사 항목의 비율", required = true)
        val percentage: Int
) : Serializable