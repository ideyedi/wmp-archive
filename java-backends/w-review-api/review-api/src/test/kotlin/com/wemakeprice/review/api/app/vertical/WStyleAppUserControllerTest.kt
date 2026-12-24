package com.wemakeprice.review.api.app.vertical

import com.fasterxml.jackson.databind.ObjectMapper
import com.wemakeprice.green.web.client.header.WmpHeaderKey
import com.wemakeprice.review.DefaultObjectCreator.getTbReviewAttachFile
import com.wemakeprice.review.DefaultObjectCreator.getTbUser
import com.wemakeprice.review.DefaultObjectCreator.getTbViewBasicMemberInfo
import com.wemakeprice.review.DefaultObjectCreator.getTbViewBasicProdInfo
import com.wemakeprice.review.abstracts.ReviewControllerTestAbstract
import com.wemakeprice.review.abstracts.checkError
import com.wemakeprice.review.api.user.UserTestData
import com.wemakeprice.review.api.user.dto.UserProfilesRequest
import com.wemakeprice.review.common.constants.API_CHANNEL_WSTYLE
import com.wemakeprice.review.core.ResponseCode
import com.wemakeprice.review.dao.wmp_review.repository.*
import com.wemakeprice.review.enums.OrderType
import com.wemakeprice.review.enums.ReviewChannel
import com.wemakeprice.review.enums.YnFlag
import org.hamcrest.Matchers
import org.junit.Before
import org.junit.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.http.HttpHeaders
import org.springframework.http.MediaType
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders
import org.springframework.test.web.servlet.result.MockMvcResultHandlers
import org.springframework.test.web.servlet.result.MockMvcResultMatchers
import java.math.BigInteger

class WStyleAppUserControllerTest : ReviewControllerTestAbstract() {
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

    private val prefix = "/app/$API_CHANNEL_WSTYLE/user"

