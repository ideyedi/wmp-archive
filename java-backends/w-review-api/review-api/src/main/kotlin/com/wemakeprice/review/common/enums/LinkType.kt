package com.wemakeprice.review.common.enums

enum class LinkType(val type: String) {
    PROD(Const.PROD),
    DEAL(Const.DEAL);

    object Const {
        const val PROD = "PROD"
        const val DEAL = "DEAL"
    }
}