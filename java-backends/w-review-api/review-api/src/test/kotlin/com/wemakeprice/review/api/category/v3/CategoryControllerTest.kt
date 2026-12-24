package com.wemakeprice.review.api.category.v3

import com.wemakeprice.review.DefaultObjectCreator.getTbCategory
import com.wemakeprice.review.abstracts.ReviewControllerTestAbstract
import com.wemakeprice.review.abstracts.checkData
import com.wemakeprice.review.abstracts.checkError
import com.wemakeprice.review.abstracts.checkSize
import com.wemakeprice.review.api.category.CategoryTestUtil
import com.wemakeprice.review.common.constants.API_VERSION_3_0
import com.wemakeprice.review.common.constants.ReviewExposeFlag
import com.wemakeprice.review.config.RedisCacheConfig
import com.wemakeprice.review.core.ResponseCode
import com.wemakeprice.review.dao.wmp_review.entity.TbReview
import com.wemakeprice.review.dao.wmp_review.repository.*
import com.wemakeprice.review.enums.UpperYnFlag
import org.junit.Before
import org.junit.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.data.redis.cache.RedisCacheManager
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders
import org.springframework.test.web.servlet.result.MockMvcResultHandlers
import org.springframework.test.web.servlet.result.MockMvcResultMatchers

class CategoryControllerTest : ReviewControllerTestAbstract() {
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
    private lateinit var tbCategoryRepository: TbCategoryRepository

    @Autowired
    private lateinit var tbViewCategoryGroupLargeRepository: TbViewCategoryGroupLargeRepository

    @Autowired
    private lateinit var tbViewCategoryDivideRepository: TbViewCategoryDivideRepository

