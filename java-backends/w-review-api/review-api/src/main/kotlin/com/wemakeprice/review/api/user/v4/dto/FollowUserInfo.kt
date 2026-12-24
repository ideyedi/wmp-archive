package com.wemakeprice.review.api.user.v4.dto

import com.fasterxml.jackson.annotation.JsonInclude
import com.fasterxml.jackson.annotation.JsonProperty
import com.wemakeprice.review.common.dto.badge.BadgeSns
import io.swagger.annotations.ApiModelProperty

data class FollowUserInfo(
        @ApiModelProperty(notes = "암호화 된 followerSortKey", required = true)
        @get:JsonProperty("followerSortKeyEnc")
        @get:JsonInclude(JsonInclude.Include.NON_NULL)
        var followerSortKeyEnc: String?,

        @ApiModelProperty(notes = "암호화 된 m_id", required = true)
        @get:JsonProperty("mIdEnc")
        var mIdEnc: String = "",

        @get:JsonProperty("profileImageUri")
        @ApiModelProperty(notes = "유저 이미지 uri", required = true)
        var profileImageUri: String = "",

        @get:JsonProperty("nickname")
        @ApiModelProperty(notes = "닉네임", required = true)
        var nickname: String = "",

        @get:JsonProperty("isFollowing")
        @ApiModelProperty(notes = "팔로잉 여부", required = true)
        var isFollowing: Boolean = false,

        @get:JsonProperty("isMine")
        @ApiModelProperty(notes = "본인 여부", required = true)
        var isMine: Boolean = false,

        @JsonProperty(required = true)
        @ApiModelProperty(notes = "유저가 가진 배지들(상위랭커 등)", required = true)
        var badge: BadgeSns = BadgeSns(),

        @ApiModelProperty(notes = "차단 여부", required = true)
        @get:ApiModelProperty(notes = "차단 여부", required = true)
        @get:JsonProperty("isBanned")
        var isBanned: Boolean
)