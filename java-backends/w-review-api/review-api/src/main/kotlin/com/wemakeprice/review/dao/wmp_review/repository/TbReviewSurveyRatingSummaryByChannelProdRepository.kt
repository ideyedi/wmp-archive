package com.wemakeprice.review.dao.wmp_review.repository

import com.wemakeprice.review.dao.wmp_review.entity.TbReviewSurveyRatingSummaryByChannelProd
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
interface TbReviewSurveyRatingSummaryByChannelProdRepository :
        JpaRepository<TbReviewSurveyRatingSummaryByChannelProd, TbReviewSurveyRatingSummaryByChannelProd.Companion.CompositeId> {

    @Query("""
        SELECT
           question.question_seq AS questionSeq,
           question.name,
           IFNULL(trsrsbcp.rating_value, 0) AS ratingValue,
           IFNULL(SUM(trsrsbcp.total_rating_count), 0) AS totalRatingCount 
        FROM
           (
			SELECT
				tsq.question_seq,
				tsq.name,
				tsqcm.priority
			FROM 
				tb_survey_question tsq
				INNER JOIN tb_survey_question_category_mapping tsqcm
					ON tsqcm.question_seq = tsq.question_seq 
					AND tsqcm.cate_cd = :surveyMappedCateCd
			WHERE
				tsq.use_yn = '${YnFlag.Const.Y}'
                AND tsq.type_cd = '${SurveyType.Constants.PRODUCT}'
                AND tsq.input_type_cd = '${SurveyInputType.Constants.RATING}'
           ) question             
           LEFT JOIN
              tb_review_survey_rating_summary_by_channel_prod trsrsbcp 
              ON trsrsbcp.question_seq = question.question_seq 
              AND trsrsbcp.prod_no = :prodNo
              AND trsrsbcp.review_channel IN (:reviewChannels)
        GROUP BY
            question.question_seq, question.name, trsrsbcp.rating_value   
        ORDER BY
            question.priority ASC,
            question.question_seq ASC
    """, nativeQuery = true)
    @QueryHints(value = [
        QueryHint(name = org.hibernate.jpa.QueryHints.HINT_COMMENT,
                  value = "${QueryUtil.Constants.hintPrefix} TbReviewSurveyRatingSummaryByProdRepository.findSurveyAnswerSummaryForProductQuestion")
    ])
    fun findSurveyAnswerSummaryForProductQuestion(prodNo: BigInteger,
                                                  surveyMappedCateCd: Long,
                                                  reviewChannels: List<String>
    ): List<SurveyAnswerRatingSummary>

    @Modifying
    @Query("""
        INSERT INTO tb_review_survey_rating_summary_by_channel_prod (
            prod_no, 
            review_channel,
            question_seq,
            rating_value,
            total_rating_count,
            reg_dt,
            chg_dt
        ) 
        VALUE (
            :prodNo,
            :reviewChannel,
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
                               reviewChannel: String,
                               questionSeq: Long,
                               ratingValue: Long,
                               ratingValueCount: Long,
                               regDt: Date,
                               chgDt: Date
    )

    @Modifying
    @Query("""
        INSERT INTO tb_review_survey_rating_summary_by_channel_prod (
            prod_no, 
            review_channel,
            question_seq,
            rating_value,
            total_rating_count,
            reg_dt,
            chg_dt
        ) 
        VALUE (
            :prodNo,
            :reviewChannel,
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
                                         reviewChannel: String,
                                         questionSeq: Long,
                                         ratingValue: Long,
                                         ratingValueCount: Long,
                                         regDt: Date,
                                         chgDt: Date
    )

    @Query("""
        SELECT 
            tr.prod_no
            , tr.review_channel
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
            AND tr.review_channel = :reviewChannel
        GROUP BY
            tr.prod_no
            , tr.review_channel
            , tsq.question_seq
            , trsa2.rating_value
    """, nativeQuery = true)
    @QueryHints(value = [
        QueryHint(name = org.hibernate.jpa.QueryHints.HINT_COMMENT,
                  value = "${QueryUtil.Constants.hintPrefix} TbReviewSurveyRatingSummaryByProdRepository.findRatingSummaryByProdNo")
    ])
    fun findRatingSummaryByChannelProdNo(prodNo: BigInteger,
                                         reviewChannel: String
    ): List<TbReviewSurveyRatingSummaryByChannelProd>

    @Modifying
    @Query("""
        UPDATE
           tb_review_survey_rating_summary_by_channel_prod 
        SET
           total_rating_count = 0,
           chg_dt = :chgDt
        WHERE
           prod_no = :prodNo
           AND review_channel = :reviewChannel
    """, nativeQuery = true)
    @QueryHints(value = [
        QueryHint(name = org.hibernate.jpa.QueryHints.HINT_COMMENT,
                  value = "${QueryUtil.Constants.hintPrefix} TbReviewSurveyObjectiveSummaryByProdRepository.updateSummaryZeroByProdNo")
    ])
    fun updateSummaryZeroByProdNo(prodNo: BigInteger, reviewChannel: String, chgDt: Date)
}