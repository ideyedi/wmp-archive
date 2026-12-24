package com.wemakeprice.review.api.user.v4.dto

import java.math.BigInteger
import java.util.*

data class UserFollowParam(
        var targetMId: Long = 0L,
        var selfMId: Long = 0L,
        var rankingDate: Date? = null,
        var lastFollowerSortKey: BigInteger? = null,
        var limit: Long = 0L
)