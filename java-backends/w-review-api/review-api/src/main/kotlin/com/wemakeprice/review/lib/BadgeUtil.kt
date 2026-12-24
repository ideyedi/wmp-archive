package com.wemakeprice.review.lib

object BadgeUtil {
    fun getUserRankingForWeb(ranking: Long) = getUserRanking(ranking)?.let { "top${it}" }

    fun getUserRankingBadgeType1(ranking: Long) =
            getUserRanking(ranking)?.let {
                "http://internal.example.com/images/resources_v2/mobile/app/review/reviewer_type1_top${it}.png"
            }

    fun getUserRankingBadgeType2(ranking: Long) =
            getUserRanking(ranking)?.let {
                "http://internal.example.com/images/resources_v2/mobile/app/review/reviewer_type2_top${it}.png"
            }

    fun getUserSnsRankingBadge(ranking: Long) =
            getUserRanking(ranking)?.let{
                "https://internal.example.com/images/resources_v2/mobile/app/review/reviewer_top_${it}.png"
            }


    private fun getUserRanking(ranking: Long) =
            when (ranking) {
                in 1..10     -> {
                    ranking
                }
                in 11..50    -> {
                    50
                }
                in 51..100   -> {
                    100
                }
                in 101..500  -> {
                    500
                }
                in 501..1000 -> {
                    1000
                }
                else         -> {
                    null
                }
            }
}