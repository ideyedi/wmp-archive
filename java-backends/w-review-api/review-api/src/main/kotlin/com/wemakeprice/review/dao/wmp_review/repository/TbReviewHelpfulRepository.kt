package com.wemakeprice.review.dao.wmp_review.repository

import com.wemakeprice.review.dao.wmp_review.entity.TbReviewHelpful
import com.wemakeprice.review.lib.QueryUtil.Constants.hintPrefix
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.QueryHints
import org.springframework.stereotype.Repository
import java.math.BigInteger
import javax.persistence.QueryHint

@Repository
interface TbReviewHelpfulRepository : JpaRepository<TbReviewHelpful, TbReviewHelpful.Companion.CompositeId> {
    @QueryHints(value = [QueryHint(name = org.hibernate.jpa.QueryHints.HINT_COMMENT,
                                   value = "$hintPrefix TbReviewHelpfulRepository.findByMIdAndReviewSeq")])
    fun findByMIdAndReviewSeq(mId: Long, reviewSeq: BigInteger): TbReviewHelpful?

    @QueryHints(value = [QueryHint(name = org.hibernate.jpa.QueryHints.HINT_COMMENT,
                                   value = "$hintPrefix TbReviewHelpfulRepository.findByMIdAndReviewSeqIn")])
    fun findByMIdAndReviewSeqIn(mId: Long, reviewSeq: List<BigInteger>): List<TbReviewHelpful>
}