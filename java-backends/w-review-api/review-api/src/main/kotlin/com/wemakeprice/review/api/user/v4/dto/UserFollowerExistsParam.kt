package com.wemakeprice.review.api.user.v4.dto

import java.math.BigInteger

data class UserFollowerExistsParam(
        var targetMId: Long = 0L,
        var lastFollowerSortKey: BigInteger? = null
)
