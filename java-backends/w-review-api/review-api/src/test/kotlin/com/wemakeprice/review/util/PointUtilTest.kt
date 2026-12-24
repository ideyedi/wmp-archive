package com.wemakeprice.review.util

import com.wemakeprice.review.abstracts.ReviewTestAbstract
import com.wemakeprice.review.api.util.PointUtils
import org.junit.Test
import kotlin.test.assertEquals

class PointUtilTest : ReviewTestAbstract() {

    @Test
    fun `calcTotalPointLong - 전체 평점 합계와 전체 개수를 입력하면 실사용 평점을 반환`() {
        val totalPoint = 30L
        val totalReviewCount = 10

        assertEquals(1.5f, PointUtils.calcTotalPointLong(totalPoint, totalReviewCount))
    }
}