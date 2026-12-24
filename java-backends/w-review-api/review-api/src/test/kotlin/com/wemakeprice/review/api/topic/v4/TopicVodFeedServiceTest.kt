package com.wemakeprice.review.api.topic.v4

import com.wemakeprice.review.DefaultObjectCreator.getTbCategory
import com.wemakeprice.review.DefaultObjectCreator.getTbRecommendReview
import com.wemakeprice.review.DefaultObjectCreator.getTbReview
import com.wemakeprice.review.DefaultObjectCreator.getTbReviewReport
import com.wemakeprice.review.DefaultObjectCreator.getTbTopic
import com.wemakeprice.review.DefaultObjectCreator.getTbTopicReview
import com.wemakeprice.review.DefaultObjectCreator.getTbUser
import com.wemakeprice.review.DefaultObjectCreator.getTbUserBan
import com.wemakeprice.review.DefaultObjectCreator.getTbViewBasicMemberInfo
import com.wemakeprice.review.DefaultObjectCreator.getTbViewBasicProdInfo
import com.wemakeprice.review.DefaultObjectCreator.getTbViewCategoryDivide
import com.wemakeprice.review.DefaultObjectCreator.getTbViewCategoryGroupLarge
import com.wemakeprice.review.DefaultObjectCreator.getTbViewMngRestrictionInfo
import com.wemakeprice.review.api.topic.v4.dto.FilterChipType
import com.wemakeprice.review.core.exception.v3.ReviewNotFoundCategoryException
import com.wemakeprice.review.core.exception.v4.TopicInfoNotExistException
import com.wemakeprice.review.dao.wmp_review.entity.TbUser
import com.wemakeprice.review.dao.wmp_review.repository.*
import com.wemakeprice.review.lib.TestV4
import com.wemakeprice.review.lib.toDate
import org.junit.Before
import org.junit.Test
import org.junit.experimental.categories.Category
import org.junit.runner.RunWith
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.test.context.junit4.SpringRunner
import java.math.BigInteger
import java.time.LocalDateTime
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlin.test.fail

@Category(TestV4::class)
@RunWith(SpringRunner::class)
@SpringBootTest
class TopicVodFeedServiceTest {
    @Autowired
    lateinit var tbReviewRepository: TbReviewRepository

    @Autowired
    lateinit var tbUserRepository: TbUserRepository

    @Autowired
    lateinit var tbViewBasicMemberInfoRepository: TbViewBasicMemberInfoRepository

    @Autowired
    lateinit var tbViewBasicProdInfoRepository: TbViewBasicProdInfoRepository

    @Autowired
    lateinit var tbViewMngRestrictionInfoRepository: TbViewMngRestrictionInfoRepository

    @Autowired
    lateinit var tbTopicRepository: TbTopicRepository

    @Autowired
    lateinit var tbTopicReviewRepository: TbTopicReviewRepository

    @Autowired
    lateinit var tbRecommendReviewRepository: TbRecommendReviewRepository

    @Autowired
    lateinit var tbViewCategoryDivideRepository: TbViewCategoryDivideRepository

    @Autowired
    lateinit var tbViewCategoryGroupLargeRepository: TbViewCategoryGroupLargeRepository

    @Autowired
    lateinit var tbCategoryRepository: TbCategoryRepository

    @Autowired
    lateinit var tbUserBanRepository: TbUserBanRepository

    @Autowired
    lateinit var tbReviewReportRepository: TbReviewReportRepository

    @Autowired
    lateinit var topicVodFeedService: TopicVodFeedService


    @Before
    fun setUp() {
        cleanUp()
    }

    fun cleanUp() {
        tbReviewRepository.deleteAllInBatch()
        tbUserRepository.deleteAllInBatch()
        tbViewBasicMemberInfoRepository.deleteAllInBatch()
        tbViewBasicProdInfoRepository.deleteAllInBatch()
        tbViewMngRestrictionInfoRepository.deleteAllInBatch()
        tbTopicRepository.deleteAllInBatch()
        tbTopicReviewRepository.deleteAllInBatch()
        tbRecommendReviewRepository.deleteAllInBatch()
        tbViewCategoryDivideRepository.deleteAllInBatch()
        tbViewCategoryGroupLargeRepository.deleteAllInBatch()
        tbCategoryRepository.deleteAllInBatch()
        tbUserBanRepository.deleteAllInBatch()
        tbReviewReportRepository.deleteAllInBatch()
    }

    private fun setBasicUsers(): MutableList<TbUser> {
        val tbMembers = listOf(
                getTbViewBasicMemberInfo.apply {
                    mId = 1
                },
                getTbViewBasicMemberInfo.apply {
                    mId = 2
                },
                getTbViewBasicMemberInfo.apply {
                    mId = 3
                },
                getTbViewBasicMemberInfo.apply {
                    mId = 4
                }
        ).also {
            tbViewBasicMemberInfoRepository.saveAll(it)
        }

        val tbUsers = tbMembers.map {
            getTbUser.apply {
                mId = it.mId
            }
        }.let {
            tbUserRepository.saveAll(it)
        }
        return tbUsers
    }

    @Test
    fun `동영상 토픽 리스트 - ALL - 추천 토픽이 일반 토픽과 겹칠경우 추천 토픽으로 우선 노출`() {
        // 상품 - 일반상품
        val normalProd = getTbViewBasicProdInfo.apply {
            prodNo = 1.toBigInteger()
            adultLimitYn = "n"
        }.also {
            tbViewBasicProdInfoRepository.save(it)
        }

        val tbUsers = setBasicUsers()

        // 리뷰 작성
        val tbReviews = listOf(
                getTbReview.apply { // 구매 - 일반
                    orderOptNo = BigInteger.valueOf(1)
                    prodNo = normalProd.prodNo
                    reviewMId = tbUsers[0].mId
                    attachVodCount = 10
                },
                getTbReview.apply { // 비구매
                    orderOptNo = null
                    prodNo = BigInteger.valueOf(0)
                    reviewMId = tbUsers[0].mId
                    attachVodCount = 10
                },
                getTbReview.apply { // 구매 - 일반
                    orderOptNo = BigInteger.valueOf(2)
                    prodNo = normalProd.prodNo
                    reviewMId = tbUsers[1].mId
                    attachVodCount = 10
                },
                getTbReview.apply { // 구매 - 일반
                    orderOptNo = BigInteger.valueOf(3)
                    prodNo = normalProd.prodNo
                    reviewMId = tbUsers[2].mId
                    attachVodCount = 10
                }
        ).let {
            tbReviewRepository.saveAll(it)
        }

        // 추천 리뷰 선정
        val tbRecommendReviews = listOf(
                getTbRecommendReview.apply {
                    priority = 1
                    reviewSeq = tbReviews[0].reviewSeq!!
                },
                getTbRecommendReview.apply {
                    priority = 2
                    reviewSeq = tbReviews[2].reviewSeq!!
                },
                getTbRecommendReview.apply {
                    priority = 2
                    reviewSeq = tbReviews[3].reviewSeq!!
                }
        ).let {
            tbRecommendReviewRepository.saveAll(it)
        }

        topicVodFeedService.getChannelVodFeedList(true, 0, FilterChipType.ALL, 0.toBigInteger()).also {
            assertEquals(4, it.topicFeedsCount)

            val topics = it.topicFeeds
            assertEquals(tbRecommendReviews[0].reviewSeq, topics[0].reviewSeq)
            assertTrue(listOf(tbRecommendReviews[1].reviewSeq, tbRecommendReviews[2].reviewSeq).contains(topics[1].reviewSeq))

            if (topics[1].reviewSeq == tbReviews[2].reviewSeq) {
                assertEquals(tbReviews[3].reviewSeq, topics[2].reviewSeq)
            }
            if (topics[1].reviewSeq == tbReviews[3].reviewSeq) {
                assertEquals(tbReviews[2].reviewSeq, topics[2].reviewSeq)
            }

            assertEquals(tbReviews[1].reviewSeq, topics[3].reviewSeq)
        }
    }

