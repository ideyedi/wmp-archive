package com.wemakeprice.review.dao.wmp_review.repository

import com.wemakeprice.review.dao.wmp_review.entity.TbRecommendReview
import com.wemakeprice.review.lib.QueryUtil
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.QueryHints
import org.springframework.stereotype.Repository
import java.math.BigInteger
import javax.persistence.QueryHint

@Repository
interface TbRecommendReviewRepository : JpaRepository<TbRecommendReview, BigInteger> {

    @QueryHints(value = [
        QueryHint(name = org.hibernate.jpa.QueryHints.HINT_COMMENT,
                  value = "${QueryUtil.Constants.hintPrefix} TbRecommendReviewRepository.findByRecommendSeq")
    ])
    fun findByRecommendSeq(recommendSeq: BigInteger): TbRecommendReview?

    @QueryHints(value = [
        QueryHint(name = org.hibernate.jpa.QueryHints.HINT_COMMENT,
                  value = "${QueryUtil.Constants.hintPrefix} TbRecommendReviewRepository.findByReviewSeq")
    ])
    fun findByReviewSeq(reviewSeq: BigInteger): TbRecommendReview?
}
