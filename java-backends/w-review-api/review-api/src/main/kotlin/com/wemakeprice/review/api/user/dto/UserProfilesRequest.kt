package com.wemakeprice.review.api.user.dto

import com.fasterxml.jackson.annotation.JsonProperty
import io.swagger.annotations.ApiModelProperty

data class UserProfilesRequest(
        @JsonProperty(required = true)
        @ApiModelProperty(notes = "midList", required = true)
        var midList: List<Long> = listOf()
)