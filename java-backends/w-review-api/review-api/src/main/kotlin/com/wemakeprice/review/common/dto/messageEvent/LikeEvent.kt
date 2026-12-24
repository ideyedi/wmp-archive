package com.wemakeprice.review.common.dto.messageEvent

import java.math.BigInteger

data class LikeEvent(
        val reviewSeq: BigInteger,
        val selfMId: Long
)