package com.wemakeprice.review.dao.wmp_review.repository

import com.wemakeprice.review.dao.wmp_review.entity.TbReply
import com.wemakeprice.review.dao.wmp_review.entity.custom.ReplyCustom
import com.wemakeprice.review.enums.YnFlag
import com.wemakeprice.review.lib.QueryUtil
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.QueryHints
import org.springframework.stereotype.Repository
import java.math.BigInteger
import javax.persistence.EntityManager
import javax.persistence.PersistenceContext
import javax.persistence.QueryHint

@Repository
interface TbReplyRepository : JpaRepository<TbReply, BigInteger>, TbReplyRepositoryCustom {
    @QueryHints(value = [
        QueryHint(name = org.hibernate.jpa.QueryHints.HINT_COMMENT,
                  value = "${QueryUtil.Constants.hintPrefix} TbReplyRepository.findByReplySeq")
    ])
    fun findByReplySeq(replySeq: BigInteger): TbReply?
}

interface TbReplyRepositoryCustom {
    fun findReplyListByReplySeq(replySeq: BigInteger, mId: Long): ReplyCustom?
}

@Repository
class TbReplyRepositoryCustomImpl : TbReplyRepositoryCustom, CustomRepositoryBase() {
    @PersistenceContext
    private lateinit var entityManager: EntityManager

    override fun findReplyListByReplySeq(replySeq: BigInteger, mId: Long): ReplyCustom? {
        val params = mutableListOf<Map<String, Any>>()
        params.add(linkedMapOf("replySeq" to replySeq))
        params.add(linkedMapOf("mId" to mId))

        return entityManager.createNativeQuery("""
                        SELECT
            tr.reply_seq AS replySeq,
            tr.m_id AS mId,
            tu.nickname AS nickName,
            tu.profile_image_uri AS imageUri,
            tr.comment AS content,
            tr.reg_dt AS regDt,
            tr.helpful_count AS helpfulCount,
            tr.reply_seq_parent AS replySeqParent,
            if( tr.m_id = :mId, true, false)            AS isMine,
            if( trh.reply_seq IS NOT NULL, true, false ) AS isLike,
            tr.del_yn AS delYn,
            tr.blind_yn AS blindYn,
            if( trr.reply_seq IS NOT NULL, true, false ) AS isReport,
            if( tub.ban_seq IS NOT NULL, true, false ) AS isBanUser,
            if( tur.report_seq IS NOT NULL, true, false ) AS isUserReported
        FROM
            tb_reply tr
                INNER JOIN tb_user tu ON tr.m_id = tu.m_id
                LEFT OUTER JOIN tb_user_report tur ON tur.report_m_id = :mId AND tur.del_yn = '${YnFlag.Const.N}' AND tur.reported_m_id = tr.m_id 
                LEFT OUTER JOIN tb_user_ban tub ON tub.ban_m_id = :mId AND tub.use_yn = '${YnFlag.Const.Y}' AND tub.banned_m_id = tr.m_id
                LEFT OUTER JOIN tb_reply_report trr ON trr.report_m_id = :mId AND trr.del_yn = '${YnFlag.Const.N}' AND trr.reply_seq = tr.reply_seq
                LEFT OUTER JOIN tb_reply_helpful trh ON trh.m_id = :mId AND trh.helpful_yn = '${YnFlag.Const.Y}' AND trh.reply_seq = tr.reply_seq
        WHERE tr.reply_seq = :replySeq
    """.trimIndent(), ReplyCustom::class.java).also { query ->
            params.forEach { param ->
                param.forEach {
                    query.setParameter(it.key, it.value)
                }
            }
        }.singleResult.let {
            it as ReplyCustom
        }
    }
}

