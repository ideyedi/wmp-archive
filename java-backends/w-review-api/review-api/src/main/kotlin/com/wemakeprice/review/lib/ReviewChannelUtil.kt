package com.wemakeprice.review.lib

import com.wemakeprice.review.enums.OrderType
import com.wemakeprice.review.enums.ReviewChannel

object ReviewChannelUtil {
    fun getReviewChannelByOrderType(orderType: String?) = ReviewChannel.fromSource(OrderType.from(orderType))?.name ?: orderType!!
}
