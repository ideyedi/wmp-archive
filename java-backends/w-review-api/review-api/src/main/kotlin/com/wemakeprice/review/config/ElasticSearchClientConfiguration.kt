package com.wemakeprice.review.config

import co.elastic.clients.elasticsearch.ElasticsearchClient
import co.elastic.clients.json.jackson.JacksonJsonpMapper
import co.elastic.clients.transport.ElasticsearchTransport
import co.elastic.clients.transport.rest_client.RestClientTransport
import com.wemakeprice.review.common.dto.WkmsInfo
import org.apache.http.HttpHost
import org.apache.http.auth.AuthScope
import org.apache.http.auth.UsernamePasswordCredentials
import org.apache.http.client.CredentialsProvider
import org.apache.http.impl.client.BasicCredentialsProvider
import org.apache.http.impl.nio.client.HttpAsyncClientBuilder
import org.elasticsearch.client.RestClient
import org.springframework.beans.factory.annotation.Value
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration


@Configuration
class ElasticSearchClientConfiguration(
    @Value("\${spring.elasticsearch.cluster.nodes}") private val esNodes: String,
    private val wkmsInfo: WkmsInfo
) {

    @Bean
    fun elasticsearchClient(): ElasticsearchClient {
        return ElasticsearchClient(elasticsearchTransport());
    }

    @Bean
    fun elasticsearchTransport(): ElasticsearchTransport {
        return RestClientTransport(restClient(), JacksonJsonpMapper())
    }
    
    @Bean
    fun restClient(): RestClient {
        val credentialsProvider: CredentialsProvider = BasicCredentialsProvider()
        credentialsProvider.setCredentials(
            AuthScope.ANY,
            UsernamePasswordCredentials(wkmsInfo.elasticSearch.username, wkmsInfo.elasticSearch.password)
        )

        return RestClient.builder(
            * getHttpHostArr(esNodes)
        )
            .setHttpClientConfigCallback { httpClientBuilder: HttpAsyncClientBuilder ->
                httpClientBuilder.setDefaultCredentialsProvider(
                    credentialsProvider
                )
            }.build()
    }

    private fun getHttpHostArr(nodes: String): Array<HttpHost> {
        var arrStr = nodes.split(",")
        var list = mutableListOf<HttpHost>()

        arrStr.forEach { value ->
            val splitValue = value.split(":")
            val host = splitValue[0]
            val port = splitValue[1]
            list.add(HttpHost(host, port.toInt()))
        }

        return list.toTypedArray()
    }
}