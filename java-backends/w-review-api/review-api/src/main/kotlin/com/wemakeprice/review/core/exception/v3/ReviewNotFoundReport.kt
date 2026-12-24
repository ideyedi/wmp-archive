package com.wemakeprice.review.core.exception.v3

import com.wemakeprice.review.core.ResponseCode
import com.wemakeprice.review.core.exception.ReviewExceptionAbstract

class ReviewNotFoundReport() : ReviewExceptionAbstract(ResponseCode.NOT_FOUND_REVIEW_REPORT) {
    constructor(message: String) : this() {
        super.message = message
    }
}