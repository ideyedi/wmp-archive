package com.wemakeprice.review.dao.wmp_review.repository

import com.wemakeprice.review.dao.wmp_review.entity.TbReviewSurveyObjectiveSummaryByProd
import com.wemakeprice.review.dao.wmp_review.entity.custom.SurveyAnswerObjectiveSummary
import com.wemakeprice.review.enums.SurveyInputType
import com.wemakeprice.review.enums.SurveyType
import com.wemakeprice.review.enums.YnFlag
import com.wemakeprice.review.lib.QueryUtil
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Modifying
import org.springframework.data.jpa.repository.Query
import org.springframework.data.jpa.repository.QueryHints
import org.springframework.stereotype.Repository
import java.math.BigInteger
import java.util.*
import javax.persistence.QueryHint

@Repository
interface TbReviewSurveyObjectiveSummaryByProdRepository :
        JpaRepository<TbReviewSurveyObjectiveSummaryByProd, TbReviewSurveyObjectiveSummaryByProd.Companion.CompositeId> {

    @Query("""
        SELECT 
            tsq.question_seq AS questionSeq,
            tsq.name,
            tsqao.item_value AS itemValue,
            IFNULL(trsosbp.total_chosen_count, 0) AS totalChosenCount
        FROM 
            tb_survey_question tsq    
            INNER JOIN tb_survey_question_attr_objective tsqao
                ON tsqao.question_seq = tsq.question_seq
            INNER JOIN tb_survey_question_category_mapping tsqcm
                ON tsqcm.question_seq = tsq.question_seq 
                AND tsqcm.cate_cd = :surveyMappedCateCd
            LEFT JOIN tb_review_survey_objective_summary_by_prod trsosbp
                ON trsosbp.question_seq = tsq.question_seq
                AND trsosbp.chosen_objective_attr_seq = tsqao.attr_seq
                AND trsosbp.prod_no = :prodNo
        WHERE
            tsq.use_yn = '${YnFlag.Const.Y}'
            AND tsq.type_cd = '${SurveyType.Constants.PRODUCT}'
            AND tsq.input_type_cd = '${SurveyInputType.Constants.OBJECTIVE}'
        ORDER BY
            tsqcm.priority ASC,
            tsq.question_seq ASC,
            tsqao.attr_seq ASC
    """, nativeQuery = true)
    @QueryHints(value = [
        QueryHint(name = org.hibernate.jpa.QueryHints.HINT_COMMENT,
                  value = "${QueryUtil.Constants.hintPrefix} TbReviewSurveyObjectiveSummaryByProdRepository.findSurveyAnswerSummaryForProductQuestion")
    ])
    fun findSurveyAnswerSummaryForProductQuestion(prodNo: BigInteger,
                                                  surveyMappedCateCd: Long
    ): List<SurveyAnswerObjectiveSummary>

    @Modifying
    @Query("""
        INSERT INTO tb_review_survey_objective_summary_by_prod (
            prod_no, 
            question_seq, 
            chosen_objective_attr_seq, 
            total_chosen_count, 
            reg_dt, 
            chg_dt
        ) 
        VALUE (
            :prodNo,
            :questionSeq,
            :chosenObjectiveAttrSeq,
            1,
            :regDt,
            :chgDt
        ) 
        ON DUPLICATE KEY UPDATE 
            total_chosen_count = total_chosen_count + :chosenCount,
            chg_dt = :chgDt
    """, nativeQuery = true)
    @QueryHints(value = [
        QueryHint(name = org.hibernate.jpa.QueryHints.HINT_COMMENT,
                  value = "${QueryUtil.Constants.hintPrefix} TbReviewSurveyObjectiveSummaryByProdRepository.upsertTotalChosenCount")
    ])
    fun upsertTotalChosenCount(prodNo: BigInteger,
                               questionSeq: Long,
                               chosenObjectiveAttrSeq: Long,
                               chosenCount: Long,
                               regDt: Date,
                               chgDt: Date
    )

    @Modifying
    @Query("""
        INSERT INTO tb_review_survey_objective_summary_by_prod (
            prod_no, 
            question_seq, 
            chosen_objective_attr_seq, 
            total_chosen_count, 
            reg_dt, 
            chg_dt
        ) 
        VALUE (
            :prodNo,
            :questionSeq,
            :chosenObjectiveAttrSeq,
            :chosenCount,
            :regDt,
            :chgDt
        ) 
        ON DUPLICATE KEY UPDATE 
            total_chosen_count = :chosenCount,
            chg_dt = :chgDt
    """, nativeQuery = true)
    @QueryHints(value = [
        QueryHint(name = org.hibernate.jpa.QueryHints.HINT_COMMENT,
                  value = "${QueryUtil.Constants.hintPrefix} TbReviewSurveyObjectiveSummaryByProdRepository.upsertTotalChosenCountAbsolutely")
    ])
    fun upsertTotalChosenCountAbsolutely(prodNo: BigInteger,
                                         questionSeq: Long,
                                         chosenObjectiveAttrSeq: Long,
                                         chosenCount: Long,
                                         regDt: Date,
                                         chgDt: Date
    )

    @Query("""
        SELECT 
            tr.prod_no
            , tsq.question_seq
            , trsa2.chosen_objective_attr_seq
            , COUNT(1) AS total_chosen_count
            , NOW() AS reg_dt -- No Use. Just for Make Entity Object
            , NOW() AS chg_dt -- No Use. Just for Make Entity Object
        FROM 
            tb_review_survey_answer AS trsa2
            INNER JOIN tb_survey_question AS tsq
                ON trsa2.question_seq = tsq.question_seq 
                AND tsq.input_type_cd = '${SurveyInputType.Constants.OBJECTIVE}'
                AND tsq.type_cd = '${SurveyType.Constants.PRODUCT}'
            INNER JOIN tb_review AS tr 
                ON trsa2.review_seq = tr.review_seq 
        WHERE trsa2.prod_no = :prodNo
            AND trsa2.review_seq = :reviewSeq
        GROUP BY
            tr.prod_no
            , tsq.question_seq
            , trsa2.chosen_objective_attr_seq
    """, nativeQuery = true)
    @QueryHints(value = [
        QueryHint(name = org.hibernate.jpa.QueryHints.HINT_COMMENT,
                  value = "${QueryUtil.Constants.hintPrefix} TbReviewSurveyObjectiveSummaryByProdRepository.findObjectiveSummaryByProdNoAndReviewSeq")
    ])
    fun findObjectiveSummaryByProdNoAndReviewSeq(prodNo: BigInteger,
                                                 reviewSeq: BigInteger
    ): List<TbReviewSurveyObjectiveSummaryByProd>

    @Query("""
        SELECT 
            tr.prod_no
            , tsq.question_seq
            , trsa2.chosen_objective_attr_seq
            , COUNT(1) AS total_chosen_count
            , NOW() AS reg_dt -- No Use. Just for Make Entity Object
            , NOW() AS chg_dt -- No Use. Just for Make Entity Object
        FROM 
            tb_review_survey_answer AS trsa2
            INNER JOIN tb_survey_question AS tsq
                ON trsa2.question_seq = tsq.question_seq 
                AND tsq.input_type_cd = '${SurveyInputType.Constants.OBJECTIVE}'
                AND tsq.type_cd = '${SurveyType.Constants.PRODUCT}'
            INNER JOIN tb_review AS tr 
                ON trsa2.review_seq = tr.review_seq 
                AND tr.del_yn = '${YnFlag.Const.N}'
                AND tr.blind_yn = '${YnFlag.Const.N}'
                AND tr.exposure_yn = '${YnFlag.Const.Y}'
        WHERE trsa2.prod_no = :prodNo
        GROUP BY
            tr.prod_no
            , tsq.question_seq
            , trsa2.chosen_objective_attr_seq
    """, nativeQuery = true)
    @QueryHints(value = [
        QueryHint(name = org.hibernate.jpa.QueryHints.HINT_COMMENT,
                  value = "${QueryUtil.Constants.hintPrefix} TbReviewSurveyObjectiveSummaryByProdRepository.findObjectiveSummaryByProdNo")
    ])
    fun findObjectiveSummaryByProdNo(prodNo: BigInteger): List<TbReviewSurveyObjectiveSummaryByProd>

    @Modifying
    @Query("""
        UPDATE
           tb_review_survey_objective_summary_by_prod 
        SET
           total_chosen_count = 0,
           chg_dt = :chgDt
        WHERE
           prod_no = :prodNo
    """, nativeQuery = true)
    @QueryHints(value = [
        QueryHint(name = org.hibernate.jpa.QueryHints.HINT_COMMENT,
                  value = "${QueryUtil.Constants.hintPrefix} TbReviewSurveyObjectiveSummaryByProdRepository.updateSummaryZeroByProdNo")
    ])
    fun updateSummaryZeroByProdNo(prodNo: BigInteger, chgDt: Date)
}