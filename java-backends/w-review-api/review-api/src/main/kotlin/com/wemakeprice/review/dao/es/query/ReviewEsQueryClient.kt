package com.wemakeprice.review.dao.es.query

import co.elastic.clients.elasticsearch.ElasticsearchClient
import co.elastic.clients.elasticsearch.core.IndexRequest
import co.elastic.clients.elasticsearch.core.SearchRequest
import co.elastic.clients.elasticsearch.core.UpdateRequest
import com.fasterxml.jackson.databind.ObjectMapper
import com.wemakeprice.review.common.enums.EsIndexType
import com.wemakeprice.review.dao.es.dto.ReviewEsDto
import com.wemakeprice.review.dao.es.dto.ReviewEsDtoWithoutId
import com.wemakeprice.review.dao.wmp_review.repository.TbReviewRepository
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Component
import java.math.BigInteger


@Component
class ReviewEsQueryClient(
        private val esClient: ElasticsearchClient,
        private val tbReviewRepository: TbReviewRepository
) {
    private val log = LoggerFactory.getLogger(ReviewEsQueryClient::class.java)

    fun findByReviewEsSeq(id: BigInteger): ReviewEsDtoWithoutId? {
        try {
            val searchRequest = SearchRequest.of { i ->
                i
                        .index(EsIndexType.Const.REVIEW_INDEX_NORI)
                        .query { q ->
                            q.term { t ->
                                t.field("review_seq").value { v -> v.stringValue(id.toString()) }
                            }
                        }
            }
            val searchResponse = esClient.search(searchRequest, ReviewEsDtoWithoutId::class.java)
            val hints = searchResponse.hits().hits()
            if (0 == hints.size || null == hints) {
                return null
            }
            return hints[0].source()
        } catch (e: Exception) {
            log.error("findByReviewEsSeq = (" +
                      "reviewSeq = ${ObjectMapper().writeValueAsString(id)}  //  " +
                      "error =  ${e.message})")
        }

        return null
    }

    // update & insert
    fun upsertReviewEs(id: BigInteger): ReviewEsDto? {
        val findESReviews = tbReviewRepository.findEsReviewByReviewSeq(id)
        if (null == findESReviews) {
            log.error("upsertReviewEs is null = (" +
                      "reviewSeq = ${ObjectMapper().writeValueAsString(id)})")
            return null
        }

        val reviewEsDto = ReviewEsDto(
                id = id,
                document = ReviewEsDtoWithoutId(findESReviews)
        )

        try {
            esClient.index(IndexRequest.of<ReviewEsDtoWithoutId> { i ->
                i
                        .index(EsIndexType.Const.REVIEW_INDEX_NORI)
                        .id(id.toString())
                        .document(reviewEsDto.document)
            })
        } catch (e: Exception) {
            log.error("upsertReviewEs = (" +
                      "reviewSeq = ${ObjectMapper().writeValueAsString(id)}  //  " +
                      "tbReview =  ${ObjectMapper().writeValueAsString(findESReviews)}  //  " +
                      "error =  ${e.message})")
        }

        return reviewEsDto
    }

    fun updateReviewEsWithMap(id: BigInteger, updateMap: Map<String, Any>) {
        try {
            val updateRequest = UpdateRequest.of<ReviewEsDtoWithoutId, Map<String, Any>> { i ->
                i
                        .index(EsIndexType.Const.REVIEW_INDEX_NORI)
                        .id(id.toString())
                        .doc(updateMap)
            }
            esClient.update(updateRequest, ReviewEsDtoWithoutId::class.java)
        } catch (e: Exception) {
            log.error("updateReviewEsWithMap = (" +
                      "reviewSeq = ${ObjectMapper().writeValueAsString(id)}  //  " +
                      "updateMap =  ${ObjectMapper().writeValueAsString(updateMap)}  //  " +
                      "error =  ${e.message})")
        }
    }
}