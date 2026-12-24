package com.wemakeprice.review.api.admin.topic.v4.feed.dto

import com.fasterxml.jackson.annotation.JsonProperty
import com.wemakeprice.review.dao.wmp_review.entity.QTbRecommendUser.tbRecommendUser
import com.wemakeprice.review.dao.wmp_review.entity.TbRecommendReview
import com.wemakeprice.review.lib.toLocalDateTime
import io.swagger.annotations.ApiModelProperty
import java.math.BigInteger
import java.time.format.DateTimeFormatter

data class ReviewTopicFeedDetailDto(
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
        var chgDt: String = ""
) {
    constructor(tbRecommendReview: TbRecommendReview) : this(
            recommendSeq = tbRecommendUser.recommendSeq?.let { tbRecommendReview.reviewSeq },
            priority = tbRecommendReview.priority,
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