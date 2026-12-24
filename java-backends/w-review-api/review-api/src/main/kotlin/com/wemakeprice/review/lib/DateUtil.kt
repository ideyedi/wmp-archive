package com.wemakeprice.review.lib

import org.springframework.stereotype.Component
import java.util.*

@Component
class DateUtil {
    companion object {
        const val HOUR = 3600
        const val MILLISECOND = 1000
    }

    fun convertRegDt(regDt: Date, now: Date): String {
        val regTime = regDt.time / MILLISECOND
        val curTime = now.time / MILLISECOND

        val diffTime = curTime - regTime

        val msg = if (diffTime < HOUR) {
            "방금"
        } else if (diffTime < 24 * HOUR) {
            (diffTime / (HOUR)).toString() + "시간 전"
        } else {
            regDt.toDateString(DF_GENERAL_DOT_DATE_PATTERN)
        }

        return msg
    }
}