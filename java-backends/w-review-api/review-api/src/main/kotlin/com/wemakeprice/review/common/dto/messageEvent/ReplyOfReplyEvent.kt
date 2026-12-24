package com.wemakeprice.review.common.dto.messageEvent

import java.math.BigInteger

data class ReplyOfReplyEvent(
        val reviewSeq: BigInteger,
        val replyParentMId: Long,
        val replySeq: BigInteger,
        val selfMId: Long
)
