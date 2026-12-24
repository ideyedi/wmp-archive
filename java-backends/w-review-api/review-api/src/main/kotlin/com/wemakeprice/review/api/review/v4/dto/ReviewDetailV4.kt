package com.wemakeprice.review.api.review.v4.dto

import com.fasterxml.jackson.annotation.JsonInclude
import com.fasterxml.jackson.annotation.JsonProperty
import com.wemakeprice.review.api.product.dto.ProductOption
import com.wemakeprice.review.api.topic.v4.dto.TopicFeedResponse
import com.wemakeprice.review.api.user.v3.dto.UserSimpleSns
import com.wemakeprice.review.common.constants.TopicConstant
import com.wemakeprice.review.common.dto.SelectBoxItem
import com.wemakeprice.review.common.dto.badge.BadgeViewInfoForAppSns
import com.wemakeprice.review.common.enums.Review20ReportType
import io.swagger.annotations.ApiModelProperty

data class ReviewDetailV4(
        @JsonProperty(required = false)
        @ApiModelProperty(notes = "유저 이미지 uri", required = true)
        @get:JsonInclude(JsonInclude.Include.NON_NULL)
        var profileImageUri: String?,

        @ApiModelProperty(notes = "게시중단 메세지", required = false)
        @get:JsonInclude(JsonInclude.Include.NON_NULL)
        var blindMessage: String? = null,

        @ApiModelProperty(notes = "도움됨 메세지", required = false)
        @get:JsonInclude(JsonInclude.Include.NON_NULL)
        var helpfulMessage: String? = null,

        @ApiModelProperty(notes = "배지 마우스 오버 중 보일 메세지들", required = false)
        @get:JsonInclude(JsonInclude.Include.NON_NULL)
        var badgeViewInfo: BadgeViewInfoForAppSns? = null,

        @ApiModelProperty(notes = "구매후기 노출 여부", required = true)
        @get:JsonProperty("isExposeReview")
        var isExposeReview: Boolean,

        @ApiModelProperty(notes = "상품옵션정보", required = true)
        var productOption: ProductOption?,

        @ApiModelProperty(notes = "리뷰정보", required = true)
        @get:JsonInclude(JsonInclude.Include.NON_NULL)
        var review: TopicFeedResponse,

        @get:JsonInclude(JsonInclude.Include.NON_EMPTY)
        @ApiModelProperty(notes = "댓글 목록", required = false)
        var replies: List<ReplyDetail>,

        @ApiModelProperty(notes = "토픽 접두사", required = false)
        var topicPrefix: String? = TopicConstant.filterChipPrefix,

        @ApiModelProperty(notes = "리뷰 유저 정보", required = false)
        @get:JsonInclude(JsonInclude.Include.NON_NULL)
        val reviewUser: UserSimpleSns,

        @get:JsonInclude(JsonInclude.Include.NON_NULL)
        @ApiModelProperty(notes = "신고 사유", required = false)
        var reviewReportType: List<SelectBoxItem>? = null
) {
    constructor(isApp: Boolean,
                isExposeReview: Boolean,
                productOption: ProductOption?,
                review: TopicFeedResponse,
                replies: List<ReplyDetail>,
                reviewUser: UserSimpleSns,
                profileImageUri: String?
    ) : this(
            isExposeReview = isExposeReview,
            productOption = productOption,
            review = review,
            replies = replies,
            reviewUser = reviewUser,
            profileImageUri = profileImageUri
    ) {
        if (isApp) {
            helpfulMessage = "명에게 도움이 되었습니다."
            badgeViewInfo = BadgeViewInfoForAppSns()

            reviewReportType = mutableListOf<SelectBoxItem>().apply {
                Review20ReportType.values().forEach {
                    this.add(SelectBoxItem(it.name, it.text))
                }
            }
        }

        if (review.isBlind) {
            blindMessage = "이 글은 상품과 무관한 후기로 게시가 중단되었습니다."
        }
    }
}
