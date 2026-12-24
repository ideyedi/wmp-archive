package com.wemakeprice.review.api.review.v4.dto

import com.fasterxml.jackson.annotation.JsonInclude
import com.wemakeprice.review.api.review.v3.dto.SortedReviewImageSns
import com.wemakeprice.review.common.dto.OgTagInfo
import io.swagger.annotations.ApiModelProperty
import java.math.BigInteger

data class ReviewModifyResponseV4(
        @ApiModelProperty(notes = "리뷰 키", required = true)
        var reviewSeq: BigInteger,

        @ApiModelProperty(notes = "상품 만족도", required = true)
        var satisfaction: Int,

        @ApiModelProperty(notes = "리뷰 내용", required = true)
        var reviewContent: String,

        @ApiModelProperty(notes = "리뷰에 포함된 이미지 uri들", required = true)
        var reviewImages: List<SortedReviewImageSns>,

        @ApiModelProperty(notes = "OG TAG 메타 정보", required = false)
        @get:JsonInclude(JsonInclude.Include.NON_NULL)
        var ogTagMetaInfo: OgTagInfo? = null
)