package com.wemakeprice.review.api.user.v3.dto

import com.fasterxml.jackson.annotation.JsonInclude
import com.fasterxml.jackson.annotation.JsonUnwrapped
import com.wemakeprice.review.common.dto.DefaultResponse
import com.wemakeprice.review.common.dto.badge.BadgeSns
import io.swagger.annotations.ApiModelProperty

data class UserProfileSnsModifyResponse(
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
    constructor(userSns: UserSns) : this(userName = userSns.userName,
                                         badge = userSns.badge)
}