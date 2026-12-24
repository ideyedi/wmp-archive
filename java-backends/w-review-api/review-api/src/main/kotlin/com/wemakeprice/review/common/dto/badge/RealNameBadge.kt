package com.wemakeprice.review.common.dto.badge

data class RealNameBadge(
        override var badgeName: String = "realNameBadge",
        override var type: BadgeActionType = BadgeActionType.HTML,
        override var uri: String = "http://internal.example.com/images/resources_v2/mobile/app/review/reviewer_real_name.png",
        override var width: Int = 110,
        override var height: Int = 36
) : SortedBadge