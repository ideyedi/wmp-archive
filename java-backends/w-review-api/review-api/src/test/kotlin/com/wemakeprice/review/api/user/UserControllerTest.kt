package com.wemakeprice.review.api.user

import com.fasterxml.jackson.databind.ObjectMapper
import com.nhaarman.mockitokotlin2.whenever
import com.wemakeprice.green.web.client.header.WmpHeaderKey
import com.wemakeprice.review.DefaultObjectCreator
import com.wemakeprice.review.DefaultObjectCreator.getTbReview
import com.wemakeprice.review.DefaultObjectCreator.getTbReviewAttachFile
import com.wemakeprice.review.DefaultObjectCreator.getTbUserRankingDaily
import com.wemakeprice.review.DefaultObjectCreator.getTbViewBasicMemberInfo
import com.wemakeprice.review.DefaultObjectCreator.getTbViewBasicProdInfo
import com.wemakeprice.review.DefaultObjectCreator.getTbViewOrderShippingInfo
import com.wemakeprice.review.abstracts.*
import com.wemakeprice.review.api.mobile.controller.MyPageReviewData
import com.wemakeprice.review.api.service.StopwordService
import com.wemakeprice.review.api.user.dto.UserRequest
import com.wemakeprice.review.api.user.enums.UserProfileKey
import com.wemakeprice.review.common.ReviewUtil.getRoutedProfileImageUrl
import com.wemakeprice.review.common.constants.API_VERSION_2_0
import com.wemakeprice.review.common.constants.API_VERSION_2_2
import com.wemakeprice.review.constants.UserStatus
import com.wemakeprice.review.core.ResponseCode
import com.wemakeprice.review.dao.wmp_review.entity.TbReview
import com.wemakeprice.review.dao.wmp_review.repository.*
import com.wemakeprice.review.dto.model.StopwordModel
import com.wemakeprice.review.enums.YnFlag
import com.wemakeprice.review.lib.ReviewCryptoUtil
import com.wemakeprice.review.lib.TestV4
import com.wemakeprice.review.lib.mocker.Upload20ApiMocker
import com.wemakeprice.review.lib.toDate
import com.wemakeprice.review.version
import org.hamcrest.Matchers
import org.junit.Before
import org.junit.Ignore
import org.junit.Test
import org.junit.experimental.categories.Category
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.mock.mockito.MockBean
import org.springframework.http.HttpHeaders
import org.springframework.http.HttpStatus
import org.springframework.http.MediaType
import org.springframework.mock.web.MockMultipartFile
import org.springframework.restdocs.headers.HeaderDocumentation
import org.springframework.restdocs.headers.HeaderDocumentation.headerWithName
import org.springframework.restdocs.mockmvc.MockMvcRestDocumentation
import org.springframework.restdocs.payload.PayloadDocumentation
import org.springframework.restdocs.payload.PayloadDocumentation.fieldWithPath
import org.springframework.restdocs.request.RequestDocumentation.partWithName
import org.springframework.restdocs.request.RequestDocumentation.requestParts
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders
import org.springframework.test.web.servlet.result.MockMvcResultHandlers
import org.springframework.test.web.servlet.result.MockMvcResultMatchers
import java.io.File
import java.io.FileInputStream
import java.net.URLEncoder
import java.time.LocalDate
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals

class UserControllerTest : ReviewControllerTestAbstract() {
    @Autowired
    private lateinit var tbUserRepository: TbUserRepository

    @Autowired
    private lateinit var tbViewBasicMemberInfoRepository: TbViewBasicMemberInfoRepository

    @Autowired
    private lateinit var tbUserRankingDailyRepository: TbUserRankingDailyRepository

    @Autowired
    private lateinit var tbReviewRepository: TbReviewRepository

    @Autowired
    private lateinit var tbReviewAttachFileRepository: TbReviewAttachFileRepository

    @Autowired
    private lateinit var tbViewBasicProdInfoRepository: TbViewBasicProdInfoRepository

    @Autowired
    private lateinit var tbViewOrderShippingInfoRepository: TbViewOrderShippingInfoRepository

