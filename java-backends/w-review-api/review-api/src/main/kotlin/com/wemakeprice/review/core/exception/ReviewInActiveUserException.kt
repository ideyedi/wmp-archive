package com.wemakeprice.review.core.exception

import com.wemakeprice.review.core.ResponseCode

class ReviewInActiveUserException(): ReviewExceptionAbstract(ResponseCode.INACTIVE_USER) {
    constructor(message: String) : this() {
        super.message = message
    }
}