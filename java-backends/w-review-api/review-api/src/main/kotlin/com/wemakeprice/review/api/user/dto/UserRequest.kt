package com.wemakeprice.review.api.user.dto

import com.fasterxml.jackson.annotation.JsonProperty
import io.swagger.annotations.ApiModelProperty

data class UserRequest(
        @ApiModelProperty(notes = "이미지파일 uri", required = false)
        var profileImageUri: String? = null,

        @ApiModelProperty(notes = "실명 노출 여부", required = false)
        @get:JsonProperty("isExposeName")
        var isExposeName: Boolean? = null,

        @ApiModelProperty(notes = "닉네임", required = false)
        var nickname: String? = null
)