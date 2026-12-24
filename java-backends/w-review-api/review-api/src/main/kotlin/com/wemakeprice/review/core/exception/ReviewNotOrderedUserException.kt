package com.wemakeprice.review.core.exception

import com.wemakeprice.review.core.ResponseCode

class ReviewNotOrderedUserException() : ReviewExceptionAbstract(ResponseCode.NOT_ORDERED_USER) {
    constructor(message: String) : this() {
        super.message = message
    }
}