package com.wemakeprice.review.api.brandStore

import com.wemakeprice.review.api.brandStore.constant.BrandStoreConstant.defaultLimit
import com.wemakeprice.review.api.brandStore.constant.BrandStoreConstant.defaultPage
import com.wemakeprice.review.api.brandStore.constant.BrandStoreConstant.minOrderSatisfaction
import com.wemakeprice.review.config.RedisCacheConfig
import com.wemakeprice.review.config.db.WmpReviewDbConfiguration
import com.wemakeprice.review.dao.wmp_review.entity.custom.Review20
import com.wemakeprice.review.dao.wmp_review.repository.TbReviewRepository
import org.springframework.cache.annotation.CacheConfig
import org.springframework.cache.annotation.Cacheable
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Propagation
import org.springframework.transaction.annotation.Transactional
import java.math.BigInteger

@Transactional(transactionManager = WmpReviewDbConfiguration.TRANSACTION_MANAGER,
               propagation = Propagation.REQUIRED,
               readOnly = true)
@Service
@CacheConfig(cacheManager = "redisCacheManager")
class BrandStoreCacheService(
        private val tbReviewRepository: TbReviewRepository
) {
    /**
     * 페이지마다 쿼리할 필요가 없다고 판단, 최대 9개를 항상 들고 있는다.
     */
    @Cacheable(cacheNames = [RedisCacheConfig.BRANDSTORE_BEST_REVIEWS_CACHE_KEY],
               key = "#brandStoreSeq",
               unless = "#result.size() == 0")
    fun getBestReviewsCache(brandStoreSeq: BigInteger): List<Review20> {
        return tbReviewRepository.searchByBrandStoreSeq(brandStoreSeq,
                                                        minOrderSatisfaction,
                                                        defaultPage,
                                                        defaultLimit)
    }
}