package com.wemakeprice.review.core.exception.v4

import com.wemakeprice.review.core.exception.ReviewExceptionAbstract

class ReplyNotWrittenUserException() :
        ReviewExceptionAbstract(com.wemakeprice.review.core.ResponseCode.NOT_WRITTEN_REPLY) {
    constructor(message: String) : this() {
        super.message = message
    }
}