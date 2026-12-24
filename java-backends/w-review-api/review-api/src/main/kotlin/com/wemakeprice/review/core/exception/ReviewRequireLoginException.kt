package com.wemakeprice.review.core.exception

import com.wemakeprice.review.core.ResponseCode

class ReviewRequireLoginException : ReviewExceptionAbstract(ResponseCode.REQUIRE_LOGIN)