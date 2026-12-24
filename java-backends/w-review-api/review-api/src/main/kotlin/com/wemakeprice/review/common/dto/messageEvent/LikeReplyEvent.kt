package com.wemakeprice.review.common.dto.messageEvent

import java.math.BigInteger

data class LikeReplyEvent(
        val replySeq: BigInteger,
        val replyMId: Long,
        val reviewSeq: BigInteger,
        val selfMId: Long
)