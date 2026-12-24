package com.wemakeprice.review.api.user.v4.dto

import com.fasterxml.jackson.annotation.JsonIgnore
import com.fasterxml.jackson.annotation.JsonProperty
import com.wemakeprice.review.api.topic.v4.dto.TopicFeedResponse
import io.swagger.annotations.ApiModelProperty

data class UserChannelFollow(
        @get:JsonIgnore
        val mId: Long,

        @get:JsonProperty("hasNew", required = true)
        @ApiModelProperty(notes = "새글 존재 여부", required = true)
        val hasNew: Boolean = false,

        @get:JsonProperty("isRecommend", required = true)
        @ApiModelProperty(notes = "추천 여부", required = true)
        val isRecommend: Boolean = false,

        @get:JsonProperty(required = true)
        @ApiModelProperty(notes = "해당 유저의 최근 리뷰 1건", required = true)
        var feed: TopicFeedResponse? = null
)