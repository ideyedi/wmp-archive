package com.wemakeprice.review.api.product.v4.dto

import com.fasterxml.jackson.annotation.JsonInclude
import com.fasterxml.jackson.annotation.JsonProperty
import com.wemakeprice.review.api.product.dto.ProductOption
import com.wemakeprice.review.api.review.v4.dto.ReviewModifyResponseV4
import com.wemakeprice.review.api.topic.v4.dto.ForWriteFilterChipResponse
import com.wemakeprice.review.api.user.constant.UserConstant
import com.wemakeprice.review.api.user.v3.dto.UserSimpleSns
import com.wemakeprice.review.api.user.v3.dto.WritableReviewList
import com.wemakeprice.review.common.constants.ReviewInformation
import com.wemakeprice.review.common.constants.TopicConstant
import com.wemakeprice.review.common.dto.Navigator
import com.wemakeprice.review.lib.DF_GENERAL_DOT_DATE_PATTERN
import io.swagger.annotations.ApiModelProperty
import java.time.LocalDate
import java.time.format.DateTimeFormatter

data class WriteReviewInfoV4(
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

        @ApiModelProperty(notes = "구매후기 노출 딜 여부", required = false)
        @get:JsonProperty("isExposeReview")
        var isExposeReview: Boolean,

        @ApiModelProperty(notes = "상품옵션정보", required = true)
        val productOption: ProductOption,

        @ApiModelProperty(notes = "유저 정보", required = false)
        @get:JsonInclude(JsonInclude.Include.NON_NULL)
        val user: UserSimpleSns,

        @get:JsonInclude(JsonInclude.Include.NON_NULL)
        @ApiModelProperty(notes = "작성가능 후기", required = false)
        var writableReviews: WritableReviewList? = null,

        @ApiModelProperty(notes = "작성한 리뷰정보 (앱에서만 쓰임)", required = false)
        @get:JsonInclude(JsonInclude.Include.NON_NULL)
        var review: ReviewModifyResponseV4?,

        @ApiModelProperty(notes = "리뷰 작성시 쓰이는 토픽리스트 ex)리뷰, 카테고리들 ..  (앱에서만 쓰임)", required = false)
        @get:JsonInclude(JsonInclude.Include.NON_NULL)
        var topicList: List<ForWriteFilterChipResponse>? = null,

        @ApiModelProperty(notes = "토픽 접두사", required = false)
        var topicPrefix: String? = TopicConstant.filterChipPrefix,

        @ApiModelProperty(notes = "리뷰 작성일 (리뷰 작성하기 버튼 눌렀을때)", required = false)
        val nowDate: String = LocalDate.now().format(DateTimeFormatter.ofPattern(DF_GENERAL_DOT_DATE_PATTERN))
) {
    constructor(isApp: Boolean,
                isExposeReview: Boolean,
                productOption: ProductOption,
                user: UserSimpleSns,
                review: ReviewModifyResponseV4? = null,
                writableReviewThumbnails: List<String>? = null,
                topicCategoryList: List<ForWriteFilterChipResponse>? = null
    ) : this(
            isExposeReview = isExposeReview,
            user = user,
            productOption = productOption,
            review = review,
            topicList = topicCategoryList) {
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
                user.userName + ReviewInformation.CONTENT_DEFAULT_EXPOSE_REVIEW_GUIDE_MESSAGE_V4
            } else {
                ReviewInformation.CONTENT_DEFAULT_UNEXPOSE_REVIEW_GUIDE_MESSAGE_SNS
            }
            warning = Navigator(
                    text = ReviewInformation.REGISTER_GUIDE_MESSAGE_V4,
                    content = ReviewInformation.REGISTER_GUIDE_MESSAGE_DETAIL_V4
            )
        }

        if (writableReviewThumbnails != null) {
            if (writableReviewThumbnails.size > UserConstant.defaultWebWritableSnsLimit) {
                this.writableReviews = WritableReviewList(
                        isWritableReviewOver3 = true,
                        writableReviewThumbnails = writableReviewThumbnails.slice(0..2)
                )
            } else {
                this.writableReviews = WritableReviewList(
                        isWritableReviewOver3 = false,
                        writableReviewThumbnails = writableReviewThumbnails
                )
            }
        }
    }
}