    @Test
    fun `동영상 토픽 리스트 - ALL - 19금 상품, 19금 카테고리 상품 제외`() {
        // 상품 - 일반상품
        val normalProd = getTbViewBasicProdInfo.apply {
            prodNo = 1.toBigInteger()
            adultLimitYn = "n"
        }.also {
            tbViewBasicProdInfoRepository.save(it)
        }
        // 상품 - 19금 제한 상품
        val adultProd = getTbViewBasicProdInfo.apply {
            prodNo = 2.toBigInteger()
            adultLimitYn = "y"
        }.also {
            tbViewBasicProdInfoRepository.save(it)
        }

        // 상품 - 19금 카테고리
        val adultCateProd = getTbViewBasicProdInfo.apply {
            prodNo = 3.toBigInteger()
            adultLimitYn = "n"
            dcateCd = 9999
        }.also {
            tbViewBasicProdInfoRepository.save(it)

            getTbViewMngRestrictionInfo.apply {
                restrictionKind = "DCATE_CD"
                cateCd = it.dcateCd
                restrictionDivision = "ADULT"
            }.also { restrict ->
                tbViewMngRestrictionInfoRepository.save(restrict)
            }
        }

        val tbUsers = setBasicUsers()

        // 리뷰 작성
        val tbReviews = listOf(
                getTbReview.apply { // 구매 - 일반
                    orderOptNo = BigInteger.valueOf(1)
                    prodNo = normalProd.prodNo
                    reviewMId = tbUsers[0].mId
                    attachVodCount = 10
                },
                getTbReview.apply { // 구매 - 19금 상품
                    orderOptNo = BigInteger.valueOf(2)
                    prodNo = adultProd.prodNo
                    reviewMId = tbUsers[0].mId
                    attachVodCount = 10
                },
                getTbReview.apply { // 구매 - 19금 카테고리
                    orderOptNo = BigInteger.valueOf(3)
                    prodNo = adultCateProd.prodNo
                    reviewMId = tbUsers[0].mId
                    attachVodCount = 10
                },
                getTbReview.apply { // 비구매
                    orderOptNo = null
                    prodNo = BigInteger.valueOf(0)
                    reviewMId = tbUsers[0].mId
                    attachVodCount = 10
                },
                getTbReview.apply { // 구매 - 일반
                    orderOptNo = BigInteger.valueOf(4)
                    prodNo = normalProd.prodNo
                    reviewMId = tbUsers[1].mId
                    attachVodCount = 10
                },
                getTbReview.apply { // 구매 - 일반
                    orderOptNo = BigInteger.valueOf(5)
                    prodNo = normalProd.prodNo
                    reviewMId = tbUsers[2].mId
                    attachVodCount = 10
                }
        ).let {
            tbReviewRepository.saveAll(it)
        }

        // 추천 리뷰 선정
        val tbRecommendReviews = listOf(
                getTbRecommendReview.apply {
                    priority = 1
                    reviewSeq = tbReviews[0].reviewSeq!!
                },
                getTbRecommendReview.apply {
                    priority = 2
                    reviewSeq = tbReviews[4].reviewSeq!!
                },
                getTbRecommendReview.apply {
                    priority = 2
                    reviewSeq = tbReviews[5].reviewSeq!!
                }
        ).let {
            tbRecommendReviewRepository.saveAll(it)
        }

        topicVodFeedService.getChannelVodFeedList(true, 0, FilterChipType.ALL, 0.toBigInteger()).also {
            assertEquals(4, it.topicFeedsCount)

            val topics = it.topicFeeds
            assertEquals(tbRecommendReviews[0].reviewSeq, topics[0].reviewSeq)
            assertTrue(listOf(tbRecommendReviews[1].reviewSeq, tbRecommendReviews[2].reviewSeq).contains(topics[1].reviewSeq))
            if (topics[1].reviewSeq == tbReviews[4].reviewSeq) {
                assertEquals(tbReviews[5].reviewSeq, topics[2].reviewSeq)
            }
            if (topics[1].reviewSeq == tbReviews[5].reviewSeq) {
                assertEquals(tbReviews[4].reviewSeq, topics[2].reviewSeq)
            }
            assertEquals(tbReviews[3].reviewSeq, topics[3].reviewSeq)
        }
    }

