package com.wemakeprice.review.core.exception

import com.wemakeprice.review.core.ResponseCode

class ReviewUpdateFailException() : ReviewExceptionAbstract(ResponseCode.PUT_REVIEW_FAIL_EXCEPTION) {
    constructor(message: String) : this() {
        super.message = message
    }
}