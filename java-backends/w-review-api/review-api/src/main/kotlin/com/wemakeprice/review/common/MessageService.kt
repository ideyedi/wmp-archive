package com.wemakeprice.review.common

import com.google.common.annotations.VisibleForTesting
import com.wemakeprice.review.api.constants.ResourceRouteName
import com.wemakeprice.review.common.constants.MessageConst
import com.wemakeprice.review.common.dto.MessageInfo
import com.wemakeprice.review.common.dto.MessageResponse
import com.wemakeprice.review.common.dto.MessageTemplate
import com.wemakeprice.review.common.dto.messageEvent.*
import com.wemakeprice.review.config.RedisCacheConfig
import com.wemakeprice.review.config.db.WmpReviewDbConfiguration
import com.wemakeprice.review.core.exception.ReviewInActiveUserException
import com.wemakeprice.review.core.exception.ReviewNotFoundReviewException
import com.wemakeprice.review.core.exception.ReviewNotFoundUserException
import com.wemakeprice.review.core.exception.v4.MessageSendFailException
import com.wemakeprice.review.dao.wmp_review.repository.TbReviewRepository
import com.wemakeprice.review.dao.wmp_review.repository.TbUserFollowRepository
import com.wemakeprice.review.dao.wmp_review.repository.TbUserReportRepository
import com.wemakeprice.review.dao.wmp_review.repository.TbUserRepository
import com.wemakeprice.review.enums.YnFlag
import com.wemakeprice.review.lib.ReviewCryptoUtil
import org.apache.commons.lang3.exception.ExceptionUtils
import org.slf4j.LoggerFactory
import org.springframework.cache.Cache
import org.springframework.data.redis.cache.RedisCacheManager
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Propagation
import org.springframework.transaction.annotation.Transactional
import org.springframework.transaction.event.TransactionalEventListener
import reactor.core.publisher.Flux
import reactor.core.publisher.Mono
import reactor.core.scheduler.Schedulers
import java.math.BigInteger
import java.time.Duration

