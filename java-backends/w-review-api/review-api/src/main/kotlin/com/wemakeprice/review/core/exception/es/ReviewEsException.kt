package com.wemakeprice.review.core.exception.es

import com.wemakeprice.review.core.ResponseCode
import com.wemakeprice.review.core.exception.ReviewExceptionAbstract

class ReviewEsException() :
    ReviewExceptionAbstract(ResponseCode.FAIL_ES_RECOMMEND_FAIL_EXCEPTION) {
    constructor(message: String) : this() {
        super.message = message
    }
}