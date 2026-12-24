package com.wemakeprice.review.common.dto

import com.fasterxml.jackson.annotation.JsonProperty
import java.io.Serializable

data class MessageResponse(
        @JsonProperty(required = true)
        val status: Int = 0,
        @JsonProperty(required = true)
        val error: Error = Error(0, ""),
        @JsonProperty(required = true)
        val result: Result = Result("")
) : Serializable {
    fun toMessage() = "[code:${error.code}] ${error.message}, receiveKey=${result.receiveKey}"
}

data class Error(
        @JsonProperty(required = true)
        val code: Int,
        @JsonProperty(required = true)
        val message: String
)

data class Result(
        @JsonProperty(required = true)
        val receiveKey: String
)
