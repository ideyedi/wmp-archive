package com.wemakeprice.review.core.exception

import com.wemakeprice.review.core.ResponseCode

class ReviewRegisterFailException() : ReviewExceptionAbstract(ResponseCode.POST_REVIEW_FAIL_EXCEPTION) {
    constructor(message: String) : this() {
        super.message = message
    }
}