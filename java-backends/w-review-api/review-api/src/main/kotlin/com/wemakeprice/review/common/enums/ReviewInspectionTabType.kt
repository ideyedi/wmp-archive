package com.wemakeprice.review.common.enums

import com.wemakeprice.review.common.dto.SelectBoxItem

enum class ReviewInspectionTabType(val text: String) {
    NOT_WRITTEN_YET("미작성"),
    UNCHECKED("미검수"),
    NOT_BLIND("노출"),
    BLIND("블라인드"),
    TOTAL("전체");

    companion object {
        private fun getSelectBoxItem(reviewInspectionTabType: ReviewInspectionTabType) =
                SelectBoxItem(key = reviewInspectionTabType.name, value = reviewInspectionTabType.text)

        fun getOptionList() = listOf(
                getSelectBoxItem(UNCHECKED),
                getSelectBoxItem(NOT_BLIND),
                getSelectBoxItem(BLIND),
                getSelectBoxItem(TOTAL),
                getSelectBoxItem(NOT_WRITTEN_YET)
        )
    }
}