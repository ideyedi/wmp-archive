package com.wemakeprice.review.dao.wmp_review.repository

import com.wemakeprice.review.dao.wmp_review.entity.TbReplyReport
import com.wemakeprice.review.lib.QueryUtil
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.QueryHints
import org.springframework.stereotype.Repository
import java.math.BigInteger
import javax.persistence.QueryHint

@Repository
interface TbReplyReportRepository : JpaRepository<TbReplyReport, BigInteger> {

    @QueryHints(value = [QueryHint(name = org.hibernate.jpa.QueryHints.HINT_COMMENT,
                                   value = "${QueryUtil.Constants.hintPrefix} TbReplyReportRepository.findByReplySeqAndReportMId")])
    fun findByReplySeqAndReportMId(replySeq: BigInteger, reportMId: Long): TbReplyReport?

    @QueryHints(value = [QueryHint(name = org.hibernate.jpa.QueryHints.HINT_COMMENT,
                                   value = "${QueryUtil.Constants.hintPrefix} TbReplyReportRepository.findByReplySeqAndDelYn")])
    fun findByReplySeqAndDelYn(replySeq: BigInteger, delYn: String): List<TbReplyReport>
}