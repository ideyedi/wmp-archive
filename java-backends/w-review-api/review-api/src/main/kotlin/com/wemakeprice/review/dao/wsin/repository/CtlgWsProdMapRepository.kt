package com.wemakeprice.review.dao.wsin.repository

import com.wemakeprice.review.dao.wsin.entity.CtlgWsProdMap
import com.wemakeprice.review.lib.QueryUtil
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.data.jpa.repository.QueryHints
import org.springframework.stereotype.Repository
import java.math.BigInteger
import javax.persistence.QueryHint

@Repository
interface CtlgWsProdMapRepository : JpaRepository<CtlgWsProdMap, String> {
    @Query("""
        SELECT cwpm
        FROM CtlgWsProdMap cwpm
            JOIN BuycdtSet bs ON cwpm.buycdtSetSeq = bs.buycdtSetSeq
        WHERE bs.ctlgSeq = :ctlgSeq
          AND cwpm.validYn = 'Y'
    """)
    @QueryHints(value = [QueryHint(name = org.hibernate.jpa.QueryHints.HINT_COMMENT,
                                   value = "${QueryUtil.Constants.hintPrefix} CtlgWsProdMapRepository.findByCtlgSeq")])
    fun findByCtlgSeq(ctlgSeq: BigInteger): List<CtlgWsProdMap>
}