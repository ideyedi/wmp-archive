package com.wemakeprice.review.core.exception

import com.wemakeprice.review.core.ResponseCode

class ReviewVodUploadImageFailException() : ReviewExceptionAbstract(ResponseCode.VOD_UPLOAD_IMAGE_FAIL_EXCEPTION) {
    constructor(message: String) : this() {
        super.message = message
    }
}