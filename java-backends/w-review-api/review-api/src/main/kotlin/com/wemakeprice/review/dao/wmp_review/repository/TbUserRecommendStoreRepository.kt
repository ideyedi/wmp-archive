package com.wemakeprice.review.dao.wmp_review.repository

import com.wemakeprice.review.dao.wmp_review.entity.TbUserRecommendStore
import com.wemakeprice.review.lib.QueryUtil.Constants.hintPrefix
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Modifying
import org.springframework.data.jpa.repository.Query
import org.springframework.data.jpa.repository.QueryHints
import org.springframework.stereotype.Repository
import java.math.BigInteger
import javax.persistence.QueryHint

@Repository
interface TbUserRecommendStoreRepository : JpaRepository<TbUserRecommendStore, BigInteger> {
    @QueryHints(value = [QueryHint(name = org.hibernate.jpa.QueryHints.HINT_COMMENT,
                                   value = "$hintPrefix TbUserRecommendStoreRepository.findByMIdOrderByPriority")])
    fun findByMIdOrderByPriority(mId: Long): List<TbUserRecommendStore>

    @Modifying
    @Query("""
        DELETE FROM 
            tb_user_recommend_store
        WHERE
           m_id = :mId
    """, nativeQuery = true)
    @QueryHints(value = [QueryHint(name = org.hibernate.jpa.QueryHints.HINT_COMMENT,
                                   value = "$hintPrefix TbUserRecommendStoreRepository.deleteByMId")])
    fun deleteByMId(mId: Long)
}