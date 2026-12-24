package com.wemakeprice.review.config

import com.fasterxml.jackson.databind.DeserializationFeature
import com.fasterxml.jackson.databind.ObjectMapper
import com.wemakeprice.review.common.dto.WkmsCommonInfo
import com.wemakeprice.review.common.dto.WkmsInfo
import org.slf4j.LoggerFactory
import org.springframework.beans.factory.annotation.Value
import org.springframework.boot.web.client.RestTemplateBuilder
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.core.ParameterizedTypeReference
import org.springframework.http.HttpEntity
import org.springframework.http.HttpHeaders
import org.springframework.http.HttpMethod
import org.springframework.http.MediaType
import org.springframework.web.util.UriComponentsBuilder

@Configuration
class WkmsConfig(
        @Value("\${wkms.url}") private val wkmsUrl: String,
        @Value("\${wkms.review.key}") private val wkmsReviewKey: String,
        @Value("\${wkms.review.token}") private val wkmsReviewToken: String,
        @Value("\${wkms.common.key}") private val wkmsCommonKey: String,
        @Value("\${wkms.common.token}") private val wkmsCommonToken: String
) {

    companion object {
        const val CONNECTION_TIMEOUT = 10000
        const val READ_TIMEOUT = 30000
    }

    private val logger = LoggerFactory.getLogger(WkmsConfig::class.java)

    @Bean
    fun wkmsInfo(): WkmsInfo? {
        return getWkmsInfo(WkmsInfo::class.java, wkmsUrl, wkmsReviewKey, wkmsReviewToken, "/api")
    }

    @Bean
    fun wkmsCommonInfo(): WkmsCommonInfo? {
        return getWkmsInfo(WkmsCommonInfo::class.java, wkmsUrl, wkmsCommonKey, wkmsCommonToken, "/api/v2")
    }

    fun <T> getWkmsInfo(className: Class<T>?, wkmsUrl: String, wkmsKey: String, wkmsToken: String, path: String): T? {
        logger.info("WKMS URL:{}", wkmsUrl)
        logger.info("WKMS KEY:{}", wkmsKey)
        logger.info("WKMS TOKEN:{}", wkmsToken)

        val restTemplate = RestTemplateBuilder()
                .setConnectTimeout(CONNECTION_TIMEOUT)
                .setReadTimeout(READ_TIMEOUT)
                .build()

        val headers = HttpHeaders().apply {
            contentType = MediaType.APPLICATION_JSON
            set("Authorization", "Token $wkmsToken")
        }

        val httpEntity = HttpEntity<Map<String, String>>(headers)
        val uri = UriComponentsBuilder.fromUriString(wkmsUrl)
                .path(path)
                .queryParam("key", wkmsKey)
                .build(false)
                .toUri()

        val result =
                restTemplate.exchange(uri, HttpMethod.GET, httpEntity, object : ParameterizedTypeReference<String>() {})

        try {
            val objectMapper = ObjectMapper().configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false)

            return objectMapper.readTree(result.body)["data"][0]["value"]?.let {
                objectMapper.treeToValue(it, className)
            }.also {
                logger.info("WkmsInfo: $it")
            }
        } catch (e: Exception) {
            if (result.body != null) logger.error("WKMS ERROR : {}", result.body)
            throw RuntimeException(e)
        }
    }
}