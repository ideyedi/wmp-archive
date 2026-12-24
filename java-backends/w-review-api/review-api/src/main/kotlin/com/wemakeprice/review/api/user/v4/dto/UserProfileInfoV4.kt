package com.wemakeprice.review.api.user.v4.dto

import com.fasterxml.jackson.annotation.JsonIgnore
import com.fasterxml.jackson.annotation.JsonInclude
import com.fasterxml.jackson.annotation.JsonProperty
import com.wemakeprice.review.api.mypage.dto.ReviewStatusOrdersInfo
import com.wemakeprice.review.api.topic.v4.dto.FilterChipResponse
import com.wemakeprice.review.api.user.constant.UserConstant
import com.wemakeprice.review.api.user.v4.UserServiceV4
import com.wemakeprice.review.common.constants.TopicConstant
import com.wemakeprice.review.common.dto.Navigator
import com.wemakeprice.review.common.dto.SelectBoxItem
import com.wemakeprice.review.common.dto.badge.BadgeViewInfoForAppSns
import com.wemakeprice.review.common.dto.linkSpec.LinkTypeUrl
import com.wemakeprice.review.common.enums.Review20ReportType
import com.wemakeprice.review.dao.wmp_review.entity.TbUserMarketingChannel
import com.wemakeprice.review.dao.wmp_review.entity.TbUserRecommendStore
import io.swagger.annotations.ApiModelProperty

