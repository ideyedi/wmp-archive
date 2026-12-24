package com.wemakeprice.review.core.exception

import com.wemakeprice.review.core.ResponseCode
import org.springframework.http.HttpStatus

abstract class ReviewExceptionAbstract(
        reviewResponse: ResponseCode
) : RuntimeException() {
    var httpStatus: HttpStatus = reviewResponse.httpStatus
    var code: Int = reviewResponse.code
    override var message: String = reviewResponse.message

    fun addPreMessage(message: String) {
        this.message = message + this.message
    }

    fun addPostMessage(message: String) {
        this.message += message
    }
}