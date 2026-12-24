package com.wemakeprice.review.core.exception

import com.wemakeprice.review.core.ResponseCode

class ReviewNotFoundReviewProductException() : ReviewExceptionAbstract(ResponseCode.NOT_FOUND_REVIEW_PRODUCT) {
    constructor(message: String) : this() {
        super.message = message
    }
}