package com.wemakeprice.review.api.review.v4

import com.nhaarman.mockitokotlin2.any
import com.nhaarman.mockitokotlin2.doNothing
import com.wemakeprice.review.DefaultObjectCreator
import com.wemakeprice.review.abstracts.ReviewTestAbstract
import com.wemakeprice.review.api.mobile.controller.MyPageReviewData
import com.wemakeprice.review.api.product.v4.ProductServiceV4
import com.wemakeprice.review.api.review.ReviewService
import com.wemakeprice.review.api.review.dto.ReportRequest
import com.wemakeprice.review.api.review.v4.dto.ReviewRequestV4
import com.wemakeprice.review.api.topic.v4.dto.FilterChipType
import com.wemakeprice.review.api.topic.v4.dto.ForWriteFilterChipResponse
import com.wemakeprice.review.api.topic.v4.dto.TopicRequest
import com.wemakeprice.review.common.MessageService
import com.wemakeprice.review.common.OgTagService
import com.wemakeprice.review.common.ReviewUtil
import com.wemakeprice.review.common.constants.ReviewExposeFlag
import com.wemakeprice.review.common.constants.TopicConstant
import com.wemakeprice.review.common.constants.TopicConstant.WEMAKEPRICE_REVIEW_TOPIC_NM
import com.wemakeprice.review.common.dto.OgTagInfo
import com.wemakeprice.review.common.enums.Review20ReportType
import com.wemakeprice.review.constants.UserStatus
import com.wemakeprice.review.dao.es.query.ReviewEsQueryClient
import com.wemakeprice.review.dao.wmp_review.repository.*
import com.wemakeprice.review.enums.AttachType
import com.wemakeprice.review.enums.YnFlag
import com.wemakeprice.review.lib.TestV4
import com.wemakeprice.review.lib.toDate
import org.assertj.core.api.Assertions
import org.junit.Before
import org.junit.Test
import org.junit.experimental.categories.Category
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.mock.mockito.MockBean
import java.math.BigInteger
import kotlin.test.assertEquals
import kotlin.test.assertFails
import kotlin.test.assertNull
import kotlin.test.assertTrue

@Category(TestV4::class)
class ReviewServiceV4Test : ReviewTestAbstract() {
    @Autowired
    private lateinit var tbViewBasicMemberInfoRepository: TbViewBasicMemberInfoRepository

    @Autowired
    private lateinit var tbUserRepository: TbUserRepository

    @Autowired
    private lateinit var tbCategoryRepository: TbCategoryRepository

    @Autowired
    private lateinit var tbViewCategoryGroupLargeRepository: TbViewCategoryGroupLargeRepository

    @Autowired
    private lateinit var tbViewCategoryDivideRepository: TbViewCategoryDivideRepository

    @Autowired
    private lateinit var tbTopicRepository: TbTopicRepository

    @Autowired
    private lateinit var tbReviewRepository: TbReviewRepository

    @Autowired
    private lateinit var tbViewOrderShippingInfoRepository: TbViewOrderShippingInfoRepository

    @Autowired
    private lateinit var tbViewBasicProdInfoRepository: TbViewBasicProdInfoRepository

    @Autowired
    private lateinit var tbTopicReviewRepository: TbTopicReviewRepository

    @Autowired
    private lateinit var tbReviewAttachFileRepository: TbReviewAttachFileRepository

    @Autowired
    private lateinit var tbOgTagMetaRepository: TbOgTagMetaRepository

    @Autowired
    private lateinit var reviewServiceV4: ReviewServiceV4

    @Autowired
    private lateinit var productServiceV4: ProductServiceV4

    @Autowired
    private lateinit var ogTagService: OgTagService

    @Autowired
    private lateinit var tbReviewReportRepository: TbReviewReportRepository

    @Autowired
    private lateinit var tbReviewViewStatusHistoryRepository: TbReviewViewStatusHistoryRepository

    @Autowired
    private lateinit var reviewEsQueryClient: ReviewEsQueryClient

    @Autowired
    private lateinit var reviewService: ReviewService

    @MockBean
    private lateinit var messageService: MessageService

