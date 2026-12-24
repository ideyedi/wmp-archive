package com.wemakeprice.review.api.review.v4.dto

import com.wemakeprice.review.api.review.v4.ReplyService.Companion.LIMIT_PAGE
import java.math.BigInteger

data class ReplyParam(
        var reviewSeq: BigInteger = 0.toBigInteger(),

        var mId: Long = 0.toLong(),

        var lastReplySeq: BigInteger? = BigInteger.valueOf(0),

        var lastReReplySeq: BigInteger? = BigInteger.ZERO,

        var limit: Int? = LIMIT_PAGE
)
