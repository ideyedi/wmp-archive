package com.wemakeprice.review.core.exception

import com.wemakeprice.review.core.ResponseCode

class ReviewInvalidPartnerException() : ReviewExceptionAbstract(ResponseCode.INVALID_PARTNER) {
    constructor(message: String) : this() {
        super.message = message
    }
}