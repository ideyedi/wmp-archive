package com.wemakeprice.review.api.review.v4.dto

data class ChannelReviewParam(
        var lastReviewSeq: Long,
        var mId: Long,
        var limit: Long,
        var filterChipType: String,
        var photoReviewOnly: Boolean,
        var maxGenerationNo: Long
)