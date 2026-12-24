package com.wemakeprice.review.api.channel

import com.wemakeprice.review.api.app.v4.dto.AppChannelMainResponse
import com.wemakeprice.review.api.topic.v4.TopicServiceV4
import com.wemakeprice.review.api.topic.v4.TopicVodFeedService
import com.wemakeprice.review.api.topic.v4.dto.FilterChipType
import com.wemakeprice.review.api.user.v3.UserSnsService
import com.wemakeprice.review.api.user.v4.UserFollowService
import com.wemakeprice.review.api.user.v4.UserServiceV4
import com.wemakeprice.review.common.CommonService
import com.wemakeprice.review.config.db.WmpReviewDbConfiguration
import com.wemakeprice.review.lib.ImageCdnRouteUtil
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Propagation
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDate

@Transactional(
        transactionManager = WmpReviewDbConfiguration.TRANSACTION_MANAGER,
        propagation = Propagation.REQUIRED,
        readOnly = true
)
@Service
class ChannelService(
        private val commonService: CommonService,
        private val topicServiceV4: TopicServiceV4,
        private val userServiceV4: UserServiceV4,
        private val userSnsService: UserSnsService,
        private val userFollowService: UserFollowService,
        private val topicVodFeedService: TopicVodFeedService,
        private val imageCdnRouteUtil: ImageCdnRouteUtil
) {
    fun getChannelMain(
            headerMId: Long,
            topicCd: Long,
            lastReviewSeq: Long,
            limit: Long,
            filterChipType: FilterChipType,
            photoReviewOnly: Boolean,
            isApp: Boolean
    ): AppChannelMainResponse {
        val firstReviewSeq = commonService.getReviewSeqByRegDate(LocalDate.now().minusMonths(2))?.toLong()

        return AppChannelMainResponse(
                isApp = isApp,
                hasNewMine = userServiceV4.getHasNewByMId(headerMId),
                profileImageUri = if (headerMId > 0) {
                    userSnsService.getTbUser(headerMId)?.profileImageUri?.let {
                        imageCdnRouteUtil.getCdnProfileImage(it, 0)
                    }
                } else null,
                followings = userFollowService.getChannelFollowings(headerMId, firstReviewSeq, true),
                topics = topicServiceV4.getTopicsForChannel(headerMId),
                topicVodFeedList = topicVodFeedService.getChannelVodFeedList(isApp,
                                                                             headerMId,
                                                                             filterChipType,
                                                                             topicCd.toBigInteger()),
                topicFeedList = topicServiceV4.getTopicFeedListByLastSeq(headerMId,
                                                                         topicCd,
                                                                         lastReviewSeq,
                                                                         limit,
                                                                         filterChipType,
                                                                         photoReviewOnly,
                                                                         isApp)
        )
    }
}