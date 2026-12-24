package com.wemakeprice.review.core.exception

import com.wemakeprice.review.core.ResponseCode

class ReviewExposingNotFoundReviewException() : ReviewExceptionAbstract(ResponseCode.NOT_FOUND_REVIEW_EXPOSING) {
    constructor(message: String) : this() {
        super.message = message
    }
}