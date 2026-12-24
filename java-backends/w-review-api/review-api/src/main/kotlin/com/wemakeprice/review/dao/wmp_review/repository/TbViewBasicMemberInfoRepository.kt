package com.wemakeprice.review.dao.wmp_review.repository

import com.wemakeprice.review.dao.wmp_review.entity.TbViewBasicMemberInfo
import com.wemakeprice.review.lib.QueryUtil.Constants.hintPrefix
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.QueryHints
import org.springframework.stereotype.Repository
import javax.persistence.QueryHint

@Repository
interface TbViewBasicMemberInfoRepository : JpaRepository<TbViewBasicMemberInfo, Long> {
    @QueryHints(value = [QueryHint(name = org.hibernate.jpa.QueryHints.HINT_COMMENT,
                                   value = "$hintPrefix TbViewBasicMemberInfoRepository.findByMId")])
    fun findByMId(mId: Long): TbViewBasicMemberInfo?

    @QueryHints(value = [QueryHint(name = org.hibernate.jpa.QueryHints.HINT_COMMENT,
                                   value = "$hintPrefix TbViewBasicMemberInfoRepository.findByMIdIn")])
    fun findByMIdIn(mIds: List<Long>): List<TbViewBasicMemberInfo>

    @QueryHints(value = [QueryHint(name = org.hibernate.jpa.QueryHints.HINT_COMMENT,
                                   value = "$hintPrefix TbViewBasicMemberInfoRepository.countByMIdIn")])
    fun countByMIdIn(mIds: List<Long>): Int

    @QueryHints(value = [QueryHint(name = org.hibernate.jpa.QueryHints.HINT_COMMENT,
                                   value = "$hintPrefix TbViewBasicMemberInfoRepository.findByMIdAndUserStatusNotIn")])
    fun findByMIdAndUserStatusNotIn(mId: Long, userStatus: List<String>): TbViewBasicMemberInfo?
}