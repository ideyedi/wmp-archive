package com.wemakeprice.review.api.user.v3

import com.fasterxml.jackson.databind.ObjectMapper
import com.wemakeprice.green.web.client.header.WmpHeaderKey
import com.wemakeprice.review.DefaultObjectCreator
import com.wemakeprice.review.DefaultObjectCreator.getTbReview
import com.wemakeprice.review.DefaultObjectCreator.getTbReviewAttachFile
import com.wemakeprice.review.DefaultObjectCreator.getTbUserRankingDaily
import com.wemakeprice.review.DefaultObjectCreator.getTbViewBasicMemberInfo
import com.wemakeprice.review.DefaultObjectCreator.getTbViewBasicProdInfo
import com.wemakeprice.review.DefaultObjectCreator.getWishlist
import com.wemakeprice.review.abstracts.*
import com.wemakeprice.review.api.user.UserTestData
import com.wemakeprice.review.api.user.v3.dto.UserProfileAccessRequest
import com.wemakeprice.review.api.user.v3.dto.UserSnsRequest
import com.wemakeprice.review.common.ReviewUtil
import com.wemakeprice.review.common.ReviewUtil.getRoutedProfileImageUrl
import com.wemakeprice.review.common.constants.API_VERSION_3_0
import com.wemakeprice.review.common.constants.RestrictionDivision
import com.wemakeprice.review.common.constants.ReviewExposeFlag
import com.wemakeprice.review.constants.UserStatus
import com.wemakeprice.review.core.ResponseCode
import com.wemakeprice.review.dao.wmp_review.repository.*
import com.wemakeprice.review.enums.YnFlag
import com.wemakeprice.review.lib.ReviewCryptoUtil
import com.wemakeprice.review.lib.TestV4
import com.wemakeprice.review.lib.mocker.Upload20ApiMocker
import com.wemakeprice.review.lib.toDate
import org.hamcrest.Matchers
import org.junit.Before
import org.junit.Test
import org.junit.experimental.categories.Category
import org.springframework.beans.factory.annotation.Autowired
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

class UserSnsControllerTest : ReviewControllerTestAbstract() {
    @Autowired
    private lateinit var tbUserRepository: TbUserRepository

    @Autowired
    private lateinit var tbUserRankingDailyRepository: TbUserRankingDailyRepository

    @Autowired
    private lateinit var tbViewBasicMemberInfoRepository: TbViewBasicMemberInfoRepository

    @Autowired
    private lateinit var tbReviewRepository: TbReviewRepository

    @Autowired
    private lateinit var tbReviewAttachFileRepository: TbReviewAttachFileRepository

    @Autowired
    private lateinit var tbViewBasicProdInfoRepository: TbViewBasicProdInfoRepository

    @Autowired
    private lateinit var tbViewOrderShippingInfoRepository: TbViewOrderShippingInfoRepository

    @Autowired
    private lateinit var wishlistRepository: WishlistRepository

    @Autowired
    private lateinit var tbViewMngRestrictionInfoRepository: TbViewMngRestrictionInfoRepository

    @Autowired
    private lateinit var tbUserBanRepository: TbUserBanRepository

    @Autowired
    private lateinit var upload20ApiMocker: Upload20ApiMocker

    private val prefix = "/user"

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
        wishlistRepository.deleteAllInBatch()
        tbViewMngRestrictionInfoRepository.deleteAllInBatch()
        tbUserBanRepository.deleteAllInBatch()

