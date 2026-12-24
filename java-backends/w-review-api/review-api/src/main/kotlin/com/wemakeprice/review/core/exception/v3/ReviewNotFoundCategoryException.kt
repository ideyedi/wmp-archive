package com.wemakeprice.review.core.exception.v3

import com.wemakeprice.review.core.ResponseCode
import com.wemakeprice.review.core.exception.ReviewExceptionAbstract

class ReviewNotFoundCategoryException() : ReviewExceptionAbstract(ResponseCode.NOT_FOUND_CATEGORY) {
    constructor(message: String) : this() {
        super.message = message
    }
}