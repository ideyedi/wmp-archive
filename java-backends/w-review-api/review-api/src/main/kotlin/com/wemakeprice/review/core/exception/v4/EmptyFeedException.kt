package com.wemakeprice.review.core.exception.v4

import com.wemakeprice.review.core.exception.ReviewExceptionAbstract

class EmptyFeedException() : ReviewExceptionAbstract(com.wemakeprice.review.core.ResponseCode.NOT_EMPTY_FEED) {
    constructor(message: String) : this() {
        super.message = message
    }
}