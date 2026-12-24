package com.wemakeprice.review.dao.wmp_review.entity.custom

import java.math.BigInteger

interface ReportedReview {
    val reportSeq: BigInteger
    val reviewSeq: BigInteger
    val attachSeq: BigInteger
}
