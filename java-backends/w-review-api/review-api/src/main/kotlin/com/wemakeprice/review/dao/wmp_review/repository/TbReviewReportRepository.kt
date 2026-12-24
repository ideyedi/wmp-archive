package com.wemakeprice.review.dao.wmp_review.repository

import com.wemakeprice.review.common.constants.CatalogExposureUnitType
import com.wemakeprice.review.common.constants.RestrictionDivision
import com.wemakeprice.review.common.constants.RestrictionKind
import com.wemakeprice.review.dao.wmp_review.entity.TbReviewReport
import com.wemakeprice.review.dao.wmp_review.entity.custom.ReportedReview
import com.wemakeprice.review.enums.UpperYnFlag
import com.wemakeprice.review.enums.YnFlag
import com.wemakeprice.review.lib.QueryUtil
import com.wemakeprice.review.lib.QueryUtil.Constants.hintPrefix
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.data.jpa.repository.QueryHints
import org.springframework.stereotype.Repository
import java.math.BigInteger
import javax.persistence.QueryHint

@Repository
interface TbReviewReportRepository : JpaRepository<TbReviewReport, BigInteger> {
    @QueryHints(value = [QueryHint(name = org.hibernate.jpa.QueryHints.HINT_COMMENT,
                                   value = "$hintPrefix TbReviewReportRepository.findByReviewSeqAndReportMIdAndDelYn")])
    fun findByReviewSeqAndReportMIdAndDelYn(reviewSeq: BigInteger, reportMId: Long, delYn: String): TbReviewReport?

    @QueryHints(value = [QueryHint(name = org.hibernate.jpa.QueryHints.HINT_COMMENT,
                                   value = "$hintPrefix TbReviewReportRepository.findByReviewSeqAndReportMId")])
    fun findByReviewSeqAndReportMId(reviewSeq: BigInteger, reportMId: Long): TbReviewReport?

    @QueryHints(value = [QueryHint(name = org.hibernate.jpa.QueryHints.HINT_COMMENT,
                                   value = "$hintPrefix TbReviewReportRepository.findByReviewSeqInAndReportMIdAndDelYn")])
    fun findByReviewSeqInAndReportMIdAndDelYn(reviewSeq: List<BigInteger>,
                                              reportMId: Long,
                                              delYn: String
    ): List<TbReviewReport>

    @Query("""
        SELECT 
            report.report_seq AS reportSeq,
	        report.review_seq AS reviewSeq,
            IFNULL(tra.attach_seq, 0) AS attachSeq
        FROM
            tb_review_report report                
            INNER JOIN tb_review tr ON report.review_seq = tr.review_seq
            LEFT JOIN tb_review_attachfile tra ON report.review_seq = tra.review_seq AND tra.del_yn = '${YnFlag.Const.N}' 
            INNER JOIN wmp_public.deal_prod dp ON tr.prod_no = dp.prod_no AND dp.use_yn = '${UpperYnFlag.Const.Y}'
            INNER JOIN tb_view_basic_prod_info tvbpi ON tr.prod_no = tvbpi.prod_no
                ${QueryUtil.Constants.dealOrCategoryTvbpiJoinCondition}
            INNER JOIN tb_user tu ON tr.review_m_id = tu.m_id
            INNER JOIN tb_view_basic_member_info tvbmi on tr.review_m_id = tvbmi.m_id
            LEFT JOIN tb_view_mng_restriction_info tvmri ON tvmri.restriction_division = '${RestrictionDivision.REVIEW}'
                AND tvmri.restriction_kind = '${RestrictionKind.DCATE_CD}' 
                AND tvmri.cate_cd = tvbpi.dcate_cd      
        WHERE 
            report.report_m_id = :reportMId 
            AND report.del_yn = '${YnFlag.Const.N}'
            AND dp.deal_no = :dealNo
            AND ${QueryUtil.Constants.isExposeReview}
            AND tr.del_yn = '${YnFlag.Const.N}'
            AND tr.blind_yn = '${YnFlag.Const.N}'
            AND tr.exposure_yn = '${YnFlag.Const.Y}'
            AND tr.order_satisfaction = IF(:satisfaction = 0, tr.order_satisfaction, :satisfaction)        
        """, nativeQuery = true)
    @QueryHints(value = [QueryHint(name = org.hibernate.jpa.QueryHints.HINT_COMMENT,
                                   value = "$hintPrefix TbReviewReportRepository.findByReportMIdAndDealNoAndSatisfaction")])
    fun findByReportMIdAndDealNoAndSatisfaction(reportMId: Long,
                                                dealNo: BigInteger,
                                                satisfaction: Int
    ): List<ReportedReview>

