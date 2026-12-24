package com.wemakeprice.review.api.category.v3.dto

import com.fasterxml.jackson.annotation.JsonProperty
import com.wemakeprice.review.dao.wmp_review.entity.TbCategory

data class CategoryResponse(
        @get:JsonProperty("gCateCd") val gCateCd: Long,
        @get:JsonProperty("gCateNm") val gCateNm: String
) {
    companion object {
        fun fromEntity(tbCategory: TbCategory): CategoryResponse =
                CategoryResponse(
                        gCateCd = tbCategory.gcateCd,
                        gCateNm = tbCategory.dispGcateNm
                )
    }
}
