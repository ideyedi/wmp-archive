package com.wemakeprice.review.api.review.v4

import com.nhaarman.mockitokotlin2.any
import com.nhaarman.mockitokotlin2.doNothing
import com.wemakeprice.review.DefaultObjectCreator
import com.wemakeprice.review.abstracts.ReviewTestAbstract
import com.wemakeprice.review.api.mobile.controller.MyPageReviewData
import com.wemakeprice.review.api.product.v4.ProductServiceV4
import com.wemakeprice.review.api.review.dto.ReportRequest
import com.wemakeprice.review.api.review.v4.dto.ReplyDetail
import com.wemakeprice.review.api.review.v4.dto.ReplyRequest
import com.wemakeprice.review.api.review.v4.dto.ReviewRequestV4
import com.wemakeprice.review.api.topic.v4.dto.FilterChipType
import com.wemakeprice.review.api.topic.v4.dto.TopicRequest
import com.wemakeprice.review.api.user.v3.UserSnsService
import com.wemakeprice.review.common.MessageService
import com.wemakeprice.review.common.constants.ReviewInformation.BLIND_REPLY
import com.wemakeprice.review.common.dto.OgTagInfo
import com.wemakeprice.review.common.enums.Review20ReportType
import com.wemakeprice.review.constants.UserStatus
import com.wemakeprice.review.dao.wmp_review.entity.TbReplyReport
import com.wemakeprice.review.dao.wmp_review.repository.*
import com.wemakeprice.review.enums.YnFlag
import com.wemakeprice.review.lib.*
import org.junit.Before
import org.junit.Test
import org.junit.experimental.categories.Category
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.mock.mockito.MockBean
import java.math.BigInteger
import java.time.LocalDateTime
import kotlin.test.assertEquals
import kotlin.test.assertFails
import kotlin.test.assertTrue

@Category(TestV4::class)
class ReplyServiceTest : ReviewTestAbstract() {
    @Autowired
    private lateinit var tbViewBasicMemberInfoRepository: TbViewBasicMemberInfoRepository

    @Autowired
    private lateinit var tbViewOrderShippingInfoRepository: TbViewOrderShippingInfoRepository

    @Autowired
    private lateinit var tbViewBasicProdInfoRepository: TbViewBasicProdInfoRepository

    @Autowired
    private lateinit var tbTopicRepository: TbTopicRepository

    @Autowired
    private lateinit var tbTopicReviewRepository: TbTopicReviewRepository

    @Autowired
    private lateinit var tbReplyRepository: TbReplyRepository

    @Autowired
    private lateinit var tbReviewRepository: TbReviewRepository

    @Autowired
    private lateinit var tbReplyHelpfulRepository: TbReplyHelpfulRepository

    @Autowired
    private lateinit var tbUserRepository: TbUserRepository

    @Autowired
    private lateinit var tbReplyReportRepository: TbReplyReportRepository

    @Autowired
    private lateinit var tbUserBanRepository: TbUserBanRepository

    @Autowired
    private lateinit var userRankingDailyRepository: TbUserRankingDailyRepository

    @Autowired
    private lateinit var userRankingRepository: TbUserRankingRepository

    @Autowired
    private lateinit var tbUserReportRepository: TbUserReportRepository

    @Autowired
    private lateinit var productServiceV4: ProductServiceV4

    @Autowired
    private lateinit var reviewServiceV4: ReviewServiceV4

    @Autowired
    private lateinit var replyService: ReplyService

    @Autowired
    private lateinit var userSnsService: UserSnsService

    @MockBean
    private lateinit var messageService: MessageService

    @Before
    fun before() {
        doNothing().`when`(messageService).sendMessageReply(any())
        doNothing().`when`(messageService).sendMessageReplyOfReply(any())
        doNothing().`when`(messageService).sendMessageLikeReply(any())
        doNothing().`when`(messageService).sendMessageNewFeed(any())

        tbViewBasicMemberInfoRepository.deleteAllInBatch()
        tbViewOrderShippingInfoRepository.deleteAllInBatch()
        tbViewBasicProdInfoRepository.deleteAllInBatch()
        tbTopicRepository.deleteAllInBatch()
        tbTopicReviewRepository.deleteAllInBatch()
        tbReplyRepository.deleteAllInBatch()
        tbReviewRepository.deleteAllInBatch()
        tbReplyHelpfulRepository.deleteAllInBatch()
        tbUserRepository.deleteAllInBatch()
        tbReplyReportRepository.deleteAllInBatch()
        tbUserBanRepository.deleteAllInBatch()
        userRankingDailyRepository.deleteAllInBatch()
        userRankingRepository.deleteAllInBatch()
        tbUserReportRepository.deleteAllInBatch()
    }

    private fun givenProd(prodNo: BigInteger, dcateCd: Long) =
            tbViewBasicProdInfoRepository.save(
                    DefaultObjectCreator.getTbViewBasicProdInfo.apply {
                        this.prodNo = prodNo
                        this.dcateCd = dcateCd
                    }
            )


    private fun setMemberAndUserData(mId: Long) =
            tbViewBasicMemberInfoRepository.save(
                    DefaultObjectCreator.getTbViewBasicMemberInfo.apply {
                        this.mId = mId
                    }).let {
                tbUserRepository.save(
                        DefaultObjectCreator.getTbUser.apply {
                            this.mId = it.mId
                        }
                )
                it
            }

    private fun setOrderInfo(mId: Long, prodNo: BigInteger) =
            tbViewOrderShippingInfoRepository.save(
                    DefaultObjectCreator.getTbViewOrderShippingInfo.apply {
                        this.orderMId = mId
                        this.prodNo = prodNo
                    }
            )

    private fun setTopicData(topicName: String) = tbTopicRepository.save(
            DefaultObjectCreator.getTbTopic.apply {
                this.topicName = topicName
            }
    )

