package com.wemakeprice.review.api.attachfile.dto

import io.swagger.annotations.ApiModelProperty

data class Vod(
        @ApiModelProperty(notes = "동영상 url", required = true)
        var uri: String,

        @ApiModelProperty(notes = "재생 시간", required = true)
        var duration: String
) {
    constructor(uri: String, vodDuration: Int) : this(
            uri = uri,
            duration = String.format("%02d:%02d", vodDuration / 60, vodDuration % 60)
    )
}
