package com.wemakeprice.review.api.review.v4.dto

data class TopicReviewParam(
        var topicSeq: Long,
        var lastReviewSeq: Long,
        var mId: Long,
        var limit: Long,
        var photoReviewOnly: Boolean
)
