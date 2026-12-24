package com.wemakeprice.review.dao.wmp_review.repository

import com.wemakeprice.review.api.product.dto.ReviewSumByProductNo
import com.wemakeprice.review.api.survey.dto.SurveyTypes
import com.wemakeprice.review.common.constants.*
import com.wemakeprice.review.common.db.SqlQueryWithEm
import com.wemakeprice.review.common.enums.Review20SortType
import com.wemakeprice.review.common.enums.Review20ViewScoreType
import com.wemakeprice.review.common.enums.ReviewSnsSortType
import com.wemakeprice.review.dao.wmp_review.entity.TbReview
import com.wemakeprice.review.dao.wmp_review.entity.custom.*
import com.wemakeprice.review.enums.ReviewChannel
import com.wemakeprice.review.enums.UpperYnFlag
import com.wemakeprice.review.enums.YnFlag
import com.wemakeprice.review.lib.PaginationUtil
import com.wemakeprice.review.lib.ProductUtil
import com.wemakeprice.review.lib.QueryUtil
import com.wemakeprice.review.lib.QueryUtil.Constants.hintPrefix
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.data.jpa.repository.QueryHints
import org.springframework.stereotype.Repository
import java.math.BigInteger
import java.time.LocalDate
import java.util.*
import javax.persistence.EntityManager
import javax.persistence.PersistenceContext
import javax.persistence.QueryHint

@Repository
interface TbReviewRepository : JpaRepository<TbReview, BigInteger>, TbReviewRepositoryCustom, ReviewEmRepository {
    @QueryHints(value = [QueryHint(name = org.hibernate.jpa.QueryHints.HINT_COMMENT,
                                   value = "$hintPrefix TbReviewRepository.findByReviewSeq")])
    fun findByReviewSeq(reviewSeq: BigInteger): TbReview?

    @QueryHints(value = [QueryHint(name = org.hibernate.jpa.QueryHints.HINT_COMMENT,
                                   value = "$hintPrefix TbReviewRepository.findByReviewSeqAndReviewMIdAndDelYn")])
    fun findByReviewSeqAndReviewMIdAndDelYn(reviewSeq: BigInteger, reviewMId: Long, delYn: String): TbReview?

    @QueryHints(value = [QueryHint(name = org.hibernate.jpa.QueryHints.HINT_COMMENT,
                                   value = "$hintPrefix TbReviewRepository.findByReviewSeqAndReviewMId")])
    fun findByReviewSeqAndReviewMId(reviewSeq: BigInteger, reviewMId: Long): TbReview?

    @QueryHints(value = [QueryHint(name = org.hibernate.jpa.QueryHints.HINT_COMMENT,
                                   value = "$hintPrefix TbReviewRepository.findByOrderOptNo")])
    fun findByOrderOptNo(orderOptNo: BigInteger?): TbReview?

    @Query("""
        SELECT tr
        FROM TbReview tr
        WHERE tr.reviewSeq = :reviewSeq
            AND tr.exposureYn = '${YnFlag.Const.Y}'
            AND tr.blindYn = '${YnFlag.Const.N}'
            AND tr.delYn = '${YnFlag.Const.N}'
    """)
    @QueryHints(value = [QueryHint(name = org.hibernate.jpa.QueryHints.HINT_COMMENT,
                                   value = "$hintPrefix TbReviewRepository.findExposingByReviewSeq")])
    fun findExposingByReviewSeq(reviewSeq: BigInteger): TbReview?

    @Query("""
        SELECT COUNT(1)
        FROM tb_review tr
        WHERE tr.prod_no = :prodNo
            AND tr.exposure_yn = '${YnFlag.Const.Y}'
            AND tr.blind_yn = '${YnFlag.Const.N}'
            AND tr.del_yn = '${YnFlag.Const.N}'
            AND tr.order_satisfaction = :satisfaction
    """, nativeQuery = true)
    @QueryHints(value = [QueryHint(name = org.hibernate.jpa.QueryHints.HINT_COMMENT,
                                   value = "$hintPrefix TbReviewRepository.countExposingReviewByProdNo")])
    fun countExposingReviewByProdNo(prodNo: BigInteger, satisfaction: Int): Long

    @Query("""
        SELECT COUNT(1)
        FROM 
            tb_review AS tr
        INNER JOIN ( SELECT :prodNo AS prod_no
                     UNION
                     SELECT tppm.parent_prod_no AS prod_no 
                     FROM tb_prod_parent_mapping tppm
                     WHERE tppm.prod_no = :prodNo) prod_list ON tr.prod_no = prod_list.prod_no
        WHERE tr.exposure_yn = '${YnFlag.Const.Y}'
            AND tr.blind_yn = '${YnFlag.Const.N}'
            AND tr.del_yn = '${YnFlag.Const.N}'
            AND tr.order_satisfaction = :satisfaction
    """, nativeQuery = true)
    @QueryHints(value = [QueryHint(name = org.hibernate.jpa.QueryHints.HINT_COMMENT,
                                   value = "$hintPrefix TbReviewRepository.countExposingReviewByProdNoWithParentProd")])
    fun countExposingReviewByProdNoWithParentProd(prodNo: BigInteger, satisfaction: Int): Long

    @Query("""
        SELECT COUNT(1)
        FROM tb_review tr 
            INNER JOIN wmp_public.deal_prod dp ON tr.prod_no = dp.prod_no
                AND dp.use_yn = '${UpperYnFlag.Const.Y}'
            INNER JOIN tb_view_basic_prod_info tvbpi ON tr.prod_no = tvbpi.prod_no
                ${QueryUtil.Constants.dealOrCategoryTvbpiJoinCondition}
        WHERE dp.deal_no = :dealNo
            AND tr.exposure_yn = '${YnFlag.Const.Y}'
            AND tr.blind_yn = '${YnFlag.Const.N}'
            AND tr.del_yn = '${YnFlag.Const.N}'
            AND tr.order_satisfaction = :satisfaction
    """, nativeQuery = true)
    @QueryHints(value = [QueryHint(name = org.hibernate.jpa.QueryHints.HINT_COMMENT,
                                   value = "TbReviewRepository.countExposingReviewByDealNo")])
    fun countExposingReviewByDealNo(dealNo: BigInteger, satisfaction: Int): Long

    @Query("""
        SELECT COUNT(1)   
        FROM (${QueryUtil.Constants.selectDealProdWithDealParentProd}) prod_list
        INNER JOIN tb_review tr ON prod_list.prod_no = tr.prod_no
            AND tr.exposure_yn = '${YnFlag.Const.Y}'
            AND tr.blind_yn = '${YnFlag.Const.N}'
            AND tr.del_yn = '${YnFlag.Const.N}'
            AND tr.order_satisfaction = :satisfaction
    """, nativeQuery = true)
    @QueryHints(value = [QueryHint(name = org.hibernate.jpa.QueryHints.HINT_COMMENT,
                                   value = "TbReviewRepository.countExposingReviewByDealNoWithParentProd")])
    fun countExposingReviewByDealNoWithParentProd(dealNo: BigInteger, satisfaction: Int): Long

    @Query("""
        SELECT COUNT(1)
        FROM tb_review tr 
            INNER JOIN wsin_ctlg_buycdt_set_prod_mapping wcbspm ON tr.prod_no = wcbspm.prod_no
                AND wcbspm.use_yn = '${UpperYnFlag.Const.Y}'
                AND wcbspm.exposure_unit_type != '${CatalogExposureUnitType.PRODUCT}'
            INNER JOIN tb_view_basic_prod_info tvbpi ON tr.prod_no = tvbpi.prod_no
                ${QueryUtil.Constants.dealOrCategoryTvbpiJoinCondition}
        WHERE wcbspm.ctlg_seq = :catalogId
            AND tr.exposure_yn = '${YnFlag.Const.Y}'
            AND tr.blind_yn = '${YnFlag.Const.N}'
            AND tr.del_yn = '${YnFlag.Const.N}'
            AND tr.order_satisfaction = :satisfaction
    """, nativeQuery = true)
    @QueryHints(value = [QueryHint(name = org.hibernate.jpa.QueryHints.HINT_COMMENT,
                                   value = "TbReviewRepository.countExposingReviewByCatalogId")])
    fun countExposingReviewByCatalogId(catalogId: Long, satisfaction: Int): Long

    @Query("""
       SELECT COUNT(1)
       FROM (${QueryUtil.Constants.selectCatalogProdWithCatalogParentProd}) prod_list
       INNER JOIN tb_review tr on prod_list.prod_no = tr.prod_no
         AND tr.exposure_yn = '${YnFlag.Const.Y}'
         AND tr.blind_yn = '${YnFlag.Const.N}'
         AND tr.del_yn = '${YnFlag.Const.N}'
         AND tr.order_satisfaction = :satisfaction 
    """, nativeQuery = true)
    @QueryHints(value = [QueryHint(name = org.hibernate.jpa.QueryHints.HINT_COMMENT,
                                   value = "TbReviewRepository.countExposingReviewByCatalogIdWithParentProd")])
    fun countExposingReviewByCatalogIdWithParentProd(catalogId: Long, satisfaction: Int): Long

    @QueryHints(value = [QueryHint(name = org.hibernate.jpa.QueryHints.HINT_COMMENT,
                                   value = "$hintPrefix TbReviewRepository.findByReviewMIdAndDelYn")])
    fun findByReviewMIdAndDelYn(mId: Long, delYn: String): List<TbReview>

    @Query(value = """
        SELECT COUNT(tvosi)
        FROM TbViewOrderShippingInfo tvosi
            LEFT OUTER JOIN TbReview tr
                ON tvosi.orderOptNo = tr.orderOptNo 
        WHERE tr.orderOptNo IS NULL
            AND (tvosi.unreceivedReplyYn IS NULL OR tvosi.unreceivedReplyYn = '${YnFlag.Const.Y}')
            AND tvosi.shippingCode = '${ShippingCode.COMPLETE}'
            AND tvosi.claimInProgressYn = '${YnFlag.Const.N}'
            AND tvosi.orderOptQty > tvosi.claimOptQty
            AND tvosi.orderMId = :mId 
    """)
    @QueryHints(value = [QueryHint(name = org.hibernate.jpa.QueryHints.HINT_COMMENT,
                                   value = "$hintPrefix TbReviewRepository.countWritableReviewByMId")])
    fun countWritableReviewByMId(mId: Long): Long

    @Query(value = """
        SELECT COUNT(tvosi)
        FROM TbViewOrderShippingInfo tvosi
            LEFT OUTER JOIN TbReview tr
                ON tvosi.orderOptNo = tr.orderOptNo 
        WHERE tr.orderOptNo IS NULL
            AND (tvosi.unreceivedReplyYn IS NULL OR tvosi.unreceivedReplyYn = '${YnFlag.Const.Y}')
            AND tvosi.shippingCode = '${ShippingCode.COMPLETE}'
            AND tvosi.claimInProgressYn = '${YnFlag.Const.N}'
            AND tvosi.orderOptQty > tvosi.claimOptQty
            AND tvosi.orderMId = :mId 
            AND tvosi.orderDt >= :startDate
            AND tvosi.orderDt <= :endDate
    """)
    @QueryHints(value = [QueryHint(name = org.hibernate.jpa.QueryHints.HINT_COMMENT,
                                   value = "$hintPrefix TbReviewRepository.countWritableReviewByMIdAndOrderDt")])
    fun countWritableReviewByMIdAndOrderDt(mId: Long, startDate: Date, endDate: Date): Long

    @Query("""
        SELECT 
            COUNT(tr.prod_no) AS reviewCount,
            COALESCE(SUM(tr.attach_count), 0) AS attachFile,
            COALESCE(SUM(tr.ship_satisfaction), 0) AS shipSatisfaction,
            COALESCE(SUM(tr.order_satisfaction), 0) AS orderSatisfaction,
            COALESCE(SUM(tr.total_satisfaction), 0) AS totalSatisfaction,
            COALESCE(SUM(tr.score), 0.0) AS totalScore,
            COALESCE(SUM(tr.attach_vod_count), 0) AS attachVodFile
        FROM
            tb_review AS tr
        WHERE
            tr.prod_no = :prodNo
            AND tr.exposure_yn = '${YnFlag.Const.Y}'
            AND tr.blind_yn = '${YnFlag.Const.N}'
            AND tr.del_yn = '${YnFlag.Const.N}'
    """, nativeQuery = true)
    @QueryHints(value = [QueryHint(name = org.hibernate.jpa.QueryHints.HINT_COMMENT,
                                   value = "$hintPrefix TbReviewRepository.findSumByProdNo")])
    fun findSumByProdNo(prodNo: BigInteger): ReviewSumByProductNo

    @Query("""
        SELECT 
            COUNT(tr.prod_no) AS reviewCount,
            COALESCE(SUM(tr.attach_count), 0) AS attachFile,
            COALESCE(SUM(tr.ship_satisfaction), 0) AS shipSatisfaction,
            COALESCE(SUM(tr.order_satisfaction), 0) AS orderSatisfaction,
            COALESCE(SUM(tr.total_satisfaction), 0) AS totalSatisfaction,
            COALESCE(SUM(tr.score), 0.0) AS totalScore,
            COALESCE(SUM(tr.attach_vod_count), 0) AS attachVodFile
        FROM
            tb_review AS tr
        INNER JOIN ( SELECT :prodNo AS prod_no
                     UNION
                     SELECT tppm.parent_prod_no AS prod_no 
                     FROM tb_prod_parent_mapping tppm
                     WHERE tppm.prod_no = :prodNo) prod_list ON tr.prod_no = prod_list.prod_no
        WHERE tr.exposure_yn = '${YnFlag.Const.Y}'
          AND tr.blind_yn = '${YnFlag.Const.N}'
          AND tr.del_yn = '${YnFlag.Const.N}'
    """, nativeQuery = true)
    @QueryHints(value = [QueryHint(name = org.hibernate.jpa.QueryHints.HINT_COMMENT,
                                   value = "$hintPrefix TbReviewRepository.findSumByProdNoWithParentProd")])
    fun findSumByProdNoWithParentProd(prodNo: BigInteger): ReviewSumByProductNo

    @Query("""
        SELECT 
            COUNT(tr.prod_no) AS reviewCount,
            COALESCE(SUM(tr.attach_count), 0) AS attachFile,
            COALESCE(SUM(tr.ship_satisfaction), 0) AS shipSatisfaction,
            COALESCE(SUM(tr.order_satisfaction), 0) AS orderSatisfaction,
            COALESCE(SUM(tr.total_satisfaction), 0) AS totalSatisfaction,
            COALESCE(SUM(tr.score), 0.0) AS totalScore
        FROM
            tb_review AS tr
        WHERE
            tr.prod_no = :prodNo
            AND tr.exposure_yn = '${YnFlag.Const.Y}'
            AND tr.blind_yn = '${YnFlag.Const.N}'
            AND tr.del_yn = '${YnFlag.Const.N}'
            AND COALESCE(tr.review_channel, '${ReviewChannel.Constants.WMP}') = :reviewChannel
    """, nativeQuery = true)
    @QueryHints(value = [QueryHint(name = org.hibernate.jpa.QueryHints.HINT_COMMENT,
                                   value = "$hintPrefix TbReviewRepository.findSumByProdNoAndReviewChannel")])
    fun findSumByProdNoAndReviewChannel(prodNo: BigInteger, reviewChannel: String): ReviewSumByProductNo

    @QueryHints(value = [QueryHint(name = org.hibernate.jpa.QueryHints.HINT_COMMENT,
                                   value = "$hintPrefix TbReviewRepository.findByProdNoIn")])
    fun findByProdNoIn(prodNo: List<BigInteger>): List<TbReview>

    @QueryHints(value = [QueryHint(name = org.hibernate.jpa.QueryHints.HINT_COMMENT,
                                   value = "$hintPrefix TbReviewRepository.findByProdNoNotIn")])
    fun findByProdNoNotIn(prodNo: List<BigInteger>): List<TbReview>

    @Query("""
        SELECT
           r.*
        FROM
           tb_brandnew_item_experience_group_review_mig_map rmm 
           INNER JOIN
              tb_review r 
              ON rmm.review_seq = r.review_seq 
        WHERE
           rmm.phase_no = :phaseNo
           AND r.prod_no = :prodNo
           AND rmm.mig_complete_yn = '${YnFlag.Const.N}'
    """, nativeQuery = true)
    @QueryHints(value = [QueryHint(name = org.hibernate.jpa.QueryHints.HINT_COMMENT,
                                   value = "$hintPrefix TbReviewRepository.findBrandnewItemExperienceGroupReview")])
    fun findBrandnewItemExperienceGroupReview(phaseNo: Long, prodNo: BigInteger): List<TbReview>

    @QueryHints(value = [QueryHint(name = org.hibernate.jpa.QueryHints.HINT_COMMENT,
                                   value = "$hintPrefix TbReviewRepository.findTop1ByRegDateAfter")])
    fun findTop1ByRegDateAfter(regDate: Date): TbReview?


    @Query("""     
         SELECT 
                tr.review_seq                                       AS reviewSeq,
                COALESCE(tr.prod_no, 0)                             AS prodNo,
                tr.prod_nm                                          AS prodNm,
                tr.opt_title                                        AS optTitle,
                tr.review_m_id                                      AS reviewMId,
                tr.content                                          AS content,
                tr.review_content                                   AS reviewContent,
                DATE_FORMAT(tr.reg_date, '%Y-%m-%d %H:%i:%s')       AS regDate,
                DATE_FORMAT(tr.modify_date, '%Y-%m-%d %H:%i:%s')    AS modifyDate,
                tu.nickname                                         AS nickname,
                tu.profile_image_uri                                AS profileImageUri,
                tr.attach_count                                     AS attachCount,
                tr.attach_vod_count                                 AS attachVodCount,
                tr.blind_yn                                         AS blindYn,
                tr.del_yn                                           AS delYn,
                tr.exposure_yn                                      AS exposureYn,
                (
                COALESCE(tvbpi.adult_limit_yn, 'n') = 'y'
                OR COALESCE(tvmria.use_yn, 'n') = 'y'
                )                                                   AS adult,
                !(
                COALESCE(tvbpi.review_disp, 'N') = 'P'
                OR COALESCE(tvmrir.use_yn, 'n') = 'p'
                )                                                   AS exposeReview,
                (
                SELECT GROUP_CONCAT(ttr.topic_seq)
                FROM   tb_topic_review ttr
                WHERE  ttr.review_seq = tr.review_seq
                )                                                   AS topicSeqs,
                (
                SELECT GROUP_CONCAT(tt.topic_name)
                FROM   tb_topic_review ttr
                INNER JOIN tb_topic tt
                ON ttr.topic_seq = tt.topic_seq
                WHERE  ttr.review_seq = tr.review_seq
                )                                                   AS topicNames,
                IF(tr.prod_no = 0, false, true)                      AS wmpReview,
                (
                SELECT GROUP_CONCAT(tc.gcate_cd)
                FROM   tb_view_category_divide tvcd
                INNER JOIN tb_view_category_group_large tvcgl
                ON tvcd.lcate_cd = tvcgl.lcate_cd
                INNER JOIN tb_category tc
                ON tvcgl.gcate_cd = tc.gcate_cd
                WHERE  tvcd.dcate_cd = tvbpi.dcate_cd
                )                                                   AS gcateCds,
                (
                SELECT GROUP_CONCAT(tc.disp_gcate_nm)
                FROM   tb_view_category_divide tvcd
                INNER JOIN tb_view_category_group_large tvcgl
                ON tvcd.lcate_cd = tvcgl.lcate_cd
                INNER JOIN tb_category tc
                ON tvcgl.gcate_cd = tc.gcate_cd
                WHERE  tvcd.dcate_cd = tvbpi.dcate_cd
                )                                                   AS categoryNames        
        FROM   tb_review tr
            LEFT JOIN tb_view_basic_prod_info tvbpi
                ON tr.prod_no = tvbpi.prod_no
            INNER JOIN tb_user tu
                ON tr.review_m_id = tu.m_id
            INNER JOIN tb_view_basic_member_info tvbmi
                ON tr.review_m_id = tvbmi.m_id
            LEFT JOIN tb_view_mng_restriction_info tvmrir
                ON tvmrir.cate_cd = tvbpi.dcate_cd
                AND tvmrir.restriction_division = 'REVIEW'
                AND tvmrir.restriction_kind = 'DCATE_CD'
            LEFT JOIN tb_view_mng_restriction_info tvmria
                ON tvbpi.dcate_cd = tvmria.cate_cd
                AND tvmria.restriction_division = 'ADULT'
                AND tvmria.restriction_kind = 'DCATE_CD'
        WHERE tr.review_seq = :reviewSeq
        """, nativeQuery = true)
    @QueryHints(
            value = [QueryHint(
                    name = org.hibernate.jpa.QueryHints.HINT_COMMENT,
                    value = "$hintPrefix TbReviewRepository.findEsReviewByReviewSeq"
            )]
    )
    fun findEsReviewByReviewSeq(reviewSeq: BigInteger): ReviewEsDtoInterface?
}

interface TbReviewRepositoryCustom {

    fun searchReviews(prodNo: BigInteger,
                      sortType: Review20SortType,
                      viewScoreType: Review20ViewScoreType,
                      page: Long,
                      limit: Long,
                      surveySearchFilterParams: List<SurveyTypes.SearchFilterParamItem>
    ): List<Review20>

    fun searchReviewsWithParentProd(prodNo: BigInteger,
                                    sortType: Review20SortType,
                                    viewScoreType: Review20ViewScoreType,
                                    page: Long,
                                    limit: Long,
                                    surveySearchFilterParams: List<SurveyTypes.SearchFilterParamItem>
    ): List<Review20>

    fun searchReviewsSns(prodNo: BigInteger,
                         sortType: ReviewSnsSortType,
                         photoReviewOnly: Boolean,
                         page: Long,
                         limit: Long,
                         bestReviewSeqs: List<BigInteger>? = null
    ): List<ReviewSns>

