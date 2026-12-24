package com.wemakeprice.review.api.admin.follow.v4.dto

import com.fasterxml.jackson.annotation.JsonInclude
import com.fasterxml.jackson.annotation.JsonProperty
import io.swagger.annotations.Api
import io.swagger.annotations.ApiModelProperty

@Api("팔로우 추천 저장/수정 파라미터")
@JsonInclude(JsonInclude.Include.NON_DEFAULT)
data class ReviewFollowRecommendModifyParam(
        @JsonProperty(required = true)
        @ApiModelProperty(notes = "팔로우 mId)", required = true)
        var followMId: Long,
        
        @JsonProperty(required = true)
        @ApiModelProperty(notes = "전시 시작일(yyyy-MM-dd HH:mm)", required = true)
        var dispStartDt: String,

        @JsonProperty(required = true)
        @ApiModelProperty(notes = "전시 종료일(yyyy-MM-dd HH:mm)", required = true)
        var dispEndDt: String,

        @JsonProperty(required = true)
        @ApiModelProperty(notes = "전시순서", required = true)
        var priority: Long,

        @JsonProperty(required = true)
        @ApiModelProperty(notes = "사용여부", required = true)
        var useYn: String
) 

