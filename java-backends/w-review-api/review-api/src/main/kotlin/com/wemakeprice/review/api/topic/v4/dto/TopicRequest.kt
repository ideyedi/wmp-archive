package com.wemakeprice.review.api.topic.v4.dto

import io.swagger.annotations.ApiModelProperty
import java.math.BigInteger

data class TopicRequest(
        @ApiModelProperty(notes = "토픽 번호", required = true)
        val chipCd: BigInteger,

        @ApiModelProperty(notes = "토픽 종류", required = true)
        val chipType: FilterChipType
)
