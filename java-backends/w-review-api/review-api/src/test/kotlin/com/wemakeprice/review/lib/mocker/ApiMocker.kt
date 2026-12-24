package com.wemakeprice.review.lib.mocker

import com.fasterxml.jackson.databind.ObjectMapper
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.stereotype.Component
import org.springframework.test.web.client.MockRestServiceServer
import org.springframework.test.web.client.ResponseActions
import org.springframework.test.web.client.match.MockRestRequestMatchers
import org.springframework.web.client.RestTemplate

@Component
class ApiMocker {
    @Autowired
    private lateinit var restTemplate: RestTemplate
    val mapper = ObjectMapper()

    val mockServer: MockRestServiceServer by lazy {
        MockRestServiceServer.createServer(restTemplate)
    }

    fun verify() {
        mockServer.verify()
    }

    fun reset() {
        mockServer.reset()
    }

    fun setJsonParameter(request: Map<String, Any>, parameterName: String, responseActions: ResponseActions) {
        request[parameterName]?.also {
            responseActions.andExpect(MockRestRequestMatchers.jsonPath("$.${parameterName}").value(it))
        }
    }
}