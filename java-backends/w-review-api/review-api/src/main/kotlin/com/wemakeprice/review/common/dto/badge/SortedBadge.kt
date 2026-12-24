package com.wemakeprice.review.common.dto.badge

interface SortedBadge {
    var badgeName: String
    var type: BadgeActionType
    var uri: String
    var width: Int
    var height: Int
}