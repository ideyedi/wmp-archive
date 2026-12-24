package com.wemakeprice.review.api.product.dto

import com.fasterxml.jackson.annotation.JsonInclude
import com.fasterxml.jackson.annotation.JsonProperty
import com.fasterxml.jackson.annotation.JsonUnwrapped
import com.wemakeprice.review.api.review.dto.ProductReviewList
import com.wemakeprice.review.api.review.dto.ReviewResponseNew
import com.wemakeprice.review.api.survey.dto.SurveyTypes
import io.swagger.annotations.ApiModelProperty

data class AllReviewInfo<T>(
        @ApiModelProperty(notes = "이전 구매후기 노출 여부", required = true)
        @get:JsonProperty("isExposeLegacyReview")
        @get:JsonInclude(JsonInclude.Include.NON_NULL)
        var isExposeLegacyReview: Boolean? = null,

        @ApiModelProperty(notes = "이전 구매후기 개수", required = true)
        @get:JsonInclude(JsonInclude.Include.NON_NULL)
        var legacyReviewCount: Long? = null,

        @ApiModelProperty(notes = "이전 구매후기 딜 아이디", required = true)
        @get:JsonInclude(JsonInclude.Include.NON_NULL)
        var dealId: Long? = null,

        @ApiModelProperty(notes = "이전 구매후기 옵션 아이디", required = true)
        @get:JsonInclude(JsonInclude.Include.NON_NULL)
        var optionId: Long? = null,

        @ApiModelProperty(notes = "구매후기 노출 여부", required = false)
        @get:JsonProperty("isExposeReview")
        @get:JsonInclude(JsonInclude.Include.NON_NULL)
        var isExposeReview: Boolean? = null,

        @ApiModelProperty(notes = "상품만족도 평균 및 비율", required = true)
        var satisfactionRate: SatisfactionRate = SatisfactionRate(),

        @ApiModelProperty(notes = "포토후기 리스트", required = true)
        var photoReviewList: ProductPhotoReviewList = ProductPhotoReviewList(),

        @ApiModelProperty(notes = "후기 리스트", required = true)
        var reviewList: ProductReviewList<T> = ProductReviewList()
)

data class ReviewListFilterInfo(
        @ApiModelProperty(notes = "서베이 필터 목록", required = true)
        val surveySearchFilters: List<SurveyTypes.SearchFilterItem> = listOf()
)

data class AllReviewInfoNew(
        @get:JsonUnwrapped
        val allReviewInfo: AllReviewInfo<ReviewResponseNew> = AllReviewInfo(),

        @ApiModelProperty(notes = "서베이 요약", required = true)
        val surveySummary: SurveyTypes.SummaryInfo = SurveyTypes.SummaryInfo(),

        @ApiModelProperty(notes = "후기 리스트 필터", required = true)
        val reviewListFilter: ReviewListFilterInfo = ReviewListFilterInfo()
)