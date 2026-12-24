package com.wemakeprice.review.core.exception

import com.wemakeprice.review.core.ResponseCode

class ReviewTypeMismatchException() : ReviewExceptionAbstract(ResponseCode.TYPE_MISMATCH_EXCEPTION) {
    constructor(message: String) : this() {
        super.message = message
    }
}