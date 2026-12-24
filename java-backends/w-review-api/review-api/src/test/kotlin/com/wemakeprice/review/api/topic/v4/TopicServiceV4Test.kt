package com.wemakeprice.review.api.topic.v4

import com.wemakeprice.review.DefaultObjectCreator
import com.wemakeprice.review.DefaultObjectCreator.getTbCategory
import com.wemakeprice.review.DefaultObjectCreator.getTbReview
import com.wemakeprice.review.DefaultObjectCreator.getTbTopic
import com.wemakeprice.review.DefaultObjectCreator.getTbTopicReview
import com.wemakeprice.review.DefaultObjectCreator.getTbUser
import com.wemakeprice.review.DefaultObjectCreator.getTbViewBasicMemberInfo
import com.wemakeprice.review.DefaultObjectCreator.getTbViewBasicProdInfo
import com.wemakeprice.review.DefaultObjectCreator.getTbViewCategoryDivide
import com.wemakeprice.review.DefaultObjectCreator.getTbViewCategoryGroupLarge
import com.wemakeprice.review.abstracts.ReviewTestAbstract
import com.wemakeprice.review.api.topic.v4.dto.FilterChipType
import com.wemakeprice.review.common.constants.ProductStatus
import com.wemakeprice.review.common.constants.TopicConstant
import com.wemakeprice.review.config.RedisCacheConfig
import com.wemakeprice.review.dao.wmp_review.entity.TbCategory
import com.wemakeprice.review.dao.wmp_review.entity.TbCategoryRecommendReview
import com.wemakeprice.review.dao.wmp_review.repository.*
import com.wemakeprice.review.enums.YnFlag
import com.wemakeprice.review.lib.TestV4
import com.wemakeprice.review.lib.toDate
import org.junit.Before
import org.junit.Test
import org.junit.experimental.categories.Category
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.data.redis.cache.RedisCacheManager
import java.math.BigInteger
import java.time.LocalDate
import java.util.*
import kotlin.test.assertEquals

@Category(TestV4::class)
class TopicServiceV4Test : ReviewTestAbstract() {
    @Autowired
    private lateinit var topicServiceV4: TopicServiceV4

    @Autowired
    private lateinit var tbTopicRepository: TbTopicRepository

    @Autowired
    private lateinit var tbTopicReviewRepository: TbTopicReviewRepository

    @Autowired
    private lateinit var tbCategoryRepository: TbCategoryRepository

    @Autowired
    private lateinit var tbReviewRepository: TbReviewRepository

    @Autowired
    private lateinit var tbUserRepository: TbUserRepository

    @Autowired
    private lateinit var tbViewBasicMemberInfoRepository: TbViewBasicMemberInfoRepository

    @Autowired
    private lateinit var tbViewBasicProdInfoRepository: TbViewBasicProdInfoRepository

    @Autowired
    private lateinit var tbViewCategoryGroupLargeRepository: TbViewCategoryGroupLargeRepository

    @Autowired
    private lateinit var tbViewCategoryDivideRepository: TbViewCategoryDivideRepository

    @Autowired
    private lateinit var tbViewMngRestrictionInfoRepository: TbViewMngRestrictionInfoRepository

    @Autowired
    private lateinit var tbViewOrderShippingInfoRepository: TbViewOrderShippingInfoRepository

    @Autowired
    private lateinit var tbCategoryRecommendReviewRepository: TbCategoryRecommendReviewRepository

    @Autowired
    private lateinit var redisCacheManager: RedisCacheManager

    @Before
    fun before() {
        tbTopicRepository.deleteAllInBatch()
        tbTopicReviewRepository.deleteAllInBatch()
        tbCategoryRepository.deleteAllInBatch()
        tbReviewRepository.deleteAllInBatch()
        tbViewBasicProdInfoRepository.deleteAllInBatch()
        tbUserRepository.deleteAllInBatch()
        tbViewBasicMemberInfoRepository.deleteAllInBatch()
        tbViewCategoryGroupLargeRepository.deleteAllInBatch()
        tbViewCategoryDivideRepository.deleteAllInBatch()
        tbViewMngRestrictionInfoRepository.deleteAllInBatch()
        tbCategoryRecommendReviewRepository.deleteAllInBatch()
        redisCacheManager.getCache(RedisCacheConfig.COMMON_FIRST_REVIEW_SEQ_CACHE_KEY)?.clear()
    }

    fun setProdData(prodNo: BigInteger, dcateCd: Long) =
            tbViewBasicProdInfoRepository.save(getTbViewBasicProdInfo.apply {
                this.prodNo = prodNo
                this.dcateCd = dcateCd
            })

