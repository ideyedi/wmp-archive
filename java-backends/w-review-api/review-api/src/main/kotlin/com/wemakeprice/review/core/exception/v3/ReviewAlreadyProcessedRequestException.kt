package com.wemakeprice.review.core.exception.v3

import com.wemakeprice.review.core.ResponseCode
import com.wemakeprice.review.core.exception.ReviewExceptionAbstract

class ReviewAlreadyProcessedRequestException()  : ReviewExceptionAbstract(ResponseCode.ALREADY_PROCESSED_REQUEST) {
    constructor(message: String) : this() {
        super.message = message
    }
}