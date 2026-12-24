package com.wemakeprice.review.common.dto.esEvent

import java.math.BigInteger

data class EsUpdateEvent(
        val reviewSeq: BigInteger,
        val updateMap: Map<String, Any>
)
