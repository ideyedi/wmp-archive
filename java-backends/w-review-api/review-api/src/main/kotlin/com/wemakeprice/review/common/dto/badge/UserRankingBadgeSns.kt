package com.wemakeprice.review.common.dto.badge

import com.wemakeprice.review.core.exception.ReviewNotValidRangeException
import com.wemakeprice.review.lib.BadgeUtil

data class UserRankingBadgeSns (
    override var badgeName: String = "userRankingBadge",
    override var type: BadgeActionType = BadgeActionType.HTML,
    override var uri: String = "",
    override var width: Int = 102,
    override var height: Int = 28
) : SortedBadge {
    constructor(ranking: Long) : this(
        uri = BadgeUtil.getUserSnsRankingBadge(ranking)
            ?: throw ReviewNotValidRangeException()
    ) {
        width = when (ranking) {
            1L           -> 96
            in 2..3      -> 100
            4L           -> 104
            in 5..9      -> 102
            10L          -> 112
            in 11..50    -> 118
            in 51..100   -> 128
            in 101..500  -> 134
            in 501..1000 -> 144
            else         -> 102
        }
    }
}