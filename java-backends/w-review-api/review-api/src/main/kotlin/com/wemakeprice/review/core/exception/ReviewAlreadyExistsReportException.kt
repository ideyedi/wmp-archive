package com.wemakeprice.review.core.exception

import com.wemakeprice.review.core.ResponseCode

class ReviewAlreadyExistsReportException(): ReviewExceptionAbstract(ResponseCode.ALREADY_EXISTS_REPORT) {
    constructor(message: String) : this() {
        super.message = message
    }
}