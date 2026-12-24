package com.wemakeprice.review.core.exception

import com.wemakeprice.review.core.ResponseCode

class ReviewNotFoundProductException() : ReviewExceptionAbstract(ResponseCode.NOT_FOUND_PRODUCT) {
    constructor(message: String) : this() {
        super.message = message
    }
}