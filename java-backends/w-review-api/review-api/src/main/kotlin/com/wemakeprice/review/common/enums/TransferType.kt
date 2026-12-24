package com.wemakeprice.review.common.enums

enum class TransferType(val code: String, val reason: String) {
    NO_PROBLEM(Constants.NO_PROBLEM, "이슈 없음"),
    BLACKLIST(Constants.BLACKLIST, "멤버 블랙리스트 처리"),
    BLK_N_BLD(Constants.BLK_N_BLD, "멤버 블랙리스트 + 후기 블라인드 처리");

    object Constants {
        const val NO_PROBLEM = "NO_PROBLEM"
        const val BLACKLIST = "BLACKLIST"
        const val BLK_N_BLD = "BLK_N_BLD"
    }
}