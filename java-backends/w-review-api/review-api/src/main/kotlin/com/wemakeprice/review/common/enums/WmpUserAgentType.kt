package com.wemakeprice.review.common.enums

enum class WmpUserAgentType(val type: String, val code: Int) {
    PC(Const.PC, 1),
    APP(Const.APP, 2),
    MWEB(Const.MWEB, 3),
    NONE(Const.NONE, 0);

    object Const {
        const val PC = "PC"
        const val APP = "APP"
        const val MWEB = "MWEB"
        const val NONE = "NONE"
    }

    companion object {
        fun from(type: String): WmpUserAgentType =
                values().find { it.type == type } ?: NONE

        fun fromCode(code: Int): WmpUserAgentType =
                values().find { it.code == code } ?: NONE
    }
}