    @Test
    fun saveReply() {
        val memberInfo = setMemberAndUserData(100)

        val prod1 = givenProd(100.toBigInteger(), 10)

        val orderInfo = setOrderInfo(memberInfo.mId, prod1.prodNo)

        val topic = setTopicData("TEST1")

        productServiceV4.postReview(memberInfo.mId, "APP", orderInfo.orderOptNo,
                                    ReviewRequestV4(
                                            5,
                                            "테스트",
                                            listOf(),
                                            listOf(TopicRequest(topic.topicSeq!!, FilterChipType.TOPIC)),
                                            OgTagInfo()
                                    ))

        val tbTopicReview = tbTopicReviewRepository.findAll().find { it.topicSeq == topic.topicSeq }!!
        val tbReview = tbReviewRepository.findAll().find { it.content == "테스트" }

        replyService.postReply(tbReview!!.reviewSeq!!, memberInfo.mId, ReplyRequest("댓글입니다.")).also {
            assert(it.isSuccess)
            tbReplyRepository.findAll().also { tbReplyList ->
                assert(tbReplyList.size == 1)
                assert(it.reply!!.content == "댓글입니다.")
            }
            tbReviewRepository.findByReviewSeq(tbTopicReview.reviewSeq).also { calculatedTbReview ->
                assert(calculatedTbReview!!.replyCount == 1L)
            }
        }

        replyService.postReply(tbReview.reviewSeq!!, memberInfo.mId, ReplyRequest("댓글입니다2.")).also {
            assert(it.isSuccess)
            assert(it.reply!!.content == "댓글입니다2.")
            tbReplyRepository.findAll().also { tbReplyList ->
                assert(tbReplyList.size == 2)
            }
            tbReviewRepository.findByReviewSeq(tbTopicReview.reviewSeq).also { calculatedTbReview ->
                assert(calculatedTbReview!!.replyCount == 2L)
            }
        }
    }

    @Test
    fun `saveReply 이모지 적용`() {
        val memberInfo = setMemberAndUserData(100)

        val prod1 = givenProd(100.toBigInteger(), 10)

        val orderInfo = setOrderInfo(memberInfo.mId, prod1.prodNo)

        val topic = setTopicData("TEST1")

        productServiceV4.postReview(memberInfo.mId, "APP", orderInfo.orderOptNo,
                                    ReviewRequestV4(
                                            5,
                                            "테스트😀",
                                            listOf(),
                                            listOf(TopicRequest(topic.topicSeq!!, FilterChipType.TOPIC)),
                                            OgTagInfo()
                                    ))

        val tbTopicReview = tbTopicReviewRepository.findAll().find { it.topicSeq == topic.topicSeq }!!
        val tbReview = tbReviewRepository.findAll().find { it.content == "테스트😀" }

        replyService.postReply(tbReview!!.reviewSeq!!, memberInfo.mId, ReplyRequest("댓글입니다😀")).also {
            assert(it.isSuccess)
            tbReplyRepository.findAll().also { tbReplyList ->
                assert(tbReplyList.size == 1)
                assert(it.reply!!.content == "댓글입니다😀")
            }
            tbReviewRepository.findByReviewSeq(tbTopicReview.reviewSeq).also { calculatedTbReview ->
                assert(calculatedTbReview!!.replyCount == 1L)
            }
        }

        replyService.postReply(tbReview.reviewSeq!!, memberInfo.mId, ReplyRequest("댓글입니다2.")).also {
            assert(it.isSuccess)
            assert(it.reply!!.content == "댓글입니다2.")
            tbReplyRepository.findAll().also { tbReplyList ->
                assert(tbReplyList.size == 2)
            }
            tbReviewRepository.findByReviewSeq(tbTopicReview.reviewSeq).also { calculatedTbReview ->
                assert(calculatedTbReview!!.replyCount == 2L)
            }
        }
    }

    @Test
    fun saveReReply() {
        val memberInfo = setMemberAndUserData(100)

        val prod1 = givenProd(100.toBigInteger(), 10)

        val orderInfo = setOrderInfo(memberInfo.mId, prod1.prodNo)

        val topic = setTopicData("TEST1")

        productServiceV4.postReview(memberInfo.mId, "APP", orderInfo.orderOptNo,
                                    ReviewRequestV4(
                                            5,
                                            "테스트",
                                            listOf(),
                                            listOf(TopicRequest(topic.topicSeq!!, FilterChipType.TOPIC)),
                                            OgTagInfo()
                                    ))

        val tbTopicReview = tbTopicReviewRepository.findAll().find { it.topicSeq == topic.topicSeq }!!
        val tbReview = tbReviewRepository.findAll().find { it.content == "테스트" }

        replyService.postReply(tbReview!!.reviewSeq!!, memberInfo.mId, ReplyRequest("댓글입니다.")).also {
            assert(it.isSuccess)
            assert(it.reply!!.content == "댓글입니다.")
            tbReviewRepository.findByReviewSeq(tbTopicReview.reviewSeq).also { calculatedTbReview ->
                assert(calculatedTbReview!!.replyCount == 1L)
            }
            tbReplyRepository.findAll().also { tbReplyList ->
                assert(tbReplyList.size == 1)

                replyService.postReReply(memberInfo.mId, ReplyRequest("대댓글입니다."), tbReplyList[0].replySeq!!)
                        .also { reReply ->
                            assert(reReply.isSuccess)
                            assert(reReply.reply!!.content == "대댓글입니다.")

                            tbReplyRepository.findAll().also { tbReplyList2 ->
                                assert(tbReplyList2.size == 2)
                                assert(tbReplyList2[1].depth == 1)
                                assert(tbReplyList2[1].replySeqParent == tbReplyList2[0].replySeq)
                            }
                            val calculatedTbReview2 = tbReviewRepository.findByReviewSeq(tbTopicReview.reviewSeq)
                            assert(calculatedTbReview2!!.replyCount == 2L)
                        }
            }
        }
    }

    @Test
    fun `saveReReply 이모지`() {
        val memberInfo = setMemberAndUserData(100)

        val prod1 = givenProd(100.toBigInteger(), 10)

        val orderInfo = setOrderInfo(memberInfo.mId, prod1.prodNo)

        val topic = setTopicData("TEST1")

        productServiceV4.postReview(memberInfo.mId, "APP", orderInfo.orderOptNo,
                                    ReviewRequestV4(
                                            5,
                                            "테스트",
                                            listOf(),
                                            listOf(TopicRequest(topic.topicSeq!!, FilterChipType.TOPIC)),
                                            OgTagInfo()
                                    ))

        val tbTopicReview = tbTopicReviewRepository.findAll().find { it.topicSeq == topic.topicSeq }!!
        val tbReview = tbReviewRepository.findAll().find { it.content == "테스트" }

        replyService.postReply(tbReview!!.reviewSeq!!, memberInfo.mId, ReplyRequest("댓글입니다.")).also {
            assert(it.isSuccess)
            assert(it.reply!!.content == "댓글입니다.")
            tbReviewRepository.findByReviewSeq(tbTopicReview.reviewSeq).also { calculatedTbReview ->
                assert(calculatedTbReview!!.replyCount == 1L)
            }
            tbReplyRepository.findAll().also { tbReplyList ->
                assert(tbReplyList.size == 1)

                replyService.postReReply(memberInfo.mId, ReplyRequest("대댓글입니다.😀"), tbReplyList[0].replySeq!!)
                        .also { reReply ->
                            assert(reReply.isSuccess)
                            assert(reReply.reply!!.content == "대댓글입니다.😀")

                            tbReplyRepository.findAll().also { tbReplyList2 ->
                                assert(tbReplyList2.size == 2)
                                assert(tbReplyList2[1].depth == 1)
                                assert(tbReplyList2[1].replySeqParent == tbReplyList2[0].replySeq)
                            }
                            val calculatedTbReview2 = tbReviewRepository.findByReviewSeq(tbTopicReview.reviewSeq)
                            assert(calculatedTbReview2!!.replyCount == 2L)
                        }
            }
        }
    }

