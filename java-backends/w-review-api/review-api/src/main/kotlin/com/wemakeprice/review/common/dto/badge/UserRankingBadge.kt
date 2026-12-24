package com.wemakeprice.review.common.dto.badge

import com.wemakeprice.review.core.exception.ReviewNotValidRangeException
import com.wemakeprice.review.lib.BadgeUtil

data class UserRankingBadge(
        override var badgeName: String = "userRankingBadge",
        override var type: BadgeActionType = BadgeActionType.HTML,
        override var uri: String = "",
        override var width: Int = 110,
        override var height: Int = 36
) : SortedBadge {
    constructor(ranking: Long) : this(
            uri = BadgeUtil.getUserRankingBadgeType1(ranking)
                  ?: throw ReviewNotValidRangeException()
    ) {
        if (listOf<Long>(1, 2, 3).contains(ranking)) {
            width = 40
            height = 40
        }
    }
}