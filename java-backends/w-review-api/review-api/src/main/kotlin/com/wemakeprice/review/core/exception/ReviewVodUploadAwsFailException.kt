package com.wemakeprice.review.core.exception

import com.wemakeprice.review.core.ResponseCode

class ReviewVodUploadAwsFailException() : ReviewExceptionAbstract(ResponseCode.VOD_UPLOAD_AWS_FAIL_EXCEPTION) {
    constructor(message: String) : this() {
        super.message = message
    }
}