    @Query("""
        SELECT 
            report.report_seq AS reportSeq,
	        report.review_seq AS reviewSeq,
            IFNULL(tra.attach_seq, 0) AS attachSeq
        FROM
            tb_review_report report                
            INNER JOIN tb_review tr ON report.review_seq = tr.review_seq
            LEFT JOIN tb_review_attachfile tra ON report.review_seq = tra.review_seq AND tra.del_yn = '${YnFlag.Const.N}' 
            INNER JOIN (${QueryUtil.Constants.selectDealProdWithDealParentProd}) prod_list ON tr.prod_no = prod_list.prod_no
            INNER JOIN tb_view_basic_prod_info tvbpi ON prod_list.prod_no = tvbpi.prod_no
            INNER JOIN tb_user tu ON tr.review_m_id = tu.m_id
            INNER JOIN tb_view_basic_member_info tvbmi on tr.review_m_id = tvbmi.m_id
            LEFT JOIN tb_view_mng_restriction_info tvmri ON tvmri.restriction_division = '${RestrictionDivision.REVIEW}'
                AND tvmri.restriction_kind = '${RestrictionKind.DCATE_CD}' 
                AND tvmri.cate_cd = tvbpi.dcate_cd
        WHERE 
            report.report_m_id = :reportMId 
            AND report.del_yn = '${YnFlag.Const.N}'
            AND ${QueryUtil.Constants.isExposeReview}
            AND tr.del_yn = '${YnFlag.Const.N}'
            AND tr.blind_yn = '${YnFlag.Const.N}'
            AND tr.exposure_yn = '${YnFlag.Const.Y}'
            AND tr.order_satisfaction = IF(:satisfaction = 0, tr.order_satisfaction, :satisfaction)        
        """, nativeQuery = true)
    @QueryHints(value = [QueryHint(name = org.hibernate.jpa.QueryHints.HINT_COMMENT,
                                   value = "$hintPrefix TbReviewReportRepository.findByReportMIdAndDealNoAndSatisfactionWithParentProd")])
    fun findByReportMIdAndDealNoAndSatisfactionWithParentProd(reportMId: Long,
                                                              dealNo: BigInteger,
                                                              satisfaction: Int
    ): List<ReportedReview>

