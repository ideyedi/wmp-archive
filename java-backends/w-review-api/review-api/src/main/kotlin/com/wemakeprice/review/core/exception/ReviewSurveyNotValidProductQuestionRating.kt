package com.wemakeprice.review.core.exception

import com.wemakeprice.review.core.ResponseCode

class ReviewSurveyNotValidProductQuestionRating() :
        ReviewExceptionAbstract(ResponseCode.NOT_VALID_PRODUCT_QUESTION_RATING) {
    constructor(message: String) : this() {
        super.message = message
    }
}