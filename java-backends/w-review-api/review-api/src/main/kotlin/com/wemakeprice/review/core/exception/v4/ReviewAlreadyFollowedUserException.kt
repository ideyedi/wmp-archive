package com.wemakeprice.review.core.exception.v4

import com.wemakeprice.review.core.ResponseCode
import com.wemakeprice.review.core.exception.ReviewExceptionAbstract

class ReviewAlreadyFollowedUserException() : ReviewExceptionAbstract(ResponseCode.ALREADY_FOLLOWED_USER) {
    constructor(message: String) : this() {
        super.message = message
    }
}