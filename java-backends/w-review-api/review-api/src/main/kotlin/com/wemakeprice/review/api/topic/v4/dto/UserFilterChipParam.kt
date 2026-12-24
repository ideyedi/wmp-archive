package com.wemakeprice.review.api.topic.v4.dto

import com.wemakeprice.review.common.constants.TopicConstant

data class UserFilterChipParam(
        var mId: Long = 0L,
        var isMine: Boolean,

        var wmpReviewChipType: FilterChipType = FilterChipType.WMP_REVIEW,
        var wmpReviewChipCd: Long = TopicConstant.WEMAKEPRICE_REVIEW_TOPIC_CD,
        var wmpReviewChipNm: String = TopicConstant.WEMAKEPRICE_REVIEW_TOPIC_NM
)