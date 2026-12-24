package com.wemakeprice.review.api.user.v4.dto

import com.fasterxml.jackson.annotation.JsonInclude
import com.fasterxml.jackson.annotation.JsonProperty
import com.wemakeprice.review.api.config.constants.Constants
import com.wemakeprice.review.api.user.constant.UserConstant
import io.swagger.annotations.ApiModelProperty

data class UserFollowListInfo(
        @get:JsonInclude(JsonInclude.Include.NON_NULL)
        @ApiModelProperty(notes = "팔로잉 메세지 (앱에서만 쓰임)", required = false)
        var followingMessage: String? = null,

        @get:JsonInclude(JsonInclude.Include.NON_NULL)
        @ApiModelProperty(notes = "팔로워 메세지 (앱에서만 쓰임)", required = false)
        var followerMessage: String? = null,

        @get:JsonInclude(JsonInclude.Include.NON_NULL)
        @ApiModelProperty(notes = "팔로우 메세지 (앱에서만 쓰임)", required = false)
        var followMessage: String? = null,

        @get:JsonInclude(JsonInclude.Include.NON_NULL)
        @ApiModelProperty(notes = "팔로워 없음 (앱에서만 쓰임)", required = false)
        var noFollowerMessage: String? = null,

        @get:JsonInclude(JsonInclude.Include.NON_NULL)
        @ApiModelProperty(notes = "팔로잉 없음 (앱에서만 쓰임)", required = false)
        var noFollowingMessage: String? = null,

        @get:JsonInclude(JsonInclude.Include.NON_NULL)
        @ApiModelProperty(notes = "팔로우 설명 (앱에서만 쓰임)", required = false)
        var explanationFollowMessage: String? = null,

        @get:JsonProperty("isMine")
        @get:JsonInclude(JsonInclude.Include.NON_NULL)
        @ApiModelProperty(notes = "본인 여부", required = false)
        var isMine: Boolean,

        @get:JsonInclude(JsonInclude.Include.NON_NULL)
        @ApiModelProperty(notes = "유저 정보", required = false)
        var user: UserV4? = null,

        @get:JsonInclude(JsonInclude.Include.NON_NULL)
        @ApiModelProperty(notes = "팔로잉 수", required = false)
        var followingCount: Long = 0,

        @get:JsonInclude(JsonInclude.Include.NON_NULL)
        @ApiModelProperty(notes = "팔로워 수", required = false)
        var followerCount: Long = 0,

        @get:JsonInclude(JsonInclude.Include.NON_NULL)
        @ApiModelProperty(notes = "팔로잉 리스트", required = false)
        var followingList: List<FollowUserInfo>? = null,

        @get:JsonInclude(JsonInclude.Include.NON_NULL)
        @ApiModelProperty(notes = "팔로워 리스트", required = false)
        var followerList: List<FollowUserInfo>? = null,

        @get:JsonInclude(JsonInclude.Include.NON_NULL)
        @ApiModelProperty(notes = "마지막 페이지 여부", required = false)
        @get:JsonProperty("isFollowerLastPage")
        var isFollowerLastPage: Boolean = false
) {
    constructor(
            isApp: Boolean,
            isMine: Boolean,
            user: UserV4,
            followingCount: Long,
            followerCount: Long,
            followerList: List<FollowUserInfo>?,
            followingList: List<FollowUserInfo>?
    ) : this(
            isMine = isMine,
            user = user,
            followingCount = followingCount,
            followerCount = followerCount,
            followingList = followingList,
            followerList = followerList,
            isFollowerLastPage = when {
                followerCount <= Constants.FOLLOWER_LIMIT.toInt() -> true
                else                                              -> false

            }
    ) {
        if (isApp) {
            followingMessage = UserConstant.UserProfileInfo40.followingMessage
            followerMessage = UserConstant.UserProfileInfo40.followerMessage
            followMessage = UserConstant.UserProfileInfo40.followMessage
            noFollowerMessage = UserConstant.UserProfileInfo40.noFollowerMessage
            noFollowingMessage = UserConstant.UserProfileInfo40.noFollowingMessage
            explanationFollowMessage = UserConstant.UserProfileInfo40.explanationFollowMessage
        }
    }
}