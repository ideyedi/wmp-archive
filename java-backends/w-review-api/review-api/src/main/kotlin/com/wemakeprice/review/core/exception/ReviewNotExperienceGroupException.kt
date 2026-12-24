package com.wemakeprice.review.core.exception

import com.wemakeprice.review.core.ResponseCode

class ReviewNotExperienceGroupException() : ReviewExceptionAbstract(ResponseCode.NOT_EXPERIENCE_GROUP) {
    constructor(message: String) : this() {
        super.message = message
    }
}