package com.wemakeprice.review.api.app

import com.fasterxml.jackson.databind.ObjectMapper
import com.wemakeprice.green.web.client.header.WmpHeaderKey
import com.wemakeprice.review.AppClock
import com.wemakeprice.review.DefaultObjectCreator
import com.wemakeprice.review.DefaultObjectCreator.getTbReviewAttachFile
import com.wemakeprice.review.DefaultObjectCreator.getTbViewBasicMemberInfo
import com.wemakeprice.review.DefaultObjectCreator.getTbViewBasicProdInfo
import com.wemakeprice.review.abstracts.*
import com.wemakeprice.review.api.user.UserTestData
import com.wemakeprice.review.api.user.constant.UserConstant
import com.wemakeprice.review.api.user.dto.UserRequest
import com.wemakeprice.review.common.ReviewUtil
import com.wemakeprice.review.common.dto.badge.RealNameBadge
import com.wemakeprice.review.core.ResponseCode
import com.wemakeprice.review.dao.wmp_review.repository.*
import com.wemakeprice.review.enums.YnFlag
import com.wemakeprice.review.lib.BadgeUtil
import com.wemakeprice.review.lib.DF_GENERAL_DATETIME_PATTERN
import com.wemakeprice.review.lib.ReviewCryptoUtil
import com.wemakeprice.review.lib.toDate
import org.hamcrest.Matchers
import org.junit.Before
import org.junit.Ignore
import org.junit.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.mock.mockito.MockBean
import org.springframework.http.HttpHeaders
import org.springframework.http.MediaType
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders
import org.springframework.test.web.servlet.result.MockMvcResultHandlers
import org.springframework.test.web.servlet.result.MockMvcResultMatchers
import java.time.Clock
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals

class AppUserControllerTest : ReviewControllerTestAbstract() {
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

    @MockBean
    @Autowired
    private lateinit var appClock: Clock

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

    private val validTestUserName = "%EB%A6%AC%EB%B7%B0%EB%A6%AC%EB%B7%B0"

