package com.wemakeprice.review.api.product.v3.dto

import com.wemakeprice.review.common.enums.ReviewSnsSortType
import io.swagger.annotations.ApiModelProperty
import java.math.BigInteger

data class ReviewSearchFilterSns(
        @ApiModelProperty(notes = "페이지로 보여줄 경우 페이지 번호", required = true)
        val page: Long = 1,

        @ApiModelProperty(notes = "리턴 개수", required = false)
        val limit: Long = 10,

        @ApiModelProperty(notes = "정렬 타입 (베스트+최신순: BEST_PLUS_RECENTLY | 최신순: RECENTLY | 평점높은순: HIGHER_SATISFACTION | 평점낮은순: LOWER_SATISFACTION)",
                          required = false)
        val sortType: ReviewSnsSortType = ReviewSnsSortType.BEST_PLUS_RECENTLY,

        @ApiModelProperty(notes = "포토 리뷰만", required = false)
        val photoReviewOnly: Boolean = false,

        @ApiModelProperty(notes = "제외 reviewSeq 리스트", required = false)
        val bestReviewSeqs: List<BigInteger>? = null
)