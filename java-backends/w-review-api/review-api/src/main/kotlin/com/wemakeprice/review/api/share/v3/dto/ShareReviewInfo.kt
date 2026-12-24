package com.wemakeprice.review.api.share.v3.dto

import com.fasterxml.jackson.annotation.JsonProperty
import io.swagger.annotations.ApiModelProperty
import java.math.BigInteger

class ShareReviewInfo(
        @JsonProperty(required = true)
        @ApiModelProperty(notes = "리뷰 이미지 uri", required = true)
        var ogImage: String?,

        @JsonProperty(required = true)
        @ApiModelProperty(notes = "리뷰 title", required = true)
        var ogTitle: String = "",

        @JsonProperty(required = true)
        @get:ApiModelProperty(notes = "유저 mId (base64 encoded)", required = true)
        @get:JsonProperty("mId")
        var mId: String = "",

        @JsonProperty(required = true)
        @ApiModelProperty(notes = "리뷰 seq", required = true)
        var reviewSeq: BigInteger = (-1).toBigInteger()
)