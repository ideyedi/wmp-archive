package com.wemakeprice.review.common

import com.wemakeprice.green.web.client.model.ResponseObject

class ResourceConverter {
    companion object {
        fun <T> toResponseObject(data: T): ResponseObject<T>? =
                ResponseObject<T>().apply {
                    this.data = data
                }
    }
}