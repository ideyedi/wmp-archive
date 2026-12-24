package com.wemakeprice.review.api.user.v4.dto

import io.swagger.annotations.ApiModelProperty
import java.math.BigInteger

data class UserRecommendStoreRequest(
        @ApiModelProperty(notes = "type", required = true)
        val type: StoreType = StoreType.BRAND,

        @ApiModelProperty(notes = "key", required = true)
        val key: String = "",

        @ApiModelProperty(notes = "partnerId", required = false, hidden = true)
        var partnerId: String? = null,

        @ApiModelProperty(notes = "brandStoreSeq", required = false, hidden = true)
        var brandStoreSeq: BigInteger? = null,

        @ApiModelProperty(notes = "priority", required = true)
        var priority: Long
)