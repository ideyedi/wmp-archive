package com.wemakeprice.review.common.enums

enum class InspectionStatus(val code: String, val status: String) {
    NONE(Const.NONE, "미검수"),
    APPROVAL(Const.APPROVAL, "승인"),
    REFUSAL(Const.REFUSAL, "반려");

    object Const {
        const val NONE = "NONE"
        const val APPROVAL = "APPROVAL"
        const val REFUSAL = "REFUSAL"
    }

    enum class ConditionType(val text: String) {
        REMAIN("미검수"),
        APPROVED("승인"),
        REFUSED("반려"),
        WHOLE("전체")
    }

    companion object {
        fun status(code: String): String {
            return values().find { it.code == code }?.let {
                it.status
            } ?: ""
        }
    }
}