package com.wemakeprice.review.core.exception

import com.wemakeprice.review.core.ResponseCode

class ReviewNotFoundReviewException() : ReviewExceptionAbstract(ResponseCode.NOT_FOUND_REVIEW) {
    constructor(message: String) : this() {
        super.message = message
    }
}