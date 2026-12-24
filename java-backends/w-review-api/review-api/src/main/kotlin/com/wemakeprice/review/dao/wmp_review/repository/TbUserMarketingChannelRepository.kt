package com.wemakeprice.review.dao.wmp_review.repository

import com.wemakeprice.review.dao.wmp_review.entity.TbUserMarketingChannel
import com.wemakeprice.review.lib.QueryUtil.Constants.hintPrefix
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Modifying
import org.springframework.data.jpa.repository.Query
import org.springframework.data.jpa.repository.QueryHints
import org.springframework.stereotype.Repository
import java.math.BigInteger
import javax.persistence.QueryHint

@Repository
interface TbUserMarketingChannelRepository : JpaRepository<TbUserMarketingChannel, BigInteger> {
    @QueryHints(value = [QueryHint(name = org.hibernate.jpa.QueryHints.HINT_COMMENT,
                                   value = "$hintPrefix TbUserMarketingChannelRepository.findByMIdOrderByPriority")])
    fun findByMIdOrderByPriority(mId: Long): List<TbUserMarketingChannel>

    @Modifying
    @Query("""
        DELETE FROM 
            tb_user_marketing_channel
        WHERE
           m_id = :mId
    """, nativeQuery = true)
    @QueryHints(value = [QueryHint(name = org.hibernate.jpa.QueryHints.HINT_COMMENT,
                                   value = "$hintPrefix TbUserMarketingChannelRepository.deleteByMId")])
    fun deleteByMId(mId: Long)
}