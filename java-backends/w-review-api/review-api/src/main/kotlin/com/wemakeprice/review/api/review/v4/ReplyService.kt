package com.wemakeprice.review.api.review.v4

import com.wemakeprice.review.api.config.constants.Constants
import com.wemakeprice.review.api.review.dto.ReportRequest
import com.wemakeprice.review.api.review.v4.dto.*
import com.wemakeprice.review.common.ReplyDtoConverter
import com.wemakeprice.review.common.dto.DefaultResponse
import com.wemakeprice.review.common.dto.messageEvent.LikeReplyEvent
import com.wemakeprice.review.common.dto.messageEvent.ReplyEvent
import com.wemakeprice.review.common.dto.messageEvent.ReplyOfReplyEvent
import com.wemakeprice.review.config.db.WmpReviewDbConfiguration
import com.wemakeprice.review.constants.UserStatus
import com.wemakeprice.review.core.exception.ReviewAlreadyExistsReportException
import com.wemakeprice.review.core.exception.ReviewInActiveUserException
import com.wemakeprice.review.core.exception.v3.ReviewAlreadyReportCanceled
import com.wemakeprice.review.core.exception.v3.ReviewNotFoundReport
import com.wemakeprice.review.core.exception.v4.FeedNotFoundException
import com.wemakeprice.review.core.exception.v4.ReplyNotFoundException
import com.wemakeprice.review.core.exception.v4.ReplyNotWrittenUserException
import com.wemakeprice.review.core.exception.v4.ReviewUnableToReportHisReplyException
import com.wemakeprice.review.dao.wmp_review.entity.TbReply
import com.wemakeprice.review.dao.wmp_review.entity.TbReplyHelpful
import com.wemakeprice.review.dao.wmp_review.entity.TbReplyReport
import com.wemakeprice.review.dao.wmp_review.mapper.ReplySlaveMapper
import com.wemakeprice.review.dao.wmp_review.repository.*
import com.wemakeprice.review.enums.YnFlag
import com.wemakeprice.review.lib.ValidatorUtil
import com.wemakeprice.review.lib.score.ScoreService
import com.wemakeprice.review.lib.toDate
import org.springframework.context.ApplicationContext
import org.springframework.context.ApplicationEventPublisher
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Propagation
import org.springframework.transaction.annotation.Transactional
import java.math.BigInteger
import java.time.LocalDateTime
import java.util.*
import javax.annotation.PostConstruct


@Transactional(transactionManager = WmpReviewDbConfiguration.TRANSACTION_MANAGER,
               propagation = Propagation.REQUIRED,
               readOnly = true)