    @Before
    fun before() {
        doNothing().`when`(messageService).sendMessageNewFeed(any())

        tbViewBasicMemberInfoRepository.deleteAllInBatch()
        tbUserRepository.deleteAllInBatch()
        tbViewBasicProdInfoRepository.deleteAllInBatch()
        tbViewCategoryGroupLargeRepository.deleteAllInBatch()
        tbViewCategoryDivideRepository.deleteAllInBatch()
        tbCategoryRepository.deleteAllInBatch()
        tbTopicRepository.deleteAllInBatch()
        tbTopicReviewRepository.deleteAllInBatch()
        tbViewOrderShippingInfoRepository.deleteAllInBatch()
        tbReviewRepository.deleteAllInBatch()
        tbReviewAttachFileRepository.deleteAllInBatch()
        tbOgTagMetaRepository.deleteAllInBatch()
        tbReviewReportRepository.deleteAllInBatch()
        tbReviewViewStatusHistoryRepository.deleteAllInBatch()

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

    private fun setOrderInfo(mId: Long, prodNo: BigInteger, orderOptNo: BigInteger) =
            tbViewOrderShippingInfoRepository.save(
                    DefaultObjectCreator.getTbViewOrderShippingInfo.apply {
                        this.orderOptNo = orderOptNo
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

    fun setCategoryData(dcateCd: Long) = tbCategoryRepository.save(DefaultObjectCreator.getTbCategory).also {
        tbViewCategoryGroupLargeRepository.save(DefaultObjectCreator.getTbViewCategoryGroupLarge.apply {
            this.gcateCd = it.gcateCd
        }).also {
            tbViewCategoryDivideRepository.save(DefaultObjectCreator.getTbViewCategoryDivide.apply {
                this.dcateCd = dcateCd
                this.lcateCd = it.lcateCd
            })
        }
    }

    fun setTopicData(reviewSeqs: List<BigInteger>) =
            tbTopicRepository.save(DefaultObjectCreator.getTbTopic).also { tbTopic ->
                reviewSeqs.forEach {
                    tbTopicReviewRepository.save(DefaultObjectCreator.getTbTopicReview.apply {
                        topicSeq = tbTopic.topicSeq!!
                        reviewSeq = it
                    })
                }
            }

    @Test
    fun `v4_0 - getReviewDetail - 위메프리뷰 상세`() {
        val reviewSeq: BigInteger

        DefaultObjectCreator.getTbReview.apply {
            reviewMId = MyPageReviewData.wmpMId
            orderNo = MyPageReviewData.orderNo
            prodNo = MyPageReviewData.prodNo
            optNo = MyPageReviewData.optNo
            orderOptNo = MyPageReviewData.orderOptNo
            delYn = YnFlag.Const.N
        }.also {
            tbReviewRepository.save(it)
            reviewSeq = it.reviewSeq!!
        }

        DefaultObjectCreator.getTbReviewAttachFile.apply {
            this.reviewSeq = reviewSeq
            attachUrl = "https://internal.example.com/review/24/201706/28/k72cvtnzg6f0t8sk.jpeg"
            delYn = YnFlag.Const.N
        }.also {
            tbReviewAttachFileRepository.save(it)
        }

        DefaultObjectCreator.getTbUser.apply {
            exposeNameYn = YnFlag.Const.N
            mId = MyPageReviewData.wmpMId
        }.also {
            tbUserRepository.save(it)
        }

        DefaultObjectCreator.getTbViewBasicMemberInfo.apply {
            mId = MyPageReviewData.wmpMId
        }.also {
            tbViewBasicMemberInfoRepository.save(it)
        }

        val tbViewBasicProdInfo = tbViewBasicProdInfoRepository.save(DefaultObjectCreator.getTbViewBasicProdInfo.apply {
            prodNo = MyPageReviewData.prodNo
            dcateCd = 1
        })

        DefaultObjectCreator.getTbViewOrderShippingInfo.apply {
            prodNo = MyPageReviewData.prodNo
            optNo = MyPageReviewData.optNo
            orderNo = MyPageReviewData.orderNo
            orderOptNo = MyPageReviewData.orderOptNo
            orderMId = MyPageReviewData.wmpMId
        }.also {
            tbViewOrderShippingInfoRepository.save(it)
        }

        val category = setCategoryData(tbViewBasicProdInfo.dcateCd)
        val topic = setTopicData(listOf(reviewSeq))

        val requestMId = 0L

        reviewServiceV4.getReviewDetail(requestMId, reviewSeq, true).run {
            assertNull(blindMessage, "blindMessage")
            assertEquals("명에게 도움이 되었습니다.", helpfulMessage, "helpfulMessage")
            // productOption
            assertEquals(tbViewBasicProdInfo.prodNo, productOption!!.productNo, "productOption.productNo")
            assertEquals("[TEST]출고일미정 상품4", productOption!!.productName, "productOption.productName")
            assertEquals("옵션명은 이것", productOption!!.optionName, "productOption.optionName")
            assertEquals(ReviewUtil.getProdImageUrlByProdNo(987654321.toBigInteger(), "_small.jpg"),
                         productOption!!.thumbnailUri,
                         "productOption.thumbnailUri")
            // review
            assertEquals(reviewSeq, review.reviewSeq, "review.reviewSeq")
            assertEquals(true, review.isWmpReview, "review.isWmpReview")
            assertEquals("양말", review.productName, "review.productName")
            assertEquals("양말 15", review.optionName, "review.optionName")
            assertEquals("테스터", review.userName, "review.userName")
            assertEquals(false, review.isAdult, "review.isAdult")
            assertEquals(false, review.isReported, "review.isReported")
            assertEquals(false, review.isBlind, "review.isBlind")
            assertEquals(false, review.isBanned, "review.isBanned")
            assertEquals(false, review.isMine, "review.isMine")
            assertEquals(false, review.isHelpful, "review.isHelpful")
            assertEquals(false, review.isWithdraw, "review.isWithdraw")
            assertEquals(false, review.isWishlist, "review.isWishlist")
            assertEquals(ReviewUtil.getRoutedProfileImageUrl("test.jpg", 1),
                         review.profileImageUri,
                         "review.profileImageUri")
            assertEquals(3, review.satisfaction, "review.satisfaction")
            assertEquals("2019-11-19 18:52:30".toDate(), review.reviewDate, "review.reviewDate")
            assertEquals("당신이 떠나시던 그 날은 그렇게 비가 왔어요", review.reviewContent, "review.reviewContent")
            assertEquals(1, review.helpfulCount, "review.helpfulCount")
            assertEquals(0, review.replyCount, "review.replyCount")
            // review.badge
            assertNull(review.badge.userRanking, "review.badge.userRanking")
            assertNull(review.badge.sortedBadge, "review.badge.sortedBadge.count()")
            assertEquals(1, review.reviewImages.count(), "review.reviewImages count")
            assertEquals(ReviewUtil.getRoutedReviewImageUrl("24/201706/28/k72cvtnzg6f0t8sk.jpeg", 1),
                         review.reviewImages[0].uri,
                         "review.reviewImages[0].uri")
            assertEquals(640, review.reviewImages[0].width, "review.reviewImages[0].width")
            assertEquals(358, review.reviewImages[0].height, "review.reviewImages[0].height")
            assertEquals(FilterChipType.TOPIC, review.reviewTopics[0].chipType, "review.reviewTopics[0].chipType")
            assertEquals(topic.topicSeq!!.toLong(), review.reviewTopics[0].chipCd, "review.reviewTopics[0].chipCd")
            assertEquals(topic.topicName, review.reviewTopics[0].chipNm, "review.reviewTopics[0].chipNm")
            assertEquals(FilterChipType.WMP_REVIEW, review.reviewTopics[1].chipType, "review.reviewTopics[1].chipType")
            assertEquals(TopicConstant.WEMAKEPRICE_REVIEW_TOPIC_CD,
                         review.reviewTopics[1].chipCd,
                         "review.reviewTopics[1].chipCd")
            assertEquals(WEMAKEPRICE_REVIEW_TOPIC_NM,
                         review.reviewTopics[1].chipNm,
                         "review.reviewTopics[1].chipNm")
            assertEquals(FilterChipType.CATEGORY, review.reviewTopics[2].chipType, "review.reviewTopics[2].chipType")
            assertEquals(category.gcateCd, review.reviewTopics[2].chipCd, "review.reviewTopics[2].chipCd")
            assertEquals(category.dispGcateNm, review.reviewTopics[2].chipNm, "review.reviewTopics[2].chipNm")
            assertEquals(TopicConstant.filterChipPrefix, topicPrefix)
        }
    }

    @Test
    fun `v4_0 - getReviewDetail - 일반 토픽피드 상세`() {
        val reviewSeq: BigInteger

        DefaultObjectCreator.getTbReview.apply {
            reviewMId = MyPageReviewData.wmpMId
            orderNo = BigInteger.valueOf(0)
            prodNo = BigInteger.valueOf(0)
            optNo = MyPageReviewData.optNo
            orderOptNo = null
            delYn = YnFlag.Const.N
        }.also {
            tbReviewRepository.save(it)
            reviewSeq = it.reviewSeq!!
        }

        DefaultObjectCreator.getTbReviewAttachFile.apply {
            this.reviewSeq = reviewSeq
            attachUrl = "https://internal.example.com/review/24/201706/28/k72cvtnzg6f0t8sk.jpeg"
            delYn = YnFlag.Const.N
        }.also {
            tbReviewAttachFileRepository.save(it)
        }

        DefaultObjectCreator.getTbUser.apply {
            exposeNameYn = YnFlag.Const.N
            mId = MyPageReviewData.wmpMId
        }.also {
            tbUserRepository.save(it)
        }

        DefaultObjectCreator.getTbViewBasicMemberInfo.apply {
            mId = MyPageReviewData.wmpMId
        }.also {
            tbViewBasicMemberInfoRepository.save(it)
        }

        val topic = setTopicData(listOf(reviewSeq))

        val requestMId = 0L

        reviewServiceV4.getReviewDetail(requestMId, reviewSeq, true).run {
            assertNull(blindMessage, "blindMessage")
            assertEquals("명에게 도움이 되었습니다.", helpfulMessage, "helpfulMessage")
            // productOption
            assertNull(productOption, "productOption")
            // review
            assertEquals(reviewSeq, review.reviewSeq, "review.reviewSeq")
            assertEquals(false, review.isWmpReview, "review.isWmpReview")
            assertNull(review.productName, "review.productName")
            assertNull(review.optionName, "review.optionName")
            assertEquals("테스터", review.userName, "review.userName")
            assertEquals(false, review.isAdult, "review.isAdult")
            assertEquals(false, review.isReported, "review.isReported")
            assertEquals(false, review.isBlind, "review.isBlind")
            assertEquals(false, review.isBanned, "review.isBanned")
            assertEquals(false, review.isMine, "review.isMine")
            assertEquals(false, review.isHelpful, "review.isHelpful")
            assertEquals(false, review.isWithdraw, "review.isWithdraw")
            assertNull(review.isWishlist, "review.isWishlist")
            assertEquals(ReviewUtil.getRoutedProfileImageUrl("test.jpg", 1),
                         review.profileImageUri,
                         "review.profileImageUri")
            assertNull(review.satisfaction, "review.satisfaction")
            assertEquals("2019-11-19 18:52:30".toDate(), review.reviewDate, "review.reviewDate")
            assertEquals("당신이 떠나시던 그 날은 그렇게 비가 왔어요", review.reviewContent, "review.reviewContent")
            assertEquals(1, review.helpfulCount, "review.helpfulCount")
            assertEquals(0, review.replyCount, "review.replyCount")
            // review.badge
            assertNull(review.badge.userRanking, "review.badge.userRanking")
            assertNull(review.badge.sortedBadge, "review.badge.sortedBadge.count()")
            assertEquals(1, review.reviewImages.count(), "review.reviewImages count")
            assertEquals(ReviewUtil.getRoutedReviewImageUrl("24/201706/28/k72cvtnzg6f0t8sk.jpeg", 1),
                         review.reviewImages[0].uri,
                         "review.reviewImages[0].uri")
            assertEquals(640, review.reviewImages[0].width, "review.reviewImages[0].width")
            assertEquals(358, review.reviewImages[0].height, "review.reviewImages[0].height")
            assertEquals(FilterChipType.TOPIC, review.reviewTopics[0].chipType)
            assertEquals(topic.topicSeq!!.toLong(), review.reviewTopics[0].chipCd)
            assertEquals(topic.topicName, review.reviewTopics[0].chipNm)
        }
    }

    @Test
    fun `v4_0 - getReviewDetail - 로그인 한 사용자의 경우 사용자 프로필 uri도 전달해주어야 한다`() {
        val reviewSeq: BigInteger

        DefaultObjectCreator.getTbReview.apply {
            reviewMId = MyPageReviewData.wmpMId
            orderNo = BigInteger.valueOf(0)
            prodNo = BigInteger.valueOf(0)
            optNo = MyPageReviewData.optNo
            orderOptNo = null
            delYn = YnFlag.Const.N
        }.also {
            tbReviewRepository.save(it)
            reviewSeq = it.reviewSeq!!
        }

        DefaultObjectCreator.getTbReviewAttachFile.apply {
            this.reviewSeq = reviewSeq
            attachUrl = "https://internal.example.com/review/24/201706/28/k72cvtnzg6f0t8sk.jpeg"
            delYn = YnFlag.Const.N
        }.also {
            tbReviewAttachFileRepository.save(it)
        }

        val reviewUser = DefaultObjectCreator.getTbUser.apply {
            exposeNameYn = YnFlag.Const.N
            mId = MyPageReviewData.wmpMId
            profileImageUri = "https://internal.example.com/profile/test.jpg"
        }.also {
            tbUserRepository.save(it)
        }

        DefaultObjectCreator.getTbViewBasicMemberInfo.apply {
            mId = MyPageReviewData.wmpMId
        }.also {
            tbViewBasicMemberInfoRepository.save(it)
        }

        val logInUser = DefaultObjectCreator.getTbUser.apply {
            exposeNameYn = YnFlag.Const.N
            profileImageUri = "https://internal.example.com/profile/test.jpg"
        }.also {
            tbUserRepository.save(it)
        }

        DefaultObjectCreator.getTbViewBasicMemberInfo.apply {
            mId = logInUser.mId
        }.also {
            tbViewBasicMemberInfoRepository.save(it)
        }

        reviewServiceV4.getReviewDetail(0, reviewSeq, true).run {
            assertNull(profileImageUri)
        }

        reviewServiceV4.getReviewDetail(logInUser.mId, reviewSeq, true).run {
            assertEquals(logInUser.profileImageUri, profileImageUri)
            assertEquals(reviewUser.profileImageUri, this.reviewUser.profileImageUri)
        }
    }

    @Test
    fun getWritableProductOption() {
        val memberInfo = setMemberAndUserData(100)

        val prod = givenProd(100.toBigInteger(), 10)

        val orderInfo = setOrderInfo(memberInfo.mId, prod.prodNo)

        val category1 = setCategoryData(5, prod.dcateCd, "TEST1")
        val category2 = setCategoryData(10, prod.dcateCd, "TEST2")

        val topic1 = setTopicData("TEST1")

        reviewServiceV4.getWritableProductOption(true, memberInfo.mId, orderInfo.orderOptNo).also {
            assert(it.topicList!!.contains(
                    ForWriteFilterChipResponse(
                            chipEditable = false,
                            chipType = FilterChipType.CATEGORY,
                            chipNm = category1.dispGcateNm,
                            chipCd = category1.gcateCd,
                            useYn = true
                    )
            ))
            assert(it.topicList!!.contains(
                    ForWriteFilterChipResponse(
                            chipEditable = false,
                            chipType = FilterChipType.CATEGORY,
                            chipNm = category2.dispGcateNm,
                            chipCd = category2.gcateCd,
                            useYn = true
                    )
            ))
            assert(it.topicList!!.contains(
                    ForWriteFilterChipResponse(
                            chipEditable = true,
                            chipType = FilterChipType.TOPIC,
                            chipNm = topic1.topicName,
                            chipCd = topic1.topicSeq!!.toLong(),
                            useYn = false
                    )
            ))
            assert(it.productOption.productNo == prod.prodNo)
        }
    }

    @Test
    fun `getWritableProductOption - 썸네일 확인 2개`() {
        val memberInfo = setMemberAndUserData(100)

        val prod1 = givenProd(100.toBigInteger(), 10)
        val prod2 = givenProd(105.toBigInteger(), 15)

        val orderInfo = setOrderInfo(memberInfo.mId, prod1.prodNo)
        val orderInfo2 = setOrderInfo(memberInfo.mId, prod2.prodNo, 1000.toBigInteger())

        val category1 = setCategoryData(5, prod1.dcateCd, "TEST1")
        val category2 = setCategoryData(10, prod1.dcateCd, "TEST2")

        val topic1 = setTopicData("TEST1")

        reviewServiceV4.getWritableProductOption(true, memberInfo.mId, orderInfo.orderOptNo).also {
            assert(it.topicList!!.contains(
                    ForWriteFilterChipResponse(
                            chipEditable = false,
                            chipType = FilterChipType.CATEGORY,
                            chipNm = category1.dispGcateNm,
                            chipCd = category1.gcateCd,
                            useYn = true
                    )
            ))
            assert(it.topicList!!.contains(
                    ForWriteFilterChipResponse(
                            chipEditable = false,
                            chipType = FilterChipType.CATEGORY,
                            chipNm = category2.dispGcateNm,
                            chipCd = category2.gcateCd,
                            useYn = true
                    )
            ))
            assert(it.topicList!!.contains(
                    ForWriteFilterChipResponse(
                            chipEditable = true,
                            chipType = FilterChipType.TOPIC,
                            chipNm = topic1.topicName,
                            chipCd = topic1.topicSeq!!.toLong(),
                            useYn = false
                    )
            ))
            assert(it.productOption.productNo == prod1.prodNo)
            assert(it.writableReviews!!.isWritableReviewOver3 == false)
            assert(it.writableReviews!!.writableReviewThumbnails!!.size == 2)
        }
    }

    @Test
    fun `getWritableProductOption - 썸네일 확인 3개 초과`() {
        val memberInfo = setMemberAndUserData(100)

        val prod1 = givenProd(100.toBigInteger(), 10)
        val prod2 = givenProd(105.toBigInteger(), 15)
        val prod3 = givenProd(110.toBigInteger(), 20)
        val prod4 = givenProd(115.toBigInteger(), 25)

        val orderInfo = setOrderInfo(memberInfo.mId, prod1.prodNo)
        val orderInfo2 = setOrderInfo(memberInfo.mId, prod2.prodNo, 1000.toBigInteger())
        val orderInfo3 = setOrderInfo(memberInfo.mId, prod3.prodNo, 1005.toBigInteger())
        val orderInfo4 = setOrderInfo(memberInfo.mId, prod4.prodNo, 1010.toBigInteger())

        val category1 = setCategoryData(5, prod1.dcateCd, "TEST1")
        val category2 = setCategoryData(10, prod1.dcateCd, "TEST2")

        val topic1 = setTopicData("TEST1")

        reviewServiceV4.getWritableProductOption(true, memberInfo.mId, orderInfo.orderOptNo).also {
            assert(it.topicList!!.contains(
                    ForWriteFilterChipResponse(
                            chipEditable = false,
                            chipType = FilterChipType.CATEGORY,
                            chipNm = category1.dispGcateNm,
                            chipCd = category1.gcateCd,
                            useYn = true
                    )
            ))
            assert(it.topicList!!.contains(
                    ForWriteFilterChipResponse(
                            chipEditable = false,
                            chipType = FilterChipType.CATEGORY,
                            chipNm = category2.dispGcateNm,
                            chipCd = category2.gcateCd,
                            useYn = true
                    )
            ))
            assert(it.topicList!!.contains(
                    ForWriteFilterChipResponse(
                            chipEditable = true,
                            chipType = FilterChipType.TOPIC,
                            chipNm = topic1.topicName,
                            chipCd = topic1.topicSeq!!.toLong(),
                            useYn = false
                    )
            ))
            assert(it.productOption.productNo == prod1.prodNo)
            assert(it.writableReviews!!.isWritableReviewOver3 == true)
            assert(it.writableReviews!!.writableReviewThumbnails!!.size == 3)
        }
    }

    @Test
    fun `getWritableProductOption - 리뷰 존재`() {
        val memberInfo = setMemberAndUserData(100)

        val prod = givenProd(100.toBigInteger(), 10)

        val orderInfo = setOrderInfo(memberInfo.mId, prod.prodNo)

        val category1 = setCategoryData(5, prod.dcateCd, "TEST1")
        val category2 = setCategoryData(10, prod.dcateCd, "TEST2")

        val topic1 = setTopicData("TEST1")
        val topic2 = setTopicData("TEST2")

        productServiceV4.postReview(memberInfo.mId, "APP", orderInfo.orderOptNo,
                                    ReviewRequestV4(
                                            5,
                                            "테스트",
                                            listOf(),
                                            listOf(TopicRequest(topic1.topicSeq!!, FilterChipType.TOPIC))
                                    ))

        reviewServiceV4.getWritableProductOption(true, memberInfo.mId, orderInfo.orderOptNo).also {
            assert(it.topicList!!.contains(
                    ForWriteFilterChipResponse(
                            chipEditable = false,
                            chipType = FilterChipType.CATEGORY,
                            chipNm = category1.dispGcateNm,
                            chipCd = category1.gcateCd,
                            useYn = true
                    )
            ))
            assert(it.topicList!!.contains(
                    ForWriteFilterChipResponse(
                            chipEditable = false,
                            chipType = FilterChipType.CATEGORY,
                            chipNm = category2.dispGcateNm,
                            chipCd = category2.gcateCd,
                            useYn = true
                    )
            ))
            assert(it.topicList!!.contains(
                    ForWriteFilterChipResponse(
                            chipEditable = true,
                            chipType = FilterChipType.TOPIC,
                            chipNm = topic1.topicName,
                            chipCd = topic1.topicSeq!!.toLong(),
                            useYn = true
                    )
            ))
            assert(it.topicList!!.contains(
                    ForWriteFilterChipResponse(
                            chipEditable = true,
                            chipType = FilterChipType.TOPIC,
                            chipNm = topic2.topicName,
                            chipCd = topic2.topicSeq!!.toLong(),
                            useYn = false
                    )
            ))
            assert(it.productOption.productNo == prod.prodNo)
        }
    }

    @Test
    fun getWritableGeneral() {
        val memberInfo = setMemberAndUserData(100)

        val category1 = setCategoryData(5)

        val tbTopic = setTopicData("TEST1")

        reviewServiceV4.getWritableGeneralV4(true, memberInfo.mId).also {
            assert(it.topicList!!.contains(
                    ForWriteFilterChipResponse(
                            chipEditable = true,
                            chipNm = tbTopic.topicName,
                            chipCd = tbTopic.topicSeq!!.toLong(),
                            chipType = FilterChipType.TOPIC,
                            useYn = false
                    )
            ))
            assert(!it.topicList!!.contains(
                    ForWriteFilterChipResponse(
                            chipEditable = false,
                            chipNm = category1.dispGcateNm,
                            chipCd = category1.gcateCd,
                            chipType = FilterChipType.CATEGORY,
                            useYn = true
                    )
            ))
            assert(it.productOption.productNo == 0.toBigInteger())
            assertEquals(TopicConstant.filterChipPrefix, it.topicPrefix)
        }
    }

    @Test
    fun saveGeneral() {
        val memberInfo = setMemberAndUserData(100)

        val topic1 = setTopicData("TEST1")

        val ogTagMetaInfo = ogTagService.getOgTagInfo("https://internal.example.com/product/700168739")

        reviewServiceV4.postGeneral(
                memberInfo.mId,
                "APP",
                ReviewRequestV4(
                        null,
                        "테스트",
                        listOf(),
                        listOf(TopicRequest(topic1.topicSeq!!, FilterChipType.TOPIC)),
                        ogTagMetaInfo
                )
        )

        val tbReview = tbReviewRepository.findAll().find { it.content == "테스트" }!!
        val tbTopicReview = tbTopicReviewRepository.findAll().find { it.reviewSeq == tbReview.reviewSeq }!!
        val tbOgTagMetaInfo = tbOgTagMetaRepository.findAll().find { it.reviewSeq == tbReview.reviewSeq }!!

        assert(tbTopicReview.reviewSeq == tbReview.reviewSeq)
        assert(tbOgTagMetaInfo.reviewSeq == tbReview.reviewSeq)
        assert(tbReview.content == "테스트")
        assert(tbReview.totalSatisfaction == 0)
    }

    @Test
    fun `saveGeneral_증복제거된후기로 점수가 계산되어야 한다`() {
        // given
        val preTrimmedContent = "12345"
        val memberInfo = setMemberAndUserData(100)
        val topic1 = setTopicData("TEST1")
        val ogTagMetaInfo = ogTagService.getOgTagInfo("https://internal.example.com/product/700168739")

        // when
        reviewServiceV4.postGeneral(
                memberInfo.mId,
                "APP",
                ReviewRequestV4(
                        null,
                        "123456",
                        listOf(),
                        listOf(TopicRequest(topic1.topicSeq!!, FilterChipType.TOPIC)),
                        ogTagMetaInfo
                ),
                preTrimmedContent
        )

        // then
        val tbReview = tbReviewRepository.findAll().find { it.content == "123456" }!!
        val tbTopicReview = tbTopicReviewRepository.findAll().find { it.reviewSeq == tbReview.reviewSeq }!!
        val tbOgTagMetaInfo = tbOgTagMetaRepository.findAll().find { it.reviewSeq == tbReview.reviewSeq }!!

        assert(tbTopicReview.reviewSeq == tbReview.reviewSeq)
        assert(tbOgTagMetaInfo.reviewSeq == tbReview.reviewSeq)
        assert(tbReview.content == "123456")
        assert(tbReview.totalSatisfaction == 0)
        assert(tbReview.score == 0.5F)
    }

    @Test
    fun `saveGeneral_증복제거된후기를 파라미터로 안넘겨주면 원본후기로 점수가 계산되어야 한다`() {
        // given
        val preTrimmedContent = "12345"
        val memberInfo = setMemberAndUserData(100)
        val topic1 = setTopicData("TEST1")
        val ogTagMetaInfo = ogTagService.getOgTagInfo("https://internal.example.com/product/700168739")

        // when
        reviewServiceV4.postGeneral(
                memberInfo.mId,
                "APP",
                ReviewRequestV4(
                        null,
                        "123456",
                        listOf(),
                        listOf(TopicRequest(topic1.topicSeq!!, FilterChipType.TOPIC)),
                        ogTagMetaInfo
                )
        )

        // then
        val tbReview = tbReviewRepository.findAll().find { it.content == "123456" }!!
        val tbTopicReview = tbTopicReviewRepository.findAll().find { it.reviewSeq == tbReview.reviewSeq }!!
        val tbOgTagMetaInfo = tbOgTagMetaRepository.findAll().find { it.reviewSeq == tbReview.reviewSeq }!!

        assert(tbTopicReview.reviewSeq == tbReview.reviewSeq)
        assert(tbOgTagMetaInfo.reviewSeq == tbReview.reviewSeq)
        assert(tbReview.content == "123456")
        assert(tbReview.totalSatisfaction == 0)
        assert(tbReview.score == 0.6F)
    }

    @Test
    fun `saveGeneral 이모지`() {
        val memberInfo = setMemberAndUserData(100)

        val topic1 = setTopicData("TEST1")

        val ogTagMetaInfo = ogTagService.getOgTagInfo("https://internal.example.com/product/700168739")

        reviewServiceV4.postGeneral(
                memberInfo.mId,
                "APP",
                ReviewRequestV4(
                        null,
                        "테스트😀",
                        listOf(),
                        listOf(TopicRequest(topic1.topicSeq!!, FilterChipType.TOPIC)),
                        ogTagMetaInfo
                )
        )

        val tbReview = tbReviewRepository.findAll().find { it.content == "테스트😀" }!!
        val tbTopicReview = tbTopicReviewRepository.findAll().find { it.reviewSeq == tbReview.reviewSeq }!!
        val tbOgTagMetaInfo = tbOgTagMetaRepository.findAll().find { it.reviewSeq == tbReview.reviewSeq }!!

        assert(tbTopicReview.reviewSeq == tbReview.reviewSeq)
        assert(tbOgTagMetaInfo.reviewSeq == tbReview.reviewSeq)
        assert(tbReview.content == "테스트😀")
        assert(tbReview.totalSatisfaction == 0)
    }

    @Test
    fun saveGeneral_topic_ogTag_null() {
        val memberInfo = setMemberAndUserData(100)

        val topic1 = setTopicData("TEST1")

        reviewServiceV4.postGeneral(
                memberInfo.mId,
                "APP",
                ReviewRequestV4(
                        5,
                        "테스트",
                        listOf()
                )
        )

        val tbReview = tbReviewRepository.findAll().find { it.content == "테스트" }!!
        val tbTopicReview = tbTopicReviewRepository.findAll().find { it.reviewSeq == tbReview.reviewSeq }
        val tbOgTagMetaInfo = tbOgTagMetaRepository.findAll().find { it.reviewSeq == tbReview.reviewSeq }

        assert(tbTopicReview == null)
        assert(tbOgTagMetaInfo == null)
    }

    @Test
    fun `saveGeneral-내용이 비어있음`() {
        val memberInfo = setMemberAndUserData(100)

        assertFails {
            reviewServiceV4.postGeneral(
                    memberInfo.mId,
                    "APP",
                    ReviewRequestV4(
                            5,
                            "    ",
                            listOf()
                    )
            )
        }
    }

    @Test
    fun putReviewV4() {
        val memberInfo = setMemberAndUserData(100)

        val prod = givenProd(100.toBigInteger(), 5)

        val orderInfo = setOrderInfo(memberInfo.mId, prod.prodNo)

        val topic1 = setTopicData("TEST1")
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
                        listOf(TopicRequest(topic1.topicSeq!!, FilterChipType.TOPIC)),
                        ogTagMetaInfo
                )
        )

        val tbReview = tbReviewRepository.findAll().find { it.content == "테스트" }!!
        val tbTopicReview = tbTopicReviewRepository.findAll().find { it.topicSeq == topic1.topicSeq }!!
        val tbOgTagMetaInfo = tbOgTagMetaRepository.findAll().find { it.reviewSeq == tbReview.reviewSeq }!!

        assert(tbTopicReview.reviewSeq == tbReview.reviewSeq)
        assert(tbReview.orderOptNo == orderInfo.orderOptNo)

        reviewServiceV4.putReview(memberInfo.mId, tbReview.reviewSeq!!, "APP",
                                  ReviewRequestV4(
                                          4,
                                          "테스트1",
                                          listOf(),
                                          listOf(),
                                          ogTagMetaInfo
                                  ), true).also { assert(it!!.isSuccess) }

        assert(tbReviewRepository.findByReviewSeq(tbReview.reviewSeq!!)!!.content.equals("테스트1"))
        assert(tbTopicReviewRepository.findAll().find { it.topicSeq == topic1.topicSeq }!!.delYn == YnFlag.Const.Y)

        val ogTagMetaInfo2 = ogTagService.getOgTagInfo("https://internal.example.com/deal/600007384")

        reviewServiceV4.putReview(memberInfo.mId, tbReview.reviewSeq!!, "APP",
                                  ReviewRequestV4(
                                          4,
                                          "테스트1",
                                          listOf(),
                                          listOf(TopicRequest(topic1.topicSeq!!, FilterChipType.TOPIC),
                                                 TopicRequest(topic2.topicSeq!!, FilterChipType.TOPIC)),
                                          ogTagMetaInfo2
                                  ), true).also { assert(it!!.isSuccess) }

        val tbOgTagMetaInfo2 = tbOgTagMetaRepository.findAll().find { it.reviewSeq == tbReview.reviewSeq }!!

        assert(tbReviewRepository.findByReviewSeq(tbReview.reviewSeq!!)!!.content.equals("테스트1"))
        assert(tbTopicReviewRepository.findAll().find { it.topicSeq == topic1.topicSeq }!!.delYn == YnFlag.Const.N)
        assert(tbTopicReviewRepository.findAll().find { it.topicSeq == topic2.topicSeq }!!.delYn == YnFlag.Const.N)
        assert(tbOgTagMetaInfo.uri != tbOgTagMetaInfo2.uri)
    }

    @Test
    fun `putReviewV4_증복제거된후기로 점수가 계산되어야 한다`() {
        // given
        val preTrimmedContent = "테스트"
        val memberInfo = setMemberAndUserData(100)
        val prod = givenProd(100.toBigInteger(), 5)
        val orderInfo = setOrderInfo(memberInfo.mId, prod.prodNo)
        val topic1 = setTopicData("TEST1")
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
                        listOf(TopicRequest(topic1.topicSeq!!, FilterChipType.TOPIC)),
                        ogTagMetaInfo
                )
        )

