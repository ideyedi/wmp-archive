package com.wemakeprice.review.core.exception.v3

import com.wemakeprice.review.core.ResponseCode
import com.wemakeprice.review.core.exception.ReviewExceptionAbstract

class ReviewNotFoundBanException() : ReviewExceptionAbstract(ResponseCode.NOT_FOUND_REVIEW_BAN) {
    constructor(message: String) : this() {
        super.message = message
    }
}