package com.wemakeprice.review.common

import com.wemakeprice.review.common.constants.ProfileImage
import com.wemakeprice.review.common.constants.Review20Image
import com.wemakeprice.review.core.ResponseCode
import com.wemakeprice.review.core.exception.ReviewExceptionAbstract
import java.math.BigInteger
import java.util.*
import kotlin.test.assertEquals

object ReviewUtil {
    private const val prodImageUrlPrefix = "https://internal.example.com/wmp-product"

    private fun getRoutedReviewDomain(index: Int) = "https://review-dev0${index}.internal.example.com"

    fun getProdImageUrlByProdNo(prodNo: BigInteger, suffix: String): String {
        prodNo.toString().also { prodNoStr ->
            return StringJoiner("/")
                    .add(prodImageUrlPrefix)
                    .add(prodNoStr.subSequence(prodNoStr.lastIndex, prodNoStr.lastIndex + 1))
                    .add(prodNoStr.subSequence(prodNoStr.lastIndex - 3, prodNoStr.lastIndex))
                    .add(prodNoStr)
                    .add(prodNoStr)
                    .toString().plus(suffix)
        }
    }

    fun getRoutedProfileImageUrl(suffix: String, index: Int): String =
            with(StringJoiner("/")) {
                add(getRoutedReviewDomain(index))
                add(ProfileImage.URI_PREFIX)
                add(suffix)
            }.toString()

    fun getRoutedReviewImageUrl(suffix: String, index: Int): String =
            with(StringJoiner("/")) {
                add(getRoutedReviewDomain(index))
                add(Review20Image.URI_PREFIX)
                add(suffix)
            }.toString()

    fun exceptionEquals(responseCode: ResponseCode, e: ReviewExceptionAbstract) {
        assertEquals(responseCode.httpStatus, e.httpStatus)
        assertEquals(responseCode.code, e.code)
        assertEquals(responseCode.message, e.message)
    }
}