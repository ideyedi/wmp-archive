package com.wemakeprice.review.api.topic.v4.dto

data class FilterChip(
        var cd: Long = 0L,
        var nm: String = "",
        var priority: Long = 0,
        var type: FilterChipType = FilterChipType.CATEGORY
)