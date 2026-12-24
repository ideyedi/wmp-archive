package com.wemakeprice.review.api.admin.stat

import com.wemakeprice.review.dao.wmp_review.entity.TbReviewStatWeekly
import com.wemakeprice.review.lib.toDate

object StatWeeklyObjectCreator {
    val getTbReviewStatWeekly
        get() = TbReviewStatWeekly(
                aggStartDate = "2020-09-21".toDate(),
                aggEndDate = "2020-09-27".toDate(),
                reviewTargetCount = 1076031,
                totalReviewCount = 37058,
                totalAttachCount = 8987,
                attachedReviewCount = 6360,
                char200ReviewCount = 1057,
                char200photo1ReviewCount = 763,
                char200photo2ReviewCount = 510,
                avgScore = 5.8F,
                avgAttachCount = 0.24F,
                avgContentLength = 42.67F,
                helpfulCount = 2246,
                unhelpfulCount = 466,
                helpfulReviewCount = 8545,
                unhelpfulReviewCount = 5154,
                moreHelpfulReviewCount = 8105,
                helpfulYnClickUserCount = 9370,
                exposeNameRate = 0.0000791F,
                nicknameRate = 0.0008828F,
                avgReviewLeadDate = 53.38F,
                regDt = "2020-09-22 01:01:07".toDate(),
                chgDt = "2020-09-24 01:01:05".toDate(),
                totalAttachVodCount = 0,
                vodAttachedReviewCount = 0,
                avgAttachVodCount = 0F
        )
}