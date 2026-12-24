package com.wemakeprice.review.api.user.dto

import io.swagger.annotations.ApiModelProperty

data class UserProfileImageResponse(
        @ApiModelProperty(notes = "이미지 url", required = true)
        val uri: String,

        @ApiModelProperty(notes = "이미지 가로 사이즈(pixel)", required = true)
        val width: Long,

        @ApiModelProperty(notes = "이미지 세로 사이즈(pixel)", required = true)
        val height: Long
)