    private val getTbUser
        get() = DefaultObjectCreator.getTbUser.apply {
            nickname = "리뷰리뷰"
            exposeNameYn = YnFlag.Const.N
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

    @Test
    fun `GET) ValidNickname - 닉네임 미입력`() {
        mvc.perform(MockMvcRequestBuilders.get("$prefix/valid")
                            .headers(getHeaders))
                .andDo(MockMvcResultHandlers.print())
                .checkError(ResponseCode.HAVE_NOT_REQUIRE_PARAMETER, "닉네임을 입력하세요.")

        mvc.perform(MockMvcRequestBuilders.get("$prefix/valid/")
                            .headers(getHeaders))
                .andDo(MockMvcResultHandlers.print())
                .checkError(ResponseCode.HAVE_NOT_REQUIRE_PARAMETER, "닉네임을 입력하세요.")
    }

    @Test
    fun `GET) ValidNickname - 헤더에 mId 없음`() {
        mvc.perform(MockMvcRequestBuilders.get("$prefix/valid/{nickname}", "$#@$validTestUserName"))
                .andDo(MockMvcResultHandlers.print())
                .checkError(ResponseCode.REQUIRE_LOGIN)
    }

    @Test
    fun `GET) ValidNickname - 닉네임에 특수문자 포함`() {
        mvc.perform(MockMvcRequestBuilders.get("$prefix/valid/{nickname}", "$#@$validTestUserName")
                            .headers(getHeaders))
                .andDo(MockMvcResultHandlers.print())
                .checkError(ResponseCode.NOT_AVAILABLE_SPECIAL_CHARACTER)
    }

    @Test
    fun `GET) ValidNickname - 닉네임이 6자보다 많음`() {
        mvc.perform(MockMvcRequestBuilders.get("$prefix/valid/{nickname}", "111$validTestUserName")
                            .headers(getHeaders))
                .andDo(MockMvcResultHandlers.print())
                .checkError(ResponseCode.NOT_VALID_RANGE, "")
    }

    @Test
    fun `GET) ValidNickname - 같은 닉네임이 있음`() {
        tbUserRepository.save(getTbUser)

        mvc.perform(MockMvcRequestBuilders.get("$prefix/valid/{nickname}", validTestUserName)
                            .headers(getHeaders))
                .andDo(MockMvcResultHandlers.print())
                .checkError(ResponseCode.EXIST_USER_NAME)
    }

    @Test
    fun `GET) ValidNickname - 닉네임 앞 뒤에 공백 제거 후 같은 닉네임이 있음`() {
        tbUserRepository.save(getTbUser)

        mvc.perform(MockMvcRequestBuilders.get("$prefix/valid/{nickname}", " $validTestUserName ")
                            .headers(getHeaders))
                .andDo(MockMvcResultHandlers.print())
                .checkError(ResponseCode.EXIST_USER_NAME)
    }

    @Test
    fun `GET) ValidNickname - 타인이 선점하고 실명을 사용중이라도 내가 사용할 수는 없다 `() {
        tbUserRepository.save(getTbUser.apply {
            exposeNameYn = YnFlag.Const.Y
        })

        mvc.perform(MockMvcRequestBuilders.get("$prefix/valid/{nickname}", validTestUserName)
                            .headers(getHeaders))
                .andDo(MockMvcResultHandlers.print())
                .checkError(ResponseCode.EXIST_USER_NAME)
    }

    @Test
    fun `GET) ValidNickname - 같은 닉네임이 본인일 경우는 통과`() {
        tbUserRepository.save(getTbUser.apply {
            mId = 73742548
        })

        mvc.perform(MockMvcRequestBuilders.get("$prefix/valid/{nickname}", validTestUserName)
                            .headers(getHeaders))
                .andDo(MockMvcResultHandlers.print())
                .andExpect(MockMvcResultMatchers.status().isOk)
                .checkData("isSuccess", true)
    }

    @Test
    fun `GET) ValidNickname - 닉네임 앞 뒤에 공백 제거 후 통과`() {
        mvc.perform(MockMvcRequestBuilders.get("$prefix/valid/{nickname}", " $validTestUserName ")
                            .headers(getHeaders))
                .andDo(MockMvcResultHandlers.print())
                .andExpect(MockMvcResultMatchers.status().isOk)
                .checkData("isSuccess", true)
    }

    @Test
    fun `GET) ValidNickname - 통과`() {
        mvc.perform(MockMvcRequestBuilders.get("$prefix/valid/{nickname}", validTestUserName)
                            .headers(getHeaders))
                .andDo(MockMvcResultHandlers.print())
                .andExpect(MockMvcResultMatchers.status().isOk)
                .checkData("isSuccess", true)
    }

    @Test
    fun `GET) UserProfileInfo, 헤더에 mId 없을 경우`() {
        ResponseCode.REQUIRE_LOGIN.also {
            mvc.perform(MockMvcRequestBuilders.get("$prefix/profile"))
                    .andDo(MockMvcResultHandlers.print())
                    .checkError(it)
        }
    }

    @Test
    fun `GET) UserProfileInfo, PathVariable 로 mId 가 없을 경우`() {
        AppClock.setUp(appClock, LocalDateTime.now().format(DateTimeFormatter.ofPattern(DF_GENERAL_DATETIME_PATTERN)))

        val reviewerMId = 73742548L

        tbViewBasicProdInfoRepository.saveAll(UserTestData.tbViewBasicProdInfos)
        tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo.apply {
            mId = reviewerMId
        })
        tbUserRepository.save(tbUserRepository.findByMId(reviewerMId)!!.apply {
            exposeNameYn = YnFlag.Const.N
        })
        setBasicProdInfoFromReview(reviewerMId)

        mvc.perform(MockMvcRequestBuilders.get("$prefix/profile/")
                            .headers(getHeaders)
        )
                .andExpect(MockMvcResultMatchers.status().isOk)
                .andDo(MockMvcResultHandlers.print())
                .checkData("user.myRankingMessage", UserConstant.User.myRankingMessage)
                .checkData("user.helpfulMessage", UserConstant.User.helpfulMessage)
                .checkData("user.profileImageUri",
                           ReviewUtil.getRoutedProfileImageUrl("30/202001/15/jhwdopvvqhn0kwf0.jpg", 1))
                .checkData("user.userName", "김소니아")
                .checkData("user.userRanking", "104")
                .checkData("user.userRankingVariance", 96)
                .checkData("user.helpfulCount", 0)
                .checkData("user.badge.sortedBadge[0].badgeName", "userRankingBadge")
                .checkData("user.badge.sortedBadge[0].type", "HTML")
                .checkData("user.badge.sortedBadge[0].uri",
                           BadgeUtil.getUserRankingBadgeType1(500)!!)
                .checkData("user.badge.sortedBadge[0].width", 110)
                .checkData("user.badge.sortedBadge[0].height", 36)
                .checkData("reviews.reviewCount", 5)
                .checkSize("reviews.userReviews", 5)
                .checkData("reviews.userReviews[0].thumbnailUri",
                           "https://internal.example.com/wmp-product/2/486/465144862/465144862_small.jpg")
                .checkData("reviews.userReviews[0].satisfaction", 3)
                .checkData("reviews.userReviews[0].content",
                           "옷이 작네요..마른분들에게 맞겟어요..질감은 나쁘지않아요 가격이 저렴한거 생각하면^^")
                .checkData("writableReviews.writableCount", 5)
                .checkSize("writableReviews.userWritableProducts", 5)
                .checkData("writableReviews.userWritableProducts[0].orderNo", 190397)
                .checkData("writableReviews.userWritableProducts[0].productNo", 100075000)
                .checkData("writableReviews.userWritableProducts[0].optionNo", 3663372)
                .checkData("writableReviews.userWritableProducts[0].thumbnailUri",
                           "https://internal.example.com/wmp-product/0/500/100075000/100075000_small.jpg")
                .checkData("writableReviews.userWritableProducts[0].productName", "[test] 상품3")
                .checkData("writableReviews.userWritableProducts[0].paymentDate", "2020.01.22")
    }

