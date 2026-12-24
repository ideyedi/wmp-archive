package com.wemakeprice.review.core.exception.v4

import com.wemakeprice.review.core.ResponseCode
import com.wemakeprice.review.core.exception.ReviewExceptionAbstract

class ReviewCanNotFollowMyselfException() : ReviewExceptionAbstract(ResponseCode.CAN_NOT_FOLLOW_MYSELF) {
    constructor(message: String) : this() {
        super.message = message
    }
}