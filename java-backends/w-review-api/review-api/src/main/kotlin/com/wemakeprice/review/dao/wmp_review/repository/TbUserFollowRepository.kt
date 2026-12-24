package com.wemakeprice.review.dao.wmp_review.repository

import com.wemakeprice.review.api.user.v4.dto.UserFollowInfo
import com.wemakeprice.review.dao.wmp_review.entity.TbUserFollow
import com.wemakeprice.review.enums.YnFlag
import com.wemakeprice.review.lib.QueryUtil
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Modifying
import org.springframework.data.jpa.repository.Query
import org.springframework.data.jpa.repository.QueryHints
import org.springframework.stereotype.Repository
import org.springframework.transaction.annotation.Transactional
import java.util.*
import javax.persistence.QueryHint

@Repository
interface TbUserFollowRepository : JpaRepository<TbUserFollow, TbUserFollow.Companion.CompositeId> {
    @Query("""
        SELECT 
            ( SELECT COUNT(1) 
               FROM tb_user_follow tuf
              LEFT JOIN tb_user_report tur 
                ON tuf.m_id = tur.report_m_id AND tuf.m_id_follow = tur.reported_m_id AND tur.del_yn = '${YnFlag.Const.N}'
              WHERE m_id = :mId 
                AND tur.report_seq IS NULL
            ) AS followingCount,
            ( SELECT COUNT(1) 
               FROM tb_user_follow tuf
             LEFT JOIN tb_user_report tur 
                ON tuf.m_id_follow = tur.report_m_id AND tuf.m_id = tur.reported_m_id AND tur.del_yn = '${YnFlag.Const.N}'
              WHERE m_id_follow = :mId 
                AND tur.report_seq IS NULL 
            ) AS followerCount
    """, nativeQuery = true)
    @QueryHints(value = [QueryHint(name = org.hibernate.jpa.QueryHints.HINT_COMMENT,
                                   value = "${QueryUtil.Constants.hintPrefix}.TbUserFollowRepository.findFollowInfoByMId")])
    fun findFollowInfoByMId(mId: Long): UserFollowInfo

    @Query("""
        SELECT COUNT(1) 
          FROM tb_user_follow tuf
        LEFT JOIN tb_user_report tur 
            ON tuf.m_id = tur.report_m_id AND tuf.m_id_follow = tur.reported_m_id AND tur.del_yn = '${YnFlag.Const.N}'
        WHERE m_id = :mId
          AND tur.report_seq IS NULL
    """, nativeQuery = true)
    @QueryHints(value = [QueryHint(name = org.hibernate.jpa.QueryHints.HINT_COMMENT,
                                   value = "${QueryUtil.Constants.hintPrefix}.TbUserFollowRepository.countFollowingsByMId")])
    fun countFollowingsByMId(mId: Long): Long

    @QueryHints(value = [QueryHint(name = org.hibernate.jpa.QueryHints.HINT_COMMENT,
                                   value = "${QueryUtil.Constants.hintPrefix}.TbUserFollowRepository.findByMIdAndMIdFollow")])
    fun findByMIdAndMIdFollow(mId: Long, mIdFollow: Long): TbUserFollow?

    @Modifying
    @Transactional
    @Query("UPDATE TbUserFollow SET latestRead = :latestRead, chgDt = :chgDateTime WHERE mId = COALESCE(:mId, mId) AND mIdFollow = :mIdFollow")
    @QueryHints(value = [QueryHint(name = org.hibernate.jpa.QueryHints.HINT_COMMENT,
                                   value = "${QueryUtil.Constants.hintPrefix}.TbUserFollowRepository.updateLatestReadByMIdAndMIdFollow")])
    fun updateLatestReadByMIdAndMIdFollow(mId: Long?, mIdFollow: Long, latestRead: Int, chgDateTime: Date): Int

    @Query("""
        SELECT 
          tuf.* 
        FROM 
          tb_user_follow tuf 
          INNER JOIN tb_user tu ON tuf.m_id = tu.m_id  
          LEFT JOIN tb_user_report tur 
                ON tuf.m_id = tur.report_m_id AND tuf.m_id_follow = tur.reported_m_id AND tur.del_yn = '${YnFlag.Const.N}'
        WHERE 
          tuf.m_id_follow = :mIdFollow
          AND tur.report_seq IS NULL
    """, nativeQuery = true)
    @QueryHints(value = [QueryHint(name = org.hibernate.jpa.QueryHints.HINT_COMMENT,
                                   value = "${QueryUtil.Constants.hintPrefix}.TbUserFollowRepository.findByMIdFollow")])
    fun findByMIdFollow(mIdFollow: Long): List<TbUserFollow>

    @Modifying
    @Transactional
    @Query("""
        INSERT INTO tb_user_follow VALUE (:#{#tbUserFollow.mId}, :#{#tbUserFollow.mIdFollow}, :#{#tbUserFollow.latestRead}, :#{#tbUserFollow.regDt}, :#{#tbUserFollow.chgDt})
    """, nativeQuery = true)
    @QueryHints(value = [QueryHint(name = org.hibernate.jpa.QueryHints.HINT_COMMENT,
                                   value = "${QueryUtil.Constants.hintPrefix}.TbUserFollowRepository.insert")])
    fun insert(tbUserFollow: TbUserFollow)
}