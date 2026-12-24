package com.wemakeprice.review.api.review.dto

import com.fasterxml.jackson.annotation.JsonInclude
import com.fasterxml.jackson.annotation.JsonProperty
import com.wemakeprice.review.api.product.dto.ProductOption
import com.wemakeprice.review.api.survey.question.dto.Survey
import com.wemakeprice.review.common.constants.ReviewInformation
import com.wemakeprice.review.common.dto.Navigator
import io.swagger.annotations.ApiModelProperty

data class ModifyReviewInfo(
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
        var review: Review20ModifyReview,

        @ApiModelProperty(notes = "신상체험단 상품 여부", required = true)
        @get:JsonProperty("isBrandnewItemExperienceGroupTarget")
        var isExperienceGroupTarget: Boolean,

        @ApiModelProperty(notes = "작성자 홍보 주소 첫번쨰 메세지 (앱에서만 쓰임)", required = false)
        @get:JsonInclude(JsonInclude.Include.NON_NULL)
        var influencerUriFirstMessage: String? = null,

        @ApiModelProperty(notes = "작성자 홍보 주소 두번쨰 메세지 (앱에서만 쓰임)", required = false)
        @get:JsonInclude(JsonInclude.Include.NON_NULL)
        var influencerUriSecondMessage: String? = null,

        @ApiModelProperty(notes = "서베이 질문/응답 정보", required = true)
        @get:JsonInclude(JsonInclude.Include.NON_NULL)
        var survey: Survey? = null
) {
    constructor(isApp: Boolean,
                isExposeReview: Boolean,
                productOption: ProductOption,
                review: Review20ModifyReview,
                isExperienceGroupTarget: Boolean
    ) : this(isExposeReview = isExposeReview,
             productOption = productOption,
             review = review,
             isExperienceGroupTarget = isExperienceGroupTarget) {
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
            contentTitleMessage = ReviewInformation.CONTENT_TITLE_GUIDE_MESSAGE
            contentDefaultMessage = if (isExposeReview) {
                ReviewInformation.CONTENT_DEFAULT_EXPOSE_REVIEW_GUIDE_MESSAGE
            } else {
                ReviewInformation.CONTENT_DEFAULT_UNEXPOSE_REVIEW_GUIDE_MESSAGE
            }
            warning = Navigator(
                    text = ReviewInformation.REGISTER_GUIDE_MESSAGE,
                    content = ReviewInformation.REGISTER_GUIDE_MESSAGE_DETAIL
            )
            if (isExperienceGroupTarget) {
                influencerUriFirstMessage = ReviewInformation.INFLUENCER_URI_GUIDE_MESSAGE[0]
                influencerUriSecondMessage = ReviewInformation.INFLUENCER_URI_GUIDE_MESSAGE[1]
            }
        }
    }
}