package com.wemakeprice.review.common.dto.messageEvent

import java.math.BigInteger

data class ReplyEvent(
        val reviewSeq: BigInteger,
        val reviewMId: Long,
        val prodNm: String,
        val selfMId: Long
)
