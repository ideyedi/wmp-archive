package com.wemakeprice.review.core.exception

import com.wemakeprice.review.core.ResponseCode

class ReviewNotValidReviewLengthException() : ReviewExceptionAbstract(ResponseCode.NOT_VALID_REVIEW_LENGTH) {
    constructor(message: String) : this() {
        super.message = message
    }
}