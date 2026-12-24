package com.wemakeprice.review.dao.wmp_review.repository

import com.wemakeprice.review.api.product.dto.ProdReviewSummaryInfoInterface
import com.wemakeprice.review.common.constants.CatalogExposureUnitType
import com.wemakeprice.review.common.constants.RestrictionDivision
import com.wemakeprice.review.common.constants.RestrictionKind
import com.wemakeprice.review.dao.wmp_review.entity.TbReviewProdInfo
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
interface TbReviewProdInfoRepository : JpaRepository<TbReviewProdInfo, BigInteger> {
    @QueryHints(value = [QueryHint(name = org.hibernate.jpa.QueryHints.HINT_COMMENT,
                                   value = "$hintPrefix TbReviewProdInfoRepository.findByProdNoIn")])
    fun findByProdNoIn(prodNoList: List<BigInteger>): List<TbReviewProdInfo>

    @QueryHints(value = [QueryHint(name = org.hibernate.jpa.QueryHints.HINT_COMMENT,
                                   value = "$hintPrefix TbReviewProdInfoRepository.findByProdNo")])
    fun findByProdNo(prodNo: BigInteger): TbReviewProdInfo?


    // TODO : 부모상품 매핑되어 계산된 컬럼 말고 원상품 컬럼으로 변경 필요
    @Query("""
        SELECT COALESCE(order_total_point / total_review_count, 0)
        FROM tb_review_prod_info
        WHERE prod_no = :prodNo
    """, nativeQuery = true)
    @QueryHints(value = [QueryHint(name = org.hibernate.jpa.QueryHints.HINT_COMMENT,
                                   value = "$hintPrefix TbReviewProdInfoRepository.avgSatisfactionByProdNo")])
    fun avgSatisfactionByProdNo(prodNo: BigInteger): Float?

    // TODO : 부모상품 매핑되어 계산된 컬럼 말고 원상품 컬럼으로 변경 필요
    @Query("""
        SELECT trpi.total_review_count
        FROM tb_review_prod_info trpi
        WHERE trpi.prod_no = :prodNo
    """, nativeQuery = true)
    @QueryHints(value = [QueryHint(name = org.hibernate.jpa.QueryHints.HINT_COMMENT,
                                   value = "$hintPrefix TbReviewProdInfoRepository.findReviewCountByProdNo")])
    fun findReviewCountByProdNo(prodNo: BigInteger): Long?

    @Query("""
        SELECT trpi.origin_total_review_count
        FROM tb_review_prod_info trpi
        WHERE trpi.prod_no = :prodNo
    """, nativeQuery = true)
    @QueryHints(value = [QueryHint(name = org.hibernate.jpa.QueryHints.HINT_COMMENT,
                                   value = "$hintPrefix TbReviewProdInfoRepository.findOriginTotalReviewCountByProdNo")])
    fun findOriginTotalReviewCountByProdNo(prodNo: BigInteger): Long?

    // TODO : 부모상품 매핑되어 계산된 컬럼 말고 원상품 컬럼으로 변경 필요
    @Query("""
        SELECT trpi.photo_count
        FROM tb_review_prod_info trpi
            INNER JOIN tb_view_basic_prod_info tvbpi ON trpi.prod_no = tvbpi.prod_no
            LEFT JOIN tb_view_mng_restriction_info tvmri ON tvmri.restriction_division = '${RestrictionDivision.REVIEW}'
                AND tvmri.restriction_kind = '${RestrictionKind.DCATE_CD}' 
                AND tvmri.cate_cd = tvbpi.dcate_cd
        WHERE trpi.prod_no = :prodNo
            AND ${QueryUtil.Constants.isExposeReview}
    """, nativeQuery = true)
    @QueryHints(value = [QueryHint(name = org.hibernate.jpa.QueryHints.HINT_COMMENT,
                                   value = "$hintPrefix TbReviewProdInfoRepository.findPhotoCountByProdNo")])
    fun findPhotoCountByProdNo(prodNo: BigInteger): Long?

