package com.wemakeprice.review.common

import org.hamcrest.Matcher
import org.hamcrest.core.Is

// hamcrest matchers 에서 Long vs Int 를 제공하지 않아 함수 정의
// 해당 함수는 Int to Long 형 변환시 overflow 발생 가능성이 있습니다.
fun isLong(value: Long): Matcher<Int>? =
        Is.`is`(value.toInt())