package com.wemakeprice.review.api.admin.stat.dto

import com.wemakeprice.review.dao.wmp_review.entity.TbReviewStatWeekly
import io.swagger.annotations.ApiModelProperty
import java.math.BigDecimal

data class StatWeeklyResult(
        @ApiModelProperty(notes = "주간 집계 시작일 (월요일 날짜)", required = true)
        val aggStartDate: String,

        @ApiModelProperty(notes = "주간 집계 종료일 (일요일 날짜)", required = true)
        val aggEndDate: String,

        @ApiModelProperty(notes = "리뷰 대상 건수(배송 완료일 기준)", required = true)
        val reviewTargetCount: Long,

        @ApiModelProperty(notes = "작성된 리뷰 수", required = true)
        val totalReviewCount: Long,

        @ApiModelProperty(notes = "등록된 사진 수", required = true)
        val attachedReviewCount: Long,

        @ApiModelProperty(notes = "사진 등록된 리뷰 수", required = true)
        val totalAttachCount: Long,

        @ApiModelProperty(notes = "200글자 이상 작성된 리뷰 수", required = true)
        val char200ReviewCount: Long,

        @ApiModelProperty(notes = "200글자 이상 + 사진 1장 이상 리뷰 수", required = true)
        val char200photo1ReviewCount: Long,

        @ApiModelProperty(notes = "200글자 이상 + 사진 2장 이상 리뷰 수", required = true)
        val char200photo2ReviewCount: Long,

        @ApiModelProperty(notes = "등록 후기 평균 스코어", required = true)
        val avgScore: Float,

        @ApiModelProperty(notes = "등록 후기 평균 사진 수", required = true)
        val avgAttachCount: Float,

        @ApiModelProperty(notes = "등록 후기 평균 글자 수", required = true)
        val avgContentLength: Float,

        @ApiModelProperty(notes = "총 도움이 돼요 수", required = true)
        val helpfulCount: Long,

        @ApiModelProperty(notes = "총 도움이 안돼요 수", required = true)
        val unhelpfulCount: Long,

        @ApiModelProperty(notes = "도움이 돼요를 받은 리뷰 수", required = true)
        val helpfulReviewCount: Long,

        @ApiModelProperty(notes = "도움이 안돼요를 받은 리뷰 수", required = true)
        val unhelpfulReviewCount: Long,

        @ApiModelProperty(notes = "도움돼요 - 안돼요가 > 0인 리뷰 수", required = true)
        val moreHelpfulReviewCount: Long,

        @ApiModelProperty(notes = "도움돼요/안돼요를 클릭한 unique user 수", required = true)
        val helpfulYnClickUserCount: Long,

        @ApiModelProperty(notes = "실명 사용 비율", required = true)
        val exposeNameRate: BigDecimal,

        @ApiModelProperty(notes = "닉네임 사용 비율", required = true)
        val nicknameRate: BigDecimal,

        @ApiModelProperty(notes = "평균 리뷰 작성 리드타임", required = true)
        val avgReviewLeadDate: Float,

        @ApiModelProperty(notes = "등록된 VOD 수", required = true)
        val totalAttachVodCount: Long,

        @ApiModelProperty(notes = "VOD 등록된 리뷰 수", required = true)
        val vodAttachedReviewCount: Long,

        @ApiModelProperty(notes = "등록 후기 평균 VOD 수", required = true)
        val avgAttachVodCount: Float
) {
    constructor(tbReviewStatWeekly: TbReviewStatWeekly) : this(
            aggStartDate = tbReviewStatWeekly.aggStartDate.toString(),
            aggEndDate = tbReviewStatWeekly.aggEndDate.toString(),
            reviewTargetCount = tbReviewStatWeekly.reviewTargetCount,
            totalReviewCount = tbReviewStatWeekly.totalReviewCount,
            attachedReviewCount = tbReviewStatWeekly.attachedReviewCount,
            totalAttachCount = tbReviewStatWeekly.totalAttachCount,
            char200ReviewCount = tbReviewStatWeekly.char200ReviewCount,
            char200photo1ReviewCount = tbReviewStatWeekly.char200photo1ReviewCount,
            char200photo2ReviewCount = tbReviewStatWeekly.char200photo2ReviewCount,
            avgScore = tbReviewStatWeekly.avgScore,
            avgAttachCount = tbReviewStatWeekly.avgAttachCount,
            avgContentLength = tbReviewStatWeekly.avgContentLength,
            helpfulCount = tbReviewStatWeekly.helpfulCount,
            unhelpfulCount = tbReviewStatWeekly.unhelpfulCount,
            helpfulReviewCount = tbReviewStatWeekly.helpfulReviewCount,
            unhelpfulReviewCount = tbReviewStatWeekly.unhelpfulReviewCount,
            moreHelpfulReviewCount = tbReviewStatWeekly.moreHelpfulReviewCount,
            helpfulYnClickUserCount = tbReviewStatWeekly.helpfulYnClickUserCount,
            exposeNameRate = tbReviewStatWeekly.exposeNameRate.toBigDecimal(),
            nicknameRate = tbReviewStatWeekly.nicknameRate.toBigDecimal(),
            avgReviewLeadDate = tbReviewStatWeekly.avgReviewLeadDate,
            totalAttachVodCount = tbReviewStatWeekly.totalAttachVodCount,
            vodAttachedReviewCount = tbReviewStatWeekly.vodAttachedReviewCount,
            avgAttachVodCount = tbReviewStatWeekly.avgAttachVodCount
    )
}