package com.wemakeprice.review.core.exception

import com.wemakeprice.review.core.ResponseCode

class ReviewExistUserNameException() : ReviewExceptionAbstract(ResponseCode.EXIST_USER_NAME) {
    constructor(message: String) : this() {
        super.message = message
    }
}