package com.wemakeprice.review.core.exception

import com.wemakeprice.review.core.ResponseCode

class ReviewNotValidReviewSnsLengthException() : ReviewExceptionAbstract(ResponseCode.NOT_VALID_REVIEW_LENGTH_SNS) {
    constructor(message: String) : this() {
        super.message = message
    }
}