package com.wemakeprice.review.common.enums

enum class InspectionResult(val code: String, val reason: String) {
    NONE(Constants.NONE, Constants.NONE_REASON),
    ADULT(Constants.ADULT, Constants.ADULT_REASON),
    HEALTH_FOOD(Constants.HEALTH_FOOD, Constants.HEALTH_FOOD_REASON),
    UNEXPOSED(Constants.UNEXPOSED, Constants.UNEXPOSED_REASON),
    OUTRUN(Constants.OUTRUN, Constants.OUTRUN_REASON),
    ONLY_SATISFACTION_EXPOSED(Constants.ONLY_SATISFACTION_EXPOSED, Constants.ONLY_SATISFACTION_EXPOSED_REASON);

    companion object {
        fun from(code: String): InspectionResult {
            return values().find { it.code == code } ?: throw IllegalArgumentException(code)
        }

        fun reason(code: String): String {
            return values().find { it.code == code }?.let {
                it.reason
            } ?: ""
        }
    }

    object Constants {
        const val NONE = "NONE"
        const val ADULT = "ADULT"
        const val HEALTH_FOOD = "FOOD"
        const val UNEXPOSED = "UNEXPOSED"
        const val OUTRUN = "OUTRUN"
        const val ONLY_SATISFACTION_EXPOSED = "ONLY_SATIS"

        const val NONE_REASON = ""
        const val ADULT_REASON = "성인"
        const val HEALTH_FOOD_REASON = "건강/신선/분유 식품"
        const val UNEXPOSED_REASON = "미노출 상품"
        const val OUTRUN_REASON = "모집 수량 초과"
        const val ONLY_SATISFACTION_EXPOSED_REASON = "평점만 노출 상품"
    }
}