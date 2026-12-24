package com.wemakeprice.review.dao.wmp_review.mapper

import com.wemakeprice.review.api.admin.topic.v4.feed.dto.ReviewTopicFeedDto
import com.wemakeprice.review.api.admin.topic.v4.feed.dto.ReviewTopicTeedParam
import com.wemakeprice.review.api.config.db.annotation.SlaveConnection

@SlaveConnection
interface ReviewSlaveAdminTopicFeedMapper {

    fun selectReviewTopicFeedInfoList(reviewTopicTeedParam: ReviewTopicTeedParam): List<ReviewTopicFeedDto>
}