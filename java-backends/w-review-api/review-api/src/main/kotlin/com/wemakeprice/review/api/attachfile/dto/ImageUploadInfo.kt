package com.wemakeprice.review.api.attachfile.dto

data class ImageUploadInfo(
        val uploadImageKey: String,
        val uploadImageValue: String,
        val uploadResourceKey: String,
        val uploadPath: String,
        val uploadUniqKey: String = ""
)