package com.wemakeprice.review.dao.wmp_review.mapper

import com.wemakeprice.review.api.config.db.annotation.SlaveConnection
import com.wemakeprice.review.api.review.v4.dto.ReviewV4
import com.wemakeprice.review.api.user.v4.dto.FollowUser
import com.wemakeprice.review.api.user.v4.dto.UserFollowParam
import com.wemakeprice.review.api.user.v4.dto.UserReviewParam

@SlaveConnection
interface UserSlaveMapper {
    fun countUserReviewForAll(userReviewParam: UserReviewParam): Long
    fun countUserReviewForWmpReview(userReviewParam: UserReviewParam): Long
    fun countUserReviewForCategory(userReviewParam: UserReviewParam): Long
    fun countUserReviewForTopic(userReviewParam: UserReviewParam): Long
    fun searchUserReviewByLastReviewSeqForAll(userReviewParam: UserReviewParam): List<ReviewV4>
    fun searchUserReviewByLastReviewSeqForWmpReview(userReviewParam: UserReviewParam): List<ReviewV4>
    fun searchUserReviewByLastReviewSeqForCategory(userReviewParam: UserReviewParam): List<ReviewV4>
    fun searchUserReviewByLastReviewSeqForTopic(userReviewParam: UserReviewParam): List<ReviewV4>

    fun selectFollowingList(userFollowParam: UserFollowParam): List<FollowUser>
    fun selectFollowerList(userFollowParam: UserFollowParam): List<FollowUser>
}