package com.wemakeprice.review.dao.wmp_review.repository

import com.wemakeprice.review.dao.wmp_review.entity.TbReviewBlindRequest
import com.wemakeprice.review.lib.QueryUtil.Constants.hintPrefix
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.QueryHints
import org.springframework.stereotype.Repository
import java.math.BigInteger
import javax.persistence.QueryHint

@Repository
interface TbReviewBlindRequestRepository : JpaRepository<TbReviewBlindRequest, BigInteger> {
    @QueryHints(value = [QueryHint(
            name = org.hibernate.jpa.QueryHints.HINT_COMMENT,
            value = "$hintPrefix TbReviewBlindRequestRepository.findByBlindSeq"
    )])
    fun findByBlindSeq(blindSeq: BigInteger): TbReviewBlindRequest?

    @QueryHints(value = [QueryHint(
            name = org.hibernate.jpa.QueryHints.HINT_COMMENT,
            value = "$hintPrefix TbReviewBlindRequestRepository.findByReviewSeq"
    )])
    fun findByReviewSeq(reviewSeq: BigInteger): TbReviewBlindRequest?
}