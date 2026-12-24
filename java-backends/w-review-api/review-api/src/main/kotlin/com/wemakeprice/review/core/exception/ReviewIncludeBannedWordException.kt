package com.wemakeprice.review.core.exception

import com.wemakeprice.review.core.ResponseCode

class ReviewIncludeBannedWordException() : ReviewExceptionAbstract(ResponseCode.INCLUDE_BANNED_WORD) {
    constructor(message: String) : this() {
        super.message = message
    }
}