    @Test
    fun deleteReply() {
        val memberInfo = setMemberAndUserData(100)

        val prod1 = givenProd(100.toBigInteger(), 10)

        val orderInfo = setOrderInfo(memberInfo.mId, prod1.prodNo)

        val topic = setTopicData("TEST1")

        productServiceV4.postReview(memberInfo.mId, "APP", orderInfo.orderOptNo,
                                    ReviewRequestV4(
                                            5,
                                            "테스트",
                                            listOf(),
                                            listOf(TopicRequest(topic.topicSeq!!, FilterChipType.TOPIC)),
                                            OgTagInfo()
                                    ))

        val tbTopicReview = tbTopicReviewRepository.findAll().find { it.topicSeq == topic.topicSeq }!!
        val tbReview = tbReviewRepository.findAll().find { it.content == "테스트" }

        replyService.postReply(tbReview!!.reviewSeq!!, memberInfo.mId, ReplyRequest("댓글입니다.")).also {
            assert(it.isSuccess)

            val calculatedTbReview = tbReviewRepository.findByReviewSeq(tbTopicReview.reviewSeq)
            assert(calculatedTbReview!!.replyCount == 1L)

            tbReplyRepository.findAll().also { tbReplyList ->
                assert(tbReplyList.size == 1)
                replyService.deleteReply(memberInfo.mId, tbReplyList[0].replySeq!!).also {
                    val calculatedTbReview2 = tbReviewRepository.findByReviewSeq(tbTopicReview.reviewSeq)
                    assert(calculatedTbReview2!!.replyCount == 0L)
                }
            }
        }
    }

    @Test
    fun saveAndCancelReplyHelpful() {
        val memberInfo = setMemberAndUserData(100)

        val prod1 = givenProd(100.toBigInteger(), 10)

        val orderInfo = setOrderInfo(memberInfo.mId, prod1.prodNo)

        val topic = setTopicData("TEST1")

        productServiceV4.postReview(memberInfo.mId, "APP", orderInfo.orderOptNo,
                                    ReviewRequestV4(
                                            5,
                                            "테스트",
                                            listOf(),
                                            listOf(TopicRequest(topic.topicSeq!!, FilterChipType.TOPIC)),
                                            OgTagInfo()
                                    ))

        val tbTopicReview = tbTopicReviewRepository.findAll().find { it.topicSeq == topic.topicSeq }!!
        val tbReview = tbReviewRepository.findAll().find { it.content == "테스트" }

        replyService.postReply(tbReview!!.reviewSeq!!, memberInfo.mId, ReplyRequest("댓글입니다.")).also {
            assert(it.isSuccess)
            tbReplyRepository.findAll().also { tbReplyList ->
                assert(tbReplyList.size == 1)

                replyService.putHelpfulReply(tbReplyList[0].replySeq!!, orderInfo.orderMId).also { response ->
                    assert(response.isSuccess)
                    assert(response.isHelpful)
                    assert(response.helpfulCount == 1.toLong())
                }

                replyService.putHelpfulReply(tbReplyList[0].replySeq!!, orderInfo.orderMId).also { response ->
                    assert(response.isSuccess)
                    assert(!response.isHelpful)
                    assert(response.helpfulCount == 0.toLong())
                }
                val calculatedTbReview = tbReviewRepository.findByReviewSeq(tbTopicReview.reviewSeq)
                assert(calculatedTbReview!!.replyCount == 1L)
            }
        }
    }