    @Query("""
        SELECT 
            report.report_seq AS reportSeq,
	        report.review_seq AS reviewSeq,
            IFNULL(tra.attach_seq, 0) AS attachSeq
        FROM 
            tb_review_report report                 
            INNER JOIN tb_review tr ON report.review_seq = tr.review_seq
            LEFT JOIN tb_review_attachfile tra ON report.review_seq = tra.review_seq AND tra.del_yn = '${YnFlag.Const.N}'            
            INNER JOIN wsin_ctlg_buycdt_set_prod_mapping ctlg ON tr.prod_no = ctlg.prod_no
                AND ctlg.use_yn = '${UpperYnFlag.Const.Y}'
            INNER JOIN tb_view_basic_prod_info tvbpi ON tr.prod_no = tvbpi.prod_no
                ${QueryUtil.Constants.dealOrCategoryTvbpiJoinCondition}
            INNER JOIN tb_user tu ON tr.review_m_id = tu.m_id
            INNER JOIN tb_view_basic_member_info tvbmi on tr.review_m_id = tvbmi.m_id
            LEFT JOIN tb_view_mng_restriction_info tvmri ON tvmri.restriction_division = '${RestrictionDivision.REVIEW}'
                AND tvmri.restriction_kind = '${RestrictionKind.DCATE_CD}' 
                AND tvmri.cate_cd = tvbpi.dcate_cd 
        WHERE 
            report.report_m_id = :reportMId 
            AND report.del_yn = '${YnFlag.Const.N}'
            AND ctlg.ctlg_seq = :catalogId
            AND ctlg.exposure_unit_type != '${CatalogExposureUnitType.PRODUCT}'
            AND ${QueryUtil.Constants.isExposeReview}
            AND tr.del_yn = '${YnFlag.Const.N}'
            AND tr.blind_yn = '${YnFlag.Const.N}'
            AND tr.exposure_yn = '${YnFlag.Const.Y}'
            AND tr.order_satisfaction = IF(:satisfaction = 0, tr.order_satisfaction, :satisfaction)        
    """, nativeQuery = true)
    @QueryHints(value = [QueryHint(name = org.hibernate.jpa.QueryHints.HINT_COMMENT,
                                   value = "$hintPrefix TbReviewReportRepository.findByReportMIdAndCatalogIdAndSatisfaction")])
    fun findByReportMIdAndCatalogIdAndSatisfaction(reportMId: Long,
                                                   catalogId: Long,
                                                   satisfaction: Int
    ): List<ReportedReview>

    @Query("""
        SELECT 
            report.report_seq AS reportSeq,
	        report.review_seq AS reviewSeq,
            IFNULL(tra.attach_seq, 0) AS attachSeq
        FROM 
            tb_review_report report                 
            INNER JOIN tb_review tr ON report.review_seq = tr.review_seq
            INNER JOIN (${QueryUtil.Constants.selectCatalogProdWithCatalogParentProd}) prod_list ON tr.prod_no = prod_list.prod_no
            LEFT JOIN tb_review_attachfile tra ON report.review_seq = tra.review_seq AND tra.del_yn = '${YnFlag.Const.N}'            
            INNER JOIN tb_view_basic_prod_info tvbpi ON prod_list.prod_no = tvbpi.prod_no
            INNER JOIN tb_user tu ON tr.review_m_id = tu.m_id
            INNER JOIN tb_view_basic_member_info tvbmi on tr.review_m_id = tvbmi.m_id
            LEFT JOIN tb_view_mng_restriction_info tvmri ON tvmri.restriction_division = '${RestrictionDivision.REVIEW}'
                AND tvmri.restriction_kind = '${RestrictionKind.DCATE_CD}' 
                AND tvmri.cate_cd = tvbpi.dcate_cd 
        WHERE 
            report.report_m_id = :reportMId 
            AND report.del_yn = '${YnFlag.Const.N}'
            AND ${QueryUtil.Constants.isExposeReview}
            AND tr.del_yn = '${YnFlag.Const.N}'
            AND tr.blind_yn = '${YnFlag.Const.N}'
            AND tr.exposure_yn = '${YnFlag.Const.Y}'
            AND tr.order_satisfaction = IF(:satisfaction = 0, tr.order_satisfaction, :satisfaction)        
    """, nativeQuery = true)
    @QueryHints(value = [QueryHint(name = org.hibernate.jpa.QueryHints.HINT_COMMENT,
                                   value = "$hintPrefix TbReviewReportRepository.findByReportMIdAndCatalogIdAndSatisfactionWithParentProd")])
    fun findByReportMIdAndCatalogIdAndSatisfactionWithParentProd(reportMId: Long,
                                                                 catalogId: Long,
                                                                 satisfaction: Int
    ): List<ReportedReview>

    @QueryHints(value = [QueryHint(name = org.hibernate.jpa.QueryHints.HINT_COMMENT,
                                   value = "$hintPrefix TbReviewReportRepository.findByReviewSeqAndDelYn")])
    fun findByReviewSeqAndDelYn(reviewSeq: BigInteger, delYn: String): List<TbReviewReport>
}