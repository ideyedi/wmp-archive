package com.wemakeprice.review.core.exception.v4

import com.wemakeprice.review.core.ResponseCode
import com.wemakeprice.review.core.exception.ReviewExceptionAbstract

class ReviewExceededLimitCountRecommendStoreException() : ReviewExceptionAbstract(ResponseCode.EXCEEDED_LIMIT_COUNT_RECOMMEND_STORE) {
    constructor(message: String) : this() {
        super.message = message
    }
}