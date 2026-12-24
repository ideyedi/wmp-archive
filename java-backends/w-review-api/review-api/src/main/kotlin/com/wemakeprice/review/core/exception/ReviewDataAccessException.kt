package com.wemakeprice.review.core.exception

import com.wemakeprice.review.core.ResponseCode

class ReviewDataAccessException() : ReviewExceptionAbstract(ResponseCode.DATA_ACCESS_EXCEPTION) {
    constructor(message: String) : this() {
        super.message = message
    }
}
