package com.wemakeprice.review.core.exception

import com.wemakeprice.review.core.ResponseCode

class ReviewIndelibleReviewByExperienceGroupException() : ReviewExceptionAbstract(ResponseCode.INDELIBLE_REVIEW_BY_EXPERIENCE_GROUP) {
    constructor(message: String) : this() {
        super.message = message
    }
}