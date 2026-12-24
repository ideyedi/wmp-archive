package com.wemakeprice.review.api.topic.v4

import com.wemakeprice.review.api.review.v4.dto.ChannelAttachedReviewParam
import com.wemakeprice.review.api.review.v4.dto.ReviewV4
import com.wemakeprice.review.api.topic.v4.dto.FilterChipType
import com.wemakeprice.review.api.topic.v4.dto.TopicFeedResponse
import com.wemakeprice.review.api.topic.v4.dto.TopicVodFeedList
import com.wemakeprice.review.common.ReviewDtoConverter
import com.wemakeprice.review.config.db.WmpReviewDbConfiguration
import com.wemakeprice.review.dao.wmp_review.mapper.ReviewSlaveMapperKt
import com.wemakeprice.review.enums.AttachType
import com.wemakeprice.review.lib.ValidatorUtil
import com.wemakeprice.review.lib.toDate
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Propagation
import org.springframework.transaction.annotation.Transactional
import java.math.BigInteger
import java.time.LocalDateTime

@Transactional(
        transactionManager = WmpReviewDbConfiguration.TRANSACTION_MANAGER,
        propagation = Propagation.REQUIRED,
        readOnly = true
)
@Service
class TopicVodFeedService(
        private val reviewSlaveMapperKt: ReviewSlaveMapperKt,
        private val validatorUtil: ValidatorUtil,
        private val reviewDtoConverter: ReviewDtoConverter
) {
    private val channelRecommendLimit = 6
    private val channelReviewsLimit = 20

    fun getChannelVodFeedList(isApp: Boolean = true,
                              headerMId: Long,
                              chipType: FilterChipType,
                              chipCd: BigInteger
    ): TopicVodFeedList<TopicFeedResponse> {

        val reviews = when (chipType) {
            FilterChipType.CATEGORY -> {
                validatorUtil.validateGcateCdOrThrowException(chipCd.toLong())
                getChannelAttachedFeedListByGcateCd(chipCd, headerMId)
            }
            else                    -> {   // ALL, WMP_REVIEW, TOPIC
                if (chipType == FilterChipType.TOPIC) {
                    validatorUtil.validateTopicSeqOrThrowException(chipCd)
                }
                getChannelAttachedFeedList(chipType, chipCd, headerMId)

            }
        }.take(channelReviewsLimit)

        return reviewDtoConverter.convertEntityToDtoV4(isApp, false, true, headerMId, reviews).let {
            TopicVodFeedList(
                    topicFeedsCount = it.size.toLong(),
                    topicFeeds = it
            )
        }
    }

    private fun getChannelAttachedFeedListByGcateCd(chipCd: BigInteger, headerMId: Long): List<ReviewV4> {

        val recommendReviews = reviewSlaveMapperKt.selectRecommendAttachedReviews(
                ChannelAttachedReviewParam(
                        filterChipType = FilterChipType.CATEGORY.name,
                        filterChipCd = chipCd,
                        limit = channelRecommendLimit,
                        isRecommend = true,
                        loginMId = headerMId
                ))
        val reviews = reviewSlaveMapperKt.selectAttachedReviewsByGcateCd(
                ChannelAttachedReviewParam(
                        attachType = AttachType.Const.VOD,
                        filterChipType = FilterChipType.CATEGORY.name,
                        filterChipCd = chipCd,
                        limit = channelReviewsLimit,
                        isRecommend = false,
                        loginMId = headerMId,
                        recommendReviews = recommendReviews.map(ReviewV4::reviewSeq)
                )
        ).toMutableList()

        var myReview = emptyList<ReviewV4>()

        if (headerMId > 0) {
            myReview = reviewSlaveMapperKt.selectAttachedReviewsByGcateCd(
                    ChannelAttachedReviewParam(
                            attachType = AttachType.Const.VOD,
                            filterChipType = FilterChipType.CATEGORY.name,
                            filterChipCd = chipCd,
                            limit = 1,
                            isRecommend = false,
                            loginMId = headerMId,
                            regDateTime = LocalDateTime.now().minusDays(1).toDate(),
                            isMine = true
                    )).takeIf { it.isNotEmpty() && !recommendReviews.contains(it[0]) } ?: emptyList()
        }
        
        if ((myReview.size + recommendReviews.size + reviews.size) < channelReviewsLimit) {
            // more reviews attached with IMG
            reviewSlaveMapperKt.selectAttachedReviewsByGcateCd(
                    ChannelAttachedReviewParam(
                            attachType = AttachType.Const.IMG,
                            filterChipType = FilterChipType.CATEGORY.name,
                            filterChipCd = chipCd,
                            limit = channelReviewsLimit,
                            isRecommend = false,
                            loginMId = headerMId,
                            recommendReviews = recommendReviews.map(ReviewV4::reviewSeq)
                    )
            ).also {
                reviews.addAll(it)
            }
        }
        return myReview + recommendReviews + reviews
    }

    private fun getChannelAttachedFeedList(chipType: FilterChipType,
                                           chipCd: BigInteger,
                                           headerMId: Long
    ): List<ReviewV4> {
        val recommendReviews = reviewSlaveMapperKt.selectRecommendAttachedReviews(
                ChannelAttachedReviewParam(
                        filterChipType = chipType.name,
                        filterChipCd = chipCd,
                        limit = channelRecommendLimit,
                        isRecommend = true,
                        loginMId = headerMId
                )
        )
        val reviews = reviewSlaveMapperKt.selectAttachedReviews(
                ChannelAttachedReviewParam(
                        attachType = AttachType.Const.VOD,
                        filterChipType = chipType.name,
                        filterChipCd = chipCd,
                        limit = channelReviewsLimit,
                        isRecommend = false,
                        loginMId = headerMId,
                        recommendReviews = recommendReviews.map(ReviewV4::reviewSeq)
                )
        ).toMutableList()

        var myReview = emptyList<ReviewV4>()

        if (headerMId > 0) {
            myReview = reviewSlaveMapperKt.selectAttachedReviews(
                    ChannelAttachedReviewParam(
                            attachType = AttachType.Const.VOD,
                            filterChipType = chipType.name,
                            filterChipCd = chipCd,
                            limit = 1,
                            isRecommend = false,
                            loginMId = headerMId,
                            regDateTime = LocalDateTime.now().minusDays(1).toDate(),
                            isMine = true
                    )
            ).takeIf { it.isNotEmpty() && !recommendReviews.contains(it[0]) } ?: emptyList()
        }

        if ((myReview.size + recommendReviews.size + reviews.size) < channelReviewsLimit) {
            // more reviews attached with IMG
            reviewSlaveMapperKt.selectAttachedReviews(
                    ChannelAttachedReviewParam(
                            attachType = AttachType.Const.IMG,
                            filterChipType = chipType.name,
                            filterChipCd = chipCd,
                            limit = channelReviewsLimit,
                            isRecommend = false,
                            loginMId = headerMId,
                            recommendReviews = recommendReviews.map(ReviewV4::reviewSeq)
                    )
            ).also {
                reviews.addAll(it)
            }
        }
        return myReview + recommendReviews + reviews
    }
}