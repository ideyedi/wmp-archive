package com.wemakeprice.review.core.exception.v3

import com.wemakeprice.review.core.exception.ReviewExceptionAbstract

class ReviewCanNotWritableProductSnsException() :
        ReviewExceptionAbstract(com.wemakeprice.review.core.ResponseCode.CAN_NOT_WRITABLE_PRODUCT_SNS) {
    constructor(message: String) : this() {
        super.message = message
    }
}