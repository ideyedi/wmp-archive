package com.wemakeprice.review.dao.wmp_review.repository

import com.wemakeprice.review.dao.wmp_review.entity.TbOgTagMeta
import com.wemakeprice.review.lib.QueryUtil
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.QueryHints
import org.springframework.stereotype.Repository
import java.math.BigInteger
import javax.persistence.QueryHint

@Repository
interface TbOgTagMetaRepository : JpaRepository<TbOgTagMeta, BigInteger> {
    @QueryHints(value = [QueryHint(
            name = org.hibernate.jpa.QueryHints.HINT_COMMENT,
            value = "${QueryUtil.Constants.hintPrefix} TbOgTagMetaRepository.findByReviewSeq"
    )])
    fun findByReviewSeq(reviewSeq: BigInteger): TbOgTagMeta?

    @QueryHints(value = [QueryHint(
            name = org.hibernate.jpa.QueryHints.HINT_COMMENT,
            value = "${QueryUtil.Constants.hintPrefix} TbOgTagMetaRepository.findByReviewSeqIn"
    )])
    fun findByReviewSeqIn(reviewSeq: List<BigInteger>): List<TbOgTagMeta>
}