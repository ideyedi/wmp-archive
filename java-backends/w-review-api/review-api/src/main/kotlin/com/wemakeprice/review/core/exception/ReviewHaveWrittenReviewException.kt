package com.wemakeprice.review.core.exception

import com.wemakeprice.review.core.ResponseCode

class ReviewHaveWrittenReviewException() : ReviewExceptionAbstract(ResponseCode.HAVE_WRITTEN_REVIEW) {
    constructor(message: String) : this() {
        super.message = message
    }
}