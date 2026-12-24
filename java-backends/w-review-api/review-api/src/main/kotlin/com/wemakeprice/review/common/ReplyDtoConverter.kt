package com.wemakeprice.review.common

import com.wemakeprice.review.api.review.v4.dto.Reply
import com.wemakeprice.review.api.review.v4.dto.ReplyDetail
import com.wemakeprice.review.common.constants.ReviewInformation.BLIND_REPLY
import com.wemakeprice.review.common.constants.ReviewInformation.REMOVE_REPLY
import com.wemakeprice.review.dao.wmp_review.entity.TbUserRankingDaily
import com.wemakeprice.review.dao.wmp_review.entity.custom.ReplyCustom
import com.wemakeprice.review.dao.wmp_review.repository.TbUserRankingDailyRepository
import com.wemakeprice.review.dao.wmp_review.repository.TbUserRankingRepository
import com.wemakeprice.review.enums.YnFlag
import com.wemakeprice.review.lib.BadgeUtil
import com.wemakeprice.review.lib.DateUtil
import com.wemakeprice.review.lib.ReviewCryptoUtil
import com.wemakeprice.review.lib.toDate
import org.springframework.stereotype.Component
import java.time.LocalDate
import java.util.*

@Component
class ReplyDtoConverter(
        private val dateUtil: DateUtil,
        private val tbUserRankingRepository: TbUserRankingRepository,
        private val tbUserRankingDailyRepository: TbUserRankingDailyRepository
) {
    fun convertReplyDetail(reply: Reply, now: Date): ReplyDetail = ReplyDetail(
            replySeq = reply.replySeq,
            mId = ReviewCryptoUtil.encrypt(reply.mId),
            nickName = reply.nickName,
            imageUri = reply.imageUri,
            regDt = reply.regDt,
            regDate = dateUtil.convertRegDt(reply.regDt, now),
            helpfulCount = reply.helpfulCount,
            replySeqParent = reply.replySeqParent,
            content = convertContent(reply),
            isMine = reply.isMine,
            isLike = reply.isLike,
            isDeleted = reply.delYn == YnFlag.Const.Y,
            isBanUser = reply.isBanUser,
            isReport = reply.isReport,
            isBlind = reply.blindYn == YnFlag.Const.Y,
            isUserReported = reply.isUserReported
    ).apply {
        if (this.replySeqParent != 0.toBigInteger()) {
            changeReplySeqReReplySeq(this)
        }
        getUserRankingDailyMap(listOf(reply.mId))[reply.mId]?.also { list ->
            if (list.isNotEmpty()) {
                badge.userRanking = BadgeUtil.getUserRankingBadgeType2(list[0].ranking)
            }
            badge.sortedBadge = ArrayList()
        }
    }

    fun convertReplyDetailFromReplyCustom(reply: ReplyCustom, now: Date): ReplyDetail = ReplyDetail(
            replySeq = reply.replySeq,
            mId = ReviewCryptoUtil.encrypt(reply.mId),
            nickName = reply.nickName,
            imageUri = reply.imageUri,
            regDt = reply.regDt,
            regDate = dateUtil.convertRegDt(reply.regDt, now),
            helpfulCount = reply.helpfulCount,
            replySeqParent = reply.replySeqParent,
            content = convertContentFromReplyCustom(reply),
            isMine = reply.isMine,
            isLike = reply.isLike,
            isDeleted = reply.delYn == YnFlag.Const.Y,
            isBanUser = reply.isBanUser,
            isReport = reply.isReport,
            isBlind = reply.blindYn == YnFlag.Const.Y,
            isUserReported = reply.isUserReported
    ).apply {
        getUserRankingDailyMap(listOf(reply.mId))[reply.mId]?.also { list ->
            if (list.isNotEmpty()) {
                badge.userRanking = BadgeUtil.getUserRankingBadgeType2(list[0].ranking)
            }
            badge.sortedBadge = ArrayList()
        }
    }

    private fun changeReplySeqReReplySeq(reply: ReplyDetail) {
        val temp = reply.replySeq
        reply.replySeq = reply.replySeqParent
        reply.replySeqParent = temp
    }

    private fun convertContent(reply: Reply): String =
            if (reply.delYn == YnFlag.Const.Y) REMOVE_REPLY
            else if (reply.blindYn == YnFlag.Const.Y) BLIND_REPLY
            else reply.content

    private fun convertContentFromReplyCustom(reply: ReplyCustom): String =
            if (reply.delYn == YnFlag.Const.Y) REMOVE_REPLY
            else if (reply.blindYn == YnFlag.Const.Y) BLIND_REPLY
            else reply.content

    private fun getUserRankingDailyMap(mIds: List<Long>): Map<Long, List<TbUserRankingDaily>> =
            (tbUserRankingRepository.findTopByOrderByRankingDateDesc()?.rankingDate ?: LocalDate.now().toDate())
                    .let { rankingDate ->
                        tbUserRankingDailyRepository.findByMIdInAndRankingDate(mIds, rankingDate)
                    }.groupBy {
                        it.mId
                    }
}