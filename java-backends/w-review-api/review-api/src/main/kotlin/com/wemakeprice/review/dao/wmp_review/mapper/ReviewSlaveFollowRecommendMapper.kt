package com.wemakeprice.review.dao.wmp_review.mapper

import com.wemakeprice.review.api.admin.follow.v4.dto.ReviewFollowRecommendDto
import com.wemakeprice.review.api.admin.follow.v4.dto.ReviewFollowRecommendParam
import com.wemakeprice.review.api.config.db.annotation.SlaveConnection

@SlaveConnection
interface ReviewSlaveFollowRecommendMapper {
    fun selectReviewFollowRecommendInfoList(reviewFollowRecommendParam: ReviewFollowRecommendParam): List<ReviewFollowRecommendDto>
}