    @Test
    fun `동영상 토픽 리스트 - TOPIC - 동영상 토픽이 부족할 경우 이미지 토픽으로 채우기`() {
        // 상품 - 일반상품
        val normalProd = getTbViewBasicProdInfo.apply {
            prodNo = 1.toBigInteger()
            adultLimitYn = "n"
        }.also {
            tbViewBasicProdInfoRepository.save(it)
        }

        val tbUsers = setBasicUsers()

        // 토픽
        val tbTopic = tbTopicRepository.save(getTbTopic)

        // 리뷰 작성
        val tbReviews = listOf(
                getTbReview.apply { // 구매 - 일반
                    orderOptNo = BigInteger.valueOf(1)
                    prodNo = normalProd.prodNo
                    reviewMId = tbUsers[0].mId
                    attachVodCount = 10
                },
                getTbReview.apply { // 비구매
                    orderOptNo = null
                    prodNo = BigInteger.valueOf(0)
                    reviewMId = tbUsers[0].mId
                    attachVodCount = 10
                },
                getTbReview.apply { // 구매 - 일반
                    orderOptNo = BigInteger.valueOf(2)
                    prodNo = normalProd.prodNo
                    reviewMId = tbUsers[1].mId
                    attachVodCount = 10
                },
                getTbReview.apply { // 구매 - 일반
                    orderOptNo = BigInteger.valueOf(3)
                    prodNo = normalProd.prodNo
                    reviewMId = tbUsers[2].mId
                    attachVodCount = 10
                },
                getTbReview.apply { // 구매 - 일반 - 이미지
                    orderOptNo = BigInteger.valueOf(4)
                    prodNo = normalProd.prodNo
                    reviewMId = tbUsers[2].mId
                    attachCount = 10
                }
        ).let {
            tbReviewRepository.saveAll(it)
        }

        tbReviews.map {
            getTbTopicReview.apply {
                topicSeq = tbTopic.topicSeq!!
                reviewSeq = it.reviewSeq!!
            }
        }.also {
            tbTopicReviewRepository.saveAll(it)
        }

        // 추천 리뷰 선정
        val tbRecommendReviews = listOf(
                getTbRecommendReview.apply {
                    priority = 1
                    reviewSeq = tbReviews[0].reviewSeq!!
                },
                getTbRecommendReview.apply {
                    priority = 2
                    reviewSeq = tbReviews[2].reviewSeq!!
                },
                getTbRecommendReview.apply {
                    priority = 2
                    reviewSeq = tbReviews[3].reviewSeq!!
                }
        ).let {
            tbRecommendReviewRepository.saveAll(it)
        }

        tbRecommendReviews.map {
            getTbTopicReview.apply {
                topicSeq = tbTopic.topicSeq!!
                reviewSeq = it.reviewSeq
            }
        }.also {
            tbTopicReviewRepository.saveAll(it)
        }

        try {
            topicVodFeedService.getChannelVodFeedList(true, 0, FilterChipType.TOPIC, 0.toBigInteger())
        } catch (e: Exception) {
            assertEquals(TopicInfoNotExistException::class, e::class)
        }

        topicVodFeedService.getChannelVodFeedList(true, 0, FilterChipType.TOPIC, tbTopic.topicSeq!!).also {
            assertEquals(5, it.topicFeeds.size)

            val feeds = it.topicFeeds
            assertEquals(tbRecommendReviews[0].reviewSeq, feeds[0].reviewSeq)
            assertTrue(listOf(tbRecommendReviews[1].reviewSeq,
                              tbRecommendReviews[2].reviewSeq).contains(feeds[1].reviewSeq))

            if (feeds[1].reviewSeq == tbReviews[2].reviewSeq) {
                assertEquals(tbReviews[3].reviewSeq, feeds[2].reviewSeq)
            }
            if (feeds[1].reviewSeq == tbReviews[3].reviewSeq) {
                assertEquals(tbReviews[2].reviewSeq, feeds[2].reviewSeq)
            }

            assertEquals(tbReviews[1].reviewSeq, feeds[3].reviewSeq)
            assertEquals(tbReviews[4].reviewSeq, feeds[4].reviewSeq)
        }
    }

    @Test
    fun `동영상 토픽 리스트 - WMP_REVIEW - 동영상 토픽이 부족할 경우 이미지 토픽으로 채우기`() {
        // 상품 - 일반상품
        val normalProd = getTbViewBasicProdInfo.apply {
            prodNo = 1.toBigInteger()
            adultLimitYn = "n"
        }.also {
            tbViewBasicProdInfoRepository.save(it)
        }

        val tbUsers = setBasicUsers()

        // 리뷰 작성
        val tbReviews = listOf(
                getTbReview.apply { // 구매 - 일반
                    orderOptNo = BigInteger.valueOf(1)
                    prodNo = normalProd.prodNo
                    reviewMId = tbUsers[0].mId
                    attachVodCount = 10
                },
                getTbReview.apply { // 비구매
                    orderOptNo = null
                    prodNo = BigInteger.valueOf(0)
                    reviewMId = tbUsers[0].mId
                    attachVodCount = 10
                },
                getTbReview.apply { // 구매 - 일반
                    orderOptNo = BigInteger.valueOf(2)
                    prodNo = normalProd.prodNo
                    reviewMId = tbUsers[1].mId
                    attachVodCount = 10
                },
                getTbReview.apply { // 구매 - 일반
                    orderOptNo = BigInteger.valueOf(3)
                    prodNo = normalProd.prodNo
                    reviewMId = tbUsers[2].mId
                    attachVodCount = 10
                },
                getTbReview.apply { // 구매 - 일반 - 이미지
                    orderOptNo = BigInteger.valueOf(4)
                    prodNo = normalProd.prodNo
                    reviewMId = tbUsers[2].mId
                    attachCount = 10
                }
        ).let {
            tbReviewRepository.saveAll(it)
        }

        // 추천 리뷰 선정
        val tbRecommendReviews = listOf(
                getTbRecommendReview.apply {
                    priority = 1
                    reviewSeq = tbReviews[0].reviewSeq!!
                },
                getTbRecommendReview.apply {
                    priority = 2
                    reviewSeq = tbReviews[2].reviewSeq!!
                },
                getTbRecommendReview.apply {
                    priority = 2
                    reviewSeq = tbReviews[3].reviewSeq!!
                }
        ).let {
            tbRecommendReviewRepository.saveAll(it)
        }

        topicVodFeedService.getChannelVodFeedList(true, 0, FilterChipType.WMP_REVIEW, 0.toBigInteger()).also {
            assertEquals(4, it.topicFeeds.size)

            val topics = it.topicFeeds
            assertEquals(tbRecommendReviews[0].reviewSeq, topics[0].reviewSeq)
            assertTrue(listOf(tbRecommendReviews[1].reviewSeq,
                              tbRecommendReviews[2].reviewSeq).contains(topics[1].reviewSeq))

            if (topics[1].reviewSeq == tbReviews[2].reviewSeq) {
                assertEquals(tbReviews[3].reviewSeq, topics[2].reviewSeq)
            }
            if (topics[1].reviewSeq == tbReviews[3].reviewSeq) {
                assertEquals(tbReviews[2].reviewSeq, topics[2].reviewSeq)
            }

            assertEquals(tbReviews[4].reviewSeq, topics[3].reviewSeq)
        }
    }

