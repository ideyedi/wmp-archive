package com.wemakeprice.review.core.exception

import com.wemakeprice.review.core.ResponseCode

class ReviewUndefinedConstantException() : ReviewExceptionAbstract(ResponseCode.UNDEFINED_CONSTANT) {
    constructor(message: String) : this() {
        super.message = message
    }
}