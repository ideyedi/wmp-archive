package com.wemakeprice.review.lib

import com.wemakeprice.review.common.constants.*
import com.wemakeprice.review.common.enums.InspectionResult
import com.wemakeprice.review.common.enums.PreventReason
import com.wemakeprice.review.enums.ReviewChannel
import com.wemakeprice.review.enums.UpperYnFlag
import com.wemakeprice.review.enums.YnFlag

object QueryUtil {
    object Constants {
        const val hintPrefix = "review-api :"

        const val isExposeReview = """
'${ReviewExposeFlag.Expose}' = IF(tvbpi.review_disp IS NULL, 
UPPER(COALESCE(tvmri.use_yn, '${YnFlag.Const.N}')),
tvbpi.review_disp)"""

        const val isExposeReviewSns = """
!(COALESCE(tvbpi.review_disp, '${ReviewExposeFlag.Expose}') = '${ReviewExposeFlag.UnExpose}' 
OR COALESCE(tvmri.use_yn, '${ReviewExposeFlag.ExposeLowerCase}') = '${ReviewExposeFlag.UnExposeLowerCase}') """

        const val dealOrCategoryTvbpiJoinCondition = """
                AND tvbpi.prod_status = '${ProductStatus.ON_SALE}' 
                AND tvbpi.sale_status = '${SaleStatus.ON_SALE}'
                AND tvbpi.disp_yn != '${YnFlag.Const.N}'
                AND tvbpi.sale_end_dt > NOW()
        """

        const val dealOrCategoryTvbpiCondition = """
                tvbpi.prod_status = '${ProductStatus.ON_SALE}' 
                AND tvbpi.sale_status = '${SaleStatus.ON_SALE}'
                AND tvbpi.disp_yn != '${YnFlag.Const.N}'
                AND tvbpi.sale_end_dt > NOW()
        """

        const val dealOrCategoryProdJoinCondition = """
                AND prod.prod_status = '${ProductStatus.ON_SALE}'
                AND prod.disp_yn != '${YnFlag.Const.N}'
                AND prod.sale_end_dt > NOW()
        """

        const val tbReviewExposeCondition = """
                tr.blind_yn = '${YnFlag.Const.N}'
                AND tr.del_yn = '${YnFlag.Const.N}'
                AND tr.exposure_yn = '${YnFlag.Const.Y}'
        """

        const val tbReviewBestExposeCondition = """
                (
                    TRIM(tr.content) != '' 
                    AND tr.order_satisfaction >= 4 -- 별점 4.0 미만 리뷰 제외
                )
        """

        const val selectReviewInspectionOptionColumns = """
            (
                SELECT
                    CONCAT(
                        @org_opt_no \:= tegpo.org_opt_no
                        , @org_opt_title \:= tegpo.org_opt_title
                        , @opt_no \:= tegpo.opt_no
                    )
                FROM
                    tb_experience_group_prod_opt AS tegpo
                WHERE
                    tegpd.org_prod_no = tegpo.org_prod_no
                    AND tegpd.phase_no = tegpo.phase_no
                LIMIT
                    1
            ) AS tmp
            , @org_opt_no AS org_opt_no
            , @org_opt_title AS org_opt_title
            , @opt_no AS opt_no
        """

        const val selectCatalogProdWithCatalogParentProd = """
            SELECT wcbspm.prod_no AS prod_no
               FROM wsin_ctlg_buycdt_set_prod_mapping wcbspm 
                    INNER JOIN tb_view_basic_prod_info tvbpi ON wcbspm.prod_no = tvbpi.prod_no
                       $dealOrCategoryTvbpiJoinCondition
               WHERE wcbspm.ctlg_seq = :catalogId
                   AND wcbspm.use_yn = '${UpperYnFlag.Const.Y}'
                   AND wcbspm.exposure_unit_type != '${CatalogExposureUnitType.PRODUCT}'
    		   UNION
    		   SELECT tppm.parent_prod_no AS prod_no
               FROM wsin_ctlg_buycdt_set_prod_mapping wcbspm
                   INNER JOIN tb_view_basic_prod_info tvbpi ON wcbspm.prod_no = tvbpi.prod_no
                       $dealOrCategoryTvbpiJoinCondition
                   INNER JOIN tb_prod_parent_mapping tppm on tvbpi.prod_no = tppm.prod_no
               WHERE wcbspm.ctlg_seq = :catalogId
                   AND wcbspm.use_yn = '${UpperYnFlag.Const.Y}'
                   AND wcbspm.exposure_unit_type != '${CatalogExposureUnitType.PRODUCT}'
        """

