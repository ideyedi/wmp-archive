package com.wemakeprice.review.api.user.dto

import com.fasterxml.jackson.annotation.JsonInclude
import com.fasterxml.jackson.annotation.JsonUnwrapped
import com.wemakeprice.review.common.dto.DefaultResponse
import com.wemakeprice.review.common.dto.badge.Badge
import io.swagger.annotations.ApiModelProperty

data class UserProfileModifyResponse(
        @get:JsonUnwrapped
        val response: DefaultResponse = DefaultResponse(
                isSuccess = true
        ),

        @ApiModelProperty(notes = "유저명(마스킹ID | 실명)", required = true)
        val userName: String,

        @ApiModelProperty(notes = "유저 닉네임", required = true)
        val nickname: String,

        @ApiModelProperty(notes = "배지 리스트", required = true)
        @get:JsonInclude(JsonInclude.Include.NON_NULL)
        var badge: Badge
) {
    constructor(user: User) : this(userName = user.userName,
                                   nickname = user.nickname,
                                   badge = user.badge)
}