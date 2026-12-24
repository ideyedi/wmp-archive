package com.wemakeprice.review.api.user.v4.dto

import java.math.BigInteger

data class UserProfileParam(
        val isApp: Boolean,
        val targetMId: Long,
        val selfMId: Long?,
        val lastReviewSeq: Long,
        val orderOptNos: List<BigInteger>,
        val limit: Long
)
