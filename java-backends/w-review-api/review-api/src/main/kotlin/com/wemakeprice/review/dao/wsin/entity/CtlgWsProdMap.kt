package com.wemakeprice.review.dao.wsin.entity

import java.math.BigInteger
import java.util.*
import javax.persistence.*

@Entity
@Table(name = "ctlg_ws_prod_map")
data class CtlgWsProdMap(
        @Id
        @Column(name = "ws_prod_seq")
        var wsProdSeq: String, // ws_prod_seq    char(32) collate latin1_bin not null primary key,

        @Column(name = "buycdt_set_seq")
        var buycdtSetSeq: BigInteger, // buycdt_set_seq bigint not null comment '구매조건셋 순번',

        @Column(name = "reg_id")
        var regId: String,      // reg_id varchar(64) null comment '등록자 ID',

        @Temporal(TemporalType.TIMESTAMP)
        @Column(name = "reg_dt")
        var regDt: Date,        // reg_dt datetime default CURRENT_TIMESTAMP not null comment '등록일시',

        @Column(name = "chg_id")
        var chgId: String,      // chg_id varchar(64) null comment '수정자 ID',

        @Temporal(TemporalType.TIMESTAMP)
        @Column(name = "chg_dt")
        var chgDt: Date,        // chg_dt datetime default CURRENT_TIMESTAMP not null comment '수정일시',

        @Temporal(TemporalType.TIMESTAMP)
        @Column(name = "valid_dt")
        var validDt: Date,      // valid_dt datetime default CURRENT_TIMESTAMP not null comment '유효성 일시',

        @Column(name = "valid_yn")
        var validYn: String     // valid_yn char default 'Y' null comment '유효성여부'
)
