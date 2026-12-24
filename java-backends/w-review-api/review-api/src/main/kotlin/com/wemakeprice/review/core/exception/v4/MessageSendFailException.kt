package com.wemakeprice.review.core.exception.v4

import com.wemakeprice.review.core.ResponseCode
import com.wemakeprice.review.core.exception.ReviewExceptionAbstract

class MessageSendFailException() : ReviewExceptionAbstract(ResponseCode.POST_FOLLOW_RECOMMEND_FAIL_EXCEPTION) {
    constructor(message: String) : this() {
        super.message = message
    }
}