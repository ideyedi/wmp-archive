package com.wemakeprice.review.core.exception

import com.wemakeprice.review.core.ResponseCode

class ReviewInvalidReviewException() : ReviewExceptionAbstract(ResponseCode.INVALID_URL) {
    constructor(message: String) : this() {
        super.message = message
    }
}