package com.wemakeprice.review.dao.wmp_public.repository

import com.wemakeprice.review.dao.wmp_public.entity.DealProd
import com.wemakeprice.review.lib.QueryUtil
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.QueryHints
import org.springframework.stereotype.Repository
import java.math.BigInteger
import javax.persistence.QueryHint

@Repository
interface DealProdRepository : JpaRepository<DealProd, DealProd.Companion.CompositeId> {
    @QueryHints(value = [QueryHint(name = org.hibernate.jpa.QueryHints.HINT_COMMENT,
                                   value = "${QueryUtil.Constants.hintPrefix} DealProdRepository.findByDealNoAndProdNo")])
    fun findByDealNoAndProdNo(dealNo: BigInteger, prodNo: BigInteger): DealProd?
}