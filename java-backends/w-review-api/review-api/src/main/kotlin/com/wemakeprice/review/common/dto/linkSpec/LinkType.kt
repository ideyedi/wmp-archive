package com.wemakeprice.review.common.dto.linkSpec

import com.wemakeprice.review.common.enums.ApiLinkType

interface LinkType {
    val type: ApiLinkType
    var value: String
    var imgUrl: String?
}