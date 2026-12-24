package com.wemakeprice.review.core.exception

import com.wemakeprice.review.core.ResponseCode

class ReviewAfterAutoSelectionManuallyAddExperienceGroupUserException() :
        ReviewExceptionAbstract(ResponseCode.AFTER_AUTO_SELECTION_MANUALLY_ADD_EXPERIENCE_GROUP_USER) {
    constructor(message: String) : this() {
        super.message = message
    }
}