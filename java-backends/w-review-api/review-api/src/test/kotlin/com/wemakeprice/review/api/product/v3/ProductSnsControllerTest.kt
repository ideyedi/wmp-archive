package com.wemakeprice.review.api.product.v3

import com.fasterxml.jackson.databind.ObjectMapper
import com.nhaarman.mockitokotlin2.any
import com.nhaarman.mockitokotlin2.doNothing
import com.wemakeprice.green.web.client.header.WmpHeaderKey
import com.wemakeprice.review.DefaultObjectCreator
import com.wemakeprice.review.abstracts.*
import com.wemakeprice.review.api.product.ProductControllerTest
import com.wemakeprice.review.api.product.v3.dto.ReviewSearchFilterSns
import com.wemakeprice.review.common.MessageService
import com.wemakeprice.review.common.constants.API_VERSION_3_0
import com.wemakeprice.review.common.constants.RestrictionDivision
import com.wemakeprice.review.common.constants.ReviewExposeFlag
import com.wemakeprice.review.common.enums.ReviewSnsSortType
import com.wemakeprice.review.common.enums.WmpUserAgentType
import com.wemakeprice.review.config.RedisCacheConfig
import com.wemakeprice.review.core.ResponseCode
import com.wemakeprice.review.dao.wmp_review.entity.TbReview
import com.wemakeprice.review.dao.wmp_review.entity.TbReviewAttachFile
import com.wemakeprice.review.dao.wmp_review.repository.*
import com.wemakeprice.review.enums.AttachType
import com.wemakeprice.review.enums.YnFlag
import com.wemakeprice.review.lib.toDate
import com.wemakeprice.review.`object`.ReviewInfoTestUtil
import com.wemakeprice.review.`object`.ReviewListTestUtil
import org.junit.Before
import org.junit.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.mock.mockito.MockBean
import org.springframework.data.redis.cache.RedisCacheManager
import org.springframework.http.HttpHeaders
import org.springframework.http.MediaType
import org.springframework.restdocs.headers.HeaderDocumentation
import org.springframework.restdocs.mockmvc.MockMvcRestDocumentation
import org.springframework.restdocs.mockmvc.RestDocumentationRequestBuilders
import org.springframework.restdocs.payload.JsonFieldType
import org.springframework.restdocs.payload.PayloadDocumentation
import org.springframework.restdocs.request.RequestDocumentation
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders
import org.springframework.test.web.servlet.result.MockMvcResultHandlers
import org.springframework.test.web.servlet.result.MockMvcResultMatchers
import java.math.BigInteger
import java.time.LocalDate
import java.util.*
import kotlin.test.assertEquals

class ProductSnsControllerTest : ReviewControllerTestAbstract() {

    @Autowired
    private lateinit var tbReviewRepository: TbReviewRepository

    @Autowired
    private lateinit var tbReviewReportRepository: TbReviewReportRepository

    @Autowired
    private lateinit var tbReviewAttachFileRepository: TbReviewAttachFileRepository

    @Autowired
    private lateinit var tbReviewProdInfoRepository: TbReviewProdInfoRepository

    @Autowired
    private lateinit var tbReviewProdInfoInheritRepository: TbReviewProdInfoInheritRepository

    @Autowired
    private lateinit var tbUserRepository: TbUserRepository

    @Autowired
    private lateinit var tbUserRankingDailyRepository: TbUserRankingDailyRepository

    @Autowired
    private lateinit var tbViewBasicMemberInfoRepository: TbViewBasicMemberInfoRepository

    @Autowired
    private lateinit var tbViewBasicProdInfoRepository: TbViewBasicProdInfoRepository

    @Autowired
    private lateinit var tbViewOrderShippingInfoRepository: TbViewOrderShippingInfoRepository

    @Autowired
    private lateinit var tbViewMngRestrictionInfoRepository: TbViewMngRestrictionInfoRepository

    @Autowired
    private lateinit var wsinCtlgBuycdtSetProdMappingRepository: WsinCtlgBuycdtSetProdMappingRepository

    @Autowired
    private lateinit var tbProdParentMappingRepository: TbProdParentMappingRepository

    @Autowired
    private lateinit var redisCacheManager: RedisCacheManager

    @Autowired
    private lateinit var objectMapper: ObjectMapper

    @Autowired
    private lateinit var reviewListTestUtil: ReviewListTestUtil


    @MockBean
    private lateinit var messageService: MessageService

    @Before
    fun before() {
        doNothing().`when`(messageService).sendMessageNewFeed(any())

        tbReviewRepository.deleteAllInBatch()
        tbReviewReportRepository.deleteAllInBatch()
        tbReviewProdInfoRepository.deleteAllInBatch()
        tbReviewProdInfoInheritRepository.deleteAllInBatch()
        tbReviewAttachFileRepository.deleteAllInBatch()
        tbUserRepository.deleteAllInBatch()
        tbUserRankingDailyRepository.deleteAllInBatch()
        tbViewBasicProdInfoRepository.deleteAllInBatch()
        tbViewBasicMemberInfoRepository.deleteAllInBatch()
        tbViewOrderShippingInfoRepository.deleteAllInBatch()
        tbViewMngRestrictionInfoRepository.deleteAllInBatch()
        wsinCtlgBuycdtSetProdMappingRepository.deleteAllInBatch()
        tbProdParentMappingRepository.deleteAllInBatch()

        redisCacheManager.getCache(RedisCacheConfig.PRODUCT_BEST_REVIEWS_SNS_CACHE_KEY)?.clear()
        redisCacheManager.getCache(RedisCacheConfig.PRODUCT_REVIEWS_SNS_CACHE_KEY)?.clear()
        redisCacheManager.getCache(RedisCacheConfig.PRODUCT_BASIC_PROD_INFOS_SNS_CACHE_KEY)?.clear()
        redisCacheManager.getCache(RedisCacheConfig.PRODUCT_SATISFACTIONS_CACHE_KEY)?.clear()
        redisCacheManager.getCache(RedisCacheConfig.PRODUCT_SATISFACTION_RATES_CACHE_KEY)?.clear()
        redisCacheManager.getCache(RedisCacheConfig.PRODUCT_REVIEW_COUNTS_CACHE_KEY)?.clear()
        redisCacheManager.getCache(RedisCacheConfig.PRODUCT_PHOTO_REVIEW_COUNTS_CACHE_KEY)?.clear()
        redisCacheManager.getCache(RedisCacheConfig.PRODUCT_CATALOG_IDS_CACHE_KEY)?.clear()
        redisCacheManager.getCache(RedisCacheConfig.CATALOG_SATISFACTIONS_CACHE_KEY)?.clear()
        redisCacheManager.getCache(RedisCacheConfig.CATALOG_BEST_REVIEWS_SNS_CACHE_KEY)?.clear()
        redisCacheManager.getCache(RedisCacheConfig.CATALOG_SATISFACTIONS_CACHE_KEY)?.clear()
        redisCacheManager.getCache(RedisCacheConfig.CATALOG_IS_EXPOSE_REVIEWS_CACHE_KEY)?.clear()
    }

    private val getHeaders
        get() = HttpHeaders().apply {
            set(WmpHeaderKey.MID, "73742548")
        }

    private val prefix = "/product"

    fun feedReview(): MutableList<TbReview> {
        val tbReviews = mutableListOf<TbReview>().apply {
            add(DefaultObjectCreator.getTbReview.also {
                it.totalSatisfaction = 3
                it.regDate = Date()
                tbReviewRepository.save(it)
            })
            add(DefaultObjectCreator.getTbReview.also {
                it.score = 130F
                it.totalSatisfaction = 5
                tbReviewRepository.save(it)
            })
            add(DefaultObjectCreator.getTbReview.also {
                it.totalSatisfaction = 4
                tbReviewRepository.save(it)
            })
            add(DefaultObjectCreator.getTbReview.also {
                it.totalSatisfaction = 5
                tbReviewRepository.save(it)
            })
            add(DefaultObjectCreator.getTbReview.also {
                it.totalSatisfaction = 4
                tbReviewRepository.save(it)
            })
            add(DefaultObjectCreator.getTbReview.also {
                it.totalSatisfaction = 5
                tbReviewRepository.save(it)
            })
        }

        tbUserRepository.save(DefaultObjectCreator.getTbUser.apply {
            mId = 1345895
        })
        tbViewBasicMemberInfoRepository.save(DefaultObjectCreator.getTbViewBasicMemberInfo.apply {
            mId = 1345895
        })
        tbReviewProdInfoRepository.save(DefaultObjectCreator.getTbReviewProdInfo.apply {
            this.prodNo = prodNo
        })
        tbViewBasicProdInfoRepository.save(DefaultObjectCreator.getTbViewBasicProdInfo.apply {
            this.prodNo = prodNo
            dcateCd = 1 // 상품 세카테고리: 서베이 질문 맵핑과 연관
        })
        tbReviewProdInfoRepository.save(DefaultObjectCreator.getTbReviewProdInfo.apply {
            this.prodNo = prodNo
            this.totalReviewCount = 6
        })

        return tbReviews
    }

