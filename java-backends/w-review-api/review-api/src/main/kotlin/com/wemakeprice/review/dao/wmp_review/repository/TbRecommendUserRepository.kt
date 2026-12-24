package com.wemakeprice.review.dao.wmp_review.repository

import com.wemakeprice.review.dao.wmp_review.entity.TbRecommendUser
import com.wemakeprice.review.dao.wmp_review.entity.TbUser
import com.wemakeprice.review.lib.QueryUtil
import org.springframework.data.jpa.repository.EntityGraph
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.QueryHints
import org.springframework.stereotype.Repository
import java.math.BigInteger
import javax.persistence.QueryHint

@Repository
interface TbRecommendUserRepository : JpaRepository<TbRecommendUser, BigInteger> {
    @EntityGraph(attributePaths = ["user"])
    @QueryHints(value = [
        QueryHint(name = org.hibernate.jpa.QueryHints.HINT_COMMENT,
                  value = "${QueryUtil.Constants.hintPrefix} TbRecommendUserRepository.findByRecommendSeq")
    ])
    fun findByRecommendSeq(recommendSeq: BigInteger): TbRecommendUser?

    @EntityGraph(attributePaths = ["user"])
    @QueryHints(value = [
        QueryHint(name = org.hibernate.jpa.QueryHints.HINT_COMMENT,
                  value = "${QueryUtil.Constants.hintPrefix} TbRecommendUserRepository.findByTbUser")
    ])
    fun findByUser(tbUser: TbUser): TbRecommendUser?
}
