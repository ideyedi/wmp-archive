package com.wemakeprice.review.core.exception.v3

import com.wemakeprice.review.core.ResponseCode
import com.wemakeprice.review.core.exception.ReviewExceptionAbstract

class ReviewAlreadyReportCanceled() : ReviewExceptionAbstract(ResponseCode.ALREADY_REVIEW_REPORT_CANCELED) {
    constructor(message: String) : this() {
        super.message = message
    }
}