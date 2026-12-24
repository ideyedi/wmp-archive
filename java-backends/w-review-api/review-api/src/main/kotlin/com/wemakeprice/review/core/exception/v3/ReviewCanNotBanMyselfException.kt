package com.wemakeprice.review.core.exception.v3

import com.wemakeprice.review.core.ResponseCode
import com.wemakeprice.review.core.exception.ReviewExceptionAbstract

class ReviewCanNotBanMyselfException() : ReviewExceptionAbstract(ResponseCode.CAN_NOT_BAN_MYSELF) {
    constructor(message: String) : this() {
        super.message = message
    }
}