package com.wemakeprice.review.core.exception

import com.wemakeprice.review.core.ResponseCode

class ReviewSurveyQuestionInvalidInputType() : ReviewExceptionAbstract(ResponseCode.INVALID_SURVEY_INPUT_TYPE) {
    constructor(message: String) : this() {
        super.message = message
    }
}