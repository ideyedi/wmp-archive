package com.wemakeprice.review.dao.wmp_review.repository

import com.wemakeprice.review.common.constants.CatalogExposureUnitType
import com.wemakeprice.review.common.constants.RestrictionDivision
import com.wemakeprice.review.common.constants.RestrictionKind
import com.wemakeprice.review.dao.wmp_review.entity.WsinCtlgBuycdtSetProdMapping
import com.wemakeprice.review.enums.UpperYnFlag
import com.wemakeprice.review.lib.QueryUtil
import com.wemakeprice.review.lib.QueryUtil.Constants.hintPrefix
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.data.jpa.repository.QueryHints
import org.springframework.stereotype.Repository
import java.math.BigInteger
import javax.persistence.QueryHint

@Repository
interface WsinCtlgBuycdtSetProdMappingRepository : JpaRepository<WsinCtlgBuycdtSetProdMapping, BigInteger> {

    @QueryHints(value = [QueryHint(
            name = org.hibernate.jpa.QueryHints.HINT_COMMENT,
            value = "$hintPrefix WsinCtlgBuycdtSetProdMappingRepository.findByProdNoAndUseYnAndExposureUnitTypeNot"
    )])
    fun findByProdNoAndUseYnAndExposureUnitTypeNot(prodNo: BigInteger,
                                                   useYn: String,
                                                   exposureUnitType: String
    ): WsinCtlgBuycdtSetProdMapping?

    @Query("""
        SELECT IF(SUM(${QueryUtil.Constants.isExposeReviewSns}) = 0, 0, 1) AS isExposeReview
          FROM wsin_ctlg_buycdt_set_prod_mapping wcbspm
         INNER JOIN tb_view_basic_prod_info tvbpi ON wcbspm.prod_no = tvbpi.prod_no
                ${QueryUtil.Constants.dealOrCategoryTvbpiJoinCondition} 
          LEFT JOIN tb_view_mng_restriction_info tvmri
            ON tvmri.cate_cd = tvbpi.dcate_cd
           AND tvmri.restriction_division = '${RestrictionDivision.REVIEW}'
           AND tvmri.restriction_kind = '${RestrictionKind.DCATE_CD}'
         WHERE wcbspm.ctlg_seq = :ctlgSeq
           AND wcbspm.use_yn = '${UpperYnFlag.Const.Y}'
           AND wcbspm.exposure_unit_type != '${CatalogExposureUnitType.PRODUCT}'
    """, nativeQuery = true)
    @QueryHints(value = [QueryHint(name = org.hibernate.jpa.QueryHints.HINT_COMMENT,
                                   value = "$hintPrefix WsinCtlgBuycdtSetProdMappingRepository.findIsExposeReviewCountByCtlgSeq")])
    fun findIsExposeReviewCountByCtlgSeq(ctlgSeq: Long): Long

    @Query("""
        SELECT IF(SUM(${QueryUtil.Constants.isExposeReviewSns}) = 0, 0, 1) AS isExposeReview
          FROM (${QueryUtil.Constants.selectCatalogProdWithCatalogParentProd}) prod_list 
          INNER JOIN tb_view_basic_prod_info tvbpi on prod_list.prod_no = tvbpi.prod_no
          LEFT JOIN tb_view_mng_restriction_info tvmri
            ON tvmri.cate_cd = tvbpi.dcate_cd
           AND tvmri.restriction_division = '${RestrictionDivision.REVIEW}'
           AND tvmri.restriction_kind = '${RestrictionKind.DCATE_CD}'
    """, nativeQuery = true)
    @QueryHints(value = [QueryHint(name = org.hibernate.jpa.QueryHints.HINT_COMMENT,
                                   value = "$hintPrefix WsinCtlgBuycdtSetProdMappingRepository.findIsExposeReviewCountByCtlgSeqWithParentProd")])
    fun findIsExposeReviewCountByCtlgSeqWithParentProd(catalogId: Long): Long
}