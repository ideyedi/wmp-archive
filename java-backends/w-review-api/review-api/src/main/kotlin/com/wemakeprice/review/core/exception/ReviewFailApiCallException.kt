package com.wemakeprice.review.core.exception

import com.wemakeprice.review.core.ResponseCode

class ReviewFailApiCallException() : ReviewExceptionAbstract(ResponseCode.FAIL_API_CALL_EXCEPTION) {
    constructor(message: String) : this() {
        super.message = message
    }
}