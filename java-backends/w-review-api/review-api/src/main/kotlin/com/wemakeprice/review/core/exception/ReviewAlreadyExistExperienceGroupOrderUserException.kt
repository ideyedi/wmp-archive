package com.wemakeprice.review.core.exception

import com.wemakeprice.review.core.ResponseCode

class ReviewAlreadyExistExperienceGroupOrderUserException() : ReviewExceptionAbstract(ResponseCode.ALREADY_EXIST_EXPERIENCE_GROUP_ORDER_USER) {
    constructor(message: String) : this() {
        super.message = message
    }
}