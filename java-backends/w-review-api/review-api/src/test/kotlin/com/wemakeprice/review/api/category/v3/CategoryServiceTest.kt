package com.wemakeprice.review.api.category.v3

import com.wemakeprice.review.DefaultObjectCreator
import com.wemakeprice.review.abstracts.ReviewTestAbstract
import com.wemakeprice.review.api.category.CategoryTestUtil
import com.wemakeprice.review.config.RedisCacheConfig
import com.wemakeprice.review.core.exception.v3.ReviewNotFoundCategoryException
import com.wemakeprice.review.dao.wmp_review.repository.*
import com.wemakeprice.review.enums.AttachType
import org.junit.Before
import org.junit.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.data.redis.cache.RedisCacheManager
import kotlin.test.assertEquals
import kotlin.test.assertNull

class CategoryServiceTest : ReviewTestAbstract() {
    @Autowired
    private lateinit var categoryService: CategoryService

    @Autowired
    private lateinit var tbReviewRepository: TbReviewRepository

    @Autowired
    private lateinit var tbUserRepository: TbUserRepository

    @Autowired
    private lateinit var tbViewBasicMemberInfoRepository: TbViewBasicMemberInfoRepository

    @Autowired
    private lateinit var tbViewBasicProdInfoRepository: TbViewBasicProdInfoRepository

    @Autowired
    private lateinit var tbViewOrderShippingInfoRepository: TbViewOrderShippingInfoRepository

    @Autowired
    private lateinit var tbViewCategoryGroupLargeRepository: TbViewCategoryGroupLargeRepository

    @Autowired
    private lateinit var tbViewCategoryDivideRepository: TbViewCategoryDivideRepository

    @Autowired
    private lateinit var tbCategoryRepository: TbCategoryRepository

    @Autowired
    private lateinit var tbViewMngRestrictionInfoRepository: TbViewMngRestrictionInfoRepository

    @Autowired
    private lateinit var tbReviewAttachFileRepository: TbReviewAttachFileRepository

    @Autowired
    private lateinit var redisCacheManager: RedisCacheManager

    private lateinit var categoryTestUtil: CategoryTestUtil

    @Before
    fun before() {
        categoryTestUtil = CategoryTestUtil(tbReviewRepository, tbUserRepository, tbViewBasicMemberInfoRepository,
                                            tbViewBasicProdInfoRepository, tbViewOrderShippingInfoRepository,
                                            tbViewCategoryGroupLargeRepository, tbViewCategoryDivideRepository,
                                            tbCategoryRepository, tbViewMngRestrictionInfoRepository)
        categoryTestUtil.deleteAllData()
        tbViewMngRestrictionInfoRepository.deleteAllInBatch()
        tbReviewAttachFileRepository.deleteAllInBatch()
        redisCacheManager.getCache(RedisCacheConfig.CATEGORY_REVIEWS_CACHE_KEY)?.clear()
        redisCacheManager.getCache(RedisCacheConfig.COMMON_FIRST_REVIEW_SEQ_CACHE_KEY)?.clear()
    }

    @Test
    fun `v3_0 - getCategoryReviewByLastSeq - 입력한 리뷰 키부터 조회 되어야 한다`() {
        val tbReviews = categoryTestUtil.saveMultiCategoryReview(
                20, 73742548, "abcdefg12345", 100017825.toBigInteger(), 64545.toBigInteger(), 1111)

        // 동영상 노출 확인용
        val attachUrl = "https://internal.example.com/00/aos_sample.mp4"
        val attachType = AttachType.VOD.name
        val vodDuration = 30
        tbReviewAttachFileRepository.save(DefaultObjectCreator.getTbReviewAttachFile.apply {
            this.reviewSeq = tbReviews[15].reviewSeq!!
            this.attachUrl = attachUrl
            this.attachType = attachType
            this.vodDuration = vodDuration
        })

        tbReviewAttachFileRepository.save(DefaultObjectCreator.getTbReviewAttachFile.apply {
            this.reviewSeq = tbReviews[5].reviewSeq!!
        })

        categoryService.getCategoryReviewByLastSeq(false, 0, 1111, -1, 10).also {
            assertEquals(10, it.size)
            assertEquals(tbReviews[15].reviewSeq, it[4].reviewSeq)
            assertEquals(attachType, it[4].reviewImages[0].attachType)
            assertEquals(attachUrl, it[4].reviewImages[0].vod!!.uri)
            assertEquals("00:30", it[4].reviewImages[0].vod!!.duration)
        }

        categoryService.getCategoryReviewByLastSeq(false, 0, 1111, tbReviews[10].reviewSeq!!.toLong(), 10).also {
            assertEquals(10, it.size)
            assertEquals(tbReviews[5].reviewSeq, it[4].reviewSeq)
            assertEquals(AttachType.IMG.name, it[4].reviewImages[0].attachType)
            assertNull(it[4].reviewImages[0].vod)
        }
    }

    @Test
    fun `v3_0 - getCategoryReviewByLastSeq - 입력한 리뷰 키가 존재하지 않을 시 캐싱 되어야 한다`() {
        val tbReviews = categoryTestUtil.saveMultiCategoryReview(
                20, 73742548, "abcdefg12345", 100017825.toBigInteger(), 64545.toBigInteger(), 1111)

        categoryService.getCategoryReviewByLastSeq(false, 0, -1, -1, 10).also {
            assertEquals(10, it.size)
            assertEquals(tbReviews[15].reviewSeq, it[4].reviewSeq)
        }

        categoryService.getCategoryReviewByLastSeq(false, 0, 1111, -1, 10).also {
            assertEquals(10, it.size)
            assertEquals(tbReviews[15].reviewSeq, it[4].reviewSeq)
        }

        categoryTestUtil.deleteAllData()

        categoryService.getCategoryReviewByLastSeq(false, 0, -1, -1, 10).also {
            assertEquals(10, it.size)
            assertEquals(tbReviews[15].reviewSeq, it[4].reviewSeq)
        }

        categoryService.getCategoryReviewByLastSeq(false, 0, 1111, -1, 10).also {
            assertEquals(10, it.size)
            assertEquals(tbReviews[15].reviewSeq, it[4].reviewSeq)
        }

        Thread.sleep(5000)

        categoryService.getCategoryReviewByLastSeq(false, 0, -1, -1, 10).also {
            assertEquals(0, it.size)
        }

        try {
            categoryService.getCategoryReviewByLastSeq(false, 0, 1111, -1, 10)
        } catch (e: Exception) {
            assertEquals(ReviewNotFoundCategoryException::class.java, e::class.java)
            assertEquals("카테고리를 찾을 수 없습니다.", e.message)
        }
    }

    @Test
    fun `v3_0 - getCategoryReviewByLastSeq - 입력한 리뷰 키가 존재할 시 캐싱 되지 않아야 한다`() {
        val tbReviews = categoryTestUtil.saveMultiCategoryReview(
                20, 73742548, "abcdefg12345", 100017825.toBigInteger(), 64545.toBigInteger(), 1111)

        categoryService.getCategoryReviewByLastSeq(false, 0, -1, tbReviews[10].reviewSeq!!.toLong(), 10).also {
            assertEquals(10, it.size)
            assertEquals(tbReviews[5].reviewSeq, it[4].reviewSeq)
        }

        categoryTestUtil.deleteAllData()

        categoryService.getCategoryReviewByLastSeq(false, 0, -1, tbReviews[10].reviewSeq!!.toLong(), 10).also {
            assertEquals(0, it.size)
        }
    }
}