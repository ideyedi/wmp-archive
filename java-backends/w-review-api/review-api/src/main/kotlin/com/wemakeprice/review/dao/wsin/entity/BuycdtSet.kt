package com.wemakeprice.review.dao.wsin.entity

import java.math.BigInteger
import javax.persistence.*

@Entity
@Table(name = "buycdt_set")
data class BuycdtSet(
        @Id
        @GeneratedValue(strategy = GenerationType.IDENTITY)
        @Column(name = "buycdt_set_seq")
        var buycdtSetSeq: BigInteger?,   // bigint auto_increment comment '구매조건셋 순번' primary key,

        @Column(name = "ctlg_seq")
        var ctlgSeq: BigInteger,        // bigint not null comment '카탈로그 순번',

        @Column(name = "ctlg_nm")
        var ctlgNm: String,         // varchar(70) null comment '카탈로그 명',

        @Column(name = "dflt_yn")
        var dfltYn: String,         // char not null comment '디폴트 여부',

        @Column(name = "naver_main_type")
        var naverMainType: String  // char default 'A' not null comment '네이버 카탈로그 대표 타입 (A: auto, M: manual)'
)
