package com.wemakeprice.review.core.exception

import com.wemakeprice.review.core.ResponseCode

class ReviewThereIsNoPhaseToRegException() : ReviewExceptionAbstract(ResponseCode.THERE_IS_NO_PHASE_TO_REG) {
    constructor(message: String) : this() {
        super.message = message
    }
}