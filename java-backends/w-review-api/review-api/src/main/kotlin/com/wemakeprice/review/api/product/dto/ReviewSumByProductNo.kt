package com.wemakeprice.review.api.product.dto

interface ReviewSumByProductNo {
    val reviewCount: Long
    val attachFile: Long
    val shipSatisfaction: Long
    val orderSatisfaction: Long
    val totalSatisfaction: Long
    val totalScore: Float
    val attachVodFile: Long
}