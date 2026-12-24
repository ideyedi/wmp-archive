package com.wemakeprice.review.core.exception.v4

import com.wemakeprice.review.core.ResponseCode
import com.wemakeprice.review.core.exception.ReviewExceptionAbstract

class ReviewRecommendUserInfoNotExistException() : ReviewExceptionAbstract(ResponseCode.NOT_FOUND_RECOMMEND_USER) {
    constructor(message: String) : this() {
        super.message = message
    }
}