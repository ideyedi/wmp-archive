package com.wemakeprice.review.api.admin.follow.v4.dto

import com.fasterxml.jackson.annotation.JsonProperty
import com.wemakeprice.review.dao.wmp_review.entity.TbRecommendUser
import com.wemakeprice.review.lib.toLocalDateTime
import io.swagger.annotations.ApiModelProperty
import java.math.BigInteger
import java.time.format.DateTimeFormatter

data class ReviewFollowRecommendDto(
        @JsonProperty(required = true)
        @ApiModelProperty(notes = "추천인 시퀀스", required = true)
        var recommendSeq: BigInteger = 0.toBigInteger(),
        @JsonProperty(required = true)
        @ApiModelProperty(notes = "mId", required = true)
        var mId: Long = 0L,
        @JsonProperty(required = true)
        @ApiModelProperty(notes = "전시순서", required = true)
        var priority: Long = 0L,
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
        @ApiModelProperty(notes = "닉네임", required = true)
        var nickname: String = "",
        @JsonProperty(required = true)
        @ApiModelProperty(notes = "등록피드 수", required = true)
        var feedCount: Long = 0L,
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
    constructor(tbRecommendUser: TbRecommendUser) : this(
            recommendSeq = tbRecommendUser.recommendSeq!!,
            priority = tbRecommendUser.priority,
            dispStartDt = tbRecommendUser.dispStartDt.toLocalDateTime()
                    .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")).toString(),
            dispEndDt = tbRecommendUser.dispEndDt.toLocalDateTime()
                    .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"))
                    .toString(),
            useYn = tbRecommendUser.useYn,
            regEmpNm = tbRecommendUser.regEmpNm,
            chgEmpNm = tbRecommendUser.chgEmpNm,
            nickname = tbRecommendUser.user.nickname,
            mId = tbRecommendUser.user.mId,
            regDt = tbRecommendUser.regDt.toLocalDateTime().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"))
                    .toString(),
            chgDt = tbRecommendUser.chgDt.toLocalDateTime().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"))
                    .toString()
    )
}