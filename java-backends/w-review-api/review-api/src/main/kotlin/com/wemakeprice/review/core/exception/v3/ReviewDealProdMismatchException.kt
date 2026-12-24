package com.wemakeprice.review.core.exception.v3

import com.wemakeprice.review.core.exception.ReviewExceptionAbstract

class ReviewDealProdMismatchException() :
        ReviewExceptionAbstract(com.wemakeprice.review.core.ResponseCode.REVIEW_DEAL_PROD_MISMATCH) {
    constructor(message: String) : this() {
        super.message = message
    }
}