package com.wemakeprice.review.api.app.v4

import com.fasterxml.jackson.databind.ObjectMapper
import com.nhaarman.mockitokotlin2.any
import com.nhaarman.mockitokotlin2.doNothing
import com.nhaarman.mockitokotlin2.whenever
import com.wemakeprice.green.web.client.header.WmpHeaderKey
import com.wemakeprice.review.DefaultObjectCreator
import com.wemakeprice.review.DefaultObjectCreator.getTbReviewAttachFile
import com.wemakeprice.review.DefaultObjectCreator.getTbTopic
import com.wemakeprice.review.DefaultObjectCreator.getTbTopicReview
import com.wemakeprice.review.DefaultObjectCreator.getTbUserFollow
import com.wemakeprice.review.DefaultObjectCreator.getTbUserMarketingChannel
import com.wemakeprice.review.DefaultObjectCreator.getTbUserRecommendStore
import com.wemakeprice.review.DefaultObjectCreator.getTbUserReport
import com.wemakeprice.review.DefaultObjectCreator.getTbViewBasicMemberInfo
import com.wemakeprice.review.DefaultObjectCreator.getTbViewBasicProdInfo
import com.wemakeprice.review.abstracts.ReviewControllerTestAbstract
import com.wemakeprice.review.abstracts.checkData
import com.wemakeprice.review.abstracts.checkError
import com.wemakeprice.review.abstracts.checkSize
import com.wemakeprice.review.api.topic.v4.dto.FilterChipType
import com.wemakeprice.review.api.user.UserTestData
import com.wemakeprice.review.api.user.v4.UserServiceV4
import com.wemakeprice.review.api.user.v4.dto.*
import com.wemakeprice.review.common.MessageService
import com.wemakeprice.review.common.constants.API_VERSION_4_0
import com.wemakeprice.review.common.constants.ReviewExposeFlag
import com.wemakeprice.review.common.constants.TopicConstant
import com.wemakeprice.review.core.ResponseCode
import com.wemakeprice.review.dao.wmp_review.entity.*
import com.wemakeprice.review.dao.wmp_review.repository.*
import com.wemakeprice.review.enums.YnFlag
import com.wemakeprice.review.lib.ReviewCryptoUtil
import com.wemakeprice.review.lib.TestV4
import com.wemakeprice.review.lib.toDate
import org.hamcrest.Matchers
import org.junit.Before
import org.junit.Test
import org.junit.experimental.categories.Category
import org.mockito.Mockito
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.mock.mockito.MockBean
import org.springframework.boot.test.mock.mockito.SpyBean
import org.springframework.http.HttpHeaders
import org.springframework.http.MediaType
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders
import org.springframework.test.web.servlet.result.MockMvcResultHandlers
import org.springframework.test.web.servlet.result.MockMvcResultMatchers
import java.time.LocalDateTime
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals

@Category(TestV4::class)
class AppUserControllerV4Test : ReviewControllerTestAbstract() {
    @Autowired
    private lateinit var tbUserRepository: TbUserRepository

    @Autowired
    private lateinit var tbReviewRepository: TbReviewRepository

    @Autowired
    private lateinit var tbReviewAttachFileRepository: TbReviewAttachFileRepository

    @Autowired
    private lateinit var tbViewBasicMemberInfoRepository: TbViewBasicMemberInfoRepository

    @Autowired
    private lateinit var tbViewBasicProdInfoRepository: TbViewBasicProdInfoRepository

    @Autowired
    private lateinit var tbCategoryRepository: TbCategoryRepository

    @Autowired
    private lateinit var tbViewCategoryGroupLargeRepository: TbViewCategoryGroupLargeRepository

    @Autowired
    private lateinit var tbViewCategoryDivideRepository: TbViewCategoryDivideRepository

    @Autowired
    private lateinit var tbUserFollowRepository: TbUserFollowRepository

    @Autowired
    private lateinit var tbUserMarketingChannelRepository: TbUserMarketingChannelRepository

    @Autowired
    private lateinit var tbUserRecommendStoreRepository: TbUserRecommendStoreRepository

    @Autowired
    private lateinit var tbTopicRepository: TbTopicRepository

    @Autowired
    private lateinit var tbTopicReviewRepository: TbTopicReviewRepository

    @Autowired
    private lateinit var tbUserReportRepository: TbUserReportRepository

    @Autowired
    private lateinit var tbViewOrderShippingInfoRepository: TbViewOrderShippingInfoRepository

    @SpyBean
    @Autowired
    private lateinit var userServiceV4: UserServiceV4

    @MockBean
    private lateinit var messageService: MessageService

    private val prefix = "/app/user"

    private val getHeaders
        get() = HttpHeaders().apply {
            set(WmpHeaderKey.MID, "73742548")
        }

    private fun getHeaders(mId: Long) = HttpHeaders().apply {
        set(WmpHeaderKey.MID, mId.toString())
    }

    private val objectMapper = ObjectMapper()

    private val getTbUser
        get() = DefaultObjectCreator.getTbUser.apply {
            nickname = "리뷰리뷰"
        }

