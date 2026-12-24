package com.wemakeprice.review.api.review.dto

import com.wemakeprice.review.api.attachfile.dto.Vod
import io.swagger.annotations.ApiModelProperty
import java.math.BigInteger

data class ReviewAttachFileResponse(
    @ApiModelProperty(notes = "첨부파일 등록 키", required = true)
    var attachSeq: BigInteger = (-1).toBigInteger(),

    @ApiModelProperty(notes = "첨부파일 이미지 url", required = true)
    var uri: String = "",

    @ApiModelProperty(notes = "첨부파일 이미지 가로 사이즈(pixel)", required = true)
    var width: Long = -1,

    @ApiModelProperty(notes = "첨부파일 이미지 세로 사이즈(pixel)", required = true)
    var height: Long = -1,

    @ApiModelProperty(notes = "첨부파일 종류 (IMG:이미지, VOD:동영상)", required = true)
    var attachType: String,

    @ApiModelProperty(notes = "첨부파일 동영상 정보", required = true)
    var vod: Vod
)