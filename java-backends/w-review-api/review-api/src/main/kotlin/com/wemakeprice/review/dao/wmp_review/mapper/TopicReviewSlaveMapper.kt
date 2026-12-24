package com.wemakeprice.review.dao.wmp_review.mapper

import com.wemakeprice.review.api.config.db.annotation.SlaveConnection
import com.wemakeprice.review.api.topic.v4.dto.ReviewFilterChip
import java.math.BigInteger

@SlaveConnection
interface TopicReviewSlaveMapper {
    fun selectReviewTopicList(reviewSeqs: List<BigInteger>): List<ReviewFilterChip>
}