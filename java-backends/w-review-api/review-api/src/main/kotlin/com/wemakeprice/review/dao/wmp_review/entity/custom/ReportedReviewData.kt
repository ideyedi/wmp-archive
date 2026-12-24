package com.wemakeprice.review.dao.wmp_review.entity.custom

import java.io.Serializable
import java.math.BigInteger
import javax.persistence.Entity
import javax.persistence.Id

@Entity
data class ReportedReviewData(
        @Id
        var reviewSeq: BigInteger = 0.toBigInteger(),
        @Id
        var attachSeq: BigInteger = 0.toBigInteger()
) : Serializable
