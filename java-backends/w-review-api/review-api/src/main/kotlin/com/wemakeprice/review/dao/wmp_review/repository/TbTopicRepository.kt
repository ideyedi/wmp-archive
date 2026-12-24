package com.wemakeprice.review.dao.wmp_review.repository

import com.wemakeprice.review.dao.wmp_review.entity.TbTopic
import com.wemakeprice.review.lib.QueryUtil
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.QueryHints
import org.springframework.stereotype.Repository
import java.math.BigInteger
import java.util.*
import javax.persistence.QueryHint

@Repository
interface TbTopicRepository : JpaRepository<TbTopic, BigInteger> {
    @QueryHints(value = [
        QueryHint(name = org.hibernate.jpa.QueryHints.HINT_COMMENT,
                  value = "${QueryUtil.Constants.hintPrefix} TbTopicRepository.findByTopicSeqIn")
    ])
    fun findByTopicSeqIn(topicSeq: List<BigInteger>): List<TbTopic>

    @QueryHints(value = [
        QueryHint(name = org.hibernate.jpa.QueryHints.HINT_COMMENT,
                  value = "${QueryUtil.Constants.hintPrefix} TbTopicRepository.findByUseYnAndDispStartDtLessThanEqualAndDispEndDtGreaterThanEqualOrderByPriorityAsc")
    ])
    fun findByUseYnAndDispStartDtLessThanEqualAndDispEndDtGreaterThanEqualOrderByPriorityAsc(
            useYn: String,
            dispStartDt: Date,
            dispEndDt: Date
    ): List<TbTopic>

    @QueryHints(value = [
        QueryHint(name = org.hibernate.jpa.QueryHints.HINT_COMMENT,
                  value = "${QueryUtil.Constants.hintPrefix} TbTopicRepository.findByTopicSeq")
    ])
    fun findByTopicSeq(topicSeq: BigInteger): TbTopic?

    @QueryHints(value = [
        QueryHint(name = org.hibernate.jpa.QueryHints.HINT_COMMENT,
                  value = "${QueryUtil.Constants.hintPrefix} TbTopicRepository.findByTopicName")
    ])
    fun findByTopicName(topicName: String): TbTopic?

    @QueryHints(value = [
        QueryHint(name = org.hibernate.jpa.QueryHints.HINT_COMMENT,
                  value = "${QueryUtil.Constants.hintPrefix} TbTopicRepository.findByTopicSeqAndUseYnAndDispStartDtLessThanEqualAndDispEndDtGreaterThanEqual")
    ])
    fun findByTopicSeqAndUseYnAndDispStartDtLessThanEqualAndDispEndDtGreaterThanEqual(
            topicSeq: BigInteger,
            useYn: String,
            dispStartDt: Date,
            dispEndDt: Date
    ): List<TbTopic>
}