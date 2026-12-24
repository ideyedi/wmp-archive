package com.wemakeprice.review.dao.wmp_review.repository

import com.wemakeprice.review.dao.wmp_review.entity.TbUser
import com.wemakeprice.review.lib.QueryUtil.Constants.hintPrefix
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.data.jpa.repository.QueryHints
import org.springframework.stereotype.Repository
import javax.persistence.QueryHint

@Repository
interface TbUserRepository : JpaRepository<TbUser, Long> {
    @QueryHints(value = [QueryHint(name = org.hibernate.jpa.QueryHints.HINT_COMMENT,
                                   value = "$hintPrefix TbUserRepository.findByMId")])
    fun findByMId(mId: Long): TbUser?

    @QueryHints(value = [QueryHint(name = org.hibernate.jpa.QueryHints.HINT_COMMENT,
                                   value = "$hintPrefix TbUserRepository.findByMIdIn")])
    fun findByMIdIn(mIds: List<Long>): List<TbUser>

    /**
     * 닉네임 중복 검사 때 replica db 에 지연 발생 가능성이 있어 master에서 읽습니다
     */
    @Query("""
        SELECT tr
        FROM TbUser tr
        WHERE tr.nickname = :nickname
            AND tr.mId <> :mId
    """)
    @QueryHints(value = [QueryHint(name = org.hibernate.jpa.QueryHints.HINT_COMMENT,
                                   value = "$hintPrefix TbUserRepository.findExistNickname")])
    fun findExistNickname(nickname: String, mId: Long): TbUser?

}