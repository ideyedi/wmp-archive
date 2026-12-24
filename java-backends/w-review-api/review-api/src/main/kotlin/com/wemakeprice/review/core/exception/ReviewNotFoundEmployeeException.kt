package com.wemakeprice.review.core.exception

import com.wemakeprice.review.core.ResponseCode

class ReviewNotFoundEmployeeException() : ReviewExceptionAbstract(ResponseCode.NOT_FOUND_EMPLOYEE) {

    constructor(message: String) : this() {
        super.message = message
    }
}