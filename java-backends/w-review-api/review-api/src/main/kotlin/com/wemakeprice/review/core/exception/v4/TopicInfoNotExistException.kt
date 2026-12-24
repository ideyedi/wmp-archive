package com.wemakeprice.review.core.exception.v4

import com.wemakeprice.review.core.ResponseCode
import com.wemakeprice.review.core.exception.ReviewExceptionAbstract

class TopicInfoNotExistException() : ReviewExceptionAbstract(ResponseCode.NOT_FOUND_CHANNEL_TOPIC) {
    constructor(message: String) : this() {
        super.message = message
    }

}