    @Test
    fun getReplyList() {
        val memberInfo = setMemberAndUserData(100)
        val memberInfo2 = setMemberAndUserData(101)

        val prod1 = givenProd(100.toBigInteger(), 10)

        val orderInfo = setOrderInfo(memberInfo.mId, prod1.prodNo)

        val topic = setTopicData("TEST1")

        productServiceV4.postReview(memberInfo.mId, "APP", orderInfo.orderOptNo,
                                    ReviewRequestV4(
                                            5,
                                            "테스트",
                                            listOf(),
                                            listOf(TopicRequest(topic.topicSeq!!, FilterChipType.TOPIC)),
                                            OgTagInfo()
                                    ))

        val tbReview = tbReviewRepository.findAll().find { it.content == "테스트" }

        reviewServiceV4.postGeneral(memberInfo.mId, "APP",
                                    ReviewRequestV4(
                                            5,
                                            "테스트2",
                                            listOf(),
                                            listOf(TopicRequest(topic.topicSeq!!, FilterChipType.TOPIC)),
                                            OgTagInfo()
                                    ))

        val tbReview2 = tbReviewRepository.findAll().find { it.content == "테스트2" }

        replyService.postReply(tbReview!!.reviewSeq!!, memberInfo.mId, ReplyRequest("댓글입니다.1"))
        val reply1 = tbReplyRepository.findAll().find { it.comment == "댓글입니다.1" }!!
        replyService.postReply(tbReview.reviewSeq!!, memberInfo2.mId, ReplyRequest("댓글입니다.2"))
        val reply2 = tbReplyRepository.findAll().find { it.comment == "댓글입니다.2" }!!
        replyService.postReply(tbReview.reviewSeq!!, memberInfo2.mId, ReplyRequest("댓글입니다.3"))
        val reply3 = tbReplyRepository.findAll().find { it.comment == "댓글입니다.3" }!!

        tbReplyRepository.save(
                reply1.apply {
                    this.regDt = LocalDateTime.now().minusHours(2).minusMinutes(1).toDate()
                }
        )

        tbReplyRepository.save(
                reply2.apply {
                    this.regDt = LocalDateTime.now().minusDays(7).toDate()
                }
        )
        tbReplyRepository.save(
                reply3.apply {
                    this.regDt = LocalDateTime.now().toDate()
                }
        )

        replyService.postReReply(memberInfo2.mId, ReplyRequest("대댓글입니다.1"), reply2.replySeq!!)
        val reReply1 = tbReplyRepository.findAll().find { it.comment == "대댓글입니다.1" }!!
        replyService.postReReply(memberInfo.mId, ReplyRequest("대댓글입니다.2"), reply2.replySeq!!)
        val reReply2 = tbReplyRepository.findAll().find { it.comment == "대댓글입니다.2" }!!
        replyService.postReReply(memberInfo2.mId, ReplyRequest("대댓글입니다.3"), reply1.replySeq!!)
        val reReply3 = tbReplyRepository.findAll().find { it.comment == "대댓글입니다.3" }!!
        replyService.postReReply(memberInfo.mId, ReplyRequest("대댓글입니다.4"), reply3.replySeq!!)
        val reReply4 = tbReplyRepository.findAll().find { it.comment == "대댓글입니다.4" }!!

        tbReplyRepository.save(
                reReply1.apply {
                    this.regDt = LocalDateTime.now().minusMonths(1).toDate()
                }
        )

        tbReplyRepository.save(
                reReply2.apply {
                    this.regDt = LocalDateTime.now().minusHours(3).minusMinutes(1).toDate()
                }
        )
        tbReplyRepository.save(
                reReply3.apply {
                    this.regDt = LocalDateTime.now().minusHours(8).minusMinutes(1).toDate()
                }
        )

        tbReplyRepository.save(
                reReply4.apply {
                    this.regDt = LocalDateTime.now().toDate()
                }
        )

        replyService.putHelpfulReply(reply3.replySeq!!, memberInfo.mId)
        replyService.putHelpfulReply(reply2.replySeq!!, memberInfo2.mId)
        replyService.putHelpfulReply(reReply2.replySeq!!, memberInfo.mId)
        replyService.putHelpfulReply(reReply2.replySeq!!, memberInfo2.mId)

        replyService.getReplyList(tbReview.reviewSeq!!, memberInfo.mId).also {
            assert(it.size == 7)
            assert(it[0].replySeq == reply3.replySeq!!)
            assert(it[1].replySeq == reReply4.replySeq!!)
            assert(it[2].replySeq == reply2.replySeq!!)
            assert(it[3].replySeq == reReply1.replySeq!!)
            assert(it[4].replySeq == reReply2.replySeq!!)
            assert(it[5].replySeq == reply1.replySeq!!)
            assert(it[6].replySeq == reReply3.replySeq!!)

            assert(it[0].helpfulCount == 1)
            assert(it[1].helpfulCount == 0)
            assert(it[2].helpfulCount == 1)
            assert(it[3].helpfulCount == 0)
            assert(it[4].helpfulCount == 2)
            assert(it[5].helpfulCount == 0)
            assert(it[6].helpfulCount == 0)

            assert(!it[0].isMine)
            assert(it[1].isMine)
            assert(!it[2].isMine)
            assert(!it[3].isMine)
            assert(it[4].isMine)
            assert(it[5].isMine)
            assert(!it[6].isMine)

            assert(it[0].isLike)
            assert(!it[1].isLike)
            assert(!it[2].isLike)
            assert(!it[3].isLike)
            assert(it[4].isLike)
            assert(!it[5].isLike)
            assert(!it[6].isLike)

            assert(it[0].regDate == "방금")
            assert(it[1].regDate == "방금")
            assert(it[2].regDate == it[2].regDt.toDateString(DF_GENERAL_DOT_DATE_PATTERN))
            assert(it[3].regDate == it[3].regDt.toDateString(DF_GENERAL_DOT_DATE_PATTERN))
            assert(it[4].regDate == "3시간 전")
            assert(it[5].regDate == "2시간 전")
            assert(it[6].regDate == "8시간 전")
        }

        replyService.getReplyList(tbReview.reviewSeq!!, memberInfo2.mId).also {
            assert(it[0].isMine)
            assert(!it[1].isMine)
            assert(it[2].isMine)
            assert(it[3].isMine)
            assert(!it[4].isMine)
            assert(!it[5].isMine)
            assert(it[6].isMine)

            assert(!it[0].isLike)
            assert(!it[1].isLike)
            assert(it[2].isLike)
            assert(!it[3].isLike)
            assert(it[4].isLike)
            assert(!it[5].isLike)
            assert(!it[6].isLike)
        }

        replyService.getReplyList(tbReview2!!.reviewSeq!!, memberInfo.mId).also {
            assert(it.isEmpty())
        }
    }