@Service
class ReplyService(
        private val tbReviewRepository: TbReviewRepository,
        private val tbReplyRepository: TbReplyRepository,
        private val tbReplyHelpfulRepository: TbReplyHelpfulRepository,
        private val tbViewBasicMemberInfoRepository: TbViewBasicMemberInfoRepository,
        private val tbReplyReportRepository: TbReplyReportRepository,
        private val replySlaveMapperKt: ReplySlaveMapper,
        private val scoreService: ScoreService,
        private val validatorUtil: ValidatorUtil,
        private val replyDtoConverter: ReplyDtoConverter,
        private val applicationEventPublisher: ApplicationEventPublisher,
        private val applicationContext: ApplicationContext
) {
    companion object {
        const val LIMIT_PAGE: Int = 20
    }

    private lateinit var self: ReplyService

    @PostConstruct
    fun init() {
        self = applicationContext.getBean(ReplyService::class.java)
    }

    @Transactional
    fun postReply(reviewSeq: BigInteger, mId: Long, replyRequest: ReplyRequest) =
            tbReviewRepository.findByReviewSeq(reviewSeq)?.let { tbReview ->
                validatorUtil.validateMIdOrThrowException(mId)
                validatorUtil.validateReply(replyRequest)

                TbReply(replySeq = null,
                        reviewSeq = reviewSeq,
                        comment = replyRequest.comment,
                        helpfulCount = 0,
                        delYn = YnFlag.Const.N,
                        mId = mId,
                        depth = 0,
                        replySeqParent = 0.toBigInteger(),
                        blindYn = YnFlag.Const.N,
                        reportCount = 0,
                        regDt = Date(),
                        chgDt = Date()
                ).let {
                    tbReplyRepository.save(it)
                    scoreService.saveCalculateScore(mId, reviewSeq, isScoreCalc = false)
                    applicationEventPublisher.publishEvent(ReplyEvent(reviewSeq,
                                                                      tbReview.reviewMId,
                                                                      tbReview.prodNm,
                                                                      mId))
                    self.getReplyResponse(it.replySeq!!, mId, true)
                }
            } ?: throw FeedNotFoundException()

    @Transactional
    fun postReReply(mId: Long, replyRequest: ReplyRequest, replySeq: BigInteger) =
            tbReplyRepository.findByReplySeq(replySeq)?.let { tbReplyParent ->
                validatorUtil.validateMIdOrThrowException(mId)
                validatorUtil.validateReply(replyRequest)

                TbReply(
                        replySeq = null,
                        reviewSeq = tbReplyParent.reviewSeq,
                        comment = replyRequest.comment,
                        helpfulCount = 0,
                        delYn = YnFlag.Const.N,
                        mId = mId,
                        depth = 1,
                        replySeqParent = replySeq,
                        blindYn = YnFlag.Const.N,
                        reportCount = 0,
                        regDt = Date(),
                        chgDt = Date()
                ).let {
                    tbReplyRepository.save(it)
                    scoreService.saveCalculateScore(mId, it.reviewSeq, isScoreCalc = false)
                    applicationEventPublisher.publishEvent(ReplyOfReplyEvent(it.reviewSeq,
                                                                             tbReplyParent.mId,
                                                                             replySeq,
                                                                             mId))
                    self.getReplyResponse(it.replySeq!!, mId, true)
                }
            } ?: throw ReplyNotFoundException()

    @Transactional
    fun deleteReply(mId: Long, replySeq: BigInteger) =
            tbReplyRepository.findByReplySeq(replySeq)?.let {
                validatorUtil.validateMIdOrThrowException(mId)

                if (it.mId != mId) {
                    throw ReplyNotWrittenUserException()
                }
                it.delYn = YnFlag.Const.Y
                it.chgDt = Date()
                tbReplyRepository.save(it)
                scoreService.saveCalculateScore(mId, it.reviewSeq, isScoreCalc = false)
                DefaultResponse(true)
            } ?: throw ReplyNotFoundException()

    @Transactional
    fun putHelpfulReply(replySeq: BigInteger, mId: Long): ReplyHelpfulResponse =
            tbReplyRepository.findByReplySeq(replySeq)?.let { tbReply ->
                validatorUtil.validateMIdOrThrowException(mId)

                var isButtonActive = true

                TbReplyHelpful(
                        mId = mId,
                        replySeq = replySeq,
                        helpfulYn = YnFlag.Const.Y,
                        regDt = Date(),
                        chgDt = Date()
                ).apply {
                    tbReplyHelpfulRepository.findByReplySeqAndMId(replySeq, mId)
                            ?.let { tbReplyHelpful ->
                                when (tbReplyHelpful.helpfulYn) {
                                    helpfulYn -> {
                                        this.helpfulYn = null
                                        isButtonActive = false
                                    }
                                }
                                this.regDt = tbReplyHelpful.regDt
                            }

                    tbReplyHelpfulRepository.save(this)

                    updateHelpfulCount(tbReply)

                    applicationEventPublisher.publishEvent(LikeReplyEvent(replySeq,
                                                                          tbReply.mId,
                                                                          tbReply.reviewSeq,
                                                                          mId))
                }

                ReplyHelpfulResponse(
                        isSuccess = true,
                        isHelpful = isButtonActive,
                        helpfulCount = tbReplyHelpfulRepository.countByReplySeqAndHelpfulYn(replySeq,
                                                                                            YnFlag.Const.Y).toLong()
                )
            } ?: throw ReplyNotFoundException()

    fun updateHelpfulCount(tbReply: TbReply): TbReply =
            tbReplyHelpfulRepository.countByReplySeqAndHelpfulYn(tbReply.replySeq!!,
                                                                 YnFlag.Const.Y).let {
                tbReply.helpfulCount = it.toLong()
                tbReplyRepository.save(tbReply)
            }

    fun getReplyList(reviewSeq: BigInteger,
                     mId: Long,
                     lastReplySeq: BigInteger? = BigInteger.valueOf(0),
                     lastReReplySeq: BigInteger? = BigInteger.valueOf(0),
                     limit: Int? = LIMIT_PAGE
    ): List<ReplyDetail> {
        tbReviewRepository.findByReviewSeq(reviewSeq) ?: throw FeedNotFoundException()

        val now = LocalDateTime.now().toDate()
        return replySlaveMapperKt.selectReplyList(ReplyParam(reviewSeq, mId, lastReplySeq, lastReReplySeq, limit))
                .map { reply ->
                    replyDtoConverter.convertReplyDetail(reply, now)
                }
    }

    @Transactional
    fun postReplyReport(mId: Long, replySeq: BigInteger, reportRequest: ReportRequest
    ): DefaultResponse {
        validatorUtil.validateMIdOrThrowException(mId)

        val tbReply = tbReplyRepository.findByReplySeq(replySeq) ?: throw ReplyNotFoundException()
        val preBlindYn = tbReply.blindYn

        if (mId == tbReply.mId) {
            throw ReviewUnableToReportHisReplyException()
        }

        tbViewBasicMemberInfoRepository.findByMIdAndUserStatusNotIn(
                mId, UserStatus.withdrawStatus()
        )?.let { tbViewBasicMemberInfo ->
            val tbReplyReport = tbReplyReportRepository.findByReplySeqAndReportMId(replySeq, mId)

            if (null == tbReplyReport) {
                // insert
                TbReplyReport(
                        reportSeq = null,
                        replySeq = replySeq,
                        reportMId = tbViewBasicMemberInfo.mId,
                        reportTypeCd = reportRequest.reportType.value,
                        delYn = YnFlag.Const.N,
                        regDt = Date(),
                        chgDt = Date()
                )
            } else {
                // 이미 신고가 되있는지 확인
                if (YnFlag.Const.N == tbReplyReport.delYn) {
                    throw ReviewAlreadyExistsReportException()
                }
                // update
                tbReplyReport.apply {
                    delYn = YnFlag.Const.N
                    chgDt = Date()
                }
            }.let {
                tbReplyReportRepository.save(it)
            }

            // 해당 댓글/답글의 신고누적 카운트가 3 이상일 경우 블라인드 처리
            val isBlindReply = isBlindReplyCheck(tbReply.reportCount + 1)
            if (isBlindReply) {
                tbReply.blindYn = YnFlag.Const.Y
            }

            // 신고건수 count 업데이트
            tbReply.reportCount += 1
            tbReplyRepository.save(tbReply)

            // 블라인드 대상이면 리뷰 정보 갱신
            // 이미 삭제된 댓글/답글은 리뷰 정보 업데이트를 하지 않음.
            if (isBlindReply && YnFlag.isN(preBlindYn) && YnFlag.isN(tbReply.delYn)) {
                scoreService.saveCalculateScore(mId, tbReply.reviewSeq, isScoreCalc = false)
            }

            return DefaultResponse(isSuccess = true)
        } ?: throw ReviewInActiveUserException()
    }

    @Transactional
    fun putReplyReportCancel(mId: Long, replySeq: BigInteger, isApp: Boolean): ReplyResponse {
        validatorUtil.validateMIdOrThrowException(mId)

        tbViewBasicMemberInfoRepository.findByMIdAndUserStatusNotIn(mId, UserStatus.withdrawStatus())
        ?: throw ReviewInActiveUserException()

        val tbReply = tbReplyRepository.findByReplySeq(replySeq) ?: throw ReplyNotFoundException()
        val preBlindYn = tbReply.blindYn

        if (mId == tbReply.mId) {
            throw ReviewUnableToReportHisReplyException()
        }

        val tbReplyReport =
                tbReplyReportRepository.findByReplySeqAndReportMId(replySeq, mId) ?: throw ReviewNotFoundReport()

        tbReplyReport.let {
            if (YnFlag.Const.Y == it.delYn) {
                // 이미 신고 해제한 경우
                throw ReviewAlreadyReportCanceled()
            } else {
                tbReplyReport.apply {
                    delYn = YnFlag.Const.Y
                    chgDt = Date()
                }.let { tbReviewReport ->
                    tbReplyReportRepository.save(tbReviewReport)
                }

                // 구매후기 테이블에 신고건수 count
                val tobeReportCount = tbReplyReportRepository.findByReplySeqAndDelYn(replySeq, YnFlag.Const.N).size

                val isBlindReply = isBlindReplyCheck(tobeReportCount)

                // 블라인드 -> Non 블라인드 상황 체크
                // Non 블라인드 처리는 3미만일떄 되고
                // 신고수가 3이상 이지만 Non 블라인드 상태일 경우는, 그대로 Non 블라인드 상태로 둔다
                val isBlindToNonBlind = YnFlag.isY(preBlindYn) && !isBlindReply

                tbReply.apply {
                    reportCount = tobeReportCount
                    if (isBlindToNonBlind) {
                        blindYn = YnFlag.Const.N
                    }
                }.also {
                    tbReplyRepository.save(it)
                }

                if (isBlindToNonBlind && YnFlag.isN(tbReply.delYn)) {
                    scoreService.saveCalculateScore(mId, tbReply.reviewSeq, isScoreCalc = false)
                }

                return self.getReplyResponse(replySeq, mId, isApp)
            }
        }
    }

    @Transactional
    fun getReplyResponse(replySeq: BigInteger?, mId: Long, isApp: Boolean) = ReplyResponse(
            isSuccess = true,
            reply = if (replySeq != null) {
                val now = LocalDateTime.now().toDate()
                tbReplyRepository.findReplyListByReplySeq(replySeq, mId)?.let { reply ->
                    replyDtoConverter.convertReplyDetailFromReplyCustom(reply, now)
                }
            } else {
                null
            }
    )

    fun isBlindReplyCheck(tobeReportCount: Int): Boolean {
        return tobeReportCount >= Constants.REPORT_LIMIT_FOR_BLIND
    }
}