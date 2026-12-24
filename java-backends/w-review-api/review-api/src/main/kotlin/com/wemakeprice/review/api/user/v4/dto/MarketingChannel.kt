package com.wemakeprice.review.api.user.v4.dto

import com.fasterxml.jackson.annotation.JsonInclude
import com.wemakeprice.review.common.dto.linkSpec.LinkTypeUrl
import io.swagger.annotations.ApiModelProperty

@JsonInclude(JsonInclude.Include.NON_NULL)
data class MarketingChannel (
        @ApiModelProperty(notes = "LinkTypeUrl", required = true)
        var link: LinkTypeUrl?,

        @ApiModelProperty(notes = "마케팅 채널 타입", required = true)
        var marketingChannelType: MarketingChannelTypeDetail,

        @ApiModelProperty(notes = "value", required = true)
        var value: String
)