    fun setUserData() = tbUserRepository.save(getTbUser).also {
        tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo.apply {
            mId = it.mId
        })
    }

    fun setReviewData(prodNo: BigInteger, mId: Long) = tbReviewRepository.save(getTbReview.apply {
        this.prodNo = prodNo
        this.reviewMId = mId
        this.regDate = LocalDate.now().atStartOfDay().toDate()
    })

    fun setCategoryData(dcateCd: Long) = tbCategoryRepository.save(getTbCategory).also {
        tbViewCategoryGroupLargeRepository.save(getTbViewCategoryGroupLarge.apply {
            this.gcateCd = it.gcateCd
        }).also {
            tbViewCategoryDivideRepository.save(getTbViewCategoryDivide.apply {
                this.dcateCd = dcateCd
                this.lcateCd = it.lcateCd
            })
        }
    }

    fun setTopicData(reviewSeqs: List<BigInteger>) = tbTopicRepository.save(getTbTopic).also { tbTopic ->
        reviewSeqs.forEach {
            tbTopicReviewRepository.save(getTbTopicReview.apply {
                topicSeq = tbTopic.topicSeq!!
                reviewSeq = it
            })
        }
    }

    private fun setTopicData(topicName: String) = tbTopicRepository.save(
            getTbTopic.apply {
                this.topicName = topicName
            }
    )

    private fun givenProd(prodNo: BigInteger, dcateCd: Long) =
            tbViewBasicProdInfoRepository.save(
                    getTbViewBasicProdInfo.apply {
                        this.prodNo = prodNo
                        this.dcateCd = dcateCd
                    }
            )


    private fun setMemberAndUserData(mId: Long) =
            tbViewBasicMemberInfoRepository.save(
                    getTbViewBasicMemberInfo.apply {
                        this.mId = mId
                    }).let {
                tbUserRepository.save(
                        getTbUser.apply {
                            this.mId = it.mId
                        }
                )
                it
            }

    private fun setOrderInfo(mId: Long, prodNo: BigInteger, orderOptNo: BigInteger) =
            tbViewOrderShippingInfoRepository.save(
                    DefaultObjectCreator.getTbViewOrderShippingInfo.apply {
                        this.orderOptNo = orderOptNo
                        this.orderMId = mId
                        this.prodNo = prodNo
                        this.orderNo = orderOptNo
                    }
            )

    private fun setCategoryData(gcateCd: Long, dcateCd: Long, dispGcateNm: String): TbCategory {
        val also = tbCategoryRepository.save(
                getTbCategory.apply {
                    this.gcateCd = gcateCd
                    this.dispGcateNm = dispGcateNm
                }
        ).also {
            tbViewCategoryGroupLargeRepository.save(getTbViewCategoryGroupLarge.apply {
                this.gcateCd = it.gcateCd
            }).also {
                tbViewCategoryDivideRepository.save(getTbViewCategoryDivide.apply {
                    this.dcateCd = dcateCd
                    this.lcateCd = it.lcateCd
                })
            }
        }
        return also
    }

    @Test
    fun `v4_0 - getTopicsWithCategory - 우선순위에 따라 토픽, 위메프리뷰, 카테고리 순으로 조회 되어야 한다`() {
        val user = setUserData()
        val topicFeed = tbReviewRepository.save(getTbReview.apply {
            this.prodNo = BigInteger.valueOf(0)
            this.reviewMId = user.mId
            this.regDate = LocalDate.now().atStartOfDay().toDate()
            this.attachCount = 1
        })
        val topic = tbTopicRepository.save(getTbTopic)
        val topicLowPriority = tbTopicRepository.save(getTbTopic.apply {
            priority = 1
            topicName = "토픽2"
        })
        tbTopicReviewRepository.save(getTbTopicReview.apply {
            topicSeq = topic.topicSeq!!
            reviewSeq = topicFeed.reviewSeq!!
        })
        tbTopicReviewRepository.save(getTbTopicReview.apply {
            topicSeq = topicLowPriority.topicSeq!!
            reviewSeq = topicFeed.reviewSeq!!
        })
        val category = tbCategoryRepository.save(getTbCategory)

        topicServiceV4.getTopicsWithCategory(0).also {
            assertEquals(4, it.size)
            assertEquals(FilterChipType.TOPIC, it[0].chipType)
            assertEquals(topic.topicSeq!!.toLong(), it[0].chipCd)
            assertEquals(topic.topicName, it[0].chipNm)
            assertEquals(topicLowPriority.topicSeq!!.toLong(), it[1].chipCd)
            assertEquals(FilterChipType.WMP_REVIEW, it[2].chipType)
            assertEquals(TopicConstant.WEMAKEPRICE_REVIEW_TOPIC_CD, it[2].chipCd)
            assertEquals(TopicConstant.WEMAKEPRICE_REVIEW_TOPIC_NM, it[2].chipNm)
            assertEquals(FilterChipType.CATEGORY, it[3].chipType)
            assertEquals(category.gcateCd, it[3].chipCd)
            assertEquals(category.dispGcateNm, it[3].chipNm)
        }
    }

    @Test
    fun `v4_0 - getTopicsWithCategory - 토픽에 작성된 게시물이 없으면 조회되지 않아야 한다`() {
        tbTopicRepository.save(getTbTopic)
        val category = tbCategoryRepository.save(getTbCategory)

        topicServiceV4.getTopicsWithCategory(0).also {
            assertEquals(2, it.size)
            assertEquals(FilterChipType.WMP_REVIEW, it[0].chipType)
            assertEquals(TopicConstant.WEMAKEPRICE_REVIEW_TOPIC_CD, it[0].chipCd)
            assertEquals(TopicConstant.WEMAKEPRICE_REVIEW_TOPIC_NM, it[0].chipNm)
            assertEquals(FilterChipType.CATEGORY, it[1].chipType)
            assertEquals(category.gcateCd, it[1].chipCd)
            assertEquals(category.dispGcateNm, it[1].chipNm)
        }
    }

    @Test
    fun `v4_0 - getTopicFeedListByLastSeq - 전체 조회`() {
        val user = setUserData()

        val prodWithCategory = setProdData(BigInteger.valueOf(1), 1)
        val category = setCategoryData(prodWithCategory.dcateCd)

        val prodWithoutCategory = setProdData(BigInteger.valueOf(2), 2)

        val wmpReviewWithCategoryAndTopic = setReviewData(prodWithCategory.prodNo, user.mId)
        val wmpReviewWithCategory = setReviewData(prodWithCategory.prodNo, user.mId)
        val wmpReviewWithTopic = setReviewData(prodWithoutCategory.prodNo, user.mId)
        val wmpReviewOnly = setReviewData(prodWithoutCategory.prodNo, user.mId)
        val topicFeed = setReviewData(BigInteger.valueOf(0), user.mId)

        val topic = setTopicData(listOf(
                wmpReviewWithCategoryAndTopic.reviewSeq!!, wmpReviewWithTopic.reviewSeq!!, topicFeed.reviewSeq!!))

        topicServiceV4.getTopicFeedListByLastSeq(0, 0, 0, 10, FilterChipType.ALL, false)
                .also { topicFeedList ->
                    assertEquals(false, topicFeedList.isPhotoReviewOnly)
                    assertEquals(5, topicFeedList.topicFeeds.count())

                    assertEquals(topicFeed.reviewSeq, topicFeedList.topicFeeds[0].reviewSeq)
                    assertEquals(false, topicFeedList.topicFeeds[0].isWmpReview)
                    assertEquals(topicFeed.prodNo, topicFeedList.topicFeeds[0].productNo)
                    assertEquals(null, topicFeedList.topicFeeds[0].productName)
                    assertEquals(null, topicFeedList.topicFeeds[0].optionName)
                    assertEquals(topicFeed.reviewMId, topicFeedList.topicFeeds[0].mId)
                    assertEquals(user.nickname, topicFeedList.topicFeeds[0].userName)
                    assertEquals(false, topicFeedList.topicFeeds[0].isReported)
                    assertEquals(false, topicFeedList.topicFeeds[0].isBanned)
                    assertEquals(false, topicFeedList.topicFeeds[0].isMine)
                    assertEquals(false, topicFeedList.topicFeeds[0].isHelpful)
                    assertEquals(false, topicFeedList.topicFeeds[0].isWithdraw)
                    assertEquals(user.profileImageUri, topicFeedList.topicFeeds[0].profileImageUri)
                    assertEquals(null, topicFeedList.topicFeeds[0].satisfaction)
                    assertEquals(topicFeed.regDate, topicFeedList.topicFeeds[0].reviewDate)
                    assertEquals(null, topicFeedList.topicFeeds[0].badge.userRanking)
                    assertEquals(null, topicFeedList.topicFeeds[0].badge.sortedBadge)
                    assertEquals(topicFeed.reviewContent, topicFeedList.topicFeeds[0].reviewContent)
                    assertEquals(topicFeed.helpfulCount, topicFeedList.topicFeeds[0].helpfulCount)
                    assertEquals(topicFeed.replyCount, topicFeedList.topicFeeds[0].replyCount)
                    assertEquals(topicFeed.attachCount, topicFeedList.topicFeeds[0].reviewImages.count())
                    assertEquals(1, topicFeedList.topicFeeds[0].reviewTopics.count())
                    assertEquals(FilterChipType.TOPIC, topicFeedList.topicFeeds[0].reviewTopics[0].chipType)
                    assertEquals(topic.topicSeq!!.toLong(), topicFeedList.topicFeeds[0].reviewTopics[0].chipCd)
                    assertEquals(topic.topicName, topicFeedList.topicFeeds[0].reviewTopics[0].chipNm)
                    assertEquals(null, topicFeedList.topicFeeds[0].isWishlist)
                    assertEquals(null, topicFeedList.topicFeeds[0].thumbnailUri)

                    assertEquals(wmpReviewOnly.reviewSeq, topicFeedList.topicFeeds[1].reviewSeq)
                    assertEquals(true, topicFeedList.topicFeeds[1].isWmpReview)
                    assertEquals(wmpReviewOnly.prodNo, topicFeedList.topicFeeds[1].productNo)
                    assertEquals(wmpReviewOnly.prodNm, topicFeedList.topicFeeds[1].productName)
                    assertEquals(wmpReviewOnly.optTitle, topicFeedList.topicFeeds[1].optionName)
                    assertEquals(wmpReviewOnly.orderSatisfaction, topicFeedList.topicFeeds[1].satisfaction)
                    assertEquals(1, topicFeedList.topicFeeds[1].reviewTopics.count())
                    assertEquals(FilterChipType.WMP_REVIEW, topicFeedList.topicFeeds[1].reviewTopics[0].chipType)
                    assertEquals(TopicConstant.WEMAKEPRICE_REVIEW_TOPIC_CD,
                                 topicFeedList.topicFeeds[1].reviewTopics[0].chipCd)
                    assertEquals(TopicConstant.WEMAKEPRICE_REVIEW_TOPIC_NM,
                                 topicFeedList.topicFeeds[1].reviewTopics[0].chipNm)
                    assertEquals(false, topicFeedList.topicFeeds[1].isWishlist)
                    assertEquals("https://internal.example.com/wmp-product/2/000/0002/2_small.jpg",
                                 topicFeedList.topicFeeds[1].thumbnailUri)

                    assertEquals(wmpReviewWithTopic.reviewSeq, topicFeedList.topicFeeds[2].reviewSeq)
                    assertEquals(true, topicFeedList.topicFeeds[2].isWmpReview)
                    assertEquals(2, topicFeedList.topicFeeds[2].reviewTopics.count())
                    assertEquals(FilterChipType.TOPIC, topicFeedList.topicFeeds[2].reviewTopics[0].chipType)
                    assertEquals(topic.topicSeq!!.toLong(), topicFeedList.topicFeeds[2].reviewTopics[0].chipCd)
                    assertEquals(topic.topicName, topicFeedList.topicFeeds[2].reviewTopics[0].chipNm)
                    assertEquals(FilterChipType.WMP_REVIEW, topicFeedList.topicFeeds[2].reviewTopics[1].chipType)
                    assertEquals(TopicConstant.WEMAKEPRICE_REVIEW_TOPIC_CD,
                                 topicFeedList.topicFeeds[2].reviewTopics[1].chipCd)
                    assertEquals(TopicConstant.WEMAKEPRICE_REVIEW_TOPIC_NM,
                                 topicFeedList.topicFeeds[2].reviewTopics[1].chipNm)

                    assertEquals(wmpReviewWithCategory.reviewSeq, topicFeedList.topicFeeds[3].reviewSeq)
                    assertEquals(true, topicFeedList.topicFeeds[3].isWmpReview)
                    assertEquals(2, topicFeedList.topicFeeds[3].reviewTopics.count())
                    assertEquals(FilterChipType.WMP_REVIEW, topicFeedList.topicFeeds[3].reviewTopics[0].chipType)
                    assertEquals(TopicConstant.WEMAKEPRICE_REVIEW_TOPIC_CD,
                                 topicFeedList.topicFeeds[3].reviewTopics[0].chipCd)
                    assertEquals(TopicConstant.WEMAKEPRICE_REVIEW_TOPIC_NM,
                                 topicFeedList.topicFeeds[3].reviewTopics[0].chipNm)
                    assertEquals(FilterChipType.CATEGORY, topicFeedList.topicFeeds[3].reviewTopics[1].chipType)
                    assertEquals(category.gcateCd, topicFeedList.topicFeeds[3].reviewTopics[1].chipCd)
                    assertEquals(category.dispGcateNm, topicFeedList.topicFeeds[3].reviewTopics[1].chipNm)

                    assertEquals(wmpReviewWithCategoryAndTopic.reviewSeq, topicFeedList.topicFeeds[4].reviewSeq)
                    assertEquals(true, topicFeedList.topicFeeds[4].isWmpReview)
                    assertEquals(3, topicFeedList.topicFeeds[4].reviewTopics.count())
                    assertEquals(FilterChipType.TOPIC, topicFeedList.topicFeeds[4].reviewTopics[0].chipType)
                    assertEquals(topic.topicSeq!!.toLong(), topicFeedList.topicFeeds[4].reviewTopics[0].chipCd)
                    assertEquals(topic.topicName, topicFeedList.topicFeeds[4].reviewTopics[0].chipNm)
                    assertEquals(FilterChipType.WMP_REVIEW, topicFeedList.topicFeeds[4].reviewTopics[1].chipType)
                    assertEquals(TopicConstant.WEMAKEPRICE_REVIEW_TOPIC_CD,
                                 topicFeedList.topicFeeds[4].reviewTopics[1].chipCd)
                    assertEquals(TopicConstant.WEMAKEPRICE_REVIEW_TOPIC_NM,
                                 topicFeedList.topicFeeds[4].reviewTopics[1].chipNm)
                    assertEquals(FilterChipType.CATEGORY, topicFeedList.topicFeeds[4].reviewTopics[2].chipType)
                    assertEquals(category.gcateCd, topicFeedList.topicFeeds[4].reviewTopics[2].chipCd)
                    assertEquals(category.dispGcateNm, topicFeedList.topicFeeds[4].reviewTopics[2].chipNm)
                }
    }

    @Test
    fun `v4_0 - getTopicFeedListByLastSeq - 전체 조회 - 입력한 리뷰 키부터 조회`() {
        val user = setUserData()

        val prodWithCategory = setProdData(BigInteger.valueOf(1), 1)
        setCategoryData(prodWithCategory.dcateCd)

        val prodWithoutCategory = setProdData(BigInteger.valueOf(2), 2)

        val wmpReviewWithCategoryAndTopic = setReviewData(prodWithCategory.prodNo, user.mId)
        val wmpReviewWithCategory = setReviewData(prodWithCategory.prodNo, user.mId)
        val wmpReviewWithTopic = setReviewData(prodWithoutCategory.prodNo, user.mId)
        val wmpReviewOnly = setReviewData(prodWithoutCategory.prodNo, user.mId)
        val topicFeed = setReviewData(BigInteger.valueOf(0), user.mId)

        setTopicData(listOf(
                wmpReviewWithCategoryAndTopic.reviewSeq!!, wmpReviewWithTopic.reviewSeq!!, topicFeed.reviewSeq!!))

        topicServiceV4.getTopicFeedListByLastSeq(0,
                                                 0,
                                                 wmpReviewOnly.reviewSeq!!.toLong(),
                                                 10,
                                                 FilterChipType.ALL,
                                                 false)
                .also { topicFeedList ->
                    assertEquals(false, topicFeedList.isPhotoReviewOnly)
                    assertEquals(3, topicFeedList.topicFeeds.count())
                    assertEquals(wmpReviewWithTopic.reviewSeq, topicFeedList.topicFeeds[0].reviewSeq)
                    assertEquals(wmpReviewWithCategory.reviewSeq, topicFeedList.topicFeeds[1].reviewSeq)
                    assertEquals(wmpReviewWithCategoryAndTopic.reviewSeq, topicFeedList.topicFeeds[2].reviewSeq)
                }
    }

    @Test
    fun `v4_0 - getTopicFeedListByLastSeq - 전체 조회 - 포토리뷰 조회`() {
        val user = setUserData()

        val reviewWithPhoto = setReviewData(BigInteger.valueOf(0), user.mId)
        setReviewData(BigInteger.valueOf(0), user.mId)

        tbReviewRepository.save(reviewWithPhoto.apply {
            attachCount = 1
        })

        topicServiceV4.getTopicFeedListByLastSeq(0, 0, 0, 10, FilterChipType.ALL, true)
                .also { topicFeedList ->
                    assertEquals(true, topicFeedList.isPhotoReviewOnly)
                    assertEquals(1, topicFeedList.topicFeeds.count())
                    assertEquals(reviewWithPhoto.reviewSeq, topicFeedList.topicFeeds[0].reviewSeq)
                }
    }

    @Test
    fun `v4_0 - getTopicFeedListByLastSeq - 전체 조회 - 리뷰 게시글과 연결된 상품이 판매 중지 되어도 노출 되어야 한다`() {
        val user = setUserData()
        val prod = tbViewBasicProdInfoRepository.save(getTbViewBasicProdInfo.apply {
            prodStatus = ProductStatus.STOP_SALE
        })
        val review = setReviewData(prod.prodNo, user.mId)

        topicServiceV4.getTopicFeedListByLastSeq(0, 0, 0, 10, FilterChipType.ALL, false)
                .also { topicFeedList ->
                    assertEquals(1, topicFeedList.topicFeeds.count())
                    assertEquals(review.reviewSeq, topicFeedList.topicFeeds[0].reviewSeq)
                }
    }

    @Test
    fun `v4_0 - getTopicFeedListByLastSeq - 전체 조회 - 노출 제한 상품은 노출되지 않아야 한다`() {
        val user = setUserData()
        val prod = tbViewBasicProdInfoRepository.save(getTbViewBasicProdInfo.apply {
            adultLimitYn = YnFlag.Const.Y
        })
        setReviewData(prod.prodNo, user.mId)

        topicServiceV4.getTopicFeedListByLastSeq(0, 0, 0, 10, FilterChipType.ALL, false)
                .also { topicFeedList ->
                    assertEquals(0, topicFeedList.topicFeeds.count())
                }
    }

    @Test
    fun `v4_0 - getTopicFeedListByLastSeq - 토픽 조회`() {
        val user = setUserData()

        val prodWithCategory = setProdData(BigInteger.valueOf(1), 1)
        val category = setCategoryData(prodWithCategory.dcateCd)

        val prodWithoutCategory = setProdData(BigInteger.valueOf(2), 2)

        val wmpReviewWithCategoryAndTopic = setReviewData(prodWithCategory.prodNo, user.mId)
        setReviewData(prodWithCategory.prodNo, user.mId) //wmpReviewWithCategory
        val wmpReviewWithTopic = setReviewData(prodWithoutCategory.prodNo, user.mId)
        setReviewData(prodWithoutCategory.prodNo, user.mId) //wmpReviewOnly
        val topicFeed = setReviewData(BigInteger.valueOf(0), user.mId)

        val topic = setTopicData(listOf(
                wmpReviewWithCategoryAndTopic.reviewSeq!!, wmpReviewWithTopic.reviewSeq!!, topicFeed.reviewSeq!!))

        topicServiceV4.getTopicFeedListByLastSeq(0, topic.topicSeq!!.toLong(), 0, 10, FilterChipType.TOPIC, false)
                .also { topicFeedList ->
                    assertEquals(false, topicFeedList.isPhotoReviewOnly)
                    assertEquals(3, topicFeedList.topicFeeds.count())

                    assertEquals(topicFeed.reviewSeq, topicFeedList.topicFeeds[0].reviewSeq)
                    assertEquals(false, topicFeedList.topicFeeds[0].isWmpReview)
                    assertEquals(topicFeed.prodNo, topicFeedList.topicFeeds[0].productNo)
                    assertEquals(null, topicFeedList.topicFeeds[0].productName)
                    assertEquals(null, topicFeedList.topicFeeds[0].optionName)
                    assertEquals(topicFeed.reviewMId, topicFeedList.topicFeeds[0].mId)
                    assertEquals(user.nickname, topicFeedList.topicFeeds[0].userName)
                    assertEquals(false, topicFeedList.topicFeeds[0].isReported)
                    assertEquals(false, topicFeedList.topicFeeds[0].isBanned)
                    assertEquals(false, topicFeedList.topicFeeds[0].isMine)
                    assertEquals(false, topicFeedList.topicFeeds[0].isHelpful)
                    assertEquals(false, topicFeedList.topicFeeds[0].isWithdraw)
                    assertEquals(user.profileImageUri, topicFeedList.topicFeeds[0].profileImageUri)
                    assertEquals(null, topicFeedList.topicFeeds[0].satisfaction)
                    assertEquals(topicFeed.regDate, topicFeedList.topicFeeds[0].reviewDate)
                    assertEquals(null, topicFeedList.topicFeeds[0].badge.userRanking)
                    assertEquals(null, topicFeedList.topicFeeds[0].badge.sortedBadge)
                    assertEquals(topicFeed.reviewContent, topicFeedList.topicFeeds[0].reviewContent)
                    assertEquals(topicFeed.helpfulCount, topicFeedList.topicFeeds[0].helpfulCount)
                    assertEquals(topicFeed.replyCount, topicFeedList.topicFeeds[0].replyCount)
                    assertEquals(topicFeed.attachCount, topicFeedList.topicFeeds[0].reviewImages.count())
                    assertEquals(1, topicFeedList.topicFeeds[0].reviewTopics.count())
                    assertEquals(FilterChipType.TOPIC, topicFeedList.topicFeeds[0].reviewTopics[0].chipType)
                    assertEquals(topic.topicSeq!!.toLong(), topicFeedList.topicFeeds[0].reviewTopics[0].chipCd)
                    assertEquals(topic.topicName, topicFeedList.topicFeeds[0].reviewTopics[0].chipNm)
                    assertEquals(null, topicFeedList.topicFeeds[0].isWishlist)
                    assertEquals(null, topicFeedList.topicFeeds[0].thumbnailUri)

                    assertEquals(wmpReviewWithTopic.reviewSeq, topicFeedList.topicFeeds[1].reviewSeq)
                    assertEquals(true, topicFeedList.topicFeeds[1].isWmpReview)
                    assertEquals(wmpReviewWithTopic.prodNo, topicFeedList.topicFeeds[1].productNo)
                    assertEquals(wmpReviewWithTopic.prodNm, topicFeedList.topicFeeds[1].productName)
                    assertEquals(wmpReviewWithTopic.optTitle, topicFeedList.topicFeeds[1].optionName)
                    assertEquals(wmpReviewWithTopic.orderSatisfaction, topicFeedList.topicFeeds[1].satisfaction)
                    assertEquals(2, topicFeedList.topicFeeds[1].reviewTopics.count())
                    assertEquals(FilterChipType.TOPIC, topicFeedList.topicFeeds[1].reviewTopics[0].chipType)
                    assertEquals(topic.topicSeq!!.toLong(), topicFeedList.topicFeeds[1].reviewTopics[0].chipCd)
                    assertEquals(topic.topicName, topicFeedList.topicFeeds[1].reviewTopics[0].chipNm)
                    assertEquals(FilterChipType.WMP_REVIEW, topicFeedList.topicFeeds[1].reviewTopics[1].chipType)
                    assertEquals(TopicConstant.WEMAKEPRICE_REVIEW_TOPIC_CD,
                                 topicFeedList.topicFeeds[1].reviewTopics[1].chipCd)
                    assertEquals(TopicConstant.WEMAKEPRICE_REVIEW_TOPIC_NM,
                                 topicFeedList.topicFeeds[1].reviewTopics[1].chipNm)
                    assertEquals(false, topicFeedList.topicFeeds[1].isWishlist)
                    assertEquals("https://internal.example.com/wmp-product/2/000/0002/2_small.jpg",
                                 topicFeedList.topicFeeds[1].thumbnailUri)

                    assertEquals(wmpReviewWithCategoryAndTopic.reviewSeq, topicFeedList.topicFeeds[2].reviewSeq)
                    assertEquals(true, topicFeedList.topicFeeds[2].isWmpReview)
                    assertEquals(3, topicFeedList.topicFeeds[2].reviewTopics.count())
                    assertEquals(FilterChipType.TOPIC, topicFeedList.topicFeeds[2].reviewTopics[0].chipType)
                    assertEquals(topic.topicSeq!!.toLong(), topicFeedList.topicFeeds[2].reviewTopics[0].chipCd)
                    assertEquals(topic.topicName, topicFeedList.topicFeeds[2].reviewTopics[0].chipNm)
                    assertEquals(FilterChipType.WMP_REVIEW, topicFeedList.topicFeeds[2].reviewTopics[1].chipType)
                    assertEquals(TopicConstant.WEMAKEPRICE_REVIEW_TOPIC_CD,
                                 topicFeedList.topicFeeds[2].reviewTopics[1].chipCd)
                    assertEquals(TopicConstant.WEMAKEPRICE_REVIEW_TOPIC_NM,
                                 topicFeedList.topicFeeds[2].reviewTopics[1].chipNm)
                    assertEquals(FilterChipType.CATEGORY, topicFeedList.topicFeeds[2].reviewTopics[2].chipType)
                    assertEquals(category.gcateCd, topicFeedList.topicFeeds[2].reviewTopics[2].chipCd)
                    assertEquals(category.dispGcateNm, topicFeedList.topicFeeds[2].reviewTopics[2].chipNm)
                }
    }

    @Test
    fun `v4_0 - getTopicFeedListByLastSeq - 토픽 조회 - 입력한 리뷰 키부터 조회`() {
        val user = setUserData()

        val prodWithCategory = setProdData(BigInteger.valueOf(1), 1)
        setCategoryData(prodWithCategory.dcateCd)

        val prodWithoutCategory = setProdData(BigInteger.valueOf(2), 2)

        val wmpReviewWithCategoryAndTopic = setReviewData(prodWithCategory.prodNo, user.mId)
        setReviewData(prodWithCategory.prodNo, user.mId) //wmpReviewWithCategory
        val wmpReviewWithTopic = setReviewData(prodWithoutCategory.prodNo, user.mId)
        setReviewData(prodWithoutCategory.prodNo, user.mId)
        val topicFeed = setReviewData(BigInteger.valueOf(0), user.mId)

        val topic = setTopicData(listOf(
                wmpReviewWithCategoryAndTopic.reviewSeq!!, wmpReviewWithTopic.reviewSeq!!, topicFeed.reviewSeq!!))

        topicServiceV4.getTopicFeedListByLastSeq(0,
                                                 topic.topicSeq!!.toLong(),
                                                 topicFeed.reviewSeq!!.toLong(),
                                                 10,
                                                 FilterChipType.TOPIC,
                                                 false)
                .also { topicFeedList ->
                    assertEquals(false, topicFeedList.isPhotoReviewOnly)
                    assertEquals(2, topicFeedList.topicFeeds.count())
                    assertEquals(wmpReviewWithTopic.reviewSeq, topicFeedList.topicFeeds[0].reviewSeq)
                    assertEquals(wmpReviewWithCategoryAndTopic.reviewSeq, topicFeedList.topicFeeds[1].reviewSeq)
                }
    }

    @Test
    fun `v4_0 - getTopicFeedListByLastSeq - 토픽 조회 - 포토리뷰 조회`() {
        val user = setUserData()

        val prod = setProdData(BigInteger.valueOf(1), 1)

        val reviewWithPhoto = setReviewData(prod.prodNo, user.mId)
        val reviewWithoutPhoto = setReviewData(prod.prodNo, user.mId)

        val topic = setTopicData(listOf(
                reviewWithPhoto.reviewSeq!!, reviewWithoutPhoto.reviewSeq!!))

        tbReviewRepository.save(reviewWithPhoto.apply {
            attachCount = 1
        })

        topicServiceV4.getTopicFeedListByLastSeq(0, topic.topicSeq!!.toLong(), 0, 10, FilterChipType.ALL, true)
                .also { topicFeedList ->
                    assertEquals(true, topicFeedList.isPhotoReviewOnly)
                    assertEquals(1, topicFeedList.topicFeeds.count())
                    assertEquals(reviewWithPhoto.reviewSeq, topicFeedList.topicFeeds[0].reviewSeq)
                }
    }

    @Test
    fun `v4_0 - getTopicFeedListByLastSeq - 토픽 조회 - 리뷰 게시글과 연결된 상품이 판매 중지 되어도 노출 되어야 한다`() {
        val user = setUserData()
        val prod = tbViewBasicProdInfoRepository.save(getTbViewBasicProdInfo.apply {
            prodStatus = ProductStatus.STOP_SALE
        })
        val review = setReviewData(prod.prodNo, user.mId)
        val topic = setTopicData(listOf(review.reviewSeq!!))

        topicServiceV4.getTopicFeedListByLastSeq(0, topic.topicSeq!!.toLong(), 0, 10, FilterChipType.TOPIC, false)
                .also { topicFeedList ->
                    assertEquals(1, topicFeedList.topicFeeds.count())
                    assertEquals(review.reviewSeq, topicFeedList.topicFeeds[0].reviewSeq)
                }
    }

    @Test
    fun `v4_0 - getTopicFeedListByLastSeq - 토픽 조회 - 노출 제한 상품은 노출되지 않아야 한다`() {
        val user = setUserData()
        val prod = tbViewBasicProdInfoRepository.save(getTbViewBasicProdInfo.apply {
            adultLimitYn = YnFlag.Const.Y
        })
        val review = setReviewData(prod.prodNo, user.mId)
        val topic = setTopicData(listOf(review.reviewSeq!!))

        topicServiceV4.getTopicFeedListByLastSeq(0, topic.topicSeq!!.toLong(), 0, 10, FilterChipType.TOPIC, false)
                .also { topicFeedList ->
                    assertEquals(0, topicFeedList.topicFeeds.count())
                }
    }

    @Test
    fun `v4_0 - getTopicFeedListByLastSeq - 위메프리뷰 조회`() {
        val user = setUserData()

        val prodWithCategory = setProdData(BigInteger.valueOf(1), 1)
        val category = setCategoryData(prodWithCategory.dcateCd)

        val prodWithoutCategory = setProdData(BigInteger.valueOf(2), 2)

        val wmpReviewWithCategoryAndTopic = setReviewData(prodWithCategory.prodNo, user.mId)
        val wmpReviewWithCategory = setReviewData(prodWithCategory.prodNo, user.mId)
        val wmpReviewWithTopic = setReviewData(prodWithoutCategory.prodNo, user.mId)
        val wmpReviewOnly = setReviewData(prodWithoutCategory.prodNo, user.mId)
        val topicFeed = setReviewData(BigInteger.valueOf(0), user.mId)

        val topic = setTopicData(listOf(
                wmpReviewWithCategoryAndTopic.reviewSeq!!, wmpReviewWithTopic.reviewSeq!!, topicFeed.reviewSeq!!))

        topicServiceV4.getTopicFeedListByLastSeq(0, 0, 0, 10, FilterChipType.WMP_REVIEW, false)
                .also { topicFeedList ->
                    assertEquals(false, topicFeedList.isPhotoReviewOnly)
                    assertEquals(4, topicFeedList.topicFeeds.count())

                    assertEquals(wmpReviewOnly.reviewSeq, topicFeedList.topicFeeds[0].reviewSeq)
                    assertEquals(true, topicFeedList.topicFeeds[0].isWmpReview)
                    assertEquals(wmpReviewOnly.prodNo, topicFeedList.topicFeeds[0].productNo)
                    assertEquals(wmpReviewOnly.prodNm, topicFeedList.topicFeeds[0].productName)
                    assertEquals(wmpReviewOnly.optTitle, topicFeedList.topicFeeds[0].optionName)
                    assertEquals(wmpReviewOnly.reviewMId, topicFeedList.topicFeeds[0].mId)
                    assertEquals(user.nickname, topicFeedList.topicFeeds[0].userName)
                    assertEquals(false, topicFeedList.topicFeeds[0].isReported)
                    assertEquals(false, topicFeedList.topicFeeds[0].isBanned)
                    assertEquals(false, topicFeedList.topicFeeds[0].isMine)
                    assertEquals(false, topicFeedList.topicFeeds[0].isHelpful)
                    assertEquals(false, topicFeedList.topicFeeds[0].isWithdraw)
                    assertEquals(user.profileImageUri, topicFeedList.topicFeeds[0].profileImageUri)
                    assertEquals(wmpReviewOnly.orderSatisfaction, topicFeedList.topicFeeds[0].satisfaction)
                    assertEquals(wmpReviewOnly.regDate, topicFeedList.topicFeeds[0].reviewDate)
                    assertEquals(null, topicFeedList.topicFeeds[0].badge.userRanking)
                    assertEquals(null, topicFeedList.topicFeeds[0].badge.sortedBadge)
                    assertEquals(wmpReviewOnly.reviewContent, topicFeedList.topicFeeds[0].reviewContent)
                    assertEquals(wmpReviewOnly.helpfulCount, topicFeedList.topicFeeds[0].helpfulCount)
                    assertEquals(wmpReviewOnly.replyCount, topicFeedList.topicFeeds[0].replyCount)
                    assertEquals(wmpReviewOnly.attachCount, topicFeedList.topicFeeds[0].reviewImages.count())
                    assertEquals(1, topicFeedList.topicFeeds[0].reviewTopics.count())
                    assertEquals(FilterChipType.WMP_REVIEW, topicFeedList.topicFeeds[0].reviewTopics[0].chipType)
                    assertEquals(TopicConstant.WEMAKEPRICE_REVIEW_TOPIC_CD,
                                 topicFeedList.topicFeeds[0].reviewTopics[0].chipCd)
                    assertEquals(TopicConstant.WEMAKEPRICE_REVIEW_TOPIC_NM,
                                 topicFeedList.topicFeeds[0].reviewTopics[0].chipNm)
                    assertEquals(false, topicFeedList.topicFeeds[0].isWishlist)
                    assertEquals("https://internal.example.com/wmp-product/2/000/0002/2_small.jpg",
                                 topicFeedList.topicFeeds[0].thumbnailUri)

                    assertEquals(wmpReviewWithTopic.reviewSeq, topicFeedList.topicFeeds[1].reviewSeq)
                    assertEquals(true, topicFeedList.topicFeeds[1].isWmpReview)
                    assertEquals(2, topicFeedList.topicFeeds[1].reviewTopics.count())
                    assertEquals(FilterChipType.TOPIC, topicFeedList.topicFeeds[1].reviewTopics[0].chipType)
                    assertEquals(topic.topicSeq!!.toLong(), topicFeedList.topicFeeds[1].reviewTopics[0].chipCd)
                    assertEquals(topic.topicName, topicFeedList.topicFeeds[1].reviewTopics[0].chipNm)
                    assertEquals(FilterChipType.WMP_REVIEW, topicFeedList.topicFeeds[1].reviewTopics[1].chipType)
                    assertEquals(TopicConstant.WEMAKEPRICE_REVIEW_TOPIC_CD,
                                 topicFeedList.topicFeeds[1].reviewTopics[1].chipCd)
                    assertEquals(TopicConstant.WEMAKEPRICE_REVIEW_TOPIC_NM,
                                 topicFeedList.topicFeeds[1].reviewTopics[1].chipNm)

                    assertEquals(wmpReviewWithCategory.reviewSeq, topicFeedList.topicFeeds[2].reviewSeq)
                    assertEquals(true, topicFeedList.topicFeeds[2].isWmpReview)
                    assertEquals(2, topicFeedList.topicFeeds[2].reviewTopics.count())
                    assertEquals(FilterChipType.WMP_REVIEW, topicFeedList.topicFeeds[2].reviewTopics[0].chipType)
                    assertEquals(TopicConstant.WEMAKEPRICE_REVIEW_TOPIC_CD,
                                 topicFeedList.topicFeeds[2].reviewTopics[0].chipCd)
                    assertEquals(TopicConstant.WEMAKEPRICE_REVIEW_TOPIC_NM,
                                 topicFeedList.topicFeeds[2].reviewTopics[0].chipNm)
                    assertEquals(FilterChipType.CATEGORY, topicFeedList.topicFeeds[2].reviewTopics[1].chipType)
                    assertEquals(category.gcateCd, topicFeedList.topicFeeds[2].reviewTopics[1].chipCd)
                    assertEquals(category.dispGcateNm, topicFeedList.topicFeeds[2].reviewTopics[1].chipNm)

                    assertEquals(wmpReviewWithCategoryAndTopic.reviewSeq, topicFeedList.topicFeeds[3].reviewSeq)
                    assertEquals(true, topicFeedList.topicFeeds[3].isWmpReview)
                    assertEquals(3, topicFeedList.topicFeeds[3].reviewTopics.count())
                    assertEquals(FilterChipType.TOPIC, topicFeedList.topicFeeds[3].reviewTopics[0].chipType)
                    assertEquals(topic.topicSeq!!.toLong(), topicFeedList.topicFeeds[3].reviewTopics[0].chipCd)
                    assertEquals(topic.topicName, topicFeedList.topicFeeds[3].reviewTopics[0].chipNm)
                    assertEquals(FilterChipType.WMP_REVIEW, topicFeedList.topicFeeds[3].reviewTopics[1].chipType)
                    assertEquals(TopicConstant.WEMAKEPRICE_REVIEW_TOPIC_CD,
                                 topicFeedList.topicFeeds[3].reviewTopics[1].chipCd)
                    assertEquals(TopicConstant.WEMAKEPRICE_REVIEW_TOPIC_NM,
                                 topicFeedList.topicFeeds[3].reviewTopics[1].chipNm)
                    assertEquals(FilterChipType.CATEGORY, topicFeedList.topicFeeds[3].reviewTopics[2].chipType)
                    assertEquals(category.gcateCd, topicFeedList.topicFeeds[3].reviewTopics[2].chipCd)
                    assertEquals(category.dispGcateNm, topicFeedList.topicFeeds[3].reviewTopics[2].chipNm)
                }
    }

    @Test
    fun `v4_0 - getTopicFeedListByLastSeq - 위메프리뷰 조회 - 입력한 리뷰 키부터 조회`() {
        val user = setUserData()

        val prodWithCategory = setProdData(BigInteger.valueOf(1), 1)
        setCategoryData(prodWithCategory.dcateCd)

        val prodWithoutCategory = setProdData(BigInteger.valueOf(2), 2)

        val wmpReviewWithCategoryAndTopic = setReviewData(prodWithCategory.prodNo, user.mId)
        val wmpReviewWithCategory = setReviewData(prodWithCategory.prodNo, user.mId)
        val wmpReviewWithTopic = setReviewData(prodWithoutCategory.prodNo, user.mId)
        val wmpReviewOnly = setReviewData(prodWithoutCategory.prodNo, user.mId)
        val topicFeed = setReviewData(BigInteger.valueOf(0), user.mId)

        setTopicData(listOf(
                wmpReviewWithCategoryAndTopic.reviewSeq!!, wmpReviewWithTopic.reviewSeq!!, topicFeed.reviewSeq!!))

        topicServiceV4.getTopicFeedListByLastSeq(0,
                                                 0,
                                                 wmpReviewOnly.reviewSeq!!.toLong(),
                                                 10,
                                                 FilterChipType.WMP_REVIEW,
                                                 false)
                .also { topicFeedList ->
                    assertEquals(false, topicFeedList.isPhotoReviewOnly)
                    assertEquals(3, topicFeedList.topicFeeds.count())
                    assertEquals(wmpReviewWithTopic.reviewSeq, topicFeedList.topicFeeds[0].reviewSeq)
                    assertEquals(wmpReviewWithCategory.reviewSeq, topicFeedList.topicFeeds[1].reviewSeq)
                    assertEquals(wmpReviewWithCategoryAndTopic.reviewSeq, topicFeedList.topicFeeds[2].reviewSeq)
                }
    }

    @Test
    fun `v4_0 - getTopicFeedListByLastSeq - 위메프리뷰 조회 - 포토리뷰 조회`() {
        val user = setUserData()

        val prod = setProdData(BigInteger.valueOf(1), 1)

        val reviewWithPhoto = setReviewData(prod.prodNo, user.mId)
        setReviewData(prod.prodNo, user.mId)

        tbReviewRepository.save(reviewWithPhoto.apply {
            attachCount = 1
        })

        topicServiceV4.getTopicFeedListByLastSeq(0, 0, 0, 10, FilterChipType.WMP_REVIEW, true)
                .also { topicFeedList ->
                    assertEquals(true, topicFeedList.isPhotoReviewOnly)
                    assertEquals(1, topicFeedList.topicFeeds.count())
                    assertEquals(reviewWithPhoto.reviewSeq, topicFeedList.topicFeeds[0].reviewSeq)
                }
    }

    @Test
    fun `v4_0 - getTopicFeedListByLastSeq - 위메프리뷰 조회 - 리뷰 게시글과 연결된 상품이 판매 중지 되어도 노출 되어야 한다`() {
        val user = setUserData()
        val prod = tbViewBasicProdInfoRepository.save(getTbViewBasicProdInfo.apply {
            prodStatus = ProductStatus.STOP_SALE
        })
        val tbReview = setReviewData(prod.prodNo, user.mId)

        topicServiceV4.getTopicFeedListByLastSeq(0, 0, 0, 10, FilterChipType.WMP_REVIEW, false)
                .also { topicFeedList ->
                    assertEquals(1, topicFeedList.topicFeeds.count())
                    assertEquals(tbReview.reviewSeq, topicFeedList.topicFeeds[0].reviewSeq)
                }
    }

    @Test
    fun `v4_0 - getTopicFeedListByLastSeq - 위메프리뷰 조회 - 노출 제한 상품은 노출되지 않아야 한다`() {
        val user = setUserData()
        val prod = tbViewBasicProdInfoRepository.save(getTbViewBasicProdInfo.apply {
            adultLimitYn = YnFlag.Const.Y
        })
        setReviewData(prod.prodNo, user.mId)

        topicServiceV4.getTopicFeedListByLastSeq(0, 0, 0, 10, FilterChipType.WMP_REVIEW, false)
                .also { topicFeedList ->
                    assertEquals(0, topicFeedList.topicFeeds.count())
                }
    }

    @Test
    fun `v4_0 - getTopicFeedListByLastSeq - 카테고리 조회`() {
        val user = setUserData()

        val prodWithCategory = setProdData(BigInteger.valueOf(1), 1)
        val category = setCategoryData(prodWithCategory.dcateCd)

        val prodWithoutCategory = setProdData(BigInteger.valueOf(2), 2)

        val wmpReviewWithCategoryAndTopic = setReviewData(prodWithCategory.prodNo, user.mId)
        val wmpReviewWithCategory = setReviewData(prodWithCategory.prodNo, user.mId)
        val wmpReviewWithTopic = setReviewData(prodWithoutCategory.prodNo, user.mId)
        setReviewData(prodWithoutCategory.prodNo, user.mId) //wmpReviewOnly
        val topicFeed = setReviewData(BigInteger.valueOf(0), user.mId)

        val topic = setTopicData(listOf(
                wmpReviewWithCategoryAndTopic.reviewSeq!!, wmpReviewWithTopic.reviewSeq!!, topicFeed.reviewSeq!!))

        topicServiceV4.getTopicFeedListByLastSeq(0, category.gcateCd, 0, 10, FilterChipType.CATEGORY, false)
                .also { topicFeedList ->
                    assertEquals(false, topicFeedList.isPhotoReviewOnly)
                    assertEquals(2, topicFeedList.topicFeeds.count())

                    assertEquals(wmpReviewWithCategory.reviewSeq, topicFeedList.topicFeeds[0].reviewSeq)
                    assertEquals(true, topicFeedList.topicFeeds[0].isWmpReview)
                    assertEquals(wmpReviewWithCategory.prodNo, topicFeedList.topicFeeds[0].productNo)
                    assertEquals(wmpReviewWithCategory.prodNm, topicFeedList.topicFeeds[0].productName)
                    assertEquals(wmpReviewWithCategory.optTitle, topicFeedList.topicFeeds[0].optionName)
                    assertEquals(wmpReviewWithCategory.reviewMId, topicFeedList.topicFeeds[0].mId)
                    assertEquals(user.nickname, topicFeedList.topicFeeds[0].userName)
                    assertEquals(false, topicFeedList.topicFeeds[0].isReported)
                    assertEquals(false, topicFeedList.topicFeeds[0].isBanned)
                    assertEquals(false, topicFeedList.topicFeeds[0].isMine)
                    assertEquals(false, topicFeedList.topicFeeds[0].isHelpful)
                    assertEquals(false, topicFeedList.topicFeeds[0].isWithdraw)
                    assertEquals(user.profileImageUri, topicFeedList.topicFeeds[0].profileImageUri)
                    assertEquals(wmpReviewWithCategory.orderSatisfaction, topicFeedList.topicFeeds[0].satisfaction)
                    assertEquals(wmpReviewWithCategory.regDate, topicFeedList.topicFeeds[0].reviewDate)
                    assertEquals(null, topicFeedList.topicFeeds[0].badge.userRanking)
                    assertEquals(null, topicFeedList.topicFeeds[0].badge.sortedBadge)
                    assertEquals(wmpReviewWithCategory.reviewContent, topicFeedList.topicFeeds[0].reviewContent)
                    assertEquals(wmpReviewWithCategory.helpfulCount, topicFeedList.topicFeeds[0].helpfulCount)
                    assertEquals(wmpReviewWithCategory.replyCount, topicFeedList.topicFeeds[0].replyCount)
                    assertEquals(wmpReviewWithCategory.attachCount, topicFeedList.topicFeeds[0].reviewImages.count())
                    assertEquals(2, topicFeedList.topicFeeds[0].reviewTopics.count())
                    assertEquals(FilterChipType.WMP_REVIEW, topicFeedList.topicFeeds[0].reviewTopics[0].chipType)
                    assertEquals(TopicConstant.WEMAKEPRICE_REVIEW_TOPIC_CD,
                                 topicFeedList.topicFeeds[0].reviewTopics[0].chipCd)
                    assertEquals(TopicConstant.WEMAKEPRICE_REVIEW_TOPIC_NM,
                                 topicFeedList.topicFeeds[0].reviewTopics[0].chipNm)
                    assertEquals(FilterChipType.CATEGORY, topicFeedList.topicFeeds[0].reviewTopics[1].chipType)
                    assertEquals(category.gcateCd, topicFeedList.topicFeeds[0].reviewTopics[1].chipCd)
                    assertEquals(category.dispGcateNm, topicFeedList.topicFeeds[0].reviewTopics[1].chipNm)
                    assertEquals(false, topicFeedList.topicFeeds[0].isWishlist)
                    assertEquals("https://internal.example.com/wmp-product/1/000/0001/1_small.jpg",
                                 topicFeedList.topicFeeds[0].thumbnailUri)

                    assertEquals(wmpReviewWithCategoryAndTopic.reviewSeq, topicFeedList.topicFeeds[1].reviewSeq)
                    assertEquals(true, topicFeedList.topicFeeds[1].isWmpReview)
                    assertEquals(3, topicFeedList.topicFeeds[1].reviewTopics.count())
                    assertEquals(FilterChipType.TOPIC, topicFeedList.topicFeeds[1].reviewTopics[0].chipType)
                    assertEquals(topic.topicSeq!!.toLong(), topicFeedList.topicFeeds[1].reviewTopics[0].chipCd)
                    assertEquals(topic.topicName, topicFeedList.topicFeeds[1].reviewTopics[0].chipNm)
                    assertEquals(FilterChipType.WMP_REVIEW, topicFeedList.topicFeeds[1].reviewTopics[1].chipType)
                    assertEquals(TopicConstant.WEMAKEPRICE_REVIEW_TOPIC_CD,
                                 topicFeedList.topicFeeds[1].reviewTopics[1].chipCd)
                    assertEquals(TopicConstant.WEMAKEPRICE_REVIEW_TOPIC_NM,
                                 topicFeedList.topicFeeds[1].reviewTopics[1].chipNm)
                    assertEquals(FilterChipType.CATEGORY, topicFeedList.topicFeeds[1].reviewTopics[2].chipType)
                    assertEquals(category.gcateCd, topicFeedList.topicFeeds[1].reviewTopics[2].chipCd)
                    assertEquals(category.dispGcateNm, topicFeedList.topicFeeds[1].reviewTopics[2].chipNm)
                }
    }

    @Test
    fun `v4_0 - getTopicFeedListByLastSeq - 카테고리 조회 - 입력한 리뷰 키부터 조회`() {
        val user = setUserData()

        val prodWithCategory = setProdData(BigInteger.valueOf(1), 1)
        val category = setCategoryData(prodWithCategory.dcateCd)

        val prodWithoutCategory = setProdData(BigInteger.valueOf(2), 2)

        val wmpReviewWithCategoryAndTopic = setReviewData(prodWithCategory.prodNo, user.mId)
        val wmpReviewWithCategory = setReviewData(prodWithCategory.prodNo, user.mId)
        val wmpReviewWithTopic = setReviewData(prodWithoutCategory.prodNo, user.mId)
        setReviewData(prodWithoutCategory.prodNo, user.mId) //wmpReviewOnly
        val topicFeed = setReviewData(BigInteger.valueOf(0), user.mId)

        setTopicData(listOf(
                wmpReviewWithCategoryAndTopic.reviewSeq!!, wmpReviewWithTopic.reviewSeq!!, topicFeed.reviewSeq!!))

        topicServiceV4.getTopicFeedListByLastSeq(0,
                                                 category.gcateCd,
                                                 wmpReviewWithCategory.reviewSeq!!.toLong(),
                                                 10,
                                                 FilterChipType.CATEGORY,
                                                 false)
                .also { topicFeedList ->
                    assertEquals(false, topicFeedList.isPhotoReviewOnly)
                    assertEquals(1, topicFeedList.topicFeeds.count())
                    assertEquals(wmpReviewWithCategoryAndTopic.reviewSeq, topicFeedList.topicFeeds[0].reviewSeq)
                }
    }

    @Test
    fun `v4_0 - getTopicFeedListByLastSeq - 카테고리 조회 - 포토리뷰 조회`() {
        val user = setUserData()

        val prod = setProdData(BigInteger.valueOf(1), 1)
        val category = setCategoryData(prod.dcateCd)

        val reviewWithPhoto = setReviewData(prod.prodNo, user.mId)
        setReviewData(prod.prodNo, user.mId)

        tbReviewRepository.save(reviewWithPhoto.apply {
            attachCount = 1
        })

        topicServiceV4.getTopicFeedListByLastSeq(0, category.gcateCd, 0, 10, FilterChipType.CATEGORY, true)
                .also { topicFeedList ->
                    assertEquals(true, topicFeedList.isPhotoReviewOnly)
                    assertEquals(1, topicFeedList.topicFeeds.count())
                    assertEquals(reviewWithPhoto.reviewSeq, topicFeedList.topicFeeds[0].reviewSeq)
                }
    }

    @Test
    fun `v4_0 - getTopicFeedListByLastSeq - 카테고리 조회 - 리뷰 게시글과 연결된 상품이 판매 중지 되어도 노출 되어야 한다`() {
        val user = setUserData()
        val prod = tbViewBasicProdInfoRepository.save(getTbViewBasicProdInfo.apply {
            prodStatus = ProductStatus.STOP_SALE
        })
        val category = setCategoryData(prod.dcateCd)
        val tbReview = setReviewData(prod.prodNo, user.mId)

        topicServiceV4.getTopicFeedListByLastSeq(0, category.gcateCd, 0, 10, FilterChipType.CATEGORY, false)
                .also { topicFeedList ->
                    assertEquals(1, topicFeedList.topicFeeds.count())
                    assertEquals(tbReview.reviewSeq, topicFeedList.topicFeeds[0].reviewSeq)
                }
    }

    @Test
    fun `v4_0 - getTopicFeedListByLastSeq - 카테고리 조회 - 노출 제한 상품은 노출되지 않아야 한다`() {
        val user = setUserData()
        val prod = tbViewBasicProdInfoRepository.save(getTbViewBasicProdInfo.apply {
            adultLimitYn = YnFlag.Const.Y
        })
        val category = setCategoryData(prod.dcateCd)
        setReviewData(prod.prodNo, user.mId)

        topicServiceV4.getTopicFeedListByLastSeq(0, category.gcateCd, 0, 10, FilterChipType.CATEGORY, false)
                .also { topicFeedList ->
                    assertEquals(0, topicFeedList.topicFeeds.count())
                }
    }

    @Test
    fun `v4_0 - getRecommendTopicFeedList - ALL`() {
        val user = setMemberAndUserData(100)

        setCategoryData(20, 10, "카테고리1")
        setCategoryData(30, 15, "카테고리2")

        for (i: Int in 1..50) {
            givenProd(i.toBigInteger(), 10).also { prod ->
                setOrderInfo(user.mId, prod.prodNo, i.toBigInteger()).also { order ->
                    tbReviewRepository.save(
                            getTbReview.apply {
                                this.prodNo = prod.prodNo
                                this.orderOptNo = order.orderOptNo
                                this.reviewMId = user.mId
                                this.orderNo = order.orderNo
                                this.content = "$i test"
                            }
                    )
                }
            }
        }

        for (i: Int in 51..100) {
            givenProd(i.toBigInteger(), 15).also { prod ->
                setOrderInfo(user.mId, prod.prodNo, i.toBigInteger()).also { order ->
                    tbReviewRepository.save(
                            getTbReview.apply {
                                this.prodNo = prod.prodNo
                                this.orderOptNo = order.orderOptNo
                                this.reviewMId = user.mId
                                this.orderNo = order.orderNo
                                this.content = "$i test"
                            }
                    )
                }
            }
        }

        for (i: Int in 1..50 step 2) {
            tbCategoryRecommendReviewRepository.save(
                    TbCategoryRecommendReview(
                            1,
                            20,
                            tbReviewRepository.findAll().find { it.content == "$i test" }!!.reviewSeq!!,
                            Date()
                    )
            )
        }

        for (i: Int in 51..100 step 2) {
            tbCategoryRecommendReviewRepository.save(
                    TbCategoryRecommendReview(
                            2,
                            30,
                            tbReviewRepository.findAll().find { it.content == "$i test" }!!.reviewSeq!!,
                            Date()
                    )
            )
        }

        topicServiceV4.getRecommendTopicFeedList(FilterChipType.ALL, 0L, user.mId, false, 2).also {
            assert(it.size == 25)
            for (current in it) {
                assert(tbCategoryRecommendReviewRepository.findAll()
                               .find { it.reviewSeq == current.reviewSeq }!!.generationNo == 2L)
            }
        }
    }

    @Test
    fun `v4_0 - getRecommendTopicFeedList - CATEGORY`() {
        val user = setMemberAndUserData(100)

        setCategoryData(20, 10, "카테고리1")
        setCategoryData(30, 15, "카테고리2")
        setCategoryData(40, 20, "카테고리3")
        setCategoryData(50, 25, "카테고리4")

        for (i: Int in 1..50) {
            givenProd(i.toBigInteger(), 10).also { prod ->
                setOrderInfo(user.mId, prod.prodNo, i.toBigInteger()).also { order ->
                    tbReviewRepository.save(
                            getTbReview.apply {
                                this.prodNo = prod.prodNo
                                this.orderOptNo = order.orderOptNo
                                this.reviewMId = user.mId
                                this.orderNo = order.orderNo
                                this.content = "$i test"
                            }
                    )
                }
            }
        }

        for (i: Int in 51..100) {
            givenProd(i.toBigInteger(), 15).also { prod ->
                setOrderInfo(user.mId, prod.prodNo, i.toBigInteger()).also { order ->
                    tbReviewRepository.save(
                            getTbReview.apply {
                                this.prodNo = prod.prodNo
                                this.orderOptNo = order.orderOptNo
                                this.reviewMId = user.mId
                                this.orderNo = order.orderNo
                                this.content = "$i test"
                            }
                    )
                }
            }
        }

        for (i: Int in 101..150) {
            givenProd(i.toBigInteger(), 20).also { prod ->
                setOrderInfo(user.mId, prod.prodNo, i.toBigInteger()).also { order ->
                    tbReviewRepository.save(
                            getTbReview.apply {
                                this.prodNo = prod.prodNo
                                this.orderOptNo = order.orderOptNo
                                this.reviewMId = user.mId
                                this.orderNo = order.orderNo
                                this.content = "$i test"
                            }
                    )
                }
            }
        }

        for (i: Int in 1..100 step 1) {
            tbCategoryRecommendReviewRepository.save(
                    TbCategoryRecommendReview(
                            1,
                            20,
                            tbReviewRepository.findAll().find { it.content == "$i test" }!!.reviewSeq!!,
                            Date()
                    )
            )
        }

        for (i: Int in 1..40 step 2) {
            tbCategoryRecommendReviewRepository.save(
                    TbCategoryRecommendReview(
                            2,
                            20,
                            tbReviewRepository.findAll().find { it.content == "$i test" }!!.reviewSeq!!,
                            Date()
                    )
            )
        }

        for (i: Int in 51..70 step 2) {
            tbCategoryRecommendReviewRepository.save(
                    TbCategoryRecommendReview(
                            2,
                            30,
                            tbReviewRepository.findAll().find { it.content == "$i test" }!!.reviewSeq!!,
                            Date()
                    )
            )
        }

        for (i: Int in 101..110 step 2) {
            tbCategoryRecommendReviewRepository.save(
                    TbCategoryRecommendReview(
                            2,
                            40,
                            tbReviewRepository.findAll().find { it.content == "$i test" }!!.reviewSeq!!,
                            Date()
                    )
            )
        }

        topicServiceV4.getRecommendTopicFeedList(FilterChipType.CATEGORY, 0L, user.mId, false, 2).also {
            assert(it.isEmpty())
        }

        topicServiceV4.getRecommendTopicFeedList(FilterChipType.CATEGORY, 20L, user.mId, false, 2).also {
            assert(it.size == 20)
        }

        topicServiceV4.getRecommendTopicFeedList(FilterChipType.CATEGORY, 30L, user.mId, false, 2).also {
            assert(it.size == 10)
        }

        topicServiceV4.getRecommendTopicFeedList(FilterChipType.CATEGORY, 40L, user.mId, false, 2).also {
            assert(it.size == 5)
        }

        topicServiceV4.getRecommendTopicFeedList(FilterChipType.CATEGORY, 50L, user.mId, false, 2).also {
            assert(it.isEmpty())
        }
    }

    @Test
    fun `getTopicFeedListByLastSeq - 추가리턴`() {
        val user = setMemberAndUserData(100)

        setCategoryData(20, 10, "카테고리1")
        setCategoryData(30, 15, "카테고리2")
        val topic = setTopicData("토픽1")

        for (i: Int in 1..50) {
            givenProd(i.toBigInteger(), 10).also { prod ->
                setOrderInfo(user.mId, prod.prodNo, i.toBigInteger()).also { order ->
                    tbReviewRepository.save(
                            getTbReview.apply {
                                this.prodNo = prod.prodNo
                                this.orderOptNo = order.orderOptNo
                                this.reviewMId = user.mId
                                this.orderNo = order.orderNo
                                this.content = "$i test"
                            }
                    )
                }
            }
        }

        for (i: Int in 51..100) {
            givenProd(i.toBigInteger(), 15).also { prod ->
                setOrderInfo(user.mId, prod.prodNo, i.toBigInteger()).also { order ->
                    tbReviewRepository.save(
                            getTbReview.apply {
                                this.prodNo = prod.prodNo
                                this.orderOptNo = order.orderOptNo
                                this.reviewMId = user.mId
                                this.orderNo = order.orderNo
                                this.content = "$i test"
                            }
                    )
                }
            }
        }

        for (i: Int in 1..50 step 2) {
            tbCategoryRecommendReviewRepository.save(
                    TbCategoryRecommendReview(
                            1,
                            20,
                            tbReviewRepository.findAll().find { it.content == "$i test" }!!.reviewSeq!!,
                            Date()
                    )
            )
        }

        for (i: Int in 51..75 step 2) {
            tbCategoryRecommendReviewRepository.save(
                    TbCategoryRecommendReview(
                            2,
                            20,
                            tbReviewRepository.findAll().find { it.content == "$i test" }!!.reviewSeq!!,
                            Date()
                    )
            )
        }

        for (i: Int in 77..100 step 2) {
            tbCategoryRecommendReviewRepository.save(
                    TbCategoryRecommendReview(
                            2,
                            30,
                            tbReviewRepository.findAll().find { it.content == "$i test" }!!.reviewSeq!!,
                            Date()
                    )
            )
        }

        for (i: Int in 77..100 step 2) {
            tbTopicReviewRepository.save(
                    getTbTopicReview.apply {
                        this.topicSeq = topic.topicSeq!!
                        this.reviewSeq = tbReviewRepository.findAll().find { it.content == "$i test" }!!.reviewSeq!!
                    }
            )
        }

        topicServiceV4.getTopicFeedListByLastSeq(user.mId, 0, 0, 20, FilterChipType.ALL, false).also {
            assert(it.topicFeeds.size == 45)

            for (i: Int in 0..24) {
                assert(tbCategoryRecommendReviewRepository.findAll()
                               .find { recommendReview -> recommendReview.reviewSeq == it.topicFeeds[i].reviewSeq }!!.generationNo == 2L)
            }
        }

        topicServiceV4.getTopicFeedListByLastSeq(user.mId, 20, 0, 20, FilterChipType.CATEGORY, false).also {
            assert(it.topicFeeds.size == 33)

            for (i: Int in 0..12) {
                assert(tbCategoryRecommendReviewRepository.findAll()
                               .find { recommendReview -> recommendReview.reviewSeq == it.topicFeeds[i].reviewSeq }!!.generationNo == 2L)
            }
        }

        topicServiceV4.getTopicFeedListByLastSeq(user.mId, 30, 0, 20, FilterChipType.CATEGORY, false).also {
            assert(it.topicFeeds.size == 32)

            for (i: Int in 0..11) {
                assert(tbCategoryRecommendReviewRepository.findAll()
                               .find { recommendReview -> recommendReview.reviewSeq == it.topicFeeds[i].reviewSeq }!!.generationNo == 2L)
            }
        }

        topicServiceV4.getTopicFeedListByLastSeq(user.mId,
                                                 topic.topicSeq!!.toLong(),
                                                 0,
                                                 20,
                                                 FilterChipType.TOPIC,
                                                 false).also {
            assert(it.topicFeeds.size == 12)
        }
    }

    @Test
    fun `getTopicFeedListByLastSeq - 중복제거`() {
        val user = setMemberAndUserData(100)

        setCategoryData(20, 10, "카테고리1")

        for (i: Int in 1..25) {
            givenProd(i.toBigInteger(), 10).also { prod ->
                setOrderInfo(user.mId, prod.prodNo, i.toBigInteger()).also { order ->
                    tbReviewRepository.save(
                            getTbReview.apply {
                                this.prodNo = prod.prodNo
                                this.orderOptNo = order.orderOptNo
                                this.reviewMId = user.mId
                                this.orderNo = order.orderNo
                                this.content = "$i test"
                            }
                    )
                }
            }
        }

        for (i: Int in 1..25 step 2) {
            tbCategoryRecommendReviewRepository.save(
                    TbCategoryRecommendReview(
                            2,
                            20,
                            tbReviewRepository.findAll().find { it.content == "$i test" }!!.reviewSeq!!,
                            Date()
                    )
            )
        }

        topicServiceV4.getTopicFeedListByLastSeq(user.mId, 0, 0, 20, FilterChipType.ALL, false).also {
            assert(it.topicFeeds.size == 25)

            for (i: Int in 0..12) {
                assert(tbCategoryRecommendReviewRepository.findAll()
                               .find { recommendReview -> recommendReview.reviewSeq == it.topicFeeds[i].reviewSeq }!!.generationNo == 2L)
            }
        }

        topicServiceV4.getTopicFeedListByLastSeq(user.mId, 20, 0, 20, FilterChipType.CATEGORY, false).also {
            assert(it.topicFeeds.size == 25)

            for (i: Int in 0..12) {
                assert(tbCategoryRecommendReviewRepository.findAll()
                               .find { recommendReview -> recommendReview.reviewSeq == it.topicFeeds[i].reviewSeq }!!.generationNo == 2L)
            }
        }

        topicServiceV4.getTopicFeedListByLastSeq(user.mId, 30, 0, 20, FilterChipType.CATEGORY, false).also {
            assert(it.topicFeeds.isEmpty())
        }
    }
}