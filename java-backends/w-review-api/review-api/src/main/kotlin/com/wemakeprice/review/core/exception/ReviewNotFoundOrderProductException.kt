package com.wemakeprice.review.core.exception

import com.wemakeprice.review.core.ResponseCode

class ReviewNotFoundOrderProductException() : ReviewExceptionAbstract(ResponseCode.NOT_FOUND_ORDER_PRODUCT) {
    constructor(message: String) : this() {
        super.message = message
    }
}