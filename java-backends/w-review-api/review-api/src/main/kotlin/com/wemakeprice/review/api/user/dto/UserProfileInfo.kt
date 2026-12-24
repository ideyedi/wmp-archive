package com.wemakeprice.review.api.user.dto

import com.fasterxml.jackson.annotation.JsonInclude
import com.fasterxml.jackson.annotation.JsonProperty
import com.wemakeprice.review.api.user.constant.UserConstant
import com.wemakeprice.review.common.constants.ReviewInformation
import com.wemakeprice.review.common.dto.Navigator
import com.wemakeprice.review.common.dto.badge.BadgeViewInfoForApp
import io.swagger.annotations.ApiModelProperty

data class UserProfileInfo(
        @get:JsonInclude(JsonInclude.Include.NON_NULL)
        @ApiModelProperty(notes = "후기 등록 안내 문구 (웹에서만 쓰임)", required = false)
        var registerReviewGuideMessage: String? = null,

        @get:JsonInclude(JsonInclude.Include.NON_NULL)
        @ApiModelProperty(notes = "후기 등록 안내 문구 (웹에서만 쓰임)", required = false)
        var blindReasonMessage: List<String>? = null,

        @get:JsonInclude(JsonInclude.Include.NON_NULL)
        @ApiModelProperty(notes = "작성한 후기가 0개일 때 메세지 (앱에서만 쓰임)", required = false)
        var emptyReview: Navigator? = null,

        @get:JsonInclude(JsonInclude.Include.NON_NULL)
        @ApiModelProperty(notes = "작성 가능한 후기가 0개일 때 메세지 (앱에서만 쓰임)", required = false)
        var emptyWritableReviewMessage: String? = null,

        @get:JsonInclude(JsonInclude.Include.NON_NULL)
        @ApiModelProperty(notes = "명예의 전당 바로가기 메세지 (앱에서만 쓰임)", required = false)
        var moveHallOfFameMessage: String? = null,

        @get:JsonInclude(JsonInclude.Include.NON_NULL)
        @ApiModelProperty(notes = "공연티켓 후기 바로가기 (앱에서만 쓰임)", required = false)
        var moveTicketReviewMessage: String? = null,

        @get:JsonInclude(JsonInclude.Include.NON_NULL)
        @ApiModelProperty(notes = "작성 가능 후기 (앱에서만 쓰임)", required = false)
        var writableReviewMessage: String? = null,

        @get:JsonInclude(JsonInclude.Include.NON_NULL)
        @ApiModelProperty(notes = "작성한 후기 (앱에서만 쓰임)", required = false)
        var writeReviewMessage: String? = null,

        @get:JsonInclude(JsonInclude.Include.NON_NULL)
        @ApiModelProperty(notes = "체험단 (앱에서만 쓰임)", required = false)
        var experienceGroupMessage: String? = null,

        @get:JsonInclude(JsonInclude.Include.NON_NULL)
        @ApiModelProperty(notes = "체험단 혜택(앱에서만 쓰임)", required = false)
        var experienceGroupBenefitMessage: String? = null,

        @get:JsonInclude(JsonInclude.Include.NON_NULL)
        @ApiModelProperty(notes = "닉네임 사용 (앱에서만 쓰임)", required = false)
        var useNicknameMessage: String? = null,

        @get:JsonInclude(JsonInclude.Include.NON_NULL)
        @ApiModelProperty(notes = "닉네임 사용 요구사항 (앱에서만 쓰임)", required = false)
        var RequireNicknameMessage: String? = null,

        @get:JsonInclude(JsonInclude.Include.NON_NULL)
        @ApiModelProperty(notes = "실명 사용 (앱에서만 쓰임)", required = false)
        var useRealNameMessage: String? = null,

        @get:JsonInclude(JsonInclude.Include.NON_NULL)
        @ApiModelProperty(notes = "실명 사용 경고 문구", required = false)
        var realNameWarningMessage: String? = null,

        @ApiModelProperty(notes = "배지 마우스 오버 중 보일 메세지들", required = false)
        @get:JsonInclude(JsonInclude.Include.NON_NULL)
        var badgeViewInfo: BadgeViewInfoForApp? = null,

        @get:JsonInclude(JsonInclude.Include.NON_NULL)
        @ApiModelProperty(notes = "실명 사용 경고 문구 상세", required = false)
        var realNameWarningDetailMessage: List<String>? = null,

        @get:JsonProperty("isMine")
        @get:JsonInclude(JsonInclude.Include.NON_NULL)
        @ApiModelProperty(notes = "본인 여부", required = false)
        var isMine: Boolean,

        @get:JsonInclude(JsonInclude.Include.NON_NULL)
        @ApiModelProperty(notes = "체험단 초대 유저가 아닌 경우 메시지", required = false)
        var notInvitationUserExperienceGroupMessage: String? = null,

        @get:JsonInclude(JsonInclude.Include.NON_NULL)
        @ApiModelProperty(notes = "유저 정보", required = false)
        var user: User? = null,

        @get:JsonInclude(JsonInclude.Include.NON_NULL)
        @ApiModelProperty(notes = "작성한 후기", required = false)
        var reviews: UserReviewList? = null,

        @get:JsonInclude(JsonInclude.Include.NON_NULL)
        @ApiModelProperty(notes = "작성가능 후기", required = false)
        var writableReviews: UserWritableProductList? = null,

        @get:JsonInclude(JsonInclude.Include.NON_NULL)
        @ApiModelProperty(notes = "체험단", required = false)
        var experienceGroupPhase: Nothing? = null
) {
    constructor(isApp: Boolean,
                isMine: Boolean,
                realName: String,
                user: User,
                reviews: UserReviewList,
                writableReviews: UserWritableProductList? = null
    ) : this(isMine = isMine,
             user = user,
             reviews = reviews,
             writableReviews = writableReviews) {
        if (isApp) {
            emptyReview = Navigator(
                    text = UserConstant.UserProfileInfo.emptyReviewTitle,
                    content = UserConstant.UserProfileInfo.emptyReviewContent
            )
            emptyWritableReviewMessage = UserConstant.UserProfileInfo.emptyWritableReview

            if (isMine) {
                moveTicketReviewMessage = UserConstant.UserProfileInfo.moveTicketReviewMessage
            } else {
                moveHallOfFameMessage = UserConstant.UserProfileInfo.moveHallOfFameMessage
            }

            realNameWarningMessage = UserConstant.UserProfileInfo.realNameWarningMessageForApp(realName)

            notInvitationUserExperienceGroupMessage =
                    UserConstant.UserProfileInfo.notInvitationUserExperienceGroupMessage
            
            experienceGroupBenefitMessage = UserConstant.UserProfileInfo.experienceGroupBenefitMessage

            writableReviewMessage = UserConstant.UserProfileInfo.writableReviewMessage
            writeReviewMessage = UserConstant.UserProfileInfo.writeReviewMessage
            useNicknameMessage = UserConstant.UserProfileInfo.useNicknameMessage
            RequireNicknameMessage = UserConstant.UserProfileInfo.requireNicknameMessage
            useRealNameMessage = UserConstant.UserProfileInfo.useRealNameMessage
            badgeViewInfo = BadgeViewInfoForApp()
        } else {
            realNameWarningMessage = UserConstant.UserProfileInfo.realNameWarningMessageForWeb(realName)

            registerReviewGuideMessage = ReviewInformation.REGISTER_GUIDE_MESSAGE
            blindReasonMessage = ReviewInformation.REGISTER_GUIDE_MESSAGE_DETAIL
        }
    }
}