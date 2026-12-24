package com.wemakeprice.review.common.enums

import com.wemakeprice.review.common.enums.MigragtionType.Constants.BRANDNEW_ITEM_EXPERIENCE_GROUP_START_PHASE_NO

enum class MigragtionType(val code: String) {
    EXPERIENCE_GROUP(Constants.EXPERIENCE_GROUP),
    BRANDNEW_ITEM_EXPERIENCE_GROUP(Constants.BRANDNEW_ITEM_EXPERIENCE_GROUP);

    companion object {
        fun from(phaseNo: Long): MigragtionType {
            return if (phaseNo in 0 until BRANDNEW_ITEM_EXPERIENCE_GROUP_START_PHASE_NO) {
                EXPERIENCE_GROUP
            } else {
                BRANDNEW_ITEM_EXPERIENCE_GROUP
            }
        }
    }

    object Constants {
        const val EXPERIENCE_GROUP = "EXPERIENCE_GROUP"
        const val BRANDNEW_ITEM_EXPERIENCE_GROUP = "BRANDNEW_ITEM_EXPERIENCE_GROUP"

        const val BRANDNEW_ITEM_EXPERIENCE_GROUP_START_PHASE_NO = 10000
    }
}