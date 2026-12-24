package com.wemakeprice.review.core.exception

import com.wemakeprice.review.core.ResponseCode

class ReviewNotAvailableSpecialCharacterException() : ReviewExceptionAbstract(ResponseCode.NOT_AVAILABLE_SPECIAL_CHARACTER) {
    constructor(message: String) : this() {
        super.message = message
    }
}