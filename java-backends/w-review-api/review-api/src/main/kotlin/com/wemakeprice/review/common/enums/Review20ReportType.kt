package com.wemakeprice.review.common.enums

import com.wemakeprice.review.core.exception.ReviewUndefinedConstantException

/**
 * FIXME. 클래스명 명명 요망. 현재 mybatis 충돌로 인해 이상한 이름을 지었음
 */
enum class Review20ReportType(val value: Long, val text: String) {
    ABUSE(101100, "욕설 또는 비방"),
    ADVERTISE(101101, "부적절한 홍보, 광고"),
    SEXUAL(101102, "음란성 및 청소년에게 부적합한 내용"),
    COPYRIGHT(101103, "저작권 침해 및 기타 사유");

    companion object {
        fun from(v: Long): Review20ReportType {
            return values().find { it.value == v } ?: throw ReviewUndefinedConstantException(v.toString())
        }
    }
}