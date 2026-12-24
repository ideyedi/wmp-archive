package com.wemakeprice.review.common.dto.badge

import com.fasterxml.jackson.annotation.JsonInclude
import io.swagger.annotations.ApiModelProperty

data class BadgeSns(
        @ApiModelProperty(notes = "유저 랭킹 배지 (top1,top2 ... top10, top50, top100, top500, top1000)\n" +
                                  " - 앱에선 이미지 uri",
                          required = false)
        @get:JsonInclude(JsonInclude.Include.NON_NULL)
        var userRanking: String? = null,

        @ApiModelProperty(notes = "(앱에서 사용) 순서가 보장된 배지",
                          required = true)
        @get:JsonInclude(JsonInclude.Include.NON_NULL)
        var sortedBadge: List<SortedBadge>? = null
)