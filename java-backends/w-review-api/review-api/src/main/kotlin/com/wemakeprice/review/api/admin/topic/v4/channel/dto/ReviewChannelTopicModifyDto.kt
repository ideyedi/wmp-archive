package com.wemakeprice.review.api.admin.topic.v4.channel.dto

import com.fasterxml.jackson.annotation.JsonProperty
import io.swagger.annotations.ApiModelProperty

data class ReviewChannelTopicModifyDto(
        @JsonProperty(required = true)
        @ApiModelProperty(notes = "토픽명", required = true)
        var topicName: String,

        @JsonProperty(required = true)
        @ApiModelProperty(notes = "전시순서", required = true)
        var priority: Long,

        @JsonProperty(required = true)
        @ApiModelProperty(notes = "전시 시작일(yyyy-MM-dd HH:mm)", required = true)
        var dispStartDt: String,

        @JsonProperty(required = true)
        @ApiModelProperty(notes = "전시 종료일(yyyy-MM-dd HH:mm)", required = true)
        var dispEndDt: String,

        @JsonProperty(required = true)
        @ApiModelProperty(notes = "사용여부", required = true)
        var useYn: String,

        @ApiModelProperty(notes = "수정/저장한 admin 사번", required = true)
        var empNo: String = "",

        @ApiModelProperty(notes = "수정/저장한 admin 이름", required = true)
        var empNm: String = ""
)