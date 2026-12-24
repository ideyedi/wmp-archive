package com.wemakeprice.review.api.admin.topic.v4.feed.dto

import com.fasterxml.jackson.annotation.JsonProperty
import com.wemakeprice.review.dao.wmp_review.entity.TbRecommendReview
import com.wemakeprice.review.lib.toLocalDateTime
import io.swagger.annotations.ApiModelProperty
import java.math.BigInteger
import java.time.format.DateTimeFormatter

data class ReviewTopicFeedDto(
        @JsonProperty(required = true)
        @ApiModelProperty(notes = "토픽피드 시퀀스", required = true)
        var recommendSeq: BigInteger? = 0.toBigInteger(),
        @JsonProperty(required = true)
        @ApiModelProperty(notes = "전시순서", required = true)
        var priority: Long = 0L,
        @JsonProperty(required = true)
        @ApiModelProperty(notes = "리뷰 시퀀스", required = true)
        var reviewSeq: BigInteger = 0.toBigInteger(),
        @JsonProperty(required = true)
        @ApiModelProperty(notes = "전시 시작일(yyyy-MM-dd HH:mm)", required = true)
        var dispStartDt: String = "",
        @JsonProperty(required = true)
        @ApiModelProperty(notes = "전시 종료일(yyyy-MM-dd HH:mm)", required = true)
        var dispEndDt: String = "",
        @JsonProperty(required = true)
        @ApiModelProperty(notes = "사용여부", required = true)
        var useYn: String = "",
        @JsonProperty(required = true)
        @ApiModelProperty(notes = "리뷰 스코어", required = true)
        var score: Long = 0L,
        @JsonProperty(required = true)
        @ApiModelProperty(notes = "mId", required = true)
        var mId: Long = 0L,
        @JsonProperty(required = true)
        @ApiModelProperty(notes = "닉네임", required = true)
        var nickname: String = "",
        @JsonProperty(required = true)
        @ApiModelProperty(notes = "토픽 SEQ", required = true)
        var topicSeq: Long? = null,
        @JsonProperty(required = true)
        @ApiModelProperty(notes = "토픽명", required = true)
        var topicName: String? = null,
        @JsonProperty(required = true)
        @ApiModelProperty(notes = "리뷰 작성일시(yyyy-MM-dd HH:mm)", required = true)
        var reviewRegDt: String = "",
        @JsonProperty(required = true)
        @ApiModelProperty(notes = "등록자 이름", required = true)
        var regEmpNm: String = "",
        @JsonProperty(required = true)
        @ApiModelProperty(notes = "수정자 이름", required = true)
        var chgEmpNm: String = "",
        @JsonProperty(required = true)
        @ApiModelProperty(notes = "등록일시", required = true)
        var regDt: String = "",
        @JsonProperty(required = true)
        @ApiModelProperty(notes = "수정일시", required = true)
        var chgDt: String = "",
        @JsonProperty(required = true)
        @ApiModelProperty(notes = "대대카테고리 코드", required = true)
        var gcateCds: String = ""
) {
    constructor(tbRecommendReview: TbRecommendReview) : this(
            recommendSeq = tbRecommendReview.recommendSeq,
            priority = tbRecommendReview.priority,
            reviewSeq = tbRecommendReview.reviewSeq,
            dispStartDt = tbRecommendReview.dispStartDt.toLocalDateTime()
                    .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")).toString(),
            dispEndDt = tbRecommendReview.dispEndDt.toLocalDateTime()
                    .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"))
                    .toString(),
            useYn = tbRecommendReview.useYn,
            regEmpNm = tbRecommendReview.regEmpNm,
            chgEmpNm = tbRecommendReview.chgEmpNm,
            regDt = tbRecommendReview.regDt.toLocalDateTime().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"))
                    .toString(),
            chgDt = tbRecommendReview.chgDt.toLocalDateTime().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"))
                    .toString()
    )
}