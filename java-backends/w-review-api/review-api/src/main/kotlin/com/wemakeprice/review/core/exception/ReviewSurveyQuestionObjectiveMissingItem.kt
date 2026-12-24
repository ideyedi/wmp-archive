package com.wemakeprice.review.core.exception

import com.wemakeprice.review.core.ResponseCode

class ReviewSurveyQuestionObjectiveMissingItem() : ReviewExceptionAbstract(ResponseCode.QUESTION_OBJECTIVE_MISSING_ITEM) {
    constructor(message: String) : this() {
        super.message = message
    }
}