    // TODO : 부모상품 매핑되어 계산된 컬럼 말고 원상품 컬럼으로 변경 필요
    @Query("""
        SELECT COALESCE(SUM(trpi.order_total_point) / SUM(trpi.total_review_count), 0)
        FROM tb_review_prod_info trpi
            INNER JOIN wmp_public.deal_prod dp ON trpi.prod_no = dp.prod_no
                AND dp.use_yn = '${UpperYnFlag.Const.Y}'
            INNER JOIN tb_view_basic_prod_info tvbpi ON trpi.prod_no = tvbpi.prod_no
                ${QueryUtil.Constants.dealOrCategoryTvbpiJoinCondition}
        WHERE dp.deal_no = :dealNo
    """, nativeQuery = true)
    @QueryHints(value = [QueryHint(name = org.hibernate.jpa.QueryHints.HINT_COMMENT,
                                   value = "$hintPrefix TbReviewProdInfoRepository.avgSatisfactionByDealNo")])
    fun avgSatisfactionByDealNo(dealNo: BigInteger): Float

    @Query("""
        SELECT COALESCE(SUM(trpi.origin_order_total_point) / SUM(trpi.origin_total_review_count), 0)
        FROM tb_review_prod_info trpi
            INNER JOIN (${QueryUtil.Constants.selectDealProdWithDealParentProd}) prod_list on trpi.prod_no = prod_list.prod_no
    """, nativeQuery = true)
    @QueryHints(value = [QueryHint(name = org.hibernate.jpa.QueryHints.HINT_COMMENT,
                                   value = "$hintPrefix TbReviewProdInfoRepository.avgOriginSatisfactionByDealNoWithParentProd")])
    fun avgOriginSatisfactionByDealNoWithParentProd(dealNo: BigInteger): Float


    // TODO : 부모상품 매핑되어 계산된 컬럼 말고 원상품 컬럼으로 변경 필요
    @Query("""
        SELECT COALESCE(SUM(trpi.order_total_point) / SUM(trpi.total_review_count), 0)
        FROM tb_review_prod_info trpi
            INNER JOIN wsin_ctlg_buycdt_set_prod_mapping wcbspm ON trpi.prod_no = wcbspm.prod_no
                AND wcbspm.use_yn = '${UpperYnFlag.Const.Y}'
                AND wcbspm.exposure_unit_type != '${CatalogExposureUnitType.PRODUCT}'
            INNER JOIN tb_view_basic_prod_info tvbpi ON trpi.prod_no = tvbpi.prod_no
                ${QueryUtil.Constants.dealOrCategoryTvbpiJoinCondition}
        WHERE wcbspm.ctlg_seq = :catalogId
    """, nativeQuery = true)
    @QueryHints(value = [QueryHint(name = org.hibernate.jpa.QueryHints.HINT_COMMENT,
                                   value = "$hintPrefix TbReviewProdInfoRepository.avgSatisfactionByCatalogId")])
    fun avgSatisfactionByCatalogId(catalogId: Long): Float

    @Query("""
        SELECT COALESCE(SUM(trpi.origin_order_total_point) / SUM(trpi.origin_total_review_count), 0)
        FROM tb_review_prod_info trpi
            INNER JOIN (${QueryUtil.Constants.selectCatalogProdWithCatalogParentProd}) prod_list on trpi.prod_no = prod_list.prod_no
    """, nativeQuery = true)
    @QueryHints(value = [QueryHint(name = org.hibernate.jpa.QueryHints.HINT_COMMENT,
                                   value = "$hintPrefix TbReviewProdInfoRepository.avgOriginSatisfactionByCatalogIdWithParentProd")])
    fun avgOriginSatisfactionByCatalogIdWithParentProd(catalogId: Long): Float


