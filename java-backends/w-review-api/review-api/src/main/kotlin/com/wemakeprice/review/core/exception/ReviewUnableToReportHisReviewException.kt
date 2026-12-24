package com.wemakeprice.review.core.exception

import com.wemakeprice.review.core.ResponseCode

class ReviewUnableToReportHisReviewException() : ReviewExceptionAbstract(ResponseCode.UNABLE_TO_REPORT_HIS_REVIEW) {
    constructor(message: String) : this() {
        super.message = message
    }
}