        upload20ApiMocker.reset()
    }

    private fun setAllData() {
        tbUserRepository.saveAll(UserTestData.tbUsers)
        tbUserRankingDailyRepository.saveAll(UserTestData.tbUserRankingDailys)
        tbReviewRepository.saveAll(UserTestData.tbReviews)
        tbReviewAttachFileRepository.saveAll(UserTestData.tbReviewAttachFiles)
        tbViewOrderShippingInfoRepository.saveAll(UserTestData.tbViewOrderShippingInfos)
        tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo)
    }

    private fun setBasicProdInfoFromReview(reviewerMId: Long, exposeReviewProd: String? = ReviewExposeFlag.Expose) {
        setBasicProdInfoFromProduct(reviewerMId, exposeReviewProd)
        tbReviewRepository.findByReviewMIdAndDelYn(reviewerMId, YnFlag.Const.N).forEach {
            tbReviewAttachFileRepository.save(getTbReviewAttachFile.apply {
                reviewSeq = it.reviewSeq!!
                attachUrl = "https://internal.example.com/wmp-product/3/003/10000033/10000033_small.jpg"
            })
        }
    }

    private fun setReviewMngRestriction(exposeReviewMngRestriction: String, dcateCd: Long) {
        tbViewMngRestrictionInfoRepository.save(DefaultObjectCreator.getTbViewMngRestrictionInfo.apply {
            restrictionDivision = RestrictionDivision.REVIEW
            cateCd = dcateCd
            useYn = exposeReviewMngRestriction
        })
    }

    private fun setWishlistFromMIdAndProductNo(reviewerMId: Long, productNo: Long) {
        wishlistRepository.save(getWishlist.apply {
            mId = reviewerMId
            linkInfo = productNo.toBigInteger()
        })
    }

    private fun setBasicProdInfoFromProduct(reviewerMId: Long, exposeReviewProd: String? = ReviewExposeFlag.Expose) {
        UserTestData.tbViewOrderShippingInfos.filter {
            it.orderMId == reviewerMId
        }.map {
            it.prodNo
        }.forEach {
            tbViewBasicProdInfoRepository.save(getTbViewBasicProdInfo.apply {
                prodNo = it
                reviewDisp = exposeReviewProd
            })
        }
    }

    private fun setOrderShippingInfoOrderDt() {
        tbViewOrderShippingInfoRepository.saveAll(UserSnsTestData.tbViewOrderShippingInfos.onEach {
            it.orderDt = LocalDateTime.now().toDate()
        })
    }

    @Test
    fun `GET) UserProfileInfo(본인), 헤더에 mId 없을 경우`() {
        mvc.perform(MockMvcRequestBuilders.get("$prefix/$API_VERSION_3_0/profile"))
                .andDo(MockMvcResultHandlers.print())
                .checkError(ResponseCode.REQUIRE_LOGIN)
    }

    @Test
    fun `GET) UserProfileInfo(본인), PathVariable 로 mId 가 없음`() {
        setAllData()
        setBasicProdInfoFromReview(73742548)
        setWishlistFromMIdAndProductNo(73742548, 465144862)

        tbReviewRepository.save(getTbReview.apply {
            this.prodNo = 465144862.toBigInteger()
            this.reviewMId = 73742548
            this.orderSatisfaction = 3
        })

        mvc.perform(MockMvcRequestBuilders.get("$prefix/$API_VERSION_3_0/profile/")
                            .headers(getHeaders)
        )
                .andExpect(MockMvcResultMatchers.status().isOk)
                .andDo(MockMvcResultHandlers.print())
                .checkData("user.profileImageUri",
                           getRoutedProfileImageUrl("30/202001/15/jhwdopvvqhn0kwf0.jpg", 1))
                .checkData("user.userName", "김소니아")
                .checkData("user.userRanking", "104")
                .checkData("user.helpfulCount", 0)
                .checkData("user.badge.userRanking", "top500")
                .checkData("reviews.reviewCount", 6)
                .checkSize("reviews.userReviews", 6)
                .checkData("reviews.userReviews[0].isHelpful", false)
                .checkData("reviews.userReviews[0].helpfulCount", 1)
                .checkData("reviews.userReviews[1].thumbnailUri",
                           "https://internal.example.com/wmp-product/2/486/465144862/465144862_small.jpg")
                .checkData("reviews.userReviews[1].satisfaction", 3)
                .checkData("reviews.userReviews[1].reviewContent", "옷이 작네요..마른분들에게 맞겟어요..질감은 나쁘지않아요 가격이 저렴한거 생각하면^^")
                .checkData("reviews.userReviews[1].isWishlist", true)
                .checkData("writableReviews.isWritableReviewOver3", true)
                .checkData("writableReviews.writableReviewThumbnails[0]",
                           "https://internal.example.com/wmp-product/0/500/100075000/100075000_small.jpg")
                .checkData("writableReviews.writableReviewThumbnails[1]",
                           "https://internal.example.com/wmp-product/5/782/100017825/100017825_small.jpg")
                .checkData("writableReviews.writableReviewThumbnails[2]",
                           "https://internal.example.com/wmp-product/6/839/100018396/100018396_small.jpg")
                .checkData("registerReviewGuideMessage", "작성시 유의사항")
                .checkData("blindReasonMessage[0]", "작성한 리뷰가 운영원칙에 위배될 경우 노출되지 않습니다.")
                .checkData("blindReasonMessage[1]", "리뷰 내용에 대한 책임은 작성자에게 있으며, 등록된 상품 페이지에 노출될 수 있습니다.")
                .checkData("blindReasonMessage[2]",
                           "본인이 작성하지 않았거나, 상품과 관련없는 이미지, 판매자가 등록한 상품 이미지, 광고, 비방, 무의미한 단어 반복의 경우 통보없이 비공개로 변경될 수 있습니다.")
                .checkData("blindReasonMessage[3]",
                           "특정 성분에 관한 효능에 있어 오해의 소지가 있는 내용은 비공개로 변경될 수 있으며, 법적 처벌 대상이 될 수 있습니다.")
                .checkData("blindReasonMessage[4]",
                           "주민번호, 카드번호, 전화번호 등은 제 3자에게 노출되면 악용될 수 있으므로 개인정보 노출 시 통보없이 비공개 될 수 있습니다.")
    }

    @Test
    fun `GET) UserProfileInfo(타인) - 헤더에 mId가 있고 내 리뷰면 isMine = true 가 돼야 한다`() {
        setAllData()

        tbUserRepository.save(tbUserRepository.findByMId(73742549)!!)
        tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo.apply {
            mId = 73742549
        })

        setBasicProdInfoFromReview(73742549)

        mvc.perform(MockMvcRequestBuilders.get("$prefix/$API_VERSION_3_0/profile/{mId}", encryptMId)
                            .headers(getHeaders(73742549)))
                .andExpect(MockMvcResultMatchers.status().isOk)
                .andDo(MockMvcResultHandlers.print())
                .checkData("isMine", true)
                .checkData("user.profileImageUri",
                           getRoutedProfileImageUrl("30/202001/15/jhwdopvvqhn0kwf0.jpg", 1))
                .checkData("user.userName", "소니아")
                .checkData("user.userRanking", "1,000+")
                .checkData("user.helpfulCount", 1)
                .checkData("reviews.reviewCount", 5)
                .checkSize("reviews.userReviews", 5)
                .checkData("reviews.userReviews[0].thumbnailUri",
                           "https://internal.example.com/wmp-product/8/350/399543508/399543508_small.jpg")
                .checkData("reviews.userReviews[0].satisfaction", 5)
                .checkData("reviews.userReviews[0].reviewContent", "싸게 잘 샀어요 쟁여두고 먹기 좋아요")
                .checkData("reviews.userReviews[0].isWishlist", false)
                .checkData("writableReviews.isWritableReviewOver3", false)
                .checkSize("writableReviews.writableReviewThumbnails", 0)
                .checkData("registerReviewGuideMessage", "작성시 유의사항")
                .checkData("blindReasonMessage[0]", "작성한 리뷰가 운영원칙에 위배될 경우 노출되지 않습니다.")
                .checkData("blindReasonMessage[1]", "리뷰 내용에 대한 책임은 작성자에게 있으며, 등록된 상품 페이지에 노출될 수 있습니다.")
                .checkData("blindReasonMessage[2]",
                           "본인이 작성하지 않았거나, 상품과 관련없는 이미지, 판매자가 등록한 상품 이미지, 광고, 비방, 무의미한 단어 반복의 경우 통보없이 비공개로 변경될 수 있습니다.")
                .checkData("blindReasonMessage[3]",
                           "특정 성분에 관한 효능에 있어 오해의 소지가 있는 내용은 비공개로 변경될 수 있으며, 법적 처벌 대상이 될 수 있습니다.")
                .checkData("blindReasonMessage[4]",
                           "주민번호, 카드번호, 전화번호 등은 제 3자에게 노출되면 악용될 수 있으므로 개인정보 노출 시 통보없이 비공개 될 수 있습니다.")
    }

    @Test
    fun `GET) UserProfileInfo(타인) - 헤더에 mId가 없으면 isMine = false 가 돼야 한다`() {
        setAllData()

        tbUserRepository.save(tbUserRepository.findByMId(73742549)!!)
        tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo.apply {
            mId = 73742549
        })
        setBasicProdInfoFromReview(73742549)
        setWishlistFromMIdAndProductNo(73742548, 399543508)

        mvc.perform(MockMvcRequestBuilders.get("$prefix/$API_VERSION_3_0/profile/{mId}", encryptMId))
                .andExpect(MockMvcResultMatchers.status().isOk)
                .andDo(MockMvcResultHandlers.print())
                .checkData("isMine", false)
                .checkData("user.profileImageUri",
                           getRoutedProfileImageUrl("30/202001/15/jhwdopvvqhn0kwf0.jpg", 1))
                .checkData("user.userName", "소니아")
                .checkData("user.userRanking", "1,000+")
                .checkData("user.helpfulCount", 1)
                .checkData("reviews.reviewCount", 5)
                .checkSize("reviews.userReviews", 5)
                .checkData("reviews.userReviews[0].thumbnailUri",
                           "https://internal.example.com/wmp-product/8/350/399543508/399543508_small.jpg")
                .checkData("reviews.userReviews[0].satisfaction", 5)
                .checkData("reviews.userReviews[0].reviewContent", "싸게 잘 샀어요 쟁여두고 먹기 좋아요")
                .checkData("reviews.userReviews[0].isWishlist", false)
    }

    @Test
    fun `GET) UserProfileInfo(타인) - 상품 리뷰 비노출 설정시 리뷰 내용 제거`() {
        setAllData()

        tbUserRepository.save(tbUserRepository.findByMId(73742549)!!)
        tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo.apply {
            mId = 73742549
        })
        setBasicProdInfoFromReview(73742549, ReviewExposeFlag.UnExpose)
        setWishlistFromMIdAndProductNo(73742548, 399543508)

        mvc.perform(MockMvcRequestBuilders.get("$prefix/$API_VERSION_3_0/profile/{mId}", encryptMId))
                .andExpect(MockMvcResultMatchers.status().isOk)
                .andDo(MockMvcResultHandlers.print())
                .checkData("isMine", false)
                .checkData("user.profileImageUri",
                           getRoutedProfileImageUrl("30/202001/15/jhwdopvvqhn0kwf0.jpg", 1))
                .checkData("user.userName", "소니아")
                .checkData("user.userRanking", "1,000+")
                .checkData("user.helpfulCount", 1)
                .checkData("reviews.reviewCount", 5)
                .checkSize("reviews.userReviews", 5)
                .checkData("reviews.userReviews[0].thumbnailUri",
                           "https://internal.example.com/wmp-product/8/350/399543508/399543508_small.jpg")
                .checkData("reviews.userReviews[0].satisfaction", 5)
                .checkData("reviews.userReviews[0].reviewContent", "")
                .checkData("reviews.userReviews[0].isWishlist", false)
    }

    @Test
    fun `GET) UserProfileInfo(타인) - 카테고리 리뷰 비노출 설정시 리뷰 내용 제거`() {
        setAllData()

        tbUserRepository.save(tbUserRepository.findByMId(73742549)!!)
        tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo.apply {
            mId = 73742549
        })
        setBasicProdInfoFromReview(73742549)
        setWishlistFromMIdAndProductNo(73742548, 399543508)
        setReviewMngRestriction(ReviewExposeFlag.UnExposeLowerCase, 0)

        mvc.perform(MockMvcRequestBuilders.get("$prefix/$API_VERSION_3_0/profile/{mId}", encryptMId))
                .andExpect(MockMvcResultMatchers.status().isOk)
                .andDo(MockMvcResultHandlers.print())
                .checkData("isMine", false)
                .checkData("user.profileImageUri",
                           getRoutedProfileImageUrl("30/202001/15/jhwdopvvqhn0kwf0.jpg", 1))
                .checkData("user.userName", "소니아")
                .checkData("user.userRanking", "1,000+")
                .checkData("user.helpfulCount", 1)
                .checkData("reviews.reviewCount", 5)
                .checkSize("reviews.userReviews", 5)
                .checkData("reviews.userReviews[0].thumbnailUri",
                           "https://internal.example.com/wmp-product/8/350/399543508/399543508_small.jpg")
                .checkData("reviews.userReviews[0].satisfaction", 5)
                .checkData("reviews.userReviews[0].reviewContent", "")
                .checkData("reviews.userReviews[0].isWishlist", false)
    }

    @Test
    fun `GET) UserProfileInfo(본인) - 카테고리 리뷰 비노출 설정시 리뷰 내용 제거`() {
        setAllData()

        tbUserRepository.save(tbUserRepository.findByMId(73742549)!!)
        tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo.apply {
            mId = 73742549
        })
        setBasicProdInfoFromReview(73742549)
        setWishlistFromMIdAndProductNo(73742548, 399543508)
        setReviewMngRestriction(ReviewExposeFlag.UnExposeLowerCase, 0)

        mvc.perform(MockMvcRequestBuilders.get("$prefix/$API_VERSION_3_0/profile")
                            .headers(HttpHeaders().apply {
                                set(WmpHeaderKey.MID, "73742549")
                            }))
                .andExpect(MockMvcResultMatchers.status().isOk)
                .andDo(MockMvcResultHandlers.print())
                .checkData("isMine", true)
                .checkData("user.profileImageUri",
                           getRoutedProfileImageUrl("30/202001/15/jhwdopvvqhn0kwf0.jpg", 1))
                .checkData("user.userName", "소니아")
                .checkData("user.userRanking", "1,000+")
                .checkData("user.helpfulCount", 1)
                .checkData("reviews.reviewCount", 5)
                .checkSize("reviews.userReviews", 5)
                .checkData("reviews.userReviews[0].thumbnailUri",
                           "https://internal.example.com/wmp-product/8/350/399543508/399543508_small.jpg")
                .checkData("reviews.userReviews[0].satisfaction", 5)
                .checkData("reviews.userReviews[0].reviewContent", "")
                .checkData("reviews.userReviews[0].isWishlist", false)
    }

    @Test
    fun `GET) UserProfileInfo(타인) - 탈퇴한 mId면 에러가 발생해야 한다`() {
        val tbUser = tbUserRepository.save(getTbUser.apply {
            mId = 73742549
        })
        tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo.apply {
            mId = tbUser.mId
            userStatus = UserStatus.WITHDRAW_DONE
        })

        mvc.perform(MockMvcRequestBuilders.get("$prefix/$API_VERSION_3_0/profile/{mId}", encryptMId))
                .andDo(MockMvcResultHandlers.print())
                .checkError(ResponseCode.INACTIVE_USER)
    }

    @Test
    fun `GET) UserProfileInfo(타인) - 프로필을 비공개로 설정한 사용자의 mId이면 에러가 발생해야 한다`() {
        val tbUser = tbUserRepository.save(getTbUser.apply {
            mId = 73742549
            profileAccessibleYn = YnFlag.Const.N
        })
        tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo.apply {
            mId = tbUser.mId
        })

        mvc.perform(MockMvcRequestBuilders.get("$prefix/$API_VERSION_3_0/profile/{mId}", encryptMId))
                .andExpect(MockMvcResultMatchers.status().isOk)
                .andDo(MockMvcResultHandlers.print())
                .checkData("user.profileAccessible", false)
                .checkSize("reviews.userReviews", 0)
    }

    @Test
    fun `GET) UserProfileInfo, tb_user에 없는 유저의 프로필 접근 (이메일 가입)`() {
        tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo.apply {
            mId = 12345678
            userId = "eml@1575454317976"
            email = "b6ee4649bae1285661386b65a952e0dbf087b66e4103c89acef8467ce63da261"
        })

        mvc.perform(MockMvcRequestBuilders.get("$prefix/$API_VERSION_3_0/profile/{mId}",
                                               ReviewCryptoUtil.encrypt(12345678)))
                .andExpect(MockMvcResultMatchers.status().isOk)
                .andDo(MockMvcResultHandlers.print())
                .checkData("user.userName", "mel*****")
                .checkData("user.profileAccessible", true)
    }

    @Test
    fun `GET) UserProfileInfo, tb_user에 없는 유저가 본인의 프로필 접근 (이메일 가입)`() {
        tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo.apply {
            mId = 12345678
            userId = "eml@1575454317976"
            email = "b6ee4649bae1285661386b65a952e0dbf087b66e4103c89acef8467ce63da261"
        })

        mvc.perform(MockMvcRequestBuilders.get("$prefix/$API_VERSION_3_0/profile")
                            .headers(getHeaders(12345678)))
                .andExpect(MockMvcResultMatchers.status().isOk)
                .andDo(MockMvcResultHandlers.print())
                .checkData("user.userName", "mel*****")
                .checkData("user.profileAccessible", true)
    }

    @Test
    fun `GET) UserProfileInfo, tb_user에 없는 유저의 프로필 접근`() {
        tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo.apply {
            mId = 12345678
            userId = "newuser"
            email = "b6ee4649bae1285661386b65a952e0dbf087b66e4103c89acef8467ce63da261"
        })

        mvc.perform(MockMvcRequestBuilders.get("$prefix/$API_VERSION_3_0/profile/{mId}",
                                               ReviewCryptoUtil.encrypt(12345678)))
                .andExpect(MockMvcResultMatchers.status().isOk)
                .andDo(MockMvcResultHandlers.print())
                .checkData("user.userName", "new****")
                .checkData("user.profileAccessible", true)
    }

    @Test
    fun `GET) UserProfileInfo, tb_user에 없는 유저가 본인의 프로필 접근`() {
        tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo.apply {
            mId = 12345678
            userId = "ne"
            email = "b6ee4649bae1285661386b65a952e0dbf087b66e4103c89acef8467ce63da261"
        })

        mvc.perform(MockMvcRequestBuilders.get("$prefix/$API_VERSION_3_0/profile")
                            .headers(getHeaders(12345678)))
                .andExpect(MockMvcResultMatchers.status().isOk)
                .andDo(MockMvcResultHandlers.print())
                .checkData("user.userName", "n*")
                .checkData("user.profileAccessible", true)
    }

    @Test
    fun `GET) UserProfileInfo, 1000등 표시`() {
        val userMId = 111111L

        tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo.apply {
            mId = userMId
        })
        tbUserRankingDailyRepository.save(getTbUserRankingDaily.apply {
            mId = userMId
            ranking = 1000
        })

        mvc.perform(MockMvcRequestBuilders.get("$prefix/$API_VERSION_3_0/profile/{mId}",
                                               ReviewCryptoUtil.encrypt(userMId))
                            .headers(getHeaders))
                .andExpect(MockMvcResultMatchers.status().isOk)
                .andDo(MockMvcResultHandlers.print())
                .checkData("user.userRanking", "1,000")

        tbUserRankingDailyRepository.save(getTbUserRankingDaily.apply {
            mId = userMId
            ranking = 700
            rankingDate = LocalDate.now().minusDays(1).toDate()
        })

        mvc.perform(MockMvcRequestBuilders.get("$prefix/$API_VERSION_3_0/profile/{mId}",
                                               ReviewCryptoUtil.encrypt(userMId))
                            .headers(getHeaders))
                .andExpect(MockMvcResultMatchers.status().isOk)
                .andDo(MockMvcResultHandlers.print())
                .checkData("user.userRanking", "1,000")
    }

    @Test
    fun `GET) UserReviewList(본인), 헤더에 mId 없을 경우`() {
        mvc.perform(MockMvcRequestBuilders.get("$prefix/$API_VERSION_3_0/review"))
                .andDo(MockMvcResultHandlers.print())
                .checkError(ResponseCode.REQUIRE_LOGIN)
    }

    @Test
    fun `GET) UserReviewList(본인) - 정상 호출`() {
        setAllData()
        setBasicProdInfoFromReview(73742548)
        setWishlistFromMIdAndProductNo(73742548, 397769510)

        mvc.perform(MockMvcRequestBuilders.get("$prefix/$API_VERSION_3_0/review")
                            .headers(getHeaders)
        )
                .andExpect(MockMvcResultMatchers.status().isOk)
                .andDo(MockMvcResultHandlers.print())

                .andExpect(MockMvcResultMatchers.jsonPath("$.data.reviewCount", Matchers.`is`(5)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.userReviews",
                                                          Matchers.hasSize<Int>(5)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.userReviews[0].thumbnailUri",
                                                          Matchers.`is`("https://internal.example.com/wmp-product/2/486/465144862/465144862_small.jpg")))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.userReviews[0].satisfaction",
                                                          Matchers.`is`(3)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.userReviews[0].reviewContent",
                                                          Matchers.`is`("옷이 작네요..마른분들에게 맞겟어요..질감은 나쁘지않아요 가격이 저렴한거 생각하면^^")))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.userReviews[0].isWishlist",
                                                          Matchers.`is`(false)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.userReviews[1].thumbnailUri",
                                                          Matchers.`is`("https://internal.example.com/wmp-product/0/951/397769510/397769510_small.jpg")))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.userReviews[1].satisfaction",
                                                          Matchers.`is`(5)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.userReviews[1].reviewContent",
                                                          Matchers.`is`("가정집에서 초는 직접 불키우는 거 아니라는 말 듣규 원래 사려고 알아보는 중에 리퍼특가 떠서 9900원에 저렴하게 샀습니다. 다른 딜에 양초1개 포함에 12900원도 있었는데 집에 양초가 넉넉하여 이거 샀어요. 배송하루만에 왔어요. 상품상태도 리퍼인줄 모르겠어요. 딱히 거슬리는 부분 없이 동작 잘 되네요. 감사합니당")))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.userReviews[1].isWishlist",
                                                          Matchers.`is`(true)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.userReviews[2].thumbnailUri",
                                                          Matchers.`is`("https://internal.example.com/wmp-product/1/474/100364741/100364741_small.jpg")))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.userReviews[2].satisfaction",
                                                          Matchers.`is`(1)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.userReviews[2].reviewContent",
                                                          Matchers.`is`("배추김치가 맛있어서 같이 구매햇는데 실망이네요~고추장에 버무린거 같아요~색깔도 허옇게 보기에도 맛이 없어보여요~")))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.userReviews[2].isWishlist",
                                                          Matchers.`is`(false)))
    }

    @Test
    fun `GET) UserReviewList(타인) - 로그인 유저와 찾는 유저가 달라도 정상 호출 돼야 한다`() {
        setAllData()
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
                .checkData("reviewCount", 5)
                .checkSize("userReviews", 5)
                .checkData("userReviews[0].thumbnailUri",
                           "https://internal.example.com/wmp-product/8/350/399543508/399543508_small.jpg")
                .checkData("userReviews[0].satisfaction", 5)
                .checkData("userReviews[0].reviewContent", "싸게 잘 샀어요 쟁여두고 먹기 좋아요")
                .checkData("userReviews[0].isWishlist", true)
                .checkData("userReviews[1].thumbnailUri",
                           "https://internal.example.com/wmp-product/0/071/102860710/102860710_small.jpg")
                .checkData("userReviews[1].satisfaction", 5)
                .checkData("userReviews[1].reviewContent",
                           "후기 보고 기대 많이 했는데 제 입엔 많이 달고 평범한 맛이네요ㅎㅎ 처음엔 좀 실망해서 한 열흘 안 먹다가 아까워서 한번씩 꺼내 먹는데 점점 적응 되긴 합니다. 초코 앞에서 망설여 본 적은 처음이었어요ㅋㅋ 애들은 진짜 좋아하겠네요.  몇 알씩 먹고 넣어두기 좋아요. 부드러운 킷캣 느낌. 포장은 깨진 곳 없이 잘 왔었어요.")
                .checkData("userReviews[1].isWishlist", false)
                .checkData("userReviews[2].thumbnailUri",
                           "https://internal.example.com/wmp-product/2/464/350494642/350494642_small.jpg")
                .checkData("userReviews[2].satisfaction", 5)
                .checkData("userReviews[2].reviewContent", "내의 안쪽이 기모라 따뜻하고 색상도 아주 만족합니다")
                .checkData("userReviews[2].isWishlist", true)
    }

    @Test
    fun `GET) UserReviewList(타인) - 리뷰 노출제한 처리가 되어야 한다`() {
        setAllData()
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
                .checkData("reviewCount", 5)
                .checkSize("userReviews", 5)
                .checkData("userReviews[0].thumbnailUri",
                           "https://internal.example.com/wmp-product/8/350/399543508/399543508_small.jpg")
                .checkData("userReviews[0].satisfaction", 5)
                .checkData("userReviews[0].reviewContent", "싸게 잘 샀어요 쟁여두고 먹기 좋아요")
                .checkData("userReviews[0].isWishlist", true)
                .checkData("userReviews[1].thumbnailUri",
                           "https://internal.example.com/wmp-product/0/071/102860710/102860710_small.jpg")
                .checkData("userReviews[1].satisfaction", 5)
                .checkData("userReviews[1].reviewContent",
                           "후기 보고 기대 많이 했는데 제 입엔 많이 달고 평범한 맛이네요ㅎㅎ 처음엔 좀 실망해서 한 열흘 안 먹다가 아까워서 한번씩 꺼내 먹는데 점점 적응 되긴 합니다. 초코 앞에서 망설여 본 적은 처음이었어요ㅋㅋ 애들은 진짜 좋아하겠네요.  몇 알씩 먹고 넣어두기 좋아요. 부드러운 킷캣 느낌. 포장은 깨진 곳 없이 잘 왔었어요.")
                .checkData("userReviews[1].isWishlist", false)
                .checkData("userReviews[2].thumbnailUri",
                           "https://internal.example.com/wmp-product/2/464/350494642/350494642_small.jpg")
                .checkData("userReviews[2].satisfaction", 5)
                .checkData("userReviews[2].reviewContent", "내의 안쪽이 기모라 따뜻하고 색상도 아주 만족합니다")
                .checkData("userReviews[2].isWishlist", true)
    }

    @Test
    fun `GET) UserReviewList(타인), page와 limit 가 있으면 그 페이지에 limit 만큼 보여져야 한다`() {
        setAllData()

        tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo.apply {
            mId = 73742549
        })
        setBasicProdInfoFromReview(73742549)
        setWishlistFromMIdAndProductNo(73742548, 399543508)
        setWishlistFromMIdAndProductNo(73742548, 362562889)

        mvc.perform(MockMvcRequestBuilders.get("$prefix/$API_VERSION_3_0/review/{mId}", encryptMId)
                            .headers(getHeaders)
                            .param("page", "1")
                            .param("limit", "4")
        )
                .andExpect(MockMvcResultMatchers.status().isOk)
                .andDo(MockMvcResultHandlers.print())
                .checkData("reviewCount", 5)
                .checkSize("userReviews", 4)
                .checkData("userReviews[0].thumbnailUri",
                           "https://internal.example.com/wmp-product/8/350/399543508/399543508_small.jpg")
                .checkData("userReviews[0].satisfaction", 5)
                .checkData("userReviews[0].reviewContent", "싸게 잘 샀어요 쟁여두고 먹기 좋아요")
                .checkData("userReviews[0].isWishlist", true)
                .checkData("userReviews[1].thumbnailUri",
                           "https://internal.example.com/wmp-product/0/071/102860710/102860710_small.jpg")
                .checkData("userReviews[1].satisfaction", 5)
                .checkData("userReviews[1].reviewContent",
                           "후기 보고 기대 많이 했는데 제 입엔 많이 달고 평범한 맛이네요ㅎㅎ 처음엔 좀 실망해서 한 열흘 안 먹다가 아까워서 한번씩 꺼내 먹는데 점점 적응 되긴 합니다. 초코 앞에서 망설여 본 적은 처음이었어요ㅋㅋ 애들은 진짜 좋아하겠네요.  몇 알씩 먹고 넣어두기 좋아요. 부드러운 킷캣 느낌. 포장은 깨진 곳 없이 잘 왔었어요.")
                .checkData("userReviews[1].isWishlist", false)
                .checkData("userReviews[2].thumbnailUri",
                           "https://internal.example.com/wmp-product/2/464/350494642/350494642_small.jpg")
                .checkData("userReviews[2].satisfaction", 5)
                .checkData("userReviews[2].reviewContent", "내의 안쪽이 기모라 따뜻하고 색상도 아주 만족합니다")
                .checkData("userReviews[2].isWishlist", false)
                .checkData("userReviews[3].thumbnailUri",
                           "https://internal.example.com/wmp-product/9/288/362562889/362562889_small.jpg")
                .checkData("userReviews[3].satisfaction", 5)
                .checkData("userReviews[3].reviewContent", "좋아요 배송도 상품도")
                .checkData("userReviews[3].isWishlist", true)

        mvc.perform(MockMvcRequestBuilders.get("$prefix/$API_VERSION_3_0/review/{mId}", encryptMId)
                            .headers(getHeaders)
                            .param("page", "2")
                            .param("limit", "4")
        )
                .andExpect(MockMvcResultMatchers.status().isOk)
                .andDo(MockMvcResultHandlers.print())
                .checkData("reviewCount", 5)
                .checkSize("userReviews", 1)
                .checkData("userReviews[0].thumbnailUri",
                           "https://internal.example.com/wmp-product/2/587/467025872/467025872_small.jpg")
                .checkData("userReviews[0].satisfaction", 5)
                .checkData("userReviews[0].reviewContent", "맛있어요\n땡초 새로나온거 완전 굿")
    }

    @Test
    fun `GET) UserReviewList(타인),  limit만 있으면 첫 페이지가 호출돼야 한다`() {
        setAllData()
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
                .checkData("reviewCount", 5)
                .checkSize("userReviews", 2)
                .checkData("userReviews[0].thumbnailUri",
                           "https://internal.example.com/wmp-product/8/350/399543508/399543508_small.jpg")
                .checkData("userReviews[0].satisfaction", 5)
                .checkData("userReviews[0].reviewContent", "싸게 잘 샀어요 쟁여두고 먹기 좋아요")
                .checkData("userReviews[0].isWishlist", true)
                .checkData("userReviews[1].thumbnailUri",
                           "https://internal.example.com/wmp-product/0/071/102860710/102860710_small.jpg")
                .checkData("userReviews[1].satisfaction", 5)
                .checkData("userReviews[1].reviewContent",
                           "후기 보고 기대 많이 했는데 제 입엔 많이 달고 평범한 맛이네요ㅎㅎ 처음엔 좀 실망해서 한 열흘 안 먹다가 아까워서 한번씩 꺼내 먹는데 점점 적응 되긴 합니다. 초코 앞에서 망설여 본 적은 처음이었어요ㅋㅋ 애들은 진짜 좋아하겠네요.  몇 알씩 먹고 넣어두기 좋아요. 부드러운 킷캣 느낌. 포장은 깨진 곳 없이 잘 왔었어요.")
                .checkData("userReviews[1].isWishlist", false)
    }

    @Test
    fun `GET) UserReviewList(타인) - 탈퇴한 mId면 에러가 발생해야 한다`() {
        val tbUser = tbUserRepository.save(getTbUser.apply {
            mId = 73742549
        })
        tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo.apply {
            mId = tbUser.mId
            userStatus = UserStatus.WITHDRAW_DONE
        })

        mvc.perform(MockMvcRequestBuilders.get("$prefix/$API_VERSION_3_0/review/{mId}", encryptMId))
                .andDo(MockMvcResultHandlers.print())
                .checkError(ResponseCode.INACTIVE_USER)
    }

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
    fun `PUT) UserProfile - 헤더에 mId 없음`() {
        val profileImageUri = "http://test.com/profile/test.jpg"
        val nickname = "임의"

        mvc.perform(MockMvcRequestBuilders.put("$prefix/$API_VERSION_3_0/profile/modify")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(
                                    UserSnsRequest(
                                            profileImageUri = profileImageUri,
                                            nickname = nickname
                                    )
                            )))
                .andDo(MockMvcResultHandlers.print())
                .checkError(ResponseCode.REQUIRE_LOGIN)
    }

    @Test
    fun `PUT) UserProfile - 탈퇴한 mId면 에러가 발생해야 한다 1`() {
        val profileImageUri = "http://test.com/profile/test.jpg"
        val nickname = "임의"

        val tbUser = getTbUser.apply {
            this.profileImageUri = profileImageUri
            this.nickname = nickname
            tbUserRepository.save(this)
        }

        tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo.apply {
            mId = 73742548
            userStatus = UserStatus.WITHDRAW
        })

        mvc.perform(MockMvcRequestBuilders.put("$prefix/$API_VERSION_3_0/profile/modify")
                            .headers(getHeaders(tbUser.mId))
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(UserSnsRequest(
                                    profileImageUri = profileImageUri,
                                    nickname = nickname
                            ))))
                .andDo(MockMvcResultHandlers.print())
                .checkError(ResponseCode.INACTIVE_USER)
    }

    @Test
    fun `PUT) UserProfile - 탈퇴한 mId면 에러가 발생해야 한다 2`() {
        val profileImageUri = "http://test.com/profile/test.jpg"
        val nickname = "임의"

        val tbUser = getTbUser.apply {
            this.profileImageUri = profileImageUri
            this.nickname = nickname
            tbUserRepository.save(this)
        }

        tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo.apply {
            mId = 73742548
            userStatus = UserStatus.WITHDRAW
        })

        mvc.perform(MockMvcRequestBuilders.put("$prefix/$API_VERSION_3_0/profile/modify")
                            .headers(getHeaders(tbUser.mId))
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(UserSnsRequest(
                                    profileImageUri = profileImageUri,
                                    nickname = nickname
                            ))))
                .andDo(MockMvcResultHandlers.print())
                .checkError(ResponseCode.INACTIVE_USER)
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
                            .content(objectMapper.writeValueAsString(UserSnsRequest(
                                    profileImageUri = profileImageUri,
                                    nickname = nickname
                            ))))
                .andExpect(MockMvcResultMatchers.status().isOk)
                .andDo(MockMvcResultHandlers.print())
                .checkData("isSuccess", true)
                .checkData("userName", "임의")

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
            this.chgDt = changeDate
            this.useNicknameYn = YnFlag.Const.N
            tbUserRepository.save(this)
        }

        tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo.apply {
            mId = tbUser.mId
        })

        mvc.perform(MockMvcRequestBuilders.put("$prefix/$API_VERSION_3_0/profile/modify")
                            .headers(getHeaders(tbUser.mId))
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(UserSnsRequest(
                                    profileImageUri = changeProfileImageUri
                            ))))
                .andExpect(MockMvcResultMatchers.status().isOk)
                .andDo(MockMvcResultHandlers.print())
                .checkData("isSuccess", true)
                .checkData("userName", "리뷰리뷰")

        tbUserRepository.findByMId(tbUser.mId)!!.also {
            println(it.toString())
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

        mvc.perform(MockMvcRequestBuilders.put("$prefix/$API_VERSION_3_0/profile/modify")
                            .headers(getHeaders(tbUser.mId))
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(UserSnsRequest())))
                .andDo(MockMvcResultHandlers.print())
                .checkError(ResponseCode.HAVE_NOT_REQUIRE_PARAMETER, "필수값이 빠져 있습니다.")

        tbUserRepository.findByMId(tbUser.mId)!!.also {
            assertEquals(profileImageUri, it.profileImageUri)
            assertEquals("실명", it.nickname)
            assertEquals(changeDate, it.chgDt)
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

        mvc.perform(MockMvcRequestBuilders.put("$prefix/$API_VERSION_3_0/profile/modify")
                            .headers(getHeaders(tbUser.mId))
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(UserSnsRequest(
                                    nickname = "닉네임"
                            ))))
                .andExpect(MockMvcResultMatchers.status().isOk)
                .andDo(MockMvcResultHandlers.print())
                .checkData("isSuccess", true)
                .checkData("userName", "닉네임")

        tbUserRepository.findByMId(tbUser.mId)!!.also {
            assertEquals(profileImageUri, it.profileImageUri)
            assertEquals("닉네임", it.nickname)
            assertNotEquals(changeDate, it.chgDt)
        }
    }

    @Test
    fun `GET) UserWritableProductList, 헤더에 mId 없을 경우`() {

        mvc.perform(MockMvcRequestBuilders.get("$prefix/$API_VERSION_3_0/product/writable"))
                .andDo(MockMvcResultHandlers.print())
                .checkError(ResponseCode.REQUIRE_LOGIN)
    }

    @Test
    fun `GET) UserWritableProductList - 탈퇴한 mId면 에러가 발생해야 한다 1`() {
        tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo.apply {
            mId = 73742548
            userStatus = UserStatus.WITHDRAW
        })

        mvc.perform(MockMvcRequestBuilders.get("$prefix/$API_VERSION_3_0/product/writable")
                            .headers(getHeaders))
                .andDo(MockMvcResultHandlers.print())
                .checkError(ResponseCode.INACTIVE_USER)
    }

    @Test
    fun `GET) UserWritableProductList - 탈퇴한 mId면 에러가 발생해야 한다 2`() {
        tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo.apply {
            mId = 73742548
            userStatus = UserStatus.WITHDRAW_DONE
        })

        mvc.perform(MockMvcRequestBuilders.get("$prefix/$API_VERSION_3_0/product/writable")
                            .headers(getHeaders))
                .andDo(MockMvcResultHandlers.print())
                .checkError(ResponseCode.INACTIVE_USER)
    }

    @Test
    fun `GET) UserWritableProductList, limit 이 없을 경우`() {
        setAllData()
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
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.writableReviews.userWritableProducts[1].orderOptionNo",
                                                          Matchers.`is`(64531)))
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
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.writableReviews.userWritableProducts[2].orderOptionNo",
                                                          Matchers.`is`(64530)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.writableReviews.userWritableProducts[2].thumbnailUri",
                                                          Matchers.`is`("https://internal.example.com/wmp-product/6/839/100018396/100018396_small.jpg")))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.writableReviews.userWritableProducts[2].productName",
                                                          Matchers.`is`("[TEST/머핀] 아침식사대용 / 맛있는머핀")))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.writableReviews.userWritableProducts[2].paymentDate",
                                                          Matchers.`is`("2020.01.22")))
    }

    @Test
    fun `GET) UserWritableProductList,  page, limit 가 있을 경우`() {
        setAllData()
        setBasicProdInfoFromProduct(73742548)

        mvc.perform(MockMvcRequestBuilders.get("$prefix/$API_VERSION_3_0/product/writable")
                            .headers(getHeaders)
                            .param("page", "2")
                            .param("limit", "3")
                            .param("startDate", "2020-01-01")
                            .param("endDate", "2021-01-31")
        )
                .andExpect(MockMvcResultMatchers.status().isOk)
                .andDo(MockMvcResultHandlers.print())
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.writableReviews.writableCount", Matchers.`is`(5)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.writableReviews.userWritableProducts",
                                                          Matchers.hasSize<Int>(2)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.writableReviews.userWritableProducts[0].orderNo",
                                                          Matchers.`is`(190394)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.writableReviews.userWritableProducts[0].productNo",
                                                          Matchers.`is`(100017825)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.writableReviews.userWritableProducts[0].orderOptionNo",
                                                          Matchers.`is`(64529)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.writableReviews.userWritableProducts[0].thumbnailUri",
                                                          Matchers.`is`("https://internal.example.com/wmp-product/5/782/100017825/100017825_small.jpg")))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.writableReviews.userWritableProducts[0].productName",
                                                          Matchers.`is`("[TEST]출고일미정 상품4")))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.writableReviews.userWritableProducts[0].paymentDate",
                                                          Matchers.`is`("2020.01.22")))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.writableReviews.userWritableProducts[1].orderNo",
                                                          Matchers.`is`(190393)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.writableReviews.userWritableProducts[1].productNo",
                                                          Matchers.`is`(100017825)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.writableReviews.userWritableProducts[1].orderOptionNo",
                                                          Matchers.`is`(64528)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.writableReviews.userWritableProducts[1].thumbnailUri",
                                                          Matchers.`is`("https://internal.example.com/wmp-product/5/782/100017825/100017825_small.jpg")))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.writableReviews.userWritableProducts[1].productName",
                                                          Matchers.`is`("[TEST]출고일미정 상품4")))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.writableReviews.userWritableProducts[1].paymentDate",
                                                          Matchers.`is`("2020.01.22")))
    }

    @Test
    fun `GET) UserWritableProductList,  limit 이 있을 경우`() {
        setAllData()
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
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.writableReviews.userWritableProducts[1].orderOptionNo",
                                                          Matchers.`is`(64531)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.writableReviews.userWritableProducts[1].thumbnailUri",
                                                          Matchers.`is`("https://internal.example.com/wmp-product/5/782/100017825/100017825_small.jpg")))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.writableReviews.userWritableProducts[1].productName",
                                                          Matchers.`is`("[TEST]출고일미정 상품4")))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.writableReviews.userWritableProducts[1].paymentDate",
                                                          Matchers.`is`("2020.01.22")))
    }

    @Test
    fun `GET) UserWritableProductList,  unreceived_reply_yn == 'N' 인 항목만 결과에서 빠져야 한다`() {
        setAllData()
        setBasicProdInfoFromProduct(73742548)

        mvc.perform(MockMvcRequestBuilders.get("$prefix/$API_VERSION_3_0/product/writable")
                            .headers(getHeaders)
                            .param("startDate", "2020-01-01")
                            .param("endDate", "2021-01-31")
        )
                .andExpect(MockMvcResultMatchers.status().isOk)
                .andDo(MockMvcResultHandlers.print())
                .checkData("writableReviews.writableCount", 5)
                .checkSize("writableReviews.userWritableProducts", 5)

        tbViewOrderShippingInfoRepository.save(
                tbViewOrderShippingInfoRepository.findByOrderOptNo(64532.toBigInteger())!!.apply {
                    unreceivedReplyYn = YnFlag.Const.N
                }
        )

        mvc.perform(MockMvcRequestBuilders.get("$prefix/$API_VERSION_3_0/product/writable")
                            .headers(getHeaders)
                            .param("startDate", "2020-01-01")
                            .param("endDate", "2021-01-31")
        )
                .andExpect(MockMvcResultMatchers.status().isOk)
                .andDo(MockMvcResultHandlers.print())
                .checkData("writableReviews.writableCount", 4)
                .checkSize("writableReviews.userWritableProducts", 4)

        tbViewOrderShippingInfoRepository.saveAll(
                listOf(
                        tbViewOrderShippingInfoRepository.findByOrderOptNo(64531.toBigInteger())!!.apply {
                            unreceivedReplyYn = null
                        },
                        tbViewOrderShippingInfoRepository.findByOrderOptNo(64530.toBigInteger())!!.apply {
                            unreceivedReplyYn = YnFlag.Const.Y
                        }
                )
        )

        mvc.perform(MockMvcRequestBuilders.get("$prefix/$API_VERSION_3_0/product/writable")
                            .headers(getHeaders)
                            .param("startDate", "2020-01-01")
                            .param("endDate", "2021-01-31")
        )
                .andExpect(MockMvcResultMatchers.status().isOk)
                .andDo(MockMvcResultHandlers.print())
                .checkData("writableReviews.writableCount", 4)
                .checkSize("writableReviews.userWritableProducts", 4)
    }

    @Test
    fun `GET) UserWritableProductList,  검색기간에 따라 결과가 달라야 한다`() {
        setAllData()
        setBasicProdInfoFromProduct(73742548)

        mvc.perform(
                MockMvcRequestBuilders.get("$prefix/$API_VERSION_3_0/product/writable")
                        .headers(getHeaders)
                        .param("startDate", "2020-01-01")
                        .param("endDate", "2021-01-31")
        )
                .andExpect(MockMvcResultMatchers.status().isOk)
                .andDo(MockMvcResultHandlers.print())
                .checkData("writableReviews.writableCount", 5)
                .checkSize("writableReviews.userWritableProducts", 5)

        mvc.perform(
                MockMvcRequestBuilders.get("$prefix/$API_VERSION_3_0/product/writable")
                        .headers(getHeaders)
                        .param("startDate", "2020-07-01")
                        .param("endDate", "2021-01-31")
        )
                .andExpect(MockMvcResultMatchers.status().isOk)
                .andDo(MockMvcResultHandlers.print())
                .checkData("writableReviews.writableCount", 0)
                .checkSize("writableReviews.userWritableProducts", 0)
    }

    @Test
    fun `GET) UserWritableProductList,  검색기간은 1년을 넘을 수 없다`() {
        setAllData()
        setBasicProdInfoFromProduct(73742548)

        mvc.perform(
                MockMvcRequestBuilders.get("$prefix/$API_VERSION_3_0/product/writable")
                        .headers(getHeaders)
                        .param("startDate", "2020-01-01")
                        .param("endDate", "2021-03-31")
        )
                .andDo(MockMvcResultHandlers.print())
                .checkError(ResponseCode.NOT_VALID_RANGE)
    }

    @Test
    fun `GET) UserWritableProductList, 검색 기간이 없으면 기본값으로 3개월 간의 상품을 조회해야 한다`() {
        setAllData()
        setBasicProdInfoFromProduct(73742548)
        setOrderShippingInfoOrderDt()

        val testDate = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy.MM.dd"))

        mvc.perform(MockMvcRequestBuilders.get("$prefix/$API_VERSION_3_0/product/writable")
                            .headers(getHeaders)
        )
                .andExpect(MockMvcResultMatchers.status().isOk)
                .andDo(MockMvcResultHandlers.print())
                .andExpect(MockMvcResultMatchers.status().isOk)
                .andDo(MockMvcResultHandlers.print())
                .checkData("writableReviews.writableCount", 5)
                .checkSize("writableReviews.userWritableProducts", 5)
                .checkData("writableReviews.userWritableProducts[0].orderNo", 190397)
                .checkData("writableReviews.userWritableProducts[0].productNo", 100075000)
                .checkData("writableReviews.userWritableProducts[0].orderOptionNo", 64532)
                .checkData("writableReviews.userWritableProducts[0].thumbnailUri",
                           "https://internal.example.com/wmp-product/0/500/100075000/100075000_small.jpg")
                .checkData("writableReviews.userWritableProducts[0].productName", "[test] 상품3")
                .checkData("writableReviews.userWritableProducts[0].paymentDate", testDate)
                .checkData("writableReviews.userWritableProducts[1].orderNo", 190396)
                .checkData("writableReviews.userWritableProducts[1].productNo", 100017825)
                .checkData("writableReviews.userWritableProducts[1].orderOptionNo", 64531)
                .checkData("writableReviews.userWritableProducts[1].thumbnailUri",
                           "https://internal.example.com/wmp-product/5/782/100017825/100017825_small.jpg")
                .checkData("writableReviews.userWritableProducts[1].productName", "[TEST]출고일미정 상품4")
                .checkData("writableReviews.userWritableProducts[1].paymentDate", testDate)
                .checkData("writableReviews.userWritableProducts[2].orderNo", 190395)
                .checkData("writableReviews.userWritableProducts[2].productNo", 100018396)
                .checkData("writableReviews.userWritableProducts[2].orderOptionNo", 64530)
                .checkData("writableReviews.userWritableProducts[2].thumbnailUri",
                           "https://internal.example.com/wmp-product/6/839/100018396/100018396_small.jpg")
                .checkData("writableReviews.userWritableProducts[2].productName", "[TEST/머핀] 아침식사대용 / 맛있는머핀")
                .checkData("writableReviews.userWritableProducts[2].paymentDate", testDate)
    }

    @Category(TestV4::class)
    @Test
    fun `GET) UserProfileInfo, 사용자가 차단한 리뷰어의 프로필을 조회하면 리뷰가 미노출되어야 한다`() {
        setAllData()

        val tbUser = getTbUser.apply {
            this.mId = 73742549

            tbUserRepository.save(this)
        }
        tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo.apply {
            mId = tbUser.mId
        })
        setBasicProdInfoFromReview(tbUser.mId)

        mvc.perform(MockMvcRequestBuilders.get("$prefix/$API_VERSION_3_0/profile/{mId}", encryptMId)
                            .headers(getHeaders)
        )
                .andExpect(MockMvcResultMatchers.status().isOk)
                .andDo(MockMvcResultHandlers.print())
                .checkData("user.isBanned", false)
                .checkData("user.profileImageUri",
                           ReviewUtil.getRoutedProfileImageUrl("test.jpg", 1))
                .checkData("user.userName", "리뷰리뷰")
                .checkData("user.userRanking", "1,000+")
                .checkData("user.helpfulCount", 1)
                .checkData("reviews.reviewCount", 5)
                .checkSize("reviews.userReviews", 5)

        mvc.perform(MockMvcRequestBuilders.post("$prefix/$API_VERSION_3_0/{mId}/ban", encryptMId)
                            .headers(getHeaders)
        )
                .andExpect(MockMvcResultMatchers.status().isOk)

        mvc.perform(MockMvcRequestBuilders.get("$prefix/$API_VERSION_3_0/profile/{mId}", encryptMId)
                            .headers(getHeaders)
        )
                .andExpect(MockMvcResultMatchers.status().isOk)
                .andDo(MockMvcResultHandlers.print())
                .checkData("user.isBanned", true)
                .checkData("reviews.reviewCount", 5)
                .checkSize("reviews.userReviews", 0)
    }

    @Category(TestV4::class)
    @Test
    fun `GET) UserReviewList, 사용자가 차단한 리뷰어의 리뷰를 조회하면 리뷰가 미노출되어야 한다`() {
        setAllData()

        tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo.apply {
            mId = 73742549
        })
        setBasicProdInfoFromReview(73742549)

        mvc.perform(MockMvcRequestBuilders.get("$prefix/$API_VERSION_3_0/review/{mId}", encryptMId)
                            .headers(getHeaders)
        )
                .andExpect(MockMvcResultMatchers.status().isOk)
                .andDo(MockMvcResultHandlers.print())
                .checkData("reviewCount", 5)
                .checkSize("userReviews", 5)

        mvc.perform(MockMvcRequestBuilders.post("$prefix/$API_VERSION_3_0/{mId}/ban", encryptMId)
                            .headers(getHeaders)
        )
                .andExpect(MockMvcResultMatchers.status().isOk)

        mvc.perform(MockMvcRequestBuilders.get("$prefix/$API_VERSION_3_0/review/{mId}", encryptMId)
                            .headers(getHeaders)
        )
                .andExpect(MockMvcResultMatchers.status().isOk)
                .andDo(MockMvcResultHandlers.print())
                .checkData("reviewCount", 5)
                .checkSize("userReviews", 0)
    }

    @Category(TestV4::class)
    @Test
    fun `POST) UserBan, 사용자가 본인을 차단할 수 없어야 한다`() {
        setAllData()

        tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo.apply {
            mId = 73742549
        })

        mvc.perform(MockMvcRequestBuilders.post("$prefix/$API_VERSION_3_0/{mId}/ban", encryptMId)
                            .headers(getHeaders.apply {
                                set(WmpHeaderKey.MID, "73742549")
                            })
        )
                .andDo(MockMvcResultHandlers.print())
                .checkError(ResponseCode.CAN_NOT_BAN_MYSELF)
    }

    @Category(TestV4::class)
    @Test
    fun `POST) UserBan, 유효하지 않은 사용자를 차단할 수 없어야 한다`() {
        mvc.perform(MockMvcRequestBuilders.post("$prefix/$API_VERSION_3_0/{mId}/ban", encryptMId)
                            .headers(getHeaders)
        )
                .andDo(MockMvcResultHandlers.print())
                .checkError(ResponseCode.INACTIVE_USER)
    }

    @Test
    fun `PUT) UserBanCancel, 리뷰 목록에서 리뷰의 사용자를 차단 해제하면 해당 리뷰 정보를 전송해주어야 한다`() {
        setAllData()

        val tbViewBasicMemberInfo = tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo.apply {
            mId = 73742549
        })
        setBasicProdInfoFromReview(73742549)

        tbUserBanRepository.save(DefaultObjectCreator.getTbUserBan.apply {
            bannedMId = tbViewBasicMemberInfo.mId
            banMId = 73742548
        })

        val tbReview = tbReviewRepository.findByReviewMIdAndDelYn(73742549, YnFlag.Const.N)[0]

        mvc.perform(MockMvcRequestBuilders.put("$prefix/$API_VERSION_3_0/{mId}/ban/cancel", encryptMId)
                            .headers(getHeaders)
                            .contentType(MediaType.APPLICATION_JSON)
                            .param("reviewSeq", tbReview.reviewSeq.toString())
        )
                .andExpect(MockMvcResultMatchers.status().isOk)
                .andDo(MockMvcResultHandlers.print())
                .checkData("isSuccess", true)
                .checkData("review.reviewSeq", tbReview.reviewSeq!!.toInt())
                .checkData("review.productName", tbReview.prodNm)
                .checkData("review.optionName", tbReview.optTitle)
                .checkData("review.reviewContent", tbReview.reviewContent)
                .checkData("review.mId", encryptMId)
                .checkData("review.isBlind", false)
                .checkData("review.isBanned", false)
    }

    @Test
    fun `PUT) UserBanCancel, 프로필 홈에서 사용자를 차단 해제하면 해당 리뷰 정보를 전송하지 말아야 한다`() {
        setAllData()

        val tbViewBasicMemberInfo = tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo.apply {
            mId = 73742549
        })

        tbUserBanRepository.save(DefaultObjectCreator.getTbUserBan.apply {
            bannedMId = tbViewBasicMemberInfo.mId
            banMId = 73742548
        })

        mvc.perform(MockMvcRequestBuilders.put("$prefix/$API_VERSION_3_0/{mId}/ban/cancel", encryptMId)
                            .headers(getHeaders)
        )
                .andExpect(MockMvcResultMatchers.status().isOk)
                .andDo(MockMvcResultHandlers.print())
                .checkData("isSuccess", true)
                .doesNotExist("review")
    }

    @Test
    fun `PUT) UserBanCancel, 리뷰 목록에서 리뷰의 사용자를 차단 해제해도 해당 리뷰 정보가 존재하지 않으면 리뷰 정보를 전송하지 말아야 한다`() {
        setAllData()

        val tbViewBasicMemberInfo = tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo.apply {
            mId = 73742549
        })

        tbUserBanRepository.save(DefaultObjectCreator.getTbUserBan.apply {
            bannedMId = tbViewBasicMemberInfo.mId
            banMId = 73742548
        })

        mvc.perform(MockMvcRequestBuilders.put("$prefix/$API_VERSION_3_0/{mId}/ban/cancel", encryptMId)
                            .headers(getHeaders)
                            .contentType(MediaType.APPLICATION_JSON)
                            .param("reviewSeq", "1111")
        )
                .andExpect(MockMvcResultMatchers.status().isOk)
                .andDo(MockMvcResultHandlers.print())
                .checkData("isSuccess", true)
                .doesNotExist("review")
    }
}