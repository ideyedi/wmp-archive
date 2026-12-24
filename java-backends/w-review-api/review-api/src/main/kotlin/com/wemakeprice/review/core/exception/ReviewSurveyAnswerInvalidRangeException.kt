package com.wemakeprice.review.core.exception

import com.wemakeprice.review.core.ResponseCode

class ReviewSurveyAnswerInvalidRangeException() : ReviewExceptionAbstract(ResponseCode.INVALID_SURVEY_ANSWER_RANGE) {
    constructor(message: String) : this() {
        super.message = message
    }
}