    fun feedReviewAndAttach(prodNo: BigInteger,
                            exposeReviewProd: String? = ReviewExposeFlag.Expose,
                            exposeReviewMngRestriction: String? = ReviewExposeFlag.ExposeLowerCase
    ): ReviewInfoTestUtil.ReviewSnsInfoTestDataSetupResult {
        val prodNo2 = 1000.toBigInteger()
        val mId = 1345895L
        val mId2 = 1111L

        val tbReviews = mutableListOf<TbReview>().apply {
            add(DefaultObjectCreator.getTbReview.also {
                it.attachCount = 3
                it.orderSatisfaction = 1
                it.reviewMId = mId2
                tbReviewRepository.save(it)
            })
            add(DefaultObjectCreator.getTbReview.also {
                it.attachCount = 2
                it.orderSatisfaction = 1
                tbReviewRepository.save(it)
            })
            add(DefaultObjectCreator.getTbReview.also {
                it.attachCount = 5
                it.orderSatisfaction = 3
                tbReviewRepository.save(it)
            })
            add(DefaultObjectCreator.getTbReview.also {
                it.prodNo = prodNo2
                it.attachCount = 1
                it.orderSatisfaction = 4
                tbReviewRepository.save(it)
            })
            add(DefaultObjectCreator.getTbReview.also {
                it.attachCount = 5
                it.orderSatisfaction = 3
                it.score = 100F
                tbReviewRepository.save(it)
            })
            add(DefaultObjectCreator.getTbReview.also {
                it.attachCount = 5
                it.orderSatisfaction = 3
                it.score = 99F
                tbReviewRepository.save(it)
            })
        }

        val tbReviewAttachFiles = mutableListOf<TbReviewAttachFile>().apply {
            add(DefaultObjectCreator.getTbReviewAttachFile.also {
                it.reviewSeq = tbReviews[0].reviewSeq!!
                it.sortNo = 1
                tbReviewAttachFileRepository.save(it)
            })
            add(DefaultObjectCreator.getTbReviewAttachFile.also {
                it.reviewSeq = tbReviews[0].reviewSeq!!
                it.sortNo = 2
                it.delYn = YnFlag.Const.Y
                tbReviewAttachFileRepository.save(it)
            })
            add(DefaultObjectCreator.getTbReviewAttachFile.also {
                it.reviewSeq = tbReviews[1].reviewSeq!!
                it.sortNo = 1
                tbReviewAttachFileRepository.save(it)
            })
            add(DefaultObjectCreator.getTbReviewAttachFile.also {
                it.reviewSeq = tbReviews[0].reviewSeq!!
                it.sortNo = 2
                tbReviewAttachFileRepository.save(it)
            })
            add(DefaultObjectCreator.getTbReviewAttachFile.also {
                it.reviewSeq = tbReviews[1].reviewSeq!!
                it.sortNo = 2
                tbReviewAttachFileRepository.save(it)
            })
            add(DefaultObjectCreator.getTbReviewAttachFile.also {
                it.reviewSeq = tbReviews[2].reviewSeq!!
                it.sortNo = 1
                tbReviewAttachFileRepository.save(it)
            })
            add(DefaultObjectCreator.getTbReviewAttachFile.also {
                it.reviewSeq = tbReviews[2].reviewSeq!!
                it.sortNo = 2
                tbReviewAttachFileRepository.save(it)
            })
            add(DefaultObjectCreator.getTbReviewAttachFile.also {
                it.reviewSeq = tbReviews[3].reviewSeq!!
                it.sortNo = 1
                tbReviewAttachFileRepository.save(it)
            })
        }

        tbReviewProdInfoRepository.save(DefaultObjectCreator.getTbReviewProdInfo.apply {
            this.prodNo = prodNo
            photoCount = 6
            totalReviewCount = 5
            orderTotalPoint = 11

            this.originPhotoCount = 6
            this.originTotalReviewCount = 5
            this.originOrderTotalPoint = 11
        })
        tbReviewProdInfoRepository.save(DefaultObjectCreator.getTbReviewProdInfo.apply {
            this.prodNo = prodNo2
            photoCount = 1
            totalReviewCount = 1
            orderTotalPoint = 4

            this.originPhotoCount = 1
            this.originTotalReviewCount = 1
            this.originOrderTotalPoint = 4
        })
        tbViewBasicProdInfoRepository.save(DefaultObjectCreator.getTbViewBasicProdInfo.apply {
            this.prodNo = prodNo
            dealId = 10000
            optionId = 300
            reviewDisp = exposeReviewProd
        })
        tbViewBasicProdInfoRepository.save(DefaultObjectCreator.getTbViewBasicProdInfo.apply {
            this.prodNo = prodNo2
            dealId = 10000
            optionId = 400
            reviewDisp = exposeReviewProd
        })

        if (null != exposeReviewMngRestriction) {
            tbViewMngRestrictionInfoRepository.save(DefaultObjectCreator.getTbViewMngRestrictionInfo.apply {
                restrictionDivision = RestrictionDivision.REVIEW
                cateCd = 0
                useYn = exposeReviewMngRestriction
            })
        }

        tbUserRepository.save(DefaultObjectCreator.getTbUser.apply {
            this.mId = mId
        })
        tbUserRepository.save(DefaultObjectCreator.getTbUser.apply {
            this.mId = mId2
        })
        tbViewBasicMemberInfoRepository.save(DefaultObjectCreator.getTbViewBasicMemberInfo.apply {
            this.mId = mId
        })
        tbViewBasicMemberInfoRepository.save(DefaultObjectCreator.getTbViewBasicMemberInfo.apply {
            this.mId = mId2
        })
        tbReviewProdInfoInheritRepository.save(DefaultObjectCreator.getTbReviewProdInfoInherit.apply {
            this.prodNo = prodNo
        })

        tbUserRankingDailyRepository.save(
                DefaultObjectCreator.getTbUserRankingDaily.copy(rankingDate = LocalDate.now().toDate(),
                                                                mId = mId2,
                                                                ranking = 10)
        )

        return ReviewInfoTestUtil.ReviewSnsInfoTestDataSetupResult(
                tbReviews,
                tbReviewAttachFiles
        )
    }

    @Test
    fun `v3_0 - 구매후기 리스트 info - 베스트 + 최신순 조회`() {
        val prodNo = 10001875.toBigInteger()
        val tbReviews = feedReview()

        tbReviews.apply {
            this.forEach { review ->
                review.content = "당신이 떠나시던 그 날은 그렇게 비가 왔어요"
                review.orderSatisfaction = 4
                tbReviewRepository.save(review)
            }
        }

        mvc.perform(
                MockMvcRequestBuilders.get("$prefix/$API_VERSION_3_0/{productNo}/review/info", prodNo)
                        .headers(getHeaders)
                        .header(WmpHeaderKey.USER_AGENT_TYPE, WmpUserAgentType.APP.name)
                        .contentType(MediaType.APPLICATION_JSON_UTF8))
                .andDo(MockMvcResultHandlers.print())
                .andExpect(MockMvcResultMatchers.status().isOk)
                .checkData("isExposeReview", true)
                .checkData("reviewList.reviewCount", 6)
                .checkSize("reviewList.reviews", 6)
                .checkData("reviewList.reviews[0].reviewSeq", tbReviews[0].reviewSeq!!.toInt())
                .checkData("reviewList.reviews[0].isBest", true)
                .checkData("reviewList.reviews[1].reviewSeq", tbReviews[5].reviewSeq!!.toInt())
                .doesNotExist("reviewList.reviews[5].isBest")
    }

    @Test
    fun `v3_0 - 구매후기 리스트 조회 - 베스트 + 최신순 조회`() {
        val prodNo = 10001875.toBigInteger()
        val tbReviews = feedReview()

        tbReviews.apply {
            for (i in 0..4) {
                add(DefaultObjectCreator.getTbReview.also {
                    tbReviewRepository.save(it)
                })
            }
        }.apply {
            this.forEach { review ->
                review.content = "당신이 떠나시던 그 날은 그렇게 비가 왔어요"
                review.orderSatisfaction = 4
                tbReviewRepository.save(review)
            }
        }

        run {
            var reviewSearchFilterJson = ObjectMapper().writeValueAsString(
                    ReviewSearchFilterSns(
                            page = 1,
                            limit = 10
                    ))

            mvc.perform(
                    MockMvcRequestBuilders.post("$prefix/$API_VERSION_3_0/{productNo}/review/search", prodNo)
                            .headers(getHeaders)
                            .header(WmpHeaderKey.USER_AGENT_TYPE, WmpUserAgentType.APP.name)
                            .content(reviewSearchFilterJson)
                            .contentType(MediaType.APPLICATION_JSON_UTF8))
                    .andDo(MockMvcResultHandlers.print())
                    .andExpect(MockMvcResultMatchers.status().isOk)
                    .checkData("reviewCount", 11)
                    .checkSize("reviews", 10)
                    .checkData("reviews[0].reviewSeq", tbReviews[0].reviewSeq!!.toInt())
                    .checkData("reviews[1].reviewSeq", tbReviews[10].reviewSeq!!.toInt())
                    .checkData("pagination.blockStart", 1)
                    .checkData("pagination.blockEnd", 2)
                    .checkData("pagination.page", 1)
                    .checkData("pagination.limit", 10)
                    .checkData("pagination.totalCount", 11)
                    .checkData("pagination.totalPage", 2)

            reviewSearchFilterJson = ObjectMapper().writeValueAsString(
                    ReviewSearchFilterSns(
                            page = 2,
                            limit = 10,
                            bestReviewSeqs = listOf(tbReviews[0].reviewSeq!!)
                    ))
            mvc.perform(
                    MockMvcRequestBuilders.post("$prefix/$API_VERSION_3_0/{productNo}/review/search", prodNo)
                            .headers(getHeaders)
                            .header(WmpHeaderKey.USER_AGENT_TYPE, WmpUserAgentType.APP.name)
                            .content(reviewSearchFilterJson)
                            .contentType(MediaType.APPLICATION_JSON_UTF8))
                    .andDo(MockMvcResultHandlers.print())
                    .andExpect(MockMvcResultMatchers.status().isOk)
                    .checkData("reviewCount", 11)
                    .checkSize("reviews", 1)
                    .checkData("reviews[0].reviewSeq", tbReviews[1].reviewSeq!!.toInt())
                    .checkData("pagination.blockStart", 1)
                    .checkData("pagination.blockEnd", 2)
                    .checkData("pagination.page", 2)
                    .checkData("pagination.limit", 10)
                    .checkData("pagination.totalCount", 11)
                    .checkData("pagination.totalPage", 2)
        }
    }

