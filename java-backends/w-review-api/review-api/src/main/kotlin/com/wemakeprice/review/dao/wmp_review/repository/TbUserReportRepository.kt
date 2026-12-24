package com.wemakeprice.review.dao.wmp_review.repository

import com.wemakeprice.review.dao.wmp_review.entity.TbUserReport
import com.wemakeprice.review.lib.QueryUtil
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.QueryHints
import org.springframework.stereotype.Repository
import java.math.BigInteger
import javax.persistence.QueryHint

@Repository
interface TbUserReportRepository : JpaRepository<TbUserReport, BigInteger> {
    @QueryHints(value = [QueryHint(name = org.hibernate.jpa.QueryHints.HINT_COMMENT,
                                   value = "${QueryUtil.Constants.hintPrefix} TbReviewReportRepository.findByReportMIdAndReportedMId")])
    fun findByReportMIdAndReportedMId(reportMId: Long, reportedMId: Long): TbUserReport?

    @QueryHints(value = [QueryHint(name = org.hibernate.jpa.QueryHints.HINT_COMMENT,
                                   value = "${QueryUtil.Constants.hintPrefix} TbUserReportRepository.findByReportedMIdAndReportMIdAndDelYn")])
    fun findByReportedMIdAndReportMIdAndDelYn(reportedMId: Long, reportMId: Long, useYn: String): TbUserReport?

    @QueryHints(value = [QueryHint(name = org.hibernate.jpa.QueryHints.HINT_COMMENT,
                                   value = "${QueryUtil.Constants.hintPrefix} TbUserReportRepository.findByReportedMIdInAndReportMIdAndDelYn")])
    fun findByReportedMIdInAndReportMIdAndDelYn(reportedMId: List<Long>, reportMId: Long, useYn: String
    ): List<TbUserReport>
}