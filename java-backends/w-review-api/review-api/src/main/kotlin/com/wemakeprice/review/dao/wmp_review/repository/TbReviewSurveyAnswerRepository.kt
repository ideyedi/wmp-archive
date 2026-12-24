package com.wemakeprice.review.dao.wmp_review.repository

import com.wemakeprice.review.dao.wmp_review.entity.TbReviewSurveyAnswer
import com.wemakeprice.review.dao.wmp_review.entity.custom.SurveyAnswer
import com.wemakeprice.review.enums.SurveyInputType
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
interface TbReviewSurveyAnswerRepository :
        JpaRepository<TbReviewSurveyAnswer, TbReviewSurveyAnswer.Companion.CompositeId> {

    @Query("""
        SELECT 
            trsa.review_seq as reviewSeq,
            tsq.name as questionText,
            tsq.type_cd as typeCd,
            tsq.input_type_cd as inputTypeCd,
            CASE 
                WHEN tsq.input_type_cd = '${SurveyInputType.Constants.OBJECTIVE}' THEN 
                    IFNULL((
                        SELECT
                            tsqao.item_value
                        FROM tb_survey_question_attr_objective tsqao 
                        WHERE tsqao.attr_seq = trsa.chosen_objective_attr_seq
                    ), '')
                WHEN tsq.input_type_cd = '${SurveyInputType.Constants.SUBJECTIVE}' THEN 
                    CONCAT(
                        IFNULL(trsa.input_value, ''), 
                        IFNULL((
                            SELECT
                                tsqao.item_unit
                            FROM tb_survey_question_attr_subjective tsqao 
                            WHERE tsqao.question_seq = trsa.question_seq
                        ), '')
                    )
                ELSE ''
            END AS answerTextValue,
            CASE 
                WHEN tsq.input_type_cd = '${SurveyInputType.Constants.RATING}' THEN  
                    IFNULL(trsa.rating_value, 0.0)
                ELSE 0.0
            END AS answerRatingValue
        FROM 
            tb_review_survey_answer trsa
            INNER JOIN tb_survey_question tsq
                ON tsq.question_seq = trsa.question_seq 
                AND tsq.use_yn = '${YnFlag.Const.Y}'
            INNER JOIN tb_survey_question_category_mapping tsqcm
                ON tsqcm.question_seq = trsa.question_seq 
                AND tsqcm.cate_cd = :surveyMappedCateCd
        WHERE
            trsa.review_seq IN :reviewSeq
        ORDER BY 
            trsa.review_seq ASC,
            tsqcm.priority ASC, 
            tsqcm.question_seq ASC 
    """, nativeQuery = true)
    @QueryHints(value = [
        QueryHint(name = org.hibernate.jpa.QueryHints.HINT_COMMENT,
                  value = "${QueryUtil.Constants.hintPrefix} TbReviewSurveyAnswerRepository.findSurveyAnswer")
    ])
    fun findSurveyAnswer(reviewSeq: List<BigInteger>, surveyMappedCateCd: Long): List<SurveyAnswer>

    fun findByReviewSeqAndQuestionSeq(reviewSeq: BigInteger, questionSeq: Long): TbReviewSurveyAnswer?

    @Modifying
    @Query("""
        UPDATE
           tb_review_survey_answer 
        SET
           prod_no = :orgProdNo,
           chg_dt = :chgDt
        WHERE
           review_seq = :reviewSeq 
           AND prod_no = :prodNo
    """, nativeQuery = true)
    @QueryHints(value = [
        QueryHint(name = org.hibernate.jpa.QueryHints.HINT_COMMENT,
                  value = "${QueryUtil.Constants.hintPrefix} TbReviewSurveyAnswerRepository.updateSurveyAnswerProdNoByReviewSeqAndProdNo")
    ])
    fun updateSurveyAnswerProdNoByReviewSeqAndProdNo(reviewSeq: BigInteger,
                                                     prodNo: BigInteger,
                                                     orgProdNo: BigInteger,
                                                     chgDt: Date
    )
}