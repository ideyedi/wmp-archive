package com.wemakeprice.review.api.user.v3.dto

import com.fasterxml.jackson.annotation.JsonInclude
import com.fasterxml.jackson.annotation.JsonProperty
import com.wemakeprice.review.api.user.constant.UserConstant
import com.wemakeprice.review.common.constants.ReviewInformation
import com.wemakeprice.review.common.dto.Navigator
import com.wemakeprice.review.common.dto.SelectBoxItem
import com.wemakeprice.review.common.dto.badge.BadgeViewInfoForAppSns
import com.wemakeprice.review.common.enums.Review20ReportType
import io.swagger.annotations.ApiModelProperty

data class UserProfileSnsInfo(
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
        @ApiModelProperty(notes = "카테고리 후기 모아보기 (앱에서만 쓰임)", required = false)
        var categoryReviewMessage: String? = null,

        @get:JsonInclude(JsonInclude.Include.NON_NULL)
        @ApiModelProperty(notes = "닉네임 사용 (앱에서만 쓰임)", required = false)
        var useNicknameMessage: String? = null,

        @get:JsonInclude(JsonInclude.Include.NON_NULL)
        @ApiModelProperty(notes = "닉네임 사용 요구사항 (앱에서만 쓰임)", required = false)
        var RequireNicknameMessage: String? = null,

        @ApiModelProperty(notes = "배지 마우스 오버 중 보일 메세지들", required = false)
        @get:JsonInclude(JsonInclude.Include.NON_NULL)
        var badgeViewInfo: BadgeViewInfoForAppSns? = null,

        @get:JsonProperty("isMine")
        @get:JsonInclude(JsonInclude.Include.NON_NULL)
        @ApiModelProperty(notes = "본인 여부", required = false)
        var isMine: Boolean,

        @get:JsonInclude(JsonInclude.Include.NON_NULL)
        @ApiModelProperty(notes = "유저 정보", required = false)
        var user: UserSns? = null,

        @get:JsonInclude(JsonInclude.Include.NON_NULL)
        @ApiModelProperty(notes = "작성가능 후기", required = false)
        var writableReviews: WritableReviewList? = null,

        @get:JsonInclude(JsonInclude.Include.NON_NULL)
        @ApiModelProperty(notes = "작성한 후기", required = false)
        var reviews: UserReviewSnsList? = null,

        @get:JsonInclude(JsonInclude.Include.NON_NULL)
        @ApiModelProperty(notes = "모아보기 후기", required = false)
        var categoryReviewInfo: UserCategoryReviewList? = null,

        @get:JsonInclude(JsonInclude.Include.NON_NULL)
        @ApiModelProperty(notes = "신고 사유", required = false)
        var reviewReportType: List<SelectBoxItem>? = null

) {
    constructor(
            isApp: Boolean,
            isMine: Boolean,
            user: UserSns,
            reviews: UserReviewSnsList,
            categoryReviewInfo: UserCategoryReviewList?,
            writableReviewThumbnails: List<String>? = null
    ) : this(
            isMine = isMine,
            user = user,
            reviews = reviews,
            categoryReviewInfo = categoryReviewInfo
    ) {
        if (isApp) {
            emptyReview = Navigator(
                    text = UserConstant.UserProfileSnsInfo.emptyReviewTitle,
                    content = UserConstant.UserProfileSnsInfo.emptyReviewContent
            )
            emptyWritableReviewMessage = UserConstant.UserProfileSnsInfo.emptyWritableReview

            if (isMine) {
                moveTicketReviewMessage = UserConstant.UserProfileSnsInfo.moveTicketReviewMessage
            } else {
                moveHallOfFameMessage = UserConstant.UserProfileSnsInfo.moveHallOfFameMessage
            }

            reviewReportType = mutableListOf<SelectBoxItem>().apply {
                Review20ReportType.values().forEach {
                    this.add(SelectBoxItem(it.name, it.text))
                }
            }

            writableReviewMessage = UserConstant.UserProfileSnsInfo.writableReviewMessage
            writeReviewMessage = UserConstant.UserProfileSnsInfo.writeReviewMessage
            categoryReviewMessage = UserConstant.UserProfileSnsInfo.categoryReviewMessage
            useNicknameMessage = UserConstant.UserProfileSnsInfo.useNicknameMessage
            RequireNicknameMessage = UserConstant.UserProfileSnsInfo.requireNicknameMessage
            badgeViewInfo = BadgeViewInfoForAppSns()
        } else {
            registerReviewGuideMessage = ReviewInformation.REGISTER_GUIDE_MESSAGE
            blindReasonMessage = ReviewInformation.REGISTER_GUIDE_MESSAGE_DETAIL_SNS
        }

        if (writableReviewThumbnails != null) {
            if (writableReviewThumbnails.size > UserConstant.defaultWebWritableSnsLimit) {
                this.writableReviews = WritableReviewList(
                        isWritableReviewOver3 = true,
                        writableReviewThumbnails = writableReviewThumbnails.slice(0..2)
                )
            } else {
                this.writableReviews = WritableReviewList(
                        isWritableReviewOver3 = false,
                        writableReviewThumbnails = writableReviewThumbnails
                )
            }
        }
    }
}