    fun searchReviewsSnsWithParentProd(prodNo: BigInteger,
                                       sortType: ReviewSnsSortType,
                                       photoReviewOnly: Boolean,
                                       page: Long,
                                       limit: Long,
                                       bestReviewSeqs: List<BigInteger>? = null
    ): List<ReviewSns>

    fun countExposingReviewByProdNo(prodNo: BigInteger,
                                    satisfaction: Int,
                                    surveySearchFilterParams: List<SurveyTypes.SearchFilterParamItem>
    ): Long

    fun countExposingReviewByProdNoWithParentProd(prodNo: BigInteger,
                                                  satisfaction: Int,
                                                  surveySearchFilterParams: List<SurveyTypes.SearchFilterParamItem>
    ): Long

    fun countExposingReviewByProdNoSns(prodNo: BigInteger, photoReviewOnly: Boolean): Long

    fun countExposingReviewByProdNoSnsWithParentProd(prodNo: BigInteger, photoReviewOnly: Boolean): Long

    fun countExposingReviewByDealNoSns(dealNo: BigInteger, photoReviewOnly: Boolean): Long

    fun countExposingReviewByDealNoSnsWithParentProd(dealNo: BigInteger, photoReviewOnly: Boolean): Long

    fun countExposingReviewByCatalogIdSns(catalogId: Long, photoReviewOnly: Boolean): Long

    fun countExposingReviewByCatalogIdSnsWithParentProd(catalogId: Long, photoReviewOnly: Boolean): Long

    fun findByReportMIdAndProductNo(mId: Long,
                                    prodNo: BigInteger,
                                    satisfaction: Int,
                                    surveySearchFilterParams: List<SurveyTypes.SearchFilterParamItem>
    ): List<ReportedReviewData>

    fun findByReportMIdAndProductNoWithParentProd(mId: Long,
                                                  prodNo: BigInteger,
                                                  satisfaction: Int,
                                                  surveySearchFilterParams: List<SurveyTypes.SearchFilterParamItem>
    ): List<ReportedReviewData>
}

@Repository
class TbReviewRepositoryCustomImpl : TbReviewRepositoryCustom, CustomRepositoryBase() {

    @PersistenceContext
    private lateinit var entityManager: EntityManager

    private data class ConditionAndParamItem(
            val condition: String,
            val paramMap: LinkedHashMap<String, Any>
    )

    private data class SurveyConditionAndParam(
            val conditionAndParams: List<ConditionAndParamItem>
    )

    private fun getSurveyConditionAndParams(
            surveySearchFilterParams: List<SurveyTypes.SearchFilterParamItem>
    ): SurveyConditionAndParam {
        return if (surveySearchFilterParams.isNotEmpty()) {
            surveySearchFilterParams.mapIndexed { index, filterItem ->
                when (filterItem.filterType) {
                    SurveyTypes.SearchFilterParamItem.FilterType.LIST  -> {
                        ConditionAndParamItem(
                                condition = """(
                                    SELECT 1 FROM tb_review_survey_answer trsa
                                    WHERE
                                        trsa.review_seq = tr.review_seq
                                        AND trsa.question_seq = :questionSeq$index 
                                        AND trsa.chosen_objective_attr_seq IN (:values$index)
                                    LIMIT 1
                                )""".trimIndent(),
                                paramMap = linkedMapOf(
                                        "questionSeq$index" to filterItem.filterId,
                                        "values$index" to filterItem.valueIds
                                )
                        )
                    }

                    SurveyTypes.SearchFilterParamItem.FilterType.RANGE -> {
                        ConditionAndParamItem(
                                condition = """(
                                    SELECT 1 FROM tb_review_survey_answer trsa
                                    WHERE
                                        trsa.review_seq = tr.review_seq
                                        AND trsa.question_seq = :questionSeq$index
                                        AND trsa.input_value BETWEEN :rangeStart$index AND :rangeEnd$index
                                    LIMIT 1
                                )""".trimIndent(),
                                paramMap = linkedMapOf(
                                        "questionSeq$index" to filterItem.filterId,
                                        "rangeStart$index" to filterItem.rangeStart,
                                        "rangeEnd$index" to filterItem.rangeEnd
                                )
                        )
                    }
                }
            }.let {
                SurveyConditionAndParam(it)
            }

        } else SurveyConditionAndParam(listOf())
    }

    private fun getSurveyCondition(surveyConditionAndParam: SurveyConditionAndParam): String {
        return if (surveyConditionAndParam.conditionAndParams.isNotEmpty()) {
            surveyConditionAndParam.conditionAndParams.joinToString(
                    separator = " AND EXISTS ", prefix = " AND EXISTS ", postfix = ""
            ) {
                it.condition
            }
        } else ""
    }

    private fun getCommonSearchPart(satisfaction: String,
                                    surveySearchFilterParams: List<SurveyTypes.SearchFilterParamItem>
    ): Pair<String, List<Map<String, Any>>> {
        val params = mutableListOf<Map<String, Any>>()

        val surveyConditionAndParam = getSurveyConditionAndParams(surveySearchFilterParams).also {
            it.conditionAndParams.forEach { item ->
                params.add(item.paramMap)
            }
        }

        val surveyCondition = getSurveyCondition(surveyConditionAndParam)

        val orderSatisfactionCondition = if (satisfaction != Review20ViewScoreType.TOTAL.satisfaction.toString()) {
            "AND tr.order_satisfaction IN ($satisfaction)"
        } else ""

        return """
                tb_review tr
                INNER JOIN tb_user tu
                    ON tr.review_m_id = tu.m_id
                INNER JOIN tb_view_basic_member_info tvbmi
                    ON tr.review_m_id = tvbmi.m_id
                INNER JOIN tb_view_basic_prod_info tvbpi
                    ON tr.prod_no = tvbpi.prod_no
                LEFT JOIN tb_view_mng_restriction_info tvmri
                    ON tvmri.restriction_division = '${RestrictionDivision.REVIEW}'
                    AND tvmri.restriction_kind = '${RestrictionKind.DCATE_CD}'
                    AND tvmri.cate_cd = tvbpi.dcate_cd
            WHERE
                tr.prod_no = :prodNo
                AND tr.blind_yn = '${YnFlag.Const.N}'
                $orderSatisfactionCondition
                AND tr.del_yn = '${YnFlag.Const.N}'
                AND tr.exposure_yn = '${YnFlag.Const.Y}'
                $surveyCondition
        """.trimIndent().let {
            Pair(it, params)
        }
    }

    private fun getCommonSearchPartWithParentProd(satisfaction: String,
                                                  surveySearchFilterParams: List<SurveyTypes.SearchFilterParamItem>
    ): Pair<String, List<Map<String, Any>>> {
        val params = mutableListOf<Map<String, Any>>()

        val surveyConditionAndParam = getSurveyConditionAndParams(surveySearchFilterParams).also {
            it.conditionAndParams.forEach { item ->
                params.add(item.paramMap)
            }
        }

        val surveyCondition = getSurveyCondition(surveyConditionAndParam)

        val orderSatisfactionCondition = if (satisfaction != Review20ViewScoreType.TOTAL.satisfaction.toString()) {
            "AND tr.order_satisfaction IN ($satisfaction)"
        } else ""

        return """
                tb_review tr
                INNER JOIN tb_user tu
                    ON tr.review_m_id = tu.m_id
                INNER JOIN tb_view_basic_member_info tvbmi
                    ON tr.review_m_id = tvbmi.m_id
                INNER JOIN tb_view_basic_prod_info tvbpi
                    ON tr.prod_no = tvbpi.prod_no
                INNER JOIN (${QueryUtil.Constants.selectProdWithParentProd}) prod_list on tvbpi.prod_no = prod_list.prod_no
                LEFT JOIN tb_view_mng_restriction_info tvmri
                    ON tvmri.restriction_division = '${RestrictionDivision.REVIEW}'
                    AND tvmri.restriction_kind = '${RestrictionKind.DCATE_CD}'
                    AND tvmri.cate_cd = tvbpi.dcate_cd
            WHERE
                tr.blind_yn = '${YnFlag.Const.N}'
                $orderSatisfactionCondition
                AND tr.del_yn = '${YnFlag.Const.N}'
                AND tr.exposure_yn = '${YnFlag.Const.Y}'
                $surveyCondition
        """.trimIndent().let {
            Pair(it, params)
        }
    }

    private fun getCommonSearchPartSns(photoReviewOnly: Boolean,
                                       bestReviewSeqs: List<BigInteger>? = null
    ): Pair<String, List<Map<String, Any>>> {
        val params = mutableListOf<Map<String, Any>>()

        val onlyPhotoCondition = if (photoReviewOnly) {
            """
                AND (tr.attach_count > 0 OR tr.attach_vod_count > 0)
                AND (${QueryUtil.Constants.getIsExposeReviewByAliasSns("tvbpi", "tvmri")})                
            """
        } else {
            ""
        }

        val exceptBestReviewsConditon = if (null != bestReviewSeqs && !bestReviewSeqs.isEmpty()) {
            params.add(linkedMapOf("bestReviewSeqs" to bestReviewSeqs))
            "AND tr.review_seq NOT IN (:bestReviewSeqs)"
        } else {
            ""
        }

        return """
                tb_review tr
                INNER JOIN tb_user tu
                    ON tr.review_m_id = tu.m_id
                INNER JOIN tb_view_basic_member_info tvbmi
                    ON tr.review_m_id = tvbmi.m_id
                INNER JOIN tb_view_basic_prod_info tvbpi
                    ON tr.prod_no = tvbpi.prod_no
                LEFT JOIN tb_view_mng_restriction_info tvmri
                    ON tvmri.restriction_division = '${RestrictionDivision.REVIEW}'
                    AND tvmri.restriction_kind = '${RestrictionKind.DCATE_CD}'
                    AND tvmri.cate_cd = tvbpi.dcate_cd
            WHERE
                tr.prod_no = :prodNo
                AND tr.blind_yn = '${YnFlag.Const.N}'
                AND tr.del_yn = '${YnFlag.Const.N}'
                AND tr.exposure_yn = '${YnFlag.Const.Y}'
                $onlyPhotoCondition
                $exceptBestReviewsConditon
        """.trimIndent().let {
            Pair(it, params)
        }
    }

    private fun getCommonSearchPartSnsWithParentProd(photoReviewOnly: Boolean,
                                                     bestReviewSeqs: List<BigInteger>? = null
    ): Pair<String, List<Map<String, Any>>> {
        val params = mutableListOf<Map<String, Any>>()

        val onlyPhotoCondition = if (photoReviewOnly) {
            """
                AND (tr.attach_count > 0 OR tr.attach_vod_count > 0)
                AND (${QueryUtil.Constants.getIsExposeReviewByAliasSns("tvbpi", "tvmri")})                
            """
        } else {
            ""
        }

        val exceptBestReviewsConditon = if (null != bestReviewSeqs && !bestReviewSeqs.isEmpty()) {
            params.add(linkedMapOf("bestReviewSeqs" to bestReviewSeqs))
            "AND tr.review_seq NOT IN (:bestReviewSeqs)"
        } else {
            ""
        }

        return """
                tb_review tr
                INNER JOIN tb_user tu
                    ON tr.review_m_id = tu.m_id
                INNER JOIN tb_view_basic_member_info tvbmi
                    ON tr.review_m_id = tvbmi.m_id
                INNER JOIN tb_view_basic_prod_info tvbpi
                    ON tr.prod_no = tvbpi.prod_no
                INNER JOIN (${QueryUtil.Constants.selectProdWithParentProd}) prod_list on tvbpi.prod_no = prod_list.prod_no    
                LEFT JOIN tb_view_mng_restriction_info tvmri
                    ON tvmri.restriction_division = '${RestrictionDivision.REVIEW}'
                    AND tvmri.restriction_kind = '${RestrictionKind.DCATE_CD}'
                    AND tvmri.cate_cd = tvbpi.dcate_cd
            WHERE
                tr.blind_yn = '${YnFlag.Const.N}'
                AND tr.del_yn = '${YnFlag.Const.N}'
                AND tr.exposure_yn = '${YnFlag.Const.Y}'
                $onlyPhotoCondition
                $exceptBestReviewsConditon
        """.trimIndent().let {
            Pair(it, params)
        }
    }

    private fun getCommonSearchPartReported(satisfaction: String,
                                            surveySearchFilterParams: List<SurveyTypes.SearchFilterParamItem>
    ): Pair<String, List<Map<String, Any>>> {
        val params = mutableListOf<Map<String, Any>>()

        val surveyConditionAndParam = getSurveyConditionAndParams(surveySearchFilterParams).also {
            it.conditionAndParams.forEach { item ->
                params.add(item.paramMap)
            }
        }

        val surveyCondition = getSurveyCondition(surveyConditionAndParam)

        val orderSatisfactionCondition = if (satisfaction != Review20ViewScoreType.TOTAL.satisfaction.toString()) {
            "AND tr.order_satisfaction IN ($satisfaction)"
        } else ""

        return """
            tb_review_report report
                INNER JOIN tb_review tr ON report.review_seq = tr.review_seq
                INNER JOIN tb_view_basic_prod_info tvbpi ON tr.prod_no = tvbpi.prod_no
                INNER JOIN tb_user tu ON tr.review_m_id = tu.m_id
                INNER JOIN tb_view_basic_member_info tvbmi ON tr.review_m_id = tvbmi.m_id
                LEFT JOIN tb_review_attachfile tra ON report.review_seq = tra.review_seq AND tra.del_yn = '${YnFlag.Const.N}'
                LEFT JOIN tb_view_mng_restriction_info tvmri ON tvmri.restriction_division = '${RestrictionDivision.REVIEW}'
                    AND tvmri.restriction_kind = '${RestrictionKind.DCATE_CD}'
                    AND tvmri.cate_cd = tvbpi.dcate_cd
            WHERE 
                report.report_m_id = :mId
                AND report.del_yn = '${YnFlag.Const.N}'
                $orderSatisfactionCondition
                AND tr.prod_no = :prodNo
                AND ${QueryUtil.Constants.isExposeReview}
                AND tr.del_yn = '${YnFlag.Const.N}'
                AND tr.blind_yn = '${YnFlag.Const.N}'
                AND tr.exposure_yn = '${YnFlag.Const.Y}'
                $surveyCondition
        """.trimIndent().let {
            Pair(it, params)
        }
    }

    private fun getCommonSearchPartReportedWithParnetProd(satisfaction: String,
                                                          surveySearchFilterParams: List<SurveyTypes.SearchFilterParamItem>
    ): Pair<String, List<Map<String, Any>>> {
        val params = mutableListOf<Map<String, Any>>()

        val surveyConditionAndParam = getSurveyConditionAndParams(surveySearchFilterParams).also {
            it.conditionAndParams.forEach { item ->
                params.add(item.paramMap)
            }
        }

        val surveyCondition = getSurveyCondition(surveyConditionAndParam)

        val orderSatisfactionCondition = if (satisfaction != Review20ViewScoreType.TOTAL.satisfaction.toString()) {
            "AND tr.order_satisfaction IN ($satisfaction)"
        } else ""

        return """
            tb_review_report report
                INNER JOIN tb_review tr ON report.review_seq = tr.review_seq
                INNER JOIN tb_view_basic_prod_info tvbpi ON tr.prod_no = tvbpi.prod_no
                INNER JOIN (${QueryUtil.Constants.selectProdWithParentProd}) prod_list on tvbpi.prod_no = prod_list.prod_no
                INNER JOIN tb_user tu ON tr.review_m_id = tu.m_id
                INNER JOIN tb_view_basic_member_info tvbmi ON tr.review_m_id = tvbmi.m_id
                LEFT JOIN tb_review_attachfile tra ON report.review_seq = tra.review_seq AND tra.del_yn = '${YnFlag.Const.N}'
                LEFT JOIN tb_view_mng_restriction_info tvmri ON tvmri.restriction_division = '${RestrictionDivision.REVIEW}'
                    AND tvmri.restriction_kind = '${RestrictionKind.DCATE_CD}'
                    AND tvmri.cate_cd = tvbpi.dcate_cd
            WHERE 
                report.report_m_id = :mId
                AND report.del_yn = '${YnFlag.Const.N}'
                $orderSatisfactionCondition
                AND ${QueryUtil.Constants.isExposeReview}
                AND tr.del_yn = '${YnFlag.Const.N}'
                AND tr.blind_yn = '${YnFlag.Const.N}'
                AND tr.exposure_yn = '${YnFlag.Const.Y}'
                $surveyCondition
        """.trimIndent().let {
            Pair(it, params)
        }
    }

    override fun countExposingReviewByProdNo(prodNo: BigInteger,
                                             satisfaction: Int,
                                             surveySearchFilterParams: List<SurveyTypes.SearchFilterParamItem>
    ): Long {
        val params = mutableListOf<Map<String, Any>>()
        params.add(linkedMapOf("prodNo" to prodNo))

        val commonPart = getCommonSearchPart(
                satisfaction.toString(), surveySearchFilterParams
        ).also {
            params.addAll(it.second)
        }.first

        return entityManager.createNativeQuery("""
            ${queryId(::countExposingReviewByProdNo.name)}
            SELECT
                COUNT(*)
            FROM
                $commonPart
        """.trimIndent()).also { query ->
            params.forEach { param ->
                param.forEach {
                    query.setParameter(it.key, it.value)
                }
            }
        }.singleResult.let {
            (it as BigInteger).toLong()
        }
    }

    override fun countExposingReviewByProdNoWithParentProd(prodNo: BigInteger,
                                                           satisfaction: Int,
                                                           surveySearchFilterParams: List<SurveyTypes.SearchFilterParamItem>
    ): Long {
        val params = mutableListOf<Map<String, Any>>()
        params.add(linkedMapOf("prodNo" to prodNo))

        val commonPart = getCommonSearchPartWithParentProd(
                satisfaction.toString(), surveySearchFilterParams
        ).also {
            params.addAll(it.second)
        }.first

        return entityManager.createNativeQuery("""
            ${queryId(::countExposingReviewByProdNoWithParentProd.name)}
            SELECT
                COUNT(*)
            FROM
                $commonPart
        """.trimIndent()).also { query ->
            params.forEach { param ->
                param.forEach {
                    query.setParameter(it.key, it.value)
                }
            }
        }.singleResult.let {
            (it as BigInteger).toLong()
        }
    }

    override fun countExposingReviewByProdNoSns(prodNo: BigInteger, photoReviewOnly: Boolean
    ): Long {
        val params = mutableListOf<Map<String, Any>>()
        params.add(linkedMapOf("prodNo" to prodNo))

        val commonPart = getCommonSearchPartSns(photoReviewOnly).also {
            params.addAll(it.second)
        }.first

        return entityManager.createNativeQuery("""
            ${queryId(::countExposingReviewByProdNo.name)}
            SELECT
                COUNT(*)
            FROM
                $commonPart
        """.trimIndent()).also { query ->
            params.forEach { param ->
                param.forEach {
                    query.setParameter(it.key, it.value)
                }
            }
        }.singleResult.let {
            (it as BigInteger).toLong()
        }
    }

    override fun countExposingReviewByProdNoSnsWithParentProd(prodNo: BigInteger, photoReviewOnly: Boolean
    ): Long {
        val params = mutableListOf<Map<String, Any>>()
        params.add(linkedMapOf("prodNo" to prodNo))

        val commonPart = getCommonSearchPartSnsWithParentProd(photoReviewOnly).also {
            params.addAll(it.second)
        }.first

        return entityManager.createNativeQuery("""
            ${queryId(::countExposingReviewByProdNoSnsWithParentProd.name)}
            SELECT
                COUNT(*)
            FROM
                $commonPart
        """.trimIndent()).also { query ->
            params.forEach { param ->
                param.forEach {
                    query.setParameter(it.key, it.value)
                }
            }
        }.singleResult.let {
            (it as BigInteger).toLong()
        }
    }

    override fun countExposingReviewByDealNoSns(dealNo: BigInteger, photoReviewOnly: Boolean): Long {
        val query = if (photoReviewOnly) {
            """
            SELECT COUNT(1)
            FROM tb_review tr
                INNER JOIN wmp_public.deal_prod dp ON tr.prod_no = dp.prod_no
                    AND dp.use_yn = '${UpperYnFlag.Const.Y}'
                INNER JOIN tb_view_basic_prod_info tvbpi ON tr.prod_no = tvbpi.prod_no
                    ${QueryUtil.Constants.dealOrCategoryTvbpiJoinCondition}
                LEFT JOIN tb_view_mng_restriction_info tvmri ON tvmri.restriction_division = '${RestrictionDivision.REVIEW}'
                    AND tvmri.restriction_kind = '${RestrictionKind.DCATE_CD}' 
                    AND tvmri.cate_cd = tvbpi.dcate_cd                     
            WHERE dp.deal_no = :dealNo
                AND tr.exposure_yn = '${YnFlag.Const.Y}'
                AND tr.blind_yn = '${YnFlag.Const.N}'
                AND tr.del_yn = '${YnFlag.Const.N}'
                AND (tr.attach_count > 0 OR tr.attach_vod_count > 0)
                AND (${QueryUtil.Constants.getIsExposeReviewByAliasSns("tvbpi", "tvmri")})
        """
        } else {
            """
            SELECT COUNT(1)
            FROM tb_review tr
                INNER JOIN wmp_public.deal_prod dp ON tr.prod_no = dp.prod_no
                    AND dp.use_yn = '${UpperYnFlag.Const.Y}'
                INNER JOIN tb_view_basic_prod_info tvbpi ON tr.prod_no = tvbpi.prod_no
                    ${QueryUtil.Constants.dealOrCategoryTvbpiJoinCondition}
            WHERE dp.deal_no = :dealNo
                AND tr.exposure_yn = '${YnFlag.Const.Y}'
                AND tr.blind_yn = '${YnFlag.Const.N}'
                AND tr.del_yn = '${YnFlag.Const.N}'
        """
        }
        val params = mutableListOf<Map<String, Any>>()
        params.add(linkedMapOf("dealNo" to dealNo))

        return entityManager.createNativeQuery("""
            ${queryId(::countExposingReviewByDealNoSns.name)}
            $query
        """.trimIndent()).also { query ->
            params.forEach { param ->
                param.forEach {
                    query.setParameter(it.key, it.value)
                }
            }
        }.singleResult.let {
            (it as BigInteger).toLong()
        }
    }

