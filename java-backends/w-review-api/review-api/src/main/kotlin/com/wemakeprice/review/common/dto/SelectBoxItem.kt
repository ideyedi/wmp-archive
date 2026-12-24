package com.wemakeprice.review.common.dto

data class SelectBoxItem(
        val key: Any,
        val value: String
) {
    companion object {
        fun makeListByExperiencePhase(phaseList: List<Long>) =
                mutableListOf(SelectBoxItem(key = -1L, value = "전체")).apply {
                    phaseList.forEach { add(SelectBoxItem(key = it, value = "${it}기")) }
                }
    }
}