        const val selectDealProdWithDealParentProd = """
            SELECT dp.prod_no AS prod_no
            FROM  wmp_public.deal_prod dp 
              INNER JOIN tb_view_basic_prod_info tvbpi ON dp.prod_no = tvbpi.prod_no 
              $dealOrCategoryTvbpiJoinCondition
            WHERE dp.deal_no = :dealNo
              AND dp.use_yn = '${UpperYnFlag.Const.Y}'
            UNION
            SELECT tppm.parent_prod_no AS prod_no
            FROM wmp_public.deal_prod dp 
              INNER JOIN tb_view_basic_prod_info tvbpi ON dp.prod_no = tvbpi.prod_no 
                $dealOrCategoryTvbpiJoinCondition
              INNER JOIN tb_prod_parent_mapping tppm ON tvbpi.prod_no = tppm.prod_no 
            WHERE dp.deal_no = :dealNo
              AND dp.use_yn = '${UpperYnFlag.Const.Y}'
        """

        const val selectProdWithParentProd = """
           SELECT :prodNo AS prod_no, :prodNo AS origin_prod_no
           UNION
           SELECT tppm.parent_prod_no AS prod_no, tppm.prod_no AS origin_prod_no
           FROM tb_prod_parent_mapping tppm
           WHERE tppm.prod_no = :prodNo
        """

        const val blacklistReasonCaseClause = """
            CASE tegr.transfer_result_cd
            WHEN '${PreventReason.Constants.NONE}' THEN '${PreventReason.Constants.NONE_REASON}'
            WHEN '${PreventReason.Constants.RELEASE}' THEN '${PreventReason.Constants.RELEASE_REASON}'
            WHEN '${PreventReason.Constants.UNREADABLE}' THEN '${PreventReason.Constants.UNREADABLE_REASON}'
            WHEN '${PreventReason.Constants.NEGATIVE}' THEN '${PreventReason.Constants.NEGATIVE_REASON}'
            WHEN '${PreventReason.Constants.IRRELEVANT}' THEN '${PreventReason.Constants.IRRELEVANT_REASON}'
            WHEN '${PreventReason.Constants.DUPLICATED}' THEN '${PreventReason.Constants.DUPLICATED_REASON}'
            WHEN '${PreventReason.Constants.NOT_ENOUGH}' THEN '${PreventReason.Constants.NOT_ENOUGH_REASON}'
            ELSE ''
            END
        """

        const val inspectionReasonCaseClause = """
            CASE tegp.inspection_result_cd
            WHEN '${InspectionResult.Constants.NONE}' THEN '${InspectionResult.Constants.NONE_REASON}'
            WHEN '${InspectionResult.Constants.ADULT}' THEN '${InspectionResult.Constants.ADULT_REASON}'
            WHEN '${InspectionResult.Constants.HEALTH_FOOD}' THEN '${InspectionResult.Constants.HEALTH_FOOD_REASON}'
            WHEN '${InspectionResult.Constants.UNEXPOSED}' THEN '${InspectionResult.Constants.UNEXPOSED_REASON}'
            WHEN '${InspectionResult.Constants.OUTRUN}' THEN '${InspectionResult.Constants.OUTRUN_REASON}'
            WHEN '${InspectionResult.Constants.ONLY_SATISFACTION_EXPOSED}' THEN '${InspectionResult.Constants.ONLY_SATISFACTION_EXPOSED_REASON}'
            ELSE ''
            END
        """

        fun getIsExposeReviewByAlias(productAlias: String, restrictionAlias: String) =
                """'${ReviewExposeFlag.Expose}' = IF($productAlias.review_disp IS NULL, 
UPPER(COALESCE($restrictionAlias.use_yn, '${YnFlag.Const.N}')),
$productAlias.review_disp)"""

        fun getIsExposeReviewByAliasSns(productAlias: String, restrictionAlias: String) =
                """ !(COALESCE($productAlias.review_disp, '${ReviewExposeFlag.Expose}') = '${ReviewExposeFlag.UnExpose}' 
OR COALESCE($restrictionAlias.use_yn, '${ReviewExposeFlag.ExposeLowerCase}') = '${ReviewExposeFlag.UnExposeLowerCase}') """   // 상품.리뷰노출여부, 카테고리.리뷰노출여부 둘중 하나라도 비노출이면 비노출

        fun getIsExposeReviewByAliasSubQuery(productAlias: String) =
                """'${ReviewExposeFlag.Expose}' = COALESCE($productAlias.review_disp, UPPER(COALESCE((
                    SELECT
                        tvmri.use_yn
                    FROM
                        tb_view_mng_restriction_info AS tvmri
                    WHERE
                        $productAlias.dcate_cd = tvmri.cate_cd
                        AND tvmri.restriction_division = '${RestrictionDivision.REVIEW}'
                        AND tvmri.restriction_kind = '${RestrictionKind.DCATE_CD}'
        ), '${YnFlag.Const.N}')))"""
    }

    fun getReviewChannelEqualClause(reviewAlias: String) =
            " AND COALESCE($reviewAlias.review_channel, '${ReviewChannel.Constants.WMP}') = :reviewChannel "
}