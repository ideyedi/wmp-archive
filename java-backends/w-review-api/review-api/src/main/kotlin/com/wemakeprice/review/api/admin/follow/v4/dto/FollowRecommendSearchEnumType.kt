package com.wemakeprice.review.api.admin.follow.v4.dto

enum class FollowRecommendSearchEnumType(val code: String) {
    MID("MID"),
    NICKNAME("NICKNAME");

    companion object {
        fun getFollowRecommendSearchEnumType(code: String): String? =
                FollowRecommendSearchEnumType.values().find { it.code == code }.toString()
    }
}