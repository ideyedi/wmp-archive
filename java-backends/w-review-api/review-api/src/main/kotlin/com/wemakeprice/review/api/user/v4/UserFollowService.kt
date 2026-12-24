package com.wemakeprice.review.api.user.v4

import com.wemakeprice.review.api.review.v4.dto.ReviewV4
import com.wemakeprice.review.api.user.v4.dto.UserChannelFollow
import com.wemakeprice.review.common.CommonService
import com.wemakeprice.review.common.ReviewDtoConverter
import com.wemakeprice.review.common.constants.UserFollowLatestReadFlag
import com.wemakeprice.review.common.dto.DefaultResponse
import com.wemakeprice.review.config.db.WmpReviewDbConfiguration
import com.wemakeprice.review.dao.wmp_review.mapper.ReviewSlaveMapperKt
import com.wemakeprice.review.dao.wmp_review.repository.TbUserFollowRepository
import com.wemakeprice.review.lib.ReviewCryptoUtil
import com.wemakeprice.review.lib.toDate
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Propagation
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDate
import java.time.LocalDateTime

@Transactional(
        transactionManager = WmpReviewDbConfiguration.TRANSACTION_MANAGER,
        propagation = Propagation.REQUIRED,
        readOnly = true
)
@Service
class UserFollowService(
        private val commonService: CommonService,
        private val reviewSlaveMapperKt: ReviewSlaveMapperKt,
        private val reviewDtoConverter: ReviewDtoConverter,
        private val tbUserFollowRepository: TbUserFollowRepository
) {
    private val recommendUsersLimit = 6
    private val channelFollowingsLimit = 20

    fun getChannelFollowings(headerMId: Long, isApp: Boolean = true): List<UserChannelFollow> {
        val firstReviewSeq = commonService.getReviewSeqByRegDate(LocalDate.now().minusMonths(2))?.toLong()

        return getChannelFollowings(headerMId, firstReviewSeq, isApp)
    }

    fun getChannelFollowings(headerMId: Long, firstReviewSeq: Long?, isApp: Boolean = true): List<UserChannelFollow> {
        var userFollowings: List<ReviewV4> =
                reviewSlaveMapperKt.selectRecentReviewsOfFollowingsByMId(headerMId,
                                                                         firstReviewSeq,
                                                                         channelFollowingsLimit)

        val recommendUsers: List<ReviewV4> = reviewSlaveMapperKt.selectRecentReviewsOfRecommendUser(
                headerMId, LocalDateTime.now(), userFollowings.takeIf { it.isNotEmpty() }?.map { it.mId })
                .let {
                    getRecommendChannelFollowings(it)
                }.also {
                    userFollowings = userFollowings.take(channelFollowingsLimit - it.size)
                }

        val feedsMap = reviewDtoConverter.convertEntityToDtoV4(
                isApp,
                isMine = false,
                isChannelMain = true,
                mId = headerMId,
                reviews = (recommendUsers + userFollowings))
                .associateBy({ it.mId }, { it })

        return recommendUsers.map {
            UserChannelFollow(mId = it.mId, hasNew = !it.latestRead, isRecommend = true)
        }.plus(userFollowings.map {
            UserChannelFollow(mId = it.mId, hasNew = !it.latestRead, isRecommend = false)
        }).onEach {
            it.feed = feedsMap[it.mId]
        }
    }

    /**
     * 추천 사용자 필터링
     * 1. 전시 순서 구좌별 랜덤 추출
     * 2. 중복 제거
     * 3. 최대 6개까지
     */
    private fun getRecommendChannelFollowings(recommendUsers: List<ReviewV4>): List<ReviewV4> =
            recommendUsers.groupBy(ReviewV4::priority).values.map {
                it.shuffled()[0]
            }.distinctBy {
                it.mId
            }.take(recommendUsersLimit)

    @Transactional
    fun updateLatestReadFlag(mId: Long?, followMId: Long, updateLatestReadFlag: Int): Int {
        return tbUserFollowRepository.updateLatestReadByMIdAndMIdFollow(mId,
                                                                        followMId,
                                                                        updateLatestReadFlag,
                                                                        LocalDateTime.now().toDate())
    }

    @Transactional
    fun putLatestRead(headerMId: Long?, encryptedFollowMId: String): DefaultResponse {
        val followMId = ReviewCryptoUtil.decrypt(encryptedFollowMId).toLong()
        val affectedCount = updateLatestReadFlag(headerMId, followMId, UserFollowLatestReadFlag.READ)

        return DefaultResponse(isSuccess = affectedCount > 0)
    }
}