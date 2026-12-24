package com.wemakeprice.review

import com.wemakeprice.review.dao.mongo.entity.EpReview
import com.wemakeprice.review.dao.mongo.entity.Image
import java.util.*

object DefaultEpReviewCreator {
    val getEpReview
        get() = EpReview(
                pipeId = null,
                reviewId = "7b642019e64309ac86c866061e7ede7e",
                content = "가겨에 비해서 저렴하고    너무 따뜻할꺼 같아요~~",
                reviewLink = "http://www.shinsegaetvshopping.com/display/detail/20024637",
                mallId = "4",
                mallReviewId = "1608185",
                productId = "1234",
                registeredTime = Date(),
                productSatisfyLevel = 5,
                storeUserId = "h*5*8*",
                mallName = "testMall",
                epProductNo = "testStorePid",
                images = listOf(),
                isDeleted = false

        )

    val getImage
        get() = Image(
                cdnImageLink = "http://epReviewImages~~",
                width = 100,
                height = 100
        )
}