package com.wemakeprice.review.core.exception

import com.wemakeprice.review.core.ResponseCode

class ReviewImageUploadFailException() : ReviewExceptionAbstract(ResponseCode.IMAGE_UPLOAD_FAIL_EXCEPTION) {
    constructor(message: String) : this() {
        super.message = message
    }
}