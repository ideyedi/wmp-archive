package com.wemakeprice.review.core.exception

import com.wemakeprice.review.core.ResponseCode

class ReviewSurveyAnswerRequiredException() : ReviewExceptionAbstract(ResponseCode.SURVEY_ANSWER_REQUIRED) {
    constructor(message: String) : this() {
        super.message = message
    }
}