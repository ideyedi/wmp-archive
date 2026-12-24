package com.wemakeprice.review.config

import com.fasterxml.jackson.annotation.JsonTypeInfo
import com.fasterxml.jackson.databind.DeserializationFeature
import com.fasterxml.jackson.databind.ObjectMapper
import com.fasterxml.jackson.databind.module.SimpleModule
import com.fasterxml.jackson.module.kotlin.registerKotlinModule
import com.wemakeprice.review.api.survey.dto.SurveyTypes
import org.springframework.beans.factory.annotation.Value
import org.springframework.cache.annotation.CachingConfigurerSupport
import org.springframework.cache.annotation.EnableCaching
import org.springframework.cache.interceptor.CacheErrorHandler
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.data.redis.cache.RedisCacheConfiguration
import org.springframework.data.redis.cache.RedisCacheManager
import org.springframework.data.redis.connection.RedisConnectionFactory
import org.springframework.data.redis.serializer.GenericJackson2JsonRedisSerializer
import org.springframework.data.redis.serializer.RedisSerializationContext.SerializationPair.fromSerializer
import java.time.Duration


@Configuration
@EnableCaching
class CacheConfig(
        private val redisConnectionFactory: RedisConnectionFactory,
        @Value("\${spring.profiles.active}") private val activeProfile: String
) : CachingConfigurerSupport() {

    @Bean("redisCacheManager")
    fun redisCacheManager(): RedisCacheManager? {
        val objectMapper = ObjectMapper()
                .registerKotlinModule()
                .disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)

        val defaultTypeResolver = RedisCacheConfig.DefaultTypeResolver()
                .init(JsonTypeInfo.Id.CLASS, null)
                .inclusion(JsonTypeInfo.As.WRAPPER_ARRAY)

        objectMapper.setDefaultTyping(defaultTypeResolver)

        val simpleModule = SimpleModule()
                .addKeySerializer(Any::class.java, RedisCacheConfig.DefaultTypingKeySerializer())
                .addKeyDeserializer(Any::class.java, RedisCacheConfig.DefaultTypingKeyDeserializer())
                .addDeserializer(SurveyTypes.AnswerSummaryItemWithMaxMark::class.java, RedisCacheConfig.AnswerSummaryItemWithMaxMarkDeserializer())
                .addDeserializer(SurveyTypes.HighLevelSummaryItem::class.java, RedisCacheConfig.HighLevelSummaryItemDeserializer())

        objectMapper.registerModule(simpleModule)

        val serializer = GenericJackson2JsonRedisSerializer(objectMapper)

        val defaultConfiguration = RedisCacheConfiguration.defaultCacheConfig()
                .disableCachingNullValues()  // null value 캐시안함
                .serializeValuesWith(fromSerializer(serializer))
                .entryTtl(Duration.ofSeconds(RedisCacheConfig.DEFAULT_TTL_SEC))
                .computePrefixWith { "${RedisCacheConfig.PREFIX_SERVICE}$it:" }

        val cacheConfigurations = mutableMapOf(
                RedisCacheConfig.BRANDSTORE_BEST_REVIEWS_CACHE_KEY
                        to defaultConfiguration.entryTtl(Duration.ofSeconds(RedisCacheConfig.BRANDSTORE_BEST_REVIEWS_TTL_SEC)),
                RedisCacheConfig.COMMON_FIRST_REVIEW_SEQ_CACHE_KEY
                        to defaultConfiguration.entryTtl(Duration.ofDays(RedisCacheConfig.COMMON_FIRST_REVIEW_SEQ_TTL_DAY)),
                RedisCacheConfig.MESSAGE_FOLLOW_KEY
                        to defaultConfiguration.entryTtl(Duration.ofHours(RedisCacheConfig.MESSAGE_TTL_HOURS)),
                RedisCacheConfig.MESSAGE_NEW_FEED_KEY
                        to defaultConfiguration.entryTtl(Duration.ofHours(RedisCacheConfig.MESSAGE_TTL_HOURS)),
                RedisCacheConfig.MESSAGE_REPLY_KEY
                        to defaultConfiguration.entryTtl(Duration.ofHours(RedisCacheConfig.MESSAGE_TTL_HOURS)),
                RedisCacheConfig.MESSAGE_REVIEW_LIKE_KEY
                        to defaultConfiguration.entryTtl(Duration.ofHours(RedisCacheConfig.MESSAGE_TTL_HOURS)),
                RedisCacheConfig.MESSAGE_REPLY_LIKE_KEY
                        to defaultConfiguration.entryTtl(Duration.ofHours(RedisCacheConfig.MESSAGE_TTL_HOURS)),
                RedisCacheConfig.CHANNEL_HASNEW_CACHE_KEY
                        to defaultConfiguration.entryTtl(Duration.ofHours(RedisCacheConfig.CHANNEL_HASNEW_TTL_HOURS))
        )

        return RedisCacheManager.builder(redisConnectionFactory)
                .cacheDefaults(defaultConfiguration)
                .withInitialCacheConfigurations(cacheConfigurations)
                .build()
    }

    @Bean
    override fun errorHandler(): CacheErrorHandler? {
        return RedisErrorHandler()
    }
}