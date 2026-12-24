package com.wemakeprice.review.api.ranking.v3

import com.wemakeprice.review.api.ranking.v3.dto.*
import com.wemakeprice.review.config.db.WmpReviewDbConfiguration
import com.wemakeprice.review.constants.UserStatus
import com.wemakeprice.review.core.exception.ReviewNeedInvalidateException
import com.wemakeprice.review.core.exception.ReviewNotValidRangeException
import com.wemakeprice.review.dao.wmp_review.entity.custom.UserRankingResult
import com.wemakeprice.review.dao.wmp_review.repository.TbUserRankingDailyRepository
import com.wemakeprice.review.dao.wmp_review.repository.UserRankingResultRepository
import com.wemakeprice.review.lib.*
import org.springframework.data.domain.PageRequest
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Propagation
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDate

@Transactional(transactionManager = WmpReviewDbConfiguration.TRANSACTION_MANAGER,
               propagation = Propagation.REQUIRED,
               readOnly = true)
@Service
class RankingSnsService(
        private val userRankingResultRepository: UserRankingResultRepository,
        private val tbUserRankingDailyRepository: TbUserRankingDailyRepository,
        private val imageCdnRouteUtil: ImageCdnRouteUtil
) {
    fun getPagedUserRankings(rankingDate: LocalDate, pageable: Pageable): List<UserRankingResult> {
        return userRankingResultRepository.findUserRankings(
                rankingDate,
                pageable
        ).also {
            it.forEachIndexed { index, userRankingResult ->
                userRankingResult.profileImageUri =
                        imageCdnRouteUtil.getCdnProfileImage(userRankingResult.profileImageUri, index)
            }
        }
    }

    fun getUserRankingSnsInfo(mId: Long?, userRankingLimit: Long): UserRankingSnsInfo {
        return determineRankingDate().let { rankingDate ->
            UserRankingSnsInfo(
                    userRanking = getUserRankingSns(
                            page = 1,
                            limit = userRankingLimit,
                            rankingDate = rankingDate
                    ).apply {
                        applyBadgeToItems(isApp = false)
                        applyIsMineToItems(mId)
                    },
                    timestamp = rankingDate.toEpochSecondAtStartOfDay()
            )
        }
    }

    fun getUserRankingSnsInfoForApp(mId: Long?, userRankingLimit: Long): UserRankingSnsInfoForApp {
        return determineRankingDate().let { rankingDate ->
            UserRankingSnsInfo(
                    userRanking = getUserRankingSns(
                            page = 1,
                            limit = userRankingLimit,
                            rankingDate = rankingDate
                    ).apply {
                        applyBadgeToItems(isApp = true)
                        applyIsMineToItems(mId)
                    },
                    timestamp = rankingDate.toEpochSecondAtStartOfDay()
            )
        }.let {
            UserRankingSnsInfoForApp(it)
        }
    }

    fun getUserRankingSns(mId: Long?, page: Long, limit: Long, timestamp: Long): UserRankingSnsContainer {
        return getUserRankingSns(
                page, limit, timestamp.toLocalDate()
        ).apply {
            applyBadgeToItems(isApp = false)
            applyIsMineToItems(mId)
        }
    }

    fun getUserRankingSnsForApp(mId: Long?, page: Long, limit: Long, timestamp: Long): UserRankingSnsAppContainer {
        return UserRankingSnsAppContainer(
                getUserRankingSns(
                        page, limit, timestamp.toLocalDate()
                ).apply {
                    applyBadgeToItems(isApp = true)
                    applyIsMineToItems(mId)
                }
        )
    }

    fun getUserRankingSns(page: Long, limit: Long, rankingDate: LocalDate): UserRankingSnsContainer {
        if (mayNeedInvalidate(rankingDate)) throw ReviewNeedInvalidateException()

        if (rankingDateOutOfRange(rankingDate)) throw ReviewNotValidRangeException()

        if (pageLimitOutOfRange(limit)) throw ReviewNotValidRangeException()

        val pagination = userRankingResultRepository.countUserRankings(rankingDate).let { totalCount ->
            PaginationUtil.createPagination(page, limit, pageCount = 10, totalCount = totalCount)
        }

        return getPagedUserRankings(
                rankingDate,
                PageRequest.of(pagination.page!!.toInt() - 1, limit.toInt())
        ).mapIndexed { index, it ->
            UserRankingSns(
                    it.mId,
                    it.ranking,
                    imageCdnRouteUtil.getCdnProfileImage(it.profileImageUri, index),
                    it.userName,
                    it.reviewCount,
                    it.helpfulCount
            ).apply {
                userName = StringUtil.checkOverNickName(this.userName)
                if (UserStatus.isInActive(it.userStatus)) {
                    userName = "*****"
                    isWithdraw = true
                    profileImageUri = ""
                }
            }
        }.let { items ->
            UserRankingSnsContainer(items, pagination)
        }
    }

    fun mayNeedInvalidate(rankingDate: LocalDate): Boolean {
        return determineRankingDate().isAfter(rankingDate)
    }

    fun pageLimitOutOfRange(limit: Long): Boolean {
        return limit < 0 || 1000 < limit
    }

    fun rankingDateOutOfRange(rankingDate: LocalDate): Boolean {
        return LocalDate.now().let { now -> rankingDate.isAfter(now) }
    }

    fun determineRankingDate(): LocalDate {
        return LocalDate.now().let { now ->
            tbUserRankingDailyRepository.checkIfStepUserRankingDailyBatchCompleted(
                    now
            )?.let {
                if (it.toLong() == 1L) now else null
            } ?: now.plusDays(-1)
        }
    }
}