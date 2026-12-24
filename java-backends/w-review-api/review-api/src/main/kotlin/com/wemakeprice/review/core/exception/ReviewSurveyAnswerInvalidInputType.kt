package com.wemakeprice.review.core.exception

import com.wemakeprice.review.core.ResponseCode

class ReviewSurveyAnswerInvalidInputType() : ReviewExceptionAbstract(ResponseCode.INVALID_SURVEY_ANSWER_INPUT_TYPE) {
    constructor(message: String) : this() {
        super.message = message
    }
}