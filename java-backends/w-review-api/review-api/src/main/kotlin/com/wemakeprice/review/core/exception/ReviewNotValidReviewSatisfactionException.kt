package com.wemakeprice.review.core.exception

import com.wemakeprice.review.core.ResponseCode

class ReviewNotValidReviewSatisfactionException() :
        ReviewExceptionAbstract(ResponseCode.NOT_VALID_REVIEW_SATISFACTION) {
    constructor(message: String) : this() {
        super.message = message
    }
}