package com.wemakeprice.review.core.exception

import com.wemakeprice.review.core.ResponseCode

class ReviewNeedInvalidateException() : ReviewExceptionAbstract(ResponseCode.NEED_INVALIDATE) {
    constructor(message: String) : this() {
        super.message = message
    }
}