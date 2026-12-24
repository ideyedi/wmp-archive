package com.wemakeprice.review.dao.mongo.entity

import org.springframework.data.mongodb.core.mapping.Document
import org.springframework.data.mongodb.core.mapping.Field
import java.util.*

/**
 * 스키마 https://internal.example.com/pages/viewpage.action?pageId=232051383
 */
@Document(collection = "ep_review")
data class EpReview(
        @Field(value = "pipe_id")
        var pipeId: String?,

        @Field(value = "review_id")
        var reviewId: String,

        @Field(value = "product_id")
        var productId: String,

        @Field(value = "mall_review_id")
        var mallReviewId: String,

        @Field(value = "mall_name")
        var mallName: String,

        @Field(value = "mall_id")
        var mallId: String,

        @Field(value = "store_pid")
        var epProductNo: String,

        @Field(value = "content")
        var content: String,

        @Field(value = "store_user_id")
        var storeUserId: String,

        @Field(value = "product_satisfy_level")
        var productSatisfyLevel: Int,

        @Field(value = "review_link")
        var reviewLink: String,

        @Field(value = "registered_date")
        var registeredTime: Date,

        @Field(value = "images")
        var images: List<Image>? = listOf(),

        @Field(value = "_is_deleted")
        var isDeleted: Boolean
)

data class ScoreCount(
        //score
        var _id: Int,
        var count: Int
)

data class EpImage(
        @Field(value = "status")
        var status: String,

        @Field(value = "width")
        var width: Int,

        @Field(value = "height")
        var height: Int,

        @Field(value = "image_link")
        var imageLink: String
)

data class Image(
        @Field(value = "cdn_image_link")
        var cdnImageLink: String,

        @Field(value = "width")
        var width: Int,

        @Field(value = "height")
        var height: Int
)