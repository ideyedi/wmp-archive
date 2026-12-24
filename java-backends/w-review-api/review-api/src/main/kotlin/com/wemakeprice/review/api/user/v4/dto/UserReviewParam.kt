package com.wemakeprice.review.api.user.v4.dto

import com.wemakeprice.review.api.topic.v4.dto.FilterChipType

data class UserReviewParam(
        var mId: Long = 0L,
        var isMine: Boolean,
        var lastReviewSeq: Long = -1L,
        var limit: Long = 0L,
        var searchType: FilterChipType = FilterChipType.ALL,
        var searchValue: String = "",
        var photoReviewOnly: Boolean = true
)