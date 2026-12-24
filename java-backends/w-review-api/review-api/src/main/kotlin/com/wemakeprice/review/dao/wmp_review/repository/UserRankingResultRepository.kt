package com.wemakeprice.review.dao.wmp_review.repository

import com.wemakeprice.review.dao.wmp_review.entity.custom.UserRankingResult
import com.wemakeprice.review.enums.YnFlag
import com.wemakeprice.review.lib.QueryUtil.Constants.hintPrefix
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.data.jpa.repository.QueryHints
import org.springframework.stereotype.Repository
import java.time.LocalDate
import javax.persistence.QueryHint

@Repository
interface UserRankingResultRepository : JpaRepository<UserRankingResult, Long> {
    @Query("""
        SELECT
            turd.m_id,
            turd.ranking,
            tu.profile_image_uri,
            IF (tu.expose_name_yn = '${YnFlag.Const.Y}', tvbmi.user_name, tu.nickname) AS user_name,
            tvbmi.user_status,
            tu.review_count,
            tu.helpful_count
        FROM 
            tb_user_ranking_daily turd
            INNER JOIN tb_user tu
                ON turd.m_id = tu.m_id
            INNER JOIN tb_view_basic_member_info tvbmi 
                ON turd.m_id = tvbmi.m_id
        WHERE
            turd.ranking_date = :rankingDate
        ORDER BY
            turd.ranking ASC,
            turd.m_id ASC
    """, nativeQuery = true)
    @QueryHints(value = [QueryHint(name = org.hibernate.jpa.QueryHints.HINT_COMMENT,
                                   value = "$hintPrefix UserRankingResultRepository.findUserRankings")])
    fun findUserRankings(rankingDate: LocalDate, pageable: Pageable): List<UserRankingResult>

    @Query("""
        SELECT
            COUNT(turd.m_id)
        FROM 
            tb_user_ranking_daily turd
            INNER JOIN tb_user tu
                ON turd.m_id = tu.m_id
            INNER JOIN tb_view_basic_member_info tvbmi 
                ON turd.m_id = tvbmi.m_id
        WHERE
            turd.ranking_date = :rankingDate
    """, nativeQuery = true)
    @QueryHints(value = [QueryHint(name = org.hibernate.jpa.QueryHints.HINT_COMMENT,
                                   value = "$hintPrefix UserRankingResultRepository.countUserRankings")])
    fun countUserRankings(rankingDate: LocalDate): Long
}