    @Test
    fun `getReplyList - 내가 신고한 유저의 댓글-대댓글의 isUserReported=ture여야 한다`() {
        val memberInfo = setMemberAndUserData(100)
        val memberInfo2 = setMemberAndUserData(101)

        val prod1 = givenProd(100.toBigInteger(), 10)

        val orderInfo = setOrderInfo(memberInfo.mId, prod1.prodNo)

        val topic = setTopicData("TEST1")

        productServiceV4.postReview(memberInfo.mId, "APP", orderInfo.orderOptNo,
                                    ReviewRequestV4(
                                            5,
                                            "테스트",
                                            listOf(),
                                            listOf(TopicRequest(topic.topicSeq!!, FilterChipType.TOPIC)),
                                            OgTagInfo()
                                    ))

        val tbReview = tbReviewRepository.findAll().find { it.content == "테스트" }

        reviewServiceV4.postGeneral(memberInfo.mId, "APP",
                                    ReviewRequestV4(
                                            5,
                                            "테스트2",
                                            listOf(),
                                            listOf(TopicRequest(topic.topicSeq!!, FilterChipType.TOPIC)),
                                            OgTagInfo()
                                    ))

        val tbReview2 = tbReviewRepository.findAll().find { it.content == "테스트2" }

        replyService.postReply(tbReview!!.reviewSeq!!, memberInfo.mId, ReplyRequest("댓글입니다.1"))
        val reply1 = tbReplyRepository.findAll().find { it.comment == "댓글입니다.1" }!!
        replyService.postReply(tbReview.reviewSeq!!, memberInfo2.mId, ReplyRequest("댓글입니다.2"))
        val reply2 = tbReplyRepository.findAll().find { it.comment == "댓글입니다.2" }!!
        replyService.postReply(tbReview.reviewSeq!!, memberInfo2.mId, ReplyRequest("댓글입니다.3"))
        val reply3 = tbReplyRepository.findAll().find { it.comment == "댓글입니다.3" }!!

        tbReplyRepository.save(
                reply1.apply {
                    this.regDt = LocalDateTime.now().minusHours(2).minusMinutes(1).toDate()
                }
        )

        tbReplyRepository.save(
                reply2.apply {
                    this.regDt = LocalDateTime.now().minusDays(7).toDate()
                }
        )
        tbReplyRepository.save(
                reply3.apply {
                    this.regDt = LocalDateTime.now().toDate()
                }
        )

        replyService.postReReply(memberInfo2.mId, ReplyRequest("대댓글입니다.1"), reply2.replySeq!!)
        val reReply1 = tbReplyRepository.findAll().find { it.comment == "대댓글입니다.1" }!!
        replyService.postReReply(memberInfo.mId, ReplyRequest("대댓글입니다.2"), reply2.replySeq!!)
        val reReply2 = tbReplyRepository.findAll().find { it.comment == "대댓글입니다.2" }!!
        replyService.postReReply(memberInfo2.mId, ReplyRequest("대댓글입니다.3"), reply1.replySeq!!)
        val reReply3 = tbReplyRepository.findAll().find { it.comment == "대댓글입니다.3" }!!
        replyService.postReReply(memberInfo.mId, ReplyRequest("대댓글입니다.4"), reply3.replySeq!!)
        val reReply4 = tbReplyRepository.findAll().find { it.comment == "대댓글입니다.4" }!!

        tbReplyRepository.save(
                reReply1.apply {
                    this.regDt = LocalDateTime.now().minusMonths(1).toDate()
                }
        )

        tbReplyRepository.save(
                reReply2.apply {
                    this.regDt = LocalDateTime.now().minusHours(3).minusMinutes(1).toDate()
                }
        )
        tbReplyRepository.save(
                reReply3.apply {
                    this.regDt = LocalDateTime.now().minusHours(8).minusMinutes(1).toDate()
                }
        )

        tbReplyRepository.save(
                reReply4.apply {
                    this.regDt = LocalDateTime.now().toDate()
                }
        )

        tbUserReportRepository.save(DefaultObjectCreator.getTbUserReport.apply {
            this.reportedMId = memberInfo2.mId
            this.reportMId = memberInfo.mId
        })
        /*
        memberInfo = 100
        memberInfo2 = 101
        memberInfo -> memberInfo2 신고
        12020
         */

        val mIdEnc0 = ReviewCryptoUtil.encrypt(memberInfo.mId)
        val mIdEnc1 = ReviewCryptoUtil.encrypt(memberInfo2.mId)


        var list = mutableListOf<ReplyDetail>()
        replyService.getReplyList(tbReview.reviewSeq!!, memberInfo.mId).also {
            list = it.filter { doc -> doc.mId == mIdEnc1 }.toMutableList()
            assertEquals(list.size, 4)
            assertEquals(list[0].isUserReported, true)
            assertEquals(list[1].isUserReported , true)
            assertEquals(list[2].isUserReported , true)
            assertEquals(list[3].isUserReported , true)
        }

        replyService.getReplyResponse(list[0].replySeq, 100, true).also {
            assertEquals(it.reply!!.isUserReported , true)
        }
        replyService.getReplyResponse(list[1].replySeq, 100, true).also {
            assertEquals(it.reply!!.isUserReported , true)
        }
        replyService.getReplyResponse(list[2].replySeq, 100, true).also {
            assertEquals(it.reply!!.isUserReported , true)
        }
        replyService.getReplyResponse(list[3].replySeq, 100, true).also {
            assertEquals(it.reply!!.isUserReported , true)
        }

        replyService.getReplyResponse(reReply4.replySeq, 101, true).also {
            assertEquals(it.reply!!.isUserReported , false)
        }
    }

    @Test
    fun `putReplyReport - 신고 시, 누적 신고가 3 이상이면 블라인드 처리된다`() {
        val headerMId = MyPageReviewData.wmpMId
        val reviewSeq: BigInteger
        val replySeq: BigInteger
        val reportRequest = ReportRequest(reportType = Review20ReportType.ABUSE,
                                          comment = "신고합니다.")

        DefaultObjectCreator.getTbReview.apply {
            reportCount = 3
        }.also {
            tbReviewRepository.save(it)
            reviewSeq = it.reviewSeq!!
        }

        DefaultObjectCreator.getTbReply.apply {
            reportCount = 3
            this.reviewSeq = reviewSeq
        }.also {
            tbReplyRepository.save(it)
            replySeq = it.replySeq!!
        }

        mutableListOf<TbReplyReport>().apply {
            (1..3).forEach { i ->
                this.add(DefaultObjectCreator.getTbReplyReport.apply {
                    this.replySeq = replySeq
                    reportMId = i.toLong()
                })
            }
        }.also {
            tbReplyReportRepository.saveAll(it)
        }

        DefaultObjectCreator.getTbViewBasicMemberInfo.apply {
            this.mId = headerMId
            userId = "yololza"
            userName = "양준열"
            userStatus = UserStatus.NORMAL
        }.also {
            tbViewBasicMemberInfoRepository.save(it)
        }

        // 누적 신고가 3 이상이므로 블라인드 처리됨
        replyService.postReplyReport(headerMId, replySeq, reportRequest).run {
            assertEquals(true, isSuccess, "isSuccess")
        }

        tbReplyRepository.findAll().run {
            assertEquals(1, count(), "리뷰")

            forEach {
                assertEquals(replySeq, it.replySeq, "replySeq")
                assertEquals(YnFlag.Const.Y, it.blindYn, "blindYn")
                assertEquals(4, it.reportCount, "reportCount")
            }
        }
    }

