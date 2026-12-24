package com.wemakeprice.review

import com.wemakeprice.review.dao.wsin.entity.BuycdtSet
import com.wemakeprice.review.dao.wsin.entity.CtlgWsProdMap
import com.wemakeprice.review.lib.toDate

object DefaultWsinCreator {
    val getBuycdtSet
        get() = BuycdtSet(
                buycdtSetSeq = null,
                ctlgSeq = 1000038478.toBigInteger(),
                ctlgNm = "카탈로그 병합 테스트 001",
                dfltYn = "Y",
                naverMainType = "A"
        )

    val getCtlgWsProdMap
        get() = CtlgWsProdMap(
                wsProdSeq = "FD0380681FAD565F82F7C57AA5928815",
                buycdtSetSeq = 99954360.toBigInteger(),
                regId = "SYSTEM",
                regDt = "2022-08-23 15:50:40".toDate(),
                chgId = "SYSTEM",
                chgDt = "2022-08-23 15:50:40".toDate(),
                validDt = "2022-09-28 16:15:51".toDate(),
                validYn = "Y"
        )
}