    @Test
    fun `동영상 토픽 리스트 - CATEGORY - 동영상 토픽이 부족할 경우 이미지 토픽으로 채우기`() {
        // 상품 - 일반상품
        val dcate = tbViewCategoryDivideRepository.save(getTbViewCategoryDivide)
        val category = tbViewCategoryGroupLargeRepository.save(getTbViewCategoryGroupLarge.apply {
            lcateCd = dcate.lcateCd
        }).let {
            tbCategoryRepository.save(getTbCategory.apply {
                gcateCd = it.gcateCd
            })
        }

        val normalProd = getTbViewBasicProdInfo.apply {
            prodNo = 1.toBigInteger()
            dcateCd = dcate.dcateCd
            adultLimitYn = "n"
        }.also {
            tbViewBasicProdInfoRepository.save(it)
        }

        val tbUsers = setBasicUsers()

        // 리뷰 작성
        val tbReviews = listOf(
                getTbReview.apply { // 구매 - 일반
                    orderOptNo = BigInteger.valueOf(1)
                    prodNo = normalProd.prodNo
                    reviewMId = tbUsers[0].mId
                    attachVodCount = 10
                },
                getTbReview.apply { // 비구매
                    orderOptNo = null
                    prodNo = BigInteger.valueOf(0)
                    reviewMId = tbUsers[0].mId
                    attachVodCount = 10
                },
                getTbReview.apply { // 구매 - 일반
                    orderOptNo = BigInteger.valueOf(2)
                    prodNo = normalProd.prodNo
                    reviewMId = tbUsers[1].mId
                    attachVodCount = 10
                },
                getTbReview.apply { // 구매 - 일반
                    orderOptNo = BigInteger.valueOf(3)
                    prodNo = normalProd.prodNo
                    reviewMId = tbUsers[2].mId
                    attachVodCount = 10
                },
                getTbReview.apply { // 구매 - 일반 - 이미지
                    orderOptNo = BigInteger.valueOf(4)
                    prodNo = normalProd.prodNo
                    reviewMId = tbUsers[2].mId
                    attachCount = 10
                }
        ).let {
            tbReviewRepository.saveAll(it)
        }

        // 토픽 리뷰
        val tbTopicReview = getTbTopicReview.apply {
            topicSeq = 1.toBigInteger()
            reviewSeq = tbReviews[1].reviewSeq!!
        }.also {
            tbTopicReviewRepository.save(it)
        }

        // 추천 리뷰 선정
        val tbRecommendReviews = listOf(
                getTbRecommendReview.apply {
                    priority = 1
                    reviewSeq = tbReviews[0].reviewSeq!!
                },
                getTbRecommendReview.apply {
                    priority = 2
                    reviewSeq = tbReviews[2].reviewSeq!!
                },
                getTbRecommendReview.apply {
                    priority = 2
                    reviewSeq = tbReviews[3].reviewSeq!!
                }
        ).let {
            tbRecommendReviewRepository.saveAll(it)
        }

        try {
            topicVodFeedService.getChannelVodFeedList(true, 0, FilterChipType.CATEGORY, 0.toBigInteger())
            fail("Exception 이 발생해야 한다.")
        } catch (e: Exception) {
            assertEquals(ReviewNotFoundCategoryException::class, e::class)
        }

        topicVodFeedService.getChannelVodFeedList(true, 0, FilterChipType.CATEGORY, category.gcateCd.toBigInteger())
                .also {
                    assertEquals(4, it.topicFeeds.size)

                    val topics = it.topicFeeds
                    assertEquals(tbRecommendReviews[0].reviewSeq, topics[0].reviewSeq)
                    assertTrue(listOf(tbRecommendReviews[1].reviewSeq,
                                      tbRecommendReviews[2].reviewSeq).contains(topics[1].reviewSeq))

                    if (topics[1].reviewSeq == tbReviews[2].reviewSeq) {
                        assertEquals(tbReviews[3].reviewSeq, topics[2].reviewSeq)
                    }
                    if (topics[1].reviewSeq == tbReviews[3].reviewSeq) {
                        assertEquals(tbReviews[2].reviewSeq, topics[2].reviewSeq)
                    }

                    assertEquals(tbReviews[4].reviewSeq, topics[3].reviewSeq)
                }
    }

    @Test
    fun `동영상 토픽 리스트 - ALL - 나의 최근 24시간 이내 1건`() {
        // 상품 - 일반상품
        val normalProd = getTbViewBasicProdInfo.apply {
            prodNo = 1.toBigInteger()
            adultLimitYn = "n"
        }.also {
            tbViewBasicProdInfoRepository.save(it)
        }

        val tbUsers = setBasicUsers()

        // 리뷰 작성
        val tbReviews = listOf(
                getTbReview.apply { // 구매 - 일반
                    orderOptNo = BigInteger.valueOf(1)
                    prodNo = normalProd.prodNo
                    reviewMId = tbUsers[0].mId
                    attachVodCount = 10
                    regDate = LocalDateTime.now().minusDays(1).plusMinutes(10).toDate()
                },
                getTbReview.apply { // 비구매 - 나의 최근 24시간 이내 1건
                    orderOptNo = null
                    prodNo = BigInteger.valueOf(0)
                    reviewMId = tbUsers[1].mId
                    attachVodCount = 10
                    regDate = LocalDateTime.now().minusDays(1).plusMinutes(10).toDate()
                },
                getTbReview.apply { // 비구매 - 나의 최근 24시간 이후 1건
                    orderOptNo = null
                    prodNo = BigInteger.valueOf(0)
                    reviewMId = tbUsers[1].mId
                    attachVodCount = 10
                    regDate = LocalDateTime.now().minusDays(1).minusMinutes(10).toDate()
                }
        ).let {
            tbReviewRepository.saveAll(it)
        }

        // 추천 리뷰 선정
        val tbRecommendReviews = listOf(
                getTbRecommendReview.apply {
                    priority = 1
                    reviewSeq = tbReviews[0].reviewSeq!!
                }
        ).let {
            tbRecommendReviewRepository.saveAll(it)
        }

        // 로그인 안한 사용자 이므로 내 최근글 노출 불가
        topicVodFeedService.getChannelVodFeedList(true, 0, FilterChipType.ALL, 0.toBigInteger()).also {
            assertEquals(3, it.topicFeedsCount)

            val topics = it.topicFeeds
            assertEquals(tbRecommendReviews[0].reviewSeq, topics[0].reviewSeq)
            assertEquals(tbReviews[2].reviewSeq, topics[1].reviewSeq)
            assertEquals(tbReviews[1].reviewSeq, topics[2].reviewSeq)
        }
        // 추천과 겹칠경우 추천으로만 노출
        topicVodFeedService.getChannelVodFeedList(true, tbUsers[0].mId, FilterChipType.ALL, 0.toBigInteger()).also {
            assertEquals(3, it.topicFeedsCount)

            val topics = it.topicFeeds
            assertEquals(tbRecommendReviews[0].reviewSeq, topics[0].reviewSeq)
            assertEquals(tbReviews[2].reviewSeq, topics[1].reviewSeq)
            assertEquals(tbReviews[1].reviewSeq, topics[2].reviewSeq)
        }
        // 일반 피드와 겹칠 경우 같이 노출
        topicVodFeedService.getChannelVodFeedList(true, tbUsers[1].mId, FilterChipType.ALL, 0.toBigInteger()).also {
            assertEquals(4, it.topicFeedsCount)

            val topics = it.topicFeeds
            assertEquals(tbReviews[1].reviewSeq, topics[0].reviewSeq)
            assertEquals(tbRecommendReviews[0].reviewSeq, topics[1].reviewSeq)
            assertEquals(tbReviews[2].reviewSeq, topics[2].reviewSeq)
            assertEquals(tbReviews[1].reviewSeq, topics[3].reviewSeq)
        }
        // 최근 글이 없는 경우 미노출
        topicVodFeedService.getChannelVodFeedList(true, tbUsers[2].mId, FilterChipType.ALL, 0.toBigInteger()).also {
            assertEquals(3, it.topicFeedsCount)

            val topics = it.topicFeeds
            assertEquals(tbRecommendReviews[0].reviewSeq, topics[0].reviewSeq)
            assertEquals(tbReviews[2].reviewSeq, topics[1].reviewSeq)
            assertEquals(tbReviews[1].reviewSeq, topics[2].reviewSeq)
        }
    }

