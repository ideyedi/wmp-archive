package com.wemakeprice.review.core.exception.v4

import com.wemakeprice.review.core.ResponseCode
import com.wemakeprice.review.core.exception.ReviewExceptionAbstract

class ReviewCanNotFollowAnymoreException() : ReviewExceptionAbstract(ResponseCode.CAN_NOT_FOLLOW_ANYMORE) {
    constructor(message: String) : this() {
        super.message = message
    }
}