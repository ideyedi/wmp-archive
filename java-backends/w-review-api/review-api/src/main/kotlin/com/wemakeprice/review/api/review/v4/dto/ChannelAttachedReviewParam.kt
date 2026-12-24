package com.wemakeprice.review.api.review.v4.dto

import com.wemakeprice.review.lib.toDate
import java.math.BigInteger
import java.time.LocalDateTime
import java.util.*

data class ChannelAttachedReviewParam(
        var attachType: String? = null, // null: IMG or VOD
        var filterChipType: String,
        var filterChipCd: BigInteger = BigInteger.ZERO,
        var limit: Int = 20,
        var isRecommend: Boolean,
        var loginMId: Long = 0L,
        var recommendReviews: List<BigInteger> = listOf(),
        val currentDateTime: Date = LocalDateTime.now().toDate(),
        val regDateTime: Date = LocalDateTime.now().minusDays(1).toDate(),
        val isMine: Boolean = false
)