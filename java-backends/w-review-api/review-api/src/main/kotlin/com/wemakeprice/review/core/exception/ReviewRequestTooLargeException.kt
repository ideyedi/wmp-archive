package com.wemakeprice.review.core.exception

import com.wemakeprice.review.core.ResponseCode

class ReviewRequestTooLargeException() : ReviewExceptionAbstract(ResponseCode.REQUEST_TOO_LARGE) {
    constructor(message: String) : this() {
        super.message = message
    }
}