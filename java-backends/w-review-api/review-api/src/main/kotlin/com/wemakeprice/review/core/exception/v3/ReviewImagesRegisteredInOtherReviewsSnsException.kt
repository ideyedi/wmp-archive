package com.wemakeprice.review.core.exception.v3

import com.wemakeprice.review.core.ResponseCode
import com.wemakeprice.review.core.exception.ReviewExceptionAbstract

class ReviewImagesRegisteredInOtherReviewsSnsException() :
        ReviewExceptionAbstract(ResponseCode.IMAGES_REGISTERED_IN_OTHER_REVIEWS_SNS) {
    constructor(message: String) : this() {
        super.message = message
    }
}