    @Test
    fun `v3_0 - 구매후기 리스트 조회 - 리뷰 리스트는 해당 상품 번호로 정렬 방식에 따라 바뀌어야 한다`() {
        val prodNo = 10001875.toBigInteger()
        val tbReviews = feedReview()

        run {
            val reviewSearchFilterJson = ObjectMapper().writeValueAsString(
                    ReviewSearchFilterSns(
                            page = 1,
                            limit = 10,
                            sortType = ReviewSnsSortType.RECENTLY
                    ))

            mvc.perform(
                    MockMvcRequestBuilders.post("$prefix/$API_VERSION_3_0/{productNo}/review/search", prodNo)
                            .headers(getHeaders)
                            .header(WmpHeaderKey.USER_AGENT_TYPE, WmpUserAgentType.APP.name)
                            .content(reviewSearchFilterJson)
                            .contentType(MediaType.APPLICATION_JSON_UTF8))
                    .andDo(MockMvcResultHandlers.print())
                    .andExpect(MockMvcResultMatchers.status().isOk)
                    .checkData("reviewCount", 6)
                    .checkSize("reviews", 6)
                    .checkData("reviews[0].reviewSeq", tbReviews[5].reviewSeq!!.toInt())
                    .checkData("reviews[1].reviewSeq", tbReviews[4].reviewSeq!!.toInt())
                    .checkData("pagination.blockStart", 1)
                    .checkData("pagination.blockEnd", 1)
                    .checkData("pagination.page", 1)
                    .checkData("pagination.limit", 10)
                    .checkData("pagination.totalCount", 6)
                    .checkData("pagination.totalPage", 1)
        }

        run {
            val reviewSearchFilterJson = ObjectMapper().writeValueAsString(
                    ReviewSearchFilterSns(
                            page = 1,
                            limit = 10,
                            sortType = ReviewSnsSortType.HIGHER_SATISFACTION
                    ))

            mvc.perform(
                    MockMvcRequestBuilders.post("$prefix/$API_VERSION_3_0/{productNo}/review/search", prodNo)
                            .headers(getHeaders)
                            .content(reviewSearchFilterJson)
                            .contentType(MediaType.APPLICATION_JSON_UTF8))
                    .andDo(MockMvcResultHandlers.print())
                    .andExpect(MockMvcResultMatchers.status().isOk)
                    .checkData("reviewCount", 6)
                    .checkSize("reviews", 6)
                    .checkData("reviews[0].reviewSeq", tbReviews[5].reviewSeq!!.toInt())
                    .checkData("reviews[1].reviewSeq", tbReviews[3].reviewSeq!!.toInt())
                    .checkData("pagination.blockStart", 1)
                    .checkData("pagination.blockEnd", 1)
                    .checkData("pagination.page", 1)
                    .checkData("pagination.limit", 10)
                    .checkData("pagination.totalCount", 6)
                    .checkData("pagination.totalPage", 1)

        }

        run {
            val reviewSearchFilterJson = ObjectMapper().writeValueAsString(
                    ReviewSearchFilterSns(
                            page = 1,
                            limit = 10,
                            sortType = ReviewSnsSortType.LOWER_SATISFACTION
                    ))

            mvc.perform(
                    RestDocumentationRequestBuilders.post("$prefix/$API_VERSION_3_0/{productNo}/review/search", prodNo)
                            .headers(getHeaders)
                            .content(reviewSearchFilterJson)
                            .contentType(MediaType.APPLICATION_JSON_UTF8))
                    .andDo(MockMvcResultHandlers.print())
                    .andExpect(MockMvcResultMatchers.status().isOk)
                    .checkData("reviewCount", 6)
                    .checkSize("reviews", 6)
                    .checkData("reviews[0].reviewSeq", tbReviews[0].reviewSeq!!.toInt())
                    .checkData("reviews[1].reviewSeq", tbReviews[4].reviewSeq!!.toInt())
                    .checkData("pagination.blockStart", 1)
                    .checkData("pagination.blockEnd", 1)
                    .checkData("pagination.page", 1)
                    .checkData("pagination.limit", 10)
                    .checkData("pagination.totalCount", 6)
                    .checkData("pagination.totalPage", 1)
                    .andDo(MockMvcRestDocumentation.document(
                            "product-review-list-$API_VERSION_3_0",
                            HeaderDocumentation.requestHeaders(
                                    HeaderDocumentation.headerWithName(WmpHeaderKey.MID).description("MID")
                            ),
                            RequestDocumentation.pathParameters(
                                    RequestDocumentation.parameterWithName("productNo").description("상품번호")
                            ),
                            PayloadDocumentation.requestFields(
                                    PayloadDocumentation.fieldWithPath("page").description("페이지 번호"),
                                    PayloadDocumentation.fieldWithPath("limit").description("리턴 개수(기본값: 10)"),
                                    PayloadDocumentation.fieldWithPath("sortType").description("정렬 타입 (최신순: RECENTLY | 평점높은순: HIGHER_SATISFACTION | 평점낮은순: LOWER_SATISFACTION)"),
                                    PayloadDocumentation.fieldWithPath("photoReviewOnly").description("포토 리뷰만"),
                                    PayloadDocumentation.fieldWithPath("bestReviewSeqs").description("제외 reviewSeq 리스트")
                            ),
                            PayloadDocumentation.responseFields(
                                    PayloadDocumentation.fieldWithPath("data.reviewCount").description("구매후기 개수"),
                                    PayloadDocumentation.fieldWithPath("data.reviews[]").description("구매후기 목록"),
                                    PayloadDocumentation.fieldWithPath("data.reviews[].reviewSeq").description("구매후기 시퀀스"),
                                    PayloadDocumentation.fieldWithPath("data.reviews[].productNo").description("상품번호"),
                                    PayloadDocumentation.fieldWithPath("data.reviews[].productName").description("상품명"),
                                    PayloadDocumentation.fieldWithPath("data.reviews[].optionName").description("옵션명"),
                                    PayloadDocumentation.fieldWithPath("data.reviews[].userName").description("유저명(마스킹ID or 실명)"),
                                    PayloadDocumentation.fieldWithPath("data.reviews[].profileImageUri").description("유저 프로필 이미지 URI"),
                                    PayloadDocumentation.fieldWithPath("data.reviews[].satisfaction").description("상품 만족도"),
                                    PayloadDocumentation.fieldWithPath("data.reviews[].reviewDate").description("구매후기 작성일"),
                                    PayloadDocumentation.fieldWithPath("data.reviews[].reviewContent").description("구매후기 내용"),
                                    PayloadDocumentation.fieldWithPath("data.reviews[].helpfulCount").description("도움된 횟수"),
                                    PayloadDocumentation.fieldWithPath("data.reviews[].reviewImages[]").description("구매후기에 포함된 이미지 URI 목록"),
                                    PayloadDocumentation.fieldWithPath("data.reviews[].mId").description("암호화된 작성자 MID"),
                                    PayloadDocumentation.fieldWithPath("data.reviews[].isAdult").description("성인 상품 여부"),
                                    PayloadDocumentation.fieldWithPath("data.reviews[].isWithdraw").description("탈퇴 여부"),
                                    PayloadDocumentation.fieldWithPath("data.reviews[].isMine").description("본인 구매후기 여부"),
                                    PayloadDocumentation.fieldWithPath("data.reviews[].isBlind").description("블라인드 여부"),
                                    PayloadDocumentation.fieldWithPath("data.reviews[].isHelpful").description("도움이 돼요 눌림 여부"),
                                    PayloadDocumentation.fieldWithPath("data.reviews[].isReported").description("본인 신고 여부"),
                                    PayloadDocumentation.fieldWithPath("data.reviews[].isBanned").description("차단 여부"),
                                    PayloadDocumentation.fieldWithPath("data.reviews[].isWishlist").description("위시 상품 여부"),
                                    PayloadDocumentation.fieldWithPath("data.reviews[].badge").description("유저가 가진 배지들"),
                                    PayloadDocumentation.fieldWithPath("data.reviews[].thumbnailUri").description(
                                            "섬네일 이미지 주소"),
                                    PayloadDocumentation.fieldWithPath("data.reviews[].linkShareReview.type").description(
                                            "리뷰 공유 타입"),
                                    PayloadDocumentation.fieldWithPath("data.reviews[].linkShareReview.value").description(
                                            "리뷰 공유 URL"),
                                    PayloadDocumentation.fieldWithPath("data.reviews[].isUserReported").description("유저 신고 여부"),
                                    PayloadDocumentation.fieldWithPath("data.pagination").description("구매후기 페이지 정보"),
                                    PayloadDocumentation.fieldWithPath("data.pagination.blockStart").description("블럭 시작 번호"),
                                    PayloadDocumentation.fieldWithPath("data.pagination.blockEnd").description("블럭 끝 번호"),
                                    PayloadDocumentation.fieldWithPath("data.pagination.page").description("현재 페이지"),
                                    PayloadDocumentation.fieldWithPath("data.pagination.limit").description("페이지당 게시물 수"),
                                    PayloadDocumentation.fieldWithPath("data.pagination.totalCount").description("페이지당 게시물 수"),
                                    PayloadDocumentation.fieldWithPath("data.pagination.totalPage").description("전체 페이지 수")
                            )
                    )
                    )
        }

        run {
            val reviewSearchFilterJson = ObjectMapper().writeValueAsString(
                    ReviewSearchFilterSns(
                            page = 1,
                            limit = 10,
                            sortType = ReviewSnsSortType.RECENTLY
                    ))

            mvc.perform(
                    RestDocumentationRequestBuilders.post("$prefix/$API_VERSION_3_0/{productNo}/review/search", prodNo)
                            .headers(getHeaders)
                            .content(reviewSearchFilterJson)
                            .contentType(MediaType.APPLICATION_JSON_UTF8)
            )
                    .andDo(MockMvcResultHandlers.print())
                    .andExpect(MockMvcResultMatchers.status().isOk)
                    .checkData("reviewCount", 6)
                    .checkSize("reviews", 6)
                    .checkData("reviews[0].reviewSeq", tbReviews[5].reviewSeq!!.toInt())
                    .checkData("pagination.blockStart", 1)
                    .checkData("pagination.blockEnd", 1)
                    .checkData("pagination.page", 1)
                    .checkData("pagination.limit", 10)
                    .checkData("pagination.totalCount", 6)
                    .checkData("pagination.totalPage", 1)
        }
    }

