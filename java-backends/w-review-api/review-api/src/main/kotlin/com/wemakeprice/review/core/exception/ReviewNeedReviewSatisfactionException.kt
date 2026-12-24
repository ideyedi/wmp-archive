package com.wemakeprice.review.core.exception

import com.wemakeprice.review.core.ResponseCode

class ReviewNeedReviewSatisfactionException() : ReviewExceptionAbstract(ResponseCode.NEED_REVIEW_SATISFACTION) {
    constructor(message: String) : this() {
        super.message = message
    }
}