@Transactional(
        transactionManager = WmpReviewDbConfiguration.TRANSACTION_MANAGER,
        propagation = Propagation.REQUIRES_NEW,
        readOnly = true
)
@Service
class MessageService(
        private val apiCallService: ApiCallService,
        private val tbReviewRepository: TbReviewRepository,
        private val tbUserRepository: TbUserRepository,
        private val tbUserFollowRepository: TbUserFollowRepository,
        private val tbUserReportRepository: TbUserReportRepository,
        private val redisCacheManager: RedisCacheManager
) {
    companion object {
        private val log = LoggerFactory.getLogger(MessageService::class.java)
    }

    private val defaultDelayMillis = 10L

    private fun validateUserReportInfo(reportedMId: Long, reportMId: Long) {
        val tbUserReport = tbUserReportRepository.findByReportedMIdAndReportMIdAndDelYn(reportedMId,
                                                                                        reportMId,
                                                                                        YnFlag.Const.N)
        if (null != tbUserReport) {
            throw ReviewInActiveUserException()
        }
    }

    @TransactionalEventListener
    fun sendMessageReply(event: ReplyEvent) {
        val writer = tbUserRepository.findByMId(event.selfMId) ?: throw ReviewNotFoundUserException()

        if (event.selfMId != event.reviewMId) { // 리뷰 작성지와 다를때 전송
            validateUserReportInfo(event.selfMId, event.reviewMId)

            sendMessageReply(event.reviewMId,
                             event.reviewMId.toString(),
                             writer.nickname,
                             event.reviewSeq,
                             event.prodNm)
        }
    }

    @TransactionalEventListener
    fun sendMessageReplyOfReply(event: ReplyOfReplyEvent) {
        // 답글의 댓글 작성자, 리뷰 작성자에 전송
        val tbReview = tbReviewRepository.findByReviewSeq(event.reviewSeq) ?: throw ReviewNotFoundReviewException()

        val writer = tbUserRepository.findByMId(event.selfMId) ?: throw ReviewNotFoundUserException()

        if (event.selfMId != tbReview.reviewMId) { // 리뷰 작성지와 다를때 전송
            validateUserReportInfo(event.selfMId, tbReview.reviewMId)

            sendMessageReply(tbReview.reviewMId,
                             tbReview.reviewMId.toString(),
                             writer.nickname,
                             event.reviewSeq,
                             tbReview.prodNm)
        }

        if (event.selfMId != event.replyParentMId) { // 댓글 작성지와 다를떄 전송
            validateUserReportInfo(event.selfMId, event.replyParentMId)

            sendMessageReply(event.replyParentMId,
                             tbReview.reviewMId.toString(),
                             writer.nickname,
                             event.reviewSeq,
                             tbReview.prodNm)
        }
    }

    @TransactionalEventListener
    fun sendMessageLike(event: LikeEvent) {
        val tbReview = tbReviewRepository.findByReviewSeq(event.reviewSeq) ?: throw ReviewNotFoundReviewException()
        val givingUser = tbUserRepository.findByMId(event.selfMId) ?: throw ReviewNotFoundUserException()

        if (event.selfMId != tbReview.reviewMId) {
            validateUserReportInfo(event.selfMId, tbReview.reviewMId)

            sendMessageLike(tbReview.reviewMId,
                            tbReview.reviewMId.toString(),
                            givingUser.nickname,
                            event.reviewSeq,
                            tbReview.prodNm)
        }
    }

    @TransactionalEventListener
    fun sendMessageNewFeed(event: NewFeedEvent) {
        sendMessageNewFeed(event.selfMId.toString(), event.reviewSeq, event.prodNm)
    }

    @TransactionalEventListener
    fun sendMessageLikeReply(event: LikeReplyEvent) {
        val tbReview = tbReviewRepository.findByReviewSeq(event.reviewSeq) ?: throw ReviewNotFoundReviewException()
        val givingUser = tbUserRepository.findByMId(event.selfMId) ?: throw ReviewNotFoundUserException()

        if (event.selfMId != event.replyMId) {
            validateUserReportInfo(event.selfMId, event.replyMId)

            sendMessageLikeReply(event.replyMId,
                                 tbReview.reviewMId.toString(),
                                 givingUser.nickname,
                                 event.reviewSeq,
                                 tbReview.prodNm)
        }
    }

    @TransactionalEventListener
    fun sendMessageFollow(event: FollowEvent) {
        validateUserReportInfo(event.selfMId, event.followingMId)

        sendMessageFollow(event.followingMId, event.selfMId)
    }

    private fun sendMessageFollow(mIdReceiver: Long, selfMId: Long) {
        val cache = redisCacheManager.getCache(RedisCacheConfig.MESSAGE_FOLLOW_KEY)
        val follower = tbUserRepository.findByMId(selfMId) ?: throw ReviewNotFoundUserException()
        val encryptedMId = ReviewCryptoUtil.encrypt(selfMId)

        if (null == cache!!.putIfAbsent(mIdReceiver, 0)) {
            val messageSendMono = getMessageMono(MessageInfo(
                    mid = mIdReceiver,
                    data = MessageTemplate(
                            templateCode = MessageConst.FOLLOW,
                            values = listOf(encryptedMId, follower.nickname)
                    )))
            scheduleMessagePost(messageSendMono, cache, mIdReceiver).subscribe()
        }
    }

    private fun sendMessageReply(mIdReceiver: Long,
                                 reviewWriterMId: String,
                                 writerName: String,
                                 reviewSeq: BigInteger,
                                 reviewProdNm: String
    ) {
        val cache = redisCacheManager.getCache(RedisCacheConfig.MESSAGE_REPLY_KEY)
        val key = "$mIdReceiver-$reviewSeq"
        val encryptedMId = ReviewCryptoUtil.encrypt(reviewWriterMId)

        if (null == cache!!.putIfAbsent(key, 0)) {
            val messageSendMono = getMessageMono(MessageInfo(
                    mid = mIdReceiver,
                    data = MessageTemplate(
                            templateCode = MessageConst.REPLY_WRITE,
                            values = listOf(encryptedMId, writerName, reviewProdNm, reviewSeq.toString())
                    )))
            scheduleMessagePost(messageSendMono, cache, key).subscribe()
        }
    }

    private fun sendMessageLike(mIdReceiver: Long,
                                reviewWriterMId: String,
                                givingUserName: String,
                                reviewSeq: BigInteger,
                                prodNm: String
    ) {
        val cache = redisCacheManager.getCache(RedisCacheConfig.MESSAGE_REVIEW_LIKE_KEY)
        val key = "$mIdReceiver-$reviewSeq"
        val encryptedMId = ReviewCryptoUtil.encrypt(reviewWriterMId)

        if (null == cache!!.putIfAbsent(key, 0)) {
            val messageSendMono = getMessageMono(MessageInfo(
                    mid = mIdReceiver,
                    data = MessageTemplate(
                            templateCode = MessageConst.REVIEW_HELPFUL,
                            values = listOf(encryptedMId, givingUserName, prodNm, reviewSeq.toString())
                    )))
            scheduleMessagePost(messageSendMono, cache, key).subscribe()
        }
    }

    private fun sendMessageNewFeed(reviewWriterMId: String,
                                   reviewSeq: BigInteger,
                                   prodNm: String
    ) {
        val cache = redisCacheManager.getCache(RedisCacheConfig.MESSAGE_NEW_FEED_KEY)
        val writer = tbUserRepository.findByMId(reviewWriterMId.toLong())
                     ?: throw ReviewNotFoundUserException()
        val tbFollowers = tbUserFollowRepository.findByMIdFollow(writer.mId)

        if (null == cache!!.putIfAbsent(reviewWriterMId, 0)) {
            val messageFlux = tbFollowers.map {
                getMessageMono(MessageInfo(
                        mid = it.mId,
                        data = MessageTemplate(
                                templateCode = MessageConst.REVIEW_WRITE,
                                values = listOf(ReviewCryptoUtil.encrypt(reviewWriterMId),
                                                writer.nickname,
                                                prodNm,
                                                reviewSeq.toString())
                        )))
            }
            scheduleMessagePost(messageFlux, cache, reviewWriterMId).subscribe()
        }
    }

    private fun sendMessageLikeReply(mIdReceiver: Long,
                                     reviewWriterMId: String,
                                     givingUserName: String,
                                     reviewSeq: BigInteger,
                                     prodNm: String
    ) {
        val cache = redisCacheManager.getCache(RedisCacheConfig.MESSAGE_REPLY_LIKE_KEY)
        val key = "$mIdReceiver-$reviewSeq"
        val encryptedMId = ReviewCryptoUtil.encrypt(reviewWriterMId)

        if (null == cache!!.putIfAbsent(key, 0)) {
            val messageSendMono = getMessageMono(MessageInfo(
                    mid = mIdReceiver,
                    data = MessageTemplate(
                            templateCode = MessageConst.REPLY_HELPFUL,
                            values = listOf(encryptedMId, givingUserName, prodNm, reviewSeq.toString())
                    )))
            scheduleMessagePost(messageSendMono, cache, key).subscribe()
        }
    }

    private fun getMessageMono(messageInfo: MessageInfo): Mono<out MessageResponse> =
            apiCallService.postForResponseObjectAsync(
                    ResourceRouteName.WONDERTALK,
                    messageInfo,
                    "/messages/push",
                    MessageResponse()
            )

    @VisibleForTesting
    fun scheduleMessagePost(messageMono: Mono<out MessageResponse>, cache: Cache, key: Any): Mono<out MessageResponse> =
            messageMono.doOnNext {
                if (0 != it.status && 202 != it.error.code) throw MessageSendFailException(it.toMessage())
            }.doOnError {
                log.error("${ResourceRouteName.WONDERTALK}-API EXCEPTION {}", it.message)
                cache.evict(key)
            }

    @VisibleForTesting
    fun scheduleMessagePost(messageMonoList: List<Mono<out MessageResponse>>, cache: Cache, key: Any): Mono<Long> =
            monoToFluxParallel(messageMonoList.toTypedArray()).subscribeOn(Schedulers.parallel()).map {
                if (0 != it.status && 202 != it.error.code) {
                    log.error("${ResourceRouteName.WONDERTALK}-API EXCEPTION {}", it.toMessage())
                    0
                } else 1
            }.doOnError {
                log.error("${ResourceRouteName.WONDERTALK}-API EXCEPTION {}", ExceptionUtils.getStackTrace(it))
            }.onErrorReturn(0).filter { it == 1 }.count().doOnNext { successCount ->
                if (successCount <= 0) cache.evict(key)
            }

    private fun monoToFluxParallel(monoArray: Array<Mono<out MessageResponse>>) =
            Flux.merge(8, *monoArray).delayElements(Duration.ofMillis(defaultDelayMillis))
}