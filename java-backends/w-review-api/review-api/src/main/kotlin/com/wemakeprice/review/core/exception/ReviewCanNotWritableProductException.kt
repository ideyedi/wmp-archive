package com.wemakeprice.review.core.exception

import com.wemakeprice.review.core.ResponseCode

class ReviewCanNotWritableProductException() : ReviewExceptionAbstract(ResponseCode.CAN_NOT_WRITABLE_PRODUCT) {
    constructor(message: String) : this() {
        super.message = message
    }
}