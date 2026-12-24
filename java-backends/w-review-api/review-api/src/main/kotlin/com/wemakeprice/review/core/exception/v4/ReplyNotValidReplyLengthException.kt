package com.wemakeprice.review.core.exception.v4

import com.wemakeprice.review.core.ResponseCode
import com.wemakeprice.review.core.exception.ReviewExceptionAbstract

class ReplyNotValidReplyLengthException() : ReviewExceptionAbstract(ResponseCode.NOT_VALID_REPLY_LENGTH) {
    constructor(message: String) : this() {
        super.message = message
    }
}