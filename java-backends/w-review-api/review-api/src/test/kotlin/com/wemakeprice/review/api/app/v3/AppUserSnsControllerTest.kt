package com.wemakeprice.review.api.app.v3

import com.fasterxml.jackson.databind.ObjectMapper
import com.wemakeprice.green.web.client.header.WmpHeaderKey
import com.wemakeprice.review.DefaultObjectCreator
import com.wemakeprice.review.DefaultObjectCreator.getTbReviewAttachFile
import com.wemakeprice.review.DefaultObjectCreator.getTbUserBan
import com.wemakeprice.review.DefaultObjectCreator.getTbViewBasicMemberInfo
import com.wemakeprice.review.DefaultObjectCreator.getTbViewBasicProdInfo
import com.wemakeprice.review.DefaultObjectCreator.getWishlist
import com.wemakeprice.review.abstracts.ReviewControllerTestAbstract
import com.wemakeprice.review.abstracts.checkData
import com.wemakeprice.review.abstracts.checkError
import com.wemakeprice.review.abstracts.checkSize
import com.wemakeprice.review.api.category.CategoryTestUtil
import com.wemakeprice.review.api.user.UserTestData
import com.wemakeprice.review.api.user.constant.UserConstant
import com.wemakeprice.review.api.user.v3.UserSnsTestData
import com.wemakeprice.review.api.user.v3.dto.UserProfileAccessRequest
import com.wemakeprice.review.api.user.v3.dto.UserSnsRequest
import com.wemakeprice.review.common.ReviewUtil
import com.wemakeprice.review.common.constants.API_VERSION_3_0
import com.wemakeprice.review.config.RedisCacheConfig
import com.wemakeprice.review.core.ResponseCode
import com.wemakeprice.review.dao.wmp_review.repository.*
import com.wemakeprice.review.enums.UpperYnFlag
import com.wemakeprice.review.enums.YnFlag
import com.wemakeprice.review.lib.BadgeUtil
import com.wemakeprice.review.lib.ReviewCryptoUtil
import com.wemakeprice.review.lib.TestV4
import com.wemakeprice.review.lib.toDate
import org.hamcrest.Matchers
import org.junit.Before
import org.junit.Test
import org.junit.experimental.categories.Category
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.data.redis.cache.RedisCacheManager
import org.springframework.http.HttpHeaders
import org.springframework.http.MediaType
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders
import org.springframework.test.web.servlet.result.MockMvcResultHandlers
import org.springframework.test.web.servlet.result.MockMvcResultMatchers
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals

class AppUserSnsControllerTest : ReviewControllerTestAbstract() {
    @Autowired
    private lateinit var tbUserRepository: TbUserRepository

    @Autowired
    private lateinit var tbUserRankingDailyRepository: TbUserRankingDailyRepository

    @Autowired
    private lateinit var tbReviewRepository: TbReviewRepository

    @Autowired
    private lateinit var tbReviewAttachFileRepository: TbReviewAttachFileRepository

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
    private lateinit var wishlistRepository: WishlistRepository

    @Autowired
    private lateinit var tbViewMngRestrictionInfoRepository: TbViewMngRestrictionInfoRepository

    @Autowired
    private lateinit var tbUserBanRepository: TbUserBanRepository

    @Autowired
    private lateinit var redisCacheManager: RedisCacheManager

    private lateinit var categoryTestUtil: CategoryTestUtil

    private val prefix = "/app/user"

    private val getHeaders
        get() = HttpHeaders().apply {
            set(WmpHeaderKey.MID, "73742548")
        }

    private fun getHeaders(mId: Long) = HttpHeaders().apply {
        set(WmpHeaderKey.MID, mId.toString())
    }

    private val encryptMId = ReviewCryptoUtil.encrypt(73742549)

    private val objectMapper = ObjectMapper()

    private val getTbUser
        get() = DefaultObjectCreator.getTbUser.apply {
            nickname = "리뷰리뷰"
        }

    @Before
    fun setupData() {
        tbUserRepository.deleteAllInBatch()
        tbUserRankingDailyRepository.deleteAllInBatch()
        tbReviewRepository.deleteAllInBatch()
        tbReviewAttachFileRepository.deleteAllInBatch()
        tbViewOrderShippingInfoRepository.deleteAllInBatch()
        tbViewBasicProdInfoRepository.deleteAllInBatch()
        tbViewBasicMemberInfoRepository.deleteAllInBatch()
        tbCategoryRepository.deleteAllInBatch()
        wishlistRepository.deleteAllInBatch()
        tbViewMngRestrictionInfoRepository.deleteAllInBatch()
        tbUserBanRepository.deleteAllInBatch()

        redisCacheManager.getCache(RedisCacheConfig.CATEGORY_REVIEWS_CACHE_KEY)?.clear()
        redisCacheManager.getCache(RedisCacheConfig.COMMON_FIRST_REVIEW_SEQ_CACHE_KEY)?.clear()

        tbUserRepository.saveAll(UserTestData.tbUsers)
        tbUserRankingDailyRepository.saveAll(UserTestData.tbUserRankingDailys)
        tbReviewRepository.saveAll(UserTestData.tbReviews.also {
            it.forEach { item ->
                item.reviewSeq = null
            }
        })

        tbReviewAttachFileRepository.saveAll(UserTestData.tbReviewAttachFiles.apply {
            this[0].reviewSeq = UserTestData.tbReviews[1].reviewSeq!!
        })
        tbViewOrderShippingInfoRepository.saveAll(UserTestData.tbViewOrderShippingInfos)
        tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo.apply {
            mId = 73742548
        })

