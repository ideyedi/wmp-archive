package com.wemakeprice.review.api.app.v4.dto

import com.fasterxml.jackson.annotation.JsonInclude
import com.fasterxml.jackson.annotation.JsonProperty
import com.wemakeprice.review.api.topic.v4.dto.FilterChipResponse
import com.wemakeprice.review.api.topic.v4.dto.TopicFeedList
import com.wemakeprice.review.api.topic.v4.dto.TopicFeedResponse
import com.wemakeprice.review.api.topic.v4.dto.TopicVodFeedList
import com.wemakeprice.review.api.user.v4.dto.UserChannelFollow
import com.wemakeprice.review.common.constants.TopicConstant
import com.wemakeprice.review.common.dto.SelectBoxItem
import com.wemakeprice.review.common.enums.Review20ReportType
import io.swagger.annotations.ApiModelProperty

data class AppChannelMainResponse(
        @JsonProperty(required = false)
        @ApiModelProperty(notes = "유저 이미지 uri", required = true)
        @get:JsonInclude(JsonInclude.Include.NON_NULL)
        var profileImageUri: String?,

        @JsonProperty(required = true)
        @ApiModelProperty(notes = "나의 새글 존재 여부", required = true)
        var hasNewMine: Boolean = false,

        @JsonProperty(required = true)
        @ApiModelProperty(notes = "팔로잉 유저 목록", required = true)
        val followings: List<UserChannelFollow>,

        @ApiModelProperty(notes = "토픽 안내 문구", required = false)
        val topicTitle: String = "지금 가장 주목받는 중!",

        @ApiModelProperty(notes = "토픽 리스트", required = true)
        var topics: List<FilterChipResponse>,

        @ApiModelProperty(notes = "토픽 접두사", required = false)
        var topicPrefix: String? = TopicConstant.filterChipPrefix,

        @ApiModelProperty(notes = "추천 토픽/동영상 토픽 리스트", required = true)
        var topicVodFeedList: TopicVodFeedList<TopicFeedResponse>,

        @ApiModelProperty(notes = "토픽 피드 리스트", required = true)
        var topicFeedList: TopicFeedList,

        @get:JsonInclude(JsonInclude.Include.NON_NULL)
        @ApiModelProperty(notes = "신고 사유", required = false)
        var reviewReportType: List<SelectBoxItem>? = null
) {
        constructor(
                isApp: Boolean,
                hasNewMine: Boolean,
                profileImageUri: String?,
                followings: List<UserChannelFollow>,
                topics: List<FilterChipResponse>,
                topicVodFeedList: TopicVodFeedList<TopicFeedResponse>,
                topicFeedList: TopicFeedList
        ) : this(
                hasNewMine = hasNewMine,
                profileImageUri = profileImageUri,
                followings = followings,
                topics = topics,
                topicVodFeedList = topicVodFeedList,
                topicFeedList = topicFeedList
        ) {
                if (isApp) {
                        reviewReportType = mutableListOf<SelectBoxItem>().apply {
                                Review20ReportType.values().forEach {
                                        this.add(SelectBoxItem(it.name, it.text))
                                }
                        }
                }
        }
}
