package com.wemakeprice.review.api.user.dto

import io.swagger.annotations.ApiModelProperty

data class UserBlockRequest(
        @ApiModelProperty(notes = "차단할 유저 mId (, 로 구분)", required = true)
        var blockedUser: String = ""
)