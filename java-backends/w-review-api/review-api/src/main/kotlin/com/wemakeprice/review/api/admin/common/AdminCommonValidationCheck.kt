package com.wemakeprice.review.api.admin.common

import com.wemakeprice.review.api.util.EmojiUtils
import com.wemakeprice.review.core.ResponseCode
import com.wemakeprice.review.core.exception.v4.ReviewAdminValidationException
import com.wemakeprice.review.lib.toDate
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Component

@Component
class AdminCommonValidationCheck {
    private val logger = LoggerFactory.getLogger(AdminCommonValidationCheck::class.java)

    fun checkDispStartDtAndDispEndDt(dispStartDt: String, dispEndDt: String) {
        try {
            if (dispStartDt.toDate() > dispEndDt.toDate()) {
                throw ReviewAdminValidationException(ResponseCode.NOT_DISPSTARTDT_IS_BEFORE_DISPENDDT)
            }
        } catch (e: ReviewAdminValidationException) {
            logger.error("checkCompareDispStartDtToDispEndDt = dispStartDt:${dispStartDt}, dispEndDt:${dispEndDt} ")
            logger.error(e.message, e)
            throw e
        } catch (e: Exception) {
            logger.error("checkCompareDispStartDtToDispEndDt = dispStartDt:${dispStartDt}, dispEndDt:${dispEndDt} ")
            logger.error(e.message, e)
            throw ReviewAdminValidationException(ResponseCode.NOT_VALID_DATE)
        }
    }

    fun checkEmoji(topicName: String) {
        if (EmojiUtils.isContainEmoji(topicName)) {
            throw ReviewAdminValidationException(ResponseCode.NOT_INCLUDE_TOPIC_NAME_BY_EMOJI)
        }
    }
}