    override fun countExposingReviewByDealNoSnsWithParentProd(dealNo: BigInteger, photoReviewOnly: Boolean): Long {
        val query = if (photoReviewOnly) {
            """
            SELECT COUNT(1)
            FROM tb_review tr
                INNER JOIN (${QueryUtil.Constants.selectDealProdWithDealParentProd}) prod_list on tr.prod_no = prod_list.prod_no
                INNER JOIN tb_view_basic_prod_info tvbpi ON prod_list.prod_no = tvbpi.prod_no
                LEFT JOIN tb_view_mng_restriction_info tvmri ON tvmri.restriction_division = '${RestrictionDivision.REVIEW}'
                    AND tvmri.restriction_kind = '${RestrictionKind.DCATE_CD}' 
                    AND tvmri.cate_cd = tvbpi.dcate_cd                     
            WHERE tr.exposure_yn = '${YnFlag.Const.Y}'
                AND tr.blind_yn = '${YnFlag.Const.N}'
                AND tr.del_yn = '${YnFlag.Const.N}'
                AND (tr.attach_count > 0 OR tr.attach_vod_count > 0)
                AND (${QueryUtil.Constants.getIsExposeReviewByAliasSns("tvbpi", "tvmri")})
        """
        } else {
            """
            SELECT COUNT(1)
            FROM tb_review tr
               INNER JOIN (${QueryUtil.Constants.selectDealProdWithDealParentProd}) prod_list on tr.prod_no = prod_list.prod_no
            WHERE tr.exposure_yn = '${YnFlag.Const.Y}'
                AND tr.blind_yn = '${YnFlag.Const.N}'
                AND tr.del_yn = '${YnFlag.Const.N}'
        """
        }
        val params = mutableListOf<Map<String, Any>>()
        params.add(linkedMapOf("dealNo" to dealNo))

        return entityManager.createNativeQuery("""
            ${queryId(::countExposingReviewByDealNoSnsWithParentProd.name)}
            $query
        """.trimIndent()).also { query ->
            params.forEach { param ->
                param.forEach {
                    query.setParameter(it.key, it.value)
                }
            }
        }.singleResult.let {
            (it as BigInteger).toLong()
        }
    }

    override fun countExposingReviewByCatalogIdSns(catalogId: Long, photoReviewOnly: Boolean): Long {
        val query = if (photoReviewOnly) {
            """
            SELECT COUNT(1)
            FROM tb_review tr
                INNER JOIN wsin_ctlg_buycdt_set_prod_mapping wcbspm ON tr.prod_no = wcbspm.prod_no
                    AND wcbspm.use_yn = '${UpperYnFlag.Const.Y}'
                    AND wcbspm.exposure_unit_type != '${CatalogExposureUnitType.PRODUCT}'
                INNER JOIN tb_view_basic_prod_info tvbpi ON tr.prod_no = tvbpi.prod_no
                    ${QueryUtil.Constants.dealOrCategoryTvbpiJoinCondition}
                LEFT JOIN tb_view_mng_restriction_info tvmri ON tvmri.restriction_division = '${RestrictionDivision.REVIEW}'
                    AND tvmri.restriction_kind = '${RestrictionKind.DCATE_CD}' 
                    AND tvmri.cate_cd = tvbpi.dcate_cd                    
            WHERE wcbspm.ctlg_seq = :catalogId
                AND tr.exposure_yn = '${YnFlag.Const.Y}'
                AND tr.blind_yn = '${YnFlag.Const.N}'
                AND tr.del_yn = '${YnFlag.Const.N}'
                AND (tr.attach_count > 0 OR tr.attach_vod_count > 0)
                AND (${QueryUtil.Constants.getIsExposeReviewByAliasSns("tvbpi", "tvmri")})
        """
        } else {
            """
            SELECT COUNT(1)
            FROM tb_review tr
                INNER JOIN wsin_ctlg_buycdt_set_prod_mapping wcbspm ON tr.prod_no = wcbspm.prod_no
                    AND wcbspm.use_yn = '${UpperYnFlag.Const.Y}'
                    AND wcbspm.exposure_unit_type != '${CatalogExposureUnitType.PRODUCT}'
                INNER JOIN tb_view_basic_prod_info tvbpi ON tr.prod_no = tvbpi.prod_no
                    ${QueryUtil.Constants.dealOrCategoryTvbpiJoinCondition}
            WHERE wcbspm.ctlg_seq = :catalogId
                AND tr.exposure_yn = '${YnFlag.Const.Y}'
                AND tr.blind_yn = '${YnFlag.Const.N}'
                AND tr.del_yn = '${YnFlag.Const.N}'
        """
        }

        return entityManager.createNativeQuery("""
            ${queryId(::countExposingReviewByCatalogIdSns.name)}
            $query
        """.trimIndent()).apply {
            setParameter("catalogId", catalogId)
        }.singleResult.let {
            (it as BigInteger).toLong()
        }
    }

    override fun countExposingReviewByCatalogIdSnsWithParentProd(catalogId: Long, photoReviewOnly: Boolean): Long {
        val query = if (photoReviewOnly) {
            """
            SELECT COUNT(1)
            FROM tb_review tr
            INNER JOIN ( ${QueryUtil.Constants.selectCatalogProdWithCatalogParentProd}) prod_list ON tr.prod_no = prod_list.prod_no
            INNER JOIN tb_view_basic_prod_info tvbpi ON prod_list.prod_no = tvbpi.prod_no
            LEFT JOIN tb_view_mng_restriction_info tvmri ON tvmri.restriction_division = '${RestrictionDivision.REVIEW}'
                AND tvmri.restriction_kind = '${RestrictionKind.DCATE_CD}' 
                AND tvmri.cate_cd = tvbpi.dcate_cd        
            WHERE tr.exposure_yn = '${YnFlag.Const.Y}'
                AND tr.blind_yn = '${YnFlag.Const.N}'
                AND tr.del_yn = '${YnFlag.Const.N}'
                AND (tr.attach_count > 0 OR tr.attach_vod_count > 0)
                AND (${QueryUtil.Constants.getIsExposeReviewByAliasSns("tvbpi", "tvmri")})
        """
        } else {
            """
            SELECT COUNT(1)
            FROM tb_review tr
                INNER JOIN ( ${QueryUtil.Constants.selectCatalogProdWithCatalogParentProd}) prod_list ON tr.prod_no = prod_list.prod_no
            WHERE tr.exposure_yn = '${YnFlag.Const.Y}'
                AND tr.blind_yn = '${YnFlag.Const.N}'
                AND tr.del_yn = '${YnFlag.Const.N}'
        """
        }

        return entityManager.createNativeQuery("""
            ${queryId(::countExposingReviewByCatalogIdSnsWithParentProd.name)}
            $query
        """.trimIndent()).apply {
            setParameter("catalogId", catalogId)
        }.singleResult.let {
            (it as BigInteger).toLong()
        }
    }

    override fun findByReportMIdAndProductNo(mId: Long,
                                             prodNo: BigInteger,
                                             satisfaction: Int,
                                             surveySearchFilterParams: List<SurveyTypes.SearchFilterParamItem>
    ): List<ReportedReviewData> {
        val params = mutableListOf<Map<String, Any>>()
        params.add(linkedMapOf("prodNo" to prodNo))
        params.add(linkedMapOf("mId" to mId))

        val commonPart = getCommonSearchPartReported(
                satisfaction.toString(), surveySearchFilterParams
        ).also {
            params.addAll(it.second)
        }.first

        return entityManager.createNativeQuery("""
            ${queryId(::findByReportMIdAndProductNo.name)}
            SELECT
                report.review_seq AS reviewSeq,
                IFNULL(tra.attach_seq, 0) AS attachSeq
            FROM
                $commonPart
        """.trimIndent(), ReportedReviewData::class.java).also { query ->
            params.forEach { param ->
                param.forEach {
                    query.setParameter(it.key, it.value)
                }
            }
        }.resultList.let {
            it as List<ReportedReviewData>
        }
    }

    override fun findByReportMIdAndProductNoWithParentProd(mId: Long,
                                                           prodNo: BigInteger,
                                                           satisfaction: Int,
                                                           surveySearchFilterParams: List<SurveyTypes.SearchFilterParamItem>
    ): List<ReportedReviewData> {
        val params = mutableListOf<Map<String, Any>>()
        params.add(linkedMapOf("prodNo" to prodNo))
        params.add(linkedMapOf("mId" to mId))

        val commonPart = getCommonSearchPartReportedWithParnetProd(
                satisfaction.toString(), surveySearchFilterParams
        ).also {
            params.addAll(it.second)
        }.first

        return entityManager.createNativeQuery("""
            ${queryId(::findByReportMIdAndProductNoWithParentProd.name)}
            SELECT
                report.review_seq AS reviewSeq,
                IFNULL(tra.attach_seq, 0) AS attachSeq
            FROM
                $commonPart
        """.trimIndent(), ReportedReviewData::class.java).also { query ->
            params.forEach { param ->
                param.forEach {
                    query.setParameter(it.key, it.value)
                }
            }
        }.resultList.let {
            it as List<ReportedReviewData>
        }
    }

    override fun searchReviews(prodNo: BigInteger,
                               sortType: Review20SortType,
                               viewScoreType: Review20ViewScoreType,
                               page: Long,
                               limit: Long,
                               surveySearchFilterParams: List<SurveyTypes.SearchFilterParamItem>
    ): List<Review20> {
        val params = mutableListOf<Map<String, Any>>()
        params.add(linkedMapOf("prodNo" to prodNo))

        val commonPart = getCommonSearchPart(
                ProductUtil.getSatisfactionInCondition(
                        viewScoreType
                ).joinToString {
                    it.toString()
                },
                surveySearchFilterParams
        ).also {
            params.addAll(it.second)
        }.first

        val orderCondition = when (sortType) {
            Review20SortType.BEST     -> {
                "tr.score DESC, tr.review_seq DESC"
            }

            Review20SortType.RECENTLY -> {
                "tr.review_seq DESC"
            }
        }

        return entityManager.createNativeQuery("""
            ${queryId(::searchReviews.name)}
            SELECT
                tr.review_seq,
                tr.prod_no,
                tr.order_opt_no,
                tr.prod_nm,
                tr.opt_title,
                tr.review_m_id,
                tr.blind_yn,
                tr.experience_group_yn,
                tr.order_satisfaction,
                tr.review_content,
                tr.content,
                tr.helpful_count,
                tr.reg_date,
                tu.expose_name_yn,
                tu.nickname,
                tu.profile_image_uri,
                tvbpi.adult_limit_yn = '${YnFlag.Const.Y}' AS is_adult,
                CASE 
                    WHEN tvbpi.review_disp IS NULL 
                    THEN UPPER(
                        CASE 
                            WHEN tvmri.use_yn IS NULL 
                            THEN '${YnFlag.Const.N}'
                            ELSE tvmri.use_yn 
                        END
                    ) 
                    ELSE tvbpi.review_disp
                END = '${ReviewExposeFlag.Expose}' AS is_expose_review,
                tvbmi.user_name,
                tvbmi.user_status
            FROM
                $commonPart
            ORDER BY
                $orderCondition
            LIMIT ${PaginationUtil.getOffsetByPage(page, limit)}, $limit
        """.trimIndent(), Review20::class.java).also { query ->
            params.forEach { param ->
                param.forEach {
                    query.setParameter(it.key, it.value)
                }
            }
        }.resultList.let {
            it as List<Review20>
        }
    }

    override fun searchReviewsWithParentProd(prodNo: BigInteger,
                                             sortType: Review20SortType,
                                             viewScoreType: Review20ViewScoreType,
                                             page: Long,
                                             limit: Long,
                                             surveySearchFilterParams: List<SurveyTypes.SearchFilterParamItem>
    ): List<Review20> {
        val params = mutableListOf<Map<String, Any>>()
        params.add(linkedMapOf("prodNo" to prodNo))

        val commonPart = getCommonSearchPartWithParentProd(
                ProductUtil.getSatisfactionInCondition(
                        viewScoreType
                ).joinToString {
                    it.toString()
                },
                surveySearchFilterParams
        ).also {
            params.addAll(it.second)
        }.first

        val orderCondition = when (sortType) {
            Review20SortType.BEST     -> {
                "tr.score DESC, tr.review_seq DESC"
            }

            Review20SortType.RECENTLY -> {
                "tr.review_seq DESC"
            }
        }

        return entityManager.createNativeQuery("""
            ${queryId(::searchReviewsWithParentProd.name)}
            SELECT
                tr.review_seq,
                :prodNo AS prod_no,
                tr.order_opt_no,
                tr.prod_nm,
                tr.opt_title,
                tr.review_m_id,
                tr.blind_yn,
                tr.experience_group_yn,
                tr.order_satisfaction,
                tr.review_content,
                tr.content,
                tr.helpful_count,
                tr.reg_date,
                tu.expose_name_yn,
                tu.nickname,
                tu.profile_image_uri,
                tvbpi.adult_limit_yn = '${YnFlag.Const.Y}' AS is_adult,
                CASE 
                    WHEN tvbpi.review_disp IS NULL 
                    THEN UPPER(
                        CASE 
                            WHEN tvmri.use_yn IS NULL 
                            THEN '${YnFlag.Const.N}'
                            ELSE tvmri.use_yn 
                        END
                    ) 
                    ELSE tvbpi.review_disp
                END = '${ReviewExposeFlag.Expose}' AS is_expose_review,
                tvbmi.user_name,
                tvbmi.user_status
            FROM
                $commonPart
            ORDER BY
                $orderCondition
            LIMIT ${PaginationUtil.getOffsetByPage(page, limit)}, $limit
        """.trimIndent(), Review20::class.java).also { query ->
            params.forEach { param ->
                param.forEach {
                    query.setParameter(it.key, it.value)
                }
            }
        }.resultList.let {
            it as List<Review20>
        }
    }

    override fun searchReviewsSns(prodNo: BigInteger,
                                  sortType: ReviewSnsSortType,
                                  photoReviewOnly: Boolean,
                                  page: Long,
                                  limit: Long,
                                  bestReviewSeqs: List<BigInteger>?
    ): List<ReviewSns> {
        val params = mutableListOf<Map<String, Any>>()
        params.add(linkedMapOf("prodNo" to prodNo))

        val commonPart = getCommonSearchPartSns(photoReviewOnly, bestReviewSeqs).also {
            params.addAll(it.second)
        }.first

        val orderCondition = when (sortType) {
            ReviewSnsSortType.BEST_PLUS_RECENTLY, ReviewSnsSortType.RECENTLY -> {
                "tr.review_seq DESC"
            }

            ReviewSnsSortType.HIGHER_SATISFACTION                            -> {
                "tr.total_satisfaction DESC, tr.review_seq DESC"
            }

            ReviewSnsSortType.LOWER_SATISFACTION                             -> {
                "tr.total_satisfaction ASC, tr.review_seq DESC"
            }

            ReviewSnsSortType.BEST                                           -> {
                "tr.score DESC, tr.review_seq DESC"
            }
        }

        val offset = if (ReviewSnsSortType.BEST_PLUS_RECENTLY == sortType
                         && page > 1) {
            PaginationUtil.getOffsetByPage(page, limit) - (bestReviewSeqs?.size ?: 0)
        } else {
            PaginationUtil.getOffsetByPage(page, limit)
        }
        params.add(linkedMapOf("offset" to offset))
        params.add(linkedMapOf("limit" to limit))

        return entityManager.createNativeQuery("""
            ${queryId(::searchReviewsSns.name)}
            SELECT
                tr.review_seq,
                tr.prod_no,
                tr.order_opt_no,
                tr.prod_nm,
                tr.opt_title,
                tr.review_m_id,
                tr.blind_yn,
                tr.experience_group_yn,
                tr.order_satisfaction,
                tr.review_content,
                tr.content,
                tr.helpful_count,
                tr.reg_date,
                tu.expose_name_yn,
                tu.nickname,
                tu.profile_image_uri,
                tvbpi.adult_limit_yn = '${YnFlag.Const.Y}' AS is_adult,
                ${QueryUtil.Constants.isExposeReviewSns} AS is_expose_review,
                tvbmi.user_name,
                tvbmi.user_status
            FROM
                $commonPart
            ORDER BY
                $orderCondition
            LIMIT :offset, :limit
        """.trimIndent(), ReviewSns::class.java).also { query ->
            params.forEach { param ->
                param.forEach {
                    query.setParameter(it.key, it.value)
                }
            }
        }.resultList.let {
            it as List<ReviewSns>
        }
    }

    override fun searchReviewsSnsWithParentProd(prodNo: BigInteger,
                                                sortType: ReviewSnsSortType,
                                                photoReviewOnly: Boolean,
                                                page: Long,
                                                limit: Long,
                                                bestReviewSeqs: List<BigInteger>?
    ): List<ReviewSns> {
        val params = mutableListOf<Map<String, Any>>()
        params.add(linkedMapOf("prodNo" to prodNo))

        val commonPart = getCommonSearchPartSnsWithParentProd(photoReviewOnly, bestReviewSeqs).also {
            params.addAll(it.second)
        }.first

        val orderCondition = when (sortType) {
            ReviewSnsSortType.BEST_PLUS_RECENTLY, ReviewSnsSortType.RECENTLY -> {
                "tr.review_seq DESC"
            }

            ReviewSnsSortType.HIGHER_SATISFACTION                            -> {
                "tr.total_satisfaction DESC, tr.review_seq DESC"
            }

            ReviewSnsSortType.LOWER_SATISFACTION                             -> {
                "tr.total_satisfaction ASC, tr.review_seq DESC"
            }

            ReviewSnsSortType.BEST                                           -> {
                "tr.score DESC, tr.review_seq DESC"
            }
        }

        val offset = if (ReviewSnsSortType.BEST_PLUS_RECENTLY == sortType
                         && page > 1) {
            PaginationUtil.getOffsetByPage(page, limit) - (bestReviewSeqs?.size ?: 0)
        } else {
            PaginationUtil.getOffsetByPage(page, limit)
        }
        params.add(linkedMapOf("offset" to offset))
        params.add(linkedMapOf("limit" to limit))

        return entityManager.createNativeQuery("""
            ${queryId(::searchReviewsSnsWithParentProd.name)}
            SELECT
                tr.review_seq,
                $prodNo AS prod_no,
                tr.order_opt_no,
                tr.prod_nm,
                tr.opt_title,
                tr.review_m_id,
                tr.blind_yn,
                tr.experience_group_yn,
                tr.order_satisfaction,
                tr.review_content,
                tr.content,
                tr.helpful_count,
                tr.reg_date,
                tu.expose_name_yn,
                tu.nickname,
                tu.profile_image_uri,
                tvbpi.adult_limit_yn = '${YnFlag.Const.Y}' AS is_adult,
                ${QueryUtil.Constants.isExposeReviewSns} AS is_expose_review,
                tvbmi.user_name,
                tvbmi.user_status
            FROM
                $commonPart
            ORDER BY
                $orderCondition
            LIMIT :offset, :limit
        """.trimIndent(), ReviewSns::class.java).also { query ->
            params.forEach { param ->
                param.forEach {
                    query.setParameter(it.key, it.value)
                }
            }
        }.resultList.let {
            it as List<ReviewSns>
        }
    }
}

interface ReviewEmRepository {
    fun searchByReviewSeq(reviewSeq: BigInteger, mId: Long, isFindExposing: Boolean): Review20?

    fun searchByReviewSeqSns(reviewSeq: BigInteger, mId: Long, isFindExposing: Boolean): ReviewSns?

    fun searchByReviewSeqSnsV4(reviewSeq: BigInteger, mId: Long, isFindExposing: Boolean): ReviewSns?

    fun searchByProdNo(prodNo: BigInteger, sortType: Review20SortType, viewScoreType: Review20ViewScoreType,
                       page: Long, limit: Long
    ): List<Review20>

    fun searchByProdNoWithParentProd(prodNo: BigInteger, sortType: Review20SortType, viewScoreType: Review20ViewScoreType,
                                     page: Long, limit: Long
    ): List<Review20>

    fun searchByProdNoSns(prodNo: BigInteger,
                          sortType: ReviewSnsSortType,
                          page: Long,
                          limit: Long,
                          bestReviewSeqs: List<BigInteger>? = null
    ): List<ReviewSns>

    fun searchByProdNoSnsWithParentProd(prodNo: BigInteger,
                                        sortType: ReviewSnsSortType,
                                        page: Long,
                                        limit: Long,
                                        bestReviewSeqs: List<BigInteger>? = null
    ): List<ReviewSns>

    fun searchByDealNo(dealNo: BigInteger, sortType: Review20SortType, viewScoreType: Review20ViewScoreType,
                       page: Long, limit: Long
    ): List<Review20>

    fun searchByDealNoWithParentProd(dealNo: BigInteger, sortType: Review20SortType, viewScoreType: Review20ViewScoreType,
                                     page: Long, limit: Long
    ): List<Review20>

    fun searchByDealNoSns(dealNo: BigInteger,
                          sortType: ReviewSnsSortType,
                          page: Long,
                          limit: Long,
                          photoReviewOnly: Boolean,
                          bestReviewSeqs: List<BigInteger>? = null
    ): List<ReviewSns>

    fun searchByDealNoSnsWithParentProd(dealNo: BigInteger,
                                        sortType: ReviewSnsSortType,
                                        page: Long,
                                        limit: Long,
                                        photoReviewOnly: Boolean,
                                        bestReviewSeqs: List<BigInteger>? = null
    ): List<ReviewSns>


