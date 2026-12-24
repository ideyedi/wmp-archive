package com.wemakeprice.review.api.review.v4.dto

import com.wemakeprice.review.enums.YnFlag
import java.io.Serializable
import java.math.BigInteger
import java.util.*

data class ReviewV4(
        var reviewSeq: BigInteger = BigInteger.ZERO,
        var productNo: BigInteger = BigInteger.ZERO,
        var orderOptNo: BigInteger? = null,
        var productName: String = "",
        var optionName: String = "",
        var dcateCd: Long = 0,
        var mId: Long = 0,
        var satisfaction: Int = 0,
        var review10Content: String = "",
        var review20Content: String? = null,
        var helpfulCount: Long = 0,
        var replyCount: Long = 0,
        var reviewDate: Date = Date(),
        var profileImageUri: String? = null,
        var nickname: String = "",
        var userStatus: String = "",
        var blindYn: String = YnFlag.Const.N,
        var isAdult: Boolean = false,
        var isExposeReview: Boolean = true,
        var latestRead: Boolean = false,
        var priority: Int = 0

) : Serializable {
    companion object {
        val serialVersionUID = -2517851941873251698L;
    }

    fun getContent() =
            if (review20Content.isNullOrEmpty()) {
                review10Content
            } else {
                review20Content!!
            }
}