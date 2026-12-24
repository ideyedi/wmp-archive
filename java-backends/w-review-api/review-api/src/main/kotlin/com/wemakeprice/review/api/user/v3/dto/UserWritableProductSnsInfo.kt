package com.wemakeprice.review.api.user.v3.dto

import com.fasterxml.jackson.annotation.JsonInclude
import com.wemakeprice.review.api.user.dto.UserWritableProductList
import io.swagger.annotations.ApiModelProperty

data class UserWritableProductSnsInfo (
    @get:JsonInclude(JsonInclude.Include.NON_NULL)
    @ApiModelProperty(notes = "작성가능 후기", required = false)
    var writableReviews: UserWritableProductList? = null,

    @ApiModelProperty(notes = "타임스탬프", required = true)
    var timestamp: Long
)