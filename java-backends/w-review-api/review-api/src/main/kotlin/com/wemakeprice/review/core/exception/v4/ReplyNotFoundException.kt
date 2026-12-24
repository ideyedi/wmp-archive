package com.wemakeprice.review.core.exception.v4

import com.wemakeprice.review.core.exception.ReviewExceptionAbstract

class ReplyNotFoundException() : ReviewExceptionAbstract(com.wemakeprice.review.core.ResponseCode.NOT_FOUND_REPLY) {
    constructor(message: String) : this() {
        super.message = message
    }
}