package com.wemakeprice.review.dao.wmp_review.mapper

import com.wemakeprice.review.api.admin.topic.v4.channel.dto.ReviewChannelTopicDto
import com.wemakeprice.review.api.admin.topic.v4.channel.dto.ReviewChannelTopicParam
import com.wemakeprice.review.api.config.db.annotation.SlaveConnection

@SlaveConnection
interface ReviewSlaveAdminTopicMapper {

    fun selectReviewChannelTopicList(reviewChannelTopicParam: ReviewChannelTopicParam): List<ReviewChannelTopicDto>

    fun selectReviewChannelTopicNameList(): List<String>
}