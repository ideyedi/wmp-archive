package com.wemakeprice.review.core.exception

import com.wemakeprice.review.core.ResponseCode

class ReviewHaveNotRequireParameterException() : ReviewExceptionAbstract(ResponseCode.HAVE_NOT_REQUIRE_PARAMETER) {
    constructor(message: String) : this() {
        super.message = message
    }
}