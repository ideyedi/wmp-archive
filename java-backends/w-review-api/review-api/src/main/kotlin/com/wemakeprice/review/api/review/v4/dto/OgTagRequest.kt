package com.wemakeprice.review.api.review.v4.dto

import io.swagger.annotations.ApiModelProperty

data class OgTagRequest(
        @ApiModelProperty(notes = "OgTag Url", required = true)
        val url: String
)
