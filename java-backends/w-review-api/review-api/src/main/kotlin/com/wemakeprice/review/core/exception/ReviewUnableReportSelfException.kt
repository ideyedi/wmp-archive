package com.wemakeprice.review.core.exception

import com.wemakeprice.review.core.ResponseCode

class ReviewUnableReportSelfException() : ReviewExceptionAbstract(ResponseCode.UNABLE_TO_REPORT_SELF) {
    constructor(message: String) : this() {
        super.message = message
    }
}