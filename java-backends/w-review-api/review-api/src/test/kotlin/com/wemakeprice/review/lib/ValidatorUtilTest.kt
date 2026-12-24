package com.wemakeprice.review.lib

import com.wemakeprice.review.abstracts.ReviewTestAbstract
import com.wemakeprice.review.common.ReviewUtil
import com.wemakeprice.review.core.ResponseCode
import com.wemakeprice.review.core.exception.ReviewExceptionAbstract
import org.junit.Test
import org.springframework.beans.factory.annotation.Autowired
import kotlin.test.fail

class ValidatorUtilTest : ReviewTestAbstract() {
    @Autowired
    private lateinit var validatorUtil: ValidatorUtil

    @Test
    fun `checkValidURL - 프로토콜 없으면 에러`() {

        var url = "http://www.naver.com"
        try {
            validatorUtil.checkValidURL(url)
        } catch (e: ReviewExceptionAbstract) {
            fail("ReviewInvalidReviewException 이 발생하면 안된다.")
        }

        url = "www.naver.com"
        try {
            validatorUtil.checkValidURL(url)
        } catch (e: ReviewExceptionAbstract) {
            ReviewUtil.exceptionEquals(ResponseCode.INVALID_URL, e)
            return
        }
        fail("ReviewInvalidReviewException 이 발생해야 한다.")
    }
}