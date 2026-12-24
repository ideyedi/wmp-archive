package com.wemakeprice.review.dao.wmp_review.repository

import com.wemakeprice.review.dao.wmp_review.entity.TbCategoryRecommendReview
import com.wemakeprice.review.lib.QueryUtil
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.data.jpa.repository.QueryHints
import org.springframework.data.repository.query.Param
import org.springframework.stereotype.Repository
import javax.persistence.QueryHint

@Repository
interface TbCategoryRecommendReviewRepository :
        JpaRepository<TbCategoryRecommendReview, TbCategoryRecommendReview.Companion.CompositeId> {


    @Query("""
        SELECT MAX(tcrr.generationNo)
        FROM TbCategoryRecommendReview tcrr
    """)
    @QueryHints(value = [QueryHint(name = org.hibernate.jpa.QueryHints.HINT_COMMENT,
                                   value = "${QueryUtil.Constants.hintPrefix} TbCategoryRecommendReviewRepository.findByMaxGenerationNo")])
    fun findByMaxGenerationNo(): Long?


    @Query("""
            SELECT  tcrr
              FROM TbCategoryRecommendReview tcrr
             WHERE tcrr.generationNo <= :targetGenerationNo
    """)
    @QueryHints(value = [QueryHint(name = org.hibernate.jpa.QueryHints.HINT_COMMENT,
                                   value = "${QueryUtil.Constants.hintPrefix} TbCategoryRecommendReviewRepository.findByGenerationNoLessThanEqual")])
    fun findByGenerationNoLessThanEqual(@Param("targetGenerationNo") targetGenerationNo: Long
    ): MutableList<TbCategoryRecommendReview>
}