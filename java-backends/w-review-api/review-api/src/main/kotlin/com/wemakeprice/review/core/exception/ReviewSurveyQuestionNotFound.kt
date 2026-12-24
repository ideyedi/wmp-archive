package com.wemakeprice.review.core.exception

import com.wemakeprice.review.core.ResponseCode

class ReviewSurveyQuestionNotFound() : ReviewExceptionAbstract(ResponseCode.NOT_FOUND_SURVEY_QUESTION) {
    constructor(message: String) : this() {
        super.message = message
    }
}