package com.wemakeprice.review.api.topic.v4.dto

import com.fasterxml.jackson.annotation.JsonInclude
import com.fasterxml.jackson.annotation.JsonProperty
import com.wemakeprice.review.common.constants.TopicConstant
import com.wemakeprice.review.common.dto.Navigator
import io.swagger.annotations.ApiModelProperty

data class TopicFeedList(
        @JsonProperty(required = true)
        @ApiModelProperty(notes = "사진 리뷰만 여부", required = true)
        @get:JsonProperty("isPhotoReviewOnly")
        var isPhotoReviewOnly: Boolean,

        @get:JsonInclude(JsonInclude.Include.NON_NULL)
        @ApiModelProperty(notes = "작성한 후기가 0개일 때 메세지 (앱에서만 쓰임)", required = false)
        var emptyReview: Navigator? = null,

        @JsonProperty(required = true)
        @ApiModelProperty(notes = "토픽 피드", required = true)
        var topicFeeds: List<TopicFeedResponse>
) {
    constructor(
            isApp: Boolean,
            isPhotoReviewOnly: Boolean,
            topicFeeds: List<TopicFeedResponse>
    ) : this(
            isPhotoReviewOnly = isPhotoReviewOnly,
            topicFeeds = topicFeeds
    ) {
        if (isApp) {
            emptyReview = when (isPhotoReviewOnly) {
                true -> Navigator(text = TopicConstant.TopicFeedList.emptyPhotoFeedMessage,
                                  content = TopicConstant.TopicFeedList.emptyPhotoFeedContent)
                else -> Navigator(text = TopicConstant.TopicFeedList.emptyFeedMessage,
                                  content = TopicConstant.TopicFeedList.emptyReviewContent)
            }
        }
    }
}