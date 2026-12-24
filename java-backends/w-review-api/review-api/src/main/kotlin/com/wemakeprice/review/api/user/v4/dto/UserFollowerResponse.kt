package com.wemakeprice.review.api.user.v4.dto

import com.fasterxml.jackson.annotation.JsonInclude
import com.fasterxml.jackson.annotation.JsonProperty
import io.swagger.annotations.ApiModelProperty

data class UserFollowerResponse(
        @get:JsonInclude(JsonInclude.Include.NON_NULL)
        @ApiModelProperty(notes = "유저팔로워 리스트", required = false)
        var followerList: List<FollowUserInfo>? = null,

        @get:JsonInclude(JsonInclude.Include.NON_NULL)
        @ApiModelProperty(notes = "마지막 페이지 여부", required = false)
        @get:JsonProperty("isFollowerLastPage")
        var isFollowerLastPage: Boolean = false,

        @get:JsonProperty("isMine")
        @get:JsonInclude(JsonInclude.Include.NON_NULL)
        @ApiModelProperty(notes = "본인 여부", required = false)
        var isMine: Boolean
)
