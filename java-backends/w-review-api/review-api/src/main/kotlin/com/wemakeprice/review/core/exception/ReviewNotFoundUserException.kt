package com.wemakeprice.review.core.exception

import com.wemakeprice.review.core.ResponseCode

class ReviewNotFoundUserException() : ReviewExceptionAbstract(ResponseCode.NOT_FOUND_USER) {
    constructor(message: String) : this() {
        super.message = message
    }
}