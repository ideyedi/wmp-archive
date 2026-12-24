package com.wemakeprice.review.dao.wmp_review.repository

import com.wemakeprice.review.dao.wmp_review.entity.TbTopicReview
import com.wemakeprice.review.enums.YnFlag
import com.wemakeprice.review.lib.QueryUtil
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.data.jpa.repository.QueryHints
import org.springframework.stereotype.Repository
import java.math.BigInteger
import javax.persistence.QueryHint

@Repository
interface TbTopicReviewRepository : JpaRepository<TbTopicReview, TbTopicReview.Companion.CompositeId> {
    @Query(
            """
                SELECT ttr.*
                FROM tb_topic_review ttr
                INNER JOIN tb_topic tt on ttr.topic_seq = tt.topic_seq
                WHERE ttr.review_seq = :reviewSeq AND ttr.del_yn = '${YnFlag.Const.N}'
            """, nativeQuery = true
    )
    @QueryHints(value = [
        QueryHint(name = org.hibernate.jpa.QueryHints.HINT_COMMENT,
                  value = "${QueryUtil.Constants.hintPrefix} TbTopicReviewRepository.findByReviewSeq")
    ])
    fun findByReviewSeq(reviewSeq: BigInteger): List<TbTopicReview>
}