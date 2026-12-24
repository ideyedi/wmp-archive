package com.wemakeprice.review.dao.wmp_public.entity

import java.io.Serializable
import java.math.BigInteger
import java.util.*
import javax.persistence.*

@Entity
@Table(name = "deal_prod")
@IdClass(value = DealProd.Companion.CompositeId::class)
data class DealProd(
        @Id
        @Column(name = "deal_no")
        var dealNo: BigInteger, // `deal_no` BIGINT UNSIGNED NOT NULL COMMENT '딜번호'

        @Id
        @Column(name = "prod_no")
        var prodNo: BigInteger, // `prod_no` BIGINT UNSIGNED NOT NULL COMMENT '상품번호'

        @Column(name = "priority")
        var priority: String, // `priority` SMALLINT UNSIGNED NOT NULL COMMENT '우선순위'

        @Column(name = "main_yn")
        var mainYn: String, // `main_yn` CHAR(1) NOT NULL COMMENT '대표상품여부'

        @Column(name = "use_yn")
        var useYn: String, // `use_yn` CHAR(1) NOT NULL COMMENT '사용여부'

        @Temporal(TemporalType.TIMESTAMP)
        @Column(name = "chg_dt")
        var chgDt: Date // `chg_dt` DATETIME NOT NULL
) {
    companion object {
        data class CompositeId(
                var dealNo: BigInteger = BigInteger.ZERO,
                var prodNo: BigInteger = BigInteger.ZERO
        ) : Serializable
    }
}