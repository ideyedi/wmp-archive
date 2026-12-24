package com.wemakeprice.review.dao.wmp_review.mapper

import com.wemakeprice.review.api.config.db.annotation.SlaveConnection
import com.wemakeprice.review.api.review.v4.dto.*
import com.wemakeprice.review.api.topic.v4.dto.FilterChip
import com.wemakeprice.review.api.topic.v4.dto.UserFilterChipParam
import org.apache.ibatis.annotations.Param
import java.math.BigInteger
import java.time.LocalDateTime

@SlaveConnection
interface ReviewSlaveMapperKt {
    fun selectChannelReviewList(channelReviewParam: ChannelReviewParam): List<ReviewV4>
    fun selectChannelTopicReviewList(topicReviewParam: TopicReviewParam): List<ReviewV4>
    fun selectChannelCategoryReviewList(categoryReviewParam: CategoryReviewParam): List<ReviewV4>
    fun searchByReviewSeqV4(reviewSeq: BigInteger): ReviewV4?
    fun selectReviewDetail(@Param("reviewSeq") reviewSeq: Long, @Param("mId") mId: Long): ReviewV4?

    fun selectRecommendCategoryReviewList(categoryReviewParam: CategoryReviewParam): List<ReviewV4>
    fun selectRecommendReviewList(channelReviewParam: ChannelReviewParam): List<ReviewV4>

    fun selectTopicsByChannelReviews(@Param("mId") mId: Long): List<FilterChip>
    fun selectTopicsByUserReviews(param: UserFilterChipParam): List<FilterChip>

    // 동영상 토픽 리스트
    fun selectAttachedReviews(channelAttachedReviewParam: ChannelAttachedReviewParam): List<ReviewV4>
    fun selectRecommendAttachedReviews(channelAttachedReviewParam: ChannelAttachedReviewParam): List<ReviewV4>
    fun selectAttachedReviewsByGcateCd(channelAttachedReviewParam: ChannelAttachedReviewParam): List<ReviewV4>
    fun selectRecentReviewsOfFollowingsByMId(@Param("loginMId") loginMId: Long,
                                             @Param("firstReviewSeq") firstReviewSeq: Long?,
                                             @Param("limit") limit: Int
    ): List<ReviewV4>

    fun selectRecentReviewsOfRecommendUser(@Param("loginMId") loginMId: Long,
                                           @Param("currentDateTime") currentDateTime: LocalDateTime,
                                           @Param("exceptUsers") exceptUsers: List<Long>?
    ): List<ReviewV4>
}