    @Test
    fun `동영상 토픽 리스트 - TOPIC - 나의 최근 24시간 이내 1건 노출`() {
        // 상품 - 일반상품
        val normalProd = getTbViewBasicProdInfo.apply {
            prodNo = 1.toBigInteger()
            adultLimitYn = "n"
        }.also {
            tbViewBasicProdInfoRepository.save(it)
        }

        val tbUsers = setBasicUsers()

        // 토픽
        val tbTopic = tbTopicRepository.save(getTbTopic)

        // 리뷰 작성
        val tbReviews = listOf(
                getTbReview.apply { // 구매 - 일반
                    orderOptNo = BigInteger.valueOf(1)
                    prodNo = normalProd.prodNo
                    reviewMId = tbUsers[0].mId
                    attachVodCount = 10
                    regDate = LocalDateTime.now().minusDays(1).plusMinutes(10).toDate()
                },
                getTbReview.apply { // 비구매
                    orderOptNo = null
                    prodNo = BigInteger.valueOf(0)
                    reviewMId = tbUsers[1].mId
                    attachVodCount = 10
                    regDate = LocalDateTime.now().minusDays(1).plusMinutes(10).toDate()
                },
                getTbReview.apply { // 구매 - 일반
                    orderOptNo = BigInteger.valueOf(2)
                    prodNo = normalProd.prodNo
                    reviewMId = tbUsers[1].mId
                    attachVodCount = 10
                    regDate = LocalDateTime.now().minusDays(1).minusMinutes(10).toDate()
                }
        ).let {
            tbReviewRepository.saveAll(it)
        }

        tbReviews.map {
            getTbTopicReview.apply {
                topicSeq = tbTopic.topicSeq!!
                reviewSeq = it.reviewSeq!!
            }
        }.also {
            tbTopicReviewRepository.saveAll(it)
        }

        // 추천 리뷰 선정
        val tbRecommendReviews = listOf(
                getTbRecommendReview.apply {
                    priority = 1
                    reviewSeq = tbReviews[0].reviewSeq!!
                }
        ).let {
            tbRecommendReviewRepository.saveAll(it)
        }

        tbRecommendReviews.map {
            getTbTopicReview.apply {
                topicSeq = tbTopic.topicSeq!!
                reviewSeq = it.reviewSeq
            }
        }.also {
            tbTopicReviewRepository.saveAll(it)
        }

        // 추천과 겹칠 경우 추천만 노출
        topicVodFeedService.getChannelVodFeedList(true, tbUsers[0].mId, FilterChipType.TOPIC, tbTopic.topicSeq!!).also {
            assertEquals(3, it.topicFeeds.size)

            val feeds = it.topicFeeds
            assertEquals(tbRecommendReviews[0].reviewSeq, feeds[0].reviewSeq)
            assertEquals(tbReviews[2].reviewSeq, feeds[1].reviewSeq)
            assertEquals(tbReviews[1].reviewSeq, feeds[2].reviewSeq)
        }
        // 일반 피드와 겹칠경우 같이 노출
        topicVodFeedService.getChannelVodFeedList(true, tbUsers[1].mId, FilterChipType.TOPIC, tbTopic.topicSeq!!).also {
            assertEquals(4, it.topicFeeds.size)

            val feeds = it.topicFeeds
            assertEquals(tbReviews[1].reviewSeq, feeds[0].reviewSeq)
            assertEquals(tbRecommendReviews[0].reviewSeq, feeds[1].reviewSeq)
            assertEquals(tbReviews[2].reviewSeq, feeds[2].reviewSeq)
            assertEquals(tbReviews[1].reviewSeq, feeds[3].reviewSeq)
        }
        // 글이 없을 경우 미노출
        topicVodFeedService.getChannelVodFeedList(true, tbUsers[2].mId, FilterChipType.TOPIC, tbTopic.topicSeq!!).also {
            assertEquals(3, it.topicFeeds.size)

            val feeds = it.topicFeeds
            assertEquals(tbRecommendReviews[0].reviewSeq, feeds[0].reviewSeq)
            assertEquals(tbReviews[2].reviewSeq, feeds[1].reviewSeq)
            assertEquals(tbReviews[1].reviewSeq, feeds[2].reviewSeq)
        }
    }