    // TODO : 부모상품 매핑되어 계산된 컬럼 말고 원상품 컬럼으로 변경 필요
    @Query("""
        SELECT COALESCE(SUM(trpi.total_review_count), 0)
        FROM tb_review_prod_info trpi
            INNER JOIN wmp_public.deal_prod dp ON trpi.prod_no = dp.prod_no
                AND dp.use_yn = '${UpperYnFlag.Const.Y}'
            INNER JOIN tb_view_basic_prod_info tvbpi ON trpi.prod_no = tvbpi.prod_no
                ${QueryUtil.Constants.dealOrCategoryTvbpiJoinCondition}
        WHERE dp.deal_no = :dealNo
    """, nativeQuery = true)
    @QueryHints(value = [QueryHint(name = org.hibernate.jpa.QueryHints.HINT_COMMENT,
                                   value = "$hintPrefix TbReviewProdInfoRepository.sumReviewCountByDealNo")])
    fun sumReviewCountByDealNo(dealNo: BigInteger): Long

    @Query("""
        SELECT COALESCE(SUM(trpi.origin_total_review_count), 0)
        FROM tb_review_prod_info trpi
            INNER JOIN wmp_public.deal_prod dp ON trpi.prod_no = dp.prod_no
                AND dp.use_yn = '${UpperYnFlag.Const.Y}'
            INNER JOIN tb_view_basic_prod_info tvbpi ON trpi.prod_no = tvbpi.prod_no
                ${QueryUtil.Constants.dealOrCategoryTvbpiJoinCondition}
        WHERE dp.deal_no = :dealNo
    """, nativeQuery = true)
    @QueryHints(value = [QueryHint(name = org.hibernate.jpa.QueryHints.HINT_COMMENT,
                                   value = "$hintPrefix TbReviewProdInfoRepository.sumOriginReviewCountByDealNo")])
    fun sumOriginReviewCountByDealNo(dealNo: BigInteger): Long

    @Query("""
        SELECT COALESCE(SUM(trpi.origin_total_review_count), 0)
        FROM tb_review_prod_info trpi
            INNER JOIN (${QueryUtil.Constants.selectDealProdWithDealParentProd}) prod_list on trpi.prod_no = prod_list.prod_no
    """, nativeQuery = true)
    @QueryHints(value = [QueryHint(name = org.hibernate.jpa.QueryHints.HINT_COMMENT,
                                   value = "$hintPrefix TbReviewProdInfoRepository.sumOriginReviewCountByDealNoWithParentProd")])
    fun sumOriginReviewCountByDealNoWithParentProd(dealNo: BigInteger): Long

    // TODO : 부모상품 매핑되어 계산된 컬럼 말고 원상품 컬럼으로 변경 필요
    @Query("""
        SELECT COALESCE(SUM(trpi.total_review_count), 0)
        FROM tb_review_prod_info trpi
            INNER JOIN wsin_ctlg_buycdt_set_prod_mapping wcbspm ON trpi.prod_no = wcbspm.prod_no
                AND wcbspm.use_yn = '${UpperYnFlag.Const.Y}'
                AND wcbspm.exposure_unit_type != '${CatalogExposureUnitType.PRODUCT}'
            INNER JOIN tb_view_basic_prod_info tvbpi ON trpi.prod_no = tvbpi.prod_no
                ${QueryUtil.Constants.dealOrCategoryTvbpiJoinCondition}
        WHERE wcbspm.ctlg_seq = :catalogId
    """, nativeQuery = true)
    @QueryHints(value = [QueryHint(name = org.hibernate.jpa.QueryHints.HINT_COMMENT,
                                   value = "$hintPrefix TbReviewProdInfoRepository.sumReviewCountByCatalogId")])
    fun sumReviewCountByCatalogId(catalogId: Long): Long

