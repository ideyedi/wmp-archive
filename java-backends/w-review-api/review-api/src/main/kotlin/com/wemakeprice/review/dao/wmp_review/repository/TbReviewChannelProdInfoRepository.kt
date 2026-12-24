package com.wemakeprice.review.dao.wmp_review.repository

import com.wemakeprice.review.common.constants.CatalogExposureUnitType
import com.wemakeprice.review.common.constants.RestrictionDivision
import com.wemakeprice.review.common.constants.RestrictionKind
import com.wemakeprice.review.dao.wmp_review.entity.TbReviewChannelProdInfo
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
interface TbReviewChannelProdInfoRepository : JpaRepository<TbReviewChannelProdInfo, TbReviewChannelProdInfo.Companion.CompositeId> {
    @QueryHints(value = [QueryHint(name = org.hibernate.jpa.QueryHints.HINT_COMMENT,
                                   value = "$hintPrefix TbReviewChannelProdInfoRepository.findByProdNoAndReviewChannel")])
    fun findByProdNoAndReviewChannel(prodNo: BigInteger, reviewChannel: String): TbReviewChannelProdInfo?

    @Query("""
        SELECT COALESCE(SUM(trcpi.order_total_point) / SUM(trcpi.total_review_count), 0)
        FROM tb_review_channel_prod_info trcpi
        WHERE trcpi.prod_no = :prodNo
            AND trcpi.review_channel IN (:reviewChannel)
    """, nativeQuery = true)
    @QueryHints(value = [QueryHint(name = org.hibernate.jpa.QueryHints.HINT_COMMENT,
                                   value = "$hintPrefix TbReviewChannelProdInfoRepository.avgSatisfactionByProdNoAndReviewChannelIn")])
    fun avgSatisfactionByProdNoAndReviewChannelIn(prodNo: BigInteger, reviewChannel: List<String>): Float?

    @Query("""
        SELECT COALESCE(SUM(trcpi.total_review_count), 0) AS total_review_count
        FROM tb_review_channel_prod_info trcpi
        WHERE trcpi.prod_no = :prodNo
            AND trcpi.review_channel IN (:reviewChannel)
    """, nativeQuery = true)
    @QueryHints(value = [QueryHint(name = org.hibernate.jpa.QueryHints.HINT_COMMENT,
                                   value = "$hintPrefix TbReviewChannelProdInfoRepository.findReviewCountByProdNoAndReviewChannelIn")])
    fun findReviewCountByProdNoAndReviewChannelIn(prodNo: BigInteger, reviewChannel: List<String>): Long?

    @Query("""
        SELECT COALESCE(SUM(trcpi.photo_count), 0) AS photo_count  
        FROM tb_review_channel_prod_info trcpi
            INNER JOIN tb_view_basic_prod_info tvbpi ON trcpi.prod_no = tvbpi.prod_no
            LEFT JOIN tb_view_mng_restriction_info tvmri ON tvmri.restriction_division = '${RestrictionDivision.REVIEW}'
                AND tvmri.restriction_kind = '${RestrictionKind.DCATE_CD}' 
                AND tvmri.cate_cd = tvbpi.dcate_cd
        WHERE trcpi.prod_no = :prodNo
            AND ${QueryUtil.Constants.isExposeReview}
            AND trcpi.review_channel IN (:reviewChannel)
    """, nativeQuery = true)
    @QueryHints(value = [QueryHint(name = org.hibernate.jpa.QueryHints.HINT_COMMENT,
                                   value = "$hintPrefix TbReviewChannelProdInfoRepository.findPhotoCountByProdNoAndReviewChannelIn")])
    fun findPhotoCountByProdNoAndReviewChannelIn(prodNo: BigInteger, reviewChannel: List<String>): Long?

    @Query("""
        SELECT COALESCE(SUM(trcpi.order_total_point) / SUM(trcpi.total_review_count), 0)
        FROM tb_review_channel_prod_info trcpi
            INNER JOIN wmp_public.deal_prod dp ON trcpi.prod_no = dp.prod_no
                AND dp.use_yn = '${UpperYnFlag.Const.Y}'
            INNER JOIN tb_view_basic_prod_info tvbpi ON trcpi.prod_no = tvbpi.prod_no
                ${QueryUtil.Constants.dealOrCategoryTvbpiJoinCondition}
        WHERE dp.deal_no = :dealNo
            AND trcpi.review_channel IN (:reviewChannel)
    """, nativeQuery = true)
    @QueryHints(value = [QueryHint(name = org.hibernate.jpa.QueryHints.HINT_COMMENT,
                                   value = "$hintPrefix TbReviewChannelProdInfoRepository.avgSatisfactionByDealNoAndReviewChannelIn")])
    fun avgSatisfactionByDealNoAndReviewChannelIn(dealNo: BigInteger, reviewChannel: List<String>): Float

    @Query("""
        SELECT COALESCE(SUM(trcpi.order_total_point) / SUM(trcpi.total_review_count), 0)
        FROM tb_review_channel_prod_info trcpi
            INNER JOIN wsin_ctlg_buycdt_set_prod_mapping wcbspm ON trcpi.prod_no = wcbspm.prod_no
                AND wcbspm.use_yn = '${UpperYnFlag.Const.Y}'
                AND wcbspm.exposure_unit_type != '${CatalogExposureUnitType.PRODUCT}'
            INNER JOIN tb_view_basic_prod_info tvbpi ON trcpi.prod_no = tvbpi.prod_no
                ${QueryUtil.Constants.dealOrCategoryTvbpiJoinCondition}
        WHERE wcbspm.ctlg_seq = :catalogId
            AND trcpi.review_channel IN (:reviewChannel)
    """, nativeQuery = true)
    @QueryHints(value = [QueryHint(name = org.hibernate.jpa.QueryHints.HINT_COMMENT,
                                   value = "$hintPrefix TbReviewChannelProdInfoRepository.avgSatisfactionByCatalogIdAndReviewChannelIn")])
    fun avgSatisfactionByCatalogIdAndReviewChannelIn(catalogId: Long, reviewChannel: List<String>): Float

