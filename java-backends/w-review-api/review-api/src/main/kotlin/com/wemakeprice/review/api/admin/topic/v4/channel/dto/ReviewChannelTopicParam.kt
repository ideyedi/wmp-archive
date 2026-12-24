package com.wemakeprice.review.api.admin.topic.v4.channel.dto

import com.fasterxml.jackson.annotation.JsonInclude
import com.fasterxml.jackson.annotation.JsonProperty
import io.swagger.annotations.Api
import io.swagger.annotations.ApiModelProperty


@Api("채널 토픽 조회 파라미터")
@JsonInclude(JsonInclude.Include.NON_DEFAULT)
data class ReviewChannelTopicParam(
        @JsonProperty(required = true)
        @ApiModelProperty(notes = "토픽명", required = false)
        var topicName: String? = null,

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