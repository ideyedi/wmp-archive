package com.wemakeprice.review.core.exception

import com.wemakeprice.review.core.ResponseCode

class ReviewNotFoundPhaseException() : ReviewExceptionAbstract(ResponseCode.NOT_FOUND_PHASE) {
    constructor(message: String) : this() {
        super.message = message
    }
}