package com.wemakeprice.review.api.topic.v4.dto

import io.swagger.annotations.ApiModelProperty

data class TopicVodFeedList<T>(
        @ApiModelProperty(notes = "토픽 개수", required = true)
        val topicFeedsCount: Long = 0,

        @ApiModelProperty(notes = "토픽 리스트", required = true)
        val topicFeeds: List<T> = listOf()
)