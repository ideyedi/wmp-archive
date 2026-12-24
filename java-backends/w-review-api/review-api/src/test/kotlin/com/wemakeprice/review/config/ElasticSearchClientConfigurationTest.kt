package com.wemakeprice.review.config

import co.elastic.clients.elasticsearch.ElasticsearchClient
import co.elastic.clients.transport.ElasticsearchTransport
import org.assertj.core.api.Assertions.assertThat
import org.elasticsearch.client.RestClient
import org.junit.Test
import org.junit.runner.RunWith
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.context.ApplicationContext
import org.springframework.test.context.junit4.SpringRunner

@RunWith(SpringRunner::class)
@SpringBootTest
class ElasticSearchClientConfigurationTest {

    @Autowired
    private lateinit var ctxt: ApplicationContext

    @Test
    fun isBeanLoaded() {
        assertThat(ctxt.getBean(RestClient::class.java)).isNotNull
        assertThat(ctxt.getBean(ElasticsearchTransport::class.java)).isNotNull
        assertThat(ctxt.getBean(ElasticsearchClient::class.java)).isNotNull
    }


}