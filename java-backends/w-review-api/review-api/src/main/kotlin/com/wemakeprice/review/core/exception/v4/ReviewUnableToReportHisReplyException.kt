package com.wemakeprice.review.core.exception.v4

import com.wemakeprice.review.core.ResponseCode
import com.wemakeprice.review.core.exception.ReviewExceptionAbstract

class ReviewUnableToReportHisReplyException() : ReviewExceptionAbstract(ResponseCode.UNABLE_TO_REPORT_HIS_REPLY) {
    constructor(message: String) : this() {
        super.message = message
    }
}