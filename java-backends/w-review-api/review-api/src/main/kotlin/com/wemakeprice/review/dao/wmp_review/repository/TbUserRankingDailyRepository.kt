package com.wemakeprice.review.dao.wmp_review.repository

import com.wemakeprice.review.dao.wmp_review.entity.TbUserRankingDaily
import com.wemakeprice.review.lib.QueryUtil.Constants.hintPrefix
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.data.jpa.repository.QueryHints
import org.springframework.stereotype.Repository
import java.math.BigInteger
import java.time.LocalDate
import java.util.*
import javax.persistence.QueryHint

@Repository
interface TbUserRankingDailyRepository : JpaRepository<TbUserRankingDaily, Long> {
    @QueryHints(value = [QueryHint(name = org.hibernate.jpa.QueryHints.HINT_COMMENT,
                                   value = "$hintPrefix TbUserRankingDailyRepository.findTopByOrderByRankingDateDesc")])
    fun findTopByOrderByRankingDateDesc(): TbUserRankingDaily?

    @Query("""
        SELECT
            1
        FROM 
            BATCH_STEP_EXECUTION 
        WHERE 
            step_name = 'stepUserRankingDaily'
            AND end_time > :at
            AND status = 'COMPLETED'
        ORDER BY 
            step_execution_id DESC
        LIMIT 1
    """, nativeQuery = true)
    @QueryHints(value = [QueryHint(name = org.hibernate.jpa.QueryHints.HINT_COMMENT,
                                   value = "$hintPrefix TbUserRankingDailyRepository.checkIfStepUserRankingDailyBatchCompleted")])
    fun checkIfStepUserRankingDailyBatchCompleted(at: LocalDate): BigInteger?

    @QueryHints(value = [QueryHint(name = org.hibernate.jpa.QueryHints.HINT_COMMENT,
                                   value = "$hintPrefix TbUserRankingDailyRepository.findByMIdAndRankingDate")])
    fun findByMIdAndRankingDate(mId: Long, rankingDate: Date): TbUserRankingDaily?

    @QueryHints(value = [QueryHint(name = org.hibernate.jpa.QueryHints.HINT_COMMENT,
                                   value = "$hintPrefix TbUserRankingDailyRepository.findByMIdInAndRankingDate")])
    fun findByMIdInAndRankingDate(mId: List<Long>, rankingDate: Date): List<TbUserRankingDaily>
}