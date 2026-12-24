package com.wemakeprice.review.common

import com.wemakeprice.review.DefaultObjectCreator
import com.wemakeprice.review.abstracts.ReviewTestAbstract
import com.wemakeprice.review.common.dto.Error
import com.wemakeprice.review.common.dto.MessageResponse
import com.wemakeprice.review.common.dto.Result
import com.wemakeprice.review.common.dto.messageEvent.ReplyEvent
import com.wemakeprice.review.config.RedisCacheConfig
import com.wemakeprice.review.core.exception.ReviewInActiveUserException
import com.wemakeprice.review.core.exception.v4.MessageSendFailException
import com.wemakeprice.review.dao.wmp_review.repository.TbReviewRepository
import com.wemakeprice.review.dao.wmp_review.repository.TbUserReportRepository
import com.wemakeprice.review.dao.wmp_review.repository.TbUserRepository
import com.wemakeprice.review.lib.TestV4
import org.junit.Before
import org.junit.Ignore
import org.junit.Test
import org.junit.experimental.categories.Category
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.data.redis.cache.RedisCacheManager
import reactor.core.publisher.Mono
import reactor.test.StepVerifier
import reactor.test.publisher.TestPublisher
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.fail

@Category(TestV4::class)
class MessageServiceTest : ReviewTestAbstract() {

    @Autowired
    private lateinit var redisCacheManager: RedisCacheManager

    @Autowired
    private lateinit var messageService: MessageService

    @Autowired
    private lateinit var tbReviewRepository: TbReviewRepository

    @Autowired
    private lateinit var tbUserRepository: TbUserRepository

    @Autowired
    private lateinit var tbUserReportRepository: TbUserReportRepository

    @Before
    fun clear() {
        tbReviewRepository.deleteAllInBatch()
        tbUserRepository.deleteAllInBatch()
        tbUserReportRepository.deleteAllInBatch()

        redisCacheManager.getCache(RedisCacheConfig.MESSAGE_FOLLOW_KEY)?.clear()
        redisCacheManager.getCache(RedisCacheConfig.MESSAGE_NEW_FEED_KEY)?.clear()
    }

    @Test
    fun `scheduleMessagePost(Mono) - 에러가 발생하면 중복 알림 방지를 위한 캐시를 삭제한다`() {
        val cache = redisCacheManager.getCache(RedisCacheConfig.MESSAGE_FOLLOW_KEY)!!
        val success = MessageResponse(0, Error(0, "Success"), Result("a"))
        val deny = MessageResponse(1, Error(202, "No permission"), Result("b"))
        val fail = MessageResponse(1, Error(201, "Push sending error"), Result("c"))

        //성공
        cache.put("success", 0)
        StepVerifier.create(messageService.scheduleMessagePost(Mono.just(success), cache, "success"))
                .expectNext(success).verifyComplete()
        assertNotNull(cache.get("success"))

        //수신 거부
        cache.put("deny", 0)
        StepVerifier.create(messageService.scheduleMessagePost(Mono.just(deny), cache, "deny"))
                .expectNext(deny).verifyComplete()
        assertNotNull(cache.get("deny"))

        //에러
        cache.put("fail", 0)
        StepVerifier.create(messageService.scheduleMessagePost(Mono.just(fail), cache, "fail"))
                .expectErrorMatches { it is MessageSendFailException && it.message == fail.toMessage() }.verify()
        assertNull(cache.get("fail"))
    }

    @Test
    fun `scheduleMessagePost(MonoList) - 다건 발송의 경우 모두 실패하면 알림 방지를 위한 캐시를 삭제한다`() {
        val cache = redisCacheManager.getCache(RedisCacheConfig.MESSAGE_NEW_FEED_KEY)!!
        val success = MessageResponse(0, Error(0, "Success"), Result("ㅁ"))
        val fail = MessageResponse(1, Error(201, "Push sending error"), Result("b"))

        //모두 성공
        cache.put("allSuccess", 0)
        StepVerifier.create(
                messageService.scheduleMessagePost(listOf(Mono.just(success), Mono.just(success)), cache, "allSuccess")
        ).expectNext(2).verifyComplete()
        assertNotNull(cache.get("allSuccess"))

        //일부 에러
        cache.put("someFail", 0)
        StepVerifier.create(
                messageService.scheduleMessagePost(listOf(Mono.just(success), Mono.just(fail)), cache, "someFail")
        ).expectNext(1).verifyComplete()
        assertNotNull(cache.get("someFail"))

        //모두 에러
        cache.put("allFail", 0)
        StepVerifier.create(
                messageService.scheduleMessagePost(listOf(Mono.just(fail), Mono.just(fail)), cache, "allFail")
        ).expectNext(0).verifyComplete()
        assertNull(cache.get("allFail"))
    }

    @Test
    @Ignore
    fun `scheduleMessagePost(MonoList) - 단건 작업이 실패해도 다음 작업은 계속 실행되어야 한다`() {
        val testPublisher = TestPublisher.create<MessageResponse>()
        val cache = redisCacheManager.getCache(RedisCacheConfig.MESSAGE_NEW_FEED_KEY)!!
        val success = MessageResponse(0, Error(0, "Success"), Result("a"))
        val fail = MessageResponse(1, Error(201, "Push sending error"), Result("b"))

        //실패 (서버 응답 정상)
        cache.put("fail", 0)
        StepVerifier.create(
                messageService.scheduleMessagePost(listOf(Mono.just(fail), Mono.just(success)), cache, "fail")
        ).expectNext(1).verifyComplete()
        assertNotNull(cache.get("fail"))

        //서버 응답 비정상
        cache.put("error", 0)
        StepVerifier.create(
                messageService.scheduleMessagePost(listOf(testPublisher.mono(), Mono.just(success)), cache, "error")
        ).then { testPublisher.error(Exception()) }
                .expectNext(1).verifyComplete()
        assertNotNull(cache.get("error"))
    }

    @Test
    @Ignore
    fun `sendMessageReply - 댓글 작성 시, 신고된 유저한테 받은 댓글의 알림은 받지 않는다`() {
        // 테스트 시, sendMessageReply 부분 주석 필요.
        val user1 = tbUserRepository.save(DefaultObjectCreator.getTbUser.apply { mId = 1 })
        val user2 = tbUserRepository.save(DefaultObjectCreator.getTbUser.apply { mId = 2 })

        // 유저 신고, user1 -> user2
        tbUserReportRepository.save(DefaultObjectCreator.getTbUserReport.apply {
            reportedMId = user2.mId
            reportMId = user1.mId
        })

        // user1 리뷰 작성
        val tbReview = tbReviewRepository.save(DefaultObjectCreator.getTbReview.apply {
            reviewMId = user1.mId
        })

        // user1 작성 리뷰를 user2 가 댓글 작성 시 익셉션 처리
        try {
            messageService.sendMessageReply(ReplyEvent(
                    tbReview.reviewSeq!!,
                    tbReview.reviewMId,
                    tbReview.prodNm,
                    user2.mId))

            fail("ReviewInActiveUserException 이 발생해야 한다.")
        } catch (e: Exception) {
            // then
            assertEquals(ReviewInActiveUserException::class.java, e::class.java)
        }
    }
}