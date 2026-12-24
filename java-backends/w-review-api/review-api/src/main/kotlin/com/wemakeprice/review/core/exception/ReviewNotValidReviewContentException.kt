package com.wemakeprice.review.core.exception

import com.wemakeprice.review.core.ResponseCode

class ReviewNotValidReviewContentException() : ReviewExceptionAbstract(ResponseCode.NOT_VALID_REVIEW_CONTENT) {
    constructor(message: String) : this() {
        super.message = message
    }
}