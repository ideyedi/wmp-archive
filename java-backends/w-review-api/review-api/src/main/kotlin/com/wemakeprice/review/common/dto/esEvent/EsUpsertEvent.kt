package com.wemakeprice.review.common.dto.esEvent

import java.math.BigInteger

data class EsUpsertEvent(
        val reviewSeq: BigInteger
)
