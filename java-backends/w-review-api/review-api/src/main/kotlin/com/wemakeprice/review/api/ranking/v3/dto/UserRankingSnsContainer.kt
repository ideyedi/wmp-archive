package com.wemakeprice.review.api.ranking.v3.dto

import com.wemakeprice.review.common.dto.Pagination
import io.swagger.annotations.ApiModelProperty

data class UserRankingSnsContainer(
        @ApiModelProperty(notes = "데이터", required = true)
        val items: List<UserRankingSns>,

        @ApiModelProperty(notes = "페이징 정보", required = true)
        val pagination: Pagination
) {
    fun applyBadgeToItems(isApp: Boolean) = items.forEach { it.applyBadge(isApp) }

    fun applyIsMineToItems(mId: Long?) = items.forEach { it.applyIsMine(mId) }
}