    @Test
    fun `v3_0 - 구매후기 리스트 조회 - 사진리뷰만 조회시 동영상리뷰도 같이 조회되어야 한다`() {
        val mId = 1L
        val prodNo = 10001875.toBigInteger()

        tbUserRepository.save(DefaultObjectCreator.getTbUser.apply { this.mId = mId })

        tbViewBasicMemberInfoRepository.save(DefaultObjectCreator.getTbViewBasicMemberInfo.apply { this.mId = mId })

        val tbViewBasicProdInfo = tbViewBasicProdInfoRepository.save(DefaultObjectCreator.getTbViewBasicProdInfo.apply {
            this.prodNo = prodNo
        })

        val tbReviews = tbReviewRepository.saveAll(listOf(
                DefaultObjectCreator.getTbReview.apply {
                    this.prodNo = prodNo
                    this.reviewMId = mId
                    this.attachCount = 1
                    this.regDate = LocalDate.now().toDate()
                },
                DefaultObjectCreator.getTbReview.apply {
                    this.prodNo = prodNo
                    this.reviewMId = mId
                    this.attachVodCount = 1
                }
        ))

        tbReviewAttachFileRepository.saveAll(listOf(
                DefaultObjectCreator.getTbReviewAttachFile.apply {
                    this.reviewSeq = tbReviews[0].reviewSeq!!
                    this.sortNo = 1
                },
                DefaultObjectCreator.getTbReviewAttachFile.apply {
                    this.reviewSeq = tbReviews[1].reviewSeq!!
                    this.sortNo = 1
                    this.attachUrl = attachUrl
                    this.attachType = attachType
                    this.vodDuration = vodDuration
                }
        ))

        tbReviewProdInfoRepository.save(
                DefaultObjectCreator.getTbReviewProdInfo.apply {
                    this.prodNo = prodNo
                    this.totalReviewCount = 2
                    this.photoCount = 1
                    this.vodCount = 1
                    this.orderTotalPoint = 9
                })

        run {
            val reviewSearchFilterJson = ObjectMapper().writeValueAsString(
                    ReviewSearchFilterSns(
                            page = 1,
                            limit = 10,
                            sortType = ReviewSnsSortType.RECENTLY,
                            photoReviewOnly = true
                    ))

            mvc.perform(
                    RestDocumentationRequestBuilders.post("$prefix/$API_VERSION_3_0/{productNo}/review/search", prodNo)
                            .headers(getHeaders)
                            .content(reviewSearchFilterJson)
                            .contentType(MediaType.APPLICATION_JSON_UTF8)
            )
                    .andDo(MockMvcResultHandlers.print())
                    .andExpect(MockMvcResultMatchers.status().isOk)
                    .checkData("reviewCount", 2)
                    .checkSize("reviews", 2)
        }

        tbViewMngRestrictionInfoRepository.save(DefaultObjectCreator.getTbViewMngRestrictionInfo.apply {
            this.prodNo = tbViewBasicProdInfo!!.prodNo
            cateCd = tbViewBasicProdInfo.dcateCd
            useYn = ReviewExposeFlag.UnExposeLowerCase
        })

        // 리뷰노출제한된 상품의 리뷰는 조회되면 안된다
        run {
            val reviewSearchFilterJson = ObjectMapper().writeValueAsString(
                    ReviewSearchFilterSns(
                            page = 1,
                            limit = 10,
                            sortType = ReviewSnsSortType.RECENTLY,
                            photoReviewOnly = true
                    ))

            mvc.perform(
                    RestDocumentationRequestBuilders.post("$prefix/$API_VERSION_3_0/{productNo}/review/search", prodNo)
                            .headers(getHeaders)
                            .content(reviewSearchFilterJson)
                            .contentType(MediaType.APPLICATION_JSON_UTF8)
            )
                    .andDo(MockMvcResultHandlers.print())
                    .andExpect(MockMvcResultMatchers.status().isOk)
                    .checkData("reviewCount", 0)
                    .checkSize("reviews", 0)
        }
    }

