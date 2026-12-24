package com.wemakeprice.review.core.exception.v4

import com.wemakeprice.review.core.ResponseCode
import com.wemakeprice.review.core.exception.ReviewExceptionAbstract

class FeedNotFoundException() : ReviewExceptionAbstract(ResponseCode.NOT_FOUND_FEED) {
    constructor(message: String) : this() {
        super.message = message
    }
}