package com.wemakeprice.review.event

import com.wemakeprice.review.api.user.v4.UserFollowService
import com.wemakeprice.review.api.user.v4.UserServiceV4
import com.wemakeprice.review.common.constants.UserFollowLatestReadFlag
import com.wemakeprice.review.dao.wmp_review.entity.TbReview
import org.springframework.context.ApplicationEvent
import org.springframework.context.event.EventListener
import org.springframework.stereotype.Component

class SaveReviewEvent(source: TbReview): ApplicationEvent(source)

@Component
class ReviewEventHandler(
        private val userFollowService: UserFollowService,
        private val userServiceV4: UserServiceV4
) {
    @EventListener
    fun putUserFollowLatestUnRead(event: SaveReviewEvent) {
        val tbReview = event.source as TbReview
        if (tbReview.attachCount > 0 || tbReview.attachVodCount > 0) {
            userFollowService.updateLatestReadFlag(null, tbReview.reviewMId, UserFollowLatestReadFlag.UNREAD)
        }
    }

    @EventListener
    fun putHasNewByMId(event: SaveReviewEvent) {
        val tbReview = event.source as TbReview
        userServiceV4.putHasNewByMId(tbReview.reviewMId)
    }
}