    @Test
    fun `v3_0 - 구매후기 전체 조회 - 정상 조회`() {
        val prodNo = 10001875.toBigInteger()
        val setupResult = feedReviewAndAttach(prodNo)

        mvc.perform(
                RestDocumentationRequestBuilders.get("$prefix/$API_VERSION_3_0/{productNo}/review/info", prodNo)
                        .headers(getHeaders.apply {
                            set(WmpHeaderKey.MID, "1111")
                        })
                        .param("limit", "10"))
                .andDo(MockMvcResultHandlers.print())
                .andExpect(MockMvcResultMatchers.status().isOk)
                .checkData("isExposeReview", true)
                .checkData("isExposeLegacyReview", false)
                .checkData("legacyReviewCount", 0)

                .checkData("satisfactionRate.satisfaction", 2.2)
                .checkData("satisfactionRate.rateItems[0].itemName", "5점")
                .checkData("satisfactionRate.rateItems[0].percentage", 0)
                .checkData("satisfactionRate.rateItems[1].itemName", "4점")
                .checkData("satisfactionRate.rateItems[1].percentage", 0)
                .checkData("satisfactionRate.rateItems[2].itemName", "3점")
                .checkData("satisfactionRate.rateItems[2].percentage", 60)
                .checkData("satisfactionRate.rateItems[3].itemName", "2점")
                .checkData("satisfactionRate.rateItems[3].percentage", 0)
                .checkData("satisfactionRate.rateItems[4].itemName", "1점")
                .checkData("satisfactionRate.rateItems[4].percentage", 40)

                .checkData("reviewList.reviewCount", 5)
                .checkSize("reviewList.reviews", 5)
                .checkData("reviewList.reviews[0].reviewSeq", setupResult.tbReviews[5].reviewSeq!!.toInt())
                .checkData("reviewList.reviews[0].productName", "양말")
                .checkData("reviewList.reviews[0].optionName", "양말 15")
                .checkData("reviewList.reviews[0].userName", "테스터")
                .checkData("reviewList.reviews[0].profileImageUri", "https://internal.example.com/profile/test.jpg")
                .checkData("reviewList.reviews[0].satisfaction", 3)
                .checkData("reviewList.reviews[0].reviewDate", "2019.11.19")
                .checkData("reviewList.reviews[0].reviewContent", "당신이 떠나시던 그 날은 그렇게 비가 왔어요")
                .checkData("reviewList.reviews[0].helpfulCount", 1)
                .checkData("reviewList.reviews[0].isBlind", false)
                .checkData("reviewList.reviews[0].isWithdraw", false)
                .checkData("reviewList.reviews[0].isMine", false)
                .checkData("reviewList.reviews[0].mId", "MTM0NTg5NQ==")
                .checkData("reviewList.reviews[0].isHelpful", false)
                .checkData("reviewList.reviews[0].isReported", false)
                .checkData("reviewList.reviews[0].isAdult", false)
                .checkData("reviewList.reviews[0].thumbnailUri",
                           "https://internal.example.com/wmp-product/5/187/10001875/10001875_small.jpg")

                .checkData("reviewList.reviews[1].reviewSeq", setupResult.tbReviews[4].reviewSeq!!.toInt())
                .checkData("reviewList.reviews[1].isMine", false)

                .checkData("reviewList.reviews[2].reviewSeq", setupResult.tbReviews[2].reviewSeq!!.toInt())
                .checkData("reviewList.reviews[2].isMine", false)

                .checkData("reviewList.pagination.blockStart", 1)
                .checkData("reviewList.pagination.blockEnd", 1)
                .checkData("reviewList.pagination.page", 1)
                .checkData("reviewList.pagination.limit", 10)
                .checkData("reviewList.pagination.totalCount", 5)
                .checkData("reviewList.pagination.totalPage", 1)

                .andDo(
                        MockMvcRestDocumentation.document(
                                "product-review-info-$API_VERSION_3_0",
                                HeaderDocumentation.requestHeaders(
                                        HeaderDocumentation.headerWithName(WmpHeaderKey.MID).description("MID")
                                ),
                                RequestDocumentation.requestParameters(
                                        RequestDocumentation.parameterWithName("limit").description("리턴 개수"),
                                        RequestDocumentation.parameterWithName("isIncludeCatalog").description("카탈로그 여부").optional()
                                ),
                                RequestDocumentation.pathParameters(
                                        RequestDocumentation.parameterWithName("productNo").description("상품번호")
                                ),
                                PayloadDocumentation.responseFields(
                                        PayloadDocumentation.fieldWithPath("data.legacyReviewCount").description("레거시 구매후기 개수"),
                                        PayloadDocumentation.fieldWithPath("data.isExposeReview").description("구매후기 노출 여부").optional(),
                                        PayloadDocumentation.fieldWithPath("data.catalogId").description("카탈로그 번호").optional()
                                                .type(JsonFieldType.STRING),
                                        PayloadDocumentation.fieldWithPath("data.isExposeLegacyReview").description("레거시 구매후기 노출 여부")
                                                .optional(),
                                        PayloadDocumentation.fieldWithPath("data.satisfactionRate").description("상품만족도 평균 및 비율"),
                                        PayloadDocumentation.fieldWithPath("data.satisfactionRate.satisfaction").description(
                                                "상품 만족도 평균"),
                                        PayloadDocumentation.fieldWithPath("data.satisfactionRate.rateItems").description(
                                                "상품 만족도 비율"),
                                        PayloadDocumentation.fieldWithPath("data.satisfactionRate.rateItems[].itemName").description(
                                                "만족도 항목"),
                                        PayloadDocumentation.fieldWithPath("data.satisfactionRate.rateItems[].percentage")
                                                .description("만족도 항목의 비율"),
                                        PayloadDocumentation.fieldWithPath("data.reviewList").description("구매후기 목록"),
                                        PayloadDocumentation.fieldWithPath("data.reviewList.reviewCount").description("구매후기 개수"),
                                        PayloadDocumentation.fieldWithPath("data.reviewList.reviews").description("상품에 포함된 구매후기 목록"),
                                        PayloadDocumentation.fieldWithPath("data.reviewList.reviews[].reviewSeq").description(
                                                "구매후기 시퀀스"),
                                        PayloadDocumentation.fieldWithPath("data.reviewList.reviews[].productNo").description(
                                                "상품번호"),
                                        PayloadDocumentation.fieldWithPath("data.reviewList.reviews[].productName").description(
                                                "상품명"),
                                        PayloadDocumentation.fieldWithPath("data.reviewList.reviews[].optionName").description(
                                                "옵션명"),
                                        PayloadDocumentation.fieldWithPath("data.reviewList.reviews[].userName")
                                                .description("유저명(마스킹ID or 실명)"),
                                        PayloadDocumentation.fieldWithPath("data.reviewList.reviews[].profileImageUri")
                                                .description("유저 이미지 URI"),
                                        PayloadDocumentation.fieldWithPath("data.reviewList.reviews[].satisfaction").description(
                                                "상품 만족도"),
                                        PayloadDocumentation.fieldWithPath("data.reviewList.reviews[].reviewDate").description(
                                                "구매후기 작성일"),
                                        PayloadDocumentation.fieldWithPath("data.reviewList.reviews[].reviewContent").description(
                                                "구매후기 내용"),
                                        PayloadDocumentation.fieldWithPath("data.reviewList.reviews[].helpfulCount").description(
                                                "도움된 횟수"),
                                        PayloadDocumentation.fieldWithPath("data.reviewList.reviews[].reviewImages")
                                                .description("구매후기에 포함된 이미지 URI 목록"),
                                        PayloadDocumentation.fieldWithPath("data.reviewList.reviews[].reviewImages[].attachSeq")
                                                .description("첨부파일 시퀀스"),
                                        PayloadDocumentation.fieldWithPath("data.reviewList.reviews[].reviewImages[].sortNo")
                                                .description("정렬 순번"),
                                        PayloadDocumentation.fieldWithPath("data.reviewList.reviews[].reviewImages[].uri")
                                                .description("이미지 URI"),
                                        PayloadDocumentation.fieldWithPath("data.reviewList.reviews[].reviewImages[].width")
                                                .description("이미지 넓이"),
                                        PayloadDocumentation.fieldWithPath("data.reviewList.reviews[].reviewImages[].height")
                                                .description("이미지 높이"),
                                        PayloadDocumentation.fieldWithPath("data.reviewList.reviews[].reviewImages[].attachType")
                                                .description("첨부파일 종류 (IMG, VOD)"),
                                        PayloadDocumentation.fieldWithPath("data.reviewList.reviews[].isHelpful").description(
                                                "도움이 돼요 눌림 여부"),
                                        PayloadDocumentation.fieldWithPath("data.reviewList.reviews[].isReported").description(
                                                "본인 신고 여부"),
                                        PayloadDocumentation.fieldWithPath("data.reviewList.reviews[].isWithdraw").description(
                                                "탈퇴 여부"),
                                        PayloadDocumentation.fieldWithPath("data.reviewList.reviews[].isMine").description(
                                                "자신이 작성한 여부"),
                                        PayloadDocumentation.fieldWithPath("data.reviewList.reviews[].mId").description(
                                                "암호화 된 구매후기 작성자 MID"),
                                        PayloadDocumentation.fieldWithPath("data.reviewList.reviews[].isAdult").description(
                                                "성인 상품 여부"),
                                        PayloadDocumentation.fieldWithPath("data.reviewList.reviews[].isBlind").description(
                                                "블라인드 여부"),
                                        PayloadDocumentation.fieldWithPath("data.reviewList.reviews[].isBanned").description(
                                                "차단 여부"),
                                        PayloadDocumentation.fieldWithPath("data.reviewList.reviews[].isWishlist").description(
                                                "위시 상품 여부"),
                                        PayloadDocumentation.fieldWithPath("data.reviewList.reviews[].badge").description(
                                                "유저가 가진 배지들"),
                                        PayloadDocumentation.fieldWithPath("data.reviewList.reviews[].badge.userRanking")
                                                .description("유저 랭킹 배지 (top1,top2 ... top10, top50, top100, top500, top1000)")
                                                .optional(),
                                        PayloadDocumentation.fieldWithPath("data.reviewList.reviews[].thumbnailUri").description(
                                                "섬네일 이미지 주소"),
                                        PayloadDocumentation.fieldWithPath("data.reviewList.reviews[].linkShareReview.type").description(
                                                "리뷰 공유 타입"),
                                        PayloadDocumentation.fieldWithPath("data.reviewList.reviews[].linkShareReview.value").description(
                                                "리뷰 공유 URL"),
                                        PayloadDocumentation.fieldWithPath("data.reviewList.reviews[].isUserReported").description("유저 신고 여부"),
                                        PayloadDocumentation.fieldWithPath("data.reviewList.pagination").description("구매후기 페이지 정보"),
                                        PayloadDocumentation.fieldWithPath("data.reviewList.pagination.blockStart").description(
                                                "블럭 시작 번호"),
                                        PayloadDocumentation.fieldWithPath("data.reviewList.pagination.blockEnd").description(
                                                "블럭 끝 번호"),
                                        PayloadDocumentation.fieldWithPath("data.reviewList.pagination.page").description(
                                                "현재 페이지"),
                                        PayloadDocumentation.fieldWithPath("data.reviewList.pagination.limit").description(
                                                "페이지당 게시물 수"),
                                        PayloadDocumentation.fieldWithPath("data.reviewList.pagination.totalCount").description(
                                                "페이지당 게시물 수"),
                                        PayloadDocumentation.fieldWithPath("data.reviewList.pagination.totalPage").description(
                                                "전체 페이지 수")
                                )
                        ))

        mvc.perform(MockMvcRequestBuilders.get("$prefix/{prodNo}/review/info", prodNo)
                            .headers(getHeaders.apply {
                                set(WmpHeaderKey.MID, "1111")
                            })
                            .param("page", "1")
                            .param("limit", "2"))
                .andExpect(MockMvcResultMatchers.status().isOk)
                .andDo(MockMvcResultHandlers.print())
                .checkData("isExposeReview", true)
                .checkData("isExposeLegacyReview", false)
                .checkData("legacyReviewCount", 0)

                .checkData("satisfactionRate.satisfaction", 2.2)
                .checkData("satisfactionRate.rateItems[0].itemName", "5점")
                .checkData("satisfactionRate.rateItems[0].percentage", 0)
                .checkData("satisfactionRate.rateItems[1].itemName", "4점")
                .checkData("satisfactionRate.rateItems[1].percentage", 0)
                .checkData("satisfactionRate.rateItems[2].itemName", "3점")
                .checkData("satisfactionRate.rateItems[2].percentage", 60)
                .checkData("satisfactionRate.rateItems[3].itemName", "2점")
                .checkData("satisfactionRate.rateItems[3].percentage", 0)
                .checkData("satisfactionRate.rateItems[4].itemName", "1점")
                .checkData("satisfactionRate.rateItems[4].percentage", 40)

                .checkData("reviewList.reviewCount", 5)
                .checkSize("reviewList.reviews", 2)
                .checkData("reviewList.reviews[0].reviewSeq", setupResult.tbReviews[4].reviewSeq!!.toInt())
                .checkData("reviewList.reviews[1].reviewSeq", setupResult.tbReviews[5].reviewSeq!!.toInt())
                .checkData("reviewList.pagination.blockStart", 1)
                .checkData("reviewList.pagination.blockEnd", 3)
                .checkData("reviewList.pagination.page", 1)
                .checkData("reviewList.pagination.limit", 2)
                .checkData("reviewList.pagination.totalCount", 5)
                .checkData("reviewList.pagination.totalPage", 3)

    }

