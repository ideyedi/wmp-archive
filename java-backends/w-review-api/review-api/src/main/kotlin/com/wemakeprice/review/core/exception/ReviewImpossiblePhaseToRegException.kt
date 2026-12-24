package com.wemakeprice.review.core.exception

import com.wemakeprice.review.core.ResponseCode

class ReviewImpossiblePhaseToRegException() : ReviewExceptionAbstract(ResponseCode.IMPOSSIBLE_PHASE_TO_REG) {
    constructor(message: String) : this() {
        super.message = message
    }
}