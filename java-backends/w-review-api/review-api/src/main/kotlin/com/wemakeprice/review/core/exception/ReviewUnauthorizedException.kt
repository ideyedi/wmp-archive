package com.wemakeprice.review.core.exception

import com.wemakeprice.review.core.ResponseCode

class ReviewUnauthorizedException() : ReviewExceptionAbstract(ResponseCode.UNAUTHORIZED_EXCEPTION) {
    constructor(message: String) : this() {
        super.message = message
    }
}