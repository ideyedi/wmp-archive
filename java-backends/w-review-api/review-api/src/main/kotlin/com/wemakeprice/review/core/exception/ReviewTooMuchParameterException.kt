package com.wemakeprice.review.core.exception

import com.wemakeprice.review.core.ResponseCode

class ReviewTooMuchParameterException() : ReviewExceptionAbstract(ResponseCode.TOO_MUCH_PARAMETER) {
    constructor(message: String) : this() {
        super.message = message
    }
}