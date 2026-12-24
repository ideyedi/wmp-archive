package com.wemakeprice.review.api.review.v4.dto

data class CategoryReviewParam(
        var lastReviewSeq: Long,
        var gcateCd: Long,
        var mId: Long,
        var limit: Long,
        var photoReviewOnly: Boolean,
        var maxGenerationNo: Long
)
