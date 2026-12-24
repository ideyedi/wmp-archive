package com.wemakeprice.review.core.exception

import com.wemakeprice.review.core.ResponseCode

class ReviewNotValidRangeException() : ReviewExceptionAbstract(ResponseCode.NOT_VALID_RANGE) {
    constructor(message: String) : this() {
        super.message = message
    }
}