    @Test
    fun `동영상 토픽 리스트 - WMP_REVIEW - 나의 최근 24시간 이내 1건 노출`() {
        // 상품 - 일반상품
        val normalProd = getTbViewBasicProdInfo.apply {
            prodNo = 1.toBigInteger()
            adultLimitYn = "n"
        }.also {
            tbViewBasicProdInfoRepository.save(it)
        }

        val tbUsers = setBasicUsers()

        // 리뷰 작성
        val tbReviews = listOf(
                getTbReview.apply { // 구매 - 일반
                    orderOptNo = BigInteger.valueOf(1)
                    prodNo = normalProd.prodNo
                    reviewMId = tbUsers[0].mId
                    attachVodCount = 10
                    regDate = LocalDateTime.now().minusDays(1).plusMinutes(10).toDate()
                },
                getTbReview.apply { // 비구매
                    orderOptNo = null
                    prodNo = BigInteger.valueOf(0)
                    reviewMId = tbUsers[1].mId
                    attachVodCount = 10
                    regDate = LocalDateTime.now().minusDays(1).plusMinutes(10).toDate()
                },
                getTbReview.apply { // 구매 - 일반
                    orderOptNo = BigInteger.valueOf(2)
                    prodNo = normalProd.prodNo
                    reviewMId = tbUsers[1].mId
                    attachVodCount = 10
                    regDate = LocalDateTime.now().minusDays(1).plusMinutes(10).toDate()
                },
                getTbReview.apply { // 구매 - 일반
                    orderOptNo = BigInteger.valueOf(3)
                    prodNo = normalProd.prodNo
                    reviewMId = tbUsers[1].mId
                    attachVodCount = 10
                    regDate = LocalDateTime.now().minusDays(1).minusMinutes(10).toDate()
                }
        ).let {
            tbReviewRepository.saveAll(it)
        }

        // 추천 리뷰 선정
        val tbRecommendReviews = listOf(
                getTbRecommendReview.apply {
                    priority = 1
                    reviewSeq = tbReviews[0].reviewSeq!!
                }
        ).let {
            tbRecommendReviewRepository.saveAll(it)
        }

        // 추천과 겹칠 경우 추천만 노출
        topicVodFeedService.getChannelVodFeedList(true, tbUsers[0].mId, FilterChipType.WMP_REVIEW, 0.toBigInteger())
                .also {
                    assertEquals(3, it.topicFeeds.size)

                    val feeds = it.topicFeeds
                    assertEquals(tbRecommendReviews[0].reviewSeq, feeds[0].reviewSeq)
                    assertEquals(tbReviews[3].reviewSeq, feeds[1].reviewSeq)
                    assertEquals(tbReviews[2].reviewSeq, feeds[2].reviewSeq)
                }
        // 일반 피드와 겹칠경우 같이 노출
        topicVodFeedService.getChannelVodFeedList(true, tbUsers[1].mId, FilterChipType.WMP_REVIEW, 0.toBigInteger())
                .also {
                    assertEquals(4, it.topicFeeds.size)

                    val feeds = it.topicFeeds
                    assertEquals(tbReviews[2].reviewSeq, feeds[0].reviewSeq)
                    assertEquals(tbRecommendReviews[0].reviewSeq, feeds[1].reviewSeq)
                    assertEquals(tbReviews[3].reviewSeq, feeds[2].reviewSeq)
                    assertEquals(tbReviews[2].reviewSeq, feeds[3].reviewSeq)
                }
        // 글이 없을 경우 미노출
        topicVodFeedService.getChannelVodFeedList(true, tbUsers[2].mId, FilterChipType.WMP_REVIEW, 0.toBigInteger())
                .also {
                    assertEquals(3, it.topicFeeds.size)

                    val feeds = it.topicFeeds
                    assertEquals(tbRecommendReviews[0].reviewSeq, feeds[0].reviewSeq)
                    assertEquals(tbReviews[3].reviewSeq, feeds[1].reviewSeq)
                    assertEquals(tbReviews[2].reviewSeq, feeds[2].reviewSeq)
                }
    }

    @Test
    fun `동영상 토픽 리스트 - CATEGORY - 나의 최근 24시간 이내 1건 노출`() {
        // 상품 - 일반상품
        val dcate = tbViewCategoryDivideRepository.save(getTbViewCategoryDivide)
        val category = tbViewCategoryGroupLargeRepository.save(getTbViewCategoryGroupLarge.apply {
            lcateCd = dcate.lcateCd
        }).let {
            tbCategoryRepository.save(getTbCategory.apply {
                gcateCd = it.gcateCd
            })
        }

        val normalProd = getTbViewBasicProdInfo.apply {
            prodNo = 1.toBigInteger()
            dcateCd = dcate.dcateCd
            adultLimitYn = "n"
        }.also {
            tbViewBasicProdInfoRepository.save(it)
        }

        val tbUsers = setBasicUsers()

        // 리뷰 작성
        val tbReviews = listOf(
                getTbReview.apply { // 구매 - 일반
                    orderOptNo = BigInteger.valueOf(1)
                    prodNo = normalProd.prodNo
                    reviewMId = tbUsers[0].mId
                    attachVodCount = 10
                    regDate = LocalDateTime.now().minusDays(1).plusMinutes(10).toDate()
                },
                getTbReview.apply { // 비구매
                    orderOptNo = null
                    prodNo = BigInteger.valueOf(0)
                    reviewMId = tbUsers[1].mId
                    attachVodCount = 10
                    regDate = LocalDateTime.now().minusDays(1).plusMinutes(10).toDate()
                },
                getTbReview.apply { // 구매 - 일반
                    orderOptNo = BigInteger.valueOf(2)
                    prodNo = normalProd.prodNo
                    reviewMId = tbUsers[1].mId
                    attachVodCount = 10
                    regDate = LocalDateTime.now().minusDays(1).plusMinutes(10).toDate()
                },
                getTbReview.apply { // 구매 - 일반
                    orderOptNo = BigInteger.valueOf(3)
                    prodNo = normalProd.prodNo
                    reviewMId = tbUsers[1].mId
                    attachVodCount = 10
                    regDate = LocalDateTime.now().minusDays(1).minusMinutes(10).toDate()
                }
        ).let {
            tbReviewRepository.saveAll(it)
        }

        // 토픽 리뷰
        val tbTopicReview = getTbTopicReview.apply {
            topicSeq = 1.toBigInteger()
            reviewSeq = tbReviews[1].reviewSeq!!
        }.also {
            tbTopicReviewRepository.save(it)
        }

        // 추천 리뷰 선정
        val tbRecommendReviews = listOf(
                getTbRecommendReview.apply {
                    priority = 1
                    reviewSeq = tbReviews[0].reviewSeq!!
                }
        ).let {
            tbRecommendReviewRepository.saveAll(it)
        }

        try {
            topicVodFeedService.getChannelVodFeedList(true, 0, FilterChipType.CATEGORY, 0.toBigInteger())
            fail("Exception 이 발생해야 한다.")
        } catch (e: Exception) {
            assertEquals(ReviewNotFoundCategoryException::class, e::class)
        }

        // 추천과 겹칠 경우 추천만 노출
        topicVodFeedService.getChannelVodFeedList(true,
                                                  tbUsers[0].mId,
                                                  FilterChipType.CATEGORY,
                                                  category.gcateCd.toBigInteger())
                .also {
                    assertEquals(3, it.topicFeeds.size)

                    val feeds = it.topicFeeds
                    assertEquals(tbRecommendReviews[0].reviewSeq, feeds[0].reviewSeq)
                    assertEquals(tbReviews[3].reviewSeq, feeds[1].reviewSeq)
                    assertEquals(tbReviews[2].reviewSeq, feeds[2].reviewSeq)
                }
        // 일반 피드와 겹칠경우 같이 노출
        topicVodFeedService.getChannelVodFeedList(true,
                                                  tbUsers[1].mId,
                                                  FilterChipType.CATEGORY,
                                                  category.gcateCd.toBigInteger())
                .also {
                    assertEquals(4, it.topicFeeds.size)

                    val feeds = it.topicFeeds
                    assertEquals(tbReviews[2].reviewSeq, feeds[0].reviewSeq)
                    assertEquals(tbRecommendReviews[0].reviewSeq, feeds[1].reviewSeq)
                    assertEquals(tbReviews[3].reviewSeq, feeds[2].reviewSeq)
                    assertEquals(tbReviews[2].reviewSeq, feeds[3].reviewSeq)
                }
        // 글이 없을 경우 미노출
        topicVodFeedService.getChannelVodFeedList(true,
                                                  tbUsers[2].mId,
                                                  FilterChipType.CATEGORY,
                                                  category.gcateCd.toBigInteger())
                .also {
                    assertEquals(3, it.topicFeeds.size)

                    val feeds = it.topicFeeds
                    assertEquals(tbRecommendReviews[0].reviewSeq, feeds[0].reviewSeq)
                    assertEquals(tbReviews[3].reviewSeq, feeds[1].reviewSeq)
                    assertEquals(tbReviews[2].reviewSeq, feeds[2].reviewSeq)
                }
    }