    @Query("""
        SELECT COALESCE(SUM(trpi.origin_total_review_count), 0)
        FROM tb_review_prod_info trpi
            INNER JOIN wsin_ctlg_buycdt_set_prod_mapping wcbspm ON trpi.prod_no = wcbspm.prod_no
                AND wcbspm.use_yn = '${UpperYnFlag.Const.Y}'
                AND wcbspm.exposure_unit_type != '${CatalogExposureUnitType.PRODUCT}'
            INNER JOIN tb_view_basic_prod_info tvbpi ON trpi.prod_no = tvbpi.prod_no
                ${QueryUtil.Constants.dealOrCategoryTvbpiJoinCondition}
        WHERE wcbspm.ctlg_seq = :catalogId
    """, nativeQuery = true)
    @QueryHints(value = [QueryHint(name = org.hibernate.jpa.QueryHints.HINT_COMMENT,
                                   value = "$hintPrefix TbReviewProdInfoRepository.sumOriginReviewCountByCatalogId")])
    fun sumOriginReviewCountByCatalogId(catalogId: Long): Long

    @Query("""
        SELECT COALESCE(SUM(trpi.origin_total_review_count), 0)
        FROM tb_review_prod_info trpi
            INNER JOIN (${QueryUtil.Constants.selectCatalogProdWithCatalogParentProd}) prod_list on trpi.prod_no = prod_list.prod_no
    """, nativeQuery = true)
    @QueryHints(value = [QueryHint(name = org.hibernate.jpa.QueryHints.HINT_COMMENT,
                                   value = "$hintPrefix TbReviewProdInfoRepository.sumOriginReviewCountByCatalogIdWithParentProd")])
    fun sumOriginReviewCountByCatalogIdWithParentProd(catalogId: Long): Long

    // TODO : 부모상품 매핑되어 계산된 컬럼 말고 원상품 컬럼으로 변경 필요
    @Query("""
        SELECT COALESCE(SUM(trpi.photo_count), 0)
        FROM tb_review_prod_info trpi
            INNER JOIN wmp_public.deal_prod dp ON trpi.prod_no = dp.prod_no
                AND dp.use_yn = '${UpperYnFlag.Const.Y}'
            INNER JOIN tb_view_basic_prod_info tvbpi ON trpi.prod_no = tvbpi.prod_no
                ${QueryUtil.Constants.dealOrCategoryTvbpiJoinCondition}
            LEFT JOIN tb_view_mng_restriction_info tvmri ON tvmri.restriction_division = '${RestrictionDivision.REVIEW}'
                AND tvmri.restriction_kind = '${RestrictionKind.DCATE_CD}' 
                AND tvmri.cate_cd = tvbpi.dcate_cd
        WHERE dp.deal_no = :dealNo
            AND ${QueryUtil.Constants.isExposeReview}
    """, nativeQuery = true)
    @QueryHints(value = [QueryHint(name = org.hibernate.jpa.QueryHints.HINT_COMMENT,
                                   value = "$hintPrefix TbReviewProdInfoRepository.sumPhotoCountByDealNo")])
    fun sumPhotoCountByDealNo(dealNo: BigInteger): Long

    @Query("""    
        SELECT COALESCE(SUM(trpi.origin_photo_count), 0)
        FROM tb_review_prod_info trpi
            INNER JOIN (${QueryUtil.Constants.selectDealProdWithDealParentProd}) prod_list ON trpi.prod_no = prod_list.prod_no
            INNER JOIN tb_view_basic_prod_info tvbpi ON trpi.prod_no = tvbpi.prod_no
            LEFT JOIN tb_view_mng_restriction_info tvmri ON tvmri.restriction_division = '${RestrictionDivision.REVIEW}'
                AND tvmri.restriction_kind = '${RestrictionKind.DCATE_CD}' 
                AND tvmri.cate_cd = tvbpi.dcate_cd
        WHERE ${QueryUtil.Constants.isExposeReview}
    """, nativeQuery = true)
    @QueryHints(value = [QueryHint(name = org.hibernate.jpa.QueryHints.HINT_COMMENT,
                                   value = "$hintPrefix TbReviewProdInfoRepository.sumOriginPhotoCountByDealNoWithParentProd")])
    fun sumOriginPhotoCountByDealNoWithParentProd(dealNo: BigInteger): Long

