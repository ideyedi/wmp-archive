package com.wemakeprice.review.api.user.v4.dto

import com.fasterxml.jackson.annotation.JsonInclude
import io.swagger.annotations.ApiModelProperty

data class MarketingChannelTypeDetail(
        @ApiModelProperty(notes = "code", required = true)
        var code: String = "",

        @ApiModelProperty(notes = "text", required = true)
        var text: String = "",

        @get:JsonInclude(JsonInclude.Include.NON_NULL)
        @ApiModelProperty(notes = "imgUrl", required = false)
        var imgUrl: String? = null
)