    @Test
    fun `GET) UserProfileInfo, PathVariable 로 mId 가 있고 작성한 리뷰가 없으면 노출 문구가 나와야 한다`() {
        AppClock.setUp(appClock, LocalDateTime.now().format(DateTimeFormatter.ofPattern(DF_GENERAL_DATETIME_PATTERN)))

        val tbUser = getTbUser.apply {
            this.mId = 11111
            tbUserRepository.save(this)
        }
        tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo.apply {
            mId = tbUser.mId
        })

        mvc.perform(MockMvcRequestBuilders.get("$prefix/profile/{mId}", ReviewCryptoUtil.encrypt(tbUser.mId))
                            .headers(getHeaders)
        )
                .andExpect(MockMvcResultMatchers.status().isOk)
                .andDo(MockMvcResultHandlers.print())
                .checkData("emptyReview.text", UserConstant.UserProfileInfo.emptyReviewTitle)
                .checkData("emptyReview.content", UserConstant.UserProfileInfo.emptyReviewContent)
    }

    @Test
    fun `GET) UserProfileInfo, 내 리뷰이고 작성한 가능한 리뷰가 없으면 노출 문구가 나와야 한다`() {
        AppClock.setUp(appClock, LocalDateTime.now().format(DateTimeFormatter.ofPattern(DF_GENERAL_DATETIME_PATTERN)))

        val tbUser = getTbUser.apply {
            this.mId = 11111
            tbUserRepository.save(this)
        }
        tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo.apply {
            mId = tbUser.mId
        })

        mvc.perform(MockMvcRequestBuilders.get("$prefix/profile", ReviewCryptoUtil.encrypt(tbUser.mId))
                            .headers(getHeaders(tbUser.mId))
        )
                .andExpect(MockMvcResultMatchers.status().isOk)
                .andDo(MockMvcResultHandlers.print())
                .checkData("emptyWritableReviewMessage", UserConstant.UserProfileInfo.emptyWritableReview)
    }

    @Test
    fun `GET) UserProfileInfo, PathVariable 로 mId 가 있고 내 프로필이 아니면 작성 가능한 리뷰가 미노출되어야 한다`() {
        AppClock.setUp(appClock, LocalDateTime.now().format(DateTimeFormatter.ofPattern(DF_GENERAL_DATETIME_PATTERN)))

        tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo.apply {
            mId = 73742549
        })
        setBasicProdInfoFromReview(73742549)

        mvc.perform(MockMvcRequestBuilders.get("$prefix/profile/{mId}", encryptMId)
                            .headers(getHeaders)
        )
                .andExpect(MockMvcResultMatchers.status().isOk)
                .andDo(MockMvcResultHandlers.print())
                .checkData("moveHallOfFameMessage", UserConstant.UserProfileInfo.moveHallOfFameMessage)
                .checkData("user.myRankingMessage", UserConstant.User.rankingMessage)
                .checkData("user.helpfulMessage", UserConstant.User.helpfulMessage)
                .checkData("user.profileImageUri",
                           ReviewUtil.getRoutedProfileImageUrl("30/202001/15/jhwdopvvqhn0kwf0.jpg", 1))
                .checkData("user.userName", "소니아")
                .checkData("user.userRanking", "1,000+")
                .doesNotExist("user.userRankingVariance")
                .checkData("user.helpfulCount", 1)
                .checkData("reviews.reviewCount", 5)
                .checkSize("reviews.userReviews", 5)
                .checkData("reviews.userReviews[0].thumbnailUri",
                           "https://internal.example.com/wmp-product/8/350/399543508/399543508_small.jpg")
                .checkData("reviews.userReviews[0].satisfaction", 5)
                .checkData("reviews.userReviews[0].content", "싸게 잘 샀어요 쟁여두고 먹기 좋아요")
    }

    @Test
    fun `GET) UserWritableProductList, 헤더에 mId 없을 경우`() {
        ResponseCode.REQUIRE_LOGIN.also {
            mvc.perform(MockMvcRequestBuilders.get("$prefix/product/writable"))
                    .andDo(MockMvcResultHandlers.print())
                    .checkError(it)
        }
    }

    @Test
    fun `GET) UserWritableProductList,  lastOrderSeq, limit 이 없을 경우`() {
        setBasicProdInfoFromProduct(73742548)

        mvc.perform(MockMvcRequestBuilders.get("$prefix/product/writable")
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

    @Test
    fun `GET) UserWritableProductList,  lastOrderSeq 가 있을 경우`() {
        tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo.apply {
            mId = 73742548
        })
        setBasicProdInfoFromProduct(73742548)

        mvc.perform(MockMvcRequestBuilders.get("$prefix/product/writable")
                            .headers(getHeaders)
                            .param("lastOrderOptionNo", "64532")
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

    @Test
    fun `GET) UserWritableProductList,  limit 이 있을 경우`() {
        setBasicProdInfoFromProduct(73742548)

        mvc.perform(MockMvcRequestBuilders.get("$prefix/product/writable")
                            .headers(getHeaders)
                            .param("limit", "2")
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

    @Test
    fun `GET) UserReviewList, 헤더에 mId 없을 경우`() {
        ResponseCode.REQUIRE_LOGIN.also {
            mvc.perform(MockMvcRequestBuilders.get("$prefix/review"))
                    .andDo(MockMvcResultHandlers.print())
                    .checkError(it)
        }
    }

    @Test
    fun `GET) UserReviewList, PathVariable 로 mId 가 없을 경우`() {
        tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo.apply {
            mId = 73742548
        })
        setBasicProdInfoFromReview(73742548)

        mvc.perform(MockMvcRequestBuilders.get("$prefix/review")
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
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.reviews.userReviews[0].content",
                                                          Matchers.`is`("옷이 작네요..마른분들에게 맞겟어요..질감은 나쁘지않아요 가격이 저렴한거 생각하면^^")))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.reviews.userReviews[1].thumbnailUri",
                                                          Matchers.`is`("https://internal.example.com/wmp-product/0/951/397769510/397769510_small.jpg")))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.reviews.userReviews[1].satisfaction",
                                                          Matchers.`is`(5)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.reviews.userReviews[1].content",
                                                          Matchers.`is`("가정집에서 초는 직접 불키우는 거 아니라는 말 듣규 원래 사려고 알아보는 중에 리퍼특가 떠서 9900원에 저렴하게 샀습니다. 다른 딜에 양초1개 포함에 12900원도 있었는데 집에 양초가 넉넉하여 이거 샀어요. 배송하루만에 왔어요. 상품상태도 리퍼인줄 모르겠어요. 딱히 거슬리는 부분 없이 동작 잘 되네요. 감사합니당")))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.reviews.userReviews[2].thumbnailUri",
                                                          Matchers.`is`("https://internal.example.com/wmp-product/1/474/100364741/100364741_small.jpg")))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.reviews.userReviews[2].satisfaction",
                                                          Matchers.`is`(1)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.reviews.userReviews[2].content",
                                                          Matchers.`is`("배추김치가 맛있어서 같이 구매햇는데 실망이네요~고추장에 버무린거 같아요~색깔도 허옇게 보기에도 맛이 없어보여요~")))
    }

    @Test
    fun `GET) UserReviewList, PathVariable 로 mId 가 있을 경우`() {
        tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo.apply {
            mId = 73742549
        })
        setBasicProdInfoFromReview(73742549)

        mvc.perform(MockMvcRequestBuilders.get("$prefix/review/{mId}", encryptMId)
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
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.reviews.userReviews[0].content",
                                                          Matchers.`is`("싸게 잘 샀어요 쟁여두고 먹기 좋아요")))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.reviews.userReviews[1].thumbnailUri",
                                                          Matchers.`is`("https://internal.example.com/wmp-product/0/071/102860710/102860710_small.jpg")))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.reviews.userReviews[1].satisfaction",
                                                          Matchers.`is`(5)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.reviews.userReviews[1].content",
                                                          Matchers.`is`("후기 보고 기대 많이 했는데 제 입엔 많이 달고 평범한 맛이네요ㅎㅎ 처음엔 좀 실망해서 한 열흘 안 먹다가 아까워서 한번씩 꺼내 먹는데 점점 적응 되긴 합니다. 초코 앞에서 망설여 본 적은 처음이었어요ㅋㅋ 애들은 진짜 좋아하겠네요.  몇 알씩 먹고 넣어두기 좋아요. 부드러운 킷캣 느낌. 포장은 깨진 곳 없이 잘 왔었어요.")))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.reviews.userReviews[2].thumbnailUri",
                                                          Matchers.`is`("https://internal.example.com/wmp-product/2/464/350494642/350494642_small.jpg")))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.reviews.userReviews[2].satisfaction",
                                                          Matchers.`is`(5)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.reviews.userReviews[2].content",
                                                          Matchers.`is`("내의 안쪽이 기모라 따뜻하고 색상도 아주 만족합니다")))
    }

    @Test
    fun `GET) UserReviewList,  lastReviewSeq 가 있을 경우`() {
        tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo.apply {
            mId = 73742549
        })
        setBasicProdInfoFromReview(73742549)

        mvc.perform(MockMvcRequestBuilders.get("$prefix/review/{mId}", encryptMId)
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
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.reviews.userReviews[0].content",
                                                          Matchers.`is`("후기 보고 기대 많이 했는데 제 입엔 많이 달고 평범한 맛이네요ㅎㅎ 처음엔 좀 실망해서 한 열흘 안 먹다가 아까워서 한번씩 꺼내 먹는데 점점 적응 되긴 합니다. 초코 앞에서 망설여 본 적은 처음이었어요ㅋㅋ 애들은 진짜 좋아하겠네요.  몇 알씩 먹고 넣어두기 좋아요. 부드러운 킷캣 느낌. 포장은 깨진 곳 없이 잘 왔었어요.")))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.reviews.userReviews[1].thumbnailUri",
                                                          Matchers.`is`("https://internal.example.com/wmp-product/2/464/350494642/350494642_small.jpg")))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.reviews.userReviews[1].satisfaction",
                                                          Matchers.`is`(5)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.reviews.userReviews[1].content",
                                                          Matchers.`is`("내의 안쪽이 기모라 따뜻하고 색상도 아주 만족합니다")))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.reviews.userReviews[2].thumbnailUri",
                                                          Matchers.`is`("https://internal.example.com/wmp-product/9/288/362562889/362562889_small.jpg")))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.reviews.userReviews[2].satisfaction",
                                                          Matchers.`is`(5)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.reviews.userReviews[2].content",
                                                          Matchers.`is`("좋아요 배송도 상품도")))
    }

    @Test
    fun `GET) UserReviewList,  limit  있을 경우`() {
        tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo.apply {
            mId = 73742549
        })

        setBasicProdInfoFromReview(73742549)

        mvc.perform(MockMvcRequestBuilders.get("$prefix/review/{mId}", encryptMId)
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
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.reviews.userReviews[0].content",
                                                          Matchers.`is`("싸게 잘 샀어요 쟁여두고 먹기 좋아요")))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.reviews.userReviews[1].thumbnailUri",
                                                          Matchers.`is`("https://internal.example.com/wmp-product/0/071/102860710/102860710_small.jpg")))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.reviews.userReviews[1].satisfaction",
                                                          Matchers.`is`(5)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.reviews.userReviews[1].content",
                                                          Matchers.`is`("후기 보고 기대 많이 했는데 제 입엔 많이 달고 평범한 맛이네요ㅎㅎ 처음엔 좀 실망해서 한 열흘 안 먹다가 아까워서 한번씩 꺼내 먹는데 점점 적응 되긴 합니다. 초코 앞에서 망설여 본 적은 처음이었어요ㅋㅋ 애들은 진짜 좋아하겠네요.  몇 알씩 먹고 넣어두기 좋아요. 부드러운 킷캣 느낌. 포장은 깨진 곳 없이 잘 왔었어요.")))
    }

    @Test
    fun `PUT) UserProfile - 아무것도 변경하지 않으면 업데이트하지 않는다`() {
        val profileImageUri = "http://test.com/profile/test.jpg"
        val isExposeName = false
        val nickname = "임의"
        val changeDate = "2011-01-01 00:00:00".toDate()

        val tbUser = getTbUser.apply {
            this.profileImageUri = profileImageUri
            this.exposeNameYn = YnFlag.Const.N
            this.nickname = nickname
            this.chgDt = changeDate
            tbUserRepository.save(this)
        }

        tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo.apply {
            mId = tbUser.mId
        })

        mvc.perform(MockMvcRequestBuilders.put("$prefix/profile/modify")
                            .headers(getHeaders(tbUser.mId))
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(UserRequest(
                                    profileImageUri = profileImageUri,
                                    isExposeName = isExposeName,
                                    nickname = nickname
                            ))))
                .andExpect(MockMvcResultMatchers.status().isOk)
                .andDo(MockMvcResultHandlers.print())
                .checkData("isSuccess", true)

        tbUserRepository.findByMId(tbUser.mId)!!.also {
            assertEquals(profileImageUri, it.profileImageUri)
            assertEquals(YnFlag.Const.N, it.exposeNameYn)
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
            this.exposeNameYn = YnFlag.Const.N
            this.chgDt = changeDate
            tbUserRepository.save(this)
        }

        tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo.apply {
            mId = tbUser.mId
        })

        mvc.perform(MockMvcRequestBuilders.put("$prefix/profile/modify")
                            .headers(getHeaders(tbUser.mId))
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(UserRequest(
                                    profileImageUri = changeProfileImageUri
                            ))))
                .andExpect(MockMvcResultMatchers.status().isOk)
                .andDo(MockMvcResultHandlers.print())
                .checkData("isSuccess", true)
                .checkData("userName", "리뷰리뷰")

        tbUserRepository.findByMId(tbUser.mId)!!.also {
            assertEquals(changeProfileImageUri, it.profileImageUri)
            assertEquals(YnFlag.Const.N, it.exposeNameYn)
            assertNotEquals(changeDate, it.chgDt)
        }
    }

    @Ignore
    @Test
    fun `PUT) UserProfile - 실명 노출 여부를 변경한다 (실명 사용)`() {
        val profileImageUri = "http://test.com/profile/test.jpg"
        val changeDate = "2011-01-01 00:00:00".toDate()

        val tbUser = getTbUser.apply {
            this.profileImageUri = profileImageUri
            this.exposeNameYn = YnFlag.Const.N
            this.chgDt = changeDate
            tbUserRepository.save(this)
        }

        tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo.apply {
            mId = tbUser.mId
        })

        mvc.perform(MockMvcRequestBuilders.put("$prefix/profile/modify")
                            .headers(getHeaders(tbUser.mId))
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(UserRequest(
                                    isExposeName = true
                            ))))
                .andExpect(MockMvcResultMatchers.status().isOk)
                .andDo(MockMvcResultHandlers.print())
                .checkData("isSuccess", true)
                .checkData("userName", "유일호")
                .checkSize("badge.sortedBadge", 1)
                .let {
                    RealNameBadge().also { badge ->
                        it.checkData("badge.sortedBadge[0].badgeName", badge.badgeName)
                        it.checkData("badge.sortedBadge[0].type", badge.type.name)
                        it.checkData("badge.sortedBadge[0].uri", badge.uri)
                        it.checkData("badge.sortedBadge[0].width", badge.width)
                        it.checkData("badge.sortedBadge[0].height", badge.height)
                    }
                }

        tbUserRepository.findByMId(tbUser.mId)!!.also {
            assertEquals(profileImageUri, it.profileImageUri)
            assertEquals(YnFlag.Const.Y, it.exposeNameYn)
            assertNotEquals(changeDate, it.chgDt)
        }
    }

    @Test
    fun `PUT) UserProfile - 닉네임 사용을 선택했으면 닉네임이 반드시 입력되어야 한다`() {
        val profileImageUri = "http://test.com/profile/test.jpg"
        val changeDate = "2011-01-01 00:00:00".toDate()

        val tbUser = getTbUser.apply {
            this.profileImageUri = profileImageUri
            this.exposeNameYn = YnFlag.Const.Y
            this.nickname = "실명"
            this.chgDt = changeDate
            tbUserRepository.save(this)
        }

        tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo.apply {
            mId = tbUser.mId
        })

        ResponseCode.HAVE_NOT_REQUIRE_PARAMETER.also {
            mvc.perform(MockMvcRequestBuilders.put("$prefix/profile/modify")
                                .headers(getHeaders(tbUser.mId))
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(UserRequest(
                                        isExposeName = false
                                ))))
                    .andDo(MockMvcResultHandlers.print())
                    .checkError(it, "닉네임을 입력하세요.")
        }

        tbUserRepository.findByMId(tbUser.mId)!!.also {
            assertEquals(profileImageUri, it.profileImageUri)
            assertEquals(YnFlag.Const.Y, it.exposeNameYn)
            assertEquals("실명", it.nickname)
            assertEquals(changeDate, it.chgDt)
        }
    }

    @Test
    fun `PUT) UserProfile - 닉네임 사용을 선택 후 닉네임 입력`() {
        val profileImageUri = "http://test.com/profile/test.jpg"
        val changeDate = "2011-01-01 00:00:00".toDate()

        val tbUser = getTbUser.apply {
            this.profileImageUri = profileImageUri
            this.exposeNameYn = YnFlag.Const.Y
            this.nickname = "실명"
            this.chgDt = changeDate
            tbUserRepository.save(this)
        }

        tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo.apply {
            mId = tbUser.mId
        })

        ResponseCode.HAVE_NOT_REQUIRE_PARAMETER.also {
            mvc.perform(MockMvcRequestBuilders.put("$prefix/profile/modify")
                                .headers(getHeaders(tbUser.mId))
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(UserRequest(
                                        isExposeName = false,
                                        nickname = "닉네임"
                                ))))
                    .andExpect(MockMvcResultMatchers.status().isOk)
                    .andDo(MockMvcResultHandlers.print())
                    .checkData("isSuccess", true)
        }

        tbUserRepository.findByMId(tbUser.mId)!!.also {
            assertEquals(profileImageUri, it.profileImageUri)
            assertEquals(YnFlag.Const.N, it.exposeNameYn)
            assertEquals("닉네임", it.nickname)
            assertNotEquals(changeDate, it.chgDt)
        }
    }
}