    @Test
    fun `v3_0 - 구매후기 전체 조회 - 카탈로그 여부 파라미터에 따라 카탈로그 혹은 상품 리뷰 조회`() {
        val prodNo = 10001875.toBigInteger()
        val prodNo2 = 1000.toBigInteger()
        val catalogId = 11L

        val setupResult = feedReviewAndAttach(prodNo)

        setupResult.tbReviews.apply {
            forEach {
                if (it.prodNo == prodNo2)
                    it.score = 100F
                it.regDate = Date()
                it.content = "당신이 떠나시던 그 날은 그렇게 비가 왔어요"
            }
        }.run {
            tbReviewRepository.saveAll(this)
        }

        wsinCtlgBuycdtSetProdMappingRepository.save(DefaultObjectCreator.getWsinCtlgBuycdtSetProdMapping.apply {
            this.prodNo = prodNo
            this.ctlgSeq = catalogId
        })

        wsinCtlgBuycdtSetProdMappingRepository.save(DefaultObjectCreator.getWsinCtlgBuycdtSetProdMapping.apply {
            this.prodNo = prodNo2
            this.ctlgSeq = catalogId
        })

        mvc.perform(MockMvcRequestBuilders.get("$prefix/$API_VERSION_3_0/{productNo}/review/info", prodNo)
                            .headers(getHeaders.apply {
                                set(WmpHeaderKey.MID, "1111")
                            })
                            .param("isIncludeCatalog", "true"))
                .andExpect(MockMvcResultMatchers.status().isOk)
                .andDo(MockMvcResultHandlers.print())
                .checkData("isExposeReview", true)
                .checkData("catalogId", catalogId.toInt())
                .checkData("satisfactionRate.satisfaction", 2.5)

                .checkSize("reviewList.reviews", 6)
                .checkData("reviewList.reviewCount", 6)

                .checkData("reviewList.reviews[0].reviewSeq", setupResult.tbReviews[3].reviewSeq!!.toInt())
                .checkData("reviewList.reviews[0].productNo", prodNo2.toInt())
                .checkData("reviewList.reviews[1].reviewSeq", setupResult.tbReviews[5].reviewSeq!!.toInt())
                .checkData("reviewList.reviews[1].productNo", prodNo.toInt())

                .checkData("reviewList.pagination.blockStart", 1)
                .checkData("reviewList.pagination.blockEnd", 1)
                .checkData("reviewList.pagination.page", 1)
                .checkData("reviewList.pagination.limit", 10)
                .checkData("reviewList.pagination.totalCount", 6)
                .checkData("reviewList.pagination.totalPage", 1)


        mvc.perform(MockMvcRequestBuilders.get("$prefix/$API_VERSION_3_0/{productNo}/review/info", prodNo)
                            .headers(getHeaders.apply {
                                set(WmpHeaderKey.MID, "1111")
                            }))
                .andExpect(MockMvcResultMatchers.status().isOk)
                .andDo(MockMvcResultHandlers.print())
                .checkData("isExposeReview", true)
                .doesNotExist("catalogId")
                .checkData("satisfactionRate.satisfaction", 2.2)

                .checkSize("reviewList.reviews", 5)
                .checkData("reviewList.reviewCount", 5)

                .checkData("reviewList.reviews[0].reviewSeq", setupResult.tbReviews[5].reviewSeq!!.toInt())
                .checkData("reviewList.reviews[0].productNo", prodNo.toInt())
                .checkData("reviewList.reviews[1].reviewSeq", setupResult.tbReviews[4].reviewSeq!!.toInt())
                .checkData("reviewList.reviews[1].productNo", prodNo.toInt())
                .checkData("reviewList.reviews[2].reviewSeq", setupResult.tbReviews[2].reviewSeq!!.toInt())
                .checkData("reviewList.reviews[2].productNo", prodNo.toInt())

                .checkData("reviewList.pagination.blockStart", 1)
                .checkData("reviewList.pagination.blockEnd", 1)
                .checkData("reviewList.pagination.page", 1)
                .checkData("reviewList.pagination.limit", 10)
                .checkData("reviewList.pagination.totalCount", 5)
                .checkData("reviewList.pagination.totalPage", 1)
    }

    @Test
    fun `v3_0 - 구매후기 전체 조회 - 정상 조회 - 상품 리뷰 비노출 설정시 리뷰 내용 제거 `() {
        val prodNo = 10001875.toBigInteger()
        val setupResult = feedReviewAndAttach(prodNo, ReviewExposeFlag.UnExpose)

        mvc.perform(
                RestDocumentationRequestBuilders.get("$prefix/$API_VERSION_3_0/{productNo}/review/info", prodNo)
                        .headers(getHeaders.apply {
                            set(WmpHeaderKey.MID, "1111")
                        })
                        .param("limit", "10"))
                .andDo(MockMvcResultHandlers.print())
                .andExpect(MockMvcResultMatchers.status().isOk)
                .checkData("isExposeReview", false)
                .checkData("reviewList.reviewCount", 5)
                .checkSize("reviewList.reviews", 5)
                .checkData("reviewList.reviews[0].reviewSeq", setupResult.tbReviews[5].reviewSeq!!.toInt())
                .checkData("reviewList.reviews[0].reviewContent", "")
                .checkData("reviewList.reviews[0].isMine", false)
                .checkData("reviewList.reviews[0].mId", "MTM0NTg5NQ==")
                .checkData("reviewList.reviews[0].isAdult", false)
                .checkData("reviewList.reviews[1].reviewSeq", setupResult.tbReviews[4].reviewSeq!!.toInt())
                .checkData("reviewList.reviews[1].reviewContent", "")
                .checkData("reviewList.reviews[1].isMine", false)
                .checkData("reviewList.reviews[2].reviewSeq", setupResult.tbReviews[2].reviewSeq!!.toInt())
                .checkData("reviewList.reviews[2].reviewContent", "")
                .checkData("reviewList.reviews[2].isMine", false)
    }

    @Test
    fun `v3_0 - 구매후기 전체 조회 - 정상 조회 - 카테고리 리뷰 비노출 설정시 리뷰 내용 제거 `() {
        val prodNo = 10001875.toBigInteger()
        val setupResult = feedReviewAndAttach(prodNo, ReviewExposeFlag.Expose, ReviewExposeFlag.UnExposeLowerCase)

        mvc.perform(
                RestDocumentationRequestBuilders.get("$prefix/$API_VERSION_3_0/{productNo}/review/info", prodNo)
                        .headers(getHeaders.apply {
                            set(WmpHeaderKey.MID, "1111")
                        })
                        .param("limit", "10"))
                .andDo(MockMvcResultHandlers.print())
                .andExpect(MockMvcResultMatchers.status().isOk)
                .checkData("isExposeReview", false)
                .checkData("reviewList.reviewCount", 5)
                .checkSize("reviewList.reviews", 5)
                .checkData("reviewList.reviews[0].reviewSeq", setupResult.tbReviews[5].reviewSeq!!.toInt())
                .checkData("reviewList.reviews[0].reviewContent", "")
                .checkData("reviewList.reviews[0].isMine", false)
                .checkData("reviewList.reviews[0].mId", "MTM0NTg5NQ==")
                .checkData("reviewList.reviews[0].isAdult", false)
                .checkData("reviewList.reviews[1].reviewSeq", setupResult.tbReviews[4].reviewSeq!!.toInt())
                .checkData("reviewList.reviews[1].reviewContent", "")
                .checkData("reviewList.reviews[1].isMine", false)
                .checkData("reviewList.reviews[2].reviewSeq", setupResult.tbReviews[2].reviewSeq!!.toInt())
                .checkData("reviewList.reviews[2].reviewContent", "")
                .checkData("reviewList.reviews[2].isMine", false)
    }

    @Test
    fun `v3_0 - 구매후기 BEST 조회 - 정상 조회`() {
        val prodNo = 10001875.toBigInteger()
        val setupResult = feedReviewAndAttach(prodNo)

        setupResult.tbReviews.apply {
            forEach {
                it.regDate = Date()
                it.content = "당신이 떠나시던 그 날은 그렇게 비가 왔어요"
                it.orderSatisfaction = 4
            }
        }.run {
            tbReviewRepository.saveAll(this)
        }

        mvc.perform(
                RestDocumentationRequestBuilders.get("$prefix/$API_VERSION_3_0/{productNo}/review/info/best", prodNo)
                        .headers(getHeaders.apply {
                            set(WmpHeaderKey.MID, "1111")
                        })
                        .param("limit", "10"))
                .andDo(MockMvcResultHandlers.print())
                .andExpect(MockMvcResultMatchers.status().isOk)
                .checkData("isExposeReview", true)
                .checkData("satisfactionRate", 2.2)
                .checkSize("reviewList.reviews", 5)
                .checkData("reviewList.reviewCount", 5)

                .checkData("reviewList.reviews[0].reviewSeq", setupResult.tbReviews[4].reviewSeq!!.toInt())
                .checkData("reviewList.reviews[0].productName", "양말")
                .checkData("reviewList.reviews[0].optionName", "양말 15")
                .checkData("reviewList.reviews[0].userName", "테스터")
                .checkData("reviewList.reviews[0].profileImageUri", "https://internal.example.com/profile/test.jpg")
                .checkData("reviewList.reviews[0].satisfaction", 4)
                .checkData("reviewList.reviews[0].reviewContent", "당신이 떠나시던 그 날은 그렇게 비가 왔어요")
                .checkData("reviewList.reviews[0].helpfulCount", 1)
                .checkData("reviewList.reviews[0].isBlind", false)
                .checkData("reviewList.reviews[0].isWithdraw", false)
                .checkData("reviewList.reviews[0].isMine", false)
                .checkData("reviewList.reviews[0].mId", "MTM0NTg5NQ==")
                .checkData("reviewList.reviews[0].isHelpful", false)
                .checkData("reviewList.reviews[0].isReported", false)
                .checkData("reviewList.reviews[0].isAdult", false)

                .checkData("reviewList.reviews[1].reviewSeq", setupResult.tbReviews[5].reviewSeq!!.toInt())
                .checkData("reviewList.reviews[1].isMine", false)

                .checkData("reviewList.reviews[2].reviewSeq", setupResult.tbReviews[2].reviewSeq!!.toInt())
                .checkData("reviewList.reviews[2].isMine", false)

                .checkData("reviewList.pagination.blockStart", 1)
                .checkData("reviewList.pagination.blockEnd", 1)
                .checkData("reviewList.pagination.page", 1)
                .checkData("reviewList.pagination.limit", 5)
                .checkData("reviewList.pagination.totalCount", 5)
                .checkData("reviewList.pagination.totalPage", 1)
    }

