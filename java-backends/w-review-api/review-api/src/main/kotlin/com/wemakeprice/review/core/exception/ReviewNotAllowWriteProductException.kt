package com.wemakeprice.review.core.exception

import com.wemakeprice.review.core.ResponseCode

class ReviewNotAllowWriteProductException() : ReviewExceptionAbstract(ResponseCode.NOT_ALLOW_WRITE_PRODUCT) {
    constructor(message: String) : this() {
        super.message = message
    }
}