        categoryTestUtil = CategoryTestUtil(tbReviewRepository, tbUserRepository, tbViewBasicMemberInfoRepository,
                                            tbViewBasicProdInfoRepository, tbViewOrderShippingInfoRepository,
                                            tbViewCategoryGroupLargeRepository, tbViewCategoryDivideRepository,
                                            tbCategoryRepository, tbViewMngRestrictionInfoRepository)
    }

    private fun setBasicProdInfoFromReview(reviewerMId: Long) {
        setBasicProdInfoFromProduct(reviewerMId)
        tbReviewRepository.findByReviewMIdAndDelYn(reviewerMId, YnFlag.Const.N).forEach {
            tbReviewAttachFileRepository.save(getTbReviewAttachFile.apply {
                reviewSeq = it.reviewSeq!!
                attachUrl = "https://internal.example.com/wmp-product/3/003/10000033/10000033_small.jpg"
            })
        }
    }

    private fun setBasicProdInfoFromProduct(reviewerMId: Long) {
        UserTestData.tbViewOrderShippingInfos.filter {
            it.orderMId == reviewerMId
        }.map {
            it.prodNo
        }.forEach {
            tbViewBasicProdInfoRepository.save(getTbViewBasicProdInfo.apply {
                prodNo = it
            })
        }
    }

    private fun setOrderShippingInfoOrderDt() {
        tbViewOrderShippingInfoRepository.saveAll(UserSnsTestData.tbViewOrderShippingInfos.onEach {
            it.orderDt = LocalDateTime.now().toDate()
        })
    }

    private fun setWishlistFromMIdAndProductNo(reviewerMId: Long, productNo: Long) {
        wishlistRepository.save(getWishlist.apply {
            mId = reviewerMId
            linkInfo = productNo.toBigInteger()
        })
    }

    private fun setCategories() {
        tbCategoryRepository.saveAll(listOf(
                DefaultObjectCreator.getTbCategory,
                DefaultObjectCreator.getTbCategory.apply {
                    gcateCd = 1112
                    dispGcateNm = "대대카테2"
                    priority = 4
                },
                DefaultObjectCreator.getTbCategory.apply {
                    gcateCd = 1113
                    dispGcateNm = "대대카테3(x)"
                    priority = 3
                    useYn = UpperYnFlag.Const.N
                },
                DefaultObjectCreator.getTbCategory.apply {
                    gcateCd = 1114
                    dispGcateNm = "대대카테4"
                    priority = 2
                }
        ))
    }

    @Test
    fun `GET) UserProfileInfo, 헤더에 mId 없을 경우`() {
        ResponseCode.REQUIRE_LOGIN.also {
            mvc.perform(MockMvcRequestBuilders.get("$prefix/$API_VERSION_3_0/profile"))
                    .andDo(MockMvcResultHandlers.print())
                    .checkError(it)
        }
    }

    @Test
    fun `GET) UserProfileInfo, PathVariable 로 mId 가 없을 경우`() {
        val reviewerMId = 73742548L

        tbViewBasicProdInfoRepository.saveAll(UserTestData.tbViewBasicProdInfos)
        tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo.apply {
            mId = reviewerMId
        })
        tbUserRepository.save(tbUserRepository.findByMId(reviewerMId)!!)
        setBasicProdInfoFromReview(reviewerMId)
        setWishlistFromMIdAndProductNo(reviewerMId, 465144862)

        mvc.perform(MockMvcRequestBuilders.get("$prefix/$API_VERSION_3_0/profile/")
                            .headers(getHeaders)
        )
                .andExpect(MockMvcResultMatchers.status().isOk)
                .andDo(MockMvcResultHandlers.print())
                .checkData("user.myRankingMessage", UserConstant.UserSns.myRankingMessage)
                .checkData("user.reviewMessage", UserConstant.UserSns.reviewMessage)
                .checkData("user.helpfulMessage", UserConstant.UserSns.helpfulMessage)
                .checkData("user.profileImageUri",
                           ReviewUtil.getRoutedProfileImageUrl("30/202001/15/jhwdopvvqhn0kwf0.jpg", 1))
                .checkData("user.userName", "김소니아")
                .checkData("user.userRanking", "104")
                .checkData("user.helpfulCount", 0)
                .checkData("user.badge.sortedBadge[0].badgeName", "userRankingBadge")
                .checkData("user.badge.sortedBadge[0].type", "HTML")
                .checkData("user.badge.sortedBadge[0].uri",
                           BadgeUtil.getUserSnsRankingBadge(500)!!)
                .checkData("user.badge.sortedBadge[0].width", 134)
                .checkData("user.badge.sortedBadge[0].height", 28)
                .checkData("user.linkShareProfile.value",
                           "https://internal.example.com/share/review/home/NzM3NDI1NDg=")
                .checkData("reviews.reviewCount", 5)
                .checkSize("reviews.userReviews", 5)
                .checkData("reviews.userReviews[0].thumbnailUri",
                           "https://internal.example.com/wmp-product/2/486/465144862/465144862_small.jpg")
                .checkData("reviews.userReviews[0].satisfaction", 3)
                .checkData("reviews.userReviews[0].reviewContent",
                           "옷이 작네요..마른분들에게 맞겟어요..질감은 나쁘지않아요 가격이 저렴한거 생각하면^^")
                .checkData("reviews.userReviews[0].isWishlist", true)
                .checkData("writableReviews.isWritableReviewOver3", true)
                .checkSize("writableReviews.writableReviewThumbnails", 3)
                .checkData("writableReviews.writableReviewThumbnails[0]",
                           "https://internal.example.com/wmp-product/0/500/100075000/100075000_small.jpg")
                .checkData("writableReviews.writableReviewThumbnails[1]",
                           "https://internal.example.com/wmp-product/5/782/100017825/100017825_small.jpg")
                .checkData("writableReviews.writableReviewThumbnails[2]",
                           "https://internal.example.com/wmp-product/6/839/100018396/100018396_small.jpg")
    }

    @Test
    fun `GET) UserProfileInfo, PathVariable 로 mId 가 있고 작성한 리뷰가 없으면 노출 문구가 나와야 한다`() {
        val tbUser = getTbUser.apply {
            this.mId = 11111
            tbUserRepository.save(this)
        }
        tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo.apply {
            mId = tbUser.mId
        })

        mvc.perform(MockMvcRequestBuilders.get("$prefix/$API_VERSION_3_0/profile/{mId}",
                                               ReviewCryptoUtil.encrypt(tbUser.mId))
                            .headers(getHeaders)
        )
                .andExpect(MockMvcResultMatchers.status().isOk)
                .andDo(MockMvcResultHandlers.print())
                .checkData("emptyReview.text", UserConstant.UserProfileSnsInfo.emptyReviewTitle)
                .checkData("emptyReview.content", UserConstant.UserProfileSnsInfo.emptyReviewContent)
    }

    @Test
    fun `GET) UserProfileInfo, 내 리뷰이고 작성한 가능한 리뷰가 없으면 노출 문구가 나와야 한다`() {
        val tbUser = getTbUser.apply {
            this.mId = 11111
            tbUserRepository.save(this)
        }
        tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo.apply {
            mId = tbUser.mId
        })

        mvc.perform(MockMvcRequestBuilders.get("$prefix/$API_VERSION_3_0/profile", ReviewCryptoUtil.encrypt(tbUser.mId))
                            .headers(getHeaders(tbUser.mId))
        )
                .andExpect(MockMvcResultMatchers.status().isOk)
                .andDo(MockMvcResultHandlers.print())
                .checkData("emptyWritableReviewMessage", UserConstant.UserProfileSnsInfo.emptyWritableReview)
    }

    @Test
    fun `GET) UserProfileInfo, PathVariable 로 mId 가 있고 내 프로필이 아니면 작성 가능한 리뷰가 미노출되어야 한다`() {
        tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo.apply {
            mId = 73742549
        })
        setBasicProdInfoFromReview(73742549)
        setWishlistFromMIdAndProductNo(73742548, 399543508)

        mvc.perform(MockMvcRequestBuilders.get("$prefix/$API_VERSION_3_0/profile/{mId}", encryptMId)
                            .headers(getHeaders)
        )
                .andExpect(MockMvcResultMatchers.status().isOk)
                .andDo(MockMvcResultHandlers.print())
                .checkData("moveHallOfFameMessage", UserConstant.UserProfileSnsInfo.moveHallOfFameMessage)
                .checkData("user.myRankingMessage", UserConstant.UserSns.rankingMessage)
                .checkData("user.reviewMessage", UserConstant.UserSns.reviewMessage)
                .checkData("user.helpfulMessage", UserConstant.UserSns.helpfulMessage)
                .checkData("user.profileImageUri",
                           ReviewUtil.getRoutedProfileImageUrl("30/202001/15/jhwdopvvqhn0kwf0.jpg", 1))
                .checkData("user.userName", "소니아")
                .checkData("user.userRanking", "1,000+")
                .checkData("user.helpfulCount", 1)
                .checkData("reviews.reviewCount", 5)
                .checkSize("reviews.userReviews", 5)
                .checkData("reviews.userReviews[0].thumbnailUri",
                           "https://internal.example.com/wmp-product/8/350/399543508/399543508_small.jpg")
                .checkData("reviews.userReviews[0].satisfaction", 5)
                .checkData("reviews.userReviews[0].reviewContent", "싸게 잘 샀어요 쟁여두고 먹기 좋아요")
                .checkData("reviews.userReviews[0].isWishlist", true)
                .checkData("reviewReportType[0].key", "ABUSE")
                .checkData("reviewReportType[0].value", "욕설 또는 비방")
                .checkData("reviewReportType[1].key", "ADVERTISE")
                .checkData("reviewReportType[1].value", "부적절한 홍보, 광고")
                .checkData("reviewReportType[2].key", "SEXUAL")
                .checkData("reviewReportType[2].value", "음란성 및 청소년에게 부적합한 내용")
                .checkData("reviewReportType[3].key", "COPYRIGHT")
                .checkData("reviewReportType[3].value", "저작권 침해 및 기타 사유")
    }

    @Test
    fun `GET) UserReviewList, PathVariable 로 mId 가 없을 경우`() {
        tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo.apply {
            mId = 73742548
        })
        setBasicProdInfoFromReview(73742548)
        setWishlistFromMIdAndProductNo(73742548, 397769510)

        mvc.perform(MockMvcRequestBuilders.get("$prefix/$API_VERSION_3_0/review")
                            .headers(getHeaders)
        )
                .andExpect(MockMvcResultMatchers.status().isOk)
                .andDo(MockMvcResultHandlers.print())

                .andExpect(MockMvcResultMatchers.jsonPath("$.data.reviews.reviewCount", Matchers.`is`(5)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.reviews.userReviews",
                                                          Matchers.hasSize<Int>(5)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.reviews.userReviews[0].thumbnailUri",
                                                          Matchers.`is`("https://internal.example.com/wmp-product/2/486/465144862/465144862_small.jpg")))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.reviews.userReviews[0].satisfaction",
                                                          Matchers.`is`(3)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.reviews.userReviews[0].reviewContent",
                                                          Matchers.`is`("옷이 작네요..마른분들에게 맞겟어요..질감은 나쁘지않아요 가격이 저렴한거 생각하면^^")))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.reviews.userReviews[0].isWishlist",
                                                          Matchers.`is`(false)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.reviews.userReviews[1].thumbnailUri",
                                                          Matchers.`is`("https://internal.example.com/wmp-product/0/951/397769510/397769510_small.jpg")))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.reviews.userReviews[1].satisfaction",
                                                          Matchers.`is`(5)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.reviews.userReviews[1].reviewContent",
                                                          Matchers.`is`("가정집에서 초는 직접 불키우는 거 아니라는 말 듣규 원래 사려고 알아보는 중에 리퍼특가 떠서 9900원에 저렴하게 샀습니다. 다른 딜에 양초1개 포함에 12900원도 있었는데 집에 양초가 넉넉하여 이거 샀어요. 배송하루만에 왔어요. 상품상태도 리퍼인줄 모르겠어요. 딱히 거슬리는 부분 없이 동작 잘 되네요. 감사합니당")))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.reviews.userReviews[1].isWishlist",
                                                          Matchers.`is`(true)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.reviews.userReviews[2].thumbnailUri",
                                                          Matchers.`is`("https://internal.example.com/wmp-product/1/474/100364741/100364741_small.jpg")))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.reviews.userReviews[2].satisfaction",
                                                          Matchers.`is`(1)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.reviews.userReviews[2].reviewContent",
                                                          Matchers.`is`("배추김치가 맛있어서 같이 구매햇는데 실망이네요~고추장에 버무린거 같아요~색깔도 허옇게 보기에도 맛이 없어보여요~")))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.reviews.userReviews[2].isWishlist",
                                                          Matchers.`is`(false)))
    }

    @Test
    fun `GET) UserReviewList, PathVariable 로 mId 가 있을 경우`() {
        tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo.apply {
            mId = 73742549
        })
        setBasicProdInfoFromReview(73742549)
        setWishlistFromMIdAndProductNo(73742548, 399543508)
        setWishlistFromMIdAndProductNo(73742548, 350494642)

        mvc.perform(MockMvcRequestBuilders.get("$prefix/$API_VERSION_3_0/review/{mId}", encryptMId)
                            .headers(getHeaders)
        )
                .andExpect(MockMvcResultMatchers.status().isOk)
                .andDo(MockMvcResultHandlers.print())

                .andExpect(MockMvcResultMatchers.jsonPath("$.data.reviews.reviewCount", Matchers.`is`(5)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.reviews.userReviews",
                                                          Matchers.hasSize<Int>(5)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.reviews.userReviews[0].thumbnailUri",
                                                          Matchers.`is`("https://internal.example.com/wmp-product/8/350/399543508/399543508_small.jpg")))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.reviews.userReviews[0].satisfaction",
                                                          Matchers.`is`(5)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.reviews.userReviews[0].reviewContent",
                                                          Matchers.`is`("싸게 잘 샀어요 쟁여두고 먹기 좋아요")))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.reviews.userReviews[0].isWishlist",
                                                          Matchers.`is`(true)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.reviews.userReviews[1].thumbnailUri",
                                                          Matchers.`is`("https://internal.example.com/wmp-product/0/071/102860710/102860710_small.jpg")))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.reviews.userReviews[1].satisfaction",
                                                          Matchers.`is`(5)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.reviews.userReviews[1].reviewContent",
                                                          Matchers.`is`("후기 보고 기대 많이 했는데 제 입엔 많이 달고 평범한 맛이네요ㅎㅎ 처음엔 좀 실망해서 한 열흘 안 먹다가 아까워서 한번씩 꺼내 먹는데 점점 적응 되긴 합니다. 초코 앞에서 망설여 본 적은 처음이었어요ㅋㅋ 애들은 진짜 좋아하겠네요.  몇 알씩 먹고 넣어두기 좋아요. 부드러운 킷캣 느낌. 포장은 깨진 곳 없이 잘 왔었어요.")))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.reviews.userReviews[1].isWishlist",
                                                          Matchers.`is`(false)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.reviews.userReviews[2].thumbnailUri",
                                                          Matchers.`is`("https://internal.example.com/wmp-product/2/464/350494642/350494642_small.jpg")))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.reviews.userReviews[2].satisfaction",
                                                          Matchers.`is`(5)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.reviews.userReviews[2].reviewContent",
                                                          Matchers.`is`("내의 안쪽이 기모라 따뜻하고 색상도 아주 만족합니다")))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.reviews.userReviews[2].isWishlist",
                                                          Matchers.`is`(true)))
    }

    @Test
    fun `GET) UserReviewList,  lastReviewSeq 가 있을 경우`() {
        tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo.apply {
            mId = 73742549
        })
        setBasicProdInfoFromReview(73742549)
        setWishlistFromMIdAndProductNo(73742548, 362562889)

        mvc.perform(MockMvcRequestBuilders.get("$prefix/$API_VERSION_3_0/review/{mId}", encryptMId)
                            .headers(getHeaders)
                            .param("lastReviewSeq", UserTestData.tbReviews[9].reviewSeq!!.toString())
        )
                .andExpect(MockMvcResultMatchers.status().isOk)
                .andDo(MockMvcResultHandlers.print())

                .andExpect(MockMvcResultMatchers.jsonPath("$.data.reviews.reviewCount", Matchers.`is`(5)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.reviews.userReviews",
                                                          Matchers.hasSize<Int>(4)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.reviews.userReviews[0].thumbnailUri",
                                                          Matchers.`is`("https://internal.example.com/wmp-product/0/071/102860710/102860710_small.jpg")))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.reviews.userReviews[0].satisfaction",
                                                          Matchers.`is`(5)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.reviews.userReviews[0].reviewContent",
                                                          Matchers.`is`("후기 보고 기대 많이 했는데 제 입엔 많이 달고 평범한 맛이네요ㅎㅎ 처음엔 좀 실망해서 한 열흘 안 먹다가 아까워서 한번씩 꺼내 먹는데 점점 적응 되긴 합니다. 초코 앞에서 망설여 본 적은 처음이었어요ㅋㅋ 애들은 진짜 좋아하겠네요.  몇 알씩 먹고 넣어두기 좋아요. 부드러운 킷캣 느낌. 포장은 깨진 곳 없이 잘 왔었어요.")))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.reviews.userReviews[0].isWishlist",
                                                          Matchers.`is`(false)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.reviews.userReviews[1].thumbnailUri",
                                                          Matchers.`is`("https://internal.example.com/wmp-product/2/464/350494642/350494642_small.jpg")))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.reviews.userReviews[1].satisfaction",
                                                          Matchers.`is`(5)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.reviews.userReviews[1].reviewContent",
                                                          Matchers.`is`("내의 안쪽이 기모라 따뜻하고 색상도 아주 만족합니다")))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.reviews.userReviews[1].isWishlist",
                                                          Matchers.`is`(false)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.reviews.userReviews[2].thumbnailUri",
                                                          Matchers.`is`("https://internal.example.com/wmp-product/9/288/362562889/362562889_small.jpg")))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.reviews.userReviews[2].satisfaction",
                                                          Matchers.`is`(5)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.reviews.userReviews[2].reviewContent",
                                                          Matchers.`is`("좋아요 배송도 상품도")))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.reviews.userReviews[2].isWishlist",
                                                          Matchers.`is`(true)))
    }

    @Test
    fun `GET) UserReviewList,  limit  있을 경우`() {
        tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo.apply {
            mId = 73742549
        })

        setBasicProdInfoFromReview(73742549)
        setWishlistFromMIdAndProductNo(73742548, 399543508)

        mvc.perform(MockMvcRequestBuilders.get("$prefix/$API_VERSION_3_0/review/{mId}", encryptMId)
                            .headers(getHeaders)
                            .param("limit", "2")
        )
                .andExpect(MockMvcResultMatchers.status().isOk)
                .andDo(MockMvcResultHandlers.print())

                .andExpect(MockMvcResultMatchers.jsonPath("$.data.reviews.reviewCount", Matchers.`is`(5)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.reviews.userReviews",
                                                          Matchers.hasSize<Int>(2)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.reviews.userReviews[0].thumbnailUri",
                                                          Matchers.`is`("https://internal.example.com/wmp-product/8/350/399543508/399543508_small.jpg")))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.reviews.userReviews[0].satisfaction",
                                                          Matchers.`is`(5)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.reviews.userReviews[0].reviewContent",
                                                          Matchers.`is`("싸게 잘 샀어요 쟁여두고 먹기 좋아요")))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.reviews.userReviews[0].isWishlist",
                                                          Matchers.`is`(true)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.reviews.userReviews[1].thumbnailUri",
                                                          Matchers.`is`("https://internal.example.com/wmp-product/0/071/102860710/102860710_small.jpg")))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.reviews.userReviews[1].satisfaction",
                                                          Matchers.`is`(5)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.reviews.userReviews[1].reviewContent",
                                                          Matchers.`is`("후기 보고 기대 많이 했는데 제 입엔 많이 달고 평범한 맛이네요ㅎㅎ 처음엔 좀 실망해서 한 열흘 안 먹다가 아까워서 한번씩 꺼내 먹는데 점점 적응 되긴 합니다. 초코 앞에서 망설여 본 적은 처음이었어요ㅋㅋ 애들은 진짜 좋아하겠네요.  몇 알씩 먹고 넣어두기 좋아요. 부드러운 킷캣 느낌. 포장은 깨진 곳 없이 잘 왔었어요.")))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.reviews.userReviews[1].isWishlist",
                                                          Matchers.`is`(false)))
    }

    @Category(TestV4::class)
    @Test
    fun `PUT) UserProfile - 프로필 공개 여부를 변경한다`() {
        val isProfileAccessible = false

        val tbUser = getTbUser.apply {
            this.profileImageUri = profileImageUri
            this.nickname = nickname
            this.profileAccessibleYn = YnFlag.Const.N
            tbUserRepository.save(this)
        }

        tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo.apply {
            mId = tbUser.mId
        })

        mvc.perform(MockMvcRequestBuilders.put("$prefix/$API_VERSION_3_0/profile/accessibility/modify")
                            .headers(getHeaders(tbUser.mId))
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(
                                    UserProfileAccessRequest(
                                            isProfileAccessible = isProfileAccessible
                                    )
                            )))
                .andDo(MockMvcResultHandlers.print())
                .checkData("isSuccess", true)

        tbUserRepository.findByMId(tbUser.mId)!!.also {
            assertEquals(YnFlag.Const.N, it.profileAccessibleYn)
        }
    }

    @Test
    fun `PUT) UserProfile - 아무것도 변경하지 않으면 업데이트하지 않는다`() {
        val profileImageUri = "http://test.com/profile/test.jpg"
        val nickname = "임의"
        val changeDate = "2011-01-01 00:00:00".toDate()

        val tbUser = getTbUser.apply {
            this.profileImageUri = profileImageUri
            this.nickname = nickname
            this.chgDt = changeDate
            tbUserRepository.save(this)
        }

        tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo.apply {
            mId = tbUser.mId
        })

        mvc.perform(MockMvcRequestBuilders.put("$prefix/$API_VERSION_3_0/profile/modify")
                            .headers(getHeaders(tbUser.mId))
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(
                                    UserSnsRequest(
                                            profileImageUri = profileImageUri,
                                            nickname = nickname
                                    )
                            )))
                .andExpect(MockMvcResultMatchers.status().isOk)
                .andDo(MockMvcResultHandlers.print())
                .checkData("isSuccess", true)

        tbUserRepository.findByMId(tbUser.mId)!!.also {
            assertEquals(profileImageUri, it.profileImageUri)
            assertEquals(changeDate, it.chgDt)
        }
    }

    @Test
    fun `PUT) UserProfile - 프로필 이미지만 변경한다`() {
        val profileImageUri = "http://test.com/profile/test.jpg"
        val changeProfileImageUri = "http://test.com/profile/test_change.jpg"
        val changeDate = "2011-01-01 00:00:00".toDate()

        val tbUser = getTbUser.apply {
            this.profileImageUri = profileImageUri
            this.useNicknameYn = YnFlag.Const.N
            this.chgDt = changeDate
            tbUserRepository.save(this)
        }

        tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo.apply {
            mId = tbUser.mId
        })

        mvc.perform(MockMvcRequestBuilders.put("$prefix/$API_VERSION_3_0/profile/modify")
                            .headers(getHeaders(tbUser.mId))
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(
                                    UserSnsRequest(
                                            profileImageUri = changeProfileImageUri
                                    )
                            )))
                .andExpect(MockMvcResultMatchers.status().isOk)
                .andDo(MockMvcResultHandlers.print())
                .checkData("isSuccess", true)
                .checkData("userName", "리뷰리뷰")

        tbUserRepository.findByMId(tbUser.mId)!!.also {
            assertEquals(changeProfileImageUri, it.profileImageUri)
            assertNotEquals(changeDate, it.chgDt)
        }
    }

    @Test
    fun `PUT) UserProfile - 수정할 프로필, 닉네임 중 하나라도 입력받지 않으면 에러가 발생해야 한다`() {
        val profileImageUri = "http://test.com/profile/test.jpg"
        val changeDate = "2011-01-01 00:00:00".toDate()

        val tbUser = getTbUser.apply {
            this.profileImageUri = profileImageUri
            this.useNicknameYn = YnFlag.Const.Y
            this.nickname = "실명"
            this.chgDt = changeDate
            tbUserRepository.save(this)
        }

        tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo.apply {
            mId = tbUser.mId
        })

        ResponseCode.HAVE_NOT_REQUIRE_PARAMETER.also {
            mvc.perform(MockMvcRequestBuilders.put("$prefix/$API_VERSION_3_0/profile/modify")
                                .headers(getHeaders(tbUser.mId))
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(UserSnsRequest())))
                    .andDo(MockMvcResultHandlers.print())
                    .checkError(it, "필수값이 빠져 있습니다.")
        }
    }

    @Test
    fun `PUT) UserProfile - 닉네임 변경`() {
        val profileImageUri = "http://test.com/profile/test.jpg"
        val changeDate = "2011-01-01 00:00:00".toDate()

        val tbUser = getTbUser.apply {
            this.profileImageUri = profileImageUri
            this.nickname = "실명"
            this.chgDt = changeDate
            tbUserRepository.save(this)
        }

        tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo.apply {
            mId = tbUser.mId
        })

        ResponseCode.HAVE_NOT_REQUIRE_PARAMETER.also {
            mvc.perform(MockMvcRequestBuilders.put("$prefix/$API_VERSION_3_0/profile/modify")
                                .headers(getHeaders(tbUser.mId))
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(
                                        UserSnsRequest(
                                                nickname = "닉네임"
                                        )
                                )))
                    .andExpect(MockMvcResultMatchers.status().isOk)
                    .andDo(MockMvcResultHandlers.print())
                    .checkData("isSuccess", true)
        }

        tbUserRepository.findByMId(tbUser.mId)!!.also {
            assertEquals(profileImageUri, it.profileImageUri)
            assertEquals("닉네임", it.nickname)
            assertNotEquals(changeDate, it.chgDt)
        }
    }

    @Category(TestV4::class)
    @Test
    fun `GET) UserWritableProductList, 헤더에 mId 없을 경우`() {
        ResponseCode.REQUIRE_LOGIN.also {
            mvc.perform(MockMvcRequestBuilders.get("$prefix/$API_VERSION_3_0/product/writable"))
                    .andDo(MockMvcResultHandlers.print())
                    .checkError(it)
        }
    }

    @Category(TestV4::class)
    @Test
    fun `GET) UserWritableProductList,  lastOrderSeq, limit 이 없을 경우`() {
        setBasicProdInfoFromProduct(73742548)

        mvc.perform(MockMvcRequestBuilders.get("$prefix/$API_VERSION_3_0/product/writable")
                            .headers(getHeaders)
                            .param("startDate", "2020-01-01")
                            .param("endDate", "2021-01-31")
        )
                .andExpect(MockMvcResultMatchers.status().isOk)
                .andDo(MockMvcResultHandlers.print())
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.writableReviews.writableCount", Matchers.`is`(5)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.writableReviews.userWritableProducts",
                                                          Matchers.hasSize<Int>(5)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.writableReviews.userWritableProducts[0].orderNo",
                                                          Matchers.`is`(190397)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.writableReviews.userWritableProducts[0].productNo",
                                                          Matchers.`is`(100075000)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.writableReviews.userWritableProducts[0].optionNo",
                                                          Matchers.`is`(3663372)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.writableReviews.userWritableProducts[0].orderOptionNo",
                                                          Matchers.`is`(64532)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.writableReviews.userWritableProducts[0].thumbnailUri",
                                                          Matchers.`is`("https://internal.example.com/wmp-product/0/500/100075000/100075000_small.jpg")))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.writableReviews.userWritableProducts[0].productName",
                                                          Matchers.`is`("[test] 상품3")))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.writableReviews.userWritableProducts[0].paymentDate",
                                                          Matchers.`is`("2020.01.22")))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.writableReviews.userWritableProducts[1].orderNo",
                                                          Matchers.`is`(190396)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.writableReviews.userWritableProducts[1].productNo",
                                                          Matchers.`is`(100017825)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.writableReviews.userWritableProducts[1].optionNo",
                                                          Matchers.`is`(3472981)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.writableReviews.userWritableProducts[1].thumbnailUri",
                                                          Matchers.`is`("https://internal.example.com/wmp-product/5/782/100017825/100017825_small.jpg")))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.writableReviews.userWritableProducts[1].productName",
                                                          Matchers.`is`("[TEST]출고일미정 상품4")))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.writableReviews.userWritableProducts[1].paymentDate",
                                                          Matchers.`is`("2020.01.22")))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.writableReviews.userWritableProducts[2].orderNo",
                                                          Matchers.`is`(190395)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.writableReviews.userWritableProducts[2].productNo",
                                                          Matchers.`is`(100018396)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.writableReviews.userWritableProducts[2].optionNo",
                                                          Matchers.`is`(3476630)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.writableReviews.userWritableProducts[2].thumbnailUri",
                                                          Matchers.`is`("https://internal.example.com/wmp-product/6/839/100018396/100018396_small.jpg")))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.writableReviews.userWritableProducts[2].productName",
                                                          Matchers.`is`("[TEST/머핀] 아침식사대용 / 맛있는머핀")))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.writableReviews.userWritableProducts[2].paymentDate",
                                                          Matchers.`is`("2020.01.22")))
    }

    @Category(TestV4::class)
    @Test
    fun `GET) UserWritableProductList, 검색 기간이 없으면 기본값으로 3개월 간의 상품을 조회해야 한다`() {
        setBasicProdInfoFromProduct(73742548)
        setOrderShippingInfoOrderDt()

        val testDate = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy.MM.dd"))

        mvc.perform(MockMvcRequestBuilders.get("$prefix/$API_VERSION_3_0/product/writable")
                            .headers(getHeaders)
        )
                .andExpect(MockMvcResultMatchers.status().isOk)
                .andDo(MockMvcResultHandlers.print())
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.writableReviews.writableCount", Matchers.`is`(5)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.writableReviews.userWritableProducts",
                                                          Matchers.hasSize<Int>(5)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.writableReviews.userWritableProducts[0].orderNo",
                                                          Matchers.`is`(190397)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.writableReviews.userWritableProducts[0].productNo",
                                                          Matchers.`is`(100075000)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.writableReviews.userWritableProducts[0].optionNo",
                                                          Matchers.`is`(3663372)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.writableReviews.userWritableProducts[0].orderOptionNo",
                                                          Matchers.`is`(64532)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.writableReviews.userWritableProducts[0].thumbnailUri",
                                                          Matchers.`is`("https://internal.example.com/wmp-product/0/500/100075000/100075000_small.jpg")))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.writableReviews.userWritableProducts[0].productName",
                                                          Matchers.`is`("[test] 상품3")))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.writableReviews.userWritableProducts[0].paymentDate",
                                                          Matchers.`is`(testDate)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.writableReviews.userWritableProducts[1].orderNo",
                                                          Matchers.`is`(190396)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.writableReviews.userWritableProducts[1].productNo",
                                                          Matchers.`is`(100017825)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.writableReviews.userWritableProducts[1].optionNo",
                                                          Matchers.`is`(3472981)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.writableReviews.userWritableProducts[1].thumbnailUri",
                                                          Matchers.`is`("https://internal.example.com/wmp-product/5/782/100017825/100017825_small.jpg")))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.writableReviews.userWritableProducts[1].productName",
                                                          Matchers.`is`("[TEST]출고일미정 상품4")))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.writableReviews.userWritableProducts[1].paymentDate",
                                                          Matchers.`is`(testDate)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.writableReviews.userWritableProducts[2].orderNo",
                                                          Matchers.`is`(190395)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.writableReviews.userWritableProducts[2].productNo",
                                                          Matchers.`is`(100018396)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.writableReviews.userWritableProducts[2].optionNo",
                                                          Matchers.`is`(3476630)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.writableReviews.userWritableProducts[2].thumbnailUri",
                                                          Matchers.`is`("https://internal.example.com/wmp-product/6/839/100018396/100018396_small.jpg")))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.writableReviews.userWritableProducts[2].productName",
                                                          Matchers.`is`("[TEST/머핀] 아침식사대용 / 맛있는머핀")))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.writableReviews.userWritableProducts[2].paymentDate",
                                                          Matchers.`is`(testDate)))
    }

    @Category(TestV4::class)
    @Test
    fun `GET) UserWritableProductList,  lastOrderSeq 가 있을 경우`() {
        tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo.apply {
            mId = 73742548
        })
        setBasicProdInfoFromProduct(73742548)

        mvc.perform(MockMvcRequestBuilders.get("$prefix/$API_VERSION_3_0/product/writable")
                            .headers(getHeaders)
                            .param("lastOrderOptionNo", "64532")
                            .param("startDate", "2020-01-01")
                            .param("endDate", "2021-01-31")
        )
                .andExpect(MockMvcResultMatchers.status().isOk)
                .andDo(MockMvcResultHandlers.print())
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.writableReviews.writableCount", Matchers.`is`(5)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.writableReviews.userWritableProducts",
                                                          Matchers.hasSize<Int>(4)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.writableReviews.userWritableProducts[0].orderNo",
                                                          Matchers.`is`(190396)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.writableReviews.userWritableProducts[0].productNo",
                                                          Matchers.`is`(100017825)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.writableReviews.userWritableProducts[0].optionNo",
                                                          Matchers.`is`(3472981)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.writableReviews.userWritableProducts[0].thumbnailUri",
                                                          Matchers.`is`("https://internal.example.com/wmp-product/5/782/100017825/100017825_small.jpg")))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.writableReviews.userWritableProducts[0].productName",
                                                          Matchers.`is`("[TEST]출고일미정 상품4")))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.writableReviews.userWritableProducts[0].paymentDate",
                                                          Matchers.`is`("2020.01.22")))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.writableReviews.userWritableProducts[1].orderNo",
                                                          Matchers.`is`(190395)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.writableReviews.userWritableProducts[1].productNo",
                                                          Matchers.`is`(100018396)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.writableReviews.userWritableProducts[1].optionNo",
                                                          Matchers.`is`(3476630)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.writableReviews.userWritableProducts[1].thumbnailUri",
                                                          Matchers.`is`("https://internal.example.com/wmp-product/6/839/100018396/100018396_small.jpg")))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.writableReviews.userWritableProducts[1].productName",
                                                          Matchers.`is`("[TEST/머핀] 아침식사대용 / 맛있는머핀")))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.writableReviews.userWritableProducts[1].paymentDate",
                                                          Matchers.`is`("2020.01.22")))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.writableReviews.userWritableProducts[2].orderNo",
                                                          Matchers.`is`(190394)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.writableReviews.userWritableProducts[2].productNo",
                                                          Matchers.`is`(100017825)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.writableReviews.userWritableProducts[2].optionNo",
                                                          Matchers.`is`(3472981)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.writableReviews.userWritableProducts[2].thumbnailUri",
                                                          Matchers.`is`("https://internal.example.com/wmp-product/5/782/100017825/100017825_small.jpg")))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.writableReviews.userWritableProducts[2].productName",
                                                          Matchers.`is`("[TEST]출고일미정 상품4")))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.writableReviews.userWritableProducts[2].paymentDate",
                                                          Matchers.`is`("2020.01.22")))
    }

    @Category(TestV4::class)
    @Test
    fun `GET) UserWritableProductList,  limit 이 있을 경우`() {
        setBasicProdInfoFromProduct(73742548)

        mvc.perform(MockMvcRequestBuilders.get("$prefix/$API_VERSION_3_0/product/writable")
                            .headers(getHeaders)
                            .param("limit", "2")
                            .param("startDate", "2020-01-01")
                            .param("endDate", "2021-01-31")
        )
                .andExpect(MockMvcResultMatchers.status().isOk)
                .andDo(MockMvcResultHandlers.print())
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.writableReviews.writableCount", Matchers.`is`(5)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.writableReviews.userWritableProducts",
                                                          Matchers.hasSize<Int>(2)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.writableReviews.userWritableProducts[0].orderNo",
                                                          Matchers.`is`(190397)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.writableReviews.userWritableProducts[0].productNo",
                                                          Matchers.`is`(100075000)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.writableReviews.userWritableProducts[0].optionNo",
                                                          Matchers.`is`(3663372)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.writableReviews.userWritableProducts[0].thumbnailUri",
                                                          Matchers.`is`("https://internal.example.com/wmp-product/0/500/100075000/100075000_small.jpg")))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.writableReviews.userWritableProducts[0].productName",
                                                          Matchers.`is`("[test] 상품3")))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.writableReviews.userWritableProducts[0].paymentDate",
                                                          Matchers.`is`("2020.01.22")))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.writableReviews.userWritableProducts[1].orderNo",
                                                          Matchers.`is`(190396)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.writableReviews.userWritableProducts[1].productNo",
                                                          Matchers.`is`(100017825)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.writableReviews.userWritableProducts[1].optionNo",
                                                          Matchers.`is`(3472981)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.writableReviews.userWritableProducts[1].thumbnailUri",
                                                          Matchers.`is`("https://internal.example.com/wmp-product/5/782/100017825/100017825_small.jpg")))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.writableReviews.userWritableProducts[1].productName",
                                                          Matchers.`is`("[TEST]출고일미정 상품4")))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.writableReviews.userWritableProducts[1].paymentDate",
                                                          Matchers.`is`("2020.01.22")))
    }

    @Category(TestV4::class)
    @Test
    fun `GET) UserWritableProductList,  검색기간에 따라 결과가 달라야 한다`() {
        setBasicProdInfoFromProduct(73742548)

        mvc.perform(MockMvcRequestBuilders.get("$prefix/$API_VERSION_3_0/product/writable")
                            .headers(getHeaders)
                            .param("limit", "2")
                            .param("startDate", "2020-01-01")
                            .param("endDate", "2021-01-31")
        )
                .andExpect(MockMvcResultMatchers.status().isOk)
                .andDo(MockMvcResultHandlers.print())
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.writableReviews.writableCount", Matchers.`is`(5)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.writableReviews.userWritableProducts",
                                                          Matchers.hasSize<Int>(2)))

        mvc.perform(MockMvcRequestBuilders.get("$prefix/$API_VERSION_3_0/product/writable")
                            .headers(getHeaders)
                            .param("limit", "2")
                            .param("startDate", "2020-07-01")
                            .param("endDate", "2021-01-31")
        )
                .andExpect(MockMvcResultMatchers.status().isOk)
                .andDo(MockMvcResultHandlers.print())
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.writableReviews.writableCount", Matchers.`is`(0)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.writableReviews.userWritableProducts",
                                                          Matchers.hasSize<Int>(0)))
    }

    @Category(TestV4::class)
    @Test
    fun `GET) UserWritableProductList,  검색기간은 1년을 넘을 수 없다`() {
        setBasicProdInfoFromProduct(73742548)

        ResponseCode.NOT_VALID_RANGE.also {
            mvc.perform(MockMvcRequestBuilders.get("$prefix/$API_VERSION_3_0/product/writable")
                                .headers(getHeaders)
                                .param("startDate", "2020-01-01")
                                .param("endDate", "2021-03-31")
            )
                    .andDo(MockMvcResultHandlers.print())
                    .checkError(it)
        }
    }

    @Test
    fun `GET) UserProfileInfo, 전체 카테고리의 모아보기 리뷰가 조회 되어야 한다`() {
        setCategories()

        val tbUser = getTbUser.apply {
            this.mId = 11111
            tbUserRepository.save(this)
        }
        tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo.apply {
            mId = tbUser.mId
        })

        val productNo = 100017825.toBigInteger()
        val tbReview = categoryTestUtil.saveCategoryReview(11111, "abcdefg12345",
                                                           productNo, 64528.toBigInteger())
        categoryTestUtil.saveProductCategory(productNo, 1111)

        mvc.perform(MockMvcRequestBuilders.get("$prefix/$API_VERSION_3_0/profile", ReviewCryptoUtil.encrypt(tbUser.mId))
                            .headers(getHeaders(tbUser.mId))
        )
                .andExpect(MockMvcResultMatchers.status().isOk)
                .andDo(MockMvcResultHandlers.print())
                .checkSize("categoryReviewInfo.categories", 3)
                .checkData("categoryReviewInfo.categories[0].gCateCd", 1111)
                .checkSize("categoryReviewInfo.categoryReviews", 1)
                .checkData("categoryReviewInfo.categoryReviews[0].reviewSeq", tbReview.reviewSeq!!.toInt())
    }

    @Test
    fun `GET) UserProfileInfo, 비공개로 설정된 프로필이고 내 프로필이 아니면 리뷰가 미노출되어야 한다`() {
        tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo.apply {
            mId = 73742549
        })
        val tbUser = getTbUser.apply {
            this.mId = 73742549
            this.profileAccessibleYn = YnFlag.Const.N

            tbUserRepository.save(this)
        }
        setBasicProdInfoFromReview(73742549)

        mvc.perform(MockMvcRequestBuilders.get("$prefix/$API_VERSION_3_0/profile/{mId}", encryptMId)
                            .headers(getHeaders)
        )
                .andExpect(MockMvcResultMatchers.status().isOk)
                .andDo(MockMvcResultHandlers.print())
                .checkData("moveHallOfFameMessage", UserConstant.UserProfileSnsInfo.moveHallOfFameMessage)
                .checkData("user.myRankingMessage", UserConstant.UserSns.rankingMessage)
                .checkData("user.reviewMessage", UserConstant.UserSns.reviewMessage)
                .checkData("user.helpfulMessage", UserConstant.UserSns.helpfulMessage)
                .checkData("user.profileImageUri",
                           ReviewUtil.getRoutedProfileImageUrl("test.jpg", 1))
                .checkData("user.userName", "리뷰리뷰")
                .checkData("user.userRanking", "1,000+")
                .checkData("user.helpfulCount", 1)
                .checkData("reviews.reviewCount", 5)
                .checkSize("reviews.userReviews", 0)
                .checkData("reviewReportType[0].key", "ABUSE")
                .checkData("reviewReportType[0].value", "욕설 또는 비방")
                .checkData("reviewReportType[1].key", "ADVERTISE")
                .checkData("reviewReportType[1].value", "부적절한 홍보, 광고")
                .checkData("reviewReportType[2].key", "SEXUAL")
                .checkData("reviewReportType[2].value", "음란성 및 청소년에게 부적합한 내용")
                .checkData("reviewReportType[3].key", "COPYRIGHT")
                .checkData("reviewReportType[3].value", "저작권 침해 및 기타 사유")
    }

    @Test
    fun `GET) UserProfileInfo, 사용자가 차단한 리뷰어의 프로필을 조회하면 리뷰가 미노출되어야 한다`() {
        val tbUser = getTbUser.apply {
            this.mId = 73742549

            tbUserRepository.save(this)
        }
        tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo.apply {
            mId = tbUser.mId
        })
        setBasicProdInfoFromReview(tbUser.mId)
        tbUserBanRepository.save(getTbUserBan.apply {
            bannedMId = tbUser.mId
        })

        mvc.perform(MockMvcRequestBuilders.get("$prefix/$API_VERSION_3_0/profile/{mId}", encryptMId)
                            .headers(getHeaders)
        )
                .andExpect(MockMvcResultMatchers.status().isOk)
                .andDo(MockMvcResultHandlers.print())
                .checkData("moveHallOfFameMessage", UserConstant.UserProfileSnsInfo.moveHallOfFameMessage)
                .checkData("user.myRankingMessage", UserConstant.UserSns.rankingMessage)
                .checkData("user.reviewMessage", UserConstant.UserSns.reviewMessage)
                .checkData("user.helpfulMessage", UserConstant.UserSns.helpfulMessage)
                .checkData("user.isBanned", true)
                .checkData("user.profileImageUri",
                           ReviewUtil.getRoutedProfileImageUrl("test.jpg", 1))
                .checkData("user.userName", "리뷰리뷰")
                .checkData("user.userRanking", "1,000+")
                .checkData("user.helpfulCount", 1)
                .checkData("reviews.reviewCount", 5)
                .checkSize("reviews.userReviews", 0)
    }

    @Test
    fun `GET) UserProfileInfo, 본인 리뷰를 조회한 경우 isMine이 true가 되어야 한다`() {
        val tbUser = getTbUser.apply {
            this.mId = 73742548

            tbUserRepository.save(this)
        }
        tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo.apply {
            mId = tbUser.mId
        })
        setBasicProdInfoFromReview(tbUser.mId)

        val encryptMId = ReviewCryptoUtil.encrypt(73742548)

        mvc.perform(MockMvcRequestBuilders.get("$prefix/$API_VERSION_3_0/profile/{mId}", encryptMId)
                            .headers(getHeaders)
        )
                .andExpect(MockMvcResultMatchers.status().isOk)
                .andDo(MockMvcResultHandlers.print())
                .checkData("isMine", true)
                .checkData("user.myRankingMessage", UserConstant.UserSns.myRankingMessage)
                .checkData("user.reviewMessage", UserConstant.UserSns.reviewMessage)
                .checkData("user.helpfulMessage", UserConstant.UserSns.helpfulMessage)
                .checkData("user.profileImageUri",
                           ReviewUtil.getRoutedProfileImageUrl("test.jpg", 1))
                .checkData("user.userName", "리뷰리뷰")
                .checkData("reviews.reviewCount", 5)
                .checkSize("reviews.userReviews", 5)
                .checkData("reviews.userReviews[0].isMine", true)
    }

    @Test
    fun `GET) UserReviewList, 사용자가 차단한 리뷰어의 리뷰를 조회하면 리뷰가 미노출되어야 한다`() {
        tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo.apply {
            mId = 73742549
        })
        setBasicProdInfoFromReview(73742549)
        tbUserBanRepository.save(getTbUserBan.apply {
            bannedMId = 73742549
        })

        mvc.perform(MockMvcRequestBuilders.get("$prefix/$API_VERSION_3_0/review/{mId}", encryptMId)
                            .headers(getHeaders)
        )
                .andExpect(MockMvcResultMatchers.status().isOk)
                .andDo(MockMvcResultHandlers.print())
                .checkData("reviews.reviewCount", 5)
                .checkSize("reviews.userReviews", 0)
    }
}