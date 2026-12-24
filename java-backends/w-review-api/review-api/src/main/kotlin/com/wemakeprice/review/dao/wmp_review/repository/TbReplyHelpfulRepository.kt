package com.wemakeprice.review.dao.wmp_review.repository

import com.wemakeprice.review.dao.wmp_review.entity.TbReplyHelpful
import com.wemakeprice.review.lib.QueryUtil
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.QueryHints
import org.springframework.stereotype.Repository
import java.math.BigInteger
import javax.persistence.QueryHint

@Repository
interface TbReplyHelpfulRepository : JpaRepository<TbReplyHelpful, TbReplyHelpful.Companion.CompositeId> {
    @QueryHints(value = [
        QueryHint(name = org.hibernate.jpa.QueryHints.HINT_COMMENT,
                  value = "${QueryUtil.Constants.hintPrefix} TbReplyHelpfulRepository.findByReplySeqAndMId")
    ])
    fun findByReplySeqAndMId(replySeq: BigInteger, mId: Long): TbReplyHelpful?

    @QueryHints(value = [
        QueryHint(name = org.hibernate.jpa.QueryHints.HINT_COMMENT,
                  value = "${QueryUtil.Constants.hintPrefix} TbReplyHelpfulRepository.countByReplySeqAndHelpfulYn")
    ])
    fun countByReplySeqAndHelpfulYn(replySeq: BigInteger, helpfulYn: String?): Int
}