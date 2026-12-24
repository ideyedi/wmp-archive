package com.wemakeprice.review.api.review.dto

import com.wemakeprice.review.dao.wmp_review.entity.TbReviewAttachFile
import java.math.BigInteger

data class SortedReviewImage(
        var attachSeq: BigInteger,
        var sortNo: Long,
        var uri: String,
        var width: Long,
        var height: Long
) {
    companion object {
        fun makeFromTbReviewAttachFile(tbReviewAttachFile: TbReviewAttachFile): SortedReviewImage =
                SortedReviewImage(
                        attachSeq = tbReviewAttachFile.attachSeq!!,
                        sortNo = tbReviewAttachFile.sortNo,
                        uri = tbReviewAttachFile.attachUrl,
                        width = tbReviewAttachFile.attachWidth,
                        height = tbReviewAttachFile.attachHeight
                )
    }
}