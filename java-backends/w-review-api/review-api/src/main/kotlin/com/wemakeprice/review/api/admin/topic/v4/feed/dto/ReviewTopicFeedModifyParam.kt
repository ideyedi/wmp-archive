package com.wemakeprice.review.api.admin.topic.v4.feed.dto

import com.fasterxml.jackson.annotation.JsonInclude
import com.fasterxml.jackson.annotation.JsonProperty
import io.swagger.annotations.Api
import io.swagger.annotations.ApiModelProperty
import lombok.Data
import java.math.BigInteger

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
@Api(description = "토픽피드 저장/수정 공통 파라미터")
data class ReviewTopicFeedModifyParam(
        @JsonProperty(required = true)
        @ApiModelProperty(notes = "리뷰 SEQ", required = true)
        var reviewSeq: BigInteger,

        @JsonProperty(required = true)
        @ApiModelProperty(notes = "전시 시작일(yyyy-MM-dd HH:mm)", required = true)
        var dispStartDt: String,

        @JsonProperty(required = true)
        @ApiModelProperty(notes = "전시 종료일(yyyy-MM-dd HH:mm)", required = true)
        var dispEndDt: String,

        @JsonProperty(required = true)
        @ApiModelProperty(notes = "전시순서", required = true)
        var priority: Long = 0L,

        @JsonProperty(required = true)
        @ApiModelProperty(notes = "사용여부", required = true)
        var useYn: String
)