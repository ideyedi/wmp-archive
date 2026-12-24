package com.wemakeprice.review.api.app.v3

import com.nhaarman.mockitokotlin2.whenever
import com.wemakeprice.review.DefaultObjectCreator
import com.wemakeprice.review.abstracts.ReviewControllerTestAbstract
import com.wemakeprice.review.abstracts.checkData
import com.wemakeprice.review.abstracts.checkSize
import com.wemakeprice.review.api.category.CategoryTestUtil
import com.wemakeprice.review.api.ranking.RankingService
import com.wemakeprice.review.common.constants.API_VERSION_3_0
import com.wemakeprice.review.config.RedisCacheConfig
import com.wemakeprice.review.constants.UserStatus
import com.wemakeprice.review.dao.wmp_review.entity.TbReview
import com.wemakeprice.review.dao.wmp_review.repository.*
import com.wemakeprice.review.enums.YnFlag
import com.wemakeprice.review.lib.toDate
import com.wemakeprice.review.lib.toLocalDate
import org.junit.Before
import org.junit.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.mock.mockito.SpyBean
import org.springframework.data.redis.cache.RedisCacheManager
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders
import org.springframework.test.web.servlet.result.MockMvcResultHandlers
import org.springframework.test.web.servlet.result.MockMvcResultMatchers
import java.time.LocalDate
import java.time.LocalDateTime
import java.util.*

class AppCategorySnsControllerTest : ReviewControllerTestAbstract() {
    @Autowired
    private lateinit var tbReviewRepository: TbReviewRepository

    @Autowired
    private lateinit var tbUserRankingDailyRepository: TbUserRankingDailyRepository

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

    @SpyBean
    @Autowired
    private lateinit var rankingService: RankingService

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

    val defaultTbViewBasicMemberInfo = DefaultObjectCreator.getTbViewBasicMemberInfo.copy(
            mId = 73742548,
            userId = "morpheus",
            userName = "유일호",
            userStatus = UserStatus.NORMAL,
            email = "",
            regDt = Date(),
            chgDt = Date()
    )

    val defaultTbUser = DefaultObjectCreator.getTbUser.copy(
            mId = 73742548,
            profileImageUri = "test",
            nickname = "morpheus",
            reviewScore = 92.0f,
            feedbackScore = 0.0f,
            totalScore = 92.0f,
            reviewCount = 11,
            helpfulCount = 3,
            exposeNameYn = YnFlag.Const.N,
            chgDt = Date()
    )

    val defaultTbUserRankingDaily = DefaultObjectCreator.getTbUserRankingDaily.copy(
            mId = 73742548,
            ranking = 1
    )

    // 사용자별 랭킹 정보 배치가 완료된 것으로 간주
    fun setBatchCompletedForAppRanking(rankingDate: LocalDate) {
        whenever(
                rankingService.determineRankingDate()
        ).then {
            rankingDate
        }
    }

    // 랭킹 일자 범위 검사 실패하지 않도록 설정
    fun setBypassInvalidateForAppRanking(rankingDate: LocalDate) {
        whenever(
                rankingService.mayNeedInvalidate(rankingDate)
        ).then {
            false
        }
    }

    private val prefix = "/app/categories"

    @Test
    fun `v3_0 - 카테고리 구매후기에 리뷰어의 랭킹 배지 이미지 url이 포함되어야 한다`() {
        val tbReview = setCategoryReviewData()

        val targetRankingDate = LocalDateTime.now().toDate()

        tbViewBasicMemberInfoRepository.saveAll(listOf(defaultTbViewBasicMemberInfo.copy()))

        tbUserRepository.saveAll(listOf(defaultTbUser.copy()))

        tbUserRankingDailyRepository.saveAll(listOf(defaultTbUserRankingDaily.copy(rankingDate = targetRankingDate)))

        setBatchCompletedForAppRanking(targetRankingDate.toLocalDate())

        setBypassInvalidateForAppRanking(targetRankingDate.toLocalDate())

        mvc.perform(MockMvcRequestBuilders.get(
                "$prefix/$API_VERSION_3_0/reviews",
                1111))
                .andExpect(MockMvcResultMatchers.status().isOk)
                .andDo(MockMvcResultHandlers.print())
                .checkSize("", 1)
                .checkData("[0].reviewSeq", tbReview.reviewSeq!!.toInt())
                .checkData("[0].reviewContent", tbReview.reviewContent)
                .checkData("[0].badge.userRanking",
                           "https://internal.example.com/images/resources_v2/mobile/app/review/reviewer_top_1.png")
    }
}