package com.wemakeprice.review.api.review.v3.dto

import com.fasterxml.jackson.annotation.JsonInclude
import com.wemakeprice.review.api.attachfile.dto.Vod
import com.wemakeprice.review.dao.mongo.entity.Image
import com.wemakeprice.review.dao.wmp_review.entity.TbReviewAttachFile
import com.wemakeprice.review.enums.AttachType
import java.math.BigInteger

@JsonInclude(JsonInclude.Include.NON_NULL)
data class SortedReviewImageSns(
        var attachSeq: BigInteger,
        var sortNo: Long,
        var uri: String,
        var width: Long,
        var height: Long,
        var attachType: String,
        var vod: Vod?
) {
    companion object {
        fun makeFromTbReviewAttachFile(tbReviewAttachFile: TbReviewAttachFile): SortedReviewImageSns =
                SortedReviewImageSns(
                        attachSeq = tbReviewAttachFile.attachSeq!!,
                        sortNo = tbReviewAttachFile.sortNo,
                        uri = if (tbReviewAttachFile.attachType == AttachType.VOD.name) {
                            tbReviewAttachFile.thumbMobileUrl
                        } else {
                            tbReviewAttachFile.attachUrl
                        },
                        width = tbReviewAttachFile.attachWidth,
                        height = tbReviewAttachFile.attachHeight,
                        attachType = tbReviewAttachFile.attachType,
                        vod = if (tbReviewAttachFile.attachType == AttachType.VOD.name) {
                            Vod(tbReviewAttachFile.attachUrl, tbReviewAttachFile.vodDuration ?: 0)
                        } else {
                            null
                        }
                )

        fun fromEpReviewImages(epReviewImages: List<Image>?): List<SortedReviewImageSns> =
                epReviewImages?.mapIndexed { index, image ->
                    SortedReviewImageSns(
                            attachSeq = BigInteger.ZERO,
                            sortNo = index.toLong(),
                            uri = image.cdnImageLink,
                            width = image.width.toLong(),
                            height = image.height.toLong(),
                            attachType = AttachType.IMG.name,
                            vod = null
                    )
                } ?: listOf()
    }
}