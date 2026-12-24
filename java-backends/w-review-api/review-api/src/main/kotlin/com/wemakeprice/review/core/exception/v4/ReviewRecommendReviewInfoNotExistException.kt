package com.wemakeprice.review.core.exception.v4

import com.wemakeprice.review.core.ResponseCode
import com.wemakeprice.review.core.exception.ReviewExceptionAbstract

class ReviewRecommendReviewInfoNotExistException() : ReviewExceptionAbstract(ResponseCode.NOT_FOUND_RECOMMEND_REVIEW) {
    constructor(message: String) : this() {
        super.message = message
    }
}