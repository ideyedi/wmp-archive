package com.wemakeprice.review

import com.nhaarman.mockitokotlin2.whenever
import com.wemakeprice.review.lib.toDate
import java.time.Clock
import java.time.ZoneId

object AppClock {
    fun setUp(appClock: Clock, fixedDt: String) {
        whenever(
                appClock.instant()
        ).then {
            Clock.fixed(fixedDt.toDate().toInstant(), ZoneId.systemDefault()).instant()
        }

        whenever(
                appClock.zone
        ).then {
            Clock.fixed(fixedDt.toDate().toInstant(), ZoneId.systemDefault()).zone
        }
    }
}
