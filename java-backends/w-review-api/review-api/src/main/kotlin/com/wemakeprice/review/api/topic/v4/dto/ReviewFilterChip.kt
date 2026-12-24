package com.wemakeprice.review.api.topic.v4.dto

import java.math.BigInteger

data class ReviewFilterChip(
        val reviewSeq: BigInteger = BigInteger.ZERO,
        val chipType: FilterChipType = FilterChipType.ALL,
        val chipCd: Long = 0L,
        val chipNm: String = ""
)