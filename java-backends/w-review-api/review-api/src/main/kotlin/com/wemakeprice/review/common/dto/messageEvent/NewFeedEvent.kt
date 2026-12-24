package com.wemakeprice.review.common.dto.messageEvent

import java.math.BigInteger

data class NewFeedEvent(
        val reviewSeq: BigInteger,
        val prodNm: String,
        val selfMId: Long
)
