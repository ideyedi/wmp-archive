package com.wemakeprice.review.api.share.v3.dto

import com.fasterxml.jackson.annotation.JsonProperty
import io.swagger.annotations.ApiModelProperty

class ShareProfileInfo(
        @JsonProperty(required = true)
        @ApiModelProperty(notes = "유저 프로필 이미지 uri", required = true)
        var ogImage: String = "",

        @JsonProperty(required = true)
        @ApiModelProperty(notes = "유저 프로필 title", required = true)
        var ogTitle: String = "",

        @JsonProperty(required = true)
        @get:ApiModelProperty(notes = "유저 mId (base64 encoded)", required = true)
        @get:JsonProperty("mId")
        var mId: String = ""
) {
    fun changeOgImageToDefaultWhenEmpty() {
        ogImage = if ("" == ogImage) {
            "https://internal.example.com/images/resources_v2/mobile/app/review/ic_reviewer.png"
        } else {
            ogImage
        }
    }
}