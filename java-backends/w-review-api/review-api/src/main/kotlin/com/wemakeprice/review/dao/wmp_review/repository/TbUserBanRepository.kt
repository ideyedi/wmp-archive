package com.wemakeprice.review.dao.wmp_review.repository

import com.wemakeprice.review.dao.wmp_review.entity.TbUserBan
import com.wemakeprice.review.lib.QueryUtil
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.QueryHints
import org.springframework.stereotype.Repository
import javax.persistence.QueryHint

@Repository
interface TbUserBanRepository : JpaRepository<TbUserBan, Long> {
    @QueryHints(value = [QueryHint(name = org.hibernate.jpa.QueryHints.HINT_COMMENT,
                                   value = "${QueryUtil.Constants.hintPrefix} TbUserBanRepository.findByBannedMIdAndBanMId")])
    fun findByBannedMIdAndBanMId(bannedMId: Long, banMId: Long): TbUserBan?

    @QueryHints(value = [QueryHint(name = org.hibernate.jpa.QueryHints.HINT_COMMENT,
                                   value = "${QueryUtil.Constants.hintPrefix} TbUserBanRepository.findByBannedMIdInAndBanMIdAndUseYn")])
    fun findByBannedMIdInAndBanMIdAndUseYn(bannedMId: List<Long>, banMId: Long, useYn: String
    ): List<TbUserBan>
}