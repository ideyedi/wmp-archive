package com.wemakeprice.review.api.ranking

import com.wemakeprice.review.api.ranking.dto.*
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
               propagation = Propagation.REQUIRES_NEW,
               readOnly = true)
@Service(value = "rankingService")
class RankingService(
        private val tbUserRankingDailyRepository: TbUserRankingDailyRepository,
        private val userRankingResultRepository: UserRankingResultRepository,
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

    /**
     * timestamp로 전달된 [rankingDate]와 현재 판별된 랭킬 일자 사이에 차이가 나는 경우
     * 클라이언트측의 데이터 갱신이 필요할 수도 있다.
     */
    fun mayNeedInvalidate(rankingDate: LocalDate): Boolean {
        return determineRankingDate().isAfter(rankingDate)
    }

    fun pageLimitOutOfRange(limit: Long): Boolean {
        return limit < 0 || 1000 < limit
    }

    fun rankingDateOutOfRange(rankingDate: LocalDate): Boolean {
        return LocalDate.now().let { now -> rankingDate.isAfter(now) }
    }

    /**
     * 랭킹 일자를 판별
     *
     * 1. info API 호출 시점에 tb_user_ranking_daily 적재 배치가 완료되었는지를 확인한다.
     * 2. 완료되었다면 현재 날짜가 랭킹 일자가 된다.
     * 3. 완료되지 않았다면 어제 날짜가 랭킹 일자가 된다.
     *
     * 이 정보는 timestamp 항목을 통해 노출되며, 후속 ranking API 호출시 데이터를 가져오는 기준 일자로 사용된다.
     */
    fun determineRankingDate(): LocalDate {
        return LocalDate.now().let { now ->
            tbUserRankingDailyRepository.checkIfStepUserRankingDailyBatchCompleted(
                    now
            )?.let {
                if (it.toLong() == 1L) now else null
            } ?: now.plusDays(-1)
        }
    }

    fun getUserRanking(page: Long, limit: Long, rankingDate: LocalDate): UserRankingContainer {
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
            UserRanking(
                    it.mId,
                    it.ranking,
                    imageCdnRouteUtil.getCdnProfileImage(it.profileImageUri, index),
                    StringUtil.checkOverNickName(it.userName),
                    it.reviewCount,
                    it.helpfulCount
            ).apply {
                if (UserStatus.isInActive(it.userStatus)) {
                    userName = "*****"
                    isWithdraw = true
                    profileImageUri = ""
                }
            }
        }.let { items ->
            UserRankingContainer(items, pagination)
        }
    }

    fun getUserRanking(mId: Long?, page: Long, limit: Long, timestamp: Long): UserRankingContainer {
        return getUserRanking(
                page, limit, timestamp.toLocalDate()
        ).apply {
            applyBadgeToItems(isApp = false)
            applyIsMineToItems(mId)
        }
    }

    fun getUserRankingForApp(mId: Long?, page: Long, limit: Long, timestamp: Long): UserRankingAppContainer {
        return UserRankingAppContainer(
                getUserRanking(
                        page, limit, timestamp.toLocalDate()
                ).apply {
                    applyBadgeToItems(isApp = true)
                    applyIsMineToItems(mId)
                }
        )
    }

    fun getUserRankingInfo(mId: Long?, userRankingLimit: Long): UserRankingInfo {
        return determineRankingDate().let { rankingDate ->
            UserRankingInfo(
                    userRanking = getUserRanking(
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

    fun getUserRankingInfoForApp(mId: Long?, userRankingLimit: Long): UserRankingInfoForApp {
        return determineRankingDate().let { rankingDate ->
            UserRankingInfo(
                    userRanking = getUserRanking(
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
            UserRankingInfoForApp(it)
        }
    }
}