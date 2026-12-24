package com.wemakeprice.review.dao.wmp_review.repository

import com.wemakeprice.review.dao.wmp_review.entity.TbReviewSurveyRatingSummaryByProd
import com.wemakeprice.review.dao.wmp_review.entity.custom.SurveyAnswerRatingSummary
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
interface TbReviewSurveyRatingSummaryByProdRepository :
        JpaRepository<TbReviewSurveyRatingSummaryByProd, TbReviewSurveyRatingSummaryByProd.Companion.CompositeId> {

    @Query("""
        SELECT
            tsq.question_seq AS questionSeq,
            tsq.name,
            IFNULL(trsrsbp.rating_value, 0) AS ratingValue,
            IFNULL(trsrsbp.total_rating_count, 0) AS totalRatingCount
        FROM 
            tb_survey_question tsq
            INNER JOIN tb_survey_question_category_mapping tsqcm
                ON tsqcm.question_seq = tsq.question_seq 
                AND tsqcm.cate_cd = :surveyMappedCateCd
            LEFT JOIN tb_review_survey_rating_summary_by_prod trsrsbp
                ON trsrsbp.prod_no = :prodNo
                AND trsrsbp.question_seq = tsq.question_seq
        WHERE
            tsq.use_yn = '${YnFlag.Const.Y}'
            AND tsq.type_cd = '${SurveyType.Constants.PRODUCT}'
            AND tsq.input_type_cd = '${SurveyInputType.Constants.RATING}'
        ORDER BY
            tsqcm.priority ASC,
            tsq.question_seq ASC
    """, nativeQuery = true)
    @QueryHints(value = [
        QueryHint(name = org.hibernate.jpa.QueryHints.HINT_COMMENT,
                  value = "${QueryUtil.Constants.hintPrefix} TbReviewSurveyRatingSummaryByProdRepository.findSurveyAnswerSummaryForProductQuestion")
    ])
    fun findSurveyAnswerSummaryForProductQuestion(prodNo: BigInteger,
                                                  surveyMappedCateCd: Long
    ): List<SurveyAnswerRatingSummary>

    @Modifying
    @Query("""
        INSERT INTO tb_review_survey_rating_summary_by_prod (
            prod_no, 
            question_seq,
            rating_value,
            total_rating_count,
            reg_dt,
            chg_dt
        ) 
        VALUE (
            :prodNo,
            :questionSeq,
            :ratingValue,
            1,
            :regDt,
            :chgDt 
        ) 
        ON DUPLICATE KEY UPDATE 
            total_rating_count = total_rating_count + :ratingValueCount,
            chg_dt = :chgDt
    """, nativeQuery = true)
    @QueryHints(value = [
        QueryHint(name = org.hibernate.jpa.QueryHints.HINT_COMMENT,
                  value = "${QueryUtil.Constants.hintPrefix} TbReviewSurveyRatingSummaryByProdRepository.upsertTotalRatingCount")
    ])
    fun upsertTotalRatingCount(prodNo: BigInteger,
                               questionSeq: Long,
                               ratingValue: Long,
                               ratingValueCount: Long,
                               regDt: Date,
                               chgDt: Date
    )

    @Modifying
    @Query("""
        INSERT INTO tb_review_survey_rating_summary_by_prod (
            prod_no, 
            question_seq,
            rating_value,
            total_rating_count,
            reg_dt,
            chg_dt
        ) 
        VALUE (
            :prodNo,
            :questionSeq,
            :ratingValue,
            :ratingValueCount,
            :regDt,
            :chgDt 
        ) 
        ON DUPLICATE KEY UPDATE 
            total_rating_count = :ratingValueCount,
            chg_dt = :chgDt
    """, nativeQuery = true)
    @QueryHints(value = [
        QueryHint(name = org.hibernate.jpa.QueryHints.HINT_COMMENT,
                  value = "${QueryUtil.Constants.hintPrefix} TbReviewSurveyRatingSummaryByProdRepository.upsertTotalRatingCountAbsolutely")
    ])
    fun upsertTotalRatingCountAbsolutely(prodNo: BigInteger,
                                         questionSeq: Long,
                                         ratingValue: Long,
                                         ratingValueCount: Long,
                                         regDt: Date,
                                         chgDt: Date
    )

    @Query("""
        SELECT 
            tr.prod_no
            , tsq.question_seq
            , trsa2.rating_value
            , COUNT(1) AS total_rating_count
            , NOW() AS reg_dt -- No Use. Just for Make Entity Object
            , NOW() AS chg_dt -- No Use. Just for Make Entity Object
        FROM 
            tb_review_survey_answer AS trsa2
            INNER JOIN tb_survey_question AS tsq
                ON trsa2.question_seq = tsq.question_seq 
                AND tsq.input_type_cd = '${SurveyInputType.Constants.RATING}'
                AND tsq.type_cd = '${SurveyType.Constants.PRODUCT}'
            INNER JOIN tb_review AS tr 
                ON trsa2.review_seq = tr.review_seq 
        WHERE trsa2.prod_no = :prodNo
            AND trsa2.review_seq = :reviewSeq
        GROUP BY
            tr.prod_no
            , tsq.question_seq
            , trsa2.rating_value
    """, nativeQuery = true)
    @QueryHints(value = [
        QueryHint(name = org.hibernate.jpa.QueryHints.HINT_COMMENT,
                  value = "${QueryUtil.Constants.hintPrefix} TbReviewSurveyRatingSummaryByProdRepository.findRatingSummaryByProdNoAndReviewSeq")
    ])
    fun findRatingSummaryByProdNoAndReviewSeq(prodNo: BigInteger,
                                              reviewSeq: BigInteger
    ): List<TbReviewSurveyRatingSummaryByProd>

    @Query("""
        SELECT 
            tr.prod_no
            , tsq.question_seq
            , trsa2.rating_value
            , COUNT(1) AS total_rating_count
            , NOW() AS reg_dt -- No Use. Just for Make Entity Object
            , NOW() AS chg_dt -- No Use. Just for Make Entity Object
        FROM 
            tb_review_survey_answer AS trsa2
            INNER JOIN tb_survey_question AS tsq
                ON trsa2.question_seq = tsq.question_seq 
                AND tsq.input_type_cd = '${SurveyInputType.Constants.RATING}'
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
            , trsa2.rating_value
    """, nativeQuery = true)
    @QueryHints(value = [
        QueryHint(name = org.hibernate.jpa.QueryHints.HINT_COMMENT,
                  value = "${QueryUtil.Constants.hintPrefix} TbReviewSurveyRatingSummaryByProdRepository.findRatingSummaryByProdNo")
    ])
    fun findRatingSummaryByProdNo(prodNo: BigInteger): List<TbReviewSurveyRatingSummaryByProd>

    @Modifying
    @Query("""
        UPDATE
           tb_review_survey_rating_summary_by_prod 
        SET
           total_rating_count = 0,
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