package com.wemakeprice.review.config

import org.slf4j.LoggerFactory
import org.springframework.cache.Cache
import org.springframework.cache.interceptor.CacheErrorHandler

class RedisErrorHandler: CacheErrorHandler {
    private val logger = LoggerFactory.getLogger(RedisErrorHandler::class.java)

    override fun handleCacheGetError(exception: RuntimeException, cache: Cache, key: Any) {
        logger.error("Error in cache while getting {} {}", cache.name, key, exception)
    }

    override fun handleCachePutError(exception: RuntimeException, cache: Cache, key: Any, value: Any?) {
        logger.error("Error in cache while putting {} {}", cache.name, key, exception)
    }

    override fun handleCacheEvictError(exception: RuntimeException, cache: Cache, key: Any) {
        logger.error("Error in cache while evicting {} {}", cache.name, key, exception)
    }

    override fun handleCacheClearError(exception: RuntimeException, cache: Cache) {
        logger.error("Error in cache while clearing {}", cache.name, exception)
    }
}