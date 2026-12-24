package com.wemakeprice.review.common.enums

enum class PlusMinusSign(val code: String, val value: Int) {
    PLUS(Constants.PLUS, 1),
    MINUS(Constants.MINUS, -1);

    object Constants {
        const val PLUS = "PLUS"
        const val MINUS = "MINUS"
    }
}