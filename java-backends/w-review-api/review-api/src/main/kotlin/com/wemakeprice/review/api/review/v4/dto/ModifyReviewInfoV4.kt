package com.wemakeprice.review.api.review.v4.dto

import com.fasterxml.jackson.annotation.JsonInclude
import com.fasterxml.jackson.annotation.JsonProperty
import com.wemakeprice.review.api.product.dto.ProductOption
import com.wemakeprice.review.api.topic.v4.dto.ForWriteFilterChipResponse
import com.wemakeprice.review.api.user.v3.dto.UserSimpleSns
import com.wemakeprice.review.common.constants.ReviewInformation
import com.wemakeprice.review.common.constants.TopicConstant
import com.wemakeprice.review.common.dto.Navigator
import io.swagger.annotations.ApiModelProperty

data class ModifyReviewInfoV4(
        @ApiModelProperty(notes = "상품만족도 메세지 (앱에서만 쓰임)", required = false)
        @get:JsonInclude(JsonInclude.Include.NON_NULL)
        var satisfactionMessage: String? = null,

        @ApiModelProperty(notes = "상품만족도 별점 메세지 (앱에서만 쓰임)", required = false)
        @get:JsonInclude(JsonInclude.Include.NON_NULL)
        var satisfactionScore: List<Navigator>? = null,

        @ApiModelProperty(notes = "내용 제목 (앱에서만 쓰임)", required = false)
        @get:JsonInclude(JsonInclude.Include.NON_NULL)
        var contentTitleMessage: String? = null,

        @ApiModelProperty(notes = "내용 기본 메세지 (앱에서만 쓰임)", required = false)
        @get:JsonInclude(JsonInclude.Include.NON_NULL)
        var contentDefaultMessage: String? = null,

        @ApiModelProperty(notes = "작성시 유의사항 (앱에서만 쓰임)", required = false)
        @get:JsonInclude(JsonInclude.Include.NON_NULL)
        var warning: Navigator? = null,

        @ApiModelProperty(notes = "구매후기 노출 여부", required = true)
        @get:JsonProperty("isExposeReview")
        var isExposeReview: Boolean,

        @ApiModelProperty(notes = "상품옵션정보", required = true)
        var productOption: ProductOption,

        @ApiModelProperty(notes = "작성한 리뷰정보", required = true)
        var review: ReviewModifyResponseV4,

        @ApiModelProperty(notes = "유저 정보", required = false)
        @get:JsonInclude(JsonInclude.Include.NON_NULL)
        val user: UserSimpleSns,

        @ApiModelProperty(notes = "리뷰의 토픽리스트", required = false)
        @get:JsonInclude(JsonInclude.Include.NON_NULL)
        val topicList: List<ForWriteFilterChipResponse>? = null,

        @ApiModelProperty(notes = "토픽 접두사", required = false)
        var topicPrefix: String? = TopicConstant.filterChipPrefix
) {
    constructor(isApp: Boolean,
                isExposeReview: Boolean,
                productOption: ProductOption,
                review: ReviewModifyResponseV4,
                user: UserSimpleSns,
                topicList: List<ForWriteFilterChipResponse>?
    ) : this(isExposeReview = isExposeReview,
             productOption = productOption,
             user = user,
             review = review,
             topicList = topicList) {
        if (isApp) {
            satisfactionMessage = ReviewInformation.SATISFACTION_GUIDE_MESSAGE
            satisfactionScore = mutableListOf<Navigator>().apply {
                ReviewInformation.SATISFACTION_SCORE_GUIDE_MESSAGE_DETAIL.forEachIndexed { idx, it ->
                    add(Navigator(
                            text = it,
                            content = idx + 1
                    ))
                }
            }
            contentTitleMessage = ReviewInformation.CONTENT_TITLE_GUIDE_MESSAGE_SNS
            contentDefaultMessage = if (isExposeReview) {
                ReviewInformation.CONTENT_DEFAULT_EXPOSE_REVIEW_GUIDE_MESSAGE_SNS
            } else {
                ReviewInformation.CONTENT_DEFAULT_UNEXPOSE_REVIEW_GUIDE_MESSAGE_SNS
            }
            warning = Navigator(
                    text = ReviewInformation.REGISTER_GUIDE_MESSAGE_V4,
                    content = ReviewInformation.REGISTER_GUIDE_MESSAGE_DETAIL_V4
            )
        }
    }
}