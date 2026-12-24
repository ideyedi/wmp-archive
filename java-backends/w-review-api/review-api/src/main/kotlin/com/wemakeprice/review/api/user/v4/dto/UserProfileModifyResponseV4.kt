package com.wemakeprice.review.api.user.v4.dto

import com.fasterxml.jackson.annotation.JsonInclude
import com.fasterxml.jackson.annotation.JsonUnwrapped
import com.wemakeprice.review.common.dto.DefaultResponse
import com.wemakeprice.review.common.dto.badge.BadgeSns
import io.swagger.annotations.ApiModelProperty

data class UserProfileModifyResponseV4(
        @get:JsonUnwrapped
        val response: DefaultResponse = DefaultResponse(
                isSuccess = true
        ),

        @ApiModelProperty(notes = "유저명(마스킹ID)", required = true)
        val userName: String,

        @ApiModelProperty(notes = "배지 리스트", required = true)
        @get:JsonInclude(JsonInclude.Include.NON_NULL)
        var badge: BadgeSns

) {
    constructor(user: UserV4) : this(userName = user.userName,
                                     badge = user.badge)
}