    @Test
    fun `동영상 토픽 리스트 - ALL - 내가 차단한 사용자 제외`() {
        // 상품 - 일반상품
        val normalProd = getTbViewBasicProdInfo.apply {
            prodNo = 1.toBigInteger()
            adultLimitYn = "n"
        }.also {
            tbViewBasicProdInfoRepository.save(it)
        }

        val tbUsers = setBasicUsers()

        val me = tbUsers[0].mId

        // 리뷰 작성
        val tbReviews = listOf(
                getTbReview.apply { // 구매 - 일반
                    orderOptNo = BigInteger.valueOf(1)
                    prodNo = normalProd.prodNo
                    reviewMId = tbUsers[1].mId
                    attachVodCount = 10
                },
                getTbReview.apply { // 비구매
                    orderOptNo = null
                    prodNo = BigInteger.valueOf(0)
                    reviewMId = tbUsers[1].mId
                    attachVodCount = 10
                },
                getTbReview.apply { // 구매 - 일반
                    orderOptNo = BigInteger.valueOf(2)
                    prodNo = normalProd.prodNo
                    reviewMId = tbUsers[2].mId
                    attachVodCount = 10
                },
                getTbReview.apply { // 구매 - 일반
                    orderOptNo = BigInteger.valueOf(3)
                    prodNo = normalProd.prodNo
                    reviewMId = tbUsers[3].mId
                    attachVodCount = 10
                }
        ).let {
            tbReviewRepository.saveAll(it)
        }

        // 추천 리뷰 선정
        val tbRecommendReviews = listOf(
                getTbRecommendReview.apply {
                    priority = 1
                    reviewSeq = tbReviews[0].reviewSeq!!
                },
                getTbRecommendReview.apply {
                    priority = 2
                    reviewSeq = tbReviews[2].reviewSeq!!
                },
                getTbRecommendReview.apply {
                    priority = 2
                    reviewSeq = tbReviews[3].reviewSeq!!
                }
        ).let {
            tbRecommendReviewRepository.saveAll(it)
        }

        // 리뷰의 사용자 차단
        tbUserBanRepository.saveAll(listOf(
                getTbUserBan.apply {
                    bannedMId = tbUsers[1].mId
                    banMId = me
                },
                getTbUserBan.apply {
                    bannedMId = tbUsers[2].mId
                    banMId = me
                }
        ))

        topicVodFeedService.getChannelVodFeedList(true, me, FilterChipType.ALL, 0.toBigInteger()).also {
            assertEquals(1, it.topicFeedsCount)

            val topics = it.topicFeeds
            assertEquals(tbRecommendReviews[2].reviewSeq, topics[0].reviewSeq)
        }
    }

    @Test
    fun `동영상 토픽 리스트 - CATEGORY - 내가 차단한 사용자 제외`() {
        // 상품 - 일반상품
        val dcate = tbViewCategoryDivideRepository.save(getTbViewCategoryDivide)
        val category = tbViewCategoryGroupLargeRepository.save(getTbViewCategoryGroupLarge.apply {
            lcateCd = dcate.lcateCd
        }).let {
            tbCategoryRepository.save(getTbCategory.apply {
                gcateCd = it.gcateCd
            })
        }

        val normalProd = getTbViewBasicProdInfo.apply {
            prodNo = 1.toBigInteger()
            dcateCd = dcate.dcateCd
            adultLimitYn = "n"
        }.also {
            tbViewBasicProdInfoRepository.save(it)
        }

        val tbUsers = setBasicUsers()

        val me = tbUsers[0].mId

        // 리뷰 작성
        val tbReviews = listOf(
                getTbReview.apply { // 구매 - 일반
                    orderOptNo = BigInteger.valueOf(1)
                    prodNo = normalProd.prodNo
                    reviewMId = tbUsers[1].mId
                    attachVodCount = 10
                },
                getTbReview.apply { // 비구매
                    orderOptNo = null
                    prodNo = BigInteger.valueOf(0)
                    reviewMId = tbUsers[1].mId
                    attachVodCount = 10
                },
                getTbReview.apply { // 구매 - 일반
                    orderOptNo = BigInteger.valueOf(2)
                    prodNo = normalProd.prodNo
                    reviewMId = tbUsers[2].mId
                    attachVodCount = 10
                },
                getTbReview.apply { // 구매 - 일반
                    orderOptNo = BigInteger.valueOf(3)
                    prodNo = normalProd.prodNo
                    reviewMId = tbUsers[3].mId
                    attachVodCount = 10
                }
        ).let {
            tbReviewRepository.saveAll(it)
        }

        // 추천 리뷰 선정
        val tbRecommendReviews = listOf(
                getTbRecommendReview.apply {
                    priority = 1
                    reviewSeq = tbReviews[0].reviewSeq!!
                },
                getTbRecommendReview.apply {
                    priority = 2
                    reviewSeq = tbReviews[2].reviewSeq!!
                },
                getTbRecommendReview.apply {
                    priority = 2
                    reviewSeq = tbReviews[3].reviewSeq!!
                }
        ).let {
            tbRecommendReviewRepository.saveAll(it)
        }

        // 리뷰의 사용자 차단
        tbUserBanRepository.saveAll(listOf(
                getTbUserBan.apply {
                    bannedMId = tbUsers[1].mId
                    banMId = me
                },
                getTbUserBan.apply {
                    bannedMId = tbUsers[2].mId
                    banMId = me
                }
        ))

        topicVodFeedService.getChannelVodFeedList(true, me, FilterChipType.CATEGORY, category.gcateCd.toBigInteger())
                .also {
                    assertEquals(1, it.topicFeedsCount)

                    val topics = it.topicFeeds
                    assertEquals(tbRecommendReviews[2].reviewSeq, topics[0].reviewSeq)
                }
    }