        val tbReview = tbReviewRepository.findAll().find { it.content == "테스트" }!!
        val tbTopicReview = tbTopicReviewRepository.findAll().find { it.topicSeq == topic1.topicSeq }!!
        val tbOgTagMetaInfo = tbOgTagMetaRepository.findAll().find { it.reviewSeq == tbReview.reviewSeq }!!

        assert(tbTopicReview.reviewSeq == tbReview.reviewSeq)
        assert(tbReview.orderOptNo == orderInfo.orderOptNo)

        // when
        reviewServiceV4.putReview(memberInfo.mId, tbReview.reviewSeq!!, "APP",
                                  ReviewRequestV4(
                                          4,
                                          "테스트1",
                                          listOf(),
                                          listOf(),
                                          ogTagMetaInfo
                                  ), true, preTrimmedContent).also { assert(it!!.isSuccess) }

        assert(tbReviewRepository.findByReviewSeq(tbReview.reviewSeq!!)!!.content.equals("테스트1"))
        assert(tbTopicReviewRepository.findAll().find { it.topicSeq == topic1.topicSeq }!!.delYn == YnFlag.Const.Y)

        val ogTagMetaInfo2 = ogTagService.getOgTagInfo("https://internal.example.com/deal/600007384")

        reviewServiceV4.putReview(memberInfo.mId, tbReview.reviewSeq!!, "APP",
                                  ReviewRequestV4(
                                          4,
                                          "테스트1",
                                          listOf(),
                                          listOf(TopicRequest(topic1.topicSeq!!, FilterChipType.TOPIC),
                                                 TopicRequest(topic2.topicSeq!!, FilterChipType.TOPIC)),
                                          ogTagMetaInfo2
                                  ), true, preTrimmedContent).also { assert(it!!.isSuccess) }

