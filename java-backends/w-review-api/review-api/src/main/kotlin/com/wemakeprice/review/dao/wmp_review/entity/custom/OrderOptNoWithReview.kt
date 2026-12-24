package com.wemakeprice.review.dao.wmp_review.entity.custom

import java.math.BigInteger
import javax.persistence.Entity
import javax.persistence.Id

@Entity
data class OrderOptNoWithReview(
        @Id
        var orderOptNo: BigInteger = (-1).toBigInteger(),
        var reviewSeq: BigInteger? = null,
        var delYn: String? = null,
        var exposureYn: String? = null
)