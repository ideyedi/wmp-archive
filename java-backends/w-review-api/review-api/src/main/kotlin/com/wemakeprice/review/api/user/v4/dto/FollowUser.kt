package com.wemakeprice.review.api.user.v4.dto

data class FollowUser(
        var followerSortKey: String? = null,
        var hiddenMId: Long = 0,
        var profileImageUri: String = "",
        var nickname: String = "",
        var userStatus: String = "",
        var isFollowing: Boolean = false,
        var profileAccessibleYn: String = "",
        var banUseYn: String? = null,
        var ranking: Long? = null
)