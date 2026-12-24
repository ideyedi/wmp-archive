package com.wemakeprice.review.common.dto.messageEvent

data class FollowEvent(
        val followingMId: Long,
        val selfMId: Long
)