    @Query("""
        SELECT COALESCE(SUM(trcpi.total_review_count), 0)
        FROM tb_review_channel_prod_info trcpi
            INNER JOIN wmp_public.deal_prod dp ON trcpi.prod_no = dp.prod_no
                AND dp.use_yn = '${UpperYnFlag.Const.Y}'
            INNER JOIN tb_view_basic_prod_info tvbpi ON trcpi.prod_no = tvbpi.prod_no
                ${QueryUtil.Constants.dealOrCategoryTvbpiJoinCondition}
        WHERE dp.deal_no = :dealNo
            AND trcpi.review_channel IN (:reviewChannel)
    """, nativeQuery = true)
    @QueryHints(value = [QueryHint(name = org.hibernate.jpa.QueryHints.HINT_COMMENT,
                                   value = "$hintPrefix TbReviewChannelProdInfoRepository.sumReviewCountByDealNoAndReviewChannelIn")])
    fun sumReviewCountByDealNoAndReviewChannelIn(dealNo: BigInteger, reviewChannel: List<String>): Long

    @Query("""
        SELECT COALESCE(SUM(trcpi.total_review_count), 0)
        FROM tb_review_channel_prod_info trcpi
            INNER JOIN wsin_ctlg_buycdt_set_prod_mapping wcbspm ON trcpi.prod_no = wcbspm.prod_no
                AND wcbspm.use_yn = '${UpperYnFlag.Const.Y}'
                AND wcbspm.exposure_unit_type != '${CatalogExposureUnitType.PRODUCT}'
            INNER JOIN tb_view_basic_prod_info tvbpi ON trcpi.prod_no = tvbpi.prod_no
                ${QueryUtil.Constants.dealOrCategoryTvbpiJoinCondition}
        WHERE wcbspm.ctlg_seq = :catalogId
            AND trcpi.review_channel IN (:reviewChannel)
    """, nativeQuery = true)
    @QueryHints(value = [QueryHint(name = org.hibernate.jpa.QueryHints.HINT_COMMENT,
                                   value = "$hintPrefix TbReviewChannelProdInfoRepository.sumReviewCountByCatalogIdAndReviewChannelIn")])
    fun sumReviewCountByCatalogIdAndReviewChannelIn(catalogId: Long, reviewChannel: List<String>): Long

    @Query("""
        SELECT COALESCE(SUM(trcpi.photo_count), 0)
        FROM tb_review_channel_prod_info trcpi
            INNER JOIN wmp_public.deal_prod dp ON trcpi.prod_no = dp.prod_no
                AND dp.use_yn = '${UpperYnFlag.Const.Y}'
            INNER JOIN tb_view_basic_prod_info tvbpi ON trcpi.prod_no = tvbpi.prod_no
                ${QueryUtil.Constants.dealOrCategoryTvbpiJoinCondition}
            LEFT JOIN tb_view_mng_restriction_info tvmri ON tvmri.restriction_division = '${RestrictionDivision.REVIEW}'
                AND tvmri.restriction_kind = '${RestrictionKind.DCATE_CD}' 
                AND tvmri.cate_cd = tvbpi.dcate_cd
        WHERE dp.deal_no = :dealNo
            AND ${QueryUtil.Constants.isExposeReview}
            AND trcpi.review_channel IN (:reviewChannel)
    """, nativeQuery = true)
    @QueryHints(value = [QueryHint(name = org.hibernate.jpa.QueryHints.HINT_COMMENT,
                                   value = "$hintPrefix TbReviewChannelProdInfoRepository.sumPhotoCountByDealNoAndReviewChannelIn")])
    fun sumPhotoCountByDealNoAndReviewChannelIn(dealNo: BigInteger, reviewChannel: List<String>): Long

    @Query("""
        SELECT COALESCE(SUM(trcpi.photo_count), 0)
        FROM tb_review_channel_prod_info trcpi
            INNER JOIN wsin_ctlg_buycdt_set_prod_mapping wcbspm ON trcpi.prod_no = wcbspm.prod_no
                AND wcbspm.use_yn = '${UpperYnFlag.Const.Y}'
                AND wcbspm.exposure_unit_type != '${CatalogExposureUnitType.PRODUCT}'
            INNER JOIN tb_view_basic_prod_info tvbpi ON trcpi.prod_no = tvbpi.prod_no
                ${QueryUtil.Constants.dealOrCategoryTvbpiJoinCondition}
            LEFT JOIN tb_view_mng_restriction_info tvmri ON tvmri.restriction_division = '${RestrictionDivision.REVIEW}'
                AND tvmri.restriction_kind = '${RestrictionKind.DCATE_CD}' 
                AND tvmri.cate_cd = tvbpi.dcate_cd
        WHERE wcbspm.ctlg_seq = :catalogId
            AND ${QueryUtil.Constants.isExposeReview}
            AND trcpi.review_channel IN (:reviewChannel)
    """, nativeQuery = true)
    @QueryHints(value = [QueryHint(name = org.hibernate.jpa.QueryHints.HINT_COMMENT,
                                   value = "$hintPrefix TbReviewChannelProdInfoRepository.sumPhotoCountByCatalogIdAndReviewChannelIn")])
    fun sumPhotoCountByCatalogIdAndReviewChannelIn(catalogId: Long, reviewChannel: List<String>): Long
}
