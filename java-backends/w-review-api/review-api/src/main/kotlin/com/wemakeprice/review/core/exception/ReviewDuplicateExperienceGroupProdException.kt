package com.wemakeprice.review.core.exception

import com.wemakeprice.review.core.ResponseCode

class ReviewDuplicateExperienceGroupProdException() : ReviewExceptionAbstract(ResponseCode.DUPLICATE_EXPERIENCE_GROUP_PROD) {
    constructor(message: String) : this() {
        super.message = message
    }
}