package com.wemakeprice.review.api.topic.v4.dto

import com.fasterxml.jackson.annotation.JsonProperty
import com.wemakeprice.review.api.category.v3.dto.CategoryResponse
import com.wemakeprice.review.common.constants.TopicConstant
import com.wemakeprice.review.dao.wmp_review.entity.TbTopic

data class FilterChipResponse(
        @get:JsonProperty("chipType") val chipType: FilterChipType,
        @get:JsonProperty("chipCd") val chipCd: Long,
        @get:JsonProperty("chipNm") val chipNm: String
) {
    companion object {
        fun fromEntity(tbTopic: TbTopic): FilterChipResponse =
                FilterChipResponse(
                        chipType = FilterChipType.TOPIC,
                        chipCd = tbTopic.topicSeq!!.toLong(),
                        chipNm = tbTopic.topicName
                )

        fun fromCategory(categoryResponse: CategoryResponse): FilterChipResponse =
                FilterChipResponse(
                        chipType = FilterChipType.CATEGORY,
                        chipCd = categoryResponse.gCateCd,
                        chipNm = categoryResponse.gCateNm
                )

        fun getWmpReviewFilterChip(): FilterChipResponse =
                FilterChipResponse(
                        chipType = FilterChipType.WMP_REVIEW,
                        chipCd = TopicConstant.WEMAKEPRICE_REVIEW_TOPIC_CD,
                        chipNm = TopicConstant.WEMAKEPRICE_REVIEW_TOPIC_NM
                )

        fun getAllFilterChip(): FilterChipResponse =
                FilterChipResponse(
                        chipType = FilterChipType.ALL,
                        chipCd = TopicConstant.ALL_TOPIC_CD,
                        chipNm = TopicConstant.ALL_TOPIC_NM
                )
    }
}