    @Autowired
    private lateinit var tbViewMngRestrictionInfoRepository: TbViewMngRestrictionInfoRepository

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
        tbCategoryRepository.deleteAllInBatch()
        tbViewMngRestrictionInfoRepository.deleteAllInBatch()
        redisCacheManager.getCache(RedisCacheConfig.CATEGORY_REVIEWS_CACHE_KEY)?.clear()
        redisCacheManager.getCache(RedisCacheConfig.COMMON_FIRST_REVIEW_SEQ_CACHE_KEY)?.clear()
    }

    private fun setCategoryReviewData(): TbReview {
        val productNo = 100017825.toBigInteger()

        categoryTestUtil.saveProductCategory(productNo, 1111)

        return categoryTestUtil.saveCategoryReview(73742548, "abcdefg12345",
                                                   productNo, 64528.toBigInteger())
    }

    private val prefix = "/categories"

    @Test
    fun `v3_0 - 카테고리 정상 조회 - 데이터 정렬 테스트`() {
        tbCategoryRepository.saveAll(listOf(
                getTbCategory,
                getTbCategory.apply {
                    gcateCd = 1112
                    dispGcateNm = "대대카테2"
                    priority = 4
                },
                getTbCategory.apply {
                    gcateCd = 1113
                    dispGcateNm = "대대카테3(x)"
                    priority = 3
                    useYn = UpperYnFlag.Const.N
                },
                getTbCategory.apply {
                    gcateCd = 1114
                    dispGcateNm = "대대카테4"
                    priority = 2
                }
        ))

        mvc.perform(MockMvcRequestBuilders.get("$prefix/$API_VERSION_3_0"))
                .andExpect(MockMvcResultMatchers.status().isOk)
                .andDo(MockMvcResultHandlers.print())

                .checkSize("", 3)
                .checkData("[0].gCateCd", 1111)
                .checkData("[0].gCateNm", "대대카테고리")
                .checkData("[1].gCateCd", 1114)
                .checkData("[1].gCateNm", "대대카테4")
                .checkData("[2].gCateCd", 1112)
                .checkData("[2].gCateNm", "대대카테2")
    }

    @Test
    fun `v3_0 - 카테고리 정렬 순서가 같음`() {
        tbCategoryRepository.saveAll(listOf(
                getTbCategory,
                getTbCategory.apply {
                    gcateCd = 1112
                    dispGcateNm = "대대카테2"
                }
        ))

        mvc.perform(MockMvcRequestBuilders.get("$prefix/$API_VERSION_3_0"))
                .andExpect(MockMvcResultMatchers.status().isOk)
                .andDo(MockMvcResultHandlers.print())

                .checkSize("", 2)
                .checkData("[0].gCateCd", 1111)
                .checkData("[0].gCateNm", "대대카테고리")
                .checkData("[1].gCateCd", 1112)
                .checkData("[1].gCateNm", "대대카테2")
    }

    @Test
    fun `v3_0 - 카테고리 없음`() {
        mvc.perform(MockMvcRequestBuilders.get("$prefix/$API_VERSION_3_0"))
                .andExpect(MockMvcResultMatchers.status().isOk)
                .andDo(MockMvcResultHandlers.print())

                .checkSize("", 0)
    }

    @Test
    fun `v3_0 - 전체 카테고리 구매후기`() {
        val tbReview = setCategoryReviewData()

        mvc.perform(MockMvcRequestBuilders.get(
                "$prefix/$API_VERSION_3_0/reviews",
                1111))
                .andExpect(MockMvcResultMatchers.status().isOk)
                .andDo(MockMvcResultHandlers.print())
                .checkSize("", 1)
                .checkData("[0].reviewSeq", tbReview.reviewSeq!!.toInt())
                .checkData("[0].reviewContent", tbReview.reviewContent)
    }

    @Test
    fun `v3_0 - 전체 카테고리 구매후기 - 상품 리뷰 비노출 설정 시 내용 제거`() {
        val productNo = 100017825.toBigInteger()

        categoryTestUtil.saveProductCategory(productNo, 1111, ReviewExposeFlag.UnExpose, null)
        val tbReview = categoryTestUtil.saveCategoryReview(73742548, "abcdefg12345", productNo, 64528.toBigInteger())

        mvc.perform(MockMvcRequestBuilders.get(
                "$prefix/$API_VERSION_3_0/reviews",
                1111))
                .andExpect(MockMvcResultMatchers.status().isOk)
                .andDo(MockMvcResultHandlers.print())
                .checkSize("", 1)
                .checkData("[0].reviewSeq", tbReview.reviewSeq!!.toInt())
                .checkData("[0].reviewContent", "")
    }

    @Test
    fun `v3_0 - 전체 카테고리 구매후기 - 카테고리 리뷰 비노출 설정 시 내용 제거`() {
        val productNo = 100017825.toBigInteger()

        categoryTestUtil.saveProductCategory(productNo,
                                             1111,
                                             ReviewExposeFlag.Expose,
                                             ReviewExposeFlag.UnExposeLowerCase)
        val tbReview = categoryTestUtil.saveCategoryReview(73742548, "abcdefg12345", productNo, 64528.toBigInteger())

        mvc.perform(MockMvcRequestBuilders.get(
                "$prefix/$API_VERSION_3_0/reviews",
                1111))
                .andExpect(MockMvcResultMatchers.status().isOk)
                .andDo(MockMvcResultHandlers.print())
                .checkSize("", 1)
                .checkData("[0].reviewSeq", tbReview.reviewSeq!!.toInt())
                .checkData("[0].reviewContent", "")
    }

    @Test
    fun `v3_0 - 카테고리 별 구매후기`() {
        val tbReview = setCategoryReviewData()

        mvc.perform(MockMvcRequestBuilders.get(
                "$prefix/$API_VERSION_3_0/{gCateCode}/reviews",
                1111))
                .andExpect(MockMvcResultMatchers.status().isOk)
                .andDo(MockMvcResultHandlers.print())
                .checkSize("", 1)
                .checkData("[0].reviewSeq", tbReview.reviewSeq!!.toInt())
                .checkData("[0].isWishlist", false)
                .checkData("[0].thumbnailUri",
                           "https://internal.example.com/wmp-product/5/782/100017825/100017825_small.jpg")

    }

    @Test
    fun `v3_0 - 카테고리 별 구매후기 - 존재하지 않는 카테고리이면 에러가 발생해야 한다`() {
        setCategoryReviewData()

        mvc.perform(MockMvcRequestBuilders.get(
                "$prefix/$API_VERSION_3_0/{gCateCode}/reviews",
                1112))
                .andDo(MockMvcResultHandlers.print())
                .checkError(ResponseCode.NOT_FOUND_CATEGORY)
    }
}