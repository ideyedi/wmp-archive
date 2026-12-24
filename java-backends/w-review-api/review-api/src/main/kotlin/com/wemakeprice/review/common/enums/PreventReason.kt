package com.wemakeprice.review.common.enums

import com.wemakeprice.review.common.dto.SelectBoxItem

enum class PreventReason(val code: String, val reason: String) {
    NONE(Constants.NONE, Constants.NONE_REASON),
    RELEASE(Constants.RELEASE, Constants.RELEASE_REASON),
    UNREADABLE(Constants.UNREADABLE, Constants.UNREADABLE_REASON),
    NEGATIVE(Constants.NEGATIVE, Constants.NEGATIVE_REASON),
    IRRELEVANT(Constants.IRRELEVANT, Constants.IRRELEVANT_REASON),
    DUPLICATED(Constants.DUPLICATED, Constants.DUPLICATED_REASON),
    NOT_ENOUGH(Constants.NOT_ENOUGH, Constants.NOT_ENOUGH_REASON);

    companion object {
        private fun getSelectBoxItem(blacklistReason: PreventReason) =
                SelectBoxItem(key = blacklistReason.name, value = blacklistReason.reason)

        fun getOptionList() = listOf(
                getSelectBoxItem(RELEASE),
                getSelectBoxItem(UNREADABLE),
                getSelectBoxItem(NEGATIVE),
                getSelectBoxItem(IRRELEVANT),
                getSelectBoxItem(DUPLICATED),
                getSelectBoxItem(NOT_ENOUGH)
        )
    }

    object Constants {
        const val NONE = "NONE"
        const val RELEASE = "RELEASE"
        const val UNREADABLE = "UNREADABLE"
        const val NEGATIVE = "NEGATIVE"
        const val IRRELEVANT = "IRRELEVANT"
        const val DUPLICATED = "DUPLICATED"
        const val NOT_ENOUGH = "NOT_ENOUGH"

        const val NONE_REASON = "NONE"
        const val RELEASE_REASON = "선택"
        const val UNREADABLE_REASON = "외계어"
        const val NEGATIVE_REASON = "욕설/비방"
        const val IRRELEVANT_REASON = "상품과 무관한 텍스트/이미지"
        const val DUPLICATED_REASON = "단어/문구 반복"
        const val NOT_ENOUGH_REASON = "후기 조건 미충족"
    }
}