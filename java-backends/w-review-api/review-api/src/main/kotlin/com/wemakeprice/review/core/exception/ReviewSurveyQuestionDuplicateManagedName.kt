package com.wemakeprice.review.core.exception

import com.wemakeprice.review.core.ResponseCode

class ReviewSurveyQuestionDuplicateManagedName() : ReviewExceptionAbstract(ResponseCode.DUPLICATE_QUESTION_MANAGED_NAME) {
    constructor(message: String) : this() {
        super.message = message
    }
}