    fun searchByGCateCdAndLastReviewSeq(gCateCd: Long, firstReviewSeq: Long?, lastReviewSeq: Long, limit: Long
    ): List<ReviewSns>

    fun searchByCatalogId(catalogId: Long, sortType: Review20SortType, viewScoreType: Review20ViewScoreType,
                          page: Long, limit: Long
    ): List<Review20>

    fun searchByCatalogIdWithParentProd(catalogId: Long, sortType: Review20SortType, viewScoreType: Review20ViewScoreType,
                                        page: Long, limit: Long
    ): List<Review20>

    fun searchByCatalogIdSns(catalogId: Long, sortType: ReviewSnsSortType, page: Long, limit: Long,
                             photoReviewOnly: Boolean, bestReviewSeqs: List<BigInteger>? = null
    ): List<ReviewSns>

    fun searchByCatalogIdSnsWithParentProd(catalogId: Long, sortType: ReviewSnsSortType, page: Long, limit: Long,
                                           photoReviewOnly: Boolean, bestReviewSeqs: List<BigInteger>? = null
    ): List<ReviewSns>

    fun searchByCatalogIdSnsAndLastReviewSeq(catalogId: Long,
                                             sortType: ReviewSnsSortType,
                                             page: Long,
                                             limit: Long,
                                             photoReviewOnly: Boolean,
                                             bestReviewSeqs: List<BigInteger>? = null,
                                             lastReviewSeq: BigInteger?,
                                             lastCommonInfo: Long?
    ): List<ReviewSns>

    fun searchByCatalogIdSnsAndLastReviewSeqWithParentProd(catalogId: Long,
                                                           sortType: ReviewSnsSortType,
                                                           page: Long,
                                                           limit: Long,
                                                           photoReviewOnly: Boolean,
                                                           bestReviewSeqs: List<BigInteger>? = null,
                                                           lastReviewSeq: BigInteger?,
                                                           lastCommonInfo: Long?
    ): List<ReviewSns>

    fun searchByBrandStoreSeq(brandStoreSeq: BigInteger, minOrderSatisfaction: Int,
                              page: Long, limit: Long
    ): List<Review20>

    fun searchUserReviewByLastReviewSeq(mId: Long, isMine: Boolean, lastReviewSeq: Long, limit: Long): List<Review20>

    fun searchUserReviewByLastReviewSeqForSns(mId: Long,
                                              isMine: Boolean,
                                              lastReviewSeq: Long,
                                              limit: Long
    ): List<ReviewSns>

    fun searchUserReviewByOffset(mId: Long, isMine: Boolean, offset: Long, limit: Long): List<Review20>

    fun searchUserReviewByOffsetForSns(mId: Long, isMine: Boolean, offset: Long, limit: Long): List<ReviewSns>

    fun countWrittenReview(mId: Long, isShowBlind: Boolean): Long

    fun countWrittenReviewSns(mId: Long, isMine: Boolean): Long

    fun avgSatisfactionPercentageByProdNo(prodNo: BigInteger): PreSatisfactionRate

    fun avgSatisfactionPercentageByProdNoWithParentProd(prodNo: BigInteger): PreSatisfactionRate

    fun avgSatisfactionPercentageByDealNo(dealNo: BigInteger): PreSatisfactionRate

    fun avgSatisfactionPercentageByDealNoWithParentProd(dealNo: BigInteger): PreSatisfactionRate

    fun avgSatisfactionPercentageByCatalogId(catalogId: Long): PreSatisfactionRate

    fun avgSatisfactionPercentageByCatalogIdWithParentProd(catalogId: Long): PreSatisfactionRate

    fun countEachSatisfactionByCatalogId(catalogId: Long): PreSatisfactionRate?

    fun countEachSatisfactionByCatalogIdWithParentProd(catalogId: Long): PreSatisfactionRate?

    /**
     * Vertical
     */
    fun searchUserReviewByLastReviewSeqAndReviewChannel(mId: Long,
                                                        isMine: Boolean,
                                                        lastReviewSeq: Long,
                                                        limit: Long,
                                                        reviewChannel: ReviewChannel
    ): List<Review20>

    fun countWrittenReviewAndReviewChannel(mId: Long, isShowBlind: Boolean, reviewChannel: ReviewChannel): Long
}

