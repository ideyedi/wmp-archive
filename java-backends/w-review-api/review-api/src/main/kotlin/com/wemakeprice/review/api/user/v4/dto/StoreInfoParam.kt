package com.wemakeprice.review.api.user.v4.dto

import io.swagger.annotations.ApiModelProperty

data class StoreInfoParam (
        @ApiModelProperty(notes = "type", required = true)
        var type: String = "",

        @ApiModelProperty(notes = "key", required = true)
        var key: String = ""
)