package com.wemakeprice.review.core.exception

import com.wemakeprice.review.core.ResponseCode

class ReviewNotAvailableInspection() : ReviewExceptionAbstract(ResponseCode.NOT_AVAILABLE_INSPECTION) {
    constructor(message: String) : this() {
        super.message = message
    }
}