    @Test
    fun `v3_0 - 구매후기 BEST 조회 - 카탈로그가 존재하는 상품일 경우 카탈로그 BEST 조회`() {
        val prodNo = 10001875.toBigInteger()
        val prodNo2 = 1000.toBigInteger()
        val catalogId = 11L

        val setupResult = feedReviewAndAttach(prodNo)

        setupResult.tbReviews.apply {
            forEach {
                if (it.prodNo == prodNo2)
                    it.score = 100F
                it.regDate = Date()
                it.content = "당신이 떠나시던 그 날은 그렇게 비가 왔어요"
                it.orderSatisfaction = 4
            }
        }.run {
            tbReviewRepository.saveAll(this)
        }

        mvc.perform(
                RestDocumentationRequestBuilders.get("$prefix/$API_VERSION_3_0/{productNo}/review/info/best", prodNo)
                        .headers(getHeaders.apply {
                            set(WmpHeaderKey.MID, "1111")
                        })
                        .param("limit", "10"))
                .andDo(MockMvcResultHandlers.print())
                .andExpect(MockMvcResultMatchers.status().isOk)
                .checkData("satisfactionRate", 2.2)
                .checkSize("reviewList.reviews", 5)
                .checkData("reviewList.reviewCount", 5)

                .checkData("reviewList.reviews[0].reviewSeq", setupResult.tbReviews[4].reviewSeq!!.toInt())
                .checkData("reviewList.reviews[0].productNo", prodNo.toInt())
                .checkData("reviewList.reviews[1].reviewSeq", setupResult.tbReviews[5].reviewSeq!!.toInt())
                .checkData("reviewList.reviews[1].productNo", prodNo.toInt())
                .checkData("reviewList.reviews[2].reviewSeq", setupResult.tbReviews[2].reviewSeq!!.toInt())
                .checkData("reviewList.reviews[2].productNo", prodNo.toInt())

                .checkData("reviewList.pagination.blockStart", 1)
                .checkData("reviewList.pagination.blockEnd", 1)
                .checkData("reviewList.pagination.page", 1)
                .checkData("reviewList.pagination.limit", 5)
                .checkData("reviewList.pagination.totalCount", 5)
                .checkData("reviewList.pagination.totalPage", 1)


        wsinCtlgBuycdtSetProdMappingRepository.save(DefaultObjectCreator.getWsinCtlgBuycdtSetProdMapping.apply {
            this.prodNo = prodNo
            this.ctlgSeq = catalogId
        })

        wsinCtlgBuycdtSetProdMappingRepository.save(DefaultObjectCreator.getWsinCtlgBuycdtSetProdMapping.apply {
            this.prodNo = prodNo2
            this.ctlgSeq = catalogId
        })

        Thread.sleep(5000)

        mvc.perform(
                RestDocumentationRequestBuilders.get("$prefix/$API_VERSION_3_0/{productNo}/review/info/best", prodNo)
                        .headers(getHeaders.apply {
                            set(WmpHeaderKey.MID, "1111")
                        })
                        .param("limit", "10"))
                .andDo(MockMvcResultHandlers.print())
                .andExpect(MockMvcResultMatchers.status().isOk)
                .checkData("isExposeReview", true)
                .checkData("satisfactionRate", 2.5)
                .checkSize("reviewList.reviews", 5)
                .checkData("reviewList.reviewCount", 6)

                .checkData("reviewList.reviews[0].reviewSeq", setupResult.tbReviews[4].reviewSeq!!.toInt())
                .checkData("reviewList.reviews[0].productNo", prodNo.toInt())
                .checkData("reviewList.reviews[1].reviewSeq", setupResult.tbReviews[3].reviewSeq!!.toInt())
                .checkData("reviewList.reviews[1].productNo", prodNo2.toInt())

                .checkData("reviewList.pagination.blockStart", 1)
                .checkData("reviewList.pagination.blockEnd", 2)
                .checkData("reviewList.pagination.page", 1)
                .checkData("reviewList.pagination.limit", 5)
                .checkData("reviewList.pagination.totalCount", 6)
                .checkData("reviewList.pagination.totalPage", 2)
    }

    @Test
    fun `v3_0 - 구매후기 BEST 조회 - 카탈로그 번호 조회 캐싱`() {
        val prodNo = 10001875.toBigInteger()
        val prodNo2 = 1000.toBigInteger()
        val catalogId = 11L

        val setupResult = feedReviewAndAttach(prodNo)

        setupResult.tbReviews.apply {
            forEach {
                if (it.prodNo == prodNo2)
                    it.score = 100F
                it.regDate = Date()
                it.content = "당신이 떠나시던 그 날은 그렇게 비가 왔어요"
                it.orderSatisfaction = 4
            }
        }.run {
            tbReviewRepository.saveAll(this)
        }

        mvc.perform(
                RestDocumentationRequestBuilders.get("$prefix/$API_VERSION_3_0/{productNo}/review/info/best", prodNo)
                        .headers(getHeaders.apply {
                            set(WmpHeaderKey.MID, "1111")
                        })
                        .param("limit", "10"))
                .andDo(MockMvcResultHandlers.print())
                .andExpect(MockMvcResultMatchers.status().isOk)
                .checkData("satisfactionRate", 2.2)
                .checkSize("reviewList.reviews", 5)
                .checkData("reviewList.reviewCount", 5)

                .checkData("reviewList.reviews[0].reviewSeq", setupResult.tbReviews[4].reviewSeq!!.toInt())
                .checkData("reviewList.reviews[0].productNo", prodNo.toInt())
                .checkData("reviewList.reviews[1].reviewSeq", setupResult.tbReviews[5].reviewSeq!!.toInt())
                .checkData("reviewList.reviews[1].productNo", prodNo.toInt())
                .checkData("reviewList.reviews[2].reviewSeq", setupResult.tbReviews[2].reviewSeq!!.toInt())
                .checkData("reviewList.reviews[2].productNo", prodNo.toInt())

                .checkData("reviewList.pagination.blockStart", 1)
                .checkData("reviewList.pagination.blockEnd", 1)
                .checkData("reviewList.pagination.page", 1)
                .checkData("reviewList.pagination.limit", 5)
                .checkData("reviewList.pagination.totalCount", 5)
                .checkData("reviewList.pagination.totalPage", 1)


        wsinCtlgBuycdtSetProdMappingRepository.save(DefaultObjectCreator.getWsinCtlgBuycdtSetProdMapping.apply {
            this.prodNo = prodNo
            this.ctlgSeq = catalogId
        })

        wsinCtlgBuycdtSetProdMappingRepository.save(DefaultObjectCreator.getWsinCtlgBuycdtSetProdMapping.apply {
            this.prodNo = prodNo2
            this.ctlgSeq = catalogId
        })

        mvc.perform(
                RestDocumentationRequestBuilders.get("$prefix/$API_VERSION_3_0/{productNo}/review/info/best", prodNo)
                        .headers(getHeaders.apply {
                            set(WmpHeaderKey.MID, "1111")
                        })
                        .param("limit", "10"))
                .andDo(MockMvcResultHandlers.print())
                .andExpect(MockMvcResultMatchers.status().isOk)
                .checkData("satisfactionRate", 2.2)
                .checkSize("reviewList.reviews", 5)
                .checkData("reviewList.reviewCount", 5)

                .checkData("reviewList.reviews[0].reviewSeq", setupResult.tbReviews[4].reviewSeq!!.toInt())
                .checkData("reviewList.reviews[0].productNo", prodNo.toInt())
                .checkData("reviewList.reviews[1].reviewSeq", setupResult.tbReviews[5].reviewSeq!!.toInt())
                .checkData("reviewList.reviews[1].productNo", prodNo.toInt())
                .checkData("reviewList.reviews[2].reviewSeq", setupResult.tbReviews[2].reviewSeq!!.toInt())
                .checkData("reviewList.reviews[2].productNo", prodNo.toInt())

                .checkData("reviewList.pagination.blockStart", 1)
                .checkData("reviewList.pagination.blockEnd", 1)
                .checkData("reviewList.pagination.page", 1)
                .checkData("reviewList.pagination.limit", 5)
                .checkData("reviewList.pagination.totalCount", 5)
                .checkData("reviewList.pagination.totalPage", 1)
    }

