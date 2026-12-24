package com.wemakeprice.review.api.user.v3.dto

import io.swagger.annotations.ApiModelProperty

data class WritableReviewInfo(
    @ApiModelProperty(notes = "타임스탬프", required = true)
    var timestamp: Long
)