@Repository
class ReviewEmRepositoryImpl(
        private val sqlQueryWithEm: SqlQueryWithEm
) : ReviewEmRepository {
    // 단일 리뷰 검색 (리뷰 상세)
    override fun searchByReviewSeq(reviewSeq: BigInteger, mId: Long, isFindExposing: Boolean): Review20? {
        val params = hashMapOf<String, Any>(
                "reviewSeq" to reviewSeq
        )

        val query = """
${execSearchSingleProductQuery("ReviewEmRepository.searchByReviewSeq")}
WHERE tr.review_seq = :reviewSeq
    AND tr.del_yn = '${YnFlag.Const.N}'
    AND tr.exposure_yn = '${YnFlag.Const.Y}'${
            if (isFindExposing) {
                params["mId"] = mId
                """
    AND (tr.blind_yn = '${YnFlag.Const.N}' OR tr.review_m_id = :mId)"""
            } else {
                ""
            }
        }
"""

        return sqlQueryWithEm.selectOne(query, params, Review20::class.java)
    }

    override fun searchByReviewSeqSns(reviewSeq: BigInteger, mId: Long, isFindExposing: Boolean): ReviewSns? {
        val params = hashMapOf<String, Any>(
                "reviewSeq" to reviewSeq
        )

        val query = """
${execSearchSingleProductQuerySns("ReviewEmRepository.searchByReviewSeqSns")}
WHERE tr.review_seq = :reviewSeq
    AND tr.del_yn = '${YnFlag.Const.N}'
    AND tr.exposure_yn = '${YnFlag.Const.Y}'${
            if (isFindExposing) {
                params["mId"] = mId
                """
    AND (tr.blind_yn = '${YnFlag.Const.N}' OR tr.review_m_id = :mId)"""
            } else {
                ""
            }
        }
"""

        return sqlQueryWithEm.selectOne(query, params, ReviewSns::class.java)
    }

    override fun searchByReviewSeqSnsV4(reviewSeq: BigInteger, mId: Long, isFindExposing: Boolean): ReviewSns? {
        val params = hashMapOf<String, Any>(
                "reviewSeq" to reviewSeq
        )

        val query = """
${execSearchSingleProductQuerySnsV4("ReviewEmRepository.searchByReviewSeqSnsV4")}
WHERE tr.review_seq = :reviewSeq
    AND tr.del_yn = '${YnFlag.Const.N}'
    AND tr.exposure_yn = '${YnFlag.Const.Y}'${
            if (isFindExposing) {
                params["mId"] = mId
                """
    AND (tr.blind_yn = '${YnFlag.Const.N}' OR tr.review_m_id = :mId)"""
            } else {
                ""
            }
        }
    AND (tr.prod_no = 0 OR tvbpi.prod_no IS NOT NULL)
"""

        return sqlQueryWithEm.selectOne(query, params, ReviewSns::class.java)
    }

    // 단일 상품 검색 (상품 상세)
    override fun searchByProdNo(prodNo: BigInteger, sortType: Review20SortType, viewScoreType: Review20ViewScoreType,
                                page: Long, limit: Long
    ): List<Review20> {
        val params = hashMapOf<String, Any>(
                "prodNo" to prodNo,
                "offset" to PaginationUtil.getOffsetByPage(page, limit),
                "limit" to limit
        )

        val query = """
${execSearchSingleProductQuery("ReviewEmRepository.searchByProdNo")}
WHERE tr.prod_no = :prodNo
    AND tr.blind_yn = '${YnFlag.Const.N}'
    AND tr.del_yn = '${YnFlag.Const.N}'
    AND tr.exposure_yn = '${YnFlag.Const.Y}'${
            if (viewScoreType != Review20ViewScoreType.TOTAL) {
                params["satisfaction"] = viewScoreType.satisfaction
                """
    AND tr.order_satisfaction = :satisfaction"""
            } else {
                ""
            }
        }
ORDER BY ${
            when (sortType) {
                Review20SortType.BEST     -> {
                    "tr.score DESC, tr.review_seq DESC"
                }

                Review20SortType.RECENTLY -> {
                    "tr.review_seq DESC"
                }
            }
        }
LIMIT :offset, :limit
"""

        return sqlQueryWithEm.select(query, params, Review20::class.java)
    }

    override fun searchByProdNoWithParentProd(prodNo: BigInteger, sortType: Review20SortType, viewScoreType: Review20ViewScoreType,
                                              page: Long, limit: Long
    ): List<Review20> {
        val params = hashMapOf<String, Any>(
                "prodNo" to prodNo,
                "offset" to PaginationUtil.getOffsetByPage(page, limit),
                "limit" to limit
        )

        val query = """
${execSearchSingleProductWithParentQuery("ReviewEmRepository.searchByProdNoWithParentProd")}
WHERE tr.blind_yn = '${YnFlag.Const.N}'
    AND tr.del_yn = '${YnFlag.Const.N}'
    AND tr.exposure_yn = '${YnFlag.Const.Y}'${
            if (viewScoreType != Review20ViewScoreType.TOTAL) {
                params["satisfaction"] = viewScoreType.satisfaction
                """
    AND tr.order_satisfaction = :satisfaction"""
            } else {
                ""
            }
        }
ORDER BY ${
            when (sortType) {
                Review20SortType.BEST     -> {
                    "tr.score DESC, tr.review_seq DESC"
                }

                Review20SortType.RECENTLY -> {
                    "tr.review_seq DESC"
                }
            }
        }
LIMIT :offset, :limit
"""

        return sqlQueryWithEm.select(query, params, Review20::class.java)
    }

    override fun searchByProdNoSns(prodNo: BigInteger,
                                   sortType: ReviewSnsSortType,
                                   page: Long,
                                   limit: Long,
                                   bestReviewSeqs: List<BigInteger>?
    ): List<ReviewSns> {
        val params = hashMapOf<String, Any>(
                "prodNo" to prodNo,
                "offset" to PaginationUtil.getOffsetByPage(page, limit),
                "limit" to limit
        )

        val exceptBestReviewsConditon = if (null != bestReviewSeqs && bestReviewSeqs.isNotEmpty()) {
            params.put("bestReviewSeqs", bestReviewSeqs)
            "AND tr.review_seq NOT IN (:bestReviewSeqs)"
        } else {
            ""
        }

        val query = """
${execSearchSingleProductQuerySns("ReviewEmRepository.searchByProdNoSns")}
WHERE tr.prod_no = :prodNo
    AND tr.blind_yn = '${YnFlag.Const.N}'
    AND tr.del_yn = '${YnFlag.Const.N}'
    AND tr.exposure_yn = '${YnFlag.Const.Y}'${
            if (sortType == ReviewSnsSortType.BEST) {
                val dateLimit = LocalDate.now().minusMonths(6)
                """ AND tr.reg_date >= '$dateLimit'
                AND ${QueryUtil.Constants.tbReviewBestExposeCondition}
                AND ${QueryUtil.Constants.isExposeReviewSns}
            """
            } else {
                ""
            }
        }
        $exceptBestReviewsConditon
ORDER By ${
            when (sortType) {
                ReviewSnsSortType.RECENTLY            -> {
                    "tr.review_seq DESC"
                }

                ReviewSnsSortType.HIGHER_SATISFACTION -> {
                    "tr.total_satisfaction DESC, tr.review_seq DESC"
                }

                ReviewSnsSortType.LOWER_SATISFACTION  -> {
                    "tr.total_satisfaction ASC, tr.review_seq DESC"
                }

                ReviewSnsSortType.BEST                -> {
                    "tr.score DESC, tr.review_seq DESC"
                }

                ReviewSnsSortType.BEST_PLUS_RECENTLY  -> {
                    "" // 미사용
                }
            }
        } 
LIMIT :offset, :limit
"""

        return sqlQueryWithEm.select(query, params, ReviewSns::class.java)
    }

    override fun searchByProdNoSnsWithParentProd(prodNo: BigInteger,
                                                 sortType: ReviewSnsSortType,
                                                 page: Long,
                                                 limit: Long,
                                                 bestReviewSeqs: List<BigInteger>?
    ): List<ReviewSns> {
        val params = hashMapOf<String, Any>(
                "prodNo" to prodNo,
                "offset" to PaginationUtil.getOffsetByPage(page, limit),
                "limit" to limit
        )

        val exceptBestReviewsConditon = if (null != bestReviewSeqs && bestReviewSeqs.isNotEmpty()) {
            params.put("bestReviewSeqs", bestReviewSeqs)
            "AND tr.review_seq NOT IN (:bestReviewSeqs)"
        } else {
            ""
        }

        val query = """
${execSearchSingleProductWithParentProdQuerySns("ReviewEmRepository.searchByProdNoSnsWithParentProd")}
WHERE tr.blind_yn = '${YnFlag.Const.N}'
    AND tr.del_yn = '${YnFlag.Const.N}'
    AND tr.exposure_yn = '${YnFlag.Const.Y}'${
            if (sortType == ReviewSnsSortType.BEST) {
                val dateLimit = LocalDate.now().minusMonths(6)
                """ AND tr.reg_date >= '$dateLimit'
                AND ${QueryUtil.Constants.tbReviewBestExposeCondition}
                AND ${QueryUtil.Constants.isExposeReviewSns}
            """
            } else {
                ""
            }
        }
        $exceptBestReviewsConditon
ORDER By ${
            when (sortType) {
                ReviewSnsSortType.RECENTLY            -> {
                    "tr.review_seq DESC"
                }

                ReviewSnsSortType.HIGHER_SATISFACTION -> {
                    "tr.total_satisfaction DESC, tr.review_seq DESC"
                }

                ReviewSnsSortType.LOWER_SATISFACTION  -> {
                    "tr.total_satisfaction ASC, tr.review_seq DESC"
                }

                ReviewSnsSortType.BEST                -> {
                    "tr.score DESC, tr.review_seq DESC"
                }

                ReviewSnsSortType.BEST_PLUS_RECENTLY  -> {
                    "" // 미사용
                }
            }
        } 
LIMIT :offset, :limit
"""

        return sqlQueryWithEm.select(query, params, ReviewSns::class.java)
    }

    // 다수 상품 검색 (딜 상세)
    override fun searchByDealNo(dealNo: BigInteger, sortType: Review20SortType, viewScoreType: Review20ViewScoreType,
                                page: Long, limit: Long
    ): List<Review20> =
            execSearchMultipleProductQuery("ReviewEmRepository.searchByDealNo",
                                           dealNo, "wmp_public.deal_prod", "deal_no",
                                           sortType, viewScoreType, "", page, limit)

    override fun searchByDealNoWithParentProd(dealNo: BigInteger, sortType: Review20SortType, viewScoreType: Review20ViewScoreType,
                                              page: Long, limit: Long
    ): List<Review20> =
            execSearchMultipleProductWithParentProdQuery("ReviewEmRepository.searchByDealNoWithParentProd",
                                                         dealNo, "wmp_public.deal_prod", "deal_no",
                                                         sortType, viewScoreType, "", page, limit)

    override fun searchByDealNoSns(dealNo: BigInteger,
                                   sortType: ReviewSnsSortType,
                                   page: Long,
                                   limit: Long,
                                   photoReviewOnly: Boolean,
                                   bestReviewSeqs: List<BigInteger>?
    ): List<ReviewSns> =
            execSearchMultipleProductQuerySns("ReviewEmRepository.searchByDealNoSns",
                                              dealNo, "wmp_public.deal_prod", "deal_no",
                                              sortType, "", page, limit, photoReviewOnly, bestReviewSeqs)

    override fun searchByDealNoSnsWithParentProd(dealNo: BigInteger,
                                                 sortType: ReviewSnsSortType,
                                                 page: Long,
                                                 limit: Long,
                                                 photoReviewOnly: Boolean,
                                                 bestReviewSeqs: List<BigInteger>?
    ): List<ReviewSns> =
            execSearchMultipleProductWithParentProdQuerySns("ReviewEmRepository.searchByDealNoSnsWithParentProd",
                                                            dealNo, "wmp_public.deal_prod", "deal_no",
                                                            sortType, "", page, limit, photoReviewOnly, bestReviewSeqs)

    override fun searchByGCateCdAndLastReviewSeq(gCateCd: Long, firstReviewSeq: Long?, lastReviewSeq: Long, limit: Long)
            : List<ReviewSns> {
        val params = hashMapOf<String, Any>(
                "limit" to limit
        )

        val gCateCdClause = if (0 > gCateCd) {
            ""
        } else {
            params["gcate_cd"] = gCateCd
            "AND tvcgl.gcate_cd = :gcate_cd"
        }

        val firstReviewSeqClause = if (firstReviewSeq == null) {
            ""
        } else {
            params["firstReviewSeq"] = firstReviewSeq
            "AND tr.review_seq >= :firstReviewSeq"
        }

        val lastReviewSeqClause = if (0 > lastReviewSeq) {
            ""
        } else {
            params["lastReviewSeq"] = lastReviewSeq
            "AND tr.review_seq < :lastReviewSeq"
        }

        val query = """
${
            getSelectClauseSns("ReviewEmRepository.searchByGCateCdAndLastReviewSeq",
                               "temp",
                               "tr2",
                               "tu",
                               "temp",
                               "tvmri",
                               "tvbmi")
        }
FROM (
    SELECT STRAIGHT_JOIN 
           tr.review_seq,
           tvbpi.adult_limit_yn,
           tvbpi.review_disp,
           tvbpi.dcate_cd
    FROM tb_review tr
              INNER JOIN tb_view_basic_prod_info tvbpi ON tvbpi.prod_no = tr.prod_no
                ${QueryUtil.Constants.dealOrCategoryTvbpiJoinCondition}
              INNER JOIN tb_view_category_divide tvcd ON tvcd.dcate_cd = tvbpi.dcate_cd
              LEFT JOIN tb_view_mng_restriction_info tvmri2 ON tvmri2.restriction_division = '${RestrictionDivision.ADULT}'
                AND tvmri2.restriction_kind = '${RestrictionKind.DCATE_CD}' 
                AND tvmri2.cate_cd = tvbpi.dcate_cd
                AND tvmri2.use_yn = '${YnFlag.Const.Y}'
    WHERE 1=1
          $firstReviewSeqClause
          $lastReviewSeqClause
          AND ${QueryUtil.Constants.tbReviewExposeCondition}
          AND tvbpi.adult_limit_yn = '${YnFlag.Const.N}'
          AND tvmri2.restriction_seq IS NULL
          AND EXISTS (
                SELECT 1 
                FROM
                   tb_view_category_group_large tvcgl 
                   INNER JOIN tb_category tc ON tc.gcate_cd = tvcgl.gcate_cd 
                WHERE
                   tvcgl.lcate_cd = tvcd.lcate_cd 
                   AND tvcgl.use_yn = '${YnFlag.Const.Y}' 
                   $gCateCdClause 
                LIMIT 1
          )
    ORDER BY tr.review_seq DESC 
    LIMIT :limit
) temp
     INNER JOIN tb_review tr2 ON tr2.review_seq = temp.review_seq
     LEFT JOIN tb_view_mng_restriction_info tvmri ON tvmri.restriction_division = '${RestrictionDivision.REVIEW}'
       AND tvmri.restriction_kind = '${RestrictionKind.DCATE_CD}' 
       AND tvmri.cate_cd = temp.dcate_cd
     INNER JOIN tb_user tu ON tr2.review_m_id = tu.m_id
     INNER JOIN tb_view_basic_member_info tvbmi on tr2.review_m_id = tvbmi.m_id
ORDER BY temp.review_seq DESC
"""
        return sqlQueryWithEm.select(query, params, ReviewSns::class.java)
    }

    // 다수 상품 검색 (카테고리 상세)
    override fun searchByCatalogId(catalogId: Long, sortType: Review20SortType, viewScoreType: Review20ViewScoreType,
                                   page: Long, limit: Long
    ): List<Review20> =
            execSearchMultipleProductQuery("ReviewEmRepository.searchByCatalogId",
                                           catalogId,
                                           "wsin_ctlg_buycdt_set_prod_mapping",
                                           "ctlg_seq",
                                           sortType,
                                           viewScoreType,
                                           "AND joinTable.exposure_unit_type != '${CatalogExposureUnitType.PRODUCT}'",
                                           page,
                                           limit)

    // 다수 상품 검색 (카테고리 상세 - 부모상품 추가)
    override fun searchByCatalogIdWithParentProd(catalogId: Long, sortType: Review20SortType, viewScoreType: Review20ViewScoreType,
                                                 page: Long, limit: Long
    ): List<Review20> =
            execSearchMultipleProductWithParentProdQuery("ReviewEmRepository.searchByCatalogIdWithParentProd",
                                                         catalogId,
                                                         "wsin_ctlg_buycdt_set_prod_mapping",
                                                         "ctlg_seq",
                                                         sortType,
                                                         viewScoreType,
                                                         "AND joinTable.exposure_unit_type != '${CatalogExposureUnitType.PRODUCT}'",
                                                         page,
                                                         limit)

    // 다수 상품 검색 (카테고리 상세)
    override fun searchByCatalogIdSns(catalogId: Long, sortType: ReviewSnsSortType, page: Long, limit: Long,
                                      photoReviewOnly: Boolean, bestReviewSeqs: List<BigInteger>?
    ): List<ReviewSns> =
            execSearchMultipleProductQuerySns("ReviewEmRepository.searchByCatalogIdSns",
                                              catalogId,
                                              "wsin_ctlg_buycdt_set_prod_mapping",
                                              "ctlg_seq",
                                              sortType,
                                              "AND joinTable.exposure_unit_type != '${CatalogExposureUnitType.PRODUCT}'",
                                              page,
                                              limit,
                                              photoReviewOnly,
                                              bestReviewSeqs)

    // 다수 상품 검색 (카테고리 상세)
    override fun searchByCatalogIdSnsWithParentProd(catalogId: Long, sortType: ReviewSnsSortType, page: Long, limit: Long,
                                                    photoReviewOnly: Boolean, bestReviewSeqs: List<BigInteger>?
    ): List<ReviewSns> =
            execSearchMultipleProductWithParentProdQuerySns("ReviewEmRepository.searchByCatalogIdSnsWithParentProd",
                                                            catalogId,
                                                            "wsin_ctlg_buycdt_set_prod_mapping",
                                                            "ctlg_seq",
                                                            sortType,
                                                            "AND joinTable.exposure_unit_type != '${CatalogExposureUnitType.PRODUCT}'",
                                                            page,
                                                            limit,
                                                            photoReviewOnly,
                                                            bestReviewSeqs)

    override fun searchByCatalogIdSnsAndLastReviewSeq(catalogId: Long,
                                                      sortType: ReviewSnsSortType,
                                                      page: Long,
                                                      limit: Long,
                                                      photoReviewOnly: Boolean,
                                                      bestReviewSeqs: List<BigInteger>?,
                                                      lastReviewSeq: BigInteger?,
                                                      lastCommonInfo: Long?
    ): List<ReviewSns> =
            execSearchMultipleProductQuerySns("ReviewEmRepository.searchByCatalogIdSnsAndLastReviewSeq",
                                              catalogId,
                                              "wsin_ctlg_buycdt_set_prod_mapping",
                                              "ctlg_seq",
                                              sortType,
                                              "AND joinTable.exposure_unit_type != '${CatalogExposureUnitType.PRODUCT}'",
                                              page,
                                              limit,
                                              photoReviewOnly,
                                              bestReviewSeqs,
                                              lastReviewSeq,
                                              lastCommonInfo)

    override fun searchByCatalogIdSnsAndLastReviewSeqWithParentProd(catalogId: Long,
                                                                    sortType: ReviewSnsSortType,
                                                                    page: Long,
                                                                    limit: Long,
                                                                    photoReviewOnly: Boolean,
                                                                    bestReviewSeqs: List<BigInteger>?,
                                                                    lastReviewSeq: BigInteger?,
                                                                    lastCommonInfo: Long?
    ): List<ReviewSns> =
            execSearchMultipleProductQuerySnsWithParentProd("ReviewEmRepository.searchByCatalogIdSnsAndLastReviewSeqWithParentProd",
                                                            catalogId,
                                                            "wsin_ctlg_buycdt_set_prod_mapping",
                                                            "ctlg_seq",
                                                            sortType,
                                                            "AND joinTable.exposure_unit_type != '${CatalogExposureUnitType.PRODUCT}'",
                                                            page,
                                                            limit,
                                                            photoReviewOnly,
                                                            bestReviewSeqs,
                                                            lastReviewSeq,
                                                            lastCommonInfo)

    // 다수 상품 검색 (브랜드스토어)
    override fun searchByBrandStoreSeq(brandStoreSeq: BigInteger, minOrderSatisfaction: Int,
                                       page: Long, limit: Long
    ): List<Review20> {
        val queryId = "ReviewEmRepository.searchByBrandStoreSeq"
        val params = hashMapOf<String, Any>()
        val query = """
/* $hintPrefix $queryId */
${getSelectClauseSimple(queryId, "best", "tr2", "tu", "best", "tvbmi")}
   , ${QueryUtil.Constants.getIsExposeReviewByAliasSubQuery("best")} AS is_expose_review
FROM (
    SELECT 
        tr.review_seq,
        prd.adult_limit_yn,
        prd.review_disp,
        prd.dcate_cd
    FROM tb_review tr
        INNER JOIN (
            SELECT
                tvbpi.prod_no
                , tvbpi.adult_limit_yn
                , tvbpi.review_disp
                , tvbpi.dcate_cd
            FROM
                tb_view_basic_prod_info tvbpi
                INNER JOIN tb_view_basic_brand_info tvbbi 
                    ON tvbpi.brand_no = tvbbi.brand_no
                    AND tvbbi.use_yn = '${YnFlag.Const.Y}'   
                INNER JOIN (
                    SELECT
                        tvbsb.brand_no
                    FROM                     
                        tb_view_brand_store_brand_info AS tvbsb                            
                    WHERE
                        tvbsb.brand_store_seq = :brandStoreSeq
                        AND tvbsb.brand_store_use_yn = '${YnFlag.Const.Y}'
                ) AS bsb 
                    ON bsb.brand_no = tvbbi.brand_no
                INNER JOIN (
                    SELECT
                        tvbsp.partner_id AS company_id
                    FROM
                        tb_view_brand_store_partner_info AS tvbsp
                    WHERE tvbsp.brand_store_seq = :brandStoreSeq
                        AND tvbsp.brand_store_use_yn = '${YnFlag.Const.Y}' 
                ) AS ptn 
                    ON tvbpi.company_id = ptn.company_id     
            WHERE
                ${QueryUtil.Constants.dealOrCategoryTvbpiCondition}
        ) AS prd
            ON tr.prod_no = prd.prod_no        
    WHERE 
        ${QueryUtil.Constants.tbReviewExposeCondition}
        AND tr.order_satisfaction >= :minOrderSatisfaction
) AS best
    INNER JOIN tb_review AS tr2
        ON best.review_seq = tr2.review_seq
    INNER JOIN tb_user AS tu
        ON tr2.review_m_id = tu.m_id
    INNER JOIN tb_view_basic_member_info AS tvbmi
        ON tr2.review_m_id = tvbmi.m_id
ORDER BY 
    tr2.score DESC, tr2.review_seq DESC
LIMIT :offset, :limit
"""
        params["brandStoreSeq"] = brandStoreSeq
        params["minOrderSatisfaction"] = minOrderSatisfaction
        params["offset"] = PaginationUtil.getOffsetByPage(page, limit)
        params["limit"] = limit

        return sqlQueryWithEm.select(query, params, Review20::class.java)
    }

    private fun getSelectClause(queryId: String,
                                tr1: String,
                                tr2: String,
                                tu: String,
                                tvbpi: String,
                                tvmri: String,
                                tvbmi: String
    ): String = """
/* $hintPrefix $queryId */
SELECT $tr1.review_seq,
       $tr2.prod_no,
       $tr2.order_opt_no,
       $tr2.prod_nm,
       $tr2.opt_title,
       $tr2.review_m_id,
       $tr2.blind_yn,
       $tr2.experience_group_yn,
       $tr2.order_satisfaction,
       $tr2.content,
       $tr2.review_content,
       $tr2.helpful_count,
       $tr2.reg_date,
       $tu.expose_name_yn,
       $tu.nickname,
       $tu.profile_image_uri,
       $tvbpi.adult_limit_yn = '${YnFlag.Const.Y}' AS is_adult,
       ${QueryUtil.Constants.getIsExposeReviewByAlias(tvbpi, tvmri)} AS is_expose_review,
       $tvbmi.user_name,
       $tvbmi.user_status"""

    private fun getSelectClauseWithParentProd(queryId: String,
                                              tr1: String,
                                              tr2: String,
                                              tr3: String,
                                              tu: String,
                                              tvbpi: String,
                                              tvmri: String,
                                              tvbmi: String
    ): String = """
/* $hintPrefix $queryId */
SELECT $tr1.review_seq,
       $tr3.origin_prod_no AS prod_no,
       $tr2.order_opt_no,
       $tr2.prod_nm,
       $tr2.opt_title,
       $tr2.review_m_id,
       $tr2.blind_yn,
       $tr2.experience_group_yn,
       $tr2.order_satisfaction,
       $tr2.content,
       $tr2.review_content,
       $tr2.helpful_count,
       $tr2.reg_date,
       $tu.expose_name_yn,
       $tu.nickname,
       $tu.profile_image_uri,
       $tvbpi.adult_limit_yn = '${YnFlag.Const.Y}' AS is_adult,
       ${QueryUtil.Constants.getIsExposeReviewByAlias(tvbpi, tvmri)} AS is_expose_review,
       $tvbmi.user_name,
       $tvbmi.user_status"""

    private fun getSelectClauseWithParentProd(queryId: String,
                                              tr1: String,
                                              tr2: String,
                                              tu: String,
                                              tvbpi: String,
                                              tvmri: String,
                                              tvbmi: String
    ): String = """
/* $hintPrefix $queryId */
SELECT $tr1.review_seq,
       $tr1.origin_prod_no AS prod_no,
       $tr2.order_opt_no,
       $tr2.prod_nm,
       $tr2.opt_title,
       $tr2.review_m_id,
       $tr2.blind_yn,
       $tr2.experience_group_yn,
       $tr2.order_satisfaction,
       $tr2.content,
       $tr2.review_content,
       $tr2.helpful_count,
       $tr2.reg_date,
       $tu.expose_name_yn,
       $tu.nickname,
       $tu.profile_image_uri,
       $tvbpi.adult_limit_yn = '${YnFlag.Const.Y}' AS is_adult,
       ${QueryUtil.Constants.getIsExposeReviewByAlias(tvbpi, tvmri)} AS is_expose_review,
       $tvbmi.user_name,
       $tvbmi.user_status"""

    private fun getSelectClauseSns(queryId: String,
                                   tr1: String,
                                   tr2: String,
                                   tu: String,
                                   tvbpi: String,
                                   tvmri: String,
                                   tvbmi: String
    ): String = """
/* $hintPrefix $queryId */
SELECT $tr1.review_seq,
       $tr2.prod_no,
       $tr2.order_opt_no,
       $tr2.prod_nm,
       $tr2.opt_title,
       $tr2.review_m_id,
       $tr2.blind_yn,
       $tr2.experience_group_yn,
       $tr2.order_satisfaction,
       $tr2.content,
       $tr2.review_content,
       $tr2.helpful_count,
       $tr2.reg_date,
       $tu.expose_name_yn,
       $tu.nickname,
       $tu.profile_image_uri,
       COALESCE($tvbpi.adult_limit_yn, '${YnFlag.Const.N}') = '${YnFlag.Const.Y}' AS is_adult,
       ${QueryUtil.Constants.getIsExposeReviewByAliasSns(tvbpi, tvmri)} AS is_expose_review,
       $tvbmi.user_name,
       $tvbmi.user_status"""

    private fun getSelectClauseSnsWithParentProdByProd(queryId: String,
                                                       tr1: String,
                                                       tr2: String,
                                                       tr3: String,
                                                       tu: String,
                                                       tvbpi: String,
                                                       tvmri: String,
                                                       tvbmi: String
    ): String = """
/* $hintPrefix $queryId */
SELECT $tr1.review_seq,
       $tr3.origin_prod_no AS prod_no,
       $tr2.order_opt_no,
       $tr2.prod_nm,
       $tr2.opt_title,
       $tr2.review_m_id,
       $tr2.blind_yn,
       $tr2.experience_group_yn,
       $tr2.order_satisfaction,
       $tr2.content,
       $tr2.review_content,
       $tr2.helpful_count,
       $tr2.reg_date,
       $tu.expose_name_yn,
       $tu.nickname,
       $tu.profile_image_uri,
       COALESCE($tvbpi.adult_limit_yn, '${YnFlag.Const.N}') = '${YnFlag.Const.Y}' AS is_adult,
       ${QueryUtil.Constants.getIsExposeReviewByAliasSns(tvbpi, tvmri)} AS is_expose_review,
       $tvbmi.user_name,
       $tvbmi.user_status"""

    private fun getSelectClauseSnsWithParentProd(queryId: String,
                                                 tr1: String,
                                                 tr2: String,
                                                 tu: String,
                                                 tvbpi: String,
                                                 tvmri: String,
                                                 tvbmi: String
    ): String = """
/* $hintPrefix $queryId */
SELECT $tr1.review_seq,
       $tr1.origin_prod_no AS prod_no,
       $tr2.order_opt_no,
       $tr2.prod_nm,
       $tr2.opt_title,
       $tr2.review_m_id,
       $tr2.blind_yn,
       $tr2.experience_group_yn,
       $tr2.order_satisfaction,
       $tr2.content,
       $tr2.review_content,
       $tr2.helpful_count,
       $tr2.reg_date,
       $tu.expose_name_yn,
       $tu.nickname,
       $tu.profile_image_uri,
       COALESCE($tvbpi.adult_limit_yn, '${YnFlag.Const.N}') = '${YnFlag.Const.Y}' AS is_adult,
       ${QueryUtil.Constants.getIsExposeReviewByAliasSns(tvbpi, tvmri)} AS is_expose_review,
       $tvbmi.user_name,
       $tvbmi.user_status"""

    private fun getSelectClauseSnsPhotoReviewOnly(queryId: String,
                                                  tr1: String,
                                                  tr2: String,
                                                  tu: String,
                                                  tvbpi: String,
                                                  tvbmi: String
    ): String = """
/* $hintPrefix $queryId */
SELECT $tr1.review_seq,
       $tr2.prod_no,
       $tr2.order_opt_no,
       $tr2.prod_nm,
       $tr2.opt_title,
       $tr2.review_m_id,
       $tr2.blind_yn,
       $tr2.experience_group_yn,
       $tr2.order_satisfaction,
       $tr2.content,
       $tr2.review_content,
       $tr2.helpful_count,
       $tr2.reg_date,
       $tu.expose_name_yn,
       $tu.nickname,
       $tu.profile_image_uri,
       $tvbpi.adult_limit_yn = '${YnFlag.Const.Y}' AS is_adult,
       TRUE AS is_expose_review,
       $tvbmi.user_name,
       $tvbmi.user_status"""

    private fun getSelectClauseSnsPhotoReviewOnlyWithParentProd(queryId: String,
                                                                tr1: String,
                                                                tr2: String,
                                                                tu: String,
                                                                tvbpi: String,
                                                                tvbmi: String
    ): String = """
/* $hintPrefix $queryId */
SELECT $tr1.review_seq,
       $tr1.origin_prod_no AS prod_no,
       $tr2.order_opt_no,
       $tr2.prod_nm,
       $tr2.opt_title,
       $tr2.review_m_id,
       $tr2.blind_yn,
       $tr2.experience_group_yn,
       $tr2.order_satisfaction,
       $tr2.content,
       $tr2.review_content,
       $tr2.helpful_count,
       $tr2.reg_date,
       $tu.expose_name_yn,
       $tu.nickname,
       $tu.profile_image_uri,
       $tvbpi.adult_limit_yn = '${YnFlag.Const.Y}' AS is_adult,
       TRUE AS is_expose_review,
       $tvbmi.user_name,
       $tvbmi.user_status"""

    private fun getSelectClauseSimple(queryId: String,
                                      tr1: String,
                                      tr2: String,
                                      tu: String,
                                      tvbpi: String,
                                      tvbmi: String
    ): String = """
/* $hintPrefix $queryId */
SELECT $tr1.review_seq,
       $tr2.prod_no,
       $tr2.order_opt_no,
       $tr2.prod_nm,
       $tr2.opt_title,
       $tr2.review_m_id,
       $tr2.blind_yn,
       $tr2.experience_group_yn,
       $tr2.order_satisfaction,
       $tr2.content,
       $tr2.review_content,
       $tr2.helpful_count,
       $tr2.reg_date,
       $tu.expose_name_yn,
       $tu.nickname,
       $tu.profile_image_uri,
       $tvbpi.adult_limit_yn = '${YnFlag.Const.Y}' AS is_adult,
       $tvbmi.user_name,
       $tvbmi.user_status"""

    private fun execSearchSingleProductQuery(queryId: String): String = """
${getSelectClause(queryId, "tr", "tr", "tu", "tvbpi", "tvmri", "tvbmi")}
FROM tb_review tr
    INNER JOIN tb_user tu ON tr.review_m_id = tu.m_id
    INNER JOIN tb_view_basic_member_info tvbmi ON tr.review_m_id = tvbmi.m_id
    INNER JOIN tb_view_basic_prod_info tvbpi ON tr.prod_no = tvbpi.prod_no
    LEFT JOIN tb_view_mng_restriction_info tvmri ON tvmri.restriction_division = '${RestrictionDivision.REVIEW}'
        AND tvmri.restriction_kind = '${RestrictionKind.DCATE_CD}'
        AND tvmri.cate_cd = tvbpi.dcate_cd"""

    private fun execSearchSingleProductWithParentQuery(queryId: String): String = """
${getSelectClauseWithParentProd(queryId, "tr", "tr", "prod_list", "tu", "tvbpi", "tvmri", "tvbmi")}
FROM tb_review tr
    INNER JOIN tb_user tu ON tr.review_m_id = tu.m_id
    INNER JOIN tb_view_basic_member_info tvbmi ON tr.review_m_id = tvbmi.m_id
    INNER JOIN tb_view_basic_prod_info tvbpi ON tr.prod_no = tvbpi.prod_no
    INNER JOIN (${QueryUtil.Constants.selectProdWithParentProd}) prod_list on tvbpi.prod_no = prod_list.prod_no
    LEFT JOIN tb_view_mng_restriction_info tvmri ON tvmri.restriction_division = '${RestrictionDivision.REVIEW}'
        AND tvmri.restriction_kind = '${RestrictionKind.DCATE_CD}'
        AND tvmri.cate_cd = tvbpi.dcate_cd"""

    private fun execSearchSingleProductQuerySns(queryId: String): String = """
${getSelectClauseSns(queryId, "tr", "tr", "tu", "tvbpi", "tvmri", "tvbmi")}
FROM tb_review tr
    INNER JOIN tb_user tu ON tr.review_m_id = tu.m_id
    INNER JOIN tb_view_basic_member_info tvbmi ON tr.review_m_id = tvbmi.m_id
    INNER JOIN tb_view_basic_prod_info tvbpi ON tr.prod_no = tvbpi.prod_no
    LEFT JOIN tb_view_mng_restriction_info tvmri ON tvmri.restriction_division = '${RestrictionDivision.REVIEW}'
        AND tvmri.restriction_kind = '${RestrictionKind.DCATE_CD}'
        AND tvmri.cate_cd = tvbpi.dcate_cd"""

    private fun execSearchSingleProductWithParentProdQuerySns(queryId: String): String = """
${getSelectClauseSnsWithParentProdByProd(queryId, "tr", "tr", "prod_list", "tu", "tvbpi", "tvmri", "tvbmi")}
FROM tb_review tr
    INNER JOIN tb_user tu ON tr.review_m_id = tu.m_id
    INNER JOIN tb_view_basic_member_info tvbmi ON tr.review_m_id = tvbmi.m_id
    INNER JOIN tb_view_basic_prod_info tvbpi ON tr.prod_no = tvbpi.prod_no
    INNER JOIN (${QueryUtil.Constants.selectProdWithParentProd}) prod_list on tvbpi.prod_no = prod_list.prod_no
    LEFT JOIN tb_view_mng_restriction_info tvmri ON tvmri.restriction_division = '${RestrictionDivision.REVIEW}'
        AND tvmri.restriction_kind = '${RestrictionKind.DCATE_CD}'
        AND tvmri.cate_cd = tvbpi.dcate_cd"""

    private fun execSearchSingleProductQuerySnsV4(queryId: String): String = """
${getSelectClauseSns(queryId, "tr", "tr", "tu", "tvbpi", "tvmri", "tvbmi")}
FROM tb_review tr
    INNER JOIN tb_user tu ON tr.review_m_id = tu.m_id
    INNER JOIN tb_view_basic_member_info tvbmi ON tr.review_m_id = tvbmi.m_id
    LEFT JOIN tb_view_basic_prod_info tvbpi ON tr.prod_no = tvbpi.prod_no
    LEFT JOIN tb_view_mng_restriction_info tvmri ON tvmri.restriction_division = '${RestrictionDivision.REVIEW}'
        AND tvmri.restriction_kind = '${RestrictionKind.DCATE_CD}'
        AND tvmri.cate_cd = tvbpi.dcate_cd"""

    private fun execSearchMultipleProductQuery(queryId: String,
                                               searchNo: Number,
                                               searchTable: String,
                                               searchKey: String,
                                               sortType: Review20SortType,
                                               viewScoreType: Review20ViewScoreType,
                                               extensionWhereClause: String,
                                               page: Long,
                                               limit: Long
    ): List<Review20> {
        val params = hashMapOf<String, Any>(
                searchKey to searchNo
        )

        val query = """
/* $hintPrefix $queryId */
${getSelectClause(queryId, "temp", "tr2", "tu", "temp", "tvmri", "tvbmi")}
FROM (
         SELECT tr.review_seq,
                tvbpi.adult_limit_yn,
                tvbpi.review_disp,
                tvbpi.dcate_cd, 
                CONCAT(
                ${
            when (sortType) {
                Review20SortType.BEST     -> {
                    "LPAD(CAST(tr.score AS DECIMAL(10, 2)), 10, 0),"
                }

                Review20SortType.RECENTLY -> {
                    ""
                }
            }
        }
                    LPAD(tr.review_seq, 12, 0)
                ) AS sort_key
        FROM tb_review tr
                  INNER JOIN $searchTable joinTable ON tr.prod_no = joinTable.prod_no
                    AND joinTable.use_yn = '${UpperYnFlag.Const.Y}'
                  INNER JOIN tb_view_basic_prod_info tvbpi ON tr.prod_no = tvbpi.prod_no
                    ${QueryUtil.Constants.dealOrCategoryTvbpiJoinCondition}
        WHERE joinTable.${searchKey} = :${searchKey}
            $extensionWhereClause
            AND tr.blind_yn = '${YnFlag.Const.N}'
            AND tr.del_yn = '${YnFlag.Const.N}'
            AND tr.exposure_yn = '${YnFlag.Const.Y}'${
            if (viewScoreType != Review20ViewScoreType.TOTAL) {
                params["satisfaction"] = viewScoreType.satisfaction
                """
           AND tr.order_satisfaction = :satisfaction""".trimIndent()
            } else {
                ""
            }
        }
        ORDER BY ${
            when (sortType) {
                Review20SortType.BEST     -> {
                    "tr.score DESC, "
                }

                Review20SortType.RECENTLY -> {
                    ""
                }
            }
        }tr.review_seq DESC
        LIMIT :offset, :limit
     ) temp
         INNER JOIN tb_review tr2 ON tr2.review_seq = temp.review_seq
         LEFT JOIN tb_view_mng_restriction_info tvmri ON tvmri.restriction_division = '${RestrictionDivision.REVIEW}'
           AND tvmri.restriction_kind = '${RestrictionKind.DCATE_CD}' 
           AND tvmri.cate_cd = temp.dcate_cd
         INNER JOIN tb_user tu ON tr2.review_m_id = tu.m_id
         INNER JOIN tb_view_basic_member_info tvbmi on tr2.review_m_id = tvbmi.m_id
     ORDER BY
        temp.sort_key DESC
"""

        params["offset"] = PaginationUtil.getOffsetByPage(page, limit)
        params["limit"] = limit

        return sqlQueryWithEm.select(query, params, Review20::class.java)
    }

    private fun execSearchMultipleProductWithParentProdQuery(queryId: String,
                                                             searchNo: Number,
                                                             searchTable: String,
                                                             searchKey: String,
                                                             sortType: Review20SortType,
                                                             viewScoreType: Review20ViewScoreType,
                                                             extensionWhereClause: String,
                                                             page: Long,
                                                             limit: Long
    ): List<Review20> {
        val params = hashMapOf<String, Any>(
                searchKey to searchNo
        )
        val query = """
/* $hintPrefix $queryId */
${getSelectClauseWithParentProd(queryId, "temp", "tr2", "tu", "temp", "tvmri", "tvbmi")}
FROM (
         SELECT tr.review_seq,
                tvbpi.adult_limit_yn,
                tvbpi.review_disp,
                tvbpi.dcate_cd, 
                CONCAT(
                ${
            when (sortType) {
                Review20SortType.BEST     -> {
                    "LPAD(CAST(tr.score AS DECIMAL(10, 2)), 10, 0),"
                }

                Review20SortType.RECENTLY -> {
                    ""
                }
            }
        }
                    LPAD(tr.review_seq, 12, 0)
                ) AS sort_key,
                prod_list.origin_prod_no
        FROM tb_review tr    
                 INNER JOIN (
                   ${getSelectFromClauseForReviewParentProd(searchTable, searchKey, extensionWhereClause)}
                 ) prod_list ON tr.prod_no = prod_list.prod_no 
                 INNER JOIN tb_view_basic_prod_info tvbpi ON prod_list.prod_no = tvbpi.prod_no
        WHERE tr.blind_yn = '${YnFlag.Const.N}'
            AND tr.del_yn = '${YnFlag.Const.N}'
            AND tr.exposure_yn = '${YnFlag.Const.Y}'${
            if (viewScoreType != Review20ViewScoreType.TOTAL) {
                params["satisfaction"] = viewScoreType.satisfaction
                """
           AND tr.order_satisfaction = :satisfaction""".trimIndent()
            } else {
                ""
            }
        }
        ORDER BY ${
            when (sortType) {
                Review20SortType.BEST     -> {
                    "tr.score DESC, "
                }

                Review20SortType.RECENTLY -> {
                    ""
                }
            }
        }tr.review_seq DESC
        LIMIT :offset, :limit
     ) temp
         INNER JOIN tb_review tr2 ON tr2.review_seq = temp.review_seq
         LEFT JOIN tb_view_mng_restriction_info tvmri ON tvmri.restriction_division = '${RestrictionDivision.REVIEW}'
           AND tvmri.restriction_kind = '${RestrictionKind.DCATE_CD}' 
           AND tvmri.cate_cd = temp.dcate_cd
         INNER JOIN tb_user tu ON tr2.review_m_id = tu.m_id
         INNER JOIN tb_view_basic_member_info tvbmi on tr2.review_m_id = tvbmi.m_id
     ORDER BY
        temp.sort_key DESC
"""

        params["offset"] = PaginationUtil.getOffsetByPage(page, limit)
        params["limit"] = limit

        return sqlQueryWithEm.select(query, params, Review20::class.java)
    }

    private fun execSearchMultipleProductQuerySns(queryId: String,
                                                  searchNo: Number,
                                                  searchTable: String,
                                                  searchKey: String,
                                                  sortType: ReviewSnsSortType,
                                                  extensionWhereClause: String,
                                                  page: Long,
                                                  limit: Long,
                                                  photoReviewOnly: Boolean,
                                                  bestReviewSeqs: List<BigInteger>?
    ): List<ReviewSns> {
        val params = hashMapOf<String, Any>(
                searchKey to searchNo
        )

        val exceptBestReviewsConditon = if (null != bestReviewSeqs && bestReviewSeqs.isNotEmpty()) {
            params.put("bestReviewSeqs", bestReviewSeqs)
            "AND tr.review_seq NOT IN (:bestReviewSeqs)"
        } else {
            ""
        }

        val query = if (photoReviewOnly) {
            """
${getSelectClauseSnsPhotoReviewOnly(queryId, "temp", "tr2", "tu", "temp", "tvbmi")}
FROM (
         SELECT tr.review_seq,
                tvbpi.adult_limit_yn,
                tvbpi.review_disp,
                tvbpi.dcate_cd, 
                CONCAT(
                ${
                when (sortType) {
                    ReviewSnsSortType.BEST_PLUS_RECENTLY, ReviewSnsSortType.RECENTLY -> {
                        ""
                    }

                    ReviewSnsSortType.HIGHER_SATISFACTION                            -> {
                        "LPAD(tr.total_satisfaction, 3, 0),"
                    }

                    ReviewSnsSortType.LOWER_SATISFACTION                             -> {
                        "(255 - tr.total_satisfaction),"
                    }

                    ReviewSnsSortType.BEST                                           -> {
                        "LPAD(CAST(tr.score AS DECIMAL(10, 2)), 10, 0),"
                    }
                }
            }
                    LPAD(tr.review_seq, 12, 0)
                ) AS sort_key
        FROM tb_review tr
                  INNER JOIN $searchTable joinTable ON tr.prod_no = joinTable.prod_no
                    AND joinTable.use_yn = '${UpperYnFlag.Const.Y}'
                  INNER JOIN tb_view_basic_prod_info tvbpi ON tr.prod_no = tvbpi.prod_no
                    ${QueryUtil.Constants.dealOrCategoryTvbpiJoinCondition}
                  LEFT JOIN tb_view_mng_restriction_info tvmri ON tvmri.restriction_division = '${RestrictionDivision.REVIEW}'
                    AND tvmri.restriction_kind = '${RestrictionKind.DCATE_CD}' 
                    AND tvmri.cate_cd = tvbpi.dcate_cd                      
        WHERE joinTable.${searchKey} = :${searchKey}
            $extensionWhereClause
            AND tr.blind_yn = '${YnFlag.Const.N}'
            AND tr.del_yn = '${YnFlag.Const.N}'
            AND tr.exposure_yn = '${YnFlag.Const.Y}'
            AND (tr.attach_count > 0 OR tr.attach_vod_count > 0)
            AND (${QueryUtil.Constants.getIsExposeReviewByAliasSns("tvbpi", "tvmri")})
            ${
                if (sortType == ReviewSnsSortType.BEST) {
                    val dateLimit = LocalDate.now().minusMonths(6)
                    "AND tr.reg_date >= '$dateLimit'"
                } else {
                    ""
                }
            }
            $exceptBestReviewsConditon
        ORDER BY ${
                when (sortType) {
                    ReviewSnsSortType.BEST_PLUS_RECENTLY, ReviewSnsSortType.RECENTLY -> {
                        ""
                    }

                    ReviewSnsSortType.HIGHER_SATISFACTION                            -> {
                        "tr.total_satisfaction DESC, "
                    }

                    ReviewSnsSortType.LOWER_SATISFACTION                             -> {
                        "tr.total_satisfaction ASC, "
                    }

                    ReviewSnsSortType.BEST                                           -> {
                        "tr.score DESC, "
                    }
                }
            }tr.review_seq DESC
            LIMIT :offset, :limit
     ) temp
         INNER JOIN tb_review tr2 ON tr2.review_seq = temp.review_seq
         INNER JOIN tb_user tu ON tr2.review_m_id = tu.m_id
         INNER JOIN tb_view_basic_member_info tvbmi on tr2.review_m_id = tvbmi.m_id
     ORDER BY
        temp.sort_key DESC
"""
        } else {
            """
${getSelectClauseSns(queryId, "temp", "tr2", "tu", "temp", "tvmri", "tvbmi")}
FROM (
         SELECT tr.review_seq,
                tvbpi.adult_limit_yn,
                tvbpi.review_disp,
                tvbpi.dcate_cd, 
                CONCAT(
                ${
                when (sortType) {
                    ReviewSnsSortType.BEST_PLUS_RECENTLY, ReviewSnsSortType.RECENTLY -> {
                        ""
                    }

                    ReviewSnsSortType.HIGHER_SATISFACTION                            -> {
                        "LPAD(tr.total_satisfaction, 3, 0),"
                    }

                    ReviewSnsSortType.LOWER_SATISFACTION                             -> {
                        "(255 - tr.total_satisfaction),"
                    }

                    ReviewSnsSortType.BEST                                           -> {
                        "LPAD(CAST(tr.score AS DECIMAL(10, 2)), 10, 0),"
                    }
                }
            }
                    LPAD(tr.review_seq, 12, 0)
                ) AS sort_key
        FROM tb_review tr
                  INNER JOIN $searchTable joinTable ON tr.prod_no = joinTable.prod_no
                    AND joinTable.use_yn = '${UpperYnFlag.Const.Y}'
                  INNER JOIN tb_view_basic_prod_info tvbpi ON tr.prod_no = tvbpi.prod_no
                    ${QueryUtil.Constants.dealOrCategoryTvbpiJoinCondition}
        WHERE joinTable.${searchKey} = :${searchKey}
            $extensionWhereClause
            AND tr.blind_yn = '${YnFlag.Const.N}'
            AND tr.del_yn = '${YnFlag.Const.N}'
            AND tr.exposure_yn = '${YnFlag.Const.Y}'
            ${
                if (sortType == ReviewSnsSortType.BEST) {
                    val dateLimit = LocalDate.now().minusMonths(6)
                    """ AND tr.reg_date >= '$dateLimit'
                    AND ${QueryUtil.Constants.tbReviewBestExposeCondition}
                """
                } else {
                    ""
                }
            }
            $exceptBestReviewsConditon
        ORDER BY ${
                when (sortType) {
                    ReviewSnsSortType.BEST_PLUS_RECENTLY, ReviewSnsSortType.RECENTLY -> {
                        ""
                    }

                    ReviewSnsSortType.HIGHER_SATISFACTION                            -> {
                        "tr.total_satisfaction DESC, "
                    }

                    ReviewSnsSortType.LOWER_SATISFACTION                             -> {
                        "tr.total_satisfaction ASC, "
                    }

                    ReviewSnsSortType.BEST                                           -> {
                        "tr.score DESC, "
                    }
                }
            }tr.review_seq DESC
            LIMIT :offset, :limit
     ) temp
         INNER JOIN tb_review tr2 ON tr2.review_seq = temp.review_seq
         LEFT JOIN tb_view_mng_restriction_info tvmri ON tvmri.restriction_division = '${RestrictionDivision.REVIEW}'
           AND tvmri.restriction_kind = '${RestrictionKind.DCATE_CD}' 
           AND tvmri.cate_cd = temp.dcate_cd
         INNER JOIN tb_user tu ON tr2.review_m_id = tu.m_id
         INNER JOIN tb_view_basic_member_info tvbmi on tr2.review_m_id = tvbmi.m_id
     ORDER BY
        temp.sort_key DESC
"""
        }

        val queryTotal = """
/* $hintPrefix $queryId */
    $query
"""

        val offset = if (ReviewSnsSortType.BEST_PLUS_RECENTLY == sortType
                         && page > 1) {
            PaginationUtil.getOffsetByPage(page, limit) - (bestReviewSeqs?.size ?: 0)
        } else {
            PaginationUtil.getOffsetByPage(page, limit)
        }
        params["offset"] = offset
        params["limit"] = limit

        return sqlQueryWithEm.select(queryTotal, params, ReviewSns::class.java)
    }

    private fun execSearchMultipleProductWithParentProdQuerySns(queryId: String,
                                                                searchNo: Number,
                                                                searchTable: String,
                                                                searchKey: String,
                                                                sortType: ReviewSnsSortType,
                                                                extensionWhereClause: String,
                                                                page: Long,
                                                                limit: Long,
                                                                photoReviewOnly: Boolean,
                                                                bestReviewSeqs: List<BigInteger>?
    ): List<ReviewSns> {
        val params = hashMapOf<String, Any>(
                searchKey to searchNo
        )

        val exceptBestReviewsConditon = if (null != bestReviewSeqs && bestReviewSeqs.isNotEmpty()) {
            params.put("bestReviewSeqs", bestReviewSeqs)
            "AND tr.review_seq NOT IN (:bestReviewSeqs)"
        } else {
            ""
        }

        val query = if (photoReviewOnly) {
            """
${getSelectClauseSnsPhotoReviewOnlyWithParentProd(queryId, "temp", "tr2", "tu", "temp", "tvbmi")}
FROM (
         SELECT tr.review_seq,
                tvbpi.adult_limit_yn,
                tvbpi.review_disp,
                tvbpi.dcate_cd, 
                CONCAT(
                ${
                when (sortType) {
                    ReviewSnsSortType.BEST_PLUS_RECENTLY, ReviewSnsSortType.RECENTLY -> {
                        ""
                    }

                    ReviewSnsSortType.HIGHER_SATISFACTION                            -> {
                        "LPAD(tr.total_satisfaction, 3, 0),"
                    }

                    ReviewSnsSortType.LOWER_SATISFACTION                             -> {
                        "(255 - tr.total_satisfaction),"
                    }

                    ReviewSnsSortType.BEST                                           -> {
                        "LPAD(CAST(tr.score AS DECIMAL(10, 2)), 10, 0),"
                    }
                }
            }
                    LPAD(tr.review_seq, 12, 0)
                ) AS sort_key,
                prod_list.origin_prod_no
        FROM tb_review tr                         
                  INNER JOIN ( 
                    ${getSelectFromClauseForReviewParentProd(searchTable, searchKey, extensionWhereClause)}
                  ) prod_list ON tr.prod_no = prod_list.prod_no       
                  INNER JOIN tb_view_basic_prod_info tvbpi ON prod_list.prod_no = tvbpi.prod_no 
                  LEFT JOIN tb_view_mng_restriction_info tvmri ON tvmri.restriction_division = '${RestrictionDivision.REVIEW}'
                    AND tvmri.restriction_kind = '${RestrictionKind.DCATE_CD}' 
                    AND tvmri.cate_cd = tvbpi.dcate_cd                      
        WHERE tr.blind_yn = '${YnFlag.Const.N}'
            AND tr.del_yn = '${YnFlag.Const.N}'
            AND tr.exposure_yn = '${YnFlag.Const.Y}'
            AND (tr.attach_count > 0 OR tr.attach_vod_count > 0)
            AND (${QueryUtil.Constants.getIsExposeReviewByAliasSns("tvbpi", "tvmri")})
            ${
                if (sortType == ReviewSnsSortType.BEST) {
                    val dateLimit = LocalDate.now().minusMonths(6)
                    "AND tr.reg_date >= '$dateLimit'"
                } else {
                    ""
                }
            }
            $exceptBestReviewsConditon
        ORDER BY ${
                when (sortType) {
                    ReviewSnsSortType.BEST_PLUS_RECENTLY, ReviewSnsSortType.RECENTLY -> {
                        ""
                    }

                    ReviewSnsSortType.HIGHER_SATISFACTION                            -> {
                        "tr.total_satisfaction DESC, "
                    }

                    ReviewSnsSortType.LOWER_SATISFACTION                             -> {
                        "tr.total_satisfaction ASC, "
                    }

                    ReviewSnsSortType.BEST                                           -> {
                        "tr.score DESC, "
                    }
                }
            }tr.review_seq DESC
            LIMIT :offset, :limit
     ) temp
         INNER JOIN tb_review tr2 ON tr2.review_seq = temp.review_seq
         INNER JOIN tb_user tu ON tr2.review_m_id = tu.m_id
         INNER JOIN tb_view_basic_member_info tvbmi on tr2.review_m_id = tvbmi.m_id
     ORDER BY
        temp.sort_key DESC
"""
        } else {
            """
${getSelectClauseSnsWithParentProd(queryId, "temp", "tr2", "tu", "temp", "tvmri", "tvbmi")}
FROM (
         SELECT tr.review_seq,
                tvbpi.adult_limit_yn,
                tvbpi.review_disp,
                tvbpi.dcate_cd, 
                CONCAT(
                ${
                when (sortType) {
                    ReviewSnsSortType.BEST_PLUS_RECENTLY, ReviewSnsSortType.RECENTLY -> {
                        ""
                    }

                    ReviewSnsSortType.HIGHER_SATISFACTION                            -> {
                        "LPAD(tr.total_satisfaction, 3, 0),"
                    }

                    ReviewSnsSortType.LOWER_SATISFACTION                             -> {
                        "(255 - tr.total_satisfaction),"
                    }

                    ReviewSnsSortType.BEST                                           -> {
                        "LPAD(CAST(tr.score AS DECIMAL(10, 2)), 10, 0),"
                    }
                }
            }
                    LPAD(tr.review_seq, 12, 0)
                ) AS sort_key,
                prod_list.origin_prod_no
        FROM tb_review tr
                  INNER JOIN ( 
                    ${getSelectFromClauseForReviewParentProd(searchTable, searchKey, extensionWhereClause)}
                  ) prod_list ON tr.prod_no = prod_list.prod_no 
                  INNER JOIN tb_view_basic_prod_info tvbpi ON tr.prod_no = tvbpi.prod_no
        WHERE tr.blind_yn = '${YnFlag.Const.N}'
            AND tr.del_yn = '${YnFlag.Const.N}'
            AND tr.exposure_yn = '${YnFlag.Const.Y}'
            ${
                if (sortType == ReviewSnsSortType.BEST) {
                    val dateLimit = LocalDate.now().minusMonths(6)
                    """ AND tr.reg_date >= '$dateLimit'
                    AND ${QueryUtil.Constants.tbReviewBestExposeCondition}
                """
                } else {
                    ""
                }
            }
            $exceptBestReviewsConditon
        ORDER BY ${
                when (sortType) {
                    ReviewSnsSortType.BEST_PLUS_RECENTLY, ReviewSnsSortType.RECENTLY -> {
                        ""
                    }

                    ReviewSnsSortType.HIGHER_SATISFACTION                            -> {
                        "tr.total_satisfaction DESC, "
                    }

                    ReviewSnsSortType.LOWER_SATISFACTION                             -> {
                        "tr.total_satisfaction ASC, "
                    }

                    ReviewSnsSortType.BEST                                           -> {
                        "tr.score DESC, "
                    }
                }
            }tr.review_seq DESC
            LIMIT :offset, :limit
     ) temp
         INNER JOIN tb_review tr2 ON tr2.review_seq = temp.review_seq
         LEFT JOIN tb_view_mng_restriction_info tvmri ON tvmri.restriction_division = '${RestrictionDivision.REVIEW}'
           AND tvmri.restriction_kind = '${RestrictionKind.DCATE_CD}' 
           AND tvmri.cate_cd = temp.dcate_cd
         INNER JOIN tb_user tu ON tr2.review_m_id = tu.m_id
         INNER JOIN tb_view_basic_member_info tvbmi on tr2.review_m_id = tvbmi.m_id
     ORDER BY
        temp.sort_key DESC
"""
        }

        val queryTotal = """
/* $hintPrefix $queryId */
    $query
"""

        val offset = if (ReviewSnsSortType.BEST_PLUS_RECENTLY == sortType
                         && page > 1) {
            PaginationUtil.getOffsetByPage(page, limit) - (bestReviewSeqs?.size ?: 0)
        } else {
            PaginationUtil.getOffsetByPage(page, limit)
        }
        params["offset"] = offset
        params["limit"] = limit

        return sqlQueryWithEm.select(queryTotal, params, ReviewSns::class.java)
    }

    private fun execSearchMultipleProductQuerySns(queryId: String,
                                                  searchNo: Number,
                                                  searchTable: String,
                                                  searchKey: String,
                                                  sortType: ReviewSnsSortType,
                                                  extensionWhereClause: String,
                                                  page: Long,
                                                  limit: Long,
                                                  photoReviewOnly: Boolean,
                                                  bestReviewSeqs: List<BigInteger>?,
                                                  lastReviewSeq: BigInteger?,
                                                  lastCommonInfo: Long?
    ): List<ReviewSns> {
        val params = hashMapOf<String, Any>(
                searchKey to searchNo
        )

        val exceptBestReviewsConditon = if (null != bestReviewSeqs && bestReviewSeqs.isNotEmpty()) {
            params.put("bestReviewSeqs", bestReviewSeqs)
            "AND tr.review_seq NOT IN (:bestReviewSeqs)"
        } else {
            ""
        }
        val exceptLastReviewSeqCondition =
                if (null != lastReviewSeq && lastReviewSeq >= BigInteger.ZERO && null != lastCommonInfo) {
                    params.put("lastReviewSeq", lastReviewSeq)

                    when (sortType) {

                        ReviewSnsSortType.HIGHER_SATISFACTION -> {
                            params.put("lastCommonInfo", lastCommonInfo)
                            """AND (( tr.order_satisfaction = :lastCommonInfo AND tr.review_seq < :lastReviewSeq )
                        OR ( tr.order_satisfaction < :lastCommonInfo ))""".trimIndent()
                        }

                        ReviewSnsSortType.LOWER_SATISFACTION  -> {
                            params.put("lastCommonInfo", lastCommonInfo)
                            """AND (( tr.order_satisfaction = :lastCommonInfo AND tr.review_seq < :lastReviewSeq )
                        OR ( tr.order_satisfaction > :lastCommonInfo ))""".trimIndent()
                        }

                        else                                  -> {
                            """AND tr.review_seq < :lastReviewSeq""".trimIndent()
                        }
                    }

                } else {
                    ""
                }


        val query = if (photoReviewOnly) {
            """
${getSelectClauseSnsPhotoReviewOnly(queryId, "temp", "tr2", "tu", "temp", "tvbmi")}
FROM (
         SELECT tr.review_seq,
                tvbpi.adult_limit_yn,
                tvbpi.review_disp,
                tvbpi.dcate_cd, 
                CONCAT(
                ${
                when (sortType) {
                    ReviewSnsSortType.BEST_PLUS_RECENTLY, ReviewSnsSortType.RECENTLY -> {
                        ""
                    }

                    ReviewSnsSortType.HIGHER_SATISFACTION                            -> {
                        "LPAD(tr.total_satisfaction, 3, 0),"
                    }

                    ReviewSnsSortType.LOWER_SATISFACTION                             -> {
                        "(255 - tr.total_satisfaction),"
                    }

                    ReviewSnsSortType.BEST                                           -> {
                        "LPAD(CAST(tr.score AS DECIMAL(10, 2)), 10, 0),"
                    }
                }
            }
                    LPAD(tr.review_seq, 12, 0)
                ) AS sort_key
        FROM tb_review tr
                  INNER JOIN $searchTable joinTable ON tr.prod_no = joinTable.prod_no
                    AND joinTable.use_yn = '${UpperYnFlag.Const.Y}'
                  INNER JOIN tb_view_basic_prod_info tvbpi ON tr.prod_no = tvbpi.prod_no
                    ${QueryUtil.Constants.dealOrCategoryTvbpiJoinCondition}
                  LEFT JOIN tb_view_mng_restriction_info tvmri ON tvmri.restriction_division = '${RestrictionDivision.REVIEW}'
                    AND tvmri.restriction_kind = '${RestrictionKind.DCATE_CD}' 
                    AND tvmri.cate_cd = tvbpi.dcate_cd                      
        WHERE joinTable.${searchKey} = :${searchKey}
            $extensionWhereClause
            AND tr.blind_yn = '${YnFlag.Const.N}'
            AND tr.del_yn = '${YnFlag.Const.N}'
            AND tr.exposure_yn = '${YnFlag.Const.Y}'
            AND (tr.attach_count > 0 OR tr.attach_vod_count > 0)
            AND (${QueryUtil.Constants.getIsExposeReviewByAliasSns("tvbpi", "tvmri")})
            ${
                if (sortType == ReviewSnsSortType.BEST) {
                    val dateLimit = LocalDate.now().minusMonths(6)
                    "AND tr.reg_date >= '$dateLimit'"
                } else {
                    ""
                }
            }
            $exceptBestReviewsConditon
            $exceptLastReviewSeqCondition
        ORDER BY ${
                when (sortType) {
                    ReviewSnsSortType.BEST_PLUS_RECENTLY, ReviewSnsSortType.RECENTLY -> {
                        ""
                    }

                    ReviewSnsSortType.HIGHER_SATISFACTION                            -> {
                        "tr.total_satisfaction DESC, "
                    }

                    ReviewSnsSortType.LOWER_SATISFACTION                             -> {
                        "tr.total_satisfaction ASC, "
                    }

                    ReviewSnsSortType.BEST                                           -> {
                        "tr.score DESC, "
                    }
                }
            }tr.review_seq DESC
            LIMIT :offset, :limit
     ) temp
         INNER JOIN tb_review tr2 ON tr2.review_seq = temp.review_seq
         INNER JOIN tb_user tu ON tr2.review_m_id = tu.m_id
         INNER JOIN tb_view_basic_member_info tvbmi on tr2.review_m_id = tvbmi.m_id
     ORDER BY
        temp.sort_key DESC
"""
        } else {
            """
${getSelectClauseSns(queryId, "temp", "tr2", "tu", "temp", "tvmri", "tvbmi")}
FROM (
         SELECT tr.review_seq,
                tvbpi.adult_limit_yn,
                tvbpi.review_disp,
                tvbpi.dcate_cd, 
                CONCAT(
                ${
                when (sortType) {
                    ReviewSnsSortType.BEST_PLUS_RECENTLY, ReviewSnsSortType.RECENTLY -> {
                        ""
                    }

                    ReviewSnsSortType.HIGHER_SATISFACTION                            -> {
                        "LPAD(tr.total_satisfaction, 3, 0),"
                    }

                    ReviewSnsSortType.LOWER_SATISFACTION                             -> {
                        "(255 - tr.total_satisfaction),"
                    }

                    ReviewSnsSortType.BEST                                           -> {
                        "LPAD(CAST(tr.score AS DECIMAL(10, 2)), 10, 0),"
                    }
                }
            }
                    LPAD(tr.review_seq, 12, 0)
                ) AS sort_key
        FROM tb_review tr
                  INNER JOIN $searchTable joinTable ON tr.prod_no = joinTable.prod_no
                    AND joinTable.use_yn = '${UpperYnFlag.Const.Y}'
                  INNER JOIN tb_view_basic_prod_info tvbpi ON tr.prod_no = tvbpi.prod_no
                    ${QueryUtil.Constants.dealOrCategoryTvbpiJoinCondition}
        WHERE joinTable.${searchKey} = :${searchKey}
            $extensionWhereClause
            AND tr.blind_yn = '${YnFlag.Const.N}'
            AND tr.del_yn = '${YnFlag.Const.N}'
            AND tr.exposure_yn = '${YnFlag.Const.Y}'
            ${
                if (sortType == ReviewSnsSortType.BEST) {
                    val dateLimit = LocalDate.now().minusMonths(6)
                    """ AND tr.reg_date >= '$dateLimit'
                    AND ${QueryUtil.Constants.tbReviewBestExposeCondition}
                """
                } else {
                    ""
                }
            }
            $exceptBestReviewsConditon
            $exceptLastReviewSeqCondition
        ORDER BY ${
                when (sortType) {
                    ReviewSnsSortType.BEST_PLUS_RECENTLY, ReviewSnsSortType.RECENTLY -> {
                        ""
                    }

                    ReviewSnsSortType.HIGHER_SATISFACTION                            -> {
                        "tr.total_satisfaction DESC, "
                    }

                    ReviewSnsSortType.LOWER_SATISFACTION                             -> {
                        "tr.total_satisfaction ASC, "
                    }

                    ReviewSnsSortType.BEST                                           -> {
                        "tr.score DESC, "
                    }
                }
            }tr.review_seq DESC
            LIMIT :offset, :limit
     ) temp
         INNER JOIN tb_review tr2 ON tr2.review_seq = temp.review_seq
         LEFT JOIN tb_view_mng_restriction_info tvmri ON tvmri.restriction_division = '${RestrictionDivision.REVIEW}'
           AND tvmri.restriction_kind = '${RestrictionKind.DCATE_CD}' 
           AND tvmri.cate_cd = temp.dcate_cd
         INNER JOIN tb_user tu ON tr2.review_m_id = tu.m_id
         INNER JOIN tb_view_basic_member_info tvbmi on tr2.review_m_id = tvbmi.m_id
     ORDER BY
        temp.sort_key DESC
"""
        }

        val queryTotal = """
/* $hintPrefix $queryId */
    $query
"""

        val offset = if (ReviewSnsSortType.BEST_PLUS_RECENTLY == sortType
                         && page > 1) {
            PaginationUtil.getOffsetByPage(page, limit) - (bestReviewSeqs?.size ?: 0)
        } else {
            PaginationUtil.getOffsetByPage(page, limit)
        }
        params["offset"] = offset
        params["limit"] = limit

        return sqlQueryWithEm.select(queryTotal, params, ReviewSns::class.java)
    }

    private fun execSearchMultipleProductQuerySnsWithParentProd(queryId: String,
                                                                searchNo: Number,
                                                                searchTable: String,
                                                                searchKey: String,
                                                                sortType: ReviewSnsSortType,
                                                                extensionWhereClause: String,
                                                                page: Long,
                                                                limit: Long,
                                                                photoReviewOnly: Boolean,
                                                                bestReviewSeqs: List<BigInteger>?,
                                                                lastReviewSeq: BigInteger?,
                                                                lastCommonInfo: Long?
    ): List<ReviewSns> {
        val params = hashMapOf<String, Any>(
                searchKey to searchNo
        )

        val exceptBestReviewsConditon = if (null != bestReviewSeqs && bestReviewSeqs.isNotEmpty()) {
            params.put("bestReviewSeqs", bestReviewSeqs)
            "AND tr.review_seq NOT IN (:bestReviewSeqs)"
        } else {
            ""
        }
        val exceptLastReviewSeqCondition =
                if (null != lastReviewSeq && lastReviewSeq >= BigInteger.ZERO && null != lastCommonInfo) {
                    params.put("lastReviewSeq", lastReviewSeq)

                    when (sortType) {

                        ReviewSnsSortType.HIGHER_SATISFACTION -> {
                            params.put("lastCommonInfo", lastCommonInfo)
                            """AND (( tr.order_satisfaction = :lastCommonInfo AND tr.review_seq < :lastReviewSeq )
                        OR ( tr.order_satisfaction < :lastCommonInfo ))""".trimIndent()
                        }

                        ReviewSnsSortType.LOWER_SATISFACTION  -> {
                            params.put("lastCommonInfo", lastCommonInfo)
                            """AND (( tr.order_satisfaction = :lastCommonInfo AND tr.review_seq < :lastReviewSeq )
                        OR ( tr.order_satisfaction > :lastCommonInfo ))""".trimIndent()
                        }

                        else                                  -> {
                            """AND tr.review_seq < :lastReviewSeq""".trimIndent()
                        }
                    }

                } else {
                    ""
                }


        val query = if (photoReviewOnly) {
            """
${getSelectClauseSnsPhotoReviewOnlyWithParentProd(queryId, "temp", "tr2", "tu", "temp", "tvbmi")}
FROM (
         SELECT tr.review_seq,
                tvbpi.adult_limit_yn,
                tvbpi.review_disp,
                tvbpi.dcate_cd, 
                CONCAT(
                ${
                when (sortType) {
                    ReviewSnsSortType.BEST_PLUS_RECENTLY, ReviewSnsSortType.RECENTLY -> {
                        ""
                    }

                    ReviewSnsSortType.HIGHER_SATISFACTION                            -> {
                        "LPAD(tr.total_satisfaction, 3, 0),"
                    }

                    ReviewSnsSortType.LOWER_SATISFACTION                             -> {
                        "(255 - tr.total_satisfaction),"
                    }

                    ReviewSnsSortType.BEST                                           -> {
                        "LPAD(CAST(tr.score AS DECIMAL(10, 2)), 10, 0),"
                    }
                }
            }
                    LPAD(tr.review_seq, 12, 0)
                ) AS sort_key,
                prod_list.origin_prod_no
        FROM tb_review tr
                  INNER JOIN ( 
                    ${getSelectFromClauseForReviewParentProd(searchTable, searchKey, extensionWhereClause)}
                  ) prod_list ON tr.prod_no = prod_list.prod_no 
                  INNER JOIN tb_view_basic_prod_info tvbpi ON prod_list.prod_no = tvbpi.prod_no 
                  LEFT JOIN tb_view_mng_restriction_info tvmri ON tvmri.restriction_division = '${RestrictionDivision.REVIEW}'
                    AND tvmri.restriction_kind = '${RestrictionKind.DCATE_CD}' 
                    AND tvmri.cate_cd = tvbpi.dcate_cd                      
        WHERE 1 = 1
            AND tr.blind_yn = '${YnFlag.Const.N}'
            AND tr.del_yn = '${YnFlag.Const.N}'
            AND tr.exposure_yn = '${YnFlag.Const.Y}'
            AND (tr.attach_count > 0 OR tr.attach_vod_count > 0)
            AND (${QueryUtil.Constants.getIsExposeReviewByAliasSns("tvbpi", "tvmri")})
            ${
                if (sortType == ReviewSnsSortType.BEST) {
                    val dateLimit = LocalDate.now().minusMonths(6)
                    "AND tr.reg_date >= '$dateLimit'"
                } else {
                    ""
                }
            }
            $exceptBestReviewsConditon
            $exceptLastReviewSeqCondition
        ORDER BY ${
                when (sortType) {
                    ReviewSnsSortType.BEST_PLUS_RECENTLY, ReviewSnsSortType.RECENTLY -> {
                        ""
                    }

                    ReviewSnsSortType.HIGHER_SATISFACTION                            -> {
                        "tr.total_satisfaction DESC, "
                    }

                    ReviewSnsSortType.LOWER_SATISFACTION                             -> {
                        "tr.total_satisfaction ASC, "
                    }

                    ReviewSnsSortType.BEST                                           -> {
                        "tr.score DESC, "
                    }
                }
            }tr.review_seq DESC
            LIMIT :offset, :limit
     ) temp
         INNER JOIN tb_review tr2 ON tr2.review_seq = temp.review_seq
         INNER JOIN tb_user tu ON tr2.review_m_id = tu.m_id
         INNER JOIN tb_view_basic_member_info tvbmi on tr2.review_m_id = tvbmi.m_id
     ORDER BY
        temp.sort_key DESC
"""
        } else {
            """
${getSelectClauseSnsWithParentProd(queryId, "temp", "tr2", "tu", "temp", "tvmri", "tvbmi")}
FROM (
         SELECT tr.review_seq,
                tvbpi.adult_limit_yn,
                tvbpi.review_disp,
                tvbpi.dcate_cd, 
                CONCAT(
                ${
                when (sortType) {
                    ReviewSnsSortType.BEST_PLUS_RECENTLY, ReviewSnsSortType.RECENTLY -> {
                        ""
                    }

                    ReviewSnsSortType.HIGHER_SATISFACTION                            -> {
                        "LPAD(tr.total_satisfaction, 3, 0),"
                    }

                    ReviewSnsSortType.LOWER_SATISFACTION                             -> {
                        "(255 - tr.total_satisfaction),"
                    }

                    ReviewSnsSortType.BEST                                           -> {
                        "LPAD(CAST(tr.score AS DECIMAL(10, 2)), 10, 0),"
                    }
                }
            }
                    LPAD(tr.review_seq, 12, 0)
                ) AS sort_key,
                prod_list.origin_prod_no
        FROM tb_review tr
                  INNER JOIN ( 
                    ${getSelectFromClauseForReviewParentProd(searchTable, searchKey, extensionWhereClause)}
                  ) prod_list ON tr.prod_no = prod_list.prod_no 
                  INNER JOIN tb_view_basic_prod_info tvbpi ON prod_list.prod_no = tvbpi.prod_no
                  LEFT JOIN tb_view_mng_restriction_info tvmri ON tvmri.restriction_division = '${RestrictionDivision.REVIEW}'
                    AND tvmri.restriction_kind = '${RestrictionKind.DCATE_CD}' 
                    AND tvmri.cate_cd = tvbpi.dcate_cd     
        WHERE 1 = 1
            AND tr.blind_yn = '${YnFlag.Const.N}'
            AND tr.del_yn = '${YnFlag.Const.N}'
            AND tr.exposure_yn = '${YnFlag.Const.Y}'
            ${
                if (sortType == ReviewSnsSortType.BEST) {
                    val dateLimit = LocalDate.now().minusMonths(6)
                    """ AND tr.reg_date >= '$dateLimit'
                    AND ${QueryUtil.Constants.tbReviewBestExposeCondition}
                """
                } else {
                    ""
                }
            }
            $exceptBestReviewsConditon
            $exceptLastReviewSeqCondition
        ORDER BY ${
                when (sortType) {
                    ReviewSnsSortType.BEST_PLUS_RECENTLY, ReviewSnsSortType.RECENTLY -> {
                        ""
                    }

                    ReviewSnsSortType.HIGHER_SATISFACTION                            -> {
                        "tr.total_satisfaction DESC, "
                    }

                    ReviewSnsSortType.LOWER_SATISFACTION                             -> {
                        "tr.total_satisfaction ASC, "
                    }

                    ReviewSnsSortType.BEST                                           -> {
                        "tr.score DESC, "
                    }
                }
            }tr.review_seq DESC
            LIMIT :offset, :limit
     ) temp
         INNER JOIN tb_review tr2 ON tr2.review_seq = temp.review_seq
         LEFT JOIN tb_view_mng_restriction_info tvmri ON tvmri.restriction_division = '${RestrictionDivision.REVIEW}'
           AND tvmri.restriction_kind = '${RestrictionKind.DCATE_CD}' 
           AND tvmri.cate_cd = temp.dcate_cd
         INNER JOIN tb_user tu ON tr2.review_m_id = tu.m_id
         INNER JOIN tb_view_basic_member_info tvbmi on tr2.review_m_id = tvbmi.m_id
     ORDER BY
        temp.sort_key DESC
"""
        }

        val queryTotal = """
/* $hintPrefix $queryId */
    $query
"""

        val offset = if (ReviewSnsSortType.BEST_PLUS_RECENTLY == sortType
                         && page > 1) {
            PaginationUtil.getOffsetByPage(page, limit) - (bestReviewSeqs?.size ?: 0)
        } else {
            PaginationUtil.getOffsetByPage(page, limit)
        }
        params["offset"] = offset
        params["limit"] = limit

        return sqlQueryWithEm.select(queryTotal, params, ReviewSns::class.java)
    }

    override fun searchUserReviewByLastReviewSeq(mId: Long, isMine: Boolean, lastReviewSeq: Long, limit: Long
    ): List<Review20> {
        val params = mutableMapOf(
                "mId" to mId,
                "limit" to limit
        )

        val lastReviewSeqClause = if (lastReviewSeq < 0) {
            ""
        } else {
            params["lastReviewSeq"] = lastReviewSeq
            """AND (tr.reg_date < (SELECT reg_date FROM tb_review WHERE review_seq = :lastReviewSeq)
                        OR (tr.reg_date = (SELECT reg_date FROM tb_review WHERE review_seq = :lastReviewSeq)
                            AND tr.review_seq < :lastReviewSeq
                        )
                    )""".trimIndent()

        }

        val query = """ 
                ${getSelectFromClauseForUserReview("ReviewEmRepository.searchUserReviewByLastReviewSeq", isMine)}
                    $lastReviewSeqClause
                ORDER BY tr.review_seq DESC
                LIMIT :limit
            """.trimIndent()

        return sqlQueryWithEm.select(
                query,
                params,
                Review20::class.java
        )
    }

    override fun searchUserReviewByLastReviewSeqForSns(mId: Long, isMine: Boolean, lastReviewSeq: Long, limit: Long
    ): List<ReviewSns> {
        val params = mutableMapOf(
                "mId" to mId,
                "limit" to limit
        )

        val lastReviewSeqClause = if (lastReviewSeq < 0) {
            ""
        } else {
            params["lastReviewSeq"] = lastReviewSeq
            """AND (tr.reg_date < (SELECT reg_date FROM tb_review WHERE review_seq = :lastReviewSeq)
                        OR (tr.reg_date = (SELECT reg_date FROM tb_review WHERE review_seq = :lastReviewSeq)
                            AND tr.review_seq < :lastReviewSeq
                        )
                    )""".trimIndent()

        }

        val query = """ 
                ${
            getSelectFromClauseForUserReviewSns("ReviewEmRepository.searchUserReviewByLastReviewSeqForSns",
                                                isMine)
        }
                    $lastReviewSeqClause
                ORDER BY tr.review_seq DESC
                LIMIT :limit
            """.trimIndent()

        return sqlQueryWithEm.select(
                query,
                params,
                ReviewSns::class.java
        )
    }

    override fun searchUserReviewByOffset(mId: Long, isMine: Boolean, offset: Long, limit: Long): List<Review20> =
            """
                ${getSelectFromClauseForUserReview("ReviewEmRepository.searchUserReviewByOffset", isMine)}
                ORDER BY tr.review_seq DESC
                LIMIT :offset, :limit
            """.trimIndent().let {
                sqlQueryWithEm.select(
                        it,
                        mapOf(
                                "mId" to mId,
                                "offset" to offset,
                                "limit" to limit
                        ),
                        Review20::class.java
                )
            }

    override fun searchUserReviewByOffsetForSns(mId: Long,
                                                isMine: Boolean,
                                                offset: Long,
                                                limit: Long
    ): List<ReviewSns> =
            """
                ${getSelectFromClauseForUserReviewSns("ReviewEmRepository.searchUserReviewByOffsetForSns", isMine)}
                ORDER BY tr.review_seq DESC
                LIMIT :offset, :limit
            """.trimIndent().let {
                sqlQueryWithEm.select(
                        it,
                        mapOf(
                                "mId" to mId,
                                "offset" to offset,
                                "limit" to limit
                        ),
                        ReviewSns::class.java
                )
            }

    private fun getSelectFromClauseForUserReview(queryId: String, isMine: Boolean) = """
        /* $hintPrefix $queryId */
        SELECT tr.review_seq,
               tr.prod_no,
               tr.order_opt_no,
               tr.prod_nm,
               tr.opt_title,
               tr.review_m_id,
               tr.blind_yn,
               tr.experience_group_yn,
               tr.order_satisfaction,
               tr.content,
               tr.review_content,
               tr.helpful_count,
               tr.reg_date,
               '' AS expose_name_yn,
               '' AS nickname,
               '' AS profile_image_uri,
               '' AS is_adult,
               '' AS is_expose_review,
               '' AS user_name,
               '' AS user_status
        FROM tb_review tr
            INNER JOIN tb_view_basic_prod_info tvbpi
                ON tr.prod_no = tvbpi.prod_no
        WHERE tr.review_m_id = :mId
            AND tr.del_yn = '${YnFlag.N}'
            AND tr.exposure_yn = '${YnFlag.Y}'
            ${if (isMine) "" else "AND tr.blind_yn = '${YnFlag.N}' AND tvbpi.adult_limit_yn = '${YnFlag.N}'"}
    """.trimIndent()

    private fun getSelectFromClauseForUserReviewSns(queryId: String, isMine: Boolean): String {
        val restrictionClause = if (isMine) {
            ""
        } else {
            """
                LEFT JOIN tb_view_mng_restriction_info tvmri
                    ON tvbpi.dcate_cd = tvmri.cate_cd
                    AND tvmri.restriction_division = '${RestrictionDivision.ADULT}'
                    AND tvmri.restriction_kind = '${RestrictionKind.DCATE_CD}'
                    AND tvmri.use_yn = '${YnFlag.Y}'
            """.trimIndent()
        }

        val exposeClause = if (isMine) {
            ""
        } else {
            """
                AND tr.blind_yn = '${YnFlag.N}' 
                AND tvbpi.adult_limit_yn = '${YnFlag.N}'
                AND tvmri.restriction_seq IS NULL
            """.trimIndent()
        }

        return """
        /* $hintPrefix $queryId */
        SELECT tr.review_seq,
               tr.prod_no,
               tr.order_opt_no,
               tr.prod_nm,
               tr.opt_title,
               tr.review_m_id,
               tr.blind_yn,
               tr.experience_group_yn,
               tr.order_satisfaction,
               tr.content,
               tr.review_content,
               tr.helpful_count,
               tr.reg_date,
               tu.expose_name_yn,
               tu.nickname,
               tu.profile_image_uri,
               '' AS is_adult,
               '' AS user_name,
               '' AS user_status,
               ${QueryUtil.Constants.getIsExposeReviewByAliasSns("tvbpi", "tvmrir")} AS is_expose_review
        FROM tb_review tr
            INNER JOIN tb_view_basic_prod_info tvbpi
                ON tr.prod_no = tvbpi.prod_no
            INNER JOIN tb_user tu
                ON tr.review_m_id = tu.m_id
            LEFT JOIN tb_view_mng_restriction_info tvmrir 
                ON tvmrir.restriction_division = '${RestrictionDivision.REVIEW}'
                AND tvmrir.restriction_kind = '${RestrictionKind.DCATE_CD}'
                AND tvmrir.cate_cd = tvbpi.dcate_cd
            $restrictionClause
        WHERE tr.review_m_id = :mId
            AND tr.del_yn = '${YnFlag.N}'
            AND tr.exposure_yn = '${YnFlag.Y}'
            $exposeClause
        """.trimIndent()
    }


    override fun countWrittenReview(mId: Long, isShowBlind: Boolean): Long =
            (sqlQueryWithEm.selectOne(
                    """
                        /* $hintPrefix ReviewEmRepository.countWrittenReview */
                        SELECT COUNT(1)
                        FROM tb_review tr
                        INNER JOIN tb_view_basic_prod_info tvbpi ON tr.prod_no = tvbpi.prod_no
                        WHERE tr.review_m_id = :mId
                            AND tr.del_yn = '${YnFlag.N}'
                            AND tr.exposure_yn = '${YnFlag.Y}'
                            ${if (isShowBlind) "" else "AND tr.blind_yn = '${YnFlag.N}' AND tvbpi.adult_limit_yn = '${YnFlag.N}'"}
                    """.trimIndent(),
                    mapOf(
                            "mId" to mId
                    )) as BigInteger).toLong()


    override fun countWrittenReviewSns(mId: Long, isMine: Boolean): Long {
        val restrictionClause = if (isMine) {
            ""
        } else {
            """
                    LEFT JOIN tb_view_mng_restriction_info tvmri
                        ON tvbpi.dcate_cd = tvmri.cate_cd
                        AND tvmri.restriction_division = '${RestrictionDivision.ADULT}'
                        AND tvmri.restriction_kind = '${RestrictionKind.DCATE_CD}'
                        AND tvmri.use_yn = '${YnFlag.Y}'
                """.trimIndent()
        }

        val exposeClause = if (isMine) {
            ""
        } else {
            """
                    AND tr.blind_yn = '${YnFlag.N}' 
                    AND tvbpi.adult_limit_yn = '${YnFlag.N}'
                    AND tvmri.restriction_seq IS NULL
                """.trimIndent()
        }

        return (sqlQueryWithEm.selectOne(
                """
                        /* $hintPrefix ReviewEmRepository.countWrittenReviewSns */
                        SELECT COUNT(1)
                        FROM tb_review tr
                        INNER JOIN tb_view_basic_prod_info tvbpi ON tvbpi.prod_no = tr.prod_no
                        $restrictionClause
                        WHERE tr.review_m_id = :mId
                            AND tr.del_yn = '${YnFlag.N}'
                            AND tr.exposure_yn = '${YnFlag.Y}'
                            $exposeClause
                    """.trimIndent(),
                mapOf(
                        "mId" to mId
                )) as BigInteger).toLong()
    }

    private fun getSelectFromClauseForReviewParentProd(searchTable: String, searchKey: String, extensionWhereClause: String) = """
            SELECT prod_list.prod_no AS prod_no, 
                   MIN(prod_list.origin_prod_no) AS origin_prod_no
            FROM (  SELECT joinTable.prod_no AS prod_no, joinTable.prod_no AS origin_prod_no
                    FROM  $searchTable joinTable 
                      INNER JOIN tb_view_basic_prod_info tvbpi ON joinTable.prod_no = tvbpi.prod_no 
                       ${QueryUtil.Constants.dealOrCategoryTvbpiJoinCondition}
                    WHERE joinTable.${searchKey} = :${searchKey}
                       $extensionWhereClause
                       AND joinTable.use_yn = '${UpperYnFlag.Const.Y}'
                    UNION ALL
                    SELECT tppm.parent_prod_no AS prod_no, tppm.prod_no AS origin_prod_no
                    FROM $searchTable joinTable  
                      INNER JOIN tb_view_basic_prod_info tvbpi ON joinTable.prod_no = tvbpi.prod_no 
                        ${QueryUtil.Constants.dealOrCategoryTvbpiJoinCondition}
                      INNER JOIN tb_prod_parent_mapping tppm on tvbpi.prod_no = tppm.prod_no
                    WHERE joinTable.${searchKey} = :${searchKey}
                      $extensionWhereClause
                      AND joinTable.use_yn = '${UpperYnFlag.Const.Y}') prod_list
            GROUP BY prod_list.prod_no
    """.trimIndent()

    override fun avgSatisfactionPercentageByDealNo(dealNo: BigInteger): PreSatisfactionRate =
            execAvgSatisfactionPercentageQuery("ReviewEmRepository.avgSatisfactionPercentageByDealNo",
                                               dealNo, "wmp_public.deal_prod", "deal_no", "")

    override fun avgSatisfactionPercentageByDealNoWithParentProd(dealNo: BigInteger): PreSatisfactionRate =
            execAvgSatisfactionPercentageWithParentProdQuery("ReviewEmRepository.avgSatisfactionPercentageByDealNoWithParentProd",
                                                             dealNo, "wmp_public.deal_prod", "deal_no", "")

    override fun avgSatisfactionPercentageByCatalogId(catalogId: Long): PreSatisfactionRate =
            execAvgSatisfactionPercentageQuery("ReviewEmRepository.avgSatisfactionPercentageByCatalogId",
                                               catalogId, "wsin_ctlg_buycdt_set_prod_mapping", "ctlg_seq",
                                               "AND joinTable.exposure_unit_type != '${CatalogExposureUnitType.PRODUCT}'")

    override fun avgSatisfactionPercentageByCatalogIdWithParentProd(catalogId: Long): PreSatisfactionRate =
            execAvgSatisfactionPercentageByCatalogWithParentProdQuery("ReviewEmRepository.avgSatisfactionPercentageByCatalogIdWithParentProd",
                                                                      catalogId, "wsin_ctlg_buycdt_set_prod_mapping", "ctlg_seq",
                                                                      "AND joinTable.exposure_unit_type != '${CatalogExposureUnitType.PRODUCT}'")

    override fun countEachSatisfactionByCatalogId(catalogId: Long): PreSatisfactionRate? =
            execCountEachSatisfactionQuery("ReviewEmRepository.countEachSatisfactionByCatalogId",
                                           catalogId, "wsin_ctlg_buycdt_set_prod_mapping", "ctlg_seq",
                                           "AND joinTable.exposure_unit_type != '${CatalogExposureUnitType.PRODUCT}'")

    override fun countEachSatisfactionByCatalogIdWithParentProd(catalogId: Long): PreSatisfactionRate? =
            execCountEachSatisfactionQueryWithParentProd("ReviewEmRepository.countEachSatisfactionByCatalogIdWithParentProd",
                                                         catalogId, "wsin_ctlg_buycdt_set_prod_mapping", "ctlg_seq",
                                                         "AND joinTable.exposure_unit_type != '${CatalogExposureUnitType.PRODUCT}'")

    private fun execCountEachSatisfactionQuery(queryId: String,
                                               searchNo: Number,
                                               searchTable: String,
                                               searchKey: String,
                                               extensionWhereClause: String
    ): PreSatisfactionRate = """
/* $hintPrefix $queryId */
SELECT ${getSelectScoreCountQueryByScoreType(Review20ViewScoreType.SCORE5)},
       ${getSelectScoreCountQueryByScoreType(Review20ViewScoreType.SCORE4)},
       ${getSelectScoreCountQueryByScoreType(Review20ViewScoreType.SCORE3)},
       ${getSelectScoreCountQueryByScoreType(Review20ViewScoreType.SCORE2)},
       ${getSelectScoreCountQueryByScoreType(Review20ViewScoreType.SCORE1)}
FROM tb_review tr
    INNER JOIN $searchTable joinTable ON tr.prod_no = joinTable.prod_no 
        AND joinTable.use_yn = '${UpperYnFlag.Const.Y}'
    INNER JOIN tb_view_basic_prod_info tvbpi ON tr.prod_no = tvbpi.prod_no
        ${QueryUtil.Constants.dealOrCategoryTvbpiJoinCondition}
WHERE joinTable.${searchKey} = :${searchKey}
    $extensionWhereClause
    AND tr.exposure_yn = '${YnFlag.Const.Y}'
    AND tr.blind_yn = '${YnFlag.Const.N}'
    AND tr.del_yn = '${YnFlag.Const.N}'
    """.let { query ->
        sqlQueryWithEm.selectOne(
                query,
                hashMapOf(
                        searchKey to searchNo
                ),
                PreSatisfactionRate::class.java
        ) ?: PreSatisfactionRate()
    }

    private fun execCountEachSatisfactionQueryWithParentProd(queryId: String,
                                                             searchNo: Number,
                                                             searchTable: String,
                                                             searchKey: String,
                                                             extensionWhereClause: String
    ): PreSatisfactionRate = """
/* $hintPrefix $queryId */
SELECT ${getSelectScoreCountQueryByScoreType(Review20ViewScoreType.SCORE5)},
       ${getSelectScoreCountQueryByScoreType(Review20ViewScoreType.SCORE4)},
       ${getSelectScoreCountQueryByScoreType(Review20ViewScoreType.SCORE3)},
       ${getSelectScoreCountQueryByScoreType(Review20ViewScoreType.SCORE2)},
       ${getSelectScoreCountQueryByScoreType(Review20ViewScoreType.SCORE1)}
FROM tb_review tr
    INNER JOIN (
        ${getSelectFromClauseForReviewParentProd(searchTable, searchKey, extensionWhereClause)}
    ) prod_list ON tr.prod_no = prod_list.prod_no 
    INNER JOIN tb_view_basic_prod_info tvbpi ON tr.prod_no = tvbpi.prod_no
WHERE tr.exposure_yn = '${YnFlag.Const.Y}'
    AND tr.blind_yn = '${YnFlag.Const.N}'
    AND tr.del_yn = '${YnFlag.Const.N}'
    """.let { query ->
        sqlQueryWithEm.selectOne(
                query,
                hashMapOf(
                        searchKey to searchNo
                ),
                PreSatisfactionRate::class.java
        ) ?: PreSatisfactionRate()
    }

    private fun execAvgSatisfactionPercentageQuery(queryId: String,
                                                   searchNo: Number,
                                                   searchTable: String,
                                                   searchKey: String,
                                                   extensionWhereClause: String
    ): PreSatisfactionRate = """
/* $hintPrefix $queryId */
SELECT ${getSelectScoreQueryByScoreType(Review20ViewScoreType.SCORE5)},
       ${getSelectScoreQueryByScoreType(Review20ViewScoreType.SCORE4)},
       ${getSelectScoreQueryByScoreType(Review20ViewScoreType.SCORE3)},
       ${getSelectScoreQueryByScoreType(Review20ViewScoreType.SCORE2)},
       ${getSelectScoreQueryByScoreType(Review20ViewScoreType.SCORE1)}
FROM tb_review tr
    INNER JOIN $searchTable joinTable ON tr.prod_no = joinTable.prod_no 
        AND joinTable.use_yn = '${UpperYnFlag.Const.Y}'
    INNER JOIN tb_view_basic_prod_info tvbpi ON tr.prod_no = tvbpi.prod_no
        ${QueryUtil.Constants.dealOrCategoryTvbpiJoinCondition}
WHERE joinTable.${searchKey} = :${searchKey}
    $extensionWhereClause
    AND tr.exposure_yn = '${YnFlag.Const.Y}'
    AND tr.blind_yn = '${YnFlag.Const.N}'
    AND tr.del_yn = '${YnFlag.Const.N}'""".let { query ->
        sqlQueryWithEm.selectOne(
                query,
                hashMapOf(
                        searchKey to searchNo
                ),
                PreSatisfactionRate::class.java
        )!!
    }

    private fun execAvgSatisfactionPercentageByCatalogWithParentProdQuery(queryId: String,
                                                                          searchNo: Number,
                                                                          searchTable: String,
                                                                          searchKey: String,
                                                                          extensionWhereClause: String
    ): PreSatisfactionRate = """
/* $hintPrefix $queryId */
SELECT ${getSelectScoreQueryByScoreType(Review20ViewScoreType.SCORE5)},
       ${getSelectScoreQueryByScoreType(Review20ViewScoreType.SCORE4)},
       ${getSelectScoreQueryByScoreType(Review20ViewScoreType.SCORE3)},
       ${getSelectScoreQueryByScoreType(Review20ViewScoreType.SCORE2)},
       ${getSelectScoreQueryByScoreType(Review20ViewScoreType.SCORE1)}
FROM tb_review tr
    INNER JOIN (
      ${getSelectFromClauseForReviewParentProd(searchTable, searchKey, extensionWhereClause)}
    ) prod_list ON tr.prod_no = prod_list.prod_no 
    INNER JOIN tb_view_basic_prod_info tvbpi ON tr.prod_no = tvbpi.prod_no
WHERE 1 = 1
    AND tr.exposure_yn = '${YnFlag.Const.Y}'
    AND tr.blind_yn = '${YnFlag.Const.N}'
    AND tr.del_yn = '${YnFlag.Const.N}'""".let { query ->
        sqlQueryWithEm.selectOne(
                query,
                hashMapOf(
                        searchKey to searchNo
                ),
                PreSatisfactionRate::class.java
        )!!
    }

    private fun execAvgSatisfactionPercentageWithParentProdQuery(queryId: String,
                                                                 searchNo: Number,
                                                                 searchTable: String,
                                                                 searchKey: String,
                                                                 extensionWhereClause: String
    ): PreSatisfactionRate = """
/* $hintPrefix $queryId */
SELECT ${getSelectScoreQueryByScoreType(Review20ViewScoreType.SCORE5)},
       ${getSelectScoreQueryByScoreType(Review20ViewScoreType.SCORE4)},
       ${getSelectScoreQueryByScoreType(Review20ViewScoreType.SCORE3)},
       ${getSelectScoreQueryByScoreType(Review20ViewScoreType.SCORE2)},
       ${getSelectScoreQueryByScoreType(Review20ViewScoreType.SCORE1)}
FROM tb_review tr
    INNER JOIN (
      ${getSelectFromClauseForReviewParentProd(searchTable, searchKey, extensionWhereClause)}
    ) prod_list ON tr.prod_no = prod_list.prod_no 
WHERE tr.exposure_yn = '${YnFlag.Const.Y}'
    AND tr.blind_yn = '${YnFlag.Const.N}'
    AND tr.del_yn = '${YnFlag.Const.N}'""".let { query ->
        sqlQueryWithEm.selectOne(
                query,
                hashMapOf(
                        searchKey to searchNo
                ),
                PreSatisfactionRate::class.java
        )!!
    }


    override fun avgSatisfactionPercentageByProdNo(prodNo: BigInteger): PreSatisfactionRate = """
/* $hintPrefix ReviewEmRepository.avgSatisfactionPercentageByProdNo */
SELECT ${getSelectScoreQueryByScoreType(Review20ViewScoreType.SCORE5)},
       ${getSelectScoreQueryByScoreType(Review20ViewScoreType.SCORE4)},
       ${getSelectScoreQueryByScoreType(Review20ViewScoreType.SCORE3)},
       ${getSelectScoreQueryByScoreType(Review20ViewScoreType.SCORE2)},
       ${getSelectScoreQueryByScoreType(Review20ViewScoreType.SCORE1)}
FROM tb_review tr
WHERE tr.prod_no = :prodNo
    AND tr.exposure_yn = '${YnFlag.Const.Y}'
    AND tr.blind_yn = '${YnFlag.Const.N}'
    AND tr.del_yn = '${YnFlag.Const.N}'""".let { query ->
        sqlQueryWithEm.selectOne(
                query,
                hashMapOf(
                        "prodNo" to prodNo
                ),
                PreSatisfactionRate::class.java
        )!!
    }

    override fun avgSatisfactionPercentageByProdNoWithParentProd(prodNo: BigInteger): PreSatisfactionRate = """
/* $hintPrefix ReviewEmRepository.avgSatisfactionPercentageByProdNo */
SELECT ${getSelectScoreQueryByScoreType(Review20ViewScoreType.SCORE5)},
       ${getSelectScoreQueryByScoreType(Review20ViewScoreType.SCORE4)},
       ${getSelectScoreQueryByScoreType(Review20ViewScoreType.SCORE3)},
       ${getSelectScoreQueryByScoreType(Review20ViewScoreType.SCORE2)},
       ${getSelectScoreQueryByScoreType(Review20ViewScoreType.SCORE1)}
FROM tb_review tr
INNER JOIN (${QueryUtil.Constants.selectProdWithParentProd}) prod_list on tr.prod_no = prod_list.prod_no
WHERE tr.exposure_yn = '${YnFlag.Const.Y}'
    AND tr.blind_yn = '${YnFlag.Const.N}'
    AND tr.del_yn = '${YnFlag.Const.N}'""".let { query ->
        sqlQueryWithEm.selectOne(
                query,
                hashMapOf(
                        "prodNo" to prodNo
                ),
                PreSatisfactionRate::class.java
        )!!
    }

    private fun getSelectScoreQueryByScoreType(viewScoreType: Review20ViewScoreType) =
            "COALESCE(FLOOR(SUM(IF(tr.order_satisfaction = ${viewScoreType.satisfaction}, 1, 0)) / COUNT(*) * 100), 0) AS score${viewScoreType.satisfaction}"

    private fun getSelectScoreCountQueryByScoreType(viewScoreType: Review20ViewScoreType) =
            "COALESCE(SUM(IF(tr.order_satisfaction=${viewScoreType.satisfaction}, 1, 0)), 0) AS score${viewScoreType.satisfaction}"

    /**
     * Vertical
     */
    override fun searchUserReviewByLastReviewSeqAndReviewChannel(mId: Long,
                                                                 isMine: Boolean,
                                                                 lastReviewSeq: Long,
                                                                 limit: Long,
                                                                 reviewChannel: ReviewChannel
    ): List<Review20> {
        val params = mutableMapOf<String, Any>(
                "mId" to mId,
                "limit" to limit
        )

        val reviewChannelQuery: String = QueryUtil.getReviewChannelEqualClause("tr")
        params["reviewChannel"] = reviewChannel.constant

        val lastReviewSeqClause = if (lastReviewSeq < 0) {
            ""
        } else {
            params["lastReviewSeq"] = lastReviewSeq
            """AND (tr.reg_date < (SELECT reg_date FROM tb_review WHERE review_seq = :lastReviewSeq)
                        OR (tr.reg_date = (SELECT reg_date FROM tb_review WHERE review_seq = :lastReviewSeq)
                            AND tr.review_seq < :lastReviewSeq
                        )
                    )""".trimIndent()
        }

        val query = """ 
                ${getSelectFromClauseForUserReview("ReviewEmRepository.searchUserReviewByLastReviewSeq", isMine)}
                    $reviewChannelQuery
                    $lastReviewSeqClause
                ORDER BY tr.review_seq DESC
                LIMIT :limit
            """.trimIndent()

        return sqlQueryWithEm.select(
                query,
                params,
                Review20::class.java
        )
    }

    override fun countWrittenReviewAndReviewChannel(mId: Long,
                                                    isShowBlind: Boolean,
                                                    reviewChannel: ReviewChannel
    ): Long {
        val params = mutableMapOf<String, Any>(
                "mId" to mId
        )
        val reviewChannelQuery: String = QueryUtil.getReviewChannelEqualClause("tr")
        params["reviewChannel"] = reviewChannel.constant

        return (sqlQueryWithEm.selectOne(
                """
                        /* $hintPrefix ReviewEmRepository.countWrittenReview */
                        SELECT COUNT(1)
                        FROM tb_review tr
                        INNER JOIN tb_view_basic_prod_info tvbpi ON tr.prod_no = tvbpi.prod_no
                        WHERE tr.review_m_id = :mId
                            AND tr.del_yn = '${YnFlag.N}'
                            AND tr.exposure_yn = '${YnFlag.Y}'
                            ${if (isShowBlind) "" else "AND tr.blind_yn = '${YnFlag.N}' AND tvbpi.adult_limit_yn = '${YnFlag.N}'"}
                            $reviewChannelQuery
                    """.trimIndent(),
                params
        ) as BigInteger).toLong()
    }
}
