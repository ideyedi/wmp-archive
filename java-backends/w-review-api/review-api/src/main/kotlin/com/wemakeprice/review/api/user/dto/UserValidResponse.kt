package com.wemakeprice.review.api.user.dto

import com.fasterxml.jackson.annotation.JsonUnwrapped
import com.wemakeprice.review.common.dto.DefaultResponse
import io.swagger.annotations.ApiModelProperty

data class UserValidResponse(
        @get:JsonUnwrapped
        val response: DefaultResponse = DefaultResponse(
                isSuccess = true
        ),

        @ApiModelProperty(notes = "성공 메세지", required = true)
        val message: String = "사용 가능한 닉네임입니다."
)