    @MockBean
    private lateinit var stopwordService: StopwordService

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
        tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo)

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
    fun `GET) ValidNickname - 탈퇴한 mId면 에러가 발생해야 한다 1`() {
        tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo.apply {
            userStatus = UserStatus.WITHDRAW
        })

        mvc.perform(MockMvcRequestBuilders.get("$prefix/valid/{nickname}", "$#@$validTestUserName")
                            .headers(getHeaders))
                .andDo(MockMvcResultHandlers.print())
                .checkError(ResponseCode.INACTIVE_USER)
    }

    @Test
    fun `GET) ValidNickname - 탈퇴한 mId면 에러가 발생해야 한다 2`() {
        tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo.apply {
            userStatus = UserStatus.WITHDRAW_DONE
        })

        mvc.perform(MockMvcRequestBuilders.get("$prefix/valid/{nickname}", "$#@$validTestUserName")
                            .headers(getHeaders))
                .andDo(MockMvcResultHandlers.print())
                .checkError(ResponseCode.INACTIVE_USER)
    }

    @Test
    fun `GET) ValidNickname - 닉네임에 특수문자 포함`() {
        tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo)

        mvc.perform(MockMvcRequestBuilders.get("$prefix/valid/{nickname}", "$#@$validTestUserName")
                            .headers(getHeaders))
                .andDo(MockMvcResultHandlers.print())
                .checkError(ResponseCode.NOT_AVAILABLE_SPECIAL_CHARACTER)
    }

    @Test
    fun `GET) ValidNickname - 단모음은 입력할 수 없다`() {
        tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo)

        mvc.perform(MockMvcRequestBuilders.get("$prefix/valid/{nickname}", URLEncoder.encode("ㅋ", "UTF-8"))
                            .headers(getHeaders))
                .andDo(MockMvcResultHandlers.print())
                .checkError(ResponseCode.NOT_AVAILABLE_SPECIAL_CHARACTER)
    }

    @Test
    fun `GET) ValidNickname - 단모음이 포함된 단어는 입력할 수 없다`() {
        tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo)

        mvc.perform(MockMvcRequestBuilders.get("$prefix/valid/{nickname}", URLEncoder.encode("하이ㅇ놉", "UTF-8"))
                            .headers(getHeaders))
                .andDo(MockMvcResultHandlers.print())
                .checkError(ResponseCode.NOT_AVAILABLE_SPECIAL_CHARACTER)
    }

    @Test
    fun `GET) ValidNickname - 단자음은 입력할 수 없다`() {
        tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo)

        mvc.perform(MockMvcRequestBuilders.get("$prefix/valid/{nickname}", URLEncoder.encode("ㅏ", "UTF-8"))
                            .headers(getHeaders))
                .andDo(MockMvcResultHandlers.print())
                .checkError(ResponseCode.NOT_AVAILABLE_SPECIAL_CHARACTER)
    }

    @Test
    fun `GET) ValidNickname - 단자음이 포함된 단어는 입력할 수 없다`() {
        tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo)

        mvc.perform(MockMvcRequestBuilders.get("$prefix/valid/{nickname}", URLEncoder.encode("하이ㅣ놉", "UTF-8"))
                            .headers(getHeaders))
                .andDo(MockMvcResultHandlers.print())
                .checkError(ResponseCode.NOT_AVAILABLE_SPECIAL_CHARACTER)
    }

    @Test
    fun `GET) ValidNickname - 닉네임이 6자보다 많음`() {
        tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo)

        mvc.perform(MockMvcRequestBuilders.get("$prefix/valid/{nickname}", "111$validTestUserName")
                            .headers(getHeaders))
                .andDo(MockMvcResultHandlers.print())
                .checkError(ResponseCode.NOT_VALID_RANGE, "")
    }

    @Test
    fun `GET) ValidNickname - 같은 닉네임이 있음`() {
        tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo)
        tbUserRepository.save(getTbUser)

        mvc.perform(MockMvcRequestBuilders.get("$prefix/valid/{nickname}", validTestUserName)
                            .headers(getHeaders))
                .andDo(MockMvcResultHandlers.print())
                .checkError(ResponseCode.EXIST_USER_NAME)
    }

    @Test
    fun `GET) ValidNickname - 닉네임 앞 뒤에 공백 제거 후 같은 유저명이 있음`() {
        tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo)
        tbUserRepository.save(getTbUser)

        mvc.perform(MockMvcRequestBuilders.get("$prefix/valid/{nickname}", " $validTestUserName ")
                            .headers(getHeaders))
                .andDo(MockMvcResultHandlers.print())
                .checkError(ResponseCode.EXIST_USER_NAME)
    }

    @Test
    fun `GET) ValidNickname - 닉네임에 금칙어 포함`() {
        whenever(
                stopwordService.stopWordList
        ).then {
            listOf(StopwordModel("황사포함"))
        }

        tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo)

        mvc.perform(MockMvcRequestBuilders.get("$prefix/valid/{nickname}", URLEncoder.encode("황사포함", "UTF-8"))
                            .headers(getHeaders))
                .andDo(MockMvcResultHandlers.print())
                .checkError(ResponseCode.INCLUDE_BANNED_WORD)
    }

    @Test
    fun `GET) ValidNickname - 타인이 선점하고 실명을 사용중이라도 내가 사용할 수는 없다 `() {
        tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo)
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
        tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo)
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
        tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo)

        mvc.perform(MockMvcRequestBuilders.get("$prefix/valid/{nickname}", " $validTestUserName ")
                            .headers(getHeaders))
                .andDo(MockMvcResultHandlers.print())
                .andExpect(MockMvcResultMatchers.status().isOk)
                .checkData("isSuccess", true)
    }

    @Test
    fun `GET) ValidNickname - 통과`() {
        tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo)

        mvc.perform(MockMvcRequestBuilders.get("$prefix/valid/{nickname}", validTestUserName)
                            .headers(getHeaders))
                .andDo(MockMvcResultHandlers.print())
                .andExpect(MockMvcResultMatchers.status().isOk)
                .checkData("isSuccess", true)
    }

    @Test
    fun `GET) UserProfileInfo(본인), 헤더에 mId 없을 경우`() {
        mvc.perform(MockMvcRequestBuilders.get("$prefix/profile"))
                .andDo(MockMvcResultHandlers.print())
                .checkError(ResponseCode.REQUIRE_LOGIN)
    }

    @Test
    fun `GET) UserProfileInfo(본인), PathVariable 로 mId 가 없음`() {
        setAllData()
        setBasicProdInfoFromReview(73742548)

        mvc.perform(MockMvcRequestBuilders.get("$prefix/profile/")
                            .headers(getHeaders)
        )
                .andExpect(MockMvcResultMatchers.status().isOk)
                .andDo(MockMvcResultHandlers.print())
                .checkData("user.profileImageUri",
                           getRoutedProfileImageUrl("30/202001/15/jhwdopvvqhn0kwf0.jpg", 1))
                .checkData("user.isRealName", false)
                .checkData("user.userName", "김소니아")
                .checkData("user.nickname", "김소니아")
                .checkData("user.userRanking", "104")
                .checkData("user.userRankingVariance", 96)
                .checkData("user.helpfulCount", 0)
                .checkData("user.badge.userRanking", "top500")
                .checkData("reviews.reviewCount", 5)
                .checkSize("reviews.userReviews", 5)
                .checkData("reviews.userReviews[0].thumbnailUri",
                           "https://internal.example.com/wmp-product/2/486/465144862/465144862_small.jpg")
                .checkData("reviews.userReviews[0].satisfaction", 3)
                .checkData("reviews.userReviews[0].content", "옷이 작네요..마른분들에게 맞겟어요..질감은 나쁘지않아요 가격이 저렴한거 생각하면^^")
                .checkData("writableReviews.writableCount", 5)
                .checkSize("writableReviews.userWritableProducts", 5)
                .checkData("writableReviews.userWritableProducts[0].orderNo", 190397)
                .checkData("writableReviews.userWritableProducts[0].productNo", 100075000)
                .checkData("writableReviews.userWritableProducts[0].optionNo", 3663372)
                .checkData("writableReviews.userWritableProducts[0].thumbnailUri",
                           "https://internal.example.com/wmp-product/0/500/100075000/100075000_small.jpg")
                .checkData("writableReviews.userWritableProducts[0].productName", "[test] 상품3")
                .checkData("writableReviews.userWritableProducts[0].paymentDate", "2020.01.22")
                .checkData("registerReviewGuideMessage", "작성시 유의사항")
                .checkData("blindReasonMessage[0]", "작성한 구매후기가 운영원칙에 위배될 경우 노출되지 않습니다.")
                .checkData("blindReasonMessage[1]", "구매후기 내용에 대한 책임은 작성자에게 있으며, 등록된 상품 페이지에 노출될 수 있습니다.")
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

        tbUserRepository.save(tbUserRepository.findByMId(73742549)!!.apply {
            exposeNameYn = YnFlag.Const.N
        })
        tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo.apply {
            mId = 73742549
        })
        setBasicProdInfoFromReview(73742549)

        mvc.perform(MockMvcRequestBuilders.get("$prefix/profile/{mId}", encryptMId)
                            .headers(getHeaders(73742549)))
                .andExpect(MockMvcResultMatchers.status().isOk)
                .andDo(MockMvcResultHandlers.print())
                .checkData("isMine", true)
                .checkData("user.isRealName", false)
                .checkData("user.profileImageUri",
                           getRoutedProfileImageUrl("30/202001/15/jhwdopvvqhn0kwf0.jpg", 1))
                .checkData("user.userName", "소니아")
                .checkData("user.nickname", "소니아")
                .checkData("user.userRanking", "1,000+")
                .doesNotExist("user.userRankingVariance")
                .checkData("user.helpfulCount", 1)
                .checkData("reviews.reviewCount", 5)
                .checkSize("reviews.userReviews", 5)
                .checkData("reviews.userReviews[0].thumbnailUri",
                           "https://internal.example.com/wmp-product/8/350/399543508/399543508_small.jpg")
                .checkData("reviews.userReviews[0].satisfaction", 5)
                .checkData("reviews.userReviews[0].content", "싸게 잘 샀어요 쟁여두고 먹기 좋아요")
                .checkData("writableReviews.writableCount", 0)
                .checkSize("writableReviews.userWritableProducts", 0)
                .checkData("registerReviewGuideMessage", "작성시 유의사항")
                .checkData("blindReasonMessage[0]", "작성한 구매후기가 운영원칙에 위배될 경우 노출되지 않습니다.")
                .checkData("blindReasonMessage[1]", "구매후기 내용에 대한 책임은 작성자에게 있으며, 등록된 상품 페이지에 노출될 수 있습니다.")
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

        tbUserRepository.save(tbUserRepository.findByMId(73742549)!!.apply {
            exposeNameYn = YnFlag.Const.N
        })
        tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo.apply {
            mId = 73742549
        })
        setBasicProdInfoFromReview(73742549)

        mvc.perform(MockMvcRequestBuilders.get("$prefix/profile/{mId}", encryptMId))
                .andExpect(MockMvcResultMatchers.status().isOk)
                .andDo(MockMvcResultHandlers.print())
                .checkData("isMine", false)
                .checkData("user.isRealName", false)
                .checkData("user.profileImageUri",
                           getRoutedProfileImageUrl("30/202001/15/jhwdopvvqhn0kwf0.jpg", 1))
                .checkData("user.userName", "소니아")
                .checkData("user.nickname", "소니아")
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
    fun `GET) UserProfileInfo(타인) - 탈퇴한 mId면 에러가 발생해야 한다`() {
        val tbUser = tbUserRepository.save(getTbUser.apply {
            mId = 73742549
            exposeNameYn = YnFlag.Const.N
        })
        tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo.apply {
            mId = tbUser.mId
            userStatus = UserStatus.WITHDRAW_DONE
        })

        mvc.perform(MockMvcRequestBuilders.get("$prefix/profile/{mId}", encryptMId))
                .andDo(MockMvcResultHandlers.print())
                .checkError(ResponseCode.INACTIVE_USER)
    }

    @Test
    fun `GET) UserProfileInfoByKey - 지정되지 않은 키로 조회하면 에러가 발생해야 한다`() {
        val tbUser = tbUserRepository.save(getTbUser.apply {
            mId = 73742549
            exposeNameYn = YnFlag.Const.N
        })
        tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo.apply {
            mId = tbUser.mId
        })

        mvc.perform(
                MockMvcRequestBuilders.get(
                        "$prefix/profile/{mId}/{userProfileKey}",
                        tbUser.mId,
                        "unknownKey"
                )
        )
                .andDo(MockMvcResultHandlers.print())
                .checkError(ResponseCode.TYPE_MISMATCH_EXCEPTION)
    }

    @Test
    fun `GET) UserProfileInfoByKey - OK`() {
        val tbUser = tbUserRepository.save(getTbUser.apply {
            mId = 73742549
            exposeNameYn = YnFlag.Const.N
        })
        tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo.apply {
            mId = tbUser.mId
        })

        mvc.perform(
                MockMvcRequestBuilders.get(
                        "$prefix/profile/{mId}/{userProfileKey}",
                        tbUser.mId,
                        UserProfileKey.PROFILE_IMAGE.name
                )
        )
                .andDo(MockMvcResultHandlers.print())
                .checkData("", tbUser.profileImageUri)
    }

    @Test
    fun `GET) UserProfileInfo, tb_user에 없는 유저의 프로필 접근 (이메일 가입)`() {
        tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo.apply {
            mId = 12345678
            userId = "eml@1575454317976"
            email = "b6ee4649bae1285661386b65a952e0dbf087b66e4103c89acef8467ce63da261"
        })

        mvc.perform(MockMvcRequestBuilders.get("$prefix/profile/{mId}", ReviewCryptoUtil.encrypt(12345678)))
                .andExpect(MockMvcResultMatchers.status().isOk)
                .andDo(MockMvcResultHandlers.print())
                .checkData("user.userName", "mel*****")
    }

    @Test
    fun `GET) UserProfileInfo, tb_user에 없는 유저가 본인의 프로필 접근 (이메일 가입)`() {
        tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo.apply {
            mId = 12345678
            userId = "eml@1575454317976"
            email = "b6ee4649bae1285661386b65a952e0dbf087b66e4103c89acef8467ce63da261"
        })

        mvc.perform(MockMvcRequestBuilders.get("$prefix/profile")
                            .headers(getHeaders(12345678)))
                .andExpect(MockMvcResultMatchers.status().isOk)
                .andDo(MockMvcResultHandlers.print())
                .checkData("user.userName", "mel*****")
    }

    @Test
    fun `GET) UserProfileInfo, tb_user에 없는 유저의 프로필 접근`() {
        tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo.apply {
            mId = 12345678
            userId = "newuser"
            email = "b6ee4649bae1285661386b65a952e0dbf087b66e4103c89acef8467ce63da261"
        })

        mvc.perform(MockMvcRequestBuilders.get("$prefix/profile/{mId}", ReviewCryptoUtil.encrypt(12345678)))
                .andExpect(MockMvcResultMatchers.status().isOk)
                .andDo(MockMvcResultHandlers.print())
                .checkData("user.userName", "new****")
    }

    @Test
    fun `GET) UserProfileInfo, tb_user에 없는 유저가 본인의 프로필 접근`() {
        tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo.apply {
            mId = 12345678
            userId = "ne"
            email = "b6ee4649bae1285661386b65a952e0dbf087b66e4103c89acef8467ce63da261"
        })

        mvc.perform(MockMvcRequestBuilders.get("$prefix/profile")
                            .headers(getHeaders(12345678)))
                .andExpect(MockMvcResultMatchers.status().isOk)
                .andDo(MockMvcResultHandlers.print())
                .checkData("user.userName", "n*")
    }

    @Test
    fun `GET) UserProfileInfo, 본인 프로필 접근, 유저 ID 변경분 반영`() {
        tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo.apply {
            mId = 12345678
            userId = "eml@1575454317976"
            email = "b6ee4649bae1285661386b65a952e0dbf087b66e4103c89acef8467ce63da261"
        })

        mvc.perform(MockMvcRequestBuilders.get("$prefix/profile")
                            .headers(getHeaders(12345678)))
                .andExpect(MockMvcResultMatchers.status().isOk)
                .andDo(MockMvcResultHandlers.print())
                .checkData("user.userName", "mel*****")

        tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo.apply {
            mId = 12345678
            userId = "eml@15770814109"
            email = "fb65f2554e5ceb65764a880feefdf3790bd3f5a158a7e2552d722d73a4fb3851"
        })

        mvc.perform(MockMvcRequestBuilders.get("$prefix/profile")
                            .headers(getHeaders(12345678)))
                .andExpect(MockMvcResultMatchers.status().isOk)
                .andDo(MockMvcResultHandlers.print())
                .checkData("user.userName", "hsh**")

        tbUserRepository.save(tbUserRepository.findByMId(12345678)!!.apply {
            useNicknameYn = YnFlag.Const.Y
            nickname = "ccmain"
        })

        mvc.perform(MockMvcRequestBuilders.get("$prefix/profile")
                            .headers(getHeaders(12345678)))
                .andExpect(MockMvcResultMatchers.status().isOk)
                .andDo(MockMvcResultHandlers.print())
                .checkData("user.userName", "ccmain")

    }

    @Test
    fun `GET) UserProfileInfo, 유저의 프로필 접근, 유저 ID 변경분 반영`() {
        tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo.apply {
            mId = 12345678
            userId = "newuser"
            email = "b6ee4649bae1285661386b65a952e0dbf087b66e4103c89acef8467ce63da261"
        })

        mvc.perform(MockMvcRequestBuilders.get("$prefix/profile/{mId}", ReviewCryptoUtil.encrypt(12345678)))
                .andExpect(MockMvcResultMatchers.status().isOk)
                .andDo(MockMvcResultHandlers.print())
                .checkData("user.userName", "new****")

        tbUserRepository.findByMId(12345678).run {
            assertEquals("new****", this!!.nickname)
        }

        tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo.apply {
            mId = 12345678
            userId = "morpheus"
            email = "b6ee4649bae1285661386b65a952e0dbf087b66e4103c89acef8467ce63da261"
        })

        mvc.perform(MockMvcRequestBuilders.get("$prefix/profile/{mId}", ReviewCryptoUtil.encrypt(12345678)))
                .andExpect(MockMvcResultMatchers.status().isOk)
                .andDo(MockMvcResultHandlers.print())
                .checkData("user.userName", "mor*****")

        tbUserRepository.findByMId(12345678).run {
            assertEquals("mor*****", this!!.nickname)
        }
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

        mvc.perform(MockMvcRequestBuilders.get("$prefix/profile/{mId}", ReviewCryptoUtil.encrypt(userMId))
                            .headers(getHeaders))
                .andExpect(MockMvcResultMatchers.status().isOk)
                .andDo(MockMvcResultHandlers.print())
                .checkData("user.userRanking", "1,000")
                .checkData("user.userRankingVariance", 0)

        tbUserRankingDailyRepository.save(getTbUserRankingDaily.apply {
            mId = userMId
            ranking = 700
            rankingDate = LocalDate.now().minusDays(1).toDate()
        })

        mvc.perform(MockMvcRequestBuilders.get("$prefix/profile/{mId}", ReviewCryptoUtil.encrypt(userMId))
                            .headers(getHeaders))
                .andExpect(MockMvcResultMatchers.status().isOk)
                .andDo(MockMvcResultHandlers.print())
                .checkData("user.userRanking", "1,000")
                .checkData("user.userRankingVariance", -300)
    }

    @Test
    fun `GET) UserWritableProductList, 헤더에 mId 없을 경우`() {

        mvc.perform(MockMvcRequestBuilders.get("$prefix/product/writable"))
                .andDo(MockMvcResultHandlers.print())
                .checkError(ResponseCode.REQUIRE_LOGIN)
    }

    @Test
    fun `GET) UserWritableProductList - 탈퇴한 mId면 에러가 발생해야 한다 1`() {
        tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo.apply {
            mId = 73742548
            userStatus = UserStatus.WITHDRAW
        })

        mvc.perform(MockMvcRequestBuilders.get("$prefix/product/writable")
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

        mvc.perform(MockMvcRequestBuilders.get("$prefix/product/writable")
                            .headers(getHeaders))
                .andDo(MockMvcResultHandlers.print())
                .checkError(ResponseCode.INACTIVE_USER)
    }

    @Test
    fun `GET) UserWritableProductList, limit 이 없을 경우`() {
        setAllData()
        setBasicProdInfoFromProduct(73742548)

        mvc.perform(MockMvcRequestBuilders.get("$prefix/product/writable")
                            .headers(getHeaders)
        )
                .andExpect(MockMvcResultMatchers.status().isOk)
                .andDo(MockMvcResultHandlers.print())
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.writableCount", Matchers.`is`(5)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.userWritableProducts",
                                                          Matchers.hasSize<Int>(5)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.userWritableProducts[0].orderNo",
                                                          Matchers.`is`(190397)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.userWritableProducts[0].productNo",
                                                          Matchers.`is`(100075000)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.userWritableProducts[0].orderOptionNo",
                                                          Matchers.`is`(64532)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.userWritableProducts[0].thumbnailUri",
                                                          Matchers.`is`("https://internal.example.com/wmp-product/0/500/100075000/100075000_small.jpg")))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.userWritableProducts[0].productName",
                                                          Matchers.`is`("[test] 상품3")))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.userWritableProducts[0].paymentDate",
                                                          Matchers.`is`("2020.01.22")))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.userWritableProducts[1].orderNo",
                                                          Matchers.`is`(190396)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.userWritableProducts[1].productNo",
                                                          Matchers.`is`(100017825)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.userWritableProducts[1].orderOptionNo",
                                                          Matchers.`is`(64531)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.userWritableProducts[1].thumbnailUri",
                                                          Matchers.`is`("https://internal.example.com/wmp-product/5/782/100017825/100017825_small.jpg")))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.userWritableProducts[1].productName",
                                                          Matchers.`is`("[TEST]출고일미정 상품4")))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.userWritableProducts[1].paymentDate",
                                                          Matchers.`is`("2020.01.22")))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.userWritableProducts[2].orderNo",
                                                          Matchers.`is`(190395)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.userWritableProducts[2].productNo",
                                                          Matchers.`is`(100018396)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.userWritableProducts[2].orderOptionNo",
                                                          Matchers.`is`(64530)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.userWritableProducts[2].thumbnailUri",
                                                          Matchers.`is`("https://internal.example.com/wmp-product/6/839/100018396/100018396_small.jpg")))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.userWritableProducts[2].productName",
                                                          Matchers.`is`("[TEST/머핀] 아침식사대용 / 맛있는머핀")))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.userWritableProducts[2].paymentDate",
                                                          Matchers.`is`("2020.01.22")))
    }

    @Test
    fun `GET) UserWritableProductList,  page, limit 가 있을 경우`() {
        setAllData()
        setBasicProdInfoFromProduct(73742548)

        mvc.perform(MockMvcRequestBuilders.get("$prefix/product/writable")
                            .headers(getHeaders)
                            .param("page", "2")
                            .param("limit", "3")
        )
                .andExpect(MockMvcResultMatchers.status().isOk)
                .andDo(MockMvcResultHandlers.print())
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.writableCount", Matchers.`is`(5)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.userWritableProducts",
                                                          Matchers.hasSize<Int>(2)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.userWritableProducts[0].orderNo",
                                                          Matchers.`is`(190394)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.userWritableProducts[0].productNo",
                                                          Matchers.`is`(100017825)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.userWritableProducts[0].orderOptionNo",
                                                          Matchers.`is`(64529)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.userWritableProducts[0].thumbnailUri",
                                                          Matchers.`is`("https://internal.example.com/wmp-product/5/782/100017825/100017825_small.jpg")))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.userWritableProducts[0].productName",
                                                          Matchers.`is`("[TEST]출고일미정 상품4")))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.userWritableProducts[0].paymentDate",
                                                          Matchers.`is`("2020.01.22")))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.userWritableProducts[1].orderNo",
                                                          Matchers.`is`(190393)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.userWritableProducts[1].productNo",
                                                          Matchers.`is`(100017825)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.userWritableProducts[1].orderOptionNo",
                                                          Matchers.`is`(64528)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.userWritableProducts[1].thumbnailUri",
                                                          Matchers.`is`("https://internal.example.com/wmp-product/5/782/100017825/100017825_small.jpg")))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.userWritableProducts[1].productName",
                                                          Matchers.`is`("[TEST]출고일미정 상품4")))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.userWritableProducts[1].paymentDate",
                                                          Matchers.`is`("2020.01.22")))
    }

    @Test
    fun `GET) UserWritableProductList,  limit 이 있을 경우`() {
        setAllData()
        setBasicProdInfoFromProduct(73742548)

        mvc.perform(MockMvcRequestBuilders.get("$prefix/product/writable")
                            .headers(getHeaders)
                            .param("limit", "2")
        )
                .andExpect(MockMvcResultMatchers.status().isOk)
                .andDo(MockMvcResultHandlers.print())
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.writableCount", Matchers.`is`(5)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.userWritableProducts",
                                                          Matchers.hasSize<Int>(2)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.userWritableProducts[0].orderNo",
                                                          Matchers.`is`(190397)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.userWritableProducts[0].productNo",
                                                          Matchers.`is`(100075000)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.userWritableProducts[0].orderOptionNo",
                                                          Matchers.`is`(64532)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.userWritableProducts[0].thumbnailUri",
                                                          Matchers.`is`("https://internal.example.com/wmp-product/0/500/100075000/100075000_small.jpg")))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.userWritableProducts[0].productName",
                                                          Matchers.`is`("[test] 상품3")))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.userWritableProducts[0].paymentDate",
                                                          Matchers.`is`("2020.01.22")))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.userWritableProducts[1].orderNo",
                                                          Matchers.`is`(190396)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.userWritableProducts[1].productNo",
                                                          Matchers.`is`(100017825)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.userWritableProducts[1].orderOptionNo",
                                                          Matchers.`is`(64531)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.userWritableProducts[1].thumbnailUri",
                                                          Matchers.`is`("https://internal.example.com/wmp-product/5/782/100017825/100017825_small.jpg")))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.userWritableProducts[1].productName",
                                                          Matchers.`is`("[TEST]출고일미정 상품4")))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.userWritableProducts[1].paymentDate",
                                                          Matchers.`is`("2020.01.22")))
    }

    @Test
    fun `GET) UserWritableProductList,  unreceived_reply_yn == 'N' 인 항목만 결과에서 빠져야 한다`() {
        setAllData()
        setBasicProdInfoFromProduct(73742548)

        mvc.perform(MockMvcRequestBuilders.get("$prefix/product/writable")
                            .headers(getHeaders)
        )
                .andExpect(MockMvcResultMatchers.status().isOk)
                .andDo(MockMvcResultHandlers.print())
                .checkData("writableCount", 5)
                .checkSize("userWritableProducts", 5)

        tbViewOrderShippingInfoRepository.save(
                tbViewOrderShippingInfoRepository.findByOrderOptNo(64532.toBigInteger())!!.apply {
                    unreceivedReplyYn = YnFlag.Const.N
                }
        )

        mvc.perform(MockMvcRequestBuilders.get("$prefix/product/writable")
                            .headers(getHeaders)
        )
                .andExpect(MockMvcResultMatchers.status().isOk)
                .andDo(MockMvcResultHandlers.print())
                .checkData("writableCount", 4)
                .checkSize("userWritableProducts", 4)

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

        mvc.perform(MockMvcRequestBuilders.get("$prefix/product/writable")
                            .headers(getHeaders)
        )
                .andExpect(MockMvcResultMatchers.status().isOk)
                .andDo(MockMvcResultHandlers.print())
                .checkData("writableCount", 4)
                .checkSize("userWritableProducts", 4)
    }

    @Test
    fun `GET) UserReviewList(본인), 헤더에 mId 없을 경우`() {
        mvc.perform(MockMvcRequestBuilders.get("$prefix/review"))
                .andDo(MockMvcResultHandlers.print())
                .checkError(ResponseCode.REQUIRE_LOGIN)
    }

    @Test
    fun `GET) UserReviewList(본인) - 정상 호출`() {
        setAllData()
        setBasicProdInfoFromReview(73742548)

        mvc.perform(MockMvcRequestBuilders.get("$prefix/review")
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
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.userReviews[0].content",
                                                          Matchers.`is`("옷이 작네요..마른분들에게 맞겟어요..질감은 나쁘지않아요 가격이 저렴한거 생각하면^^")))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.userReviews[1].thumbnailUri",
                                                          Matchers.`is`("https://internal.example.com/wmp-product/0/951/397769510/397769510_small.jpg")))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.userReviews[1].satisfaction",
                                                          Matchers.`is`(5)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.userReviews[1].content",
                                                          Matchers.`is`("가정집에서 초는 직접 불키우는 거 아니라는 말 듣규 원래 사려고 알아보는 중에 리퍼특가 떠서 9900원에 저렴하게 샀습니다. 다른 딜에 양초1개 포함에 12900원도 있었는데 집에 양초가 넉넉하여 이거 샀어요. 배송하루만에 왔어요. 상품상태도 리퍼인줄 모르겠어요. 딱히 거슬리는 부분 없이 동작 잘 되네요. 감사합니당")))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.userReviews[2].thumbnailUri",
                                                          Matchers.`is`("https://internal.example.com/wmp-product/1/474/100364741/100364741_small.jpg")))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.userReviews[2].satisfaction",
                                                          Matchers.`is`(1)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.userReviews[2].content",
                                                          Matchers.`is`("배추김치가 맛있어서 같이 구매햇는데 실망이네요~고추장에 버무린거 같아요~색깔도 허옇게 보기에도 맛이 없어보여요~")))
    }

    @Test
    fun `GET) UserReviewList(타인) - 로그인 유저와 찾는 유저가 달라도 정상 호출 돼야 한다`() {
        setAllData()
        tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo.apply {
            mId = 73742549
        })
        setBasicProdInfoFromReview(73742549)

        mvc.perform(MockMvcRequestBuilders.get("$prefix/review/{mId}", encryptMId)
                            .headers(getHeaders)
        )
                .andExpect(MockMvcResultMatchers.status().isOk)
                .andDo(MockMvcResultHandlers.print())
                .checkData("reviewCount", 5)
                .checkSize("userReviews", 5)
                .checkData("userReviews[0].thumbnailUri",
                           "https://internal.example.com/wmp-product/8/350/399543508/399543508_small.jpg")
                .checkData("userReviews[0].satisfaction", 5)
                .checkData("userReviews[0].content", "싸게 잘 샀어요 쟁여두고 먹기 좋아요")
                .checkData("userReviews[1].thumbnailUri",
                           "https://internal.example.com/wmp-product/0/071/102860710/102860710_small.jpg")
                .checkData("userReviews[1].satisfaction", 5)
                .checkData("userReviews[1].content",
                           "후기 보고 기대 많이 했는데 제 입엔 많이 달고 평범한 맛이네요ㅎㅎ 처음엔 좀 실망해서 한 열흘 안 먹다가 아까워서 한번씩 꺼내 먹는데 점점 적응 되긴 합니다. 초코 앞에서 망설여 본 적은 처음이었어요ㅋㅋ 애들은 진짜 좋아하겠네요.  몇 알씩 먹고 넣어두기 좋아요. 부드러운 킷캣 느낌. 포장은 깨진 곳 없이 잘 왔었어요.")
                .checkData("userReviews[2].thumbnailUri",
                           "https://internal.example.com/wmp-product/2/464/350494642/350494642_small.jpg")
                .checkData("userReviews[2].satisfaction", 5)
                .checkData("userReviews[2].content", "내의 안쪽이 기모라 따뜻하고 색상도 아주 만족합니다")
    }

    @Test
    fun `GET) UserReviewList(타인), page와 limit 가 있으면 그 페이지에 limit 만큼 보여져야 한다`() {
        setAllData()

        tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo.apply {
            mId = 73742549
        })
        setBasicProdInfoFromReview(73742549)

        mvc.perform(MockMvcRequestBuilders.get("$prefix/review/{mId}", encryptMId)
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
                .checkData("userReviews[0].content", "싸게 잘 샀어요 쟁여두고 먹기 좋아요")
                .checkData("userReviews[1].thumbnailUri",
                           "https://internal.example.com/wmp-product/0/071/102860710/102860710_small.jpg")
                .checkData("userReviews[1].satisfaction", 5)
                .checkData("userReviews[1].content",
                           "후기 보고 기대 많이 했는데 제 입엔 많이 달고 평범한 맛이네요ㅎㅎ 처음엔 좀 실망해서 한 열흘 안 먹다가 아까워서 한번씩 꺼내 먹는데 점점 적응 되긴 합니다. 초코 앞에서 망설여 본 적은 처음이었어요ㅋㅋ 애들은 진짜 좋아하겠네요.  몇 알씩 먹고 넣어두기 좋아요. 부드러운 킷캣 느낌. 포장은 깨진 곳 없이 잘 왔었어요.")
                .checkData("userReviews[2].thumbnailUri",
                           "https://internal.example.com/wmp-product/2/464/350494642/350494642_small.jpg")
                .checkData("userReviews[2].satisfaction", 5)
                .checkData("userReviews[2].content", "내의 안쪽이 기모라 따뜻하고 색상도 아주 만족합니다")
                .checkData("userReviews[3].thumbnailUri",
                           "https://internal.example.com/wmp-product/9/288/362562889/362562889_small.jpg")
                .checkData("userReviews[3].satisfaction", 5)
                .checkData("userReviews[3].content", "좋아요 배송도 상품도")

        mvc.perform(MockMvcRequestBuilders.get("$prefix/review/{mId}", encryptMId)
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
                .checkData("userReviews[0].content", "맛있어요\n땡초 새로나온거 완전 굿")
    }

    @Test
    fun `GET) UserReviewList(타인),  limit만 있으면 첫 페이지가 호출돼야 한다`() {
        setAllData()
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
                .checkData("reviewCount", 5)
                .checkSize("userReviews", 2)
                .checkData("userReviews[0].thumbnailUri",
                           "https://internal.example.com/wmp-product/8/350/399543508/399543508_small.jpg")
                .checkData("userReviews[0].satisfaction", 5)
                .checkData("userReviews[0].content", "싸게 잘 샀어요 쟁여두고 먹기 좋아요")
                .checkData("userReviews[1].thumbnailUri",
                           "https://internal.example.com/wmp-product/0/071/102860710/102860710_small.jpg")
                .checkData("userReviews[1].satisfaction", 5)
                .checkData("userReviews[1].content",
                           "후기 보고 기대 많이 했는데 제 입엔 많이 달고 평범한 맛이네요ㅎㅎ 처음엔 좀 실망해서 한 열흘 안 먹다가 아까워서 한번씩 꺼내 먹는데 점점 적응 되긴 합니다. 초코 앞에서 망설여 본 적은 처음이었어요ㅋㅋ 애들은 진짜 좋아하겠네요.  몇 알씩 먹고 넣어두기 좋아요. 부드러운 킷캣 느낌. 포장은 깨진 곳 없이 잘 왔었어요.")
    }

    @Test
    fun `GET) UserReviewList(타인) - 탈퇴한 mId면 에러가 발생해야 한다`() {
        val tbUser = tbUserRepository.save(getTbUser.apply {
            mId = 73742549
            exposeNameYn = YnFlag.Const.N
        })
        tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo.apply {
            mId = tbUser.mId
            userStatus = UserStatus.WITHDRAW_DONE
        })

        mvc.perform(MockMvcRequestBuilders.get("$prefix/review/{mId}", encryptMId))
                .andDo(MockMvcResultHandlers.print())
                .checkError(ResponseCode.INACTIVE_USER)
    }

    @Test
    fun `GET) UserWritableProductCount - 헤더에 mId 없음`() {
        mvc.perform(MockMvcRequestBuilders.get("$prefix/product/writable/count"))
                .andDo(MockMvcResultHandlers.print())
                .checkError(ResponseCode.REQUIRE_LOGIN)
    }

    @Test
    fun `GET) UserWritableProductCount - 탈퇴한 mId면 0이 리턴돼야 한다 1`() {
        tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo.apply {
            mId = 73742548
            userStatus = UserStatus.WITHDRAW
        })

        mvc.perform(MockMvcRequestBuilders.get("$prefix/product/writable/count")
                            .headers(getHeaders))
                .andDo(MockMvcResultHandlers.print())
                .checkData("", 0)
    }

    @Test
    fun `GET) UserWritableProductCount - 탈퇴한 mId면 0이 리턴돼야 한다 2`() {
        tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo.apply {
            mId = 73742548
            userStatus = UserStatus.WITHDRAW_DONE
        })

        mvc.perform(MockMvcRequestBuilders.get("$prefix/product/writable/count")
                            .headers(getHeaders))
                .andDo(MockMvcResultHandlers.print())
                .checkData("", 0)
    }

    @Test
    fun `GET) UserWritableProductCount - 해당 유저의 작성가능한 리뷰 개수가 보여야 한다`() {
        tbReviewRepository.deleteAllInBatch()
        tbViewOrderShippingInfoRepository.deleteAllInBatch()

        val headerMId = 1111L
        var reviewOptNo = 111.toBigInteger()
        var reviewOrderOptNo = getTbReview.also {
            tbReviewRepository.save(it)
        }.orderOptNo!!

        fun getNextOrderShippingInfo() = getTbViewOrderShippingInfo.apply {
            orderMId = headerMId
            optNo = reviewOptNo++
            orderOptNo = reviewOrderOptNo++
        }

        // orderOptNo로 등록된 리뷰가 있으면 카운트되지 않음
        tbViewOrderShippingInfoRepository.save(getNextOrderShippingInfo())
        tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo.apply {
            mId = 1111
        })

        mvc.perform(MockMvcRequestBuilders.get("$prefix/product/writable/count")
                            .headers(getHeaders(headerMId)))
                .andExpect(MockMvcResultMatchers.status().isOk)
                .andDo(MockMvcResultHandlers.print())
                .checkData("", 0)

        // 등록된 리뷰가 노출 중지 됐더라도 카운트되지 않음
        tbReviewRepository.save(getTbReview.apply {
            orderOptNo = reviewOrderOptNo
            exposureYn = YnFlag.Const.N
        })
        tbViewOrderShippingInfoRepository.save(getNextOrderShippingInfo())

        mvc.perform(MockMvcRequestBuilders.get("$prefix/product/writable/count")
                            .headers(getHeaders(headerMId)))
                .andExpect(MockMvcResultMatchers.status().isOk)
                .andDo(MockMvcResultHandlers.print())
                .checkData("", 0)

        // 등록된 리뷰가 블라인드 됐더라도 카운트되지 않음
        tbReviewRepository.save(getTbReview.apply {
            orderOptNo = reviewOrderOptNo
            blindYn = YnFlag.Const.Y
        })
        tbViewOrderShippingInfoRepository.save(getNextOrderShippingInfo())

        mvc.perform(MockMvcRequestBuilders.get("$prefix/product/writable/count")
                            .headers(getHeaders(headerMId)))
                .andExpect(MockMvcResultMatchers.status().isOk)
                .andDo(MockMvcResultHandlers.print())
                .checkData("", 0)

        // 등록된 리뷰가 삭제 됐더라도 카운트되지 않음
        tbReviewRepository.save(getTbReview.apply {
            orderOptNo = reviewOrderOptNo
            delYn = YnFlag.Const.Y
        })
        tbViewOrderShippingInfoRepository.save(getNextOrderShippingInfo())

        mvc.perform(MockMvcRequestBuilders.get("$prefix/product/writable/count")
                            .headers(getHeaders(headerMId)))
                .andExpect(MockMvcResultMatchers.status().isOk)
                .andDo(MockMvcResultHandlers.print())
                .checkData("", 0)

        // 아직 등록되지 않은 리뷰가 있으면 카운트
        tbViewOrderShippingInfoRepository.save(getNextOrderShippingInfo())

        mvc.perform(MockMvcRequestBuilders.get("$prefix/product/writable/count")
                            .headers(getHeaders(headerMId)))
                .andExpect(MockMvcResultMatchers.status().isOk)
                .andDo(MockMvcResultHandlers.print())
                .checkData("", 1)
    }

    @Test
    fun `GET) UserReviewCount - 탈퇴한 mId면 0이 리턴돼야 한다 1`() {
        tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo.apply {
            mId = 73742548
            userStatus = UserStatus.WITHDRAW
        })

        mvc.perform(MockMvcRequestBuilders.get("$prefix/review/count")
                            .headers(getHeaders))
                .andDo(MockMvcResultHandlers.print())
                .checkData("", 0)
    }

    @Test
    fun `GET) UserReviewCount - 탈퇴한 mId면 0이 리턴돼야 한다 2`() {
        tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo.apply {
            mId = 73742548
            userStatus = UserStatus.WITHDRAW_DONE
        })

        mvc.perform(MockMvcRequestBuilders.get("$prefix/review/count")
                            .headers(getHeaders))
                .andDo(MockMvcResultHandlers.print())
                .checkData("", 0)
    }

    @Test
    fun `GET) UserReviewCount - 해당 유저의 삭제되지 않은 모든 리뷰의 개수가 보여야 한다`() {
        tbReviewRepository.deleteAllInBatch()
        tbReviewRepository.saveAll(mutableListOf<TbReview>().also {
            for (idx in (1..5)) {
                it.add(getTbReview)
            }
            it.add(getTbReview.apply {
                blindYn = YnFlag.Const.Y
            })
            it.add(getTbReview.apply {
                blindYn = YnFlag.Const.Y
            })
            it.add(getTbReview.apply {
                blindYn = YnFlag.Const.Y
            })
            it.add(getTbReview.apply {
                exposureYn = YnFlag.Const.N
            })
            it.add(getTbReview.apply {
                exposureYn = YnFlag.Const.N
            })
            it.add(getTbReview.apply {
                delYn = YnFlag.Const.Y
            })
            it.add(getTbReview.apply {
                reviewMId = 1111
            })
            it.add(getTbReview.apply {
                reviewMId = 1112
                delYn = YnFlag.Const.Y
            })
        })
        tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo.apply {
            mId = 1345895
        })
        tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo.apply {
            mId = 1111
        })
        tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo.apply {
            mId = 1112
        })
        tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo.apply {
            mId = 1113
        })
        tbViewBasicProdInfoRepository.save(getTbViewBasicProdInfo)

        mvc.perform(MockMvcRequestBuilders.get("$prefix/review/count")
                            .headers(getHeaders(1345895)))
                .andExpect(MockMvcResultMatchers.status().isOk)
                .andDo(MockMvcResultHandlers.print())
                .checkData("", 8)

        mvc.perform(MockMvcRequestBuilders.get("$prefix/review/count")
                            .headers(getHeaders(1111)))
                .andExpect(MockMvcResultMatchers.status().isOk)
                .andDo(MockMvcResultHandlers.print())
                .checkData("", 1)

        mvc.perform(MockMvcRequestBuilders.get("$prefix/review/count")
                            .headers(getHeaders(1112)))
                .andExpect(MockMvcResultMatchers.status().isOk)
                .andDo(MockMvcResultHandlers.print())
                .checkData("", 0)

        mvc.perform(MockMvcRequestBuilders.get("$prefix/review/count")
                            .headers(getHeaders(1113)))
                .andExpect(MockMvcResultMatchers.status().isOk)
                .andDo(MockMvcResultHandlers.print())
                .checkData("", 0)
    }

    @Test
    fun `GET) UserReviewCount - 유저 정보가 없으면 에러가 발생해야 한다`() {
        mvc.perform(MockMvcRequestBuilders.get("$prefix/review/count"))
                .andDo(MockMvcResultHandlers.print())
                .checkError(ResponseCode.REQUIRE_LOGIN)
    }

    @Test
    fun `PUT) UserProfile - 헤더에 mId 없음`() {
        val profileImageUri = "http://test.com/profile/test.jpg"
        val isExposeName = false
        val nickname = "임의"

        mvc.perform(MockMvcRequestBuilders.put("$prefix/profile/modify")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(UserRequest(
                                    profileImageUri = profileImageUri,
                                    isExposeName = isExposeName,
                                    nickname = nickname
                            ))))
                .andDo(MockMvcResultHandlers.print())
                .checkError(ResponseCode.REQUIRE_LOGIN)
    }

    @Test
    fun `PUT) UserProfile - 탈퇴한 mId면 에러가 발생해야 한다 1`() {
        val profileImageUri = "http://test.com/profile/test.jpg"
        val isExposeName = false
        val nickname = "임의"

        val tbUser = getTbUser.apply {
            this.profileImageUri = profileImageUri
            this.exposeNameYn = YnFlag.Const.N
            this.nickname = nickname
            tbUserRepository.save(this)
        }

        tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo.apply {
            mId = 73742548
            userStatus = UserStatus.WITHDRAW
        })

        mvc.perform(MockMvcRequestBuilders.put("$prefix/profile/modify")
                            .headers(getHeaders(tbUser.mId))
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(UserRequest(
                                    profileImageUri = profileImageUri,
                                    isExposeName = isExposeName,
                                    nickname = nickname
                            ))))
                .andDo(MockMvcResultHandlers.print())
                .checkError(ResponseCode.INACTIVE_USER)
    }

    @Test
    fun `PUT) UserProfile - 탈퇴한 mId면 에러가 발생해야 한다 2`() {
        val profileImageUri = "http://test.com/profile/test.jpg"
        val isExposeName = false
        val nickname = "임의"

        val tbUser = getTbUser.apply {
            this.profileImageUri = profileImageUri
            this.exposeNameYn = YnFlag.Const.N
            this.nickname = nickname
            tbUserRepository.save(this)
        }

        tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo.apply {
            mId = 73742548
            userStatus = UserStatus.WITHDRAW
        })

        mvc.perform(MockMvcRequestBuilders.put("$prefix/profile/modify")
                            .headers(getHeaders(tbUser.mId))
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(UserRequest(
                                    profileImageUri = profileImageUri,
                                    isExposeName = isExposeName,
                                    nickname = nickname
                            ))))
                .andDo(MockMvcResultHandlers.print())
                .checkError(ResponseCode.INACTIVE_USER)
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
                .checkData("userName", "임의")
                .checkData("nickname", "임의")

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
                .checkData("nickname", "리뷰리뷰")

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
                .checkData("userName", "리뷰리뷰")
                .checkData("nickname", "리뷰리뷰")
                .doesNotExist("badge.hasRealName")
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

        mvc.perform(MockMvcRequestBuilders.put("$prefix/profile/modify")
                            .headers(getHeaders(tbUser.mId))
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(UserRequest(
                                    isExposeName = false
                            ))))
                .andDo(MockMvcResultHandlers.print())
                .checkError(ResponseCode.HAVE_NOT_REQUIRE_PARAMETER, "닉네임을 입력하세요.")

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
                .checkData("userName", "닉네임")
                .checkData("nickname", "닉네임")

        tbUserRepository.findByMId(tbUser.mId)!!.also {
            assertEquals(profileImageUri, it.profileImageUri)
            assertEquals(YnFlag.Const.N, it.exposeNameYn)
            assertEquals("닉네임", it.nickname)
            assertNotEquals(changeDate, it.chgDt)
        }
    }

    @Category(TestV4::class)
    @Test
    fun `유저 프로파일 이미지 업로드`() {
        upload20ApiMocker.setMyPageReviewGetUploadFileSeq(
                HttpStatus.OK,
                MyPageReviewData.getReviewImageUpload20AWSResponse
        )

        val mId = 73742548L
        tbUserRepository.save(getTbUser.apply {
            this.mId = mId
        })
        tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo.apply {
            this.mId = mId
        })

        mvc
                .perform(MockMvcRequestBuilders
                                 .multipart("$prefix/profile/image")
                                 .file(MockMultipartFile("file",
                                                         FileInputStream(File("src/test/resources/data/mobile/dog_image_sample.jpg"))
                                 ))
                                 .contentType("application/x-www-form-urlencoded;application/json;charset=UTF-8")
                                 .header("Accept", "application/json")
                                 .header(WmpHeaderKey.MID, mId))
                .andDo(MockMvcResultHandlers.print())
                .andExpect(MockMvcResultMatchers.status().isOk)
                .andDo(
                        MockMvcRestDocumentation.document(
                                "mypage-user-profile-image-write-$API_VERSION_2_0",
                                HeaderDocumentation.requestHeaders(
                                        headerWithName(WmpHeaderKey.MID).description(mId)
                                ),
                                requestParts(
                                        partWithName("file").description("이미지 파일")
                                ),
                                PayloadDocumentation.responseFields(
                                        fieldWithPath("data.uri").description("이미지 uri"),
                                        fieldWithPath("data.width").description("이미지 가로 사이즈(pixel)"),
                                        fieldWithPath("data.height").description("이미지 세로 사이즈(pixel)")
                                )
                        )
                )
    }

    @Test
    fun `GET) WritableCountAndProfileImg - 작성 가능한 구매후기 개수와 프로필이미지를 정상적으로 가져와야 한다`() {
        val headerMId = 1111L
        var reviewOptNo = 111.toBigInteger()
        var reviewOrderOptNo = getTbReview.also {
            tbReviewRepository.save(it)
        }.orderOptNo!!
        val profileImageUri = "http://test.com/profile/test.jpg"
        val nickname = "임의"

        tbUserRepository.save(getTbUser.apply {
            this.mId = 1111L
            this.profileImageUri = profileImageUri
            this.exposeNameYn = YnFlag.Const.N
            this.nickname = nickname
        })

        tbViewOrderShippingInfoRepository.save(getTbViewOrderShippingInfo.apply {
            this.orderMId = headerMId
            this.optNo = reviewOptNo
            this.orderOptNo = ++reviewOrderOptNo
        })

        tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo.apply {
            mId = 1111
        })

        mvc.perform(MockMvcRequestBuilders
                            .get("$prefix/$API_VERSION_2_2/wstyle/mypage/info")
                            .headers(getHeaders(headerMId))
                            .contentType(MediaType.APPLICATION_JSON))
                .andDo(MockMvcResultHandlers.print())
                .andExpect(MockMvcResultMatchers.status().isOk)
                .checkData("writableCount", 1)
                .checkData("profileImage", "http://test.com/profile/test.jpg")
                .andDo(
                        MockMvcRestDocumentation.document(
                                "wstyle-mypage-info-$API_VERSION_2_2",
                                HeaderDocumentation.requestHeaders(
                                        headerWithName(WmpHeaderKey.MID).description(headerMId)
                                ),
                                PayloadDocumentation.responseFields(
                                        fieldWithPath("data.writableCount").description("사용가능한 구매후기 수").version(
                                                API_VERSION_2_2),
                                        fieldWithPath("data.profileImage").description("프로필 이미지").version(
                                                API_VERSION_2_2).optional()
                                )
                        )
                )
    }

    @Test
    fun `GET) WritableCountAndProfileImg - orderOptNo로 등록된 리뷰가 있으면 카운트되지 않아야 한다`() {
        val headerMId = 1111L
        var reviewOptNo = 111.toBigInteger()
        var reviewOrderOptNo = getTbReview.also {
            tbReviewRepository.save(it)
        }.orderOptNo!!
        val profileImageUri = "http://test.com/profile/test.jpg"
        val nickname = "임의"

        tbUserRepository.save(getTbUser.apply {
            this.mId = 1111L
            this.profileImageUri = profileImageUri
            this.exposeNameYn = YnFlag.Const.N
            this.nickname = nickname
        })

        tbViewOrderShippingInfoRepository.save(getTbViewOrderShippingInfo.apply {
            this.orderMId = headerMId
            this.optNo = reviewOptNo
            this.orderOptNo = reviewOrderOptNo
        })

        tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo.apply {
            mId = 1111
        })

        mvc.perform(MockMvcRequestBuilders
                            .get("$prefix/$API_VERSION_2_2/wstyle/mypage/info")
                            .headers(getHeaders(headerMId))
                            .contentType(MediaType.APPLICATION_JSON))
                .andDo(MockMvcResultHandlers.print())
                .andExpect(MockMvcResultMatchers.status().isOk)
                .checkData("writableCount", 0)
                .checkData("profileImage", "http://test.com/profile/test.jpg")
    }

    @Test
    fun `GET) WritableCountAndProfileImg - tbUser에 프로필이미지 값이 없으면 response에 profileImage 필드가 제거되어야 한다`() {
        val headerMId = 1111L
        var reviewOptNo = 111.toBigInteger()
        var reviewOrderOptNo = getTbReview.also {
            tbReviewRepository.save(it)
        }.orderOptNo!!

        val nickname = "임의"

        tbUserRepository.save(getTbUser.apply {
            this.mId = 1111L
            this.profileImageUri = ""
            this.exposeNameYn = YnFlag.Const.N
            this.nickname = nickname
        })

        tbViewOrderShippingInfoRepository.save(getTbViewOrderShippingInfo.apply {
            this.orderMId = headerMId
            this.optNo = reviewOptNo
            this.orderOptNo = ++reviewOrderOptNo
        })

        tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo.apply {
            mId = 1111
        })

        mvc.perform(MockMvcRequestBuilders
                            .get("$prefix/$API_VERSION_2_2/wstyle/mypage/info")
                            .headers(getHeaders(headerMId))
                            .contentType(MediaType.APPLICATION_JSON))
                .andDo(MockMvcResultHandlers.print())
                .andExpect(MockMvcResultMatchers.status().isOk)
                .checkData("writableCount", 1)
    }

    @Test
    fun `GET) WritableCountAndProfileImg - tbUser가 null이면 response에 default 값이 전달 되어야 한다`() {
        val headerMId = 1111L
        var reviewOptNo = 111.toBigInteger()
        var reviewOrderOptNo = getTbReview.also {
            tbReviewRepository.save(it)
        }.orderOptNo!!

        val nickname = "임의"

        tbUserRepository.save(getTbUser.apply {
            this.mId = 1111L
            this.profileImageUri = ""
            this.exposeNameYn = YnFlag.Const.N
            this.nickname = nickname
        })

        tbViewOrderShippingInfoRepository.save(getTbViewOrderShippingInfo.apply {
            this.orderMId = headerMId
            this.optNo = reviewOptNo
            this.orderOptNo = ++reviewOrderOptNo
        })

        tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo.apply {
            mId = 1111
        })

        val headerMIdForTbUserNull = 1112L
        tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo.apply {
            this.mId = headerMIdForTbUserNull
        })
        mvc.perform(MockMvcRequestBuilders
                            .get("$prefix/$API_VERSION_2_2/wstyle/mypage/info")
                            .headers(getHeaders(headerMIdForTbUserNull))
                            .contentType(MediaType.APPLICATION_JSON))
                .andDo(MockMvcResultHandlers.print())
                .andExpect(MockMvcResultMatchers.status().isOk)
                .checkData("writableCount", 0)
                .doesNotExist("profileImage")
    }
}