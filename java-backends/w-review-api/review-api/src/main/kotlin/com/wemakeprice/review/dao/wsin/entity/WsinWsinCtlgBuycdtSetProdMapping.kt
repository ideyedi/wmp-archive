package com.wemakeprice.review.dao.wsin.entity

import java.math.BigInteger
import java.util.*
import javax.persistence.*

@Entity
@Table(name = "wsin_ctlg_buycdt_set_prod_mapping")
data class WsinWsinCtlgBuycdtSetProdMapping(
        @Id
        @Column(name = "prod_no")
        var prodNo: BigInteger, // `prod_no` BIGINT UNSIGNED NOT NULL COMMENT '상품 no'

        @Column(name = "ctlg_seq")
        var ctlgSeq: BigInteger, // `ctlg_seq` BIGINT NOT NULL COMMENT '카탈로그 seq'

        @Column(name = "buycdt_set_seq")
        var buycdtSetSeq: BigInteger, // `buycdt_set_seq` BIGINT NOT NULL COMMENT '구매조건셋 seq'

        @Column(name = "use_yn")
        var useYn: String, // `use_yn` CHAR NOT NULL

        @Temporal(TemporalType.TIMESTAMP)
        @Column(name = "chg_dt")
        var chgDt: Date, // `chg_dt` DATETIME DEFAULT CURRENT_TIMESTAMP NOT NULL

        @Column(name = "exposure_unit_type")
        var exposureUnitType: String? // `exposure_unit_type` CHAR(6) DEFAULT NULL
)