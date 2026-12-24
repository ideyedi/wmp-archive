package com.wemakeprice.review.common

import com.wemakeprice.review.api.product.dto.PhotoReviewImageForProductDto
import com.wemakeprice.review.dao.wmp_review.entity.custom.PhotoReviewImageForProduct
import com.wemakeprice.review.lib.ImageCdnRouteUtil
import com.wemakeprice.review.lib.StringUtil
import org.springframework.stereotype.Component

@Component
class ReviewImageDtoConverter(
        private val imageCdnRouteUtil: ImageCdnRouteUtil
) {
    fun convertImageUri(photoReviewImages: List<PhotoReviewImageForProduct>): List<PhotoReviewImageForProductDto> =
            photoReviewImages.mapIndexed { index, it ->
                PhotoReviewImageForProductDto(
                        attachSeq = it.attachSeq,
                        reviewSeq = it.reviewSeq,
                        profileImageUri = imageCdnRouteUtil.getCdnProfileImage(it.profileImageUri, index),
                        userName = StringUtil.checkOverNickName(it.userName),
                        uri = imageCdnRouteUtil.getCdnReviewImage(it.uri, index),
                        width = it.width,
                        height = it.height,
                        mId = it.mId,
                        isMine = it.isMine,
                        isWithdraw = it.isWithdraw
                )
            }
}