package com.wemakeprice.review.api.review.dto

import com.wemakeprice.review.api.review.v3.dto.SortedReviewImageSns
import com.wemakeprice.review.dao.wmp_review.entity.custom.ReviewSns
import io.swagger.annotations.ApiModelProperty
import java.math.BigInteger

/**
 * FIXME. 클래스명 명명 요망. 현재 mybatis 충돌로 인해 이상한 이름을 지었음
 */
data class ReviewModifyReviewSns(
        @ApiModelProperty(notes = "리뷰 키", required = true)
        var reviewSeq: BigInteger,

        @ApiModelProperty(notes = "상품 만족도", required = true)
        var satisfaction: Int,

        @ApiModelProperty(notes = "리뷰 내용", required = true)
        var reviewContent: String,

        @ApiModelProperty(notes = "리뷰에 포함된 이미지 uri들", required = true)
        var reviewImages: List<SortedReviewImageSns>
) {
    constructor(review: ReviewSns,
                reviewImages: List<SortedReviewImageSns>
    ) : this(
            reviewSeq = review.reviewSeq,
            satisfaction = review.satisfaction,
            reviewContent = review.getContent(),
            reviewImages = reviewImages
    )
}