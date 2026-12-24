package com.wemakeprice.review.api.product.dto

import com.fasterxml.jackson.annotation.JsonInclude
import com.fasterxml.jackson.annotation.JsonProperty
import com.wemakeprice.review.api.survey.question.dto.Survey
import com.wemakeprice.review.common.constants.ReviewInformation
import com.wemakeprice.review.common.dto.Navigator
import io.swagger.annotations.ApiModelProperty

data class WriteReviewInfo(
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

        @ApiModelProperty(notes = "신상체험단 상품 여부", required = false)
        @get:JsonProperty("isBrandnewItemExperienceGroupTarget")
        var isExperienceGroupTarget: Boolean = false,

        @ApiModelProperty(notes = "작성자 홍보 주소 첫번쨰 메세지 (앱에서만 쓰임)", required = false)
        @get:JsonInclude(JsonInclude.Include.NON_NULL)
        var influencerUriFirstMessage: String? = null,

        @ApiModelProperty(notes = "작성자 홍보 주소 두번쨰 메세지 (앱에서만 쓰임)", required = false)
        @get:JsonInclude(JsonInclude.Include.NON_NULL)
        var influencerUriSecondMessage: String? = null,

        @ApiModelProperty(notes = "서베이 질문 정보", required = false)
        @get:JsonInclude(JsonInclude.Include.NON_NULL)
        var survey: Survey? = null
) {
    constructor(isApp: Boolean,
                isExposeReview: Boolean,
                productOption: ProductOption
    ) : this(
            isExposeReview = isExposeReview,
            productOption = productOption) {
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
        }
    }
}