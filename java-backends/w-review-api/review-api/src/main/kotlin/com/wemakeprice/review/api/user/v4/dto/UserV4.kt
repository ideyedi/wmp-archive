package com.wemakeprice.review.api.user.v4.dto

import com.fasterxml.jackson.annotation.JsonInclude
import com.fasterxml.jackson.annotation.JsonProperty
import com.wemakeprice.review.api.user.constant.UserConstant
import com.wemakeprice.review.common.dto.badge.BadgeSns
import com.wemakeprice.review.common.dto.badge.SortedBadge
import com.wemakeprice.review.common.dto.badge.UserRankingBadgeSns
import com.wemakeprice.review.common.dto.linkSpec.LinkTypeUrl
import com.wemakeprice.review.dao.wmp_review.entity.TbUser
import com.wemakeprice.review.dao.wmp_review.entity.TbUserRankingDaily
import com.wemakeprice.review.enums.YnFlag
import com.wemakeprice.review.lib.BadgeUtil
import com.wemakeprice.review.lib.ReviewCryptoUtil
import io.swagger.annotations.ApiModelProperty
import java.text.DecimalFormat

data class UserV4(
        @get:JsonInclude(JsonInclude.Include.NON_NULL)
        @ApiModelProperty(notes = "내랭킹 (앱에서만 쓰임)", required = true)
        var myRankingMessage: String? = null,

        @get:JsonInclude(JsonInclude.Include.NON_NULL)
        @ApiModelProperty(notes = "후기 개수 (앱에서만 쓰임)", required = true)
        var reviewMessage: String? = null,

        @get:JsonInclude(JsonInclude.Include.NON_NULL)
        @ApiModelProperty(notes = "도움수 (앱에서만 쓰임)", required = true)
        var helpfulMessage: String? = null,

        @get:JsonInclude(JsonInclude.Include.NON_NULL)
        @ApiModelProperty(notes = "프로필 설정 (앱에서만 쓰임)", required = true)
        var editProfileMessage: String? = null,

        @JsonProperty(required = true)
        @ApiModelProperty(notes = "유저 이미지 uri", required = true)
        var profileImageUri: String = "",

        @JsonProperty(required = true)
        @ApiModelProperty(notes = "유저명(마스킹ID)", required = true)
        var userName: String = "",

        @JsonProperty(required = true)
        @ApiModelProperty(notes = "유저 등수", required = true)
        var userRanking: String = "1,000+",

        @JsonProperty(required = true)
        @ApiModelProperty(notes = "도움된 회수", required = true)
        var helpfulCount: Long = -1,

        @JsonProperty(required = true)
        @ApiModelProperty(notes = "유저가 가진 배지들(상위랭커 등)", required = true)
        var badge: BadgeSns = BadgeSns(),

        @JsonProperty(required = true)
        @ApiModelProperty(notes = "프로필 공개 여부", required = true)
        var isProfileAccessible: Boolean = true,

        @ApiModelProperty(notes = "차단 여부", required = true)
        @get:ApiModelProperty(notes = "차단 여부", required = true)
        @get:JsonProperty("isBanned")
        var isBanned: Boolean = false,

        @ApiModelProperty(notes = "프로필 공유 링크 정보", required = true)
        var linkShareProfile: LinkTypeUrl? = null,

        @JsonProperty(required = true)
        @get:ApiModelProperty(notes = "mId", required = true)
        @get:JsonProperty("mId")
        var mId: String = "",

        @JsonProperty(required = true)
        @ApiModelProperty(notes = "설명", required = true)
        var introduction: String? = null,

        @ApiModelProperty(notes = "유저 신고 여부", required = true)
        @get:ApiModelProperty(notes = "유저 신고 여부", required = true)
        @get:JsonProperty("isUserReported")
        var isUserReported: Boolean = false
) {
    constructor(isApp: Boolean,
                isMine: Boolean,
                isBanned: Boolean,
                tbUser: TbUser,
                currentRanking: TbUserRankingDaily?,
                linkShareProfile: LinkTypeUrl?,
                isUserReported: Boolean
    ) : this(isBanned = isBanned,
             linkShareProfile = linkShareProfile,
             isUserReported = isUserReported) {
        currentRanking?.also {
            userRanking = DecimalFormat("###,###").format(it.ranking)
        }
        tbUser.also {
            profileImageUri = it.profileImageUri
            userName = tbUser.nickname
            helpfulCount = it.helpfulCount
            isProfileAccessible = YnFlag.isY(it.profileAccessibleYn)
            mId = ReviewCryptoUtil.encrypt(it.mId)
            introduction = it.introduction
        }

        if (isApp) {
            myRankingMessage = if (isMine) {
                UserConstant.UserSns.myRankingMessage
            } else {
                UserConstant.UserSns.rankingMessage
            }
            reviewMessage = UserConstant.UserSns.reviewMessage
            helpfulMessage = UserConstant.UserSns.helpfulMessage
            editProfileMessage = UserConstant.UserSns.setProfileMessage

            mutableListOf<SortedBadge>().apply {
                currentRanking?.also {
                    add(UserRankingBadgeSns(it.ranking))
                }
            }.also {
                if (it.isNotEmpty()) {
                    badge.sortedBadge = it
                }
            }
        } else {
            currentRanking?.also {
                badge.userRanking = BadgeUtil.getUserRankingForWeb(it.ranking)
            }
        }
    }
}