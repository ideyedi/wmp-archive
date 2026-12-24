package com.wemakeprice.review.api.product.dto

import com.fasterxml.jackson.annotation.JsonProperty
import com.fasterxml.jackson.databind.annotation.JsonSerialize
import com.wemakeprice.review.core.json.JsonEncryptLongSerializer
import io.swagger.annotations.ApiModelProperty
import java.math.BigInteger

data class PhotoReviewImageForProductDto(
        @ApiModelProperty(notes = "첨부파일 키", required = true)
        var attachSeq: BigInteger = (-1).toBigInteger(),

        @ApiModelProperty(notes = "리뷰 키", required = true)
        var reviewSeq: BigInteger = (-1).toBigInteger(),

        @ApiModelProperty(notes = "유저 이미지 uri", required = true)
        var profileImageUri: String = "",

        @ApiModelProperty(notes = "유저명(마스킹ID | 실명)", required = true)
        var userName: String = "",

        @ApiModelProperty(notes = "이미지 uri", required = true)
        var uri: String = "",

        @ApiModelProperty(notes = "이미지 넓이", required = true)
        var width: Long = -1,

        @ApiModelProperty(notes = "이미지 높이", required = true)
        var height: Long = -1,

        @ApiModelProperty(notes = "암호화 된 m_id", required = true)
        @get:JsonSerialize(using = JsonEncryptLongSerializer::class)
        @get:JsonProperty("mId")
        var mId: Long = -1,

        @ApiModelProperty(notes = "본인 리뷰 여부", required = true)
        @get:JsonProperty("isMine")
        var isMine: Boolean = false,

        @ApiModelProperty(notes = "탈퇴 여부", required = true)
        @get:JsonProperty("isWithdraw")
        var isWithdraw: Boolean = false
)