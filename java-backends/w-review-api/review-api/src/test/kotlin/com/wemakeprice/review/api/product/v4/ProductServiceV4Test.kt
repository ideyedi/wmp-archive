package com.wemakeprice.review.api.product.v4

import com.nhaarman.mockitokotlin2.any
import com.nhaarman.mockitokotlin2.doNothing
import com.wemakeprice.review.DefaultObjectCreator
import com.wemakeprice.review.abstracts.ReviewTestAbstract
import com.wemakeprice.review.api.review.v4.dto.ReviewRequestV4
import com.wemakeprice.review.api.topic.v4.dto.FilterChipType
import com.wemakeprice.review.api.topic.v4.dto.ForWriteFilterChipResponse
import com.wemakeprice.review.api.topic.v4.dto.TopicRequest
import com.wemakeprice.review.common.MessageService
import com.wemakeprice.review.common.OgTagService
import com.wemakeprice.review.common.constants.ReviewExposeFlag
import com.wemakeprice.review.common.constants.TopicConstant.WEMAKEPRICE_REVIEW_TOPIC_NM
import com.wemakeprice.review.dao.wmp_review.repository.*
import com.wemakeprice.review.enums.AttachType
import com.wemakeprice.review.lib.TestV4
import org.junit.Before
import org.junit.Test
import org.junit.experimental.categories.Category
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.mock.mockito.MockBean
import java.math.BigInteger


@Category(TestV4::class)
class ProductServiceV4Test : ReviewTestAbstract() {
    @Autowired
    private lateinit var tbViewBasicMemberInfoRepository: TbViewBasicMemberInfoRepository

    @Autowired
    private lateinit var tbViewBasicProdInfoRepository: TbViewBasicProdInfoRepository

    @Autowired
    private lateinit var tbCategoryRepository: TbCategoryRepository

    @Autowired
    private lateinit var tbViewCategoryGroupLargeRepository: TbViewCategoryGroupLargeRepository

    @Autowired
    private lateinit var tbViewCategoryDivideRepository: TbViewCategoryDivideRepository

    @Autowired
    private lateinit var tbTopicRepository: TbTopicRepository

    @Autowired
    private lateinit var tbViewOrderShippingInfoRepository: TbViewOrderShippingInfoRepository

    @Autowired
    private lateinit var tbReviewRepository: TbReviewRepository

    @Autowired
    private lateinit var tbTopicReviewRepository: TbTopicReviewRepository

    @Autowired
    private lateinit var tbOgTagMetaRepository: TbOgTagMetaRepository

    @Autowired
    private lateinit var tbReviewAttachFileRepository: TbReviewAttachFileRepository

    @Autowired
    private lateinit var tbUserRepository: TbUserRepository

    @Autowired
    private lateinit var productServiceV4: ProductServiceV4

    @Autowired
    private lateinit var ogTagService: OgTagService

    @MockBean
    private lateinit var messageService: MessageService

    @Before
    fun before() {
        doNothing().`when`(messageService).sendMessageReply(any())
        doNothing().`when`(messageService).sendMessageReplyOfReply(any())
        doNothing().`when`(messageService).sendMessageLikeReply(any())
        doNothing().`when`(messageService).sendMessageNewFeed(any())
        doNothing().`when`(messageService).sendMessageFollow(any())

        tbViewBasicMemberInfoRepository.deleteAllInBatch()
        tbViewBasicProdInfoRepository.deleteAllInBatch()
        tbViewCategoryGroupLargeRepository.deleteAllInBatch()
        tbViewCategoryDivideRepository.deleteAllInBatch()
        tbCategoryRepository.deleteAllInBatch()
        tbTopicRepository.deleteAllInBatch()
        tbReviewRepository.deleteAllInBatch()
        tbTopicReviewRepository.deleteAllInBatch()
        tbViewOrderShippingInfoRepository.deleteAllInBatch()
        tbReviewRepository.deleteAllInBatch()
        tbOgTagMetaRepository.deleteAllInBatch()
        tbUserRepository.deleteAllInBatch()
    }


