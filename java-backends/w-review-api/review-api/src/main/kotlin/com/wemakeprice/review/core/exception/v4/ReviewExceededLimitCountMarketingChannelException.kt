package com.wemakeprice.review.core.exception.v4

import com.wemakeprice.review.core.ResponseCode
import com.wemakeprice.review.core.exception.ReviewExceptionAbstract

class ReviewExceededLimitCountMarketingChannelException() : ReviewExceptionAbstract(ResponseCode.EXCEEDED_LIMIT_COUNT_MARKETING_CHANNEL) {
    constructor(message: String) : this() {
        super.message = message
    }
}