    @Before
    fun setupData() {
        doNothing().`when`(messageService).sendMessageFollow(any())

        tbUserRepository.deleteAllInBatch()
        tbReviewRepository.deleteAllInBatch()
        tbReviewAttachFileRepository.deleteAllInBatch()
        tbViewBasicProdInfoRepository.deleteAllInBatch()
        tbViewBasicMemberInfoRepository.deleteAllInBatch()
        tbCategoryRepository.deleteAllInBatch()
        tbViewCategoryGroupLargeRepository.deleteAllInBatch()
        tbViewCategoryDivideRepository.deleteAllInBatch()
        tbUserFollowRepository.deleteAllInBatch()
        tbUserMarketingChannelRepository.deleteAllInBatch()
        tbUserRecommendStoreRepository.deleteAllInBatch()
        tbTopicRepository.deleteAllInBatch()
        tbUserReportRepository.deleteAllInBatch()
        tbUserRepository.saveAll(UserTestData.tbUsers)
        tbReviewRepository.saveAll(UserTestData.tbReviews.also {
            it.forEach { item ->
                item.reviewSeq = null
            }
        })
        tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo.apply {
            mId = 73742548
        })
    }

    fun mockStoreInfoList(storeInfoList: StoreInfoList? = null) {
        // 단순히 tbUserRecommendStoreList 사이즈 만큼 스토어 정보 리턴
        whenever(
                userServiceV4.getStoreInfoListByAPI(Mockito.anyList())
        ).then {
            storeInfoList
        }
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
    fun `GET) UserProfileInfo, PathVariable 로 mId 가 없고 있을 때`() {
        tbReviewRepository.save(DefaultObjectCreator.getTbReview.apply {
            this.prodNo = 465144862.toBigInteger()
            this.reviewMId = 73742548
            this.orderSatisfaction = 3
        })
        tbUserRepository.save(getTbUser.apply {
            mId = 11936338
        })

        tbUserFollowRepository.saveAll(mutableListOf<TbUserFollow>().also {
            it.add(getTbUserFollow.apply {
                mId = 73742548
            })
            it.add(getTbUserFollow.apply {
                mId = 1
                mIdFollow = 73742548
            })
        })

        val tbUserRecommendStoreList = mutableListOf<TbUserRecommendStore>().also {
            it.add(getTbUserRecommendStore.apply {
                mId = 73742548
                brandStoreSeq = 381.toBigInteger()
                partnerId = null
                priority = 1
            })
            it.add(getTbUserRecommendStore.apply {
                mId = 73742548
                brandStoreSeq = null
                partnerId = "soratest999"
                priority = 2
            })
        }
        tbUserRecommendStoreRepository.saveAll(tbUserRecommendStoreList)

        mockStoreInfoList(StoreInfoList(
                stores = mutableListOf<StoreInfo>().apply {
                    tbUserRecommendStoreList.forEach { _ ->
                        add(StoreInfo())
                    }
                }))

        tbUserMarketingChannelRepository.saveAll(mutableListOf<TbUserMarketingChannel>().also {
            it.add(getTbUserMarketingChannel.apply {
                mId = 73742548
                type = MarketingChannelType.INSTAGRAM.name
                url = "bluespinell"
                priority = 2
            })
            it.add(getTbUserMarketingChannel.apply {
                mId = 73742548
                type = MarketingChannelType.EXTERNAL.name
                url = "https://www.test.com"
                priority = 1
            })
        })

        mvc.perform(
                MockMvcRequestBuilders.get("$prefix/$API_VERSION_4_0/profile/")
                        .headers(getHeaders)
        )
                .andExpect(MockMvcResultMatchers.status().isOk)
                .andDo(MockMvcResultHandlers.print())
                .checkData("isMine", true)
                .checkData("user.userName", "김소니아")
                .checkData("user.helpfulCount", 0)
                .checkData("reviews.reviewCount", 6)
                .checkSize("reviews.userReviews", 6)
                .checkData("reviews.userReviews[0].satisfaction", 3)
                .checkData("reviews.userReviews[0].reviewDate", "2019.11.19")
                .checkData("reviews.userReviews[0].reviewDateMod", "2019.11.19")
                .checkData("followingCount", 1)
                .checkData("followerCount", 1)
                .checkSize("recommendStoreList", 2)
                .checkSize("marketingChannelList", 2)
                .checkData("marketingChannelList[0].value", "https://www.test.com")
                .checkData("marketingChannelList[1].value", "bluespinell")
                .checkData("photoReviewOnlyDefaultValue", false)
                .checkData("topicPrefix", TopicConstant.filterChipPrefix)

        mvc.perform(MockMvcRequestBuilders.get("$prefix/$API_VERSION_4_0/profile/{mId}",
                                               ReviewCryptoUtil.encrypt(73742548))
                            .headers(HttpHeaders().apply {
                                set(WmpHeaderKey.MID, "1")
                            })
        )
                .andExpect(MockMvcResultMatchers.status().isOk)
                .andDo(MockMvcResultHandlers.print())
                .checkData("isMine", false)
                .checkData("user.userName", "김소니아")
                .checkData("user.helpfulCount", 0)
                .checkData("reviews.reviewCount", 6)
                .checkSize("reviews.userReviews", 6)
                .checkData("reviews.userReviews[0].satisfaction", 3)
                .checkData("followingCount", 1)
                .checkData("followerCount", 1)
                .checkSize("recommendStoreList", 2)
                .checkSize("marketingChannelList", 2)
                .checkData("marketingChannelList[0].value", "https://www.test.com")
                .checkData("marketingChannelList[1].value", "bluespinell")
                .checkData("photoReviewOnlyDefaultValue", false)
                .checkData("topicPrefix", TopicConstant.filterChipPrefix)
    }

    @Test
    fun `GET) UserReviewList, PathVariable 로 mId 가 없을 경우`() {

        mvc.perform(MockMvcRequestBuilders.get("$prefix/$API_VERSION_4_0/review")
                            .headers(getHeaders)
                            .param("searchType", FilterChipType.ALL.name)
                            .param("photoReviewOnly", "false")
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

        setBasicProdInfoFromReview(73742548)

        mvc.perform(MockMvcRequestBuilders.get("$prefix/$API_VERSION_4_0/review")
                            .headers(getHeaders)
                            .param("searchType", FilterChipType.WMP_REVIEW.name)
        )
                .andExpect(MockMvcResultMatchers.status().isOk)
                .andDo(MockMvcResultHandlers.print())

                .andExpect(MockMvcResultMatchers.jsonPath("$.data.reviews.reviewCount", Matchers.`is`(5)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.reviews.userReviews",
                                                          Matchers.hasSize<Int>(5)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.reviews.userReviews[0].satisfaction",
                                                          Matchers.`is`(3)))


        val productNo = 100017825.toBigInteger()
        tbUserRepository.save(DefaultObjectCreator.getTbUser.apply {
            mId = 73742548
        })
        tbReviewRepository.save(DefaultObjectCreator.getTbReview.apply {
            reviewMId = 73742548
            prodNo = productNo
            regDate = LocalDateTime.now().toDate()
        })
        tbCategoryRepository.save(DefaultObjectCreator.getTbCategory.apply {
            gcateCd = 1111
        })

        val tbViewCategoryGroupLarge = DefaultObjectCreator.getTbViewCategoryGroupLarge.apply {
            gcateCd = 1111
        }
        tbViewCategoryGroupLargeRepository.save(tbViewCategoryGroupLarge)

        val tbViewCategoryDivide = DefaultObjectCreator.getTbViewCategoryDivide.apply {
            lcateCd = tbViewCategoryGroupLarge.lcateCd
        }
        tbViewCategoryDivideRepository.save(tbViewCategoryDivide)
        tbViewBasicProdInfoRepository.save(getTbViewBasicProdInfo.apply {
            prodNo = productNo
            dcateCd = tbViewCategoryDivide.dcateCd
            reviewDisp = ReviewExposeFlag.Expose
        })

        mvc.perform(MockMvcRequestBuilders.get("$prefix/$API_VERSION_4_0/review")
                            .headers(getHeaders)
                            .param("searchType", FilterChipType.CATEGORY.name)
                            .param("searchValue", "1111")
                            .param("photoReviewOnly", "false")
        )
                .andExpect(MockMvcResultMatchers.status().isOk)
                .andDo(MockMvcResultHandlers.print())
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.reviews.reviewCount", Matchers.`is`(1)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.reviews.userReviews",
                                                          Matchers.hasSize<Int>(1)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.reviews.userReviews[0].reviewTopics[1].chipNm",
                                                          Matchers.`is`("대대카테고리")))

        val reviews = tbReviewRepository.findAll().apply {
            this.forEach {
                it.orderOptNo = null
                it.prodNo = 0.toBigInteger()
            }
        }.let {
            tbReviewRepository.saveAll(it)
        }

        val tbTopic = tbTopicRepository.save(getTbTopic.apply {
            topicName = "토픽1"
        })

        tbTopicReviewRepository.saveAll(
                mutableListOf<TbTopicReview>().also { target ->
                    reviews.forEach {
                        target.add(
                                getTbTopicReview.apply {
                                    topicSeq = tbTopic.topicSeq!!
                                    reviewSeq = it.reviewSeq!!
                                }
                        )
                    }
                }
        )

        mvc.perform(MockMvcRequestBuilders.get("$prefix/$API_VERSION_4_0/review")
                            .headers(getHeaders)
                            .param("searchType", FilterChipType.TOPIC.name)
                            .param("searchValue", "${tbTopic.topicSeq}")
        )
                .andExpect(MockMvcResultMatchers.status().isOk)
                .andDo(MockMvcResultHandlers.print())

                .andExpect(MockMvcResultMatchers.jsonPath("$.data.reviews.reviewCount", Matchers.`is`(6)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.reviews.userReviews",
                                                          Matchers.hasSize<Int>(6)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.reviews.userReviews[0].reviewTopics[0].chipNm",
                                                          Matchers.`is`("토픽1")))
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

        mvc.perform(MockMvcRequestBuilders.put("$prefix/$API_VERSION_4_0/profile")
                            .headers(getHeaders(tbUser.mId))
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(
                                    UserRequestV4(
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

        // 14자 이상 오류
        mvc.perform(MockMvcRequestBuilders.put("$prefix/$API_VERSION_4_0/profile")
                            .headers(getHeaders(tbUser.mId))
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(
                                    UserRequestV4(
                                            nickname = "123456789012345"
                                    )
                            )))
                .checkError(ResponseCode.NOT_VALID_RANGE, "")

        // 14자 이내 & 공백 포함 가능
        mvc.perform(MockMvcRequestBuilders.put("$prefix/$API_VERSION_4_0/profile")
                            .headers(getHeaders(tbUser.mId))
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(
                                    UserRequestV4(
                                            nickname = "123456789 12"
                                    )
                            )))
                .andExpect(MockMvcResultMatchers.status().isOk)
                .andDo(MockMvcResultHandlers.print())
                .checkData("isSuccess", true)

        tbUserRepository.findByMId(tbUser.mId)!!.also {
            assertEquals(profileImageUri, it.profileImageUri)
            assertEquals("123456789 12", it.nickname)
            assertNotEquals(changeDate, it.chgDt)
        }
    }

    @Test
    fun `PUT) UserProfile - 추천 스토어, 마케팅 채널 변경`() {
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

        tbUserMarketingChannelRepository.save(getTbUserMarketingChannel.apply {
            mId = tbUser.mId
        })

        mvc.perform(MockMvcRequestBuilders.put("$prefix/$API_VERSION_4_0/profile")
                            .headers(getHeaders(tbUser.mId))
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(
                                    UserRequestV4(
                                            userMarketingChannelRequestList = mutableListOf<UserMarketingChannelRequest>().apply {
                                                add(UserMarketingChannelRequest(
                                                        MarketingChannelType.EXTERNAL, "https://www.naver.com", 1L))
                                                add(UserMarketingChannelRequest(
                                                        MarketingChannelType.INSTAGRAM, "bluespinell", 2L))
                                            }
                                    )
                            )))
                .andExpect(MockMvcResultMatchers.status().isOk)
                .andDo(MockMvcResultHandlers.print())
                .checkData("isSuccess", true)

        tbUserMarketingChannelRepository.findAll().also {
            assertEquals(2, it.size)
        }


        tbUserRecommendStoreRepository.save(getTbUserRecommendStore.apply {
            mId = tbUser.mId
            brandStoreSeq = 381.toBigInteger()
            partnerId = null
            priority = 0L
        })

        mvc.perform(MockMvcRequestBuilders.put("$prefix/$API_VERSION_4_0/profile")
                            .headers(getHeaders(tbUser.mId))
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(
                                    UserRequestV4(
                                            userRecommendStoreRequestList = mutableListOf<UserRecommendStoreRequest>().apply {
                                                add(UserRecommendStoreRequest(type = StoreType.PARTNER,
                                                                              key = "121d0c6ae69a6d3eee7804b2b6439534",
                                                                              priority = 1L))
                                                add(UserRecommendStoreRequest(type = StoreType.PARTNER,
                                                                              key = "121d0c6ae69a6d3eee7804b2b6439534",
                                                                              priority = 2L))
                                            }
                                    )
                            )))
                .andExpect(MockMvcResultMatchers.status().isOk)
                .andDo(MockMvcResultHandlers.print())
                .checkData("isSuccess", true)

        tbUserRecommendStoreRepository.findAll().also {
            assertEquals(2, it.size)
        }
    }

    @Test
    fun `GET) getUserFollowInfo - 팔로잉,팔로워 조회`() {
        val mIdList = listOf(73742548L, 73742547L, 73742546L)
        val mId0 = mIdList[0]
        val mId1 = mIdList[1]
        val mId2 = mIdList[2]
        val mIdEnc0 = ReviewCryptoUtil.encrypt(mId0)
        val mIdEnc1 = ReviewCryptoUtil.encrypt(mId1)
        val mIdEnc2 = ReviewCryptoUtil.encrypt(mId2)

        val tbUsers = mutableListOf<TbUser>().apply {
            mIdList.forEach { mId ->
                add(getTbUser.apply {
                    this.mId = mId
                })
            }
        }.let {
            tbUserRepository.saveAll(it)
        }

        tbViewBasicMemberInfoRepository.saveAll(mutableListOf<TbViewBasicMemberInfo>().apply {
            mIdList.forEach { mId ->
                add(getTbViewBasicMemberInfo.apply {
                    this.mId = mId
                })
            }
        })

        /* follow
        0 -> 1
        0 -> 2
        1 -> 0
        2 -> 1
         */
        tbUserFollowRepository.saveAll(mutableListOf<TbUserFollow>().apply {
            add(getTbUserFollow.apply {
                mId = mId0
                mIdFollow = tbUsers[1].mId
                regDt = "2022-06-27 12:00:00".toDate()
            })
            add(getTbUserFollow.apply {
                mId = mId0
                mIdFollow = tbUsers[2].mId
                regDt = "2022-06-27 12:00:01".toDate()
            })
            add(getTbUserFollow.apply {
                mId = mId1
                mIdFollow = tbUsers[0].mId
                regDt = "2022-06-27 12:00:02".toDate()
            })
            add(getTbUserFollow.apply {
                mId = mId2
                mIdFollow = tbUsers[1].mId
                regDt = "2022-06-27 12:00:03".toDate()
            })
        })

        mvc.perform(
                MockMvcRequestBuilders.get("$prefix/$API_VERSION_4_0/profile/follow")
                        .headers(HttpHeaders().apply {
                            set(WmpHeaderKey.MID, mId0.toString())
                        })
        )
                .andExpect(MockMvcResultMatchers.status().isOk)
                .andDo(MockMvcResultHandlers.print())
                .checkData("isMine", true)
                .checkData("user.userName", "리뷰리뷰")
                .checkData("isFollowerLastPage", true)
                .checkData("followingCount", 2)
                .checkData("followerCount", 1)
                .checkSize("followingList", 2)
                .checkSize("followerList", 1)
                .checkData("followingList[0].mIdEnc", mIdEnc2)
                .checkData("followingList[0].isFollowing", true)
                .checkData("followingList[1].mIdEnc", mIdEnc1)
                .checkData("followingList[1].isFollowing", true)
                .checkData("followerList[0].mIdEnc", mIdEnc1)
                .checkData("followerList[0].isFollowing", true)

        mvc.perform(MockMvcRequestBuilders.get("$prefix/$API_VERSION_4_0/profile/follow/{mId}",
                                               ReviewCryptoUtil.encrypt(mId1))
                            .headers(HttpHeaders().apply {
                                set(WmpHeaderKey.MID, mId0.toString())
                            })
        )
                .andExpect(MockMvcResultMatchers.status().isOk)
                .andDo(MockMvcResultHandlers.print())
                .checkData("isMine", false)
                .checkData("user.userName", "리뷰리뷰")
                .checkData("followingCount", 1)
                .checkData("followerCount", 2)
                .checkSize("followingList", 1)
                .checkSize("followerList", 2)
                .checkData("followingList[0].mIdEnc", mIdEnc0)
                .checkData("followingList[0].isFollowing", false)
                .checkData("followerList[0].mIdEnc", mIdEnc2)
                .checkData("followerList[0].isFollowing", true)
                .checkData("followerList[1].mIdEnc", mIdEnc0)
                .checkData("followerList[1].isFollowing", false)
    }

    @Test
    fun `GET) getUserFollowInfo - 팔로잉,팔로워 조회2`() {
        val mIdList = listOf(73742548L, 73742547L, 73742546L)
        val mId0 = mIdList[0]
        val mId1 = mIdList[1]
        val mId2 = mIdList[2]
        val mIdEnc0 = ReviewCryptoUtil.encrypt(mId0)
        val mIdEnc1 = ReviewCryptoUtil.encrypt(mId1)
        val mIdEnc2 = ReviewCryptoUtil.encrypt(mId2)

        val tbUsers = mutableListOf<TbUser>().apply {
            mIdList.forEach { mId ->
                add(getTbUser.apply {
                    this.mId = mId
                })
            }
        }.let {
            tbUserRepository.saveAll(it)
        }

        tbViewBasicMemberInfoRepository.saveAll(mutableListOf<TbViewBasicMemberInfo>().apply {
            mIdList.forEach { mId ->
                add(getTbViewBasicMemberInfo.apply {
                    this.mId = mId
                })
            }
        })

        tbUserFollowRepository.saveAll(mutableListOf<TbUserFollow>().apply {
            add(getTbUserFollow.apply {
                mId = mId1
                mIdFollow = tbUsers[0].mId
                regDt = "2022-06-27 12:00:02".toDate()
            })
            add(getTbUserFollow.apply {
                mId = mId2
                mIdFollow = tbUsers[1].mId
                regDt = "2022-06-27 12:00:03".toDate()
            })
        })

        val tbUserList = mutableListOf<TbUser>().apply {
            for (i in 1000L..1035L) {
                add(getTbUser.apply {
                    this.mId = i
                })
            }
        }.let {
            tbUserRepository.saveAll(it)
        }
        val tbUserFollowList = mutableListOf<TbUserFollow>().apply {
            for (i in 0..tbUserList.lastIndex) {
                add(getTbUserFollow.apply {
                    mId = tbUserList[i].mId
                    mIdFollow = mId0
                    regDt = "2022-06-27 12:00:02".toDate()
                })
            }
        }.let {
            tbUserFollowRepository.saveAll(it)
        }
        tbViewBasicMemberInfoRepository.saveAll(mutableListOf<TbViewBasicMemberInfo>().apply {
            tbUserFollowList.forEach { tbUser ->
                add(getTbViewBasicMemberInfo.apply {
                    this.mId = tbUser.mId
                })
            }
        })

        mvc.perform(
                MockMvcRequestBuilders.get("$prefix/$API_VERSION_4_0/profile/follow")
                        .headers(HttpHeaders().apply {
                            set(WmpHeaderKey.MID, mId0.toString())
                        })
        )
                .andExpect(MockMvcResultMatchers.status().isOk)
                .andDo(MockMvcResultHandlers.print())
                .checkData("isMine", true)
                .checkData("user.userName", "리뷰리뷰")
                .checkData("isFollowerLastPage", false)
                .checkData("followerCount", 37)
                .checkSize("followerList", 30)
                .checkData("followerList[0].mIdEnc", mIdEnc1)

        mvc.perform(MockMvcRequestBuilders.get("$prefix/$API_VERSION_4_0/profile/follow/{mId}",
                                               ReviewCryptoUtil.encrypt(mId1))
                            .headers(HttpHeaders().apply {
                                set(WmpHeaderKey.MID, mId0.toString())
                            })
        )
                .andExpect(MockMvcResultMatchers.status().isOk)
                .andDo(MockMvcResultHandlers.print())
                .checkData("isMine", false)
                .checkData("user.userName", "리뷰리뷰")
                .checkData("followingCount", 1)
                .checkData("followerCount", 1)
                .checkSize("followingList", 1)
                .checkSize("followerList", 1)
                .checkData("followerList[0].mIdEnc", mIdEnc2)
                .checkData("followerList[0].isFollowing", false)
    }

    @Test
    fun `GET) getUserFollowInfo - 팔로잉,팔로워 조회 - 신고가 된 유저는 빼고 조회가 되어야 한다`() {
        val mIdList = listOf(73742548L, 73742547L, 73742546L)
        val mId0 = mIdList[0]
        val mId1 = mIdList[1]
        val mId2 = mIdList[2]
        val mIdEnc0 = ReviewCryptoUtil.encrypt(mId0)
        val mIdEnc1 = ReviewCryptoUtil.encrypt(mId1)
        val mIdEnc2 = ReviewCryptoUtil.encrypt(mId2)

        val tbUsers = mutableListOf<TbUser>().apply {
            mIdList.forEach { mId ->
                add(getTbUser.apply {
                    this.mId = mId
                })
            }
        }.let {
            tbUserRepository.saveAll(it)
        }

        tbViewBasicMemberInfoRepository.saveAll(mutableListOf<TbViewBasicMemberInfo>().apply {
            mIdList.forEach { mId ->
                add(getTbViewBasicMemberInfo.apply {
                    this.mId = mId
                })
            }
        })

        /* follow
            0 -> 1
            0 -> 2
            1 -> 0
            2 -> 1
         */
        tbUserFollowRepository.saveAll(mutableListOf<TbUserFollow>().apply {
            add(getTbUserFollow.apply {
                mId = mId0
                mIdFollow = tbUsers[1].mId
                regDt = "2022-06-27 12:00:00".toDate()
            })
            add(getTbUserFollow.apply {
                mId = mId0
                mIdFollow = tbUsers[2].mId
                regDt = "2022-06-27 12:00:01".toDate()
            })
            add(getTbUserFollow.apply {
                mId = mId1
                mIdFollow = tbUsers[0].mId
                regDt = "2022-06-27 12:00:02".toDate()
            })
            add(getTbUserFollow.apply {
                mId = mId2
                mIdFollow = tbUsers[1].mId
                regDt = "2022-06-27 12:00:03".toDate()
            })
        })
        tbUserReportRepository.save(getTbUserReport.apply {
            this.reportedMId = tbUsers[1].mId
            this.reportMId = mId0
        })
        /*
            신고
             0 -> 1
         */
        /* follow
            0 -> 1
            0 -> 2
            1 -> 0
            2 -> 1
         */
        mvc.perform(
                MockMvcRequestBuilders.get("$prefix/$API_VERSION_4_0/profile/follow")
                        .headers(HttpHeaders().apply {
                            set(WmpHeaderKey.MID, mId0.toString())
                        })
        )
                .andExpect(MockMvcResultMatchers.status().isOk)
                .andDo(MockMvcResultHandlers.print())
                .checkData("isMine", true)
                .checkData("user.userName", "리뷰리뷰")
                .checkData("isFollowerLastPage", true)
                .checkData("followingCount", 1)
                .checkData("followerCount", 0)
                .checkSize("followingList", 1)
                .checkSize("followerList", 0)
                .checkData("followingList[0].mIdEnc", mIdEnc2)
                .checkData("followingList[0].isFollowing", true)

        mvc.perform(MockMvcRequestBuilders.get("$prefix/$API_VERSION_4_0/profile/follow/{mId}",
                                               ReviewCryptoUtil.encrypt(mId1))
                            .headers(HttpHeaders().apply {
                                set(WmpHeaderKey.MID, mId0.toString())
                            })
        )
                .andExpect(MockMvcResultMatchers.status().isOk)
                .andDo(MockMvcResultHandlers.print())
                .checkData("isMine", false)
                .checkData("user.userName", "리뷰리뷰")
                .checkData("followingCount", 1)
                .checkSize("followingList", 1)
                .checkSize("followerList", 2)
                .checkData("followerCount", 2)
                .checkData("followingList[0].mIdEnc", mIdEnc0)
                .checkData("followingList[0].isFollowing", false)
                .checkData("followerList[0].isFollowing", true)
                .checkData("followerList[1].mIdEnc", mIdEnc0)
                .checkData("followerList[1].isFollowing", false)
    }

    @Test
    fun `GET) getUserFollowInfo - 팔로잉,팔로워 조회2 - 신고가 된 유저는 빼고 조회가 되어야 한다`() {
        val mIdList = listOf(73742548L, 73742547L, 73742546L)
        val mId0 = mIdList[0]
        val mId1 = mIdList[1]
        val mId2 = mIdList[2]
        val mIdEnc0 = ReviewCryptoUtil.encrypt(mId0)
        val mIdEnc1 = ReviewCryptoUtil.encrypt(mId1)
        val mIdEnc2 = ReviewCryptoUtil.encrypt(mId2)

        val tbUsers = mutableListOf<TbUser>().apply {
            mIdList.forEach { mId ->
                add(getTbUser.apply {
                    this.mId = mId
                })
            }
        }.let {
            tbUserRepository.saveAll(it)
        }

        tbViewBasicMemberInfoRepository.saveAll(mutableListOf<TbViewBasicMemberInfo>().apply {
            mIdList.forEach { mId ->
                add(getTbViewBasicMemberInfo.apply {
                    this.mId = mId
                })
            }
        })

        /* follow
            0 -> 1
            0 -> 2
            1 -> 0
            2 -> 1
         */
        tbUserFollowRepository.saveAll(mutableListOf<TbUserFollow>().apply {
            add(getTbUserFollow.apply {
                mId = mId0
                mIdFollow = tbUsers[1].mId
                regDt = "2022-06-27 12:00:00".toDate()
            })
            add(getTbUserFollow.apply {
                mId = mId0
                mIdFollow = tbUsers[2].mId
                regDt = "2022-06-27 12:00:01".toDate()
            })
            add(getTbUserFollow.apply {
                mId = mId1
                mIdFollow = tbUsers[0].mId
                regDt = "2022-06-27 12:00:02".toDate()
            })
            add(getTbUserFollow.apply {
                mId = mId2
                mIdFollow = tbUsers[1].mId
                regDt = "2022-06-27 12:00:03".toDate()
            })
        })
        tbUserReportRepository.save(getTbUserReport.apply {
            this.reportedMId = tbUsers[0].mId
            this.reportMId = mId1
        })
        /*
            신고
             1 -> 0
         */
        /* follow
            0 -> 1
            0 -> 2
            1 -> 0
            2 -> 1
         */
        mvc.perform(
                MockMvcRequestBuilders.get("$prefix/$API_VERSION_4_0/profile/follow")
                        .headers(HttpHeaders().apply {
                            set(WmpHeaderKey.MID, mId0.toString())
                        })
        )
                .andExpect(MockMvcResultMatchers.status().isOk)
                .andDo(MockMvcResultHandlers.print())
                .checkData("isMine", true)
                .checkData("user.userName", "리뷰리뷰")
                .checkData("isFollowerLastPage", true)
                .checkData("followingCount", 2)
                .checkData("followerCount", 1)
                .checkSize("followingList", 2)
                .checkSize("followerList", 1)
                .checkData("followingList[0].mIdEnc", mIdEnc2)
                .checkData("followingList[0].isFollowing", true)
                .checkData("followingList[1].mIdEnc", mIdEnc1)
                .checkData("followingList[1].isFollowing", true)
                .checkData("followerList[0].mIdEnc", mIdEnc1)
                .checkData("followerList[0].isFollowing", true)

        mvc.perform(MockMvcRequestBuilders.get("$prefix/$API_VERSION_4_0/profile/follow/{mId}",
                                               ReviewCryptoUtil.encrypt(mId1))
                            .headers(HttpHeaders().apply {
                                set(WmpHeaderKey.MID, mId0.toString())
                            })
        )
                .andExpect(MockMvcResultMatchers.status().isOk)
                .andDo(MockMvcResultHandlers.print())
                .checkData("isMine", false)
                .checkData("user.userName", "리뷰리뷰")
                .checkData("followingCount", 0)
                .checkSize("followingList", 0)
                .checkSize("followerList", 1)
                .checkData("followerCount", 1)
                .checkData("followerList[0].isFollowing", true)
    }

    @Test
    fun `GET) getUserFollowInfo - 나의 팔로워 리스트조회 - 페이징`() {
        var mIdList = mutableListOf<Long>().apply {
            for (i in 1L..210L) {
                this.add(i)
            }
        }

        val tbUsers = mutableListOf<TbUser>().apply {
            mIdList.forEach { mId ->
                add(getTbUser.apply {
                    this.mId = mId
                })
            }
        }.let {
            tbUserRepository.saveAll(it)
        }

        tbViewBasicMemberInfoRepository.saveAll(mutableListOf<TbViewBasicMemberInfo>().apply {
            mIdList.forEach { mId ->
                add(getTbViewBasicMemberInfo.apply {
                    this.mId = mId
                })
            }
        })

        var tbUserFollows = mutableListOf<TbUserFollow>()
        tbUserFollows.add(getTbUserFollow.apply {
            mId = tbUsers[1].mId
            mIdFollow = 1L
            regDt = "2022-08-01 15:15:49".toDate()
        })
        for (i in 2..200) {
            tbUserFollows.add(getTbUserFollow.apply {
                mId = tbUsers[i].mId
                mIdFollow = 1L
                regDt = "2022-06-27 12:00:02".toDate()
            })
        }
        tbUserFollowRepository.saveAll(tbUserFollows)

        mvc.perform(
                MockMvcRequestBuilders.get("$prefix/$API_VERSION_4_0/profile/follow/follower")
                        .headers(HttpHeaders().apply {
                            set(WmpHeaderKey.MID, "1")
                        })
                        .param("lastFollowerSortKey", "MTY1OTMzNDU0OTAwMDAwMDAwMDI=")
        )
                .andExpect(MockMvcResultMatchers.status().isOk)
                .andDo(MockMvcResultHandlers.print())
                .checkData("followerList[0].nickname", "리뷰리뷰")
                .checkData("followerList[0].isFollowing", false)
                .checkData("followerList[0].isMine", false)
                .checkData("isFollowerLastPage", false)
                .checkData("isMine", true)
                .checkSize("followerList", 30)
    }

    @Test
    fun `GET) getUserFollowInfo - 나의 팔로워 리스트조회 - 페이징2`() {
        var mIdList = mutableListOf<Long>().apply {
            for (i in 1L..210L) {
                this.add(i)
            }
        }

        val tbUsers = mutableListOf<TbUser>().apply {
            mIdList.forEach { mId ->
                add(getTbUser.apply {
                    this.mId = mId
                })
            }
        }.let {
            tbUserRepository.saveAll(it)
        }

        tbViewBasicMemberInfoRepository.saveAll(mutableListOf<TbViewBasicMemberInfo>().apply {
            mIdList.forEach { mId ->
                add(getTbViewBasicMemberInfo.apply {
                    this.mId = mId
                })
            }
        })

        var tbUserFollows = mutableListOf<TbUserFollow>()
        for (i in 1..191) {
            tbUserFollows.add(getTbUserFollow.apply {
                mId = tbUsers[i].mId
                mIdFollow = 1L
                regDt = "2022-06-27 12:00:02".toDate()
            })
        }

        var index = 1
        for (i in 192..200) {
            tbUserFollows.add(getTbUserFollow.apply {
                mId = tbUsers[i].mId
                mIdFollow = 1L
                regDt = "2021-06-27 12:00:0${index}".toDate()
            })
            index += 1
        }

        tbUserFollowRepository.saveAll(tbUserFollows)

        mvc.perform(
                MockMvcRequestBuilders.get("$prefix/$API_VERSION_4_0/profile/follow/follower")
                        .headers(HttpHeaders().apply {
                            set(WmpHeaderKey.MID, "1")
                        })
                        .param("lastFollowerSortKey", "MTYyNDc2MjgwNTAwMDAwMDAxOTc=")
        )
                .andExpect(MockMvcResultMatchers.status().isOk)
                .andDo(MockMvcResultHandlers.print())
                .checkData("followerList[0].nickname", "리뷰리뷰")
                .checkData("followerList[0].isFollowing", false)
                .checkData("followerList[0].isMine", false)
                .checkData("isFollowerLastPage", true)
                .checkData("isMine", true)
                .checkSize("followerList", 4)
    }

    @Test
    fun `GET) getUserFollowInfo - 나의 팔로워 리스트조회 - 페이징3`() {
        var mIdList = mutableListOf<Long>().apply {
            for (i in 1L..110L) {
                this.add(i)
            }
        }

        val tbUsers = mutableListOf<TbUser>().apply {
            mIdList.forEach { mId ->
                add(getTbUser.apply {
                    this.mId = mId
                })
            }
        }.let {
            tbUserRepository.saveAll(it)
        }

        tbViewBasicMemberInfoRepository.saveAll(mutableListOf<TbViewBasicMemberInfo>().apply {
            mIdList.forEach { mId ->
                add(getTbViewBasicMemberInfo.apply {
                    this.mId = mId
                })
            }
        })

        var tbUserFollows = mutableListOf<TbUserFollow>()
        for (i in 1..101) {
            tbUserFollows.add(getTbUserFollow.apply {
                mId = tbUsers[i].mId
                mIdFollow = 1L
                regDt = "2022-06-27 12:00:02".toDate()
            })
        }
        var index = 1
        for (i in 102..109) {
            tbUserFollows.add(getTbUserFollow.apply {
                mId = tbUsers[i].mId
                mIdFollow = 1L
                regDt = "2021-06-27 12:00:0${index}".toDate()
            })
            index += 1
        }

        tbUserFollowRepository.saveAll(tbUserFollows)

        mvc.perform(
                MockMvcRequestBuilders.get("$prefix/$API_VERSION_4_0/profile/follow/follower")
                        .headers(HttpHeaders().apply {
                            set(WmpHeaderKey.MID, "1")
                        })
                        .param("lastFollowerSortKey", "MTYyNDc2MjgwMjAwMDAwMDAxMDQ=")
        )
                .andExpect(MockMvcResultMatchers.status().isOk)
                .andDo(MockMvcResultHandlers.print())
                .checkData("followerList[0].nickname", "리뷰리뷰")
                .checkData("followerList[0].isFollowing", false)
                .checkData("followerList[0].isMine", false)
                .checkData("isFollowerLastPage", true)
                .checkData("isMine", true)
                .checkSize("followerList", 1)
    }

    @Test
    fun `GET) getUserFollowInfo - 다른사람 팔로워 리스트조회 - 페이징`() {
        val mIdEnc = ReviewCryptoUtil.encrypt("1")
        var mIdList = mutableListOf<Long>().apply {
            for (i in 1L..210L) {
                this.add(i)
            }
        }

        val tbUsers = mutableListOf<TbUser>().apply {
            mIdList.forEach { mId ->
                add(getTbUser.apply {
                    this.mId = mId
                })
            }
        }.let {
            tbUserRepository.saveAll(it)
        }

        tbViewBasicMemberInfoRepository.saveAll(mutableListOf<TbViewBasicMemberInfo>().apply {
            mIdList.forEach { mId ->
                add(getTbViewBasicMemberInfo.apply {
                    this.mId = mId
                })
            }
        })

        var tbUserFollows = mutableListOf<TbUserFollow>()
        tbUserFollows.add(getTbUserFollow.apply {
            mId = tbUsers[1].mId
            mIdFollow = 1L
            regDt = "2022-08-01 15:15:49".toDate()
        })
        for (i in 2..200) {
            tbUserFollows.add(getTbUserFollow.apply {
                mId = tbUsers[i].mId
                mIdFollow = 1L
                regDt = "2022-06-27 12:00:02".toDate()
            })
        }
        tbUserFollowRepository.saveAll(tbUserFollows)

        mvc.perform(
                MockMvcRequestBuilders.get("$prefix/$API_VERSION_4_0/profile/follow/follower/{mId}",
                                           mIdEnc)
                        .headers(HttpHeaders().apply {
                            set(WmpHeaderKey.MID, "3")
                        })
                        .param("lastFollowerSortKey", "MTY1OTMzNDU0OTAwMDAwMDAwMDI=")
        )
                .andExpect(MockMvcResultMatchers.status().isOk)
                .andDo(MockMvcResultHandlers.print())
                .checkData("followerList[0].nickname", "리뷰리뷰")
                .checkData("followerList[0].isFollowing", false)
                .checkData("followerList[0].isMine", false)
                .checkData("isFollowerLastPage", false)
                .checkData("isMine", false)
                .checkSize("followerList", 30)
    }

    @Test
    fun `GET) getUserFollowInfo - 다른사람 팔로워 리스트조회 - 페이징2`() {
        val mIdEnc = ReviewCryptoUtil.encrypt("1")
        var mIdList = mutableListOf<Long>().apply {
            for (i in 1L..210L) {
                this.add(i)
            }
        }

        val tbUsers = mutableListOf<TbUser>().apply {
            mIdList.forEach { mId ->
                add(getTbUser.apply {
                    this.mId = mId
                })
            }
        }.let {
            tbUserRepository.saveAll(it)
        }

        tbViewBasicMemberInfoRepository.saveAll(mutableListOf<TbViewBasicMemberInfo>().apply {
            mIdList.forEach { mId ->
                add(getTbViewBasicMemberInfo.apply {
                    this.mId = mId
                })
            }
        })

        var tbUserFollows = mutableListOf<TbUserFollow>()
        for (i in 1..191) {
            tbUserFollows.add(getTbUserFollow.apply {
                mId = tbUsers[i].mId
                mIdFollow = 1L
                regDt = "2022-06-27 12:00:02".toDate()
            })
        }

        var index = 1
        for (i in 192..200) {
            tbUserFollows.add(getTbUserFollow.apply {
                mId = tbUsers[i].mId
                mIdFollow = 1L
                regDt = "2021-06-27 12:00:0${index}".toDate()
            })
            index += 1
        }

        tbUserFollowRepository.saveAll(tbUserFollows)

        mvc.perform(
                MockMvcRequestBuilders.get("$prefix/$API_VERSION_4_0/profile/follow/follower/{mId}",
                                           mIdEnc)
                        .headers(HttpHeaders().apply {
                            set(WmpHeaderKey.MID, "3")
                        })
                        .param("lastFollowerSortKey", "MTYyNDc2MjgwNTAwMDAwMDAxOTc=")
        )
                .andExpect(MockMvcResultMatchers.status().isOk)
                .andDo(MockMvcResultHandlers.print())
                .checkData("followerList[0].nickname", "리뷰리뷰")
                .checkData("followerList[0].isFollowing", false)
                .checkData("followerList[0].isMine", false)
                .checkData("isFollowerLastPage", true)
                .checkData("isMine", false)
                .checkSize("followerList", 4)
    }

    @Test
    fun `GET) getUserFollowInfo - 다른사람 팔로워 리스트조회 - 페이징3`() {
        val mIdEnc = ReviewCryptoUtil.encrypt("1")
        var mIdList = mutableListOf<Long>().apply {
            for (i in 1L..110L) {
                this.add(i)
            }
        }

        val tbUsers = mutableListOf<TbUser>().apply {
            mIdList.forEach { mId ->
                add(getTbUser.apply {
                    this.mId = mId
                })
            }
        }.let {
            tbUserRepository.saveAll(it)
        }

        tbViewBasicMemberInfoRepository.saveAll(mutableListOf<TbViewBasicMemberInfo>().apply {
            mIdList.forEach { mId ->
                add(getTbViewBasicMemberInfo.apply {
                    this.mId = mId
                })
            }
        })

        var tbUserFollows = mutableListOf<TbUserFollow>()
        for (i in 1..101) {
            tbUserFollows.add(getTbUserFollow.apply {
                mId = tbUsers[i].mId
                mIdFollow = 1L
                regDt = "2022-06-27 12:00:02".toDate()
            })
        }
        var index = 1
        for (i in 102..109) {
            tbUserFollows.add(getTbUserFollow.apply {
                mId = tbUsers[i].mId
                mIdFollow = 1L
                regDt = "2021-06-27 12:00:0${index}".toDate()
            })
            index += 1
        }

        tbUserFollowRepository.saveAll(tbUserFollows)

        mvc.perform(
                MockMvcRequestBuilders.get("$prefix/$API_VERSION_4_0/profile/follow/follower/{mId}",
                                           mIdEnc)
                        .headers(HttpHeaders().apply {
                            set(WmpHeaderKey.MID, "3")
                        })
                        .param("lastFollowerSortKey", "MTYyNDc2MjgwMjAwMDAwMDAxMDQ=")
        )
                .andExpect(MockMvcResultMatchers.status().isOk)
                .andDo(MockMvcResultHandlers.print())
                .checkData("followerList[0].nickname", "리뷰리뷰")
                .checkData("followerList[0].isFollowing", false)
                .checkData("followerList[0].isMine", false)
                .checkData("isFollowerLastPage", true)
                .checkData("isMine", false)
                .checkSize("followerList", 1)
    }

    @Test
    fun `PUT) putUserFollow, Unfollow`() {
        // 팔로우
        val mIdList = listOf(73742548L, 73742547L)
        val mId0 = mIdList[0]
        val mId1 = mIdList[1]
        val mIdEnc0 = ReviewCryptoUtil.encrypt(mId0)

        mutableListOf<TbUser>().apply {
            mIdList.forEach { mId ->
                add(getTbUser.apply {
                    this.mId = mId
                })
            }
        }.let {
            tbUserRepository.saveAll(it)
        }

        tbViewBasicMemberInfoRepository.saveAll(mutableListOf<TbViewBasicMemberInfo>().apply {
            mIdList.forEach { mId ->
                add(getTbViewBasicMemberInfo.apply {
                    this.mId = mId
                })
            }
        })

        mvc.perform(MockMvcRequestBuilders.put("$prefix/$API_VERSION_4_0/profile/follow/{mId}", mIdEnc0)
                            .headers(HttpHeaders().apply {
                                set(WmpHeaderKey.MID, mId1.toString())
                            })
        )
                .andExpect(MockMvcResultMatchers.status().isOk)
                .andDo(MockMvcResultHandlers.print())

        mvc.perform(MockMvcRequestBuilders.put("$prefix/$API_VERSION_4_0/profile/follow/{mId}", mIdEnc0)
                            .headers(HttpHeaders().apply {
                                set(WmpHeaderKey.MID, mId1.toString())
                            })
        )
                .andDo(MockMvcResultHandlers.print())
                .checkError(ResponseCode.ALREADY_FOLLOWED_USER, "이미 팔로우 하였습니다.")

        mvc.perform(MockMvcRequestBuilders.put("$prefix/$API_VERSION_4_0/profile/unfollow/{mId}", mIdEnc0)
                            .headers(HttpHeaders().apply {
                                set(WmpHeaderKey.MID, mId1.toString())
                            })
        )
                .andExpect(MockMvcResultMatchers.status().isOk)
                .andDo(MockMvcResultHandlers.print())

        mvc.perform(MockMvcRequestBuilders.put("$prefix/$API_VERSION_4_0/profile/unfollow/{mId}", mIdEnc0)
                            .headers(HttpHeaders().apply {
                                set(WmpHeaderKey.MID, mId1.toString())
                            })
        )
                .andDo(MockMvcResultHandlers.print())
                .checkError(ResponseCode.NOT_FOUND_FOLLOWING_USER, "팔로잉 유저가 아니기 때문에 언팔로우 할 수 없습니다.")
    }

    @Test
    fun `PUT) putUserFollow - 내가 신고한 유저는 count에 포함되지 않아야 한다`() {
        val mId0 = 73742548L
        val mId2 = 123123123L
        val mId2Enc = ReviewCryptoUtil.encrypt(123123123L)
        var mIdList = mutableListOf<Long>()
        var mIdEncList = mutableListOf<String>()

        for(i: Int in 1..20){
            mIdList.add(i.toLong())
            mIdEncList.add(ReviewCryptoUtil.encrypt(i.toLong()))
        }

        mutableListOf<TbUser>().apply {
            mIdList.forEach { mId ->
                add(getTbUser.apply {
                    this.mId = mId
                })
            }
        }.let {
            tbUserRepository.saveAll(it)
        }
        tbUserRepository.save(getTbUser.apply { this.mId = mId0 })
        tbUserRepository.save(getTbUser.apply { this.mId = mId2 })

        tbViewBasicMemberInfoRepository.saveAll(mutableListOf<TbViewBasicMemberInfo>().apply {
            mIdList.forEach { mId ->
                add(getTbViewBasicMemberInfo.apply {
                    this.mId = mId
                })
            }

        })
        tbViewBasicMemberInfoRepository.save(
            getTbViewBasicMemberInfo.apply {
                this.mId = mId0
            })
        tbViewBasicMemberInfoRepository.save(
                getTbViewBasicMemberInfo.apply {
                    this.mId = mId2
                })

        // 20명 모두 팔로우 진행
        mIdEncList.forEach { mIdEnc ->
            mvc.perform(MockMvcRequestBuilders.put("$prefix/$API_VERSION_4_0/profile/follow/{mId}", mIdEnc)
                                .headers(HttpHeaders().apply {
                                    set(WmpHeaderKey.MID, "73742548")
                                })
            )
                    .andExpect(MockMvcResultMatchers.status().isOk)
                    .andDo(MockMvcResultHandlers.print())
        }

        // 20명 넘게 팔로우시 에러 발생
        mvc.perform(MockMvcRequestBuilders.put("$prefix/$API_VERSION_4_0/profile/follow/{mId}", mId2Enc)
                            .headers(HttpHeaders().apply {
                                set(WmpHeaderKey.MID, "73742548")
                            })
        )
                .andDo(MockMvcResultHandlers.print())
                .checkError(ResponseCode.CAN_NOT_FOLLOW_ANYMORE, ResponseCode.CAN_NOT_FOLLOW_ANYMORE.message)

        // 한명의 유저 신고 진행
        tbUserReportRepository.save(getTbUserReport.apply {
            this.reportedMId = mIdList[0]
            this.reportMId = mId0
        })

        // 한명더 팔로우가 가능해야 한다.
        mvc.perform(MockMvcRequestBuilders.put("$prefix/$API_VERSION_4_0/profile/follow/{mId}", mId2Enc)
                            .headers(HttpHeaders().apply {
                                set(WmpHeaderKey.MID, "73742548")
                            })
        )
                .andExpect(MockMvcResultMatchers.status().isOk)
                .andDo(MockMvcResultHandlers.print())
    }

    @Test
    fun `GET) getValidNickname - 유저 닉네임 유효성 검사 - 중복으로 닉네임 사용 불가`() {
        val mId = 73742548L //73742549
        val nickname = "소니아"

        mvc.perform(MockMvcRequestBuilders.get("$prefix/$API_VERSION_4_0/valid/{nickname}", nickname)
                            .headers(HttpHeaders().apply {
                                set(WmpHeaderKey.MID, mId.toString())
                            })
        )
                .andExpect(MockMvcResultMatchers.status().is4xxClientError)
                .andDo(MockMvcResultHandlers.print())
                .andExpect(MockMvcResultMatchers.jsonPath("$.errors[0].code",
                                                          Matchers.`is`(ResponseCode.EXIST_USER_NAME.code)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.errors[0].detail",
                                                          Matchers.`is`(ResponseCode.EXIST_USER_NAME.message)))
    }

    @Test
    fun `GET) getValidNickname - 유저 닉네임 유효성 검사 - 13글자 이상 사용불가`() {
        val mId = 73742548L //73742549

        mvc.perform(MockMvcRequestBuilders.get("$prefix/$API_VERSION_4_0/valid/{nickname}", "1234567891013")
                            .headers(HttpHeaders().apply
                            {
                                set(WmpHeaderKey.MID, mId.toString())
                            })
        )
                .andExpect(MockMvcResultMatchers.status().is4xxClientError)
                .andDo(MockMvcResultHandlers.print())
                .andExpect(MockMvcResultMatchers.jsonPath("$.errors[0].code",
                        Matchers.`is`(ResponseCode.NOT_VALID_RANGE.code)))

    }

    @Test
    fun `GET) getHeaderMId - 로그인 유저의 인코딩된 mId 내리기 - headerMId = null`() {
        mvc.perform(MockMvcRequestBuilders.get("$prefix/$API_VERSION_4_0/me")
        )
                .andDo(MockMvcResultHandlers.print())
                .andExpect(MockMvcResultMatchers.status().is4xxClientError)
                .andExpect(MockMvcResultMatchers.jsonPath("$.errors[0].code",
                        Matchers.`is`(ResponseCode.REQUIRE_LOGIN.code)))
    }

    @Test
    fun `GET) getHeaderMId - 로그인 유저의 인코딩된 mId 내리기`() {
        val mId = 73742548L //73742549

        mvc.perform(MockMvcRequestBuilders.get("$prefix/$API_VERSION_4_0/me")
                .headers(HttpHeaders().apply
                {
                    set(WmpHeaderKey.MID, mId.toString())
                })
        )
                .andDo(MockMvcResultHandlers.print())
                .checkData("mId", ReviewCryptoUtil.encrypt(mId))
    }

    @Test
    fun `GET) getUserProfileInfo 성공 - orderOptNos가 없음`() {
        // given
        val mId = getTbViewBasicMemberInfo.mId //73742549

        tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo)

        val orderOptNO1 = 11111.toBigInteger()
        val orderOptNO2 = 22222.toBigInteger()

        tbViewOrderShippingInfoRepository.saveAll(listOf(
                DefaultObjectCreator.getTbViewOrderShippingInfo.apply {
                    orderOptNo = orderOptNO1
                    shippingCode = "D4"
                    orderMId = mId
                },
                DefaultObjectCreator.getTbViewOrderShippingInfo.apply {
                    orderOptNo = orderOptNO2
                    shippingCode = "D4"
                    orderMId = mId
                })
        )

        val tbReview = tbReviewRepository.save(
                DefaultObjectCreator.getTbReview.apply {
                    orderOptNo = orderOptNO1
                    reviewMId = mId
                }
        )

        // when
        val resultActions = mvc.perform(
                MockMvcRequestBuilders.get("$prefix/$API_VERSION_4_0/profile")
                        .headers(getHeaders)
        )

        // then
        resultActions
                .andDo(MockMvcResultHandlers.print())
                .andExpect(MockMvcResultMatchers.status().isOk)
    }

    @Test
    fun `GET) getUserProfileInfo 성공 - orderOptNos가 있음`() {
        // given
        val mId = getTbViewBasicMemberInfo.mId //73742549

        tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo)

        val orderOptNO1 = 11111.toBigInteger()
        val orderOptNO2 = 22222.toBigInteger()
        val orderOptNO4 = 44444.toBigInteger()
        val orderOptNO5 = 55555.toBigInteger()

        tbViewOrderShippingInfoRepository.saveAll(listOf(
                DefaultObjectCreator.getTbViewOrderShippingInfo.apply {
                    orderOptNo = orderOptNO1
                    shippingCode = "D4"
                    orderMId = mId
                },
                DefaultObjectCreator.getTbViewOrderShippingInfo.apply {
                    orderOptNo = orderOptNO2
                    shippingCode = "D4"
                    orderMId = mId
                },
                DefaultObjectCreator.getTbViewOrderShippingInfo.apply {
                    orderOptNo = orderOptNO4
                    shippingCode = "D4"
                    orderMId = mId
                },
                DefaultObjectCreator.getTbViewOrderShippingInfo.apply {
                    orderOptNo = orderOptNO5
                    shippingCode = "D4"
                    orderMId = mId
                })
        )

        val tbReview = tbReviewRepository.save(
                DefaultObjectCreator.getTbReview.apply {
                    orderOptNo = orderOptNO1
                    reviewMId = mId
                }
        )

        val tbReview4 = tbReviewRepository.save(
                DefaultObjectCreator.getTbReview.apply {
                    orderOptNo = orderOptNO4
                    reviewMId = mId
                    delYn = YnFlag.Const.Y
                }
        )

        val tbReview5 = tbReviewRepository.save(
                DefaultObjectCreator.getTbReview.apply {
                    orderOptNo = orderOptNO5
                    reviewMId = mId
                    exposureYn = YnFlag.Const.N
                }
        )

        // when
        val resultActions = mvc.perform(
                MockMvcRequestBuilders.get("$prefix/$API_VERSION_4_0/profile")
                        .headers(getHeaders)
                        .param("orderOptNos", "11111", "22222", "33333", "44444", "55555")
        )

        // then
        resultActions
                .andDo(MockMvcResultHandlers.print())
                .andExpect(MockMvcResultMatchers.status().isOk)
                .checkData("tmpReviews[0].orderOptNo", 11111)
                .checkData("tmpReviews[0].reviewStatusOrders", "WRITTEN")
                .checkData("tmpReviews[0].reviewSeq", tbReview.reviewSeq!!.toInt())
                .checkData("tmpReviews[1].orderOptNo", 22222)
                .checkData("tmpReviews[1].reviewStatusOrders", "WRITABLE")
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.tmpReviews[1].reviewSeq", Matchers.nullValue()))
                .checkData("tmpReviews[2].orderOptNo", 33333)
                .checkData("tmpReviews[2].reviewStatusOrders", "UNABLE_TO_WRITE")
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.tmpReviews[2].reviewSeq", Matchers.nullValue()))
                .checkData("tmpReviews[3].orderOptNo", 44444)
                .checkData("tmpReviews[3].reviewStatusOrders", "DELETED_REVIEW")
                .checkData("tmpReviews[3].reviewSeq", tbReview4.reviewSeq!!.toInt())
                .checkData("tmpReviews[4].orderOptNo", 55555)
                .checkData("tmpReviews[4].reviewStatusOrders", "DELETED_REVIEW")
                .checkData("tmpReviews[4].reviewSeq", tbReview5.reviewSeq!!.toInt())
    }
}