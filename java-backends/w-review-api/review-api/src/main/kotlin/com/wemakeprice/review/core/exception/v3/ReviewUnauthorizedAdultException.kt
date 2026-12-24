package com.wemakeprice.review.core.exception.v3

import com.wemakeprice.review.core.ResponseCode
import com.wemakeprice.review.core.exception.ReviewExceptionAbstract

class ReviewUnauthorizedAdultException() : ReviewExceptionAbstract(ResponseCode.UNAUTHORIZED_ADULT) {
    constructor(message: String) : this() {
        super.message = message
    }
}