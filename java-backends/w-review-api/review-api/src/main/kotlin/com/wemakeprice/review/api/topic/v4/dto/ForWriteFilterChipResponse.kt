package com.wemakeprice.review.api.topic.v4.dto

import com.fasterxml.jackson.annotation.JsonProperty
import com.wemakeprice.review.dao.wmp_review.entity.TbCategory

data class ForWriteFilterChipResponse(
        @get:JsonProperty("chipType") val chipType: FilterChipType,
        @get:JsonProperty("chipCd") val chipCd: Long,
        @get:JsonProperty("chipNm") val chipNm: String,
        @get:JsonProperty("chipEditable") var chipEditable: Boolean? = false,
        @get:JsonProperty("useYn") var useYn: Boolean? = false
) {
    companion object {
        fun fromFilterChipResponse(filterChipResponse: FilterChipResponse,
                                   chipEditable: Boolean
        ): ForWriteFilterChipResponse =
                ForWriteFilterChipResponse(
                        chipType = filterChipResponse.chipType,
                        chipCd = filterChipResponse.chipCd,
                        chipNm = filterChipResponse.chipNm,
                        chipEditable = filterChipResponse.chipType != FilterChipType.WMP_REVIEW && chipEditable,
                        useYn = filterChipResponse.chipType == FilterChipType.WMP_REVIEW
                )

        fun fromCategoryGroup(tbViewCategoryGroup: TbCategory): ForWriteFilterChipResponse =
                ForWriteFilterChipResponse(
                        chipNm = tbViewCategoryGroup.dispGcateNm,
                        chipCd = tbViewCategoryGroup.gcateCd,
                        chipType = FilterChipType.CATEGORY,
                        useYn = true
                )
    }
}