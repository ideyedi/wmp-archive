package com.wemakeprice.review.api.review.dto

import com.wemakeprice.review.dao.wmp_review.entity.TbReviewAttachFile
import io.swagger.annotations.ApiModelProperty
import java.math.BigInteger

data class ReviewImageResponse(
        @ApiModelProperty(notes = "이미지 등록 키", required = true)
        var attachSeq: BigInteger = (-1).toBigInteger(),

        @ApiModelProperty(notes = "이미지 url", required = true)
        var uri: String = "",

        @ApiModelProperty(notes = "이미지 가로 사이즈(pixel)", required = true)
        var width: Long = -1,

        @ApiModelProperty(notes = "이미지 세로 사이즈(pixel)", required = true)
        var height: Long = -1
) {
    companion object {
        fun makeImageFromAttachfile(tbReviewAttachFile: TbReviewAttachFile) =
                ReviewImageResponse(
                        attachSeq = tbReviewAttachFile.attachSeq!!,
                        uri = tbReviewAttachFile.attachUrl,
                        width = tbReviewAttachFile.attachWidth,
                        height = tbReviewAttachFile.attachHeight
                )
    }
}