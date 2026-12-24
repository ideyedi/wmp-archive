package com.wemakeprice.review.dao.wmp_review.repository

import com.wemakeprice.review.dao.wmp_review.entity.TbReviewStatWeekly
import com.wemakeprice.review.lib.QueryUtil
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.data.jpa.repository.QueryHints
import org.springframework.stereotype.Repository
import java.util.*
import javax.persistence.QueryHint

@Repository
interface TbReviewStatWeeklyRepository : JpaRepository<TbReviewStatWeekly, TbReviewStatWeekly.Companion.CompositeId> {
    @Query("""
        SELECT
            agg_start_date,
            agg_end_date,
            review_target_count, 
            total_review_count, 
            attached_review_count, 
            total_attach_count, 
            char200_review_count, 
            char200_photo1_review_count, 
            char200_photo2_review_count, 
            ROUND(avg_score,2) AS avg_score, 
            ROUND(avg_attach_count,2) AS avg_attach_count, 
            ROUND(avg_content_length,2) AS avg_content_length, 
            helpful_count, 
            unhelpful_count, 
            helpful_review_count, 
            unhelpful_review_count, 
            more_helpful_review_count,
            helpful_yn_click_user_count, 
            expose_name_rate, 
            nickname_rate, 
            ROUND(avg_review_lead_date,2) AS avg_review_lead_date,
            reg_dt,
            chg_dt,
            total_attach_vod_count,
            ROUND(avg_attach_vod_count,2) AS avg_attach_vod_count,
            vod_attached_review_count
        FROM tb_review_stat_weekly
        WHERE :mondayOfStartDate <= agg_start_date AND agg_start_date <= :mondayOfEndDate 
    """, nativeQuery = true)
    @QueryHints(value = [QueryHint(name = org.hibernate.jpa.QueryHints.HINT_COMMENT,
                                   value = "${QueryUtil.Constants.hintPrefix} TbReviewStatWeeklyRepository.findByAggStartDateOrAggEndDate")])
    fun findByAggStartDateOrAggEndDate(mondayOfStartDate: Date, mondayOfEndDate: Date): List<TbReviewStatWeekly>
}