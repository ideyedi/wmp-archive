package com.wemakeprice.review.dao.wmp_public.entity

import java.math.BigInteger
import java.util.*
import javax.persistence.*

@Entity
@Table(name = "deal")
data class Deal(
        @Id
        @Column(name = "deal_no")
        var dealNo: BigInteger, // `deal_no` BIGINT UNSIGNED NOT NULL COMMENT '딜번호'

        @Column(name = "deal_nm")
        var dealNm: String, // `deal_nm` VARCHAR(100) NOT NULL COMMENT '딜명'

        @Column(name = "dcate_cd")
        var dcateCd: Long, // `dcate_cd` INT UNSIGNED NOT NULL COMMENT '전시 카테고리'

        @Column(name = "partner_id")
        var partnerId: String, // `partner_id` VARCHAR(20) NOT NULL COMMENT '판매자ID'

        @Temporal(TemporalType.TIMESTAMP)
        @Column(name = "disp_start_dt")
        var dispStartDt: Date, // `disp_start_dt` DATETIME NOT NULL COMMENT '전시시작'

        @Temporal(TemporalType.TIMESTAMP)
        @Column(name = "disp_end_dt")
        var dispEndDt: Date, // `disp_end_dt` DATETIME NOT NULL COMMENT '전시종료'

        @Column(name = "disp_yn")
        var dispYn: String, // `disp_yn` CHAR(1) NOT NULL COMMENT '전시여부(Y:전시, N:전시안함)'

        @Temporal(TemporalType.TIMESTAMP)
        @Column(name = "chg_dt")
        var chgDt: Date? // `chg_dt` DATETIME DEFAULT NULL
)