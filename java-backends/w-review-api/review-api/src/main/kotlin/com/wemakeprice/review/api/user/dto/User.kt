package com.wemakeprice.review.api.user.dto

import com.fasterxml.jackson.annotation.JsonInclude
import com.fasterxml.jackson.annotation.JsonProperty
import com.wemakeprice.review.api.user.constant.UserConstant
import com.wemakeprice.review.common.dto.badge.Badge
import com.wemakeprice.review.common.dto.badge.SortedBadge
import com.wemakeprice.review.common.dto.badge.UserRankingBadge
import com.wemakeprice.review.dao.wmp_review.entity.TbUser
import com.wemakeprice.review.dao.wmp_review.entity.TbUserRankingDaily
import com.wemakeprice.review.dao.wmp_review.entity.TbViewBasicMemberInfo
import com.wemakeprice.review.enums.YnFlag
import com.wemakeprice.review.lib.BadgeUtil
import io.swagger.annotations.ApiModelProperty
import java.text.DecimalFormat

data class User(
        @get:JsonInclude(JsonInclude.Include.NON_NULL)
        @ApiModelProperty(notes = "내랭킹 (앱에서만 쓰임)", required = true)
        var myRankingMessage: String? = null,

        @get:JsonInclude(JsonInclude.Include.NON_NULL)
        @ApiModelProperty(notes = "도움수 (앱에서만 쓰임)", required = true)
        var helpfulMessage: String? = null,

        @get:JsonInclude(JsonInclude.Include.NON_NULL)
        @ApiModelProperty(notes = "프로필 설정 (앱에서만 쓰임)", required = true)
        var editProfileMessage: String? = null,

        @JsonProperty(required = true)
        @ApiModelProperty(notes = "유저 이미지 uri", required = true)
        var profileImageUri: String = "",

        @get:JsonProperty("isRealName", required = true)
        @ApiModelProperty(notes = "실명 사용 여부", required = true)
        var isRealName: Boolean = false,

        @JsonProperty(required = true)
        @ApiModelProperty(notes = "유저명(마스킹ID | 실명)", required = true)
        var userName: String = "",

        @JsonProperty(required = true)
        @ApiModelProperty(notes = "닉네임", required = true)
        var nickname: String = "",

        @JsonProperty(required = true)
        @ApiModelProperty(notes = "유저 등수", required = true)
        var userRanking: String = "1,000+",

        @JsonProperty(required = true)
        @get:JsonInclude(JsonInclude.Include.NON_NULL)
        @ApiModelProperty(notes = "유저 등수 변동폭", required = true)
        var userRankingVariance: Long? = null,

        @JsonProperty(required = true)
        @ApiModelProperty(notes = "도움된 회수", required = true)
        var helpfulCount: Long = -1,

        @JsonProperty(required = true)
        @ApiModelProperty(notes = "유저가 가진 배지들(상위랭커, 실명노출 등)", required = true)
        var badge: Badge = Badge()
) {
    constructor(isApp: Boolean,
                isMine: Boolean,
                tbUser: TbUser,
                tbViewBasicMemberInfo: TbViewBasicMemberInfo,
                currentRanking: TbUserRankingDaily?,
                prevRanking: TbUserRankingDaily?
    ) : this() {
        currentRanking?.also {
            userRanking = DecimalFormat("###,###").format(it.ranking)
            userRankingVariance = (prevRanking?.ranking ?: 1000) - it.ranking
        }

        tbUser.also {
            profileImageUri = it.profileImageUri
            userName = tbUser.nickname
            nickname = if (YnFlag.isY(tbUser.useNicknameYn)) {
                tbUser.nickname
            } else {
                ""
            }
            helpfulCount = it.helpfulCount
        }

        if (isApp) {
            myRankingMessage = if (isMine) {
                UserConstant.User.myRankingMessage
            } else {
                UserConstant.User.rankingMessage
            }
            helpfulMessage = UserConstant.User.helpfulMessage
            editProfileMessage = UserConstant.User.setProfileMessage

            mutableListOf<SortedBadge>().apply {
                currentRanking?.also {
                    add(UserRankingBadge(it.ranking))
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