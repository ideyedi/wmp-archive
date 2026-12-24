package com.wemakeprice.review.api.admin.topic.v4.channel.dto

import com.fasterxml.jackson.annotation.JsonInclude
import com.fasterxml.jackson.annotation.JsonProperty
import io.swagger.annotations.Api
import io.swagger.annotations.ApiModelProperty
import lombok.Data

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
@Api(description = "채널토픽 저장/수정 공통 파라미터")
data class ReviewChannelTopicModifyParam(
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
        @ApiModelProperty(notes = "사용여부(y/n)", required = true)
        var useYn: String
)