package com.wemakeprice.review.api.admin.topic.v4.feed.dto

import java.math.BigInteger

data class ReviewTopicFeedUploadDto(
        var gCateCd: Long,
        var reviewSeq: BigInteger
)
