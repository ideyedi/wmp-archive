package com.wemakeprice.review.api.brandStore

import com.wemakeprice.review.dao.wmp_review.entity.TbViewBasicBrandInfo
import com.wemakeprice.review.dao.wmp_review.entity.TbViewBrandStoreBrandInfo
import com.wemakeprice.review.dao.wmp_review.entity.TbViewBrandStorePartnerInfo
import com.wemakeprice.review.enums.YnFlag
import com.wemakeprice.review.lib.toDate

object BrandStoreObjectCreator {
    val getTbViewBasicBrandInfo
        get() = TbViewBasicBrandInfo(
                brandNo = 1.toBigInteger(),
                brandNm = "삼성전자",
                brandNmEng = "SAMSUNG Electronics",
                useYn = YnFlag.Const.Y,
                prodDispYn = YnFlag.Const.Y,
                dispNm = "KOR",
                certified = YnFlag.Const.Y,
                regDt = "2019-11-20 14:30:46".toDate(),
                chgDt = "2019-11-20 14:30:46".toDate()
        )

    val getTbViewBrandStorePartnerInfo
        get() = TbViewBrandStorePartnerInfo(
                brandStoreSeq = 1.toBigInteger(),
                partnerId = "wmp0001",
                mainYn = YnFlag.Const.Y,
                brandStoreUseYn = YnFlag.Const.Y,
                regDt = "2020-10-20 19:00:00".toDate(),
                chgDt = "2020-10-20 19:00:00".toDate()
        )

    val getTbViewBrandStoreBrandInfo
        get() = TbViewBrandStoreBrandInfo(
                brandNo = 1.toBigInteger(),
                brandStoreSeq = 1.toBigInteger(),
                brandStoreUseYn = YnFlag.Const.Y,
                regDt = "2020-10-20 19:00:00".toDate(),
                chgDt = "2020-10-20 19:00:00".toDate()
        )
}