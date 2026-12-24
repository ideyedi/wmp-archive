package com.wemakeprice.review.core.exception

import com.wemakeprice.review.core.ResponseCode

class ReviewNotRegisteredImageException() : ReviewExceptionAbstract(ResponseCode.NOT_REGISTERED_IMAGE) {
    constructor(message: String) : this() {
        super.message = message
    }
}