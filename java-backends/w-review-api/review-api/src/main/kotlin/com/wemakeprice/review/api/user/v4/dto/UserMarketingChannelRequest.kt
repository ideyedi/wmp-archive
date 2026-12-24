package com.wemakeprice.review.api.user.v4.dto

import io.swagger.annotations.ApiModelProperty

data class UserMarketingChannelRequest(
        @ApiModelProperty(notes = "마케팅 채널 타입", required = true)
        var marketingChannelType: MarketingChannelType,

        @ApiModelProperty(notes = "value", required = true)
        var value: String,

        @ApiModelProperty(notes = "priority", required = true)
        var priority: Long
)