data class UserProfileInfoV4(
        @get:JsonInclude(JsonInclude.Include.NON_NULL)
        @ApiModelProperty(notes = "피드 메세지 (앱에서만 쓰임)", required = false)
        var feedMessage: String? = null,

        @get:JsonInclude(JsonInclude.Include.NON_NULL)
        @ApiModelProperty(notes = "팔로잉 메세지 (앱에서만 쓰임)", required = false)
        var followingMessage: String? = null,

        @get:JsonInclude(JsonInclude.Include.NON_NULL)
        @ApiModelProperty(notes = "팔로워 메세지 (앱에서만 쓰임)", required = false)
        var followerMessage: String? = null,

        @get:JsonInclude(JsonInclude.Include.NON_NULL)
        @ApiModelProperty(notes = "피드 탭 메세지 (앱에서만 쓰임)", required = false)
        var feedTabMessage: String? = null,

        @get:JsonInclude(JsonInclude.Include.NON_NULL)
        @ApiModelProperty(notes = "스토어 탭 메세지 (앱에서만 쓰임)", required = false)
        var storeTabMessage: String? = null,

        @get:JsonInclude(JsonInclude.Include.NON_NULL)
        @ApiModelProperty(notes = "리뷰/피드 작성하기 메세지 (앱에서만 쓰임)", required = false)
        var writeFeedMessage: String? = null,

        @get:JsonInclude(JsonInclude.Include.NON_NULL)
        @ApiModelProperty(notes = "팔로우 하기 메세지 (앱에서만 쓰임)", required = false)
        var doFollowMessage: String? = null,

        @get:JsonInclude(JsonInclude.Include.NON_NULL)
        @ApiModelProperty(notes = "사진/동영상만 보기 메세지 (앱에서만 쓰임)", required = false)
        var photoReviewOnlyMessage: String? = null,

        @get:JsonInclude(JsonInclude.Include.NON_NULL)
        @ApiModelProperty(notes = "작성한 후기가 0개일 때 메세지 (앱에서만 쓰임)", required = false)
        var emptyReview: Navigator? = null,

        @get:JsonInclude(JsonInclude.Include.NON_NULL)
        @ApiModelProperty(notes = "닉네임 사용 요구사항 (앱에서만 쓰임)", required = false)
        var requireNicknameMessage: String? = null,

        @get:JsonInclude(JsonInclude.Include.NON_NULL)
        @ApiModelProperty(notes = "사진/동영상만 보기 기본값", required = false)
        var photoReviewOnlyDefaultValue: Boolean = UserServiceV4.photoReviewOnlyDefault,

        @ApiModelProperty(notes = "배지 마우스 오버 중 보일 메세지들", required = false)
        @get:JsonInclude(JsonInclude.Include.NON_NULL)
        var badgeViewInfo: BadgeViewInfoForAppSns? = null,

        @get:JsonInclude(JsonInclude.Include.NON_NULL)
        @ApiModelProperty(notes = "닉네임 (앱에서만 쓰임)", required = false)
        var nicknameMessage: String? = null,

        @get:JsonInclude(JsonInclude.Include.NON_NULL)
        @ApiModelProperty(notes = "자기소개 (앱에서만 쓰임)", required = false)
        var introductionMessage: String? = null,

        @get:JsonInclude(JsonInclude.Include.NON_NULL)
        @ApiModelProperty(notes = "웹사이트 및 소셜 링크 (앱에서만 쓰임)", required = false)
        var websiteAndSocialMessage: String? = null,

        @get:JsonInclude(JsonInclude.Include.NON_NULL)
        @ApiModelProperty(notes = "링크 추가 (앱에서만 쓰임)", required = false)
        var addLinkMessage: String? = null,

        @get:JsonInclude(JsonInclude.Include.NON_NULL)
        @ApiModelProperty(notes = "스토어 추가 (앱에서만 쓰임)", required = false)
        var addStoreMessage: String? = null,

        @get:JsonInclude(JsonInclude.Include.NON_NULL)
        @ApiModelProperty(notes = "자기소개 요구 (앱에서만 쓰임)", required = false)
        var introduceMessage: String? = null,

        @get:JsonInclude(JsonInclude.Include.NON_NULL)
        @ApiModelProperty(notes = "사용가능 닉네임 (앱에서만 쓰임)", required = false)
        var nicknamePossibleMessage: String? = null,

        @get:JsonInclude(JsonInclude.Include.NON_NULL)
        @ApiModelProperty(notes = "자기소개 글자수 제한 (앱에서만 쓰임)", required = false)
        var introductionLimitMessage: String? = null,

        @get:JsonProperty("isMine")
        @get:JsonInclude(JsonInclude.Include.NON_NULL)
        @ApiModelProperty(notes = "본인 여부", required = false)
        var isMine: Boolean,

        @get:JsonInclude(JsonInclude.Include.NON_NULL)
        @ApiModelProperty(notes = "유저 정보", required = false)
        var user: UserV4? = null,

        @get:JsonInclude(JsonInclude.Include.NON_NULL)
        @ApiModelProperty(notes = "작성한 후기", required = false)
        var reviews: UserReviewListV4? = null,

        @get:JsonInclude(JsonInclude.Include.NON_NULL)
        @ApiModelProperty(notes = "작성 가능 리뷰 상태 리스트", required = false)
        var tmpReviews: List<ReviewStatusOrdersInfo>? = null,

        @get:JsonInclude(JsonInclude.Include.NON_NULL)
        @ApiModelProperty(notes = "신고 사유", required = false)
        var reviewReportType: List<SelectBoxItem>? = null,

        @get:JsonInclude(JsonInclude.Include.NON_NULL)
        @ApiModelProperty(notes = "팔로잉 수", required = false)
        var followingCount: Long = 0,

        @get:JsonInclude(JsonInclude.Include.NON_NULL)
        @ApiModelProperty(notes = "팔로워 수", required = false)
        var followerCount: Long = 0,

        @get:JsonInclude(JsonInclude.Include.NON_NULL)
        @ApiModelProperty(notes = "스토어 리스트", required = false)
        var recommendStoreList: List<StoreInfo>? = null,

        @get:JsonIgnore
        var tbUserRecommendStoreList: List<TbUserRecommendStore>? = null,

        @get:JsonInclude(JsonInclude.Include.NON_NULL)
        @ApiModelProperty(notes = "마케팅 채널 리스트", required = false)
        var marketingChannelList: List<MarketingChannel>? = null,

        @get:JsonInclude(JsonInclude.Include.NON_NULL)
        @ApiModelProperty(notes = "필터칩 리스트", required = false)
        var topics: List<FilterChipResponse>? = null,

        @ApiModelProperty(notes = "필터칩 접두사", required = false)
        var topicPrefix: String? = TopicConstant.filterChipPrefix,

        @get:JsonInclude(JsonInclude.Include.NON_NULL)
        @ApiModelProperty(notes = "마케팅 채널 구분", required = false)
        var marketingChannelType: List<MarketingChannelTypeDetail>? = null,

        @get:JsonProperty("isFollowing")
        @get:JsonInclude(JsonInclude.Include.NON_NULL)
        @ApiModelProperty(notes = "팔로잉 여부", required = false)
        var isFollowing: Boolean? = null,

        @ApiModelProperty(notes = "유저 신고 여부", required = true)
        @get:ApiModelProperty(notes = "유저 신고 여부", required = true)
        @get:JsonProperty("isUserReported")
        var isUserReported: Boolean = false
) {
    constructor(
            isApp: Boolean,
            isMine: Boolean,
            user: UserV4,
            reviews: UserReviewListV4,
            tmpReviews: List<ReviewStatusOrdersInfo>,
            followingCount: Long,
            followerCount: Long,
            marketingChannelListPure: List<TbUserMarketingChannel>,
            filterChipList: List<FilterChipResponse>,
            isFollowing: Boolean?,
            isUserReported: Boolean
    ) : this(
            isMine = isMine,
            user = user,
            reviews = reviews,
            tmpReviews = tmpReviews,
            followingCount = followingCount,
            followerCount = followerCount,
            topics = filterChipList,
            isUserReported = isUserReported
    ) {
        if (isApp) {
            emptyReview = Navigator(
                    text = UserConstant.UserProfileInfo40.emptyFeedMessage,
                    content = UserConstant.UserProfileInfo40.emptyReviewContent
            )

            reviewReportType = mutableListOf<SelectBoxItem>().apply {
                Review20ReportType.values().forEach {
                    this.add(SelectBoxItem(it.name, it.text))
                }
            }

            marketingChannelType = mutableListOf<MarketingChannelTypeDetail>().apply {
                MarketingChannelType.values().forEach {
                    this.add(MarketingChannelTypeDetail(
                            code = it.code,
                            text = it.text,
                            imgUrl = it.imgUrl))
                }
            }

            if (null != isFollowing) {
                this.isFollowing = isFollowing
            }

            marketingChannelList = makeMarketingChannelList(marketingChannelListPure)

            feedMessage = UserConstant.UserProfileInfo40.feedMessage
            followingMessage = UserConstant.UserProfileInfo40.followingMessage
            followerMessage = UserConstant.UserProfileInfo40.followerMessage
            feedTabMessage = UserConstant.UserProfileInfo40.feedTabMessage
            storeTabMessage = UserConstant.UserProfileInfo40.storeTabMessage
            writeFeedMessage = UserConstant.UserProfileInfo40.writeFeedMessage
            doFollowMessage = UserConstant.UserProfileInfo40.doFollowMessage
            photoReviewOnlyMessage = UserConstant.UserProfileInfo40.photoReviewOnlyMessage
            requireNicknameMessage = UserConstant.UserProfileInfo40.requireNicknameMessage
            badgeViewInfo = BadgeViewInfoForAppSns()
            nicknameMessage = UserConstant.UserProfileInfo40.nicknameMessage
            introductionMessage = UserConstant.UserProfileInfo40.introductionMessage
            websiteAndSocialMessage = UserConstant.UserProfileInfo40.websiteAndSocialMessage
            addLinkMessage = UserConstant.UserProfileInfo40.addLinkMessage
            addStoreMessage = UserConstant.UserProfileInfo40.addStoreMessage
            introduceMessage = UserConstant.UserProfileInfo40.introduceMessage
            nicknamePossibleMessage = UserConstant.UserProfileInfo40.nicknamePossibleMessage
            introductionLimitMessage = UserConstant.UserProfileInfo40.introductionLimitMessage
        }
    }

    private fun makeMarketingChannelList(tbUserMarketingChannelList: List<TbUserMarketingChannel>): List<MarketingChannel>? {
        if (tbUserMarketingChannelList.isEmpty()) {
            return null
        } else {
            return mutableListOf<MarketingChannel>().apply {
                tbUserMarketingChannelList.forEach {
                    val marketingChannelType = MarketingChannelType.valueOf(it.type)
                    val fullUrl = when (marketingChannelType) {
                        MarketingChannelType.EXTERNAL  -> {
                            it.url
                        }

                        MarketingChannelType.YOUTUBE,
                        MarketingChannelType.FACEBOOK,
                        MarketingChannelType.INSTAGRAM -> {
                            "${marketingChannelType.baseUrl}/${it.url}"
                        }
                    }
                    add(MarketingChannel(
                            link = LinkTypeUrl(value = fullUrl,
                                               imgUrl = marketingChannelType.imgUrl),
                            marketingChannelType = MarketingChannelTypeDetail(
                                    code = marketingChannelType.code,
                                    text = marketingChannelType.text,
                                    imgUrl = null
                            ),
                            value = it.url))
                }
            }
        }
    }
}