    @Test
    fun `putReplyReportCancel - 신고 해제 하기, 신고수가 3(블라인드)인 리뷰를 신고 해제할 경우 non 블라인드 처리된다`() {
        val headerMId = MyPageReviewData.wmpMId
        val reviewSeq: BigInteger
        val replySeq: BigInteger
        val reportRequest = ReportRequest(reportType = Review20ReportType.ABUSE,
                                          comment = "신고합니다.")

        DefaultObjectCreator.getTbReview.apply {
            reportCount = 2
        }.also {
            tbReviewRepository.save(it)

            reviewSeq = it.reviewSeq!!
        }

        val tbReply = DefaultObjectCreator.getTbReply.apply {
            reportCount = 2
            this.reviewSeq = reviewSeq
        }.also {
            tbReplyRepository.save(it)
            replySeq = it.replySeq!!
        }

        val replyReports = mutableListOf<TbReplyReport>().apply {
            (1..2).forEach { i ->
                this.add(DefaultObjectCreator.getTbReplyReport.apply {
                    this.replySeq = replySeq
                    reportMId = i.toLong()
                })
            }
        }.also {
            tbReplyReportRepository.saveAll(it)
        }

        DefaultObjectCreator.getTbViewBasicMemberInfo.apply {
            this.mId = headerMId
            userId = "yololza"
            userName = "양준열"
            userStatus = UserStatus.NORMAL
        }.also {
            tbViewBasicMemberInfoRepository.save(it)
        }

        tbUserRepository.save(
                DefaultObjectCreator.getTbUser.apply {
                    this.mId = tbReply.mId
                }
        )

        // 신고 -> 블라인드 됨
        replyService.postReplyReport(headerMId, replySeq, reportRequest).run {
            assertEquals(true, isSuccess, "isSuccess")
        }

        tbReplyRepository.findAll().run {
            assertEquals(1, count(), "댓글")

            forEach {
                assertEquals(replySeq, it.replySeq, "replySeq")
                assertEquals(YnFlag.Const.Y, it.blindYn, "blindYn")
                assertEquals(3, it.reportCount, "reportCount")
            }
        }

        // 해제
        replyService.putReplyReportCancel(headerMId, replySeq, true)

        tbReplyRepository.findAll().run {
            assertEquals(1, count(), "리뷰")

            forEach {
                assertEquals(replySeq, it.replySeq, "replySeq")
                assertEquals(YnFlag.Const.N, it.blindYn, "blindYn")
                assertEquals(2, it.reportCount, "reportCount")
            }
        }

        tbReplyReportRepository.findAll().run {
            assertEquals(3, count(), "신고 카운트")

            forEach {
                when (it.reportSeq) {
                    replyReports[0].reportSeq,
                    replyReports[1].reportSeq -> {
                        assertTrue(YnFlag.isN(it.delYn), "delYn")
                    }
                    else                      -> {
                        assertEquals(replySeq, it.replySeq, "replySeq")
                        assertTrue(YnFlag.isY(it.delYn), "delYn")
                    }
                }
            }
        }

        replyService.getReplyResponse(replySeq, headerMId, true).run {
            assertEquals(false, this.reply!!.isReport, "신고 여부")
        }
    }

    @Test
    fun `리뷰 댓글 대댓글 조회 - 신고 및 블라인드 해제`() {
        val memberInfo = setMemberAndUserData(100)
        val memberInfo2 = setMemberAndUserData(101)
        val memberInfo3 = setMemberAndUserData(102)
        val memberInfo4 = setMemberAndUserData(103)

        val prod1 = givenProd(100.toBigInteger(), 10)

        val orderInfo = setOrderInfo(memberInfo.mId, prod1.prodNo)

        val topic = setTopicData("TEST1")

        val reportRequest = ReportRequest(reportType = Review20ReportType.ABUSE,
                                          comment = "신고합니다.")

        productServiceV4.postReview(memberInfo.mId, "APP", orderInfo.orderOptNo,
                                    ReviewRequestV4(
                                            5,
                                            "테스트",
                                            listOf(),
                                            listOf(TopicRequest(topic.topicSeq!!, FilterChipType.TOPIC)),
                                            OgTagInfo()
                                    ))

        val tbReview = tbReviewRepository.findAll().find { it.content == "테스트" }!!

        replyService.postReply(tbReview.reviewSeq!!, memberInfo.mId, ReplyRequest("댓글입니다.1"))
        val reply1 = tbReplyRepository.findAll().find { it.comment == "댓글입니다.1" }!!
        replyService.postReply(tbReview.reviewSeq!!, memberInfo2.mId, ReplyRequest("댓글입니다.2"))
        val reply2 = tbReplyRepository.findAll().find { it.comment == "댓글입니다.2" }!!
        replyService.postReply(tbReview.reviewSeq!!, memberInfo3.mId, ReplyRequest("댓글입니다.3"))
        val reply3 = tbReplyRepository.findAll().find { it.comment == "댓글입니다.3" }!!

        replyService.postReReply(memberInfo2.mId, ReplyRequest("대댓글입니다.1"), reply2.replySeq!!)
        val reReply1 = tbReplyRepository.findAll().find { it.comment == "대댓글입니다.1" }!!

        assertFails { replyService.postReplyReport(memberInfo.mId, reply1.replySeq!!, reportRequest) }

        replyService.postReplyReport(memberInfo.mId, reply2.replySeq!!, reportRequest).also {
            assert(it.isSuccess)
        }
        replyService.postReplyReport(memberInfo3.mId, reply2.replySeq!!, reportRequest).also {
            assert(it.isSuccess)
        }
        replyService.postReplyReport(memberInfo4.mId, reply2.replySeq!!, reportRequest).also {
            assert(it.isSuccess)
        }
        replyService.postReplyReport(memberInfo2.mId, reply1.replySeq!!, reportRequest).also {
            assert(it.isSuccess)
        }

        replyService.postReplyReport(memberInfo.mId, reReply1.replySeq!!, reportRequest)
        replyService.postReplyReport(memberInfo3.mId, reReply1.replySeq!!, reportRequest)
        replyService.postReplyReport(memberInfo4.mId, reReply1.replySeq!!, reportRequest)

        userSnsService.postUserBan(ReviewCryptoUtil.encrypt(memberInfo3.mId), memberInfo.mId)

        replyService.getReplyList(tbReview.reviewSeq!!, memberInfo.mId).also {
            assert(it[0].isBanUser)
            assert(!it[0].isBlind)
            assert(!it[0].isReport)
            assert(it[0].content == reply3.comment)

            assert(!it[1].isBanUser)
            assert(it[1].isBlind)
            assert(it[1].isReport)
            assert(it[1].content == BLIND_REPLY)

            assert(!it[2].isBanUser)
            assert(it[2].isBlind)
            assert(it[2].isReport)
            assert(it[2].content == BLIND_REPLY)

            assert(!it[3].isBanUser)
            assert(!it[3].isBlind)
            assert(!it[3].isReport)
            assert(it[3].content == reply1.comment)
        }

        replyService.getReplyList(tbReview.reviewSeq!!, memberInfo2.mId).also {
            assert(!it[0].isBanUser)
            assert(!it[0].isBlind)
            assert(!it[0].isReport)
            assert(it[0].content == reply3.comment)

            assert(!it[1].isBanUser)
            assert(it[1].isBlind)
            assert(!it[1].isReport)
            assert(it[1].content == BLIND_REPLY)

            assert(!it[2].isBanUser)
            assert(it[2].isBlind)
            assert(!it[2].isReport)
            assert(it[2].content == BLIND_REPLY)

            assert(!it[3].isBanUser)
            assert(!it[3].isBlind)
            assert(it[3].isReport)
            assert(it[3].content == reply1.comment)
        }

        replyService.putReplyReportCancel(memberInfo.mId, reReply1.replySeq!!, true).also {
            assert(it.isSuccess)
            assert(!it.reply!!.isBlind)
            assert(it.reply!!.content == reReply1.comment)
        }
    }