    private fun givenProd(prodNo: BigInteger, dcateCd: Long, reviewDisp: String = ReviewExposeFlag.Expose) =
            tbViewBasicProdInfoRepository.save(
                    DefaultObjectCreator.getTbViewBasicProdInfo.apply {
                        this.prodNo = prodNo
                        this.dcateCd = dcateCd
                        this.reviewDisp = reviewDisp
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

    private fun setCategoryData(gcateCd: Long, dcateCd: Long, dispGcateNm: String) = tbCategoryRepository.save(
            DefaultObjectCreator.getTbCategory.apply {
                this.gcateCd = gcateCd
                this.dispGcateNm = dispGcateNm
            }
    ).also {
        tbViewCategoryGroupLargeRepository.save(DefaultObjectCreator.getTbViewCategoryGroupLarge.apply {
            this.gcateCd = it.gcateCd
        }).also {
            tbViewCategoryDivideRepository.save(DefaultObjectCreator.getTbViewCategoryDivide.apply {
                this.dcateCd = dcateCd
                this.lcateCd = it.lcateCd
            })
        }
    }

    private fun setTopicData(topicName: String) = tbTopicRepository.save(
            DefaultObjectCreator.getTbTopic.apply {
                this.topicName = topicName
            }
    )

    @Test
    fun getProductTopicCategoryList() {
        val prod1 = givenProd(prodNo = 1.toBigInteger(), dcateCd = 10)

        val category1 = setCategoryData(5, prod1.dcateCd, "TEST1")
        val category2 = setCategoryData(10, prod1.dcateCd, "TEST2")

        val tbTopic = setTopicData("TEST1")

        productServiceV4.getProductTopicCategoryListByDcateCd(10).also {
            assert(it.size == 4)
            assert(it.contains(
                    ForWriteFilterChipResponse(
                            chipNm = category1.dispGcateNm,
                            chipType = FilterChipType.CATEGORY,
                            chipCd = category1.gcateCd,
                            chipEditable = false,
                            useYn = true
                    )
            ))
            assert(it.contains(
                    ForWriteFilterChipResponse(
                            chipNm = category2.dispGcateNm,
                            chipType = FilterChipType.CATEGORY,
                            chipCd = category2.gcateCd,
                            chipEditable = false,
                            useYn = true
                    )
            ))
            assert(it.contains(
                    ForWriteFilterChipResponse(
                            chipNm = WEMAKEPRICE_REVIEW_TOPIC_NM,
                            chipType = FilterChipType.WMP_REVIEW,
                            chipCd = 1,
                            chipEditable = false,
                            useYn = true
                    )
            ))
            assert(it.contains(
                    ForWriteFilterChipResponse(
                            chipNm = tbTopic.topicName,
                            chipType = FilterChipType.TOPIC,
                            chipCd = tbTopic.topicSeq!!.toLong(),
                            chipEditable = true,
                            useYn = false
                    )
            ))
        }
    }

    @Test
    fun saveReview() {
        val memberInfo = setMemberAndUserData(100)

        val prod1 = givenProd(prodNo = 100.toBigInteger(), dcateCd = 10)

        val orderInfo = setOrderInfo(memberInfo.mId, prod1.prodNo)

        val topic = setTopicData("TEST1")
        val topic2 = setTopicData("TEST2")

        val ogTagMetaInfo = ogTagService.getOgTagInfo("https://internal.example.com/product/700168739")

        productServiceV4.postReview(
                memberInfo.mId,
                "APP",
                orderInfo.orderOptNo,
                ReviewRequestV4(
                        5,
                        "테스트",
                        listOf(),
                        listOf(TopicRequest(topic.topicSeq!!, FilterChipType.TOPIC),
                               TopicRequest(topic2.topicSeq!!, FilterChipType.TOPIC)),
                        ogTagMetaInfo
                )
        )

        val tbTopicReview = tbTopicReviewRepository.findAll().find { it.topicSeq == topic.topicSeq }
        val tbTopicReview2 = tbTopicReviewRepository.findAll().find { it.topicSeq == topic2.topicSeq }
        val tbReview = tbReviewRepository.findByReviewSeq(tbTopicReview!!.reviewSeq)
        val tbOgTagMetaInfo = tbOgTagMetaRepository.findByReviewSeq(tbReview!!.reviewSeq!!)

        assert(tbTopicReview.reviewSeq == tbReview.reviewSeq)
        assert(tbTopicReview2!!.reviewSeq == tbReview.reviewSeq)
        assert(tbReview.orderOptNo == orderInfo.orderOptNo)
        assert(tbOgTagMetaInfo!!.reviewSeq == tbReview.reviewSeq)
    }

    @Test
    fun saveReview_평점만작성가능() {
        val memberInfo = setMemberAndUserData(100)

        val prod1 = givenProd(prodNo = 100.toBigInteger(), dcateCd = 10, reviewDisp = ReviewExposeFlag.UnExpose)

        val orderInfo = setOrderInfo(memberInfo.mId, prod1.prodNo)

        val topic = setTopicData("TEST1")
        val topic2 = setTopicData("TEST2")

        val ogTagMetaInfo = ogTagService.getOgTagInfo("https://internal.example.com/product/700168739")

        val attachFileInfo1 = tbReviewAttachFileRepository.save(DefaultObjectCreator.getTbReviewAttachFile.apply {
            this.reviewSeq = reviewSeq!!
            attachUrl = "https://internal.example.com/review/50/201911/25/6s9l7bieg5dsjkvc.png"
        })

        val attachFileInfo2 = tbReviewAttachFileRepository.save(DefaultObjectCreator.getTbReviewAttachFile.apply {
            this.reviewSeq = reviewSeq!!
            attachUrl = "https://internal.example.com/00/aos_sample.mp4"
            attachType = AttachType.VOD.name
        })

        productServiceV4.postReview(
                memberInfo.mId,
                "APP",
                orderInfo.orderOptNo,
                ReviewRequestV4(
                        5,
                        "테스트",
                        listOf(attachFileInfo1.attachSeq!!, attachFileInfo2.attachSeq!!),
                        listOf(TopicRequest(topic.topicSeq!!, FilterChipType.TOPIC),
                               TopicRequest(topic2.topicSeq!!, FilterChipType.TOPIC)),
                        ogTagMetaInfo
                )
        )

        val tbTopicReview = tbTopicReviewRepository.findAll().find { it.topicSeq == topic.topicSeq }
        val tbTopicReview2 = tbTopicReviewRepository.findAll().find { it.topicSeq == topic2.topicSeq }
        val tbReview = tbReviewRepository.findByReviewSeq(tbTopicReview!!.reviewSeq)
        val tbOgTagMetaInfo = tbOgTagMetaRepository.findByReviewSeq(tbReview!!.reviewSeq!!)

        assert(tbTopicReview.reviewSeq == tbReview.reviewSeq)
        assert(tbTopicReview2!!.reviewSeq == tbReview.reviewSeq)
        assert(tbReview.orderOptNo == orderInfo.orderOptNo)
        assert(tbReview.content == "")
        assert(tbReview.attachCount == 0)
        assert(tbReview.attachVodCount == 0)
        assert(tbOgTagMetaInfo!!.reviewSeq == tbReview.reviewSeq)
    }

    @Test
    fun `saveReview_증복제거된후기로 점수가 계산되어야 한다`() {
        // given
        val preTrimmedContent = "12345"
        val memberInfo = setMemberAndUserData(100)
        val prod1 = givenProd(prodNo = 100.toBigInteger(), dcateCd = 10)
        val orderInfo = setOrderInfo(memberInfo.mId, prod1.prodNo)

        // when
        productServiceV4.postReview(
                memberInfo.mId,
                "APP",
                orderInfo.orderOptNo,
                ReviewRequestV4(
                        5,
                        "123456",
                        listOf(),
                        listOf()
                ),
                preTrimmedContent
        )

        // then
        val tbReview = tbReviewRepository.findByOrderOptNo(orderInfo.orderOptNo)
        assert(tbReview!!.orderOptNo == orderInfo.orderOptNo)
        assert(tbReview.score == 0.5F)
    }

    @Test
    fun `saveReview_증복제거된후기를 파라미터로 안넘겨주면 원본후기로 점수가 계산되어야 한다`() {
        // given
        val memberInfo = setMemberAndUserData(100)
        val prod1 = givenProd(prodNo = 100.toBigInteger(), dcateCd = 10)
        val orderInfo = setOrderInfo(memberInfo.mId, prod1.prodNo)

        // when
        productServiceV4.postReview(
                memberInfo.mId,
                "APP",
                orderInfo.orderOptNo,
                ReviewRequestV4(
                        5,
                        "123456",
                        listOf(),
                        listOf()
                )
        )

        // then
        val tbReview = tbReviewRepository.findByOrderOptNo(orderInfo.orderOptNo)
        assert(tbReview!!.orderOptNo == orderInfo.orderOptNo)
        assert(tbReview.score == 0.6F)
    }

    @Test
    fun `saveReview 이모지`() {
        val memberInfo = setMemberAndUserData(100)

        val prod1 = givenProd(prodNo = 100.toBigInteger(), dcateCd = 10)

        val orderInfo = setOrderInfo(memberInfo.mId, prod1.prodNo)

        val topic = setTopicData("TEST1")
        val topic2 = setTopicData("TEST2")

        val ogTagMetaInfo = ogTagService.getOgTagInfo("https://internal.example.com/product/700168739")

        productServiceV4.postReview(
                memberInfo.mId,
                "APP",
                orderInfo.orderOptNo,
                ReviewRequestV4(
                        5,
                        "테스트😀",
                        listOf(),
                        listOf(TopicRequest(topic.topicSeq!!, FilterChipType.TOPIC),
                               TopicRequest(topic2.topicSeq!!, FilterChipType.TOPIC)),
                        ogTagMetaInfo
                )
        )

        val tbTopicReview = tbTopicReviewRepository.findAll().find { it.topicSeq == topic.topicSeq }
        val tbTopicReview2 = tbTopicReviewRepository.findAll().find { it.topicSeq == topic2.topicSeq }
        val tbReview = tbReviewRepository.findByReviewSeq(tbTopicReview!!.reviewSeq)
        val tbOgTagMetaInfo = tbOgTagMetaRepository.findByReviewSeq(tbReview!!.reviewSeq!!)

        assert(tbTopicReview.reviewSeq == tbReview.reviewSeq)
        assert(tbTopicReview2!!.reviewSeq == tbReview.reviewSeq)
        assert(tbReview.orderOptNo == orderInfo.orderOptNo)
        assert(tbOgTagMetaInfo!!.reviewSeq == tbReview.reviewSeq)
    }
}