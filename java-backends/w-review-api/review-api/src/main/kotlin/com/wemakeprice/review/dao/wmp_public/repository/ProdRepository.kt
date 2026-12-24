package com.wemakeprice.review.dao.wmp_public.repository

import com.wemakeprice.review.dao.wmp_public.entity.Prod
import com.wemakeprice.review.lib.QueryUtil
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.data.jpa.repository.QueryHints
import org.springframework.stereotype.Repository
import java.math.BigInteger
import javax.persistence.QueryHint

@Repository
interface ProdRepository : JpaRepository<Prod, Long> {

    @Query("""
        SELECT
           prod.prod_no
           , prod.prod_nm
           , prod.mall_type
           , prod.dcate_cd
           , prod.partner_id
           , prod.prod_status
           , prod.sale_status
           , prod.sale_start_dt
           , prod.sale_end_dt
           , prod.md_emp_no
           , prod.adult_limit_yn
           , prod.chg_dt
           , prod.commission_type
           , prod.commission_rate
           , prod.commission_price
           , prod.trans_type
           , prod.brand_no
           , prod.sale_price
           , prod.disp_yn
        FROM wmp_public.prod prod 
        WHERE
            NOT EXISTS (
                SELECT
                    prod_no
                FROM
                    wmp_review.tb_view_basic_prod_info tvbpi 
                WHERE
                    tvbpi.prod_no = :prodNo
            )
            AND prod.prod_no = :prodNo
    """, nativeQuery = true)
    @QueryHints(value = [QueryHint(name = org.hibernate.jpa.QueryHints.HINT_COMMENT,
                                   value = "${QueryUtil.Constants.hintPrefix} ProdRepository.findEmptyProdNoByProdNo")])
    fun findEmptyProdNoByProdNo(prodNo: BigInteger): Prod?

    @QueryHints(value = [QueryHint(name = org.hibernate.jpa.QueryHints.HINT_COMMENT,
                                   value = "${QueryUtil.Constants.hintPrefix} ProdRepository.findByProdNo")])
    fun findByProdNo(prodNo: BigInteger): Prod?

    @QueryHints(value = [QueryHint(name = org.hibernate.jpa.QueryHints.HINT_COMMENT,
                                   value = "${QueryUtil.Constants.hintPrefix} ProdRepository.findByProdNoIn")])
    fun findByProdNoIn(prodNoList: List<BigInteger>): List<Prod>
}