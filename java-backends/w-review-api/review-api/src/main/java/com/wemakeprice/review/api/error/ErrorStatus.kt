package com.wemakeprice.review.api.error

import com.fasterxml.jackson.annotation.JsonProperty
import io.swagger.annotations.Api
import io.swagger.annotations.ApiModelProperty
import java.io.Serializable

@Api(description = "예외 발생 시에 response body 에 출력할 정보")
class ErrorStatus : Serializable {
    companion object {
        val serialVersionUID = -6418524328301732176L
    }

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "error code", required = true)
    var code: Int? = null

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "error description", required = false)
    var description: String? = null
}