package com.wemakeprice.review.dao.mongo.repository

import com.wemakeprice.review.common.constants.EpReviewConst
import com.wemakeprice.review.common.enums.ReviewSnsSortType
import com.wemakeprice.review.dao.mongo.entity.EpReview
import com.wemakeprice.review.dao.mongo.entity.ScoreCount
import org.springframework.core.env.Environment
import org.springframework.data.domain.Sort
import org.springframework.data.mongodb.core.ReactiveMongoTemplate
import org.springframework.data.mongodb.core.aggregation.Aggregation
import org.springframework.data.mongodb.core.aggregation.GroupOperation
import org.springframework.data.mongodb.core.query.Criteria
import org.springframework.data.mongodb.core.query.Query
import org.springframework.data.mongodb.core.query.inValues
import org.springframework.data.mongodb.core.query.isEqualTo
import org.springframework.stereotype.Repository
import reactor.core.publisher.Flux
import reactor.core.publisher.Mono
import java.util.*

interface CustomEpReviewRepository {
    fun countByProductIdIn(productIdList: List<String>, photoReviewOnly: Boolean): Mono<Long>
    fun aggregateSatisfaction(productIdList: List<String>): Flux<ScoreCount>
    fun findByProductIdIn(productIdList: List<String>,
                          sortType: ReviewSnsSortType,
                          limit: Long,
                          lastParameter: Long,
                          lastReviewId: String,
                          photoReviewOnly: Boolean
    ): Flux<EpReview>
}

@Repository
class CustomEpReviewRepositoryImpl(
        private val template: ReactiveMongoTemplate,
        private val env: Environment
) : CustomEpReviewRepository {
    override fun countByProductIdIn(productIdList: List<String>, photoReviewOnly: Boolean): Mono<Long> {
        return template.count(Query(Criteria.where(EpReviewConst.PRODUCT_NO).inValues(productIdList)).apply {
            this.addCriteria(queryIsDeletedFalse())
        }.apply {
            if (photoReviewOnly) this.addCriteria(queryPhotoReviewOnly())
        }, EpReviewConst.COLLECTION_NAME)
    }

    override fun aggregateSatisfaction(productIdList: List<String>): Flux<ScoreCount> {
        val group: GroupOperation = Aggregation.group(EpReviewConst.SCORE).count().`as`(EpReviewConst.COUNT)
        val aggregation: Aggregation = Aggregation.newAggregation(
                Aggregation.match(Criteria.where(EpReviewConst.PRODUCT_NO).inValues(productIdList)
                                          .apply {
                                              this.andOperator(queryIsDeletedFalse())
                                          }), group)

        return template.aggregate(aggregation,
                                  EpReviewConst.COLLECTION_NAME,
                                  ScoreCount::class.java)
    }

    override fun findByProductIdIn(productIdList: List<String>,
                                   sortType: ReviewSnsSortType,
                                   limit: Long,
                                   lastParameter: Long,
                                   lastReviewId: String,
                                   photoReviewOnly: Boolean
    ): Flux<EpReview> {
        val sortField = when (sortType) {
            ReviewSnsSortType.RECENTLY           -> EpReviewConst.REG_DT
            ReviewSnsSortType.BEST_PLUS_RECENTLY -> EpReviewConst.REG_DT
            else                                 -> EpReviewConst.SCORE
        }

        val query = Query()

        val criteriaList = mutableListOf(Criteria.where(EpReviewConst.PRODUCT_NO).inValues(productIdList))
        criteriaList.add(this.queryIsDeletedFalse())

        if (lastParameter > 0L && lastReviewId.isNotEmpty()) {
            when (sortType) {
                ReviewSnsSortType.LOWER_SATISFACTION  -> criteriaList.add(
                        Criteria().orOperator(
                                Criteria.where(sortField).gt(lastParameter),
                                Criteria().andOperator(
                                        Criteria.where(sortField).isEqualTo(lastParameter),
                                        Criteria.where(EpReviewConst.REVIEW_ID).lt(lastReviewId))))

                ReviewSnsSortType.HIGHER_SATISFACTION -> criteriaList.add(
                        Criteria().orOperator(
                                Criteria.where(sortField).lt(lastParameter),
                                Criteria().andOperator(
                                        Criteria.where(sortField).isEqualTo(lastParameter),
                                        Criteria.where(EpReviewConst.REVIEW_ID).lt(lastReviewId))))

                else                                  -> criteriaList.add(
                        Criteria().orOperator(
                                Criteria.where(sortField).lt(Date(lastParameter)),
                                Criteria().andOperator(
                                        Criteria.where(sortField).lte(Date(lastParameter)),
                                        Criteria.where(EpReviewConst.REVIEW_ID).lt(lastReviewId))))
            }
        }

        if (photoReviewOnly) {
            criteriaList.add(this.queryPhotoReviewOnly())
        }

        query.addCriteria(Criteria().andOperator(*criteriaList.toTypedArray()))

        val sort = Sort.by(
                when (sortType) {
                    ReviewSnsSortType.LOWER_SATISFACTION -> Sort.Direction.ASC
                    else                                 -> Sort.Direction.DESC
                }, sortField).and(Sort.by(Sort.Direction.DESC, EpReviewConst.REVIEW_ID))



        query.with(sort)
        query.limit(limit.toInt())

        return template.find(query,
                             EpReview::class.java,
                             EpReviewConst.COLLECTION_NAME)
    }

    /**
     * 사진만 보기 쿼리
     *  image.length > 0 : ERROR 이어도 일부 이미지라도 있다면 노출한다.
     */
    private fun queryPhotoReviewOnly() = Criteria().andOperator(
            Criteria.where(EpReviewConst.IMAGES + ".0").exists(true)
    )

    private fun queryIsDeletedFalse() = Criteria.where(EpReviewConst.isDeleted).`is`(false)
}