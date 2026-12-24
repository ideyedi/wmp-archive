package com.wemakeprice.review.core.exception.v4

import com.wemakeprice.review.core.ResponseCode
import com.wemakeprice.review.core.exception.ReviewExceptionAbstract

class ReviewAdminValidationException() : ReviewExceptionAbstract(ResponseCode.NOT_FOUND_CHANNEL_TOPIC) {
    constructor(message: String) : this() {
        super.message = message
    }

    constructor(reviewResponse: ResponseCode) : this() {
        super.httpStatus = reviewResponse.httpStatus
        super.code = reviewResponse.code
        super.message = reviewResponse.message
    }
}