package com.wemakeprice.review.dao.wmp_review.repository

import com.wemakeprice.review.dao.wmp_review.entity.TbSurveyQuestionAttrObjective
import com.wemakeprice.review.lib.QueryUtil
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.QueryHints
import org.springframework.stereotype.Repository
import javax.persistence.QueryHint

@Repository
interface TbSurveyQuestionAttrObjectiveRepository : JpaRepository<TbSurveyQuestionAttrObjective, Long> {
    @QueryHints(value = [QueryHint(name = org.hibernate.jpa.QueryHints.HINT_COMMENT,
                                   value = "${QueryUtil.Constants.hintPrefix} TbSurveyQuestionAttrObjectiveRepository.findByQuestionSeq")])
    fun findByQuestionSeq(questionSeq: Long): List<TbSurveyQuestionAttrObjective>

    fun findByQuestionSeqOrderByAttrSeqAsc(questionSeq: Long): List<TbSurveyQuestionAttrObjective>
}