    @Test
    fun `리뷰 댓글 대댓글 조회 - 삭제 and (대댓글이거나 대댓글이없는 댓글) 일 경우 리스트에서 제거`() {
        val memberInfo = setMemberAndUserData(100)
        val memberInfo2 = setMemberAndUserData(101)
        val memberInfo3 = setMemberAndUserData(102)

        val prod1 = givenProd(100.toBigInteger(), 10)

        val orderInfo = setOrderInfo(memberInfo.mId, prod1.prodNo)

        productServiceV4.postReview(memberInfo.mId, "APP", orderInfo.orderOptNo,
                                    ReviewRequestV4(
                                            5,
                                            "테스트",
                                            listOf(),
                                            listOf(),
                                            OgTagInfo()
                                    ))

        val tbReview = tbReviewRepository.findAll().find { it.content == "테스트" }

        replyService.postReply(tbReview!!.reviewSeq!!, memberInfo.mId, ReplyRequest("댓글입니다.1"))
        val reply1 = tbReplyRepository.findAll().find { it.comment == "댓글입니다.1" }
        replyService.postReply(tbReview.reviewSeq!!, memberInfo3.mId, ReplyRequest("댓글입니다.3"))
        val reply2 = tbReplyRepository.findAll().find { it.comment == "댓글입니다.3" }

        replyService.postReReply(memberInfo2.mId, ReplyRequest("대댓글입니다.1"), reply1!!.replySeq!!)
        val reReply1 = tbReplyRepository.findAll().find { it.comment == "대댓글입니다.1" }!!

        replyService.deleteReply(memberInfo3.mId, reply2!!.replySeq!!).also {
            assert(it.isSuccess)

            replyService.getReplyList(tbReview.reviewSeq!!, memberInfo.mId).also {
                assert(it.size == 2)
            }
        }

        replyService.deleteReply(memberInfo2.mId, reReply1.replySeq!!).also {
            assert(it.isSuccess)

            replyService.getReplyList(tbReview.reviewSeq!!, memberInfo.mId).also {
                assert(it.size == 1)
            }
        }

        replyService.deleteReply(memberInfo.mId, reply1.replySeq!!).also {
            assert(it.isSuccess)

            replyService.getReplyList(tbReview.reviewSeq!!, memberInfo.mId).also {
                assert(it.isEmpty())
            }
        }
    }

    @Test
    fun `리뷰 댓글 대댓글 조회 - 랭킹배지 조회`() {
        val memberInfo = setMemberAndUserData(100)
        val memberInfo2 = setMemberAndUserData(101)
        val memberInfo3 = setMemberAndUserData(102)

        val prod1 = givenProd(100.toBigInteger(), 10)

        val orderInfo = setOrderInfo(memberInfo.mId, prod1.prodNo)

        val topic = setTopicData("TEST1")

        userRankingRepository.save(
                DefaultObjectCreator.getTbUserRanking
        )

        userRankingDailyRepository.save(
                DefaultObjectCreator.getTbUserRankingDaily.apply {
                    this.mId = memberInfo.mId
                }
        )

        productServiceV4.postReview(memberInfo.mId, "APP", orderInfo.orderOptNo,
                                    ReviewRequestV4(
                                            5,
                                            "테스트",
                                            listOf(),
                                            listOf(TopicRequest(topic.topicSeq!!, FilterChipType.TOPIC)),
                                            OgTagInfo()
                                    ))

        val tbReview = tbReviewRepository.findAll().find { it.content == "테스트" }

        replyService.postReply(tbReview!!.reviewSeq!!, memberInfo.mId, ReplyRequest("댓글입니다.1"))
        val reply1 = tbReplyRepository.findAll().find { it.comment == "댓글입니다.1" }
        replyService.postReply(tbReview.reviewSeq!!, memberInfo2.mId, ReplyRequest("댓글입니다.2"))
        val reply2 = tbReplyRepository.findAll().find { it.comment == "댓글입니다.2" }
        replyService.postReply(tbReview.reviewSeq!!, memberInfo3.mId, ReplyRequest("댓글입니다.3"))
        val reply3 = tbReplyRepository.findAll().find { it.comment == "댓글입니다.3" }

        tbReplyRepository.save(
                reply1.apply {
                    this!!.regDt = LocalDateTime.now().minusHours(2).minusMinutes(1).toDate()
                }!!
        )

        tbReplyRepository.save(
                reply2.apply {
                    this!!.regDt = LocalDateTime.now().minusDays(7).toDate()
                }!!
        )
        tbReplyRepository.save(
                reply3.apply {
                    this!!.regDt = LocalDateTime.now().toDate()
                }!!
        )

        replyService.getReplyList(tbReview.reviewSeq!!, memberInfo.mId).also {
            assert(it[0].badge.userRanking == null)
            assert(it[1].badge.userRanking == null)
            assert(it[2].badge.userRanking != null)
        }
    }

