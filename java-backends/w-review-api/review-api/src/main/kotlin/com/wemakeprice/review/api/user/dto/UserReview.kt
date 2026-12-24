package com.wemakeprice.review.api.user.dto

import com.fasterxml.jackson.annotation.JsonProperty
import com.wemakeprice.review.api.review.dto.SortedReviewImage
import com.wemakeprice.review.dao.wmp_review.entity.custom.Review20
import com.wemakeprice.review.enums.YnFlag
import io.swagger.annotations.ApiModelProperty
import java.math.BigInteger
import java.util.*

data class UserReview(
        @JsonProperty(required = true)
        @ApiModelProperty(notes = "리뷰 키", required = true)
        var reviewSeq: BigInteger = (-1).toBigInteger(),

        @JsonProperty(required = true)
        @ApiModelProperty(notes = "상품번호", required = true)
        var productNo: BigInteger = (-1).toBigInteger(),

        @JsonProperty(required = true)
        @ApiModelProperty(notes = "상품명", required = true)
        var productName: String = "",

        @JsonProperty(required = true)
        @ApiModelProperty(notes = "섬네일 이미지 uri", required = true)
        var thumbnailUri: String = "",

        @JsonProperty(required = true)
        @ApiModelProperty(notes = "상품 만족도", required = true)
        var satisfaction: Int = -1,

        @JsonProperty(required = true)
        @ApiModelProperty(notes = "리뷰 내용", required = true)
        var content: String = "",

        @JsonProperty(required = true)
        @ApiModelProperty(notes = "리뷰 작성일", required = true)
        var reviewDate: Date = Date(),

        @JsonProperty(required = true)
        @ApiModelProperty(notes = "리뷰 이미지", required = true)
        var reviewImages: List<SortedReviewImage> = listOf(),

        @get:JsonProperty("isBlind", required = true)
        @ApiModelProperty(notes = "블라인드 여부", required = true)
        var isBlind: Boolean = false
) {
    constructor(review: Review20, thumbnailUri: String, reviewImages: List<SortedReviewImage>) : this(
            reviewSeq = review.reviewSeq,
            productNo = review.productNo,
            productName = review.productName,
            thumbnailUri = thumbnailUri,
            satisfaction = review.satisfaction,
            content = review.getContent(),
            reviewDate = review.reviewDate,
            reviewImages = reviewImages,
            isBlind = YnFlag.isY(review.blindYn)
    )
}