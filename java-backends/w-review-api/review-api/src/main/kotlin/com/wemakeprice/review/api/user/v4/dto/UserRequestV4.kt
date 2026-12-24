package com.wemakeprice.review.api.user.v4.dto

import com.fasterxml.jackson.annotation.JsonProperty
import io.swagger.annotations.ApiModelProperty

data class UserRequestV4(
        @ApiModelProperty(notes = "이미지파일 uri", required = false)
        var profileImageUri: String? = null,

        @ApiModelProperty(notes = "닉네임", required = false)
        @get:JsonProperty("nickname")
        var nickname: String? = null,

        @ApiModelProperty(notes = "설명", required = false)
        @get:JsonProperty("introduction")
        var introduction: String? = null,

        @ApiModelProperty(notes = "마케팅 채널 리스트", required = false)
        @get:JsonProperty("userMarketingChannelRequestList")
        var userMarketingChannelRequestList: List<UserMarketingChannelRequest>? = null,

        @ApiModelProperty(notes = "추천 스토어 리스트", required = false)
        @get:JsonProperty("userRecommendStoreRequestList")
        var userRecommendStoreRequestList: List<UserRecommendStoreRequest>? = null
)