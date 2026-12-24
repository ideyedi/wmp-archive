package com.wemakeprice.review.api.catalog.v4.dto

import com.fasterxml.jackson.annotation.JsonProperty
import com.wemakeprice.review.common.enums.ReviewSnsSortType
import io.swagger.annotations.ApiModelProperty
import java.math.BigInteger

data class CatalogSearchFilter(
        @ApiModelProperty(notes = "리턴 개수", required = false)
        val limit: Long = 10,

        @ApiModelProperty(notes = "정렬 타입 (베스트+최신순: BEST_PLUS_RECENTLY | 최신순: RECENTLY | 평점높은순: HIGHER_SATISFACTION | 평점낮은순: LOWER_SATISFACTION)",
                          required = false)
        val sortType: ReviewSnsSortType = ReviewSnsSortType.BEST_PLUS_RECENTLY,

        @ApiModelProperty(notes = "포토 리뷰만", required = false)
        val photoReviewOnly: Boolean = false,

        @ApiModelProperty(notes = "제외 reviewSeq 리스트", required = false)
        val bestReviewSeqs: List<BigInteger>? = null,

        @ApiModelProperty(notes = "WMP 리뷰Seq", required = false)
        val lastReviewSeqWMP: BigInteger? = null,

        @ApiModelProperty(notes = "EP 리뷰Seq", required = false)
        val lastReviewSeqEP: String? = null,

        @ApiModelProperty(notes = "최신순 시 reviewDateOri, 평점순 시 satisfaction", required = false)
        val lastCommonInfo: Long? = null,

        @ApiModelProperty(notes = "EP 리뷰포함 여부", required = false)
        @get:JsonProperty("isIncludeEp")
        val isIncludeEp: Boolean = true
)
