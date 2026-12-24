package com.wemakeprice.review.core.exception

import com.wemakeprice.review.core.ResponseCode

class ReviewNotAllowedMixQuestionException() : ReviewExceptionAbstract(ResponseCode.NOT_ALLOWED_MIX_QUESTION) {
    constructor(message: String) : this() {
        super.message = message
    }
}