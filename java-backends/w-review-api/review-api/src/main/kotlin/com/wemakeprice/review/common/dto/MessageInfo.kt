package com.wemakeprice.review.common.dto

import com.fasterxml.jackson.annotation.JsonProperty



data class MessageInfo(
        @JsonProperty(required = true)
        val mid: Long,
        @JsonProperty(required = true)
        val channel: String = "E",
        @JsonProperty(required = true)
        val pushMode: Int = 1,
        @JsonProperty(required = true)
        val data: MessageTemplate
)

data class MessageTemplate(
        @JsonProperty(required = true)
        val templateCode: String,
        @JsonProperty(required = true)
        val values: List<String>
)