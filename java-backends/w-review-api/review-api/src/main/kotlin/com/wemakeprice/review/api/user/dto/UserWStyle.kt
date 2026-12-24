package com.wemakeprice.review.api.user.dto

import com.fasterxml.jackson.annotation.JsonInclude
import com.fasterxml.jackson.annotation.JsonProperty
import io.swagger.annotations.ApiModelProperty

@JsonInclude(JsonInclude.Include.NON_EMPTY)
data class UserWStyle(
        @JsonProperty(required = true)
        @ApiModelProperty(notes = "작성가능 후기 개수", required = true)
        var writableCount: Long = -1L,

        @ApiModelProperty(notes = "프로필 이미지 url", required = false)
        var profileImage: String?
)