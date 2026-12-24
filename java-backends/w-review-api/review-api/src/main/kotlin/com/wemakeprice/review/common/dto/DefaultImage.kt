package com.wemakeprice.review.common.dto

import io.swagger.annotations.ApiModelProperty

data class DefaultImage(
        @ApiModelProperty(notes = "이미지 url", required = true)
        var uri: String = "",

        @ApiModelProperty(notes = "이미지 가로 사이즈(pixel)", required = true)
        var width: Long = -1,

        @ApiModelProperty(notes = "이미지 세로 사이즈(pixel)", required = true)
        var height: Long = -1
)