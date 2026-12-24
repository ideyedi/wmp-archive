package com.wemakeprice.review.core.exception

import com.wemakeprice.review.core.ResponseCode

class ReviewNotWrittenUserException() : ReviewExceptionAbstract(ResponseCode.NOT_WRITTEN_USER) {
    constructor(message: String) : this() {
        super.message = message
    }
}