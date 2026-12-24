package com.wemakeprice.review.dao.wmp_review.repository

import com.wemakeprice.review.common.constants.CatalogExposureUnitType
import com.wemakeprice.review.dao.wmp_review.entity.TbReviewProdInfoInherit
import com.wemakeprice.review.enums.UpperYnFlag
import com.wemakeprice.review.lib.QueryUtil.Constants.hintPrefix
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.data.jpa.repository.QueryHints
import org.springframework.stereotype.Repository
import java.math.BigInteger
import javax.persistence.QueryHint

@Repository
interface TbReviewProdInfoInheritRepository : JpaRepository<TbReviewProdInfoInherit, BigInteger> {
    @QueryHints(value = [QueryHint(name = org.hibernate.jpa.QueryHints.HINT_COMMENT,
                                   value = "$hintPrefix TbReviewProdInfoInheritRepository.findByProdNo")])
    fun findByProdNo(prodNo: BigInteger): TbReviewProdInfoInherit?

    @Query("""
        SELECT COALESCE(SUM(trpii.total_review_count), 0) AS totalCount
        FROM tb_review_prod_info_inherit trpii
            JOIN wmp_public.deal_prod dp ON trpii.prod_no = dp.prod_no 
                AND dp.use_yn = '${UpperYnFlag.Const.Y}' 
                AND dp.deal_no = :dealNo
    """, nativeQuery = true)
    @QueryHints(value = [QueryHint(name = org.hibernate.jpa.QueryHints.HINT_COMMENT,
                                   value = "$hintPrefix TbReviewProdInfoInheritRepository.sumReviewCountByDealNo")])
    fun sumReviewCountByDealNo(dealNo: BigInteger): Long

    @Query("""
        SELECT COALESCE(SUM(trpii.total_review_count), 0) AS totalCount
        FROM tb_review_prod_info_inherit trpii
            JOIN wsin_ctlg_buycdt_set_prod_mapping wcbspm ON trpii.prod_no = wcbspm.prod_no 
                AND wcbspm.use_yn = '${UpperYnFlag.Const.Y}' 
                AND wcbspm.exposure_unit_type != '${CatalogExposureUnitType.PRODUCT}'
                AND wcbspm.ctlg_seq = :catalogId
    """, nativeQuery = true)
    @QueryHints(value = [QueryHint(name = org.hibernate.jpa.QueryHints.HINT_COMMENT,
                                   value = "$hintPrefix TbReviewProdInfoInheritRepository.sumReviewCountByCatalogId")])
    fun sumReviewCountByCatalogId(catalogId: Long): Long
}
