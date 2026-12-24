package com.wemakeprice.review.common

import com.wemakeprice.review.config.RedisCacheConfig
import com.wemakeprice.review.config.db.WmpReviewDbConfiguration
import com.wemakeprice.review.dao.wmp_review.repository.TbReviewRepository
import com.wemakeprice.review.lib.toDate
import org.springframework.cache.annotation.Cacheable
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Propagation
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDate

@Transactional(transactionManager = WmpReviewDbConfiguration.TRANSACTION_MANAGER,
               propagation = Propagation.REQUIRED,
               readOnly = true)
@Service
class CommonService(
        private val tbReviewRepository: TbReviewRepository
) {
    @Cacheable(cacheNames = [RedisCacheConfig.COMMON_FIRST_REVIEW_SEQ_CACHE_KEY],
               key = "#regDate.toString()",
               unless = "#result == null")
    fun getReviewSeqByRegDate(regDate: LocalDate) =
            tbReviewRepository.findTop1ByRegDateAfter(regDate.toDate())?.reviewSeq
}