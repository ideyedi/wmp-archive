package com.wemakeprice.review.api.admin.topic.v4.feed.dto

import com.fasterxml.jackson.annotation.JsonInclude
import com.fasterxml.jackson.annotation.JsonProperty
import io.swagger.annotations.Api
import io.swagger.annotations.ApiModelProperty

@Api("토픽 피드 조회 파라미터")
@JsonInclude(JsonInclude.Include.NON_DEFAULT)
data class ReviewTopicFeedParam(
        @JsonProperty(required = true)
        @ApiModelProperty(notes = "검색조건", required = false)
        var searchType: TopicFeedSearchEnumType? = null,

        @JsonProperty(required = true)
        @ApiModelProperty(notes = "검색내용", required = false)
        var searchContent: String? = null,

        @JsonProperty(required = true)
        @ApiModelProperty(notes = "전시 시작일(yyyy-MM-dd)", required = true)
        var dispStartDt: String,

        @JsonProperty(required = true)
        @ApiModelProperty(notes = "전시 종료일(yyyy-MM-dd)", required = true)
        var dispEndDt: String,

        @JsonProperty(required = true)
        @ApiModelProperty(notes = "사용여부", required = false)
        var useYn: String? = null
)