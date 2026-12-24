package com.wemakeprice.review.core.exception.v3

import com.wemakeprice.review.core.ResponseCode
import com.wemakeprice.review.core.exception.ReviewExceptionAbstract

class ReviewNotAccessibleProfileException() : ReviewExceptionAbstract(ResponseCode.NOT_ACCESSIBLE_PROFILE) {
    constructor(message: String) : this() {
        super.message = message
    }
}