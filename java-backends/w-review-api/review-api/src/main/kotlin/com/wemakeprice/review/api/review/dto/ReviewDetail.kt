package com.wemakeprice.review.api.review.dto

import com.fasterxml.jackson.annotation.JsonInclude
import com.fasterxml.jackson.annotation.JsonProperty
import com.wemakeprice.review.api.product.dto.ProductOption
import com.wemakeprice.review.api.survey.dto.SurveyTypes
import com.wemakeprice.review.common.dto.badge.BadgeViewInfoForApp
import io.swagger.annotations.ApiModelProperty

data class ReviewDetail(
        @ApiModelProperty(notes = "게시중단 메세지", required = false)
        @get:JsonInclude(JsonInclude.Include.NON_NULL)
        var blindMessage: String? = null,

        @ApiModelProperty(notes = "도움됨 메세지", required = false)
        @get:JsonInclude(JsonInclude.Include.NON_NULL)
        var helpfulMessage: String? = null,

        @ApiModelProperty(notes = "배지 마우스 오버 중 보일 메세지들", required = false)
        @get:JsonInclude(JsonInclude.Include.NON_NULL)
        var badgeViewInfo: BadgeViewInfoForApp? = null,

        @ApiModelProperty(notes = "구매후기 노출 여부", required = true)
        @get:JsonProperty("isExposeReview")
        var isExposeReview: Boolean,

        @ApiModelProperty(notes = "상품옵션정보", required = true)
        var productOption: ProductOption,

        @ApiModelProperty(notes = "리뷰정보", required = true)
        var review: ReviewResponse,

        @ApiModelProperty(notes = "서베이 응답 정보", required = false)
        @get:JsonInclude(JsonInclude.Include.NON_NULL)
        var surveyAnswers: List<SurveyTypes.AnswerItem>? = null
) {
    constructor(isApp: Boolean, isExposeReview: Boolean, productOption: ProductOption, review: ReviewResponse) : this(
            isExposeReview = isExposeReview,
            productOption = productOption,
            review = review
    ) {
        if (isApp) {
            helpfulMessage = "명에게 도움이 되었습니다."
            badgeViewInfo = BadgeViewInfoForApp()
        }

        if (review.isBlind) {
            blindMessage = "이 글은 상품과 무관한 후기로 게시가 중단되었습니다."
        }
    }
}