package com.wemakeprice.review.dao.wmp_review.repository

import com.wemakeprice.review.dao.wmp_review.entity.TbReviewSurveyAnswerHistory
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
interface TbReviewSurveyAnswerHistoryRepository : JpaRepository<TbReviewSurveyAnswerHistory, Long> {

    @Modifying
    @Query("""
        INSERT INTO
           tb_review_survey_answer_history ( action_cd, review_seq, question_seq, input_type_cd, answer_value, reg_dt ) 
           SELECT
              :historyActionCode AS action_cd,
              sa.review_seq,
              sa.question_seq,
              sq.input_type_cd,
              sa.input_value AS answer_value,
              :regDt AS reg_dt 
           FROM
              tb_review_survey_answer sa
              INNER JOIN tb_survey_question sq ON sq.question_seq = sa.question_seq
           WHERE
              sa.review_seq = :reviewSeq
    """, nativeQuery = true)
    @QueryHints(value = [
        QueryHint(name = org.hibernate.jpa.QueryHints.HINT_COMMENT,
                  value = "${QueryUtil.Constants.hintPrefix} TbReviewSurveyAnswerHistoryRepository.insertBySelect")
    ])
    fun insertBySelect(reviewSeq: BigInteger, regDt: Date, historyActionCode: String)
}