    @Test
    fun `v3_0 구매후기 등록 - trim 후 내용의 길이가 65000 글자를 벗어나면 에러가 발생해야 한다`() {
        tbViewBasicMemberInfoRepository.save(DefaultObjectCreator.getTbViewBasicMemberInfo.apply {
            mId = 1111
        })

        tbViewOrderShippingInfoRepository.save(DefaultObjectCreator.getTbViewOrderShippingInfo.apply {
            orderNo = 1234.toBigInteger()
            prodNo = 12345.toBigInteger()
            optNo = 123456.toBigInteger()
            orderMId = 1111
        })

        tbViewBasicProdInfoRepository.save(DefaultObjectCreator.getTbViewBasicProdInfo.apply {
            prodNo = 12345.toBigInteger()
        })

        val content = "12345"

        // 65001글자
        mvc.perform(MockMvcRequestBuilders.post("$prefix/$API_VERSION_3_0/{orderOptionNo}/review", 64528)
                            .headers(getHeaders.apply {
                                set(WmpHeaderKey.MID, "1111")
                            })
                            .content(objectMapper.writeValueAsString(DefaultObjectCreator.getReviewRequest.copy(
                                    content = "a${content.repeat(13000)}"
                            )))
                            .contentType(MediaType.APPLICATION_JSON))
                .checkError(ResponseCode.NOT_VALID_REVIEW_LENGTH_SNS)

        mvc.perform(MockMvcRequestBuilders.post("$prefix/$API_VERSION_3_0/{orderOptionNo}/review", 64528)
                            .headers(getHeaders.apply {
                                set(WmpHeaderKey.MID, "1111")
                            })
                            .content(objectMapper.writeValueAsString(DefaultObjectCreator.getReviewRequest.copy(
                                    content = "$content",
                                    imageAttachSeqList = listOf()
                            )))
                            .contentType(MediaType.APPLICATION_JSON))
                .andExpect(MockMvcResultMatchers.status().isOk)
                .andDo(MockMvcResultHandlers.print())
    }


    @Test
    fun `v3_0 구매후기 등록 - 조건에 이상이 없으면 성공해야 한다`() {
        val prodNo = 10001875.toBigInteger()

        tbViewBasicProdInfoRepository.save(DefaultObjectCreator.getTbViewBasicProdInfo.apply {
            this.prodNo = prodNo
        })

        tbViewBasicMemberInfoRepository.save(DefaultObjectCreator.getTbViewBasicMemberInfo.apply {
            mId = 1111
        })

        tbViewOrderShippingInfoRepository.save(DefaultObjectCreator.getTbViewOrderShippingInfo.apply {
            this.orderNo = 1111.toBigInteger()
            this.prodNo = prodNo
            this.optNo = 403778341.toBigInteger()
            this.orderMId = 1111
        })

        val imageAttachSeqs = mutableListOf<BigInteger>().apply {
            add(tbReviewAttachFileRepository.save(DefaultObjectCreator.getTbReviewAttachFile).attachSeq!!)
            add(tbReviewAttachFileRepository.save(DefaultObjectCreator.getTbReviewAttachFile.apply {
                attachType = AttachType.Const.VOD
            }).attachSeq!!)
        }

        mvc.perform(
                RestDocumentationRequestBuilders.post("$prefix/$API_VERSION_3_0/{orderOptionNo}/review", 64528)
                        .headers(getHeaders.apply {
                            set(WmpHeaderKey.MID, "1111")
                            set(WmpHeaderKey.USER_AGENT_TYPE, "MWEB")
                        })
                        .content(objectMapper.writeValueAsString(DefaultObjectCreator.getReviewRequest.copy(
                                satisfaction = 4,
                                imageAttachSeqList = imageAttachSeqs
                        )))
                        .contentType(MediaType.APPLICATION_JSON))
                .andDo(MockMvcResultHandlers.print())
                .andExpect(MockMvcResultMatchers.status().isOk)
                .checkData("isSuccess", true)
                .andDo(
                        MockMvcRestDocumentation.document(
                                "product-review-write-$API_VERSION_3_0",
                                HeaderDocumentation.requestHeaders(
                                        HeaderDocumentation.headerWithName(WmpHeaderKey.MID).description("MID"),
                                        HeaderDocumentation.headerWithName(WmpHeaderKey.USER_AGENT_TYPE).description("유저 에이전트 유형")
                                ),
                                RequestDocumentation.pathParameters(
                                        RequestDocumentation.parameterWithName("orderOptionNo").description("주문옵션번호")
                                ),
                                ProductControllerTest.reviewWriteRequestDocument(
                                        API_VERSION_3_0),
                                PayloadDocumentation.responseFields(
                                        PayloadDocumentation.fieldWithPath("data.isSuccess").description("등록 성공 여부")
                                )
                        )
                )

        tbUserRepository.findByMId(1111)!!.also {
            assertEquals("mor*****", it.nickname)
            assertEquals("", it.profileImageUri)
            assertEquals(YnFlag.Const.N, it.exposeNameYn)
            assertEquals(0, it.helpfulCount)
            assertEquals(1, it.reviewCount)
            assertEquals(330.9F, it.reviewScore)
            assertEquals(0F, it.feedbackScore)
            assertEquals(330.9F, it.totalScore)
        }

        tbReviewRepository.findByOrderOptNo(64528.toBigInteger())!!.also {
            assertEquals(1111.toBigInteger(), it.orderNo)
            assertEquals(10001875.toBigInteger(), it.prodNo)
            assertEquals(403778341.toBigInteger(), it.optNo)
            assertEquals(1111, it.reviewMId)
            assertEquals("[TEST]출고일미정 상품4", it.prodNm)
            assertEquals(8, it.totalSatisfaction)
            assertEquals(4, it.orderSatisfaction)
            assertEquals(4, it.shipSatisfaction)
            assertEquals("", it.reviewContent)
            assertEquals("1379 content", it.content)
            assertEquals("mor*****", it.reviewUserId)
            assertEquals("유*호", it.reviewUserName)
            assertEquals(3, it.userAgentCd)
            assertEquals(1, it.serviceCd)
            assertEquals(330.9F, it.score)
            assertEquals(1, it.attachCount)
            assertEquals(1, it.attachVodCount)

            tbReviewAttachFileRepository.findByReviewSeqOrderByAttachSeq(it.reviewSeq!!).also { attachFiles ->
                assertEquals(imageAttachSeqs[0], attachFiles[0].attachSeq)
                assertEquals(imageAttachSeqs[1], attachFiles[1].attachSeq)
            }
        }

        tbReviewProdInfoRepository.findByProdNo(prodNo)!!.also {
            assertEquals(1, it.photoCount)
            assertEquals(1, it.vodCount)
        }
    }

    @Test
    fun `v3_0 - 구매후기 작성창 - 정상 조회`() {
        val prodNo = 100017825.toBigInteger()
        val orderOptNo =
                tbViewOrderShippingInfoRepository.save(DefaultObjectCreator.getTbViewOrderShippingInfo).orderOptNo
        tbViewBasicMemberInfoRepository.save(DefaultObjectCreator.getTbViewBasicMemberInfo.apply {
            mId = 73742548
        })
        val cateCd = 4104849L
        tbViewBasicProdInfoRepository.save(DefaultObjectCreator.getTbViewBasicProdInfo.apply {
            this.prodNo = prodNo
            this.dcateCd = cateCd
        })

        mvc.perform(
                RestDocumentationRequestBuilders.get("$prefix/$API_VERSION_3_0/{orderOptionNo}/writable", orderOptNo)
                        .headers(getHeaders)
        )
                .andDo(MockMvcResultHandlers.print())
                .andExpect(MockMvcResultMatchers.status().isOk)
                .checkData("productOption.productName", "[TEST]출고일미정 상품4")
                .checkData("productOption.optionName", "옵션명은 이것")
                .checkData("productOption.thumbnailUri",
                           "https://internal.example.com/wmp-product/5/782/100017825/100017825_small.jpg")
                .checkData("isExposeReview", true)
                .andDo(
                        MockMvcRestDocumentation.document(
                                "product-review-writable-$API_VERSION_3_0",
                                HeaderDocumentation.requestHeaders(
                                        HeaderDocumentation.headerWithName(WmpHeaderKey.MID).description("MID")
                                ),
                                RequestDocumentation.pathParameters(
                                        RequestDocumentation.parameterWithName("orderOptionNo").description("주문옵션번호")
                                ),
                                PayloadDocumentation.responseFields(
                                        PayloadDocumentation.fieldWithPath("data.productOption.productNo").description("상품번호"),
                                        PayloadDocumentation.fieldWithPath("data.productOption.productName").description(
                                                "상품명"),
                                        PayloadDocumentation.fieldWithPath("data.productOption.optionName").description(
                                                "옵션명"),
                                        PayloadDocumentation.fieldWithPath("data.productOption.thumbnailUri").description(
                                                "섬네일 이미지 주소"),
                                        PayloadDocumentation.fieldWithPath("data.isExposeReview").description("구매후기 노출 딜 여부"),
                                        PayloadDocumentation.fieldWithPath("data.user.profileImageUri").description("유저 이미지 uri"),
                                        PayloadDocumentation.fieldWithPath("data.user.userName").description("유저명(마스킹ID or 닉네임)")
                                )
                        )
                )
    }

    @Test
    fun `v3_0 - 구매후기 작성창 - 기작성 리뷰 있을때 ReviewHaveWrittenReviewException`() {
        val prodNo = 100017825.toBigInteger()
        val orderOptNo =
                tbViewOrderShippingInfoRepository.save(DefaultObjectCreator.getTbViewOrderShippingInfo).orderOptNo
        tbViewBasicMemberInfoRepository.save(DefaultObjectCreator.getTbViewBasicMemberInfo.apply {
            mId = 73742548
        })
        val cateCd = 4104849L
        tbViewBasicProdInfoRepository.save(DefaultObjectCreator.getTbViewBasicProdInfo.apply {
            this.prodNo = prodNo
            this.dcateCd = cateCd
        })

        tbReviewRepository.save(DefaultObjectCreator.getTbReview.apply {
            this.orderOptNo = orderOptNo
            this.prodNo = prodNo
            reviewMId = 73742548
        })

        mvc.perform(
                RestDocumentationRequestBuilders.get("$prefix/$API_VERSION_3_0/{orderOptionNo}/writable", orderOptNo)
                        .headers(getHeaders)
        )
                .andDo(MockMvcResultHandlers.print())
                .checkError(ResponseCode.HAVE_WRITTEN_REVIEW)
    }
}