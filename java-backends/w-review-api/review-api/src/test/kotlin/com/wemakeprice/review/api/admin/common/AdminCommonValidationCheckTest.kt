package com.wemakeprice.review.api.admin.common

import com.wemakeprice.review.abstracts.ReviewTestAbstract
import com.wemakeprice.review.core.ResponseCode
import com.wemakeprice.review.core.exception.v4.ReviewAdminValidationException
import org.junit.Test
import org.springframework.beans.factory.annotation.Autowired
import kotlin.test.assertEquals

class AdminCommonValidationCheckTest : ReviewTestAbstract() {

    @Autowired
    private lateinit var adminCommonValidationCheck: AdminCommonValidationCheck

    @Test
    fun `checkCompareDispStartDtToDispEndDt - 날짜형태가 아닐시 에러발생`() {
        val dispStartDt = "****-01-01"
        val dispEndDt = "20@@-05-05"

        try {
            adminCommonValidationCheck.checkDispStartDtAndDispEndDt(dispStartDt, dispEndDt);

        } catch (e: ReviewAdminValidationException) {
            assertEquals(e.message, ResponseCode.NOT_VALID_DATE.message)
        }
    }

    @Test
    fun `checkEmoji - 이모지가 포함되어있으면 에러발생`() {
        val param = "🥰🤯123"

        try {
            adminCommonValidationCheck.checkEmoji(param);

        } catch (e: ReviewAdminValidationException) {
            assertEquals(e.message, ResponseCode.NOT_INCLUDE_TOPIC_NAME_BY_EMOJI.message)
        }
    }
}