    // TODO : 부모상품 매핑되어 계산된 컬럼 말고 원상품 컬럼으로 변경 필요
    @Query("""
        SELECT COALESCE(SUM(trpi.photo_count), 0)
        FROM tb_review_prod_info trpi
            INNER JOIN wsin_ctlg_buycdt_set_prod_mapping wcbspm ON trpi.prod_no = wcbspm.prod_no
                AND wcbspm.use_yn = '${UpperYnFlag.Const.Y}'
                AND wcbspm.exposure_unit_type != '${CatalogExposureUnitType.PRODUCT}'
            INNER JOIN tb_view_basic_prod_info tvbpi ON trpi.prod_no = tvbpi.prod_no
                ${QueryUtil.Constants.dealOrCategoryTvbpiJoinCondition}
            LEFT JOIN tb_view_mng_restriction_info tvmri ON tvmri.restriction_division = '${RestrictionDivision.REVIEW}'
                AND tvmri.restriction_kind = '${RestrictionKind.DCATE_CD}' 
                AND tvmri.cate_cd = tvbpi.dcate_cd
        WHERE wcbspm.ctlg_seq = :catalogId
            AND ${QueryUtil.Constants.isExposeReview}
    """, nativeQuery = true)
    @QueryHints(value = [QueryHint(name = org.hibernate.jpa.QueryHints.HINT_COMMENT,
                                   value = "$hintPrefix TbReviewProdInfoRepository.sumPhotoCountByCatalogId")])
    fun sumPhotoCountByCatalogId(catalogId: Long): Long

    @Query("""
        SELECT COALESCE(SUM(trpi.origin_photo_count), 0)
        FROM tb_review_prod_info trpi
            INNER JOIN (${QueryUtil.Constants.selectCatalogProdWithCatalogParentProd}) prod_list ON trpi.prod_no = prod_list.prod_no
            INNER JOIN tb_view_basic_prod_info tvbpi ON trpi.prod_no = tvbpi.prod_no
            LEFT JOIN tb_view_mng_restriction_info tvmri ON tvmri.restriction_division = '${RestrictionDivision.REVIEW}'
                AND tvmri.restriction_kind = '${RestrictionKind.DCATE_CD}' 
                AND tvmri.cate_cd = tvbpi.dcate_cd
        WHERE ${QueryUtil.Constants.isExposeReview}
    """, nativeQuery = true)
    @QueryHints(value = [QueryHint(name = org.hibernate.jpa.QueryHints.HINT_COMMENT,
                                   value = "$hintPrefix TbReviewProdInfoRepository.sumOriginPhotoCountByCatalogIdWithParentProd")])
    fun sumOriginPhotoCountByCatalogIdWithParentProd(catalogId: Long): Long

    // TODO : 부모상품 매핑되어 계산된 컬럼 말고 원상품 컬럼으로 변경 필요
    @Query("""
        SELECT 
            dp.prod_no AS prodNo,
            COALESCE((trpi.order_total_point/trpi.total_review_count), 0) AS satisfactionRate,
            COALESCE(trpi.total_review_count,0) AS reviewCount
		FROM wmp_public.deal_prod dp
            INNER JOIN wmp_public.prod prod ON dp.prod_no = prod.prod_no
                ${QueryUtil.Constants.dealOrCategoryProdJoinCondition}
		    LEFT OUTER JOIN tb_review_prod_info trpi ON trpi.prod_no = prod.prod_no
                AND trpi.del_yn = '${YnFlag.Const.N}'
			WHERE dp.deal_no = :dealNo
		        AND dp.use_yn = '${UpperYnFlag.Const.Y}'
    """, nativeQuery = true)
    @QueryHints(value = [QueryHint(name = org.hibernate.jpa.QueryHints.HINT_COMMENT,
                                   value = "$hintPrefix TbReviewProdInfoRepository.findListByDealNo")])
    fun findListByDealNo(dealNo: BigInteger): List<ProdReviewSummaryInfoInterface>?
}