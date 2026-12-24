package com.wemakeprice.review.api.user.v3.dto

import com.fasterxml.jackson.annotation.JsonProperty
import io.swagger.annotations.ApiModelProperty

data class UserSnsRequest(
        @ApiModelProperty(notes = "이미지파일 uri", required = false)
        var profileImageUri: String? = null,

        @ApiModelProperty(notes = "닉네임", required = false)
        @get:JsonProperty("nickname")
        var nickname: String? = null
)