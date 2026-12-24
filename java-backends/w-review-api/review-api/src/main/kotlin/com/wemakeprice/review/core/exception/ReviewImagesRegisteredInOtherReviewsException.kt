package com.wemakeprice.review.core.exception

import com.wemakeprice.review.core.ResponseCode

class ReviewImagesRegisteredInOtherReviewsException() : ReviewExceptionAbstract(ResponseCode.IMAGES_REGISTERED_IN_OTHER_REVIEWS) {
    constructor(message: String) : this() {
        super.message = message
    }
}