package com.wemakeprice.review.dao.wmp_review.repository

import com.wemakeprice.review.dao.wmp_review.entity.TbProdParentMapping
import com.wemakeprice.review.lib.QueryUtil
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.QueryHints
import org.springframework.stereotype.Repository
import java.math.BigInteger
import javax.persistence.QueryHint

@Repository
interface TbProdParentMappingRepository :
        JpaRepository<TbProdParentMapping, TbProdParentMapping.Companion.CompositeId> {

    @QueryHints(value = [
        QueryHint(name = org.hibernate.jpa.QueryHints.HINT_COMMENT,
                  value = "${QueryUtil.Constants.hintPrefix} TbProdParentMappingRepository.findByParentProdNo")
    ])
    fun findByParentProdNo(prodNo: BigInteger): List<TbProdParentMapping>?
}