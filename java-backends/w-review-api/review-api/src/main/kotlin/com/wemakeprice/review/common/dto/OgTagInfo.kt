package com.wemakeprice.review.common.dto

import com.wemakeprice.review.dao.wmp_review.entity.TbOgTagMeta

data class OgTagInfo(
        val uri: String = "",
        var imageUri: String = "",
        var title: String = "",
        var description: String = ""
) {
    companion object {
        fun fromTbOgTagMeta(tbOgTagMeta: TbOgTagMeta?) =
                OgTagInfo(
                        uri = tbOgTagMeta?.uri ?: "",
                        imageUri = tbOgTagMeta?.image ?: "",
                        title = tbOgTagMeta?.title ?: "",
                        description = tbOgTagMeta?.description ?: ""
                )
    }
}