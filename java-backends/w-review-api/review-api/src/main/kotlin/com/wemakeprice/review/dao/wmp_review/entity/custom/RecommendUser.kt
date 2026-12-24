package com.wemakeprice.review.dao.wmp_review.entity.custom

interface RecommendUser {
    val mId: Long
    val priority: Int
    val nickname: String
    val profileImageUri: String
    val hasNew: Int
}
