package com.wemakeprice.review.common

import com.wemakeprice.review.common.dto.esEvent.EsUpdateEvent
import com.wemakeprice.review.common.dto.esEvent.EsUpsertEvent
import com.wemakeprice.review.config.db.WmpReviewDbConfiguration
import com.wemakeprice.review.dao.es.query.ReviewEsQueryClient
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Propagation
import org.springframework.transaction.annotation.Transactional
import org.springframework.transaction.event.TransactionalEventListener

@Transactional(
        transactionManager = WmpReviewDbConfiguration.TRANSACTION_MANAGER,
        propagation = Propagation.REQUIRED,
        readOnly = true
)
@Service
class EsService(
        private val reviewEsQueryClient: ReviewEsQueryClient
) {
    @TransactionalEventListener
    fun upsertReviewEs(event: EsUpsertEvent) {
        reviewEsQueryClient.upsertReviewEs(event.reviewSeq)
    }

    @TransactionalEventListener
    fun updateReviewEsWithMap(event: EsUpdateEvent) {
        reviewEsQueryClient.updateReviewEsWithMap(event.reviewSeq, event.updateMap)
    }
}