    @Test
    fun `동영상 토픽 리스트 - ALL - 내가 신고한 리뷰 제외`() {
        // 상품 - 일반상품
        val normalProd = getTbViewBasicProdInfo.apply {
            prodNo = 1.toBigInteger()
            adultLimitYn = "n"
        }.also {
            tbViewBasicProdInfoRepository.save(it)
        }

        val tbUsers = setBasicUsers()

        val me = tbUsers[0].mId

        // 리뷰 작성
        val tbReviews = listOf(
                getTbReview.apply { // 구매 - 일반
                    orderOptNo = BigInteger.valueOf(1)
                    prodNo = normalProd.prodNo
                    reviewMId = tbUsers[1].mId
                    attachVodCount = 10
                },
                getTbReview.apply { // 비구매
                    orderOptNo = null
                    prodNo = BigInteger.valueOf(0)
                    reviewMId = tbUsers[1].mId
                    attachVodCount = 10
                },
                getTbReview.apply { // 구매 - 일반
                    orderOptNo = BigInteger.valueOf(2)
                    prodNo = normalProd.prodNo
                    reviewMId = tbUsers[2].mId
                    attachVodCount = 10
                },
                getTbReview.apply { // 구매 - 일반
                    orderOptNo = BigInteger.valueOf(3)
                    prodNo = normalProd.prodNo
                    reviewMId = tbUsers[3].mId
                    attachVodCount = 10
                }
        ).let {
            tbReviewRepository.saveAll(it)
        }

        // 추천 리뷰 선정
        val tbRecommendReviews = listOf(
                getTbRecommendReview.apply {
                    priority = 1
                    reviewSeq = tbReviews[0].reviewSeq!!
                },
                getTbRecommendReview.apply {
                    priority = 2
                    reviewSeq = tbReviews[2].reviewSeq!!
                },
                getTbRecommendReview.apply {
                    priority = 2
                    reviewSeq = tbReviews[3].reviewSeq!!
                }
        ).let {
            tbRecommendReviewRepository.saveAll(it)
        }

        // 리뷰 신고
        tbReviewReportRepository.saveAll(listOf(
                getTbReviewReport.apply {
                    reviewSeq = tbReviews[0].reviewSeq!!
                    reportMId = me
                },
                getTbReviewReport.apply {
                    reviewSeq = tbReviews[2].reviewSeq!!
                    reportMId = me
                }
        ))

        topicVodFeedService.getChannelVodFeedList(true, me, FilterChipType.ALL, 0.toBigInteger()).also {
            assertEquals(2, it.topicFeedsCount)

            val topics = it.topicFeeds
            assertEquals(tbRecommendReviews[2].reviewSeq, topics[0].reviewSeq)
            assertEquals(tbReviews[1].reviewSeq, topics[1].reviewSeq)
        }
    }

    @Test
    fun `동영상 토픽 리스트 - CATEGORY - 내가 신고한 리뷰 제외`() {
        // 상품 - 일반상품
        val dcate = tbViewCategoryDivideRepository.save(getTbViewCategoryDivide)
        val category = tbViewCategoryGroupLargeRepository.save(getTbViewCategoryGroupLarge.apply {
            lcateCd = dcate.lcateCd
        }).let {
            tbCategoryRepository.save(getTbCategory.apply {
                gcateCd = it.gcateCd
            })
        }

        val normalProd = getTbViewBasicProdInfo.apply {
            prodNo = 1.toBigInteger()
            dcateCd = dcate.dcateCd
            adultLimitYn = "n"
        }.also {
            tbViewBasicProdInfoRepository.save(it)
        }

        val tbUsers = setBasicUsers()

        val me = tbUsers[0].mId

        // 리뷰 작성
        val tbReviews = listOf(
                getTbReview.apply { // 구매 - 일반
                    orderOptNo = BigInteger.valueOf(1)
                    prodNo = normalProd.prodNo
                    reviewMId = tbUsers[1].mId
                    attachVodCount = 10
                },
                getTbReview.apply { // 비구매
                    orderOptNo = null
                    prodNo = BigInteger.valueOf(0)
                    reviewMId = tbUsers[1].mId
                    attachVodCount = 10
                },
                getTbReview.apply { // 구매 - 일반
                    orderOptNo = BigInteger.valueOf(2)
                    prodNo = normalProd.prodNo
                    reviewMId = tbUsers[2].mId
                    attachVodCount = 10
                },
                getTbReview.apply { // 구매 - 일반
                    orderOptNo = BigInteger.valueOf(3)
                    prodNo = normalProd.prodNo
                    reviewMId = tbUsers[3].mId
                    attachVodCount = 10
                }
        ).let {
            tbReviewRepository.saveAll(it)
        }

        // 추천 리뷰 선정
        val tbRecommendReviews = listOf(
                getTbRecommendReview.apply {
                    priority = 1
                    reviewSeq = tbReviews[0].reviewSeq!!
                },
                getTbRecommendReview.apply {
                    priority = 2
                    reviewSeq = tbReviews[2].reviewSeq!!
                },
                getTbRecommendReview.apply {
                    priority = 2
                    reviewSeq = tbReviews[3].reviewSeq!!
                }
        ).let {
            tbRecommendReviewRepository.saveAll(it)
        }

        // 리뷰 신고
        tbReviewReportRepository.saveAll(listOf(
                getTbReviewReport.apply {
                    reviewSeq = tbReviews[0].reviewSeq!!
                    reportMId = me
                },
                getTbReviewReport.apply {
                    reviewSeq = tbReviews[2].reviewSeq!!
                    reportMId = me
                }
        ))

        topicVodFeedService.getChannelVodFeedList(true, me, FilterChipType.CATEGORY, category.gcateCd.toBigInteger())
                .also {
                    assertEquals(1, it.topicFeedsCount)

                    val topics = it.topicFeeds
                    assertEquals(tbRecommendReviews[2].reviewSeq, topics[0].reviewSeq)
                }
    }
}