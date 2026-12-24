package com.wemakeprice.review.core.exception.v4

import com.wemakeprice.review.core.ResponseCode
import com.wemakeprice.review.core.exception.ReviewExceptionAbstract

class ReviewNotFoundFollowingUserException() : ReviewExceptionAbstract(ResponseCode.NOT_FOUND_FOLLOWING_USER) {
    constructor(message: String) : this() {
        super.message = message
    }
}