package com.wemakeprice.review.api.user.v3.dto

import com.fasterxml.jackson.annotation.JsonProperty
import io.swagger.annotations.ApiModelProperty

data class UserProfileAccessRequest(
        @ApiModelProperty(notes = "프로필 공개 여부", required = true)
        @get:JsonProperty("isProfileAccessible")
        var isProfileAccessible: Boolean?
)