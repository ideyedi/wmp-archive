package com.wemakeprice.review.core.exception

import com.wemakeprice.review.core.ResponseCode

class ReviewAlreadyExistPhaseUser() : ReviewExceptionAbstract(ResponseCode.ALREADY_EXIST_PHASE_USER) {
    constructor(message: String) : this() {
        super.message = message
    }
}