        val tbOgTagMetaInfo2 = tbOgTagMetaRepository.findAll().find { it.reviewSeq == tbReview.reviewSeq }!!
        val updatedTbReview = tbReviewRepository.findByReviewSeq(tbReview.reviewSeq!!)

        // then
        assert(updatedTbReview!!.content.equals("테스트1"))
        assert(tbTopicReviewRepository.findAll().find { it.topicSeq == topic1.topicSeq }!!.delYn == YnFlag.Const.N)
        assert(tbTopicReviewRepository.findAll().find { it.topicSeq == topic2.topicSeq }!!.delYn == YnFlag.Const.N)
        assert(tbOgTagMetaInfo.uri != tbOgTagMetaInfo2.uri)
        assert(updatedTbReview.score == 0.3F)
    }


    @Test
    fun `putReviewV4_증복제거된후기를 파라미터로 안넘겨주면 원본후기로 점수가 계산되어야 한다`() {
        // given
        val memberInfo = setMemberAndUserData(100)
        val prod = givenProd(100.toBigInteger(), 5)
        val orderInfo = setOrderInfo(memberInfo.mId, prod.prodNo)
        val topic1 = setTopicData("TEST1")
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
                        listOf(TopicRequest(topic1.topicSeq!!, FilterChipType.TOPIC)),
                        ogTagMetaInfo
                )
        )

        val tbReview = tbReviewRepository.findAll().find { it.content == "테스트" }!!
        val tbTopicReview = tbTopicReviewRepository.findAll().find { it.topicSeq == topic1.topicSeq }!!
        val tbOgTagMetaInfo = tbOgTagMetaRepository.findAll().find { it.reviewSeq == tbReview.reviewSeq }!!

        assert(tbTopicReview.reviewSeq == tbReview.reviewSeq)
        assert(tbReview.orderOptNo == orderInfo.orderOptNo)

        // when
        reviewServiceV4.putReview(memberInfo.mId, tbReview.reviewSeq!!, "APP",
                                  ReviewRequestV4(
                                          4,
                                          "테스트1",
                                          listOf(),
                                          listOf(),
                                          ogTagMetaInfo
                                  ), true).also { assert(it!!.isSuccess) }

        assert(tbReviewRepository.findByReviewSeq(tbReview.reviewSeq!!)!!.content.equals("테스트1"))
        assert(tbTopicReviewRepository.findAll().find { it.topicSeq == topic1.topicSeq }!!.delYn == YnFlag.Const.Y)

        val ogTagMetaInfo2 = ogTagService.getOgTagInfo("https://internal.example.com/deal/600007384")

        reviewServiceV4.putReview(memberInfo.mId, tbReview.reviewSeq!!, "APP",
                                  ReviewRequestV4(
                                          4,
                                          "테스트1",
                                          listOf(),
                                          listOf(TopicRequest(topic1.topicSeq!!, FilterChipType.TOPIC),
                                                 TopicRequest(topic2.topicSeq!!, FilterChipType.TOPIC)),
                                          ogTagMetaInfo2
                                  ), true).also { assert(it!!.isSuccess) }

        val tbOgTagMetaInfo2 = tbOgTagMetaRepository.findAll().find { it.reviewSeq == tbReview.reviewSeq }!!
        val updatedTbReview = tbReviewRepository.findByReviewSeq(tbReview.reviewSeq!!)

        // then
        assert(updatedTbReview!!.content.equals("테스트1"))
        assert(tbTopicReviewRepository.findAll().find { it.topicSeq == topic1.topicSeq }!!.delYn == YnFlag.Const.N)
        assert(tbTopicReviewRepository.findAll().find { it.topicSeq == topic2.topicSeq }!!.delYn == YnFlag.Const.N)
        assert(tbOgTagMetaInfo.uri != tbOgTagMetaInfo2.uri)
        assert(updatedTbReview.score == 0.4F)
    }

    @Test
    fun putReviewV4_평점만작성가능() {
        val memberInfo = setMemberAndUserData(100)

        val prod = givenProd(100.toBigInteger(), 5)

        val orderInfo = setOrderInfo(memberInfo.mId, prod.prodNo)

        val topic1 = setTopicData("TEST1")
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
                        listOf(TopicRequest(topic1.topicSeq!!, FilterChipType.TOPIC)),
                        ogTagMetaInfo
                )
        )

        val tbReview = tbReviewRepository.findAll().find { it.content == "테스트" }!!
        val tbTopicReview = tbTopicReviewRepository.findAll().find { it.topicSeq == topic1.topicSeq }!!
        val tbOgTagMetaInfo = tbOgTagMetaRepository.findAll().find { it.reviewSeq == tbReview.reviewSeq }!!

        assert(tbTopicReview.reviewSeq == tbReview.reviewSeq)
        assert(tbReview.orderOptNo == orderInfo.orderOptNo)

        val attachFileInfo1 = tbReviewAttachFileRepository.save(DefaultObjectCreator.getTbReviewAttachFile.apply {
            this.reviewSeq = reviewSeq!!
            attachUrl = "https://internal.example.com/review/50/201911/25/6s9l7bieg5dsjkvc.png"
        })

        val attachFileInfo2 = tbReviewAttachFileRepository.save(DefaultObjectCreator.getTbReviewAttachFile.apply {
            this.reviewSeq = reviewSeq!!
            attachUrl = "https://internal.example.com/00/aos_sample.mp4"
            attachType = AttachType.VOD.name
        })

        givenProd(100.toBigInteger(), 5, ReviewExposeFlag.UnExpose)

        reviewServiceV4.putReview(memberInfo.mId, tbReview.reviewSeq!!, "APP",
                                  ReviewRequestV4(
                                          4,
                                          "테스트1",
                                          listOf(attachFileInfo1.attachSeq!!, attachFileInfo2.attachSeq!!),
                                          listOf(),
                                          ogTagMetaInfo
                                  ), true).also { assert(it!!.isSuccess) }

        assert(tbReviewRepository.findByReviewSeq(tbReview.reviewSeq!!)!!.content.equals("테스트"))
        assert(tbTopicReviewRepository.findAll().find { it.topicSeq == topic1.topicSeq }!!.delYn == YnFlag.Const.Y)

        val ogTagMetaInfo2 = ogTagService.getOgTagInfo("https://internal.example.com/deal/600007384")

        reviewServiceV4.putReview(memberInfo.mId, tbReview.reviewSeq!!, "APP",
                                  ReviewRequestV4(
                                          4,
                                          "테스트1",
                                          listOf(),
                                          listOf(TopicRequest(topic1.topicSeq!!, FilterChipType.TOPIC),
                                                 TopicRequest(topic2.topicSeq!!, FilterChipType.TOPIC)),
                                          ogTagMetaInfo2
                                  ), true).also { assert(it!!.isSuccess) }

        val tbOgTagMetaInfo2 = tbOgTagMetaRepository.findAll().find { it.reviewSeq == tbReview.reviewSeq }!!

        assert(tbReviewRepository.findByReviewSeq(tbReview.reviewSeq!!)!!.content.equals("테스트"))
        assert(tbReviewRepository.findByReviewSeq(tbReview.reviewSeq!!)!!.attachCount == 0)
        assert(tbReviewRepository.findByReviewSeq(tbReview.reviewSeq!!)!!.attachVodCount == 0)
        assert(tbTopicReviewRepository.findAll().find { it.topicSeq == topic1.topicSeq }!!.delYn == YnFlag.Const.N)
        assert(tbTopicReviewRepository.findAll().find { it.topicSeq == topic2.topicSeq }!!.delYn == YnFlag.Const.N)
        assert(tbOgTagMetaInfo.uri != tbOgTagMetaInfo2.uri)
    }

    @Test
    fun `putReviewV4 이모지`() {
        val memberInfo = setMemberAndUserData(100)

        val prod = givenProd(100.toBigInteger(), 5)

        val orderInfo = setOrderInfo(memberInfo.mId, prod.prodNo)

        val topic1 = setTopicData("TEST1")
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
                        listOf(TopicRequest(topic1.topicSeq!!, FilterChipType.TOPIC)),
                        ogTagMetaInfo
                )
        )

        val tbReview = tbReviewRepository.findAll().find { it.content == "테스트" }!!
        val tbTopicReview = tbTopicReviewRepository.findAll().find { it.topicSeq == topic1.topicSeq }!!
        val tbOgTagMetaInfo = tbOgTagMetaRepository.findAll().find { it.reviewSeq == tbReview.reviewSeq }!!

        assert(tbTopicReview.reviewSeq == tbReview.reviewSeq)
        assert(tbReview.orderOptNo == orderInfo.orderOptNo)

        reviewServiceV4.putReview(memberInfo.mId, tbReview.reviewSeq!!, "APP",
                                  ReviewRequestV4(
                                          4,
                                          "테스트1😀",
                                          listOf(),
                                          listOf(),
                                          ogTagMetaInfo
                                  ), true).also { assert(it!!.isSuccess) }

        assert(tbReviewRepository.findByReviewSeq(tbReview.reviewSeq!!)!!.content.equals("테스트1😀"))
        assert(tbTopicReviewRepository.findAll().find { it.topicSeq == topic1.topicSeq }!!.delYn == YnFlag.Const.Y)

        val ogTagMetaInfo2 = ogTagService.getOgTagInfo("https://internal.example.com/deal/600007384")

        reviewServiceV4.putReview(memberInfo.mId, tbReview.reviewSeq!!, "APP",
                                  ReviewRequestV4(
                                          4,
                                          "테스트1😀",
                                          listOf(),
                                          listOf(TopicRequest(topic1.topicSeq!!, FilterChipType.TOPIC),
                                                 TopicRequest(topic2.topicSeq!!, FilterChipType.TOPIC)),
                                          ogTagMetaInfo2
                                  ), true).also { assert(it!!.isSuccess) }

        val tbOgTagMetaInfo2 = tbOgTagMetaRepository.findAll().find { it.reviewSeq == tbReview.reviewSeq }!!

        assert(tbReviewRepository.findByReviewSeq(tbReview.reviewSeq!!)!!.content.equals("테스트1😀"))
        assert(tbTopicReviewRepository.findAll().find { it.topicSeq == topic1.topicSeq }!!.delYn == YnFlag.Const.N)
        assert(tbTopicReviewRepository.findAll().find { it.topicSeq == topic2.topicSeq }!!.delYn == YnFlag.Const.N)
        assert(tbOgTagMetaInfo.uri != tbOgTagMetaInfo2.uri)
    }

    @Test
    fun putReviewV4_topic_and_ogTag_null() {
        val memberInfo = setMemberAndUserData(100)

        val prod = givenProd(100.toBigInteger(), 5)

        val orderInfo = setOrderInfo(100, prod.prodNo)

        val topic1 = setTopicData("TEST1")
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
                        listOf(TopicRequest(topic1.topicSeq!!, FilterChipType.TOPIC)),
                        ogTagMetaInfo
                )
        )

        val tbReview = tbReviewRepository.findAll().find { it.content == "테스트" }!!
        val tbTopicReview = tbTopicReviewRepository.findAll().find { it.topicSeq == topic1.topicSeq }!!
        val tbOgTagMetaInfo = tbOgTagMetaRepository.findAll().find { it.reviewSeq == tbReview.reviewSeq }!!

        assert(tbTopicReview.reviewSeq == tbReview.reviewSeq!!)
        assert(tbReview.orderOptNo == orderInfo.orderOptNo)

        reviewServiceV4.putReview(memberInfo.mId, tbReview.reviewSeq!!, "APP",
                                  ReviewRequestV4(
                                          4,
                                          "테스트1",
                                          listOf()
                                  ), true).also { assert(it!!.isSuccess) }

        assert(tbReviewRepository.findByReviewSeq(tbReview.reviewSeq!!)!!.content.equals("테스트1"))
        assert(tbTopicReviewRepository.findAll().find { it.topicSeq == topic1.topicSeq }!!.delYn == YnFlag.Const.Y)

        val ogTagMetaInfo2 = ogTagService.getOgTagInfo("https://internal.example.com/deal/600007384")

        reviewServiceV4.putReview(memberInfo.mId, tbReview.reviewSeq!!, "APP",
                                  ReviewRequestV4(
                                          5,
                                          "테스트2",
                                          listOf(),
                                          listOf(TopicRequest(topic1.topicSeq!!, FilterChipType.TOPIC),
                                                 TopicRequest(topic2.topicSeq!!, FilterChipType.TOPIC)),
                                          ogTagMetaInfo2
                                  ), true).also { assert(it!!.isSuccess) }

        val tbOgTagMetaInfo2 = tbOgTagMetaRepository.findByReviewSeq(tbReview.reviewSeq!!)

        assert(tbReviewRepository.findByReviewSeq(tbReview.reviewSeq!!)!!.totalSatisfaction == 10)
        assert(tbReviewRepository.findByReviewSeq(tbReview.reviewSeq!!)!!.content.equals("테스트2"))
        assert(tbTopicReviewRepository.findAll().find { it.topicSeq == topic1.topicSeq }!!.delYn == YnFlag.Const.N)
        assert(tbTopicReviewRepository.findAll().find { it.topicSeq == topic2.topicSeq }!!.delYn == YnFlag.Const.N)
        assert(tbOgTagMetaInfo.uri != tbOgTagMetaInfo2!!.uri)
    }

    @Test
    fun putReviewV4_general() {
        val memberInfo = setMemberAndUserData(100)

        val topic = setTopicData("TEST1")
        val topic2 = setTopicData("TEST2")

        reviewServiceV4.postGeneral(
                memberInfo.mId,
                "APP",
                ReviewRequestV4(
                        5,
                        "테스트",
                        listOf(),
                        listOf(TopicRequest(topic.topicSeq!!, FilterChipType.TOPIC)),
                        OgTagInfo()
                )
        )

        tbTopicRepository.save(
                DefaultObjectCreator.getTbTopic.apply {
                    this.topicSeq = topic.topicSeq
                    this.topicName = topic.topicName
                    this.useYn = YnFlag.Const.N
                }
        )

        val tbTopicReview = tbTopicReviewRepository.findAll().find { it.topicSeq == topic.topicSeq }!!
        val tbReview = tbReviewRepository.findAll().find { it.content == "테스트" }!!

        assert(tbTopicReview.reviewSeq == tbReview.reviewSeq)
        assert(tbOgTagMetaRepository.findByReviewSeq(tbReview.reviewSeq!!) == null)

        val ogTagMetaInfo = ogTagService.getOgTagInfo("https://internal.example.com/product/700168739")

        val modifyReview = reviewServiceV4.putReview(memberInfo.mId, tbReview.reviewSeq!!, "APP",
                                                     ReviewRequestV4(
                                                             4,
                                                             "테스트1",
                                                             listOf(),
                                                             listOf(TopicRequest(topic.topicSeq!!,
                                                                                 FilterChipType.TOPIC),
                                                                    TopicRequest(topic2.topicSeq!!,
                                                                                 FilterChipType.TOPIC)),
                                                             ogTagMetaInfo
                                                     ), true)

        val tbOgTagMetaInfo = tbOgTagMetaRepository.findByReviewSeq(tbReview.reviewSeq!!)

        assert(modifyReview!!.isSuccess)
        assert(tbReviewRepository.findByReviewSeq(tbReview.reviewSeq!!)!!.content.equals("테스트1"))
        assert(tbTopicReviewRepository.findAll().find { it.topicSeq == topic2.topicSeq }!!.topicSeq == topic2.topicSeq)

        val ogTagMetaInfo2 = ogTagService.getOgTagInfo("https://internal.example.com/deal/600007384")

        val modifyReview2 = reviewServiceV4.putReview(memberInfo.mId, tbReview.reviewSeq!!, "APP",
                                                      ReviewRequestV4(
                                                              4,
                                                              "테스트12",
                                                              listOf(),
                                                              listOf(TopicRequest(topic2.topicSeq!!,
                                                                                  FilterChipType.TOPIC)),
                                                              ogTagMetaInfo2
                                                      ), true)

        val tbOgTagMetaInfo2 = tbOgTagMetaRepository.findByReviewSeq(tbReview.reviewSeq!!)
        assert(modifyReview2!!.isSuccess)
        assert(tbReviewRepository.findByReviewSeq(tbReview.reviewSeq!!)!!.content.equals("테스트12"))
        assert(tbTopicReviewRepository.findAll().find { it.topicSeq == topic.topicSeq }!!.delYn == YnFlag.Const.Y)
        assert(tbOgTagMetaInfo!!.uri != tbOgTagMetaInfo2!!.uri)
        assert(tbOgTagMetaInfo.description == ogTagMetaInfo2.description)
    }

    @Test
    fun `putReviewV4_general - 빈 내용`() {
        val memberInfo = setMemberAndUserData(100)

        val topic = setTopicData("TEST1")

        reviewServiceV4.postGeneral(
                memberInfo.mId,
                "APP",
                ReviewRequestV4(
                        5,
                        "테스트",
                        listOf(),
                        listOf(TopicRequest(topic.topicSeq!!, FilterChipType.TOPIC)),
                        OgTagInfo()
                )
        )

        val tbReview = tbReviewRepository.findAll().find { it.content == "테스트" }!!

        assertFails {
            reviewServiceV4.putReview(memberInfo.mId, tbReview.reviewSeq!!, "APP",
                                      ReviewRequestV4(
                                              0,
                                              "",
                                              listOf()
                                      ), true)
        }
    }

    @Test
    fun `putReviewV4_general - 이모지`() {
        val memberInfo = setMemberAndUserData(100)

        val topic = setTopicData("TEST1")

        reviewServiceV4.postGeneral(
                memberInfo.mId,
                "APP",
                ReviewRequestV4(
                        5,
                        "테스트",
                        listOf(),
                        listOf(TopicRequest(topic.topicSeq!!, FilterChipType.TOPIC)),
                        OgTagInfo()
                )
        )

        val tbReview = tbReviewRepository.findAll().find { it.content == "테스트" }!!

        reviewServiceV4.putReview(memberInfo.mId, tbReview.reviewSeq!!, "APP",
                                  ReviewRequestV4(
                                          0,
                                          "테스트😀",
                                          listOf()
                                  ), true)

        val tbReview2 = tbReviewRepository.findAll().find { it.content == "테스트😀" }!!

        assert(tbReviewRepository.findAll().find { it.reviewSeq == tbReview2.reviewSeq }!!.content == "테스트😀")
    }

    @Test
    fun getModifyReviewInfoV4() {
        val memberInfo = setMemberAndUserData(100)

        val prod1 = givenProd(100.toBigInteger(), 10)

        val orderInfo = setOrderInfo(memberInfo.mId, prod1.prodNo)

        val category1 = setCategoryData(5, prod1.dcateCd, "TEST1")
        val category2 = setCategoryData(10, prod1.dcateCd, "TEST2")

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
                        listOf(TopicRequest(topic.topicSeq!!, FilterChipType.TOPIC)),
                        ogTagMetaInfo
                )
        )

        val tbTopicReview = tbTopicReviewRepository.findAll().find { it.topicSeq == topic.topicSeq }!!
        val tbReview = tbReviewRepository.findAll().find { it.content == "테스트" }!!

        reviewServiceV4.getModifyInfo(memberInfo.mId, tbReview.reviewSeq!!, true, "APP").also {
            assert(it.topicList!!.contains(ForWriteFilterChipResponse(
                    chipType = FilterChipType.WMP_REVIEW,
                    chipCd = 1.toLong(),
                    chipNm = WEMAKEPRICE_REVIEW_TOPIC_NM,
                    chipEditable = false,
                    useYn = true
            )))
            assert(it.topicList!!.contains(ForWriteFilterChipResponse(
                    chipType = FilterChipType.TOPIC,
                    chipCd = topic.topicSeq!!.toLong(),
                    chipNm = topic.topicName,
                    chipEditable = true,
                    useYn = true
            )))
            assert(it.topicList!!.contains(ForWriteFilterChipResponse(
                    chipType = FilterChipType.TOPIC,
                    chipCd = topic2.topicSeq!!.toLong(),
                    chipNm = topic2.topicName,
                    chipEditable = true,
                    useYn = false
            )))
            assert(it.topicList!!.contains(ForWriteFilterChipResponse(
                    chipType = FilterChipType.CATEGORY,
                    chipCd = category1.gcateCd,
                    chipNm = category1.dispGcateNm,
                    chipEditable = false,
                    useYn = true
            )))
            assert(it.topicList!!.contains(ForWriteFilterChipResponse(
                    chipType = FilterChipType.CATEGORY,
                    chipCd = category2.gcateCd,
                    chipNm = category2.dispGcateNm,
                    chipEditable = false,
                    useYn = true
            )))

            assert(it.review.ogTagMetaInfo!!.imageUri == ogTagMetaInfo.imageUri)

            assertEquals(TopicConstant.filterChipPrefix, it.topicPrefix)
        }

        reviewServiceV4.postGeneral(
                memberInfo.mId,
                "APP",
                ReviewRequestV4(
                        5,
                        "테스트55",
                        listOf(),
                        listOf(TopicRequest(topic2.topicSeq!!, FilterChipType.TOPIC)),
                        OgTagInfo()
                )
        )

        val tbTopicReview2 = tbTopicReviewRepository.findAll().find { it.topicSeq == topic2.topicSeq }
        val tbReview2 = tbReviewRepository.findAll().find { it.content == "테스트55" }!!

        reviewServiceV4.getModifyInfo(memberInfo.mId, tbReview2.reviewSeq!!, true, "APP").also {
            assert(!it.topicList!!.contains(ForWriteFilterChipResponse(
                    chipType = FilterChipType.WMP_REVIEW,
                    chipCd = 1.toLong(),
                    chipNm = WEMAKEPRICE_REVIEW_TOPIC_NM,
                    chipEditable = false,
                    useYn = true
            )))
            assert(it.topicList!!.contains(ForWriteFilterChipResponse(
                    chipType = FilterChipType.TOPIC,
                    chipCd = topic.topicSeq!!.toLong(),
                    chipNm = topic.topicName,
                    chipEditable = true,
                    useYn = false
            )))
            assert(it.topicList!!.contains(ForWriteFilterChipResponse(
                    chipType = FilterChipType.TOPIC,
                    chipCd = topic2.topicSeq!!.toLong(),
                    chipNm = topic2.topicName,
                    chipEditable = true,
                    useYn = true
            )))
            assert(it.review.ogTagMetaInfo == OgTagInfo())
        }
    }

    @Test
    fun `getModifyReviewInfoV4 특이케이스 등록한토픽이사용중지`() {
        val memberInfo = setMemberAndUserData(100)

        val prod1 = givenProd(100.toBigInteger(), 10)

        val orderInfo = setOrderInfo(memberInfo.mId, prod1.prodNo)

        val category1 = setCategoryData(10, prod1.dcateCd, "TEST1")
        val category2 = setCategoryData(5, prod1.dcateCd, "TEST2")

        val topic = setTopicData("TEST1")
        val topic2 = setTopicData("TEST2")
        val topic3 = setTopicData("TEST3")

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
                        OgTagInfo()
                )
        )

        tbTopicRepository.save(
                DefaultObjectCreator.getTbTopic.apply {
                    this.topicSeq = topic2.topicSeq
                    this.topicName = topic2.topicName
                    this.useYn = YnFlag.Const.N
                }
        )

        val tbTopicReview = tbTopicReviewRepository.findAll().find { it.topicSeq == topic.topicSeq }
        val tbReview = tbReviewRepository.findByReviewSeq(tbTopicReview!!.reviewSeq)

        reviewServiceV4.getModifyInfo(memberInfo.mId, tbReview!!.reviewSeq!!, true, "APP").also {
            assert(it.topicList!!.contains(ForWriteFilterChipResponse(
                    chipType = FilterChipType.WMP_REVIEW,
                    chipCd = 1.toLong(),
                    chipNm = WEMAKEPRICE_REVIEW_TOPIC_NM,
                    chipEditable = false,
                    useYn = true
            )))
            assert(it.topicList!!.contains(ForWriteFilterChipResponse(
                    chipType = FilterChipType.TOPIC,
                    chipCd = topic.topicSeq!!.toLong(),
                    chipNm = topic.topicName,
                    chipEditable = true,
                    useYn = true
            )))
            assert(it.topicList!!.contains(ForWriteFilterChipResponse(
                    chipType = FilterChipType.TOPIC,
                    chipCd = topic2.topicSeq!!.toLong(),
                    chipNm = topic2.topicName,
                    chipEditable = false,
                    useYn = true
            )))
            assert(it.topicList!!.contains(ForWriteFilterChipResponse(
                    chipType = FilterChipType.TOPIC,
                    chipCd = topic3.topicSeq!!.toLong(),
                    chipNm = topic3.topicName,
                    chipEditable = true,
                    useYn = false
            )))
            assert(it.topicList!!.contains(ForWriteFilterChipResponse(
                    chipType = FilterChipType.CATEGORY,
                    chipCd = category1.gcateCd,
                    chipNm = category1.dispGcateNm,
                    chipEditable = false,
                    useYn = true
            )))
            assert(it.topicList!!.contains(ForWriteFilterChipResponse(
                    chipType = FilterChipType.CATEGORY,
                    chipCd = category2.gcateCd,
                    chipNm = category2.dispGcateNm,
                    chipEditable = false,
                    useYn = true
            )))
        }
    }

    @Test
    fun deleteReview() {
        val memberInfo = setMemberAndUserData(100)

        val prod1 = givenProd(100.toBigInteger(), 5)

        val orderInfo = setOrderInfo(memberInfo.mId, prod1.prodNo)

        val topic = setTopicData("TEST1")
        val topic2 = setTopicData("TEST2")

        productServiceV4.postReview(
                memberInfo.mId,
                "APP",
                orderInfo.orderOptNo,
                ReviewRequestV4(
                        5,
                        "테스트",
                        listOf(),
                        listOf(TopicRequest(topic.topicSeq!!, FilterChipType.TOPIC)),
                        OgTagInfo()
                )
        )

        val tbTopicReview = tbTopicReviewRepository.findAll().find { it.topicSeq == topic.topicSeq }!!
        val tbReview = tbReviewRepository.findByReviewSeq(tbTopicReview.reviewSeq)!!.also {
            Thread.sleep(3000L)
            val findByReviewEsSeq = reviewEsQueryClient.findByReviewEsSeq(it.reviewSeq!!)!!
            Assertions.assertThat(findByReviewEsSeq.content).isEqualTo("테스트")
        }

        reviewServiceV4.deleteReview(memberInfo.mId, tbReview.reviewSeq!!).also {
            assert(it.isSuccess)
            assert(tbReviewRepository.findByReviewSeq(tbTopicReview.reviewSeq)!!.delYn == YnFlag.Const.Y)

            Thread.sleep(2000L)
            val findByReviewEsSeq = reviewEsQueryClient.findByReviewEsSeq(tbTopicReview.reviewSeq!!)!!
            Assertions.assertThat(findByReviewEsSeq.delYn).isEqualTo(YnFlag.Const.Y)
        }

        reviewServiceV4.postGeneral(
                memberInfo.mId,
                "APP",
                ReviewRequestV4(
                        5,
                        "테스트",
                        listOf(),
                        listOf(TopicRequest(topic2.topicSeq!!, FilterChipType.TOPIC)),
                        OgTagInfo()
                )
        )

        val tbTopicReview2 = tbTopicReviewRepository.findAll().find { it.topicSeq == topic2.topicSeq }
        val tbReview2 = tbReviewRepository.findByReviewSeq(tbTopicReview2!!.reviewSeq)

        reviewServiceV4.deleteReview(memberInfo.mId, tbReview2!!.reviewSeq!!).also {
            assert(it.isSuccess)
            assert(tbReviewRepository.findByReviewSeq(tbTopicReview2.reviewSeq)!!.delYn == YnFlag.Const.Y)

            Thread.sleep(2000L)
            val findByReviewEsSeq = reviewEsQueryClient.findByReviewEsSeq(tbReview2.reviewSeq!!)!!
            Assertions.assertThat(findByReviewEsSeq.content).isEqualTo("테스트")
            Assertions.assertThat(findByReviewEsSeq.delYn).isEqualTo(YnFlag.Const.Y)
        }
    }

    @Test
    fun `putReviewReportCancel - 신고 해제 하기, 정상 처리`() {
        val headerMId = MyPageReviewData.wmpMId
        val reviewSeq: BigInteger
        val reportRequest = ReportRequest(reportType = Review20ReportType.ABUSE,
                                          comment = "신고합니다.")

        val tbReview = DefaultObjectCreator.getTbReview.apply {
            reportCount = 1
        }.also {
            tbReviewRepository.save(it)

            reviewSeq = it.reviewSeq!!
        }

        val reviewReport = DefaultObjectCreator.getTbReviewReport.apply {
            this.reviewSeq = reviewSeq
            reportMId = 1L
        }.also {
            tbReviewReportRepository.save(it)
        }

        DefaultObjectCreator.getTbViewBasicMemberInfo.apply {
            this.mId = headerMId
            userId = "yololza"
            userName = "양준열"
            userStatus = UserStatus.NORMAL
        }.also {
            tbViewBasicMemberInfoRepository.save(it)
        }

        DefaultObjectCreator.getTbViewBasicMemberInfo.apply {
            this.mId = tbReview.reviewMId
            userId = "yololza"
            userName = "양준열"
            userStatus = UserStatus.NORMAL
        }.also {
            tbViewBasicMemberInfoRepository.save(it)
        }
        DefaultObjectCreator.getTbUser.apply {
            this.mId = tbReview.reviewMId
        }.also {
            tbUserRepository.save(it)
        }

        // 신고
        reviewService.postReviewReport(headerMId, reviewSeq, reportRequest).run {
            assertEquals(true, isSuccess, "isSuccess")
        }

        tbReviewRepository.findAll().run {
            assertEquals(1, count(), "리뷰")

            forEach {
                assertEquals(reviewSeq, it.reviewSeq, "reviewSeq")
                assertEquals(YnFlag.Const.N, it.blindYn, "blindYn")
                assertEquals(2, it.reportCount, "reportCount")
            }
        }

        // 해제
        reviewServiceV4.putReviewReportCancelWrap(headerMId, reviewSeq, true).run {
            assertEquals(true, isSuccess, "isSuccess")
        }

        tbReviewRepository.findAll().run {
            assertEquals(1, count(), "리뷰")

            forEach {
                assertEquals(reviewSeq, it.reviewSeq, "reviewSeq")
                assertEquals(YnFlag.Const.N, it.blindYn, "blindYn")
                assertEquals(1, it.reportCount, "reportCount")
            }
        }

        tbReviewReportRepository.findAll().run {
            assertEquals(2, count(), "신고 카운트")

            forEach {
                when (it.reportSeq) {
                    reviewReport.reportSeq -> {
                        assertTrue(YnFlag.isN(it.delYn), "delYn")
                    }

                    else                   -> {
                        assertEquals(reviewSeq, it.reviewSeq, "reviewSeq")
                        assertTrue(YnFlag.isY(it.delYn), "delYn")
                    }
                }
            }
        }
    }
}