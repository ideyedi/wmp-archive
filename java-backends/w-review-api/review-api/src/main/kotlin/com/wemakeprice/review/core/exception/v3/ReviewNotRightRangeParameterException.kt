package com.wemakeprice.review.core.exception.v3

import com.wemakeprice.review.core.ResponseCode
import com.wemakeprice.review.core.exception.ReviewExceptionAbstract

class ReviewNotRightRangeParameterException() : ReviewExceptionAbstract(ResponseCode.NOT_RIGHT_RANGE_PARAMETER) {
    constructor(message: String) : this() {
        super.message = message
    }
}