    private val getHeaders
        get() = HttpHeaders().apply {
            set(WmpHeaderKey.MID, "73742548")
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
            it.forEachIndexed { i, item ->
                item.reviewSeq = null
                if (i > 0) {
                    item.reviewChannel = ReviewChannel.W_STYLE.name
                }
            }
        })

        tbReviewAttachFileRepository.saveAll(UserTestData.tbReviewAttachFiles.apply {
            this[0].reviewSeq = UserTestData.tbReviews[1].reviewSeq!!
        })
        tbViewOrderShippingInfoRepository.saveAll(UserTestData.tbViewOrderShippingInfos.apply {
            this.forEachIndexed { i, item ->
                if (item.orderOptNo != BigInteger.valueOf(64528)) {
                    item.orderType = OrderType.WST.name
                }
            }
        })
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
    fun `GET) UserWritableProductList - 작성가능 후기 - 헤더에 mId 없을 경우`() {
        ResponseCode.REQUIRE_LOGIN.also {
            mvc.perform(MockMvcRequestBuilders.get("$prefix/product/writable"))
                .andDo(MockMvcResultHandlers.print())
                .checkError(it)
        }
    }

    @Test
    fun `GET) UserWritableProductList - 작성가능 후기 - lastOrderSeq, limit 이 없을 경우`() {
        setBasicProdInfoFromProduct(73742548)

        mvc.perform(
            MockMvcRequestBuilders.get("$prefix/product/writable")
                .headers(getHeaders)
        )
            .andExpect(MockMvcResultMatchers.status().isOk)
            .andDo(MockMvcResultHandlers.print())
            .andExpect(MockMvcResultMatchers.jsonPath("$.data.writableReviews.writableCount", Matchers.`is`(4)))
            .andExpect(
                MockMvcResultMatchers.jsonPath(
                    "$.data.writableReviews.userWritableProducts",
                    Matchers.hasSize<Int>(4)
                )
            )
            .andExpect(
                MockMvcResultMatchers.jsonPath(
                    "$.data.writableReviews.userWritableProducts[0].orderNo",
                    Matchers.`is`(190397)
                )
            )
            .andExpect(
                MockMvcResultMatchers.jsonPath(
                    "$.data.writableReviews.userWritableProducts[0].productNo",
                    Matchers.`is`(100075000)
                )
            )
            .andExpect(
                MockMvcResultMatchers.jsonPath(
                    "$.data.writableReviews.userWritableProducts[0].optionNo",
                    Matchers.`is`(3663372)
                )
            )
            .andExpect(
                MockMvcResultMatchers.jsonPath(
                    "$.data.writableReviews.userWritableProducts[0].orderOptionNo",
                    Matchers.`is`(64532)
                )
            )
            .andExpect(
                MockMvcResultMatchers.jsonPath(
                    "$.data.writableReviews.userWritableProducts[0].thumbnailUri",
                    Matchers.`is`("https://internal.example.com/wmp-product/0/500/100075000/100075000_small.jpg")
                )
            )
            .andExpect(
                MockMvcResultMatchers.jsonPath(
                    "$.data.writableReviews.userWritableProducts[0].productName",
                    Matchers.`is`("[test] 상품3")
                )
            )
            .andExpect(
                MockMvcResultMatchers.jsonPath(
                    "$.data.writableReviews.userWritableProducts[0].paymentDate",
                    Matchers.`is`("2020.01.22")
                )
            )
            .andExpect(
                MockMvcResultMatchers.jsonPath(
                    "$.data.writableReviews.userWritableProducts[1].orderNo",
                    Matchers.`is`(190396)
                )
            )
            .andExpect(
                MockMvcResultMatchers.jsonPath(
                    "$.data.writableReviews.userWritableProducts[1].productNo",
                    Matchers.`is`(100017825)
                )
            )
            .andExpect(
                MockMvcResultMatchers.jsonPath(
                    "$.data.writableReviews.userWritableProducts[1].optionNo",
                    Matchers.`is`(3472981)
                )
            )
            .andExpect(
                MockMvcResultMatchers.jsonPath(
                    "$.data.writableReviews.userWritableProducts[1].thumbnailUri",
                    Matchers.`is`("https://internal.example.com/wmp-product/5/782/100017825/100017825_small.jpg")
                )
            )
            .andExpect(
                MockMvcResultMatchers.jsonPath(
                    "$.data.writableReviews.userWritableProducts[1].productName",
                    Matchers.`is`("[TEST]출고일미정 상품4")
                )
            )
            .andExpect(
                MockMvcResultMatchers.jsonPath(
                    "$.data.writableReviews.userWritableProducts[1].paymentDate",
                    Matchers.`is`("2020.01.22")
                )
            )
            .andExpect(
                MockMvcResultMatchers.jsonPath(
                    "$.data.writableReviews.userWritableProducts[2].orderNo",
                    Matchers.`is`(190395)
                )
            )
            .andExpect(
                MockMvcResultMatchers.jsonPath(
                    "$.data.writableReviews.userWritableProducts[2].productNo",
                    Matchers.`is`(100018396)
                )
            )
            .andExpect(
                MockMvcResultMatchers.jsonPath(
                    "$.data.writableReviews.userWritableProducts[2].optionNo",
                    Matchers.`is`(3476630)
                )
            )
            .andExpect(
                MockMvcResultMatchers.jsonPath(
                    "$.data.writableReviews.userWritableProducts[2].thumbnailUri",
                    Matchers.`is`("https://internal.example.com/wmp-product/6/839/100018396/100018396_small.jpg")
                )
            )
            .andExpect(
                MockMvcResultMatchers.jsonPath(
                    "$.data.writableReviews.userWritableProducts[2].productName",
                    Matchers.`is`("[TEST/머핀] 아침식사대용 / 맛있는머핀")
                )
            )
            .andExpect(
                MockMvcResultMatchers.jsonPath(
                    "$.data.writableReviews.userWritableProducts[2].paymentDate",
                    Matchers.`is`("2020.01.22")
                )
            )
    }

    @Test
    fun `GET) UserWritableProductList - 작성가능 후기 - lastOrderSeq 가 있을 경우`() {
        tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo.apply {
            mId = 73742548
        })
        setBasicProdInfoFromProduct(73742548)

        mvc.perform(
            MockMvcRequestBuilders.get("$prefix/product/writable")
                .headers(getHeaders)
                .param("lastOrderOptionNo", "64532")
        )
            .andExpect(MockMvcResultMatchers.status().isOk)
            .andDo(MockMvcResultHandlers.print())
            .andExpect(MockMvcResultMatchers.jsonPath("$.data.writableReviews.writableCount", Matchers.`is`(4)))
            .andExpect(
                MockMvcResultMatchers.jsonPath(
                    "$.data.writableReviews.userWritableProducts",
                    Matchers.hasSize<Int>(3)
                )
            )
            .andExpect(
                MockMvcResultMatchers.jsonPath(
                    "$.data.writableReviews.userWritableProducts[0].orderNo",
                    Matchers.`is`(190396)
                )
            )
            .andExpect(
                MockMvcResultMatchers.jsonPath(
                    "$.data.writableReviews.userWritableProducts[0].productNo",
                    Matchers.`is`(100017825)
                )
            )
            .andExpect(
                MockMvcResultMatchers.jsonPath(
                    "$.data.writableReviews.userWritableProducts[0].optionNo",
                    Matchers.`is`(3472981)
                )
            )
            .andExpect(
                MockMvcResultMatchers.jsonPath(
                    "$.data.writableReviews.userWritableProducts[0].thumbnailUri",
                    Matchers.`is`("https://internal.example.com/wmp-product/5/782/100017825/100017825_small.jpg")
                )
            )
            .andExpect(
                MockMvcResultMatchers.jsonPath(
                    "$.data.writableReviews.userWritableProducts[0].productName",
                    Matchers.`is`("[TEST]출고일미정 상품4")
                )
            )
            .andExpect(
                MockMvcResultMatchers.jsonPath(
                    "$.data.writableReviews.userWritableProducts[0].paymentDate",
                    Matchers.`is`("2020.01.22")
                )
            )
            .andExpect(
                MockMvcResultMatchers.jsonPath(
                    "$.data.writableReviews.userWritableProducts[1].orderNo",
                    Matchers.`is`(190395)
                )
            )
            .andExpect(
                MockMvcResultMatchers.jsonPath(
                    "$.data.writableReviews.userWritableProducts[1].productNo",
                    Matchers.`is`(100018396)
                )
            )
            .andExpect(
                MockMvcResultMatchers.jsonPath(
                    "$.data.writableReviews.userWritableProducts[1].optionNo",
                    Matchers.`is`(3476630)
                )
            )
            .andExpect(
                MockMvcResultMatchers.jsonPath(
                    "$.data.writableReviews.userWritableProducts[1].thumbnailUri",
                    Matchers.`is`("https://internal.example.com/wmp-product/6/839/100018396/100018396_small.jpg")
                )
            )
            .andExpect(
                MockMvcResultMatchers.jsonPath(
                    "$.data.writableReviews.userWritableProducts[1].productName",
                    Matchers.`is`("[TEST/머핀] 아침식사대용 / 맛있는머핀")
                )
            )
            .andExpect(
                MockMvcResultMatchers.jsonPath(
                    "$.data.writableReviews.userWritableProducts[1].paymentDate",
                    Matchers.`is`("2020.01.22")
                )
            )
            .andExpect(
                MockMvcResultMatchers.jsonPath(
                    "$.data.writableReviews.userWritableProducts[2].orderNo",
                    Matchers.`is`(190394)
                )
            )
            .andExpect(
                MockMvcResultMatchers.jsonPath(
                    "$.data.writableReviews.userWritableProducts[2].productNo",
                    Matchers.`is`(100017825)
                )
            )
            .andExpect(
                MockMvcResultMatchers.jsonPath(
                    "$.data.writableReviews.userWritableProducts[2].optionNo",
                    Matchers.`is`(3472981)
                )
            )
            .andExpect(
                MockMvcResultMatchers.jsonPath(
                    "$.data.writableReviews.userWritableProducts[2].thumbnailUri",
                    Matchers.`is`("https://internal.example.com/wmp-product/5/782/100017825/100017825_small.jpg")
                )
            )
            .andExpect(
                MockMvcResultMatchers.jsonPath(
                    "$.data.writableReviews.userWritableProducts[2].productName",
                    Matchers.`is`("[TEST]출고일미정 상품4")
                )
            )
            .andExpect(
                MockMvcResultMatchers.jsonPath(
                    "$.data.writableReviews.userWritableProducts[2].paymentDate",
                    Matchers.`is`("2020.01.22")
                )
            )
    }

    @Test
    fun `GET) UserWritableProductList - 작성가능 후기 - limit 이 있을 경우`() {
        setBasicProdInfoFromProduct(73742548)

        mvc.perform(
            MockMvcRequestBuilders.get("$prefix/product/writable")
                .headers(getHeaders)
                .param("limit", "2")
        )
            .andExpect(MockMvcResultMatchers.status().isOk)
            .andDo(MockMvcResultHandlers.print())
            .andExpect(MockMvcResultMatchers.jsonPath("$.data.writableReviews.writableCount", Matchers.`is`(4)))
            .andExpect(
                MockMvcResultMatchers.jsonPath(
                    "$.data.writableReviews.userWritableProducts",
                    Matchers.hasSize<Int>(2)
                )
            )
            .andExpect(
                MockMvcResultMatchers.jsonPath(
                    "$.data.writableReviews.userWritableProducts[0].orderNo",
                    Matchers.`is`(190397)
                )
            )
            .andExpect(
                MockMvcResultMatchers.jsonPath(
                    "$.data.writableReviews.userWritableProducts[0].productNo",
                    Matchers.`is`(100075000)
                )
            )
            .andExpect(
                MockMvcResultMatchers.jsonPath(
                    "$.data.writableReviews.userWritableProducts[0].optionNo",
                    Matchers.`is`(3663372)
                )
            )
            .andExpect(
                MockMvcResultMatchers.jsonPath(
                    "$.data.writableReviews.userWritableProducts[0].thumbnailUri",
                    Matchers.`is`("https://internal.example.com/wmp-product/0/500/100075000/100075000_small.jpg")
                )
            )
            .andExpect(
                MockMvcResultMatchers.jsonPath(
                    "$.data.writableReviews.userWritableProducts[0].productName",
                    Matchers.`is`("[test] 상품3")
                )
            )
            .andExpect(
                MockMvcResultMatchers.jsonPath(
                    "$.data.writableReviews.userWritableProducts[0].paymentDate",
                    Matchers.`is`("2020.01.22")
                )
            )
            .andExpect(
                MockMvcResultMatchers.jsonPath(
                    "$.data.writableReviews.userWritableProducts[1].orderNo",
                    Matchers.`is`(190396)
                )
            )
            .andExpect(
                MockMvcResultMatchers.jsonPath(
                    "$.data.writableReviews.userWritableProducts[1].productNo",
                    Matchers.`is`(100017825)
                )
            )
            .andExpect(
                MockMvcResultMatchers.jsonPath(
                    "$.data.writableReviews.userWritableProducts[1].optionNo",
                    Matchers.`is`(3472981)
                )
            )
            .andExpect(
                MockMvcResultMatchers.jsonPath(
                    "$.data.writableReviews.userWritableProducts[1].thumbnailUri",
                    Matchers.`is`("https://internal.example.com/wmp-product/5/782/100017825/100017825_small.jpg")
                )
            )
            .andExpect(
                MockMvcResultMatchers.jsonPath(
                    "$.data.writableReviews.userWritableProducts[1].productName",
                    Matchers.`is`("[TEST]출고일미정 상품4")
                )
            )
            .andExpect(
                MockMvcResultMatchers.jsonPath(
                    "$.data.writableReviews.userWritableProducts[1].paymentDate",
                    Matchers.`is`("2020.01.22")
                )
            )
    }

    @Test
    fun `GET) UserReviewList - 내가 작성한 후기 - 헤더에 mId 없을 경우`() {
        ResponseCode.REQUIRE_LOGIN.also {
            mvc.perform(MockMvcRequestBuilders.get("$prefix/review"))
                .andDo(MockMvcResultHandlers.print())
                .checkError(it)
        }
    }

    @Test
    fun `GET) UserReviewList - 내가 작성한 후기`() {
        tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo.apply {
            mId = 73742548
        })
        setBasicProdInfoFromReview(73742548)

        mvc.perform(
            MockMvcRequestBuilders.get("$prefix/review")
                .headers(getHeaders)
        )
            .andExpect(MockMvcResultMatchers.status().isOk)
            .andDo(MockMvcResultHandlers.print())

            .andExpect(MockMvcResultMatchers.jsonPath("$.data.reviews.reviewCount", Matchers.`is`(4)))
            .andExpect(
                MockMvcResultMatchers.jsonPath(
                    "$.data.reviews.userReviews",
                    Matchers.hasSize<Int>(4)
                )
            )
            .andExpect(
                MockMvcResultMatchers.jsonPath(
                    "$.data.reviews.userReviews[0].thumbnailUri",
                    Matchers.`is`("https://internal.example.com/wmp-product/2/486/465144862/465144862_small.jpg")
                )
            )
            .andExpect(
                MockMvcResultMatchers.jsonPath(
                    "$.data.reviews.userReviews[0].satisfaction",
                    Matchers.`is`(3)
                )
            )
            .andExpect(
                MockMvcResultMatchers.jsonPath(
                    "$.data.reviews.userReviews[0].content",
                    Matchers.`is`("옷이 작네요..마른분들에게 맞겟어요..질감은 나쁘지않아요 가격이 저렴한거 생각하면^^")
                )
            )
            .andExpect(
                MockMvcResultMatchers.jsonPath(
                    "$.data.reviews.userReviews[1].thumbnailUri",
                    Matchers.`is`("https://internal.example.com/wmp-product/0/951/397769510/397769510_small.jpg")
                )
            )
            .andExpect(
                MockMvcResultMatchers.jsonPath(
                    "$.data.reviews.userReviews[1].satisfaction",
                    Matchers.`is`(5)
                )
            )
            .andExpect(
                MockMvcResultMatchers.jsonPath(
                    "$.data.reviews.userReviews[1].content",
                    Matchers.`is`("가정집에서 초는 직접 불키우는 거 아니라는 말 듣규 원래 사려고 알아보는 중에 리퍼특가 떠서 9900원에 저렴하게 샀습니다. 다른 딜에 양초1개 포함에 12900원도 있었는데 집에 양초가 넉넉하여 이거 샀어요. 배송하루만에 왔어요. 상품상태도 리퍼인줄 모르겠어요. 딱히 거슬리는 부분 없이 동작 잘 되네요. 감사합니당")
                )
            )
            .andExpect(
                MockMvcResultMatchers.jsonPath(
                    "$.data.reviews.userReviews[2].thumbnailUri",
                    Matchers.`is`("https://internal.example.com/wmp-product/1/474/100364741/100364741_small.jpg")
                )
            )
            .andExpect(
                MockMvcResultMatchers.jsonPath(
                    "$.data.reviews.userReviews[2].satisfaction",
                    Matchers.`is`(1)
                )
            )
            .andExpect(
                MockMvcResultMatchers.jsonPath(
                    "$.data.reviews.userReviews[2].content",
                    Matchers.`is`("배추김치가 맛있어서 같이 구매햇는데 실망이네요~고추장에 버무린거 같아요~색깔도 허옇게 보기에도 맛이 없어보여요~")
                )
            )
    }

    @Test
    fun `POST) UserProfiles - 프로파일 정보`() {
        tbUserRepository.save(getTbUser)
        tbUserRepository.save(getTbUser.apply {
            mId = 11931115
            profileImageUri = ""
        })
        tbUserRepository.save(getTbUser.apply {
            mId = 11931116
        })
        tbUserRepository.save(getTbUser.apply {
            mId = 11931117
        })
        tbUserRepository.save(getTbUser.apply {
            mId = 11931118
        })
        tbUserRepository.save(getTbUser.apply {
            mId = 11931119
        })

        tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo.apply{
            mId = 11936338
        })
        tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo.apply {
            mId = 11931115
        })
        tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo.apply {
            mId = 11931116
        })
        tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo.apply {
            mId = 11931117
        })
        tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo.apply {
            mId = 11931118
        })
        tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo.apply {
            mId = 11931119
        })

        mvc.perform(
                MockMvcRequestBuilders.post("$prefix/profiles")
                        .headers(getHeaders)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(ObjectMapper().writeValueAsString(UserProfilesRequest(
                                midList = arrayListOf(11936338, 11931115, 11931116, 11931117, 11931118, 11931119)
                        )))
        )
                .andExpect(MockMvcResultMatchers.status().isOk)
                .andDo(MockMvcResultHandlers.print())
                .andExpect(
                        MockMvcResultMatchers.jsonPath(
                                "$.data",
                                Matchers.hasSize<Int>(6)
                        )
                )
                .andExpect(
                        MockMvcResultMatchers.jsonPath(
                                "$.data[1].profileImageUri",
                                Matchers.`is`("https://internal.example.com/profile/test.jpg")
                        )
                )
    }
}