    @Test
    fun `댓글 대댓글 조회 - 페이징 `() {
        val memberInfo = setMemberAndUserData(100)

        val prod1 = givenProd(100.toBigInteger(), 10)

        val orderInfo = setOrderInfo(memberInfo.mId, prod1.prodNo)

        val topic = setTopicData("TEST1")

        productServiceV4.postReview(memberInfo.mId, "APP", orderInfo.orderOptNo,
                                    ReviewRequestV4(
                                            5,
                                            "테스트",
                                            listOf(),
                                            listOf(TopicRequest(topic.topicSeq!!, FilterChipType.TOPIC)),
                                            OgTagInfo()
                                    ))

        val tbReview = tbReviewRepository.findAll().find { it.content == "테스트" }!!

        for (i: Int in 1..100) {
            replyService.postReply(tbReview.reviewSeq!!, memberInfo.mId, ReplyRequest("댓글입니다. $i"))
        }

        val reply100 = tbReplyRepository.findAll().find { it.comment == "댓글입니다. 100" }!!
        val reply95 = tbReplyRepository.findAll().find { it.comment == "댓글입니다. 95" }!!
        val reply93 = tbReplyRepository.findAll().find { it.comment == "댓글입니다. 93" }!!

        replyService.postReReply(memberInfo.mId, ReplyRequest("대댓글입니다. 1"), reply100.replySeq!!)
        replyService.postReReply(memberInfo.mId, ReplyRequest("대댓글입니다. 2"), reply95.replySeq!!)
        replyService.postReReply(memberInfo.mId, ReplyRequest("대댓글입니다. 3"), reply95.replySeq!!)
        replyService.postReReply(memberInfo.mId, ReplyRequest("대댓글입니다. 4"), reply100.replySeq!!)
        replyService.postReReply(memberInfo.mId, ReplyRequest("대댓글입니다. 5"), reply93.replySeq!!)
        replyService.postReReply(memberInfo.mId, ReplyRequest("대댓글입니다. 6"), reply95.replySeq!!)

        replyService.getReplyList(tbReview.reviewSeq!!, memberInfo.mId).also {
            assert(it.size == 20)
            assert(it[0].content == "댓글입니다. 100")
            assert(it[1].content == "대댓글입니다. 1")
            assert(it[2].content == "대댓글입니다. 4")
            assert(it[3].content == "댓글입니다. 99")
            assert(it[4].content == "댓글입니다. 98")
            assert(it[5].content == "댓글입니다. 97")
            assert(it[6].content == "댓글입니다. 96")
            assert(it[7].content == "댓글입니다. 95")
            assert(it[8].content == "대댓글입니다. 2")
            assert(it[9].content == "대댓글입니다. 3")
            assert(it[10].content == "대댓글입니다. 6")
            assert(it[11].content == "댓글입니다. 94")
            assert(it[12].content == "댓글입니다. 93")
            assert(it[13].content == "대댓글입니다. 5")
            assert(it[14].content == "댓글입니다. 92")
            assert(it[15].content == "댓글입니다. 91")
            assert(it[16].content == "댓글입니다. 90")
            assert(it[17].content == "댓글입니다. 89")
            assert(it[18].content == "댓글입니다. 88")
            assert(it[19].content == "댓글입니다. 87")
        }

        replyService.getReplyList(tbReview.reviewSeq!!, memberInfo.mId, limit = 10).also {
            assert(it.size == 10)
            assert(it[0].content == "댓글입니다. 100")
            assert(it[1].content == "대댓글입니다. 1")
            assert(it[2].content == "대댓글입니다. 4")
            assert(it[3].content == "댓글입니다. 99")
            assert(it[4].content == "댓글입니다. 98")
            assert(it[5].content == "댓글입니다. 97")
            assert(it[6].content == "댓글입니다. 96")
            assert(it[7].content == "댓글입니다. 95")
            assert(it[8].content == "대댓글입니다. 2")
            assert(it[9].content == "대댓글입니다. 3")
        }

        replyService.getReplyList(tbReview.reviewSeq!!, memberInfo.mId,
                                  tbReplyRepository.findAll().find { it.comment == "댓글입니다. 95" }!!.replySeq
        ).also {
            assert(it.size == 20)
            assert(it[0].content == "대댓글입니다. 2")
            assert(it[1].content == "대댓글입니다. 3")
            assert(it[2].content == "대댓글입니다. 6")
            assert(it[3].content == "댓글입니다. 94")
            assert(it[4].content == "댓글입니다. 93")
            assert(it[5].content == "대댓글입니다. 5")
            assert(it[6].content == "댓글입니다. 92")
            assert(it[7].content == "댓글입니다. 91")
            assert(it[8].content == "댓글입니다. 90")
            assert(it[9].content == "댓글입니다. 89")
            assert(it[10].content == "댓글입니다. 88")
            assert(it[11].content == "댓글입니다. 87")
        }

        replyService.getReplyList(tbReview.reviewSeq!!, memberInfo.mId,
                                  tbReplyRepository.findAll().find { it.comment == "댓글입니다. 95" }!!.replySeq,
                                  tbReplyRepository.findAll().find { it.comment == "대댓글입니다. 3" }!!.replySeq
        ).also {
            assert(it.size == 20)
            assert(it[0].content == "대댓글입니다. 6")
            assert(it[1].content == "댓글입니다. 94")
            assert(it[2].content == "댓글입니다. 93")
            assert(it[3].content == "대댓글입니다. 5")
            assert(it[4].content == "댓글입니다. 92")
            assert(it[5].content == "댓글입니다. 91")
            assert(it[6].content == "댓글입니다. 90")
            assert(it[7].content == "댓글입니다. 89")
            assert(it[8].content == "댓글입니다. 88")
            assert(it[9].content == "댓글입니다. 87")
        }

        replyService.deleteReply(memberInfo.mId,
                                 tbReplyRepository.findAll().find { it.comment == "댓글입니다. 97" }!!.replySeq!!)
        replyService.deleteReply(memberInfo.mId,
                                 tbReplyRepository.findAll().find { it.comment == "대댓글입니다. 3" }!!.replySeq!!)

        replyService.getReplyList(tbReview.reviewSeq!!, memberInfo.mId).also {
            assert(it.size == 20)
            assert(it[0].content == "댓글입니다. 100")
            assert(it[1].content == "대댓글입니다. 1")
            assert(it[2].content == "대댓글입니다. 4")
            assert(it[3].content == "댓글입니다. 99")
            assert(it[4].content == "댓글입니다. 98")
            assert(it[5].content == "댓글입니다. 96")
            assert(it[6].content == "댓글입니다. 95")
            assert(it[7].content == "대댓글입니다. 2")
            assert(it[8].content == "대댓글입니다. 6")
            assert(it[9].content == "댓글입니다. 94")
            assert(it[10].content == "댓글입니다. 93")
            assert(it[11].content == "대댓글입니다. 5")
            assert(it[12].content == "댓글입니다. 92")
            assert(it[13].content == "댓글입니다. 91")
            assert(it[14].content == "댓글입니다. 90")
            assert(it[15].content == "댓글입니다. 89")
            assert(it[16].content == "댓글입니다. 88")
            assert(it[17].content == "댓글입니다. 87")
            assert(it[18].content == "댓글입니다. 86")
            assert(it[19].content == "댓글입니다. 85")
        }
    }

    @Test
    fun `댓글 900자 초과`() {
        val memberInfo = setMemberAndUserData(100)

        val prod1 = givenProd(100.toBigInteger(), 10)

        val orderInfo = setOrderInfo(memberInfo.mId, prod1.prodNo)

        val topic = setTopicData("TEST1")

        productServiceV4.postReview(memberInfo.mId, "APP", orderInfo.orderOptNo,
                                    ReviewRequestV4(
                                            5,
                                            "테스트",
                                            listOf(),
                                            listOf(TopicRequest(topic.topicSeq!!, FilterChipType.TOPIC)),
                                            OgTagInfo()
                                    ))

        val tbReview = tbReviewRepository.findAll().find { it.content == "테스트" }!!

        val comment = "일".repeat(901)

        assertFails {
            replyService.postReply(tbReview.reviewSeq!!, memberInfo.mId, ReplyRequest(comment))
        }
    }
}