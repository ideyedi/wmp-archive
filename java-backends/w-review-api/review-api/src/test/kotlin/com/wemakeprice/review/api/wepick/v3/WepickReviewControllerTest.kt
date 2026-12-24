package com.wemakeprice.review.api.wepick.v3

import com.wemakeprice.green.web.client.header.WmpHeaderKey
import com.wemakeprice.review.DefaultObjectCreator
import com.wemakeprice.review.`object`.ReviewInfoTestUtil
import com.wemakeprice.review.abstracts.ReviewControllerTestAbstract
import com.wemakeprice.review.abstracts.checkData
import com.wemakeprice.review.abstracts.checkSize
import com.wemakeprice.review.common.constants.API_VERSION_3_0
import com.wemakeprice.review.common.constants.RestrictionDivision
import com.wemakeprice.review.common.constants.ReviewExposeFlag
import com.wemakeprice.review.config.RedisCacheConfig
import com.wemakeprice.review.dao.wmp_public.repository.DealProdRepository
import com.wemakeprice.review.dao.wmp_public.repository.ProdRepository
import com.wemakeprice.review.dao.wmp_review.entity.TbReview
import com.wemakeprice.review.dao.wmp_review.entity.TbReviewAttachFile
import com.wemakeprice.review.dao.wmp_review.repository.*
import com.wemakeprice.review.enums.YnFlag
import com.wemakeprice.review.lib.ReviewCryptoUtil
import com.wemakeprice.review.lib.toDate
import org.junit.Before
import org.junit.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.data.redis.cache.RedisCacheManager
import org.springframework.http.HttpHeaders
import org.springframework.restdocs.headers.HeaderDocumentation
import org.springframework.restdocs.mockmvc.MockMvcRestDocumentation
import org.springframework.restdocs.mockmvc.RestDocumentationRequestBuilders
import org.springframework.restdocs.payload.JsonFieldType
import org.springframework.restdocs.payload.PayloadDocumentation
import org.springframework.restdocs.request.RequestDocumentation
import org.springframework.test.web.servlet.result.MockMvcResultHandlers
import org.springframework.test.web.servlet.result.MockMvcResultMatchers
import java.math.BigInteger
import java.time.LocalDate
import java.util.*

class WepickReviewControllerTest : ReviewControllerTestAbstract() {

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
    private lateinit var prodRepository: ProdRepository

    @Autowired
    private lateinit var dealProdRepository: DealProdRepository

    @Autowired
    private lateinit var tbUserRepository: TbUserRepository

    @Autowired
    private lateinit var tbUserRankingDailyRepository: TbUserRankingDailyRepository

    @Autowired
    private lateinit var tbViewBasicMemberInfoRepository: TbViewBasicMemberInfoRepository

    @Autowired
    private lateinit var tbViewBasicProdInfoRepository: TbViewBasicProdInfoRepository

    @Autowired
    private lateinit var tbViewMngRestrictionInfoRepository: TbViewMngRestrictionInfoRepository

    @Autowired
    private lateinit var tbViewOrderShippingInfoRepository: TbViewOrderShippingInfoRepository

    @Autowired
    private lateinit var redisCacheManager: RedisCacheManager

    private val getHeaders
        get() = HttpHeaders().apply {
            set(WmpHeaderKey.MID, "73742548")
        }

    private val encryptMId = ReviewCryptoUtil.encrypt(73742549)

    private val prefix = "/app/wepick"

    @Before
    fun setupData() {
        tbReviewRepository.deleteAllInBatch()
        tbReviewReportRepository.deleteAllInBatch()
        tbReviewProdInfoRepository.deleteAllInBatch()
        tbReviewProdInfoInheritRepository.deleteAllInBatch()
        tbReviewAttachFileRepository.deleteAllInBatch()
        prodRepository.deleteAllInBatch()
        dealProdRepository.deleteAllInBatch()
        tbUserRepository.deleteAllInBatch()
        tbUserRankingDailyRepository.deleteAllInBatch()
        tbViewBasicProdInfoRepository.deleteAllInBatch()
        tbViewBasicMemberInfoRepository.deleteAllInBatch()
        tbViewMngRestrictionInfoRepository.deleteAllInBatch()
        tbViewOrderShippingInfoRepository.deleteAllInBatch()

        redisCacheManager.getCache(RedisCacheConfig.PRODUCT_BEST_REVIEWS_SNS_CACHE_KEY)?.clear()
        redisCacheManager.getCache(RedisCacheConfig.DEAL_BEST_REVIEWS_SNS_CACHE_KEY)?.clear()
    }

    fun feedReviewAndAttach(prodNo: BigInteger,
                            exposeReviewProd: String? = ReviewExposeFlag.Expose,
                            exposeReviewMngRestriction: String? = ReviewExposeFlag.ExposeLowerCase
    ): ReviewInfoTestUtil.ReviewSnsInfoTestDataSetupResult {
        val mId = 1345895L
        val mId2 = 1111L

        val tbReviews = mutableListOf<TbReview>().apply {
            add(DefaultObjectCreator.getTbReview.also {
                it.attachCount = 3
                it.orderSatisfaction = 1
                it.reviewMId = mId2
                it.score = 10.0F
                it.content = it.reviewContent
                tbReviewRepository.save(it)
            })
            add(DefaultObjectCreator.getTbReview.also {
                it.attachCount = 2
                it.orderSatisfaction = 1
                it.content = it.reviewContent
                tbReviewRepository.save(it)
            })
            add(DefaultObjectCreator.getTbReview.also {
                it.attachCount = 5
                it.orderSatisfaction = 3
                it.content = it.reviewContent
                tbReviewRepository.save(it)
            })
            add(DefaultObjectCreator.getTbReview.also {
                it.attachCount = 1
                it.orderSatisfaction = 4
                it.content = it.reviewContent
                tbReviewRepository.save(it)
            })
            add(DefaultObjectCreator.getTbReview.also {
                it.attachCount = 5
                it.orderSatisfaction = 3
                it.score = 100F
                it.content = it.reviewContent
                tbReviewRepository.save(it)
            })
            add(DefaultObjectCreator.getTbReview.also {
                it.attachCount = 5
                it.orderSatisfaction = 3
                it.score = 99F
                it.content = it.reviewContent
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
        })
        tbViewBasicProdInfoRepository.save(DefaultObjectCreator.getTbViewBasicProdInfo.apply {
            this.prodNo = prodNo
            dealId = 10000
            optionId = 300
            reviewDisp = exposeReviewProd
        })

        tbReviews.forEach {
            tbViewOrderShippingInfoRepository.save(DefaultObjectCreator.getTbViewOrderShippingInfo.apply {
                this.orderOptNo = it.orderOptNo!!
                this.prodNo = it.prodNo
                this.orderMId = it.reviewMId
            })
        }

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
    fun `위메프픽 상품 구매후기 조회 - 정상 조회`() {
        val prodNo = 10001875.toBigInteger()
        val setupResult = feedReviewAndAttach(prodNo)

        setupResult.tbReviews.apply {
            forEach {
                it.regDate = Date()
                it.orderSatisfaction = 4
            }
        }.run {
            tbReviewRepository.saveAll(this)
        }

        mvc.perform(
                RestDocumentationRequestBuilders.get("$prefix/$API_VERSION_3_0/product/review/info")
                        .headers(getHeaders.apply {
                            set(WmpHeaderKey.MID, "1111")
                        })
                        .param("productNo", prodNo.toString())
                        .param("reviewSeq", setupResult.tbReviews[0].reviewSeq.toString()))
                .andDo(MockMvcResultHandlers.print())
                .andExpect(MockMvcResultMatchers.status().isOk)
                .checkData("reviewCount", 6)
                .checkSize("reviews", 6)
                .checkData("reviews[0].isExposeReview", true)
                .checkData("reviews[0].productOption.productNo", 10001875)
                .checkData("reviews[0].productOption.productName", "[TEST]출고일미정 상품4")
                .checkData("reviews[0].productOption.optionName", "옵션명은 이것")
                .checkData("reviews[0].review.reviewSeq", setupResult.tbReviews[0].reviewSeq!!.toInt())
                .checkData("reviews[0].review.productName", "양말")
                .checkData("reviews[0].review.optionName", "양말 15")
                .checkData("reviews[0].review.userName", "테스터")
                .checkData("reviews[0].review.profileImageUri", "https://internal.example.com/profile/test.jpg")
                .checkData("reviews[0].review.satisfaction", 4)
                .checkData("reviews[0].review.reviewContent", "당신이 떠나시던 그 날은 그렇게 비가 왔어요")
                .checkData("reviews[0].review.helpfulCount", 1)
                .checkSize("reviews[0].review.reviewImages", 2)
                .checkData("reviews[0].review.isAdult", false)
                .checkData("reviews[0].review.isMine", true)
                .checkData("reviews[0].review.mId", "MTExMQ==")
                .checkData("reviews[0].review.isWithdraw", false)
                .checkData("reviews[0].review.isHelpful", false)
                .checkData("reviews[0].review.isReported", false)
                .checkData("reviews[0].review.isBlind", false)
                .checkData("reviews[0].review.isBlind", false)
                .checkData("reviews[0].user.profileImageUri", "https://internal.example.com/profile/test.jpg")
                .checkData("reviews[0].user.userName", "테스터")
                .checkData("reviews[0].reviewReportType[0].key", "ABUSE")
                .checkData("reviews[0].reviewReportType[0].value", "욕설 또는 비방")
                .checkData("reviews[0].reviewReportType[1].key", "ADVERTISE")
                .checkData("reviews[0].reviewReportType[1].value", "부적절한 홍보, 광고")
                .checkData("reviews[0].reviewReportType[2].key", "SEXUAL")
                .checkData("reviews[0].reviewReportType[2].value", "음란성 및 청소년에게 부적합한 내용")
                .checkData("reviews[0].reviewReportType[3].key", "COPYRIGHT")
                .checkData("reviews[0].reviewReportType[3].value", "저작권 침해 및 기타 사유")
                .andDo(
                        MockMvcRestDocumentation.document(
                                "wepick-product-$API_VERSION_3_0",
                                HeaderDocumentation.requestHeaders(
                                        HeaderDocumentation.headerWithName(WmpHeaderKey.MID).description("MID")
                                ),
                                RequestDocumentation.requestParameters(
                                        RequestDocumentation.parameterWithName("productNo").description("상품 번호"),
                                        RequestDocumentation.parameterWithName("reviewSeq").description("리뷰 시퀀스")
                                ),
                                PayloadDocumentation.responseFields(
                                        PayloadDocumentation.fieldWithPath("data.reviewCount")
                                                .description("리뷰 개수"),
                                        PayloadDocumentation.fieldWithPath("data.reviews[]")
                                                .description("리뷰 목록"),
                                        PayloadDocumentation.fieldWithPath("data.reviews[].productOption")
                                                .description("상품옵션정보"),
                                        PayloadDocumentation.fieldWithPath("data.reviews[].productOption.optionName")
                                                .description("옵션명"),
                                        PayloadDocumentation.fieldWithPath("data.reviews[].productOption.productName")
                                                .description("상품명"),
                                        PayloadDocumentation.fieldWithPath("data.reviews[].productOption.productNo")
                                                .description("상품번호"),
                                        PayloadDocumentation.fieldWithPath("data.reviews[].productOption.thumbnailUri")
                                                .description("섬네일 이미지 주소"),
                                        PayloadDocumentation.fieldWithPath("data.reviews[].review").description("리뷰정보"),
                                        PayloadDocumentation.fieldWithPath("data.reviews[].review.reviewSeq")
                                                .description("리뷰 시퀀스"),
                                        PayloadDocumentation.fieldWithPath("data.reviews[].review.productNo")
                                                .description("상품번호"),
                                        PayloadDocumentation.fieldWithPath("data.reviews[].review.productName")
                                                .description("상품명"),
                                        PayloadDocumentation.fieldWithPath("data.reviews[].review.optionName")
                                                .description("옵션명"),
                                        PayloadDocumentation.fieldWithPath("data.reviews[].review.userName")
                                                .description("유저명(마스킹ID | 실명)"),
                                        PayloadDocumentation.fieldWithPath("data.reviews[].review.profileImageUri")
                                                .description("유저 이미지 uri"),
                                        PayloadDocumentation.fieldWithPath("data.reviews[].review.satisfaction")
                                                .description("상품 만족도"),
                                        PayloadDocumentation.fieldWithPath("data.reviews[].review.reviewDate")
                                                .description("리뷰 작성일"),
                                        PayloadDocumentation.fieldWithPath("data.reviews[].review.reviewContent")
                                                .description("리뷰 내용"),
                                        PayloadDocumentation.fieldWithPath("data.reviews[].review.helpfulCount")
                                                .description("도움된 회수"),
                                        PayloadDocumentation.fieldWithPath("data.reviews[].review.reviewImages")
                                                .description("리뷰에 포함된 이미지 uri들"),
                                        PayloadDocumentation.fieldWithPath("data.reviews[].review.reviewImages[].attachSeq")
                                                .description("첨부파일 시퀀스").optional(),
                                        PayloadDocumentation.fieldWithPath("data.reviews[].review.reviewImages[].sortNo")
                                                .description("정렬 순번").optional(),
                                        PayloadDocumentation.fieldWithPath("data.reviews[].review.reviewImages[].uri")
                                                .description("이미지 URI").optional(),
                                        PayloadDocumentation.fieldWithPath("data.reviews[].review.reviewImages[].width")
                                                .description("이미지 넓이").optional(),
                                        PayloadDocumentation.fieldWithPath("data.reviews[].review.reviewImages[].height")
                                                .description("이미지 높이").optional(),
                                        PayloadDocumentation.fieldWithPath("data.reviews[].review.reviewImages[].attachType")
                                                .description("첨부파일 종류[IMG, VOD]").optional(),
                                        PayloadDocumentation.fieldWithPath("data.reviews[].review.mId")
                                                .description("암호화 된 리뷰어 m_id"),
                                        PayloadDocumentation.fieldWithPath("data.reviews[].review.isWithdraw")
                                                .description("탈퇴 여부"),
                                        PayloadDocumentation.fieldWithPath("data.reviews[].review.isAdult")
                                                .description("성인 상품 여부"),
                                        PayloadDocumentation.fieldWithPath("data.reviews[].review.isMine")
                                                .description("자신이 작성한 여부"),
                                        PayloadDocumentation.fieldWithPath("data.reviews[].review.isBlind")
                                                .description("블라인드 여부"),
                                        PayloadDocumentation.fieldWithPath("data.reviews[].review.isHelpful")
                                                .description("도움이 돼요 눌림 여부"),
                                        PayloadDocumentation.fieldWithPath("data.reviews[].review.isReported")
                                                .description("본인 신고 여부"),
                                        PayloadDocumentation.fieldWithPath("data.reviews[].review.isBanned")
                                                .description("차단 여부"),
                                        PayloadDocumentation.fieldWithPath("data.reviews[].review.isWishlist")
                                                .description("위시 상품 여부"),
                                        PayloadDocumentation.fieldWithPath("data.reviews[].review.badge")
                                                .description("유저가 가진 배지들"),
                                        PayloadDocumentation.fieldWithPath("data.reviews[].review.badge.userRanking")
                                                .description("유저 랭킹 배지 url").optional(),
                                        PayloadDocumentation.fieldWithPath("data.reviews[].review.thumbnailUri")
                                                .description("섬네일 이미지 주소"),
                                        PayloadDocumentation.fieldWithPath("data.reviews[].review.linkShareReview.type")
                                                .description("리뷰 공유 타입"),
                                        PayloadDocumentation.fieldWithPath("data.reviews[].review.linkShareReview.value")
                                                .description("리뷰 공유 URL"),
                                        PayloadDocumentation.fieldWithPath("data.reviews[].review.isUserReported")
                                                .description("유저 신고 여부"),
                                        PayloadDocumentation.fieldWithPath("data.reviews[].isExposeReview")
                                                .description("구매후기 노출 여부"),
                                        PayloadDocumentation.fieldWithPath("data.reviews[].helpfulMessage")
                                                .description("도움됨 메세지"),
                                        PayloadDocumentation.fieldWithPath("data.reviews[].badgeViewInfo")
                                                .description("배지 마우스 오버 중 보일 메세지들"),
                                        PayloadDocumentation.fieldWithPath("data.reviews[].badgeViewInfo.userRankingBadge")
                                                .description("유저 랭킹 배지"),
                                        PayloadDocumentation.fieldWithPath("data.reviews[].user.profileImageUri")
                                                .description("유저 이미지 uri"),
                                        PayloadDocumentation.fieldWithPath("data.reviews[].user.userName")
                                                .description("유저명(마스킹ID or 닉네임)"),
                                        PayloadDocumentation.fieldWithPath("data.reviews[].reviewReportType[]")
                                                .description("신고사유"),
                                        PayloadDocumentation.fieldWithPath("data.reviews[].reviewReportType[].key")
                                                .description("신고사유 key"),
                                        PayloadDocumentation.fieldWithPath("data.reviews[].reviewReportType[].value")
                                                .description("신고사유 value")
                                )
                        )
                )
    }

    @Test
    fun `위메프픽 상품 구매후기 조회 - 한 줄 리뷰가 베스트 리뷰 중 하나일 경우 베스트 리뷰에서 해당 리뷰는 제외한다`() {
        val prodNo = 10001875.toBigInteger()
        val setupResult = feedReviewAndAttach(prodNo)

        setupResult.tbReviews.apply {
            forEach {
                it.regDate = Date()
                it.orderSatisfaction = 4
            }
        }.run {
            tbReviewRepository.saveAll(this)
        }

        mvc.perform(
                RestDocumentationRequestBuilders.get("$prefix/$API_VERSION_3_0/product/review/info")
                        .headers(getHeaders.apply {
                            set(WmpHeaderKey.MID, "1111")
                        })
                        .param("productNo", prodNo.toString())
                        .param("reviewSeq", setupResult.tbReviews[1].reviewSeq.toString()))
                .andDo(MockMvcResultHandlers.print())
                .andExpect(MockMvcResultMatchers.status().isOk)
                .checkData("reviewCount", 5)
                .checkSize("reviews", 5)
                .checkData("reviews[0].isExposeReview", true)
                .checkData("reviews[0].productOption.productNo", 10001875)
                .checkData("reviews[0].productOption.productName", "[TEST]출고일미정 상품4")
                .checkData("reviews[0].productOption.optionName", "옵션명은 이것")
                .checkData("reviews[0].review.reviewSeq", setupResult.tbReviews[1].reviewSeq!!.toInt())
                .checkData("reviews[0].review.productName", "양말")
                .checkData("reviews[0].review.optionName", "양말 15")
                .checkData("reviews[0].review.userName", "테스터")
                .checkData("reviews[0].review.profileImageUri", "https://internal.example.com/profile/test.jpg")
                .checkData("reviews[0].review.satisfaction", 4)
                .checkData("reviews[0].review.reviewContent", "당신이 떠나시던 그 날은 그렇게 비가 왔어요")
                .checkData("reviews[0].review.helpfulCount", 1)
                .checkSize("reviews[0].review.reviewImages", 2)
                .checkData("reviews[0].review.isAdult", false)
                .checkData("reviews[0].review.isMine", false)
                .checkData("reviews[0].review.mId", "MTM0NTg5NQ==")
                .checkData("reviews[0].review.isWithdraw", false)
                .checkData("reviews[0].review.isHelpful", false)
                .checkData("reviews[0].review.isReported", false)
                .checkData("reviews[0].review.isBlind", false)
                .checkData("reviews[0].review.isBlind", false)
                .checkData("reviews[0].user.profileImageUri", "https://internal.example.com/profile/test.jpg")
                .checkData("reviews[0].user.userName", "테스터")
                .checkData("reviews[0].reviewReportType[0].key", "ABUSE")
                .checkData("reviews[0].reviewReportType[0].value", "욕설 또는 비방")
                .checkData("reviews[0].reviewReportType[1].key", "ADVERTISE")
                .checkData("reviews[0].reviewReportType[1].value", "부적절한 홍보, 광고")
                .checkData("reviews[0].reviewReportType[2].key", "SEXUAL")
                .checkData("reviews[0].reviewReportType[2].value", "음란성 및 청소년에게 부적합한 내용")
                .checkData("reviews[0].reviewReportType[3].key", "COPYRIGHT")
                .checkData("reviews[0].reviewReportType[3].value", "저작권 침해 및 기타 사유")
    }

    @Test
    fun `위메프픽 상품 구매후기 조회 - 한 줄 리뷰가 노출 불가한 경우 베스트 리뷰만 보여준다`() {
        val prodNo = 10001875.toBigInteger()
        val setupResult = feedReviewAndAttach(prodNo)

        setupResult.tbReviews.apply {
            forEach {
                it.regDate = Date()
                it.orderSatisfaction = 4
            }
        }.run {
            tbReviewRepository.saveAll(this)
        }

        setupResult.tbReviews[0].apply {
            this.delYn = YnFlag.Const.Y
        }.run {
            tbReviewRepository.save(this)
        }

        mvc.perform(
                RestDocumentationRequestBuilders.get("$prefix/$API_VERSION_3_0/product/review/info")
                        .headers(getHeaders.apply {
                            set(WmpHeaderKey.MID, "1111")
                        })
                        .param("productNo", prodNo.toString())
                        .param("reviewSeq", setupResult.tbReviews[0].reviewSeq.toString()))
                .andDo(MockMvcResultHandlers.print())
                .andExpect(MockMvcResultMatchers.status().isOk)
                .checkData("reviewCount", 5)
                .checkSize("reviews", 5)
                .checkData("reviews[0].isExposeReview", true)
                .checkData("reviews[0].productOption.productNo", 10001875)
                .checkData("reviews[0].productOption.productName", "[TEST]출고일미정 상품4")
                .checkData("reviews[0].productOption.optionName", "옵션명은 이것")
                .checkData("reviews[0].review.reviewSeq", setupResult.tbReviews[4].reviewSeq!!.toInt())
                .checkData("reviews[0].review.productName", "양말")
                .checkData("reviews[0].review.optionName", "양말 15")
                .checkData("reviews[0].review.userName", "테스터")
                .checkData("reviews[0].review.profileImageUri", "https://internal.example.com/profile/test.jpg")
                .checkData("reviews[0].review.satisfaction", 4)
                .checkData("reviews[0].review.reviewContent", "당신이 떠나시던 그 날은 그렇게 비가 왔어요")
                .checkData("reviews[0].review.helpfulCount", 1)
                .checkSize("reviews[0].review.reviewImages", 0)
                .checkData("reviews[0].review.isAdult", false)
                .checkData("reviews[0].review.isMine", false)
                .checkData("reviews[0].review.mId", "MTM0NTg5NQ==")
                .checkData("reviews[0].review.isWithdraw", false)
                .checkData("reviews[0].review.isHelpful", false)
                .checkData("reviews[0].review.isReported", false)
                .checkData("reviews[0].review.isBlind", false)
                .checkData("reviews[0].review.isBlind", false)
                .checkData("reviews[0].user.profileImageUri", "https://internal.example.com/profile/test.jpg")
                .checkData("reviews[0].user.userName", "테스터")
                .checkData("reviews[0].reviewReportType[0].key", "ABUSE")
                .checkData("reviews[0].reviewReportType[0].value", "욕설 또는 비방")
                .checkData("reviews[0].reviewReportType[1].key", "ADVERTISE")
                .checkData("reviews[0].reviewReportType[1].value", "부적절한 홍보, 광고")
                .checkData("reviews[0].reviewReportType[2].key", "SEXUAL")
                .checkData("reviews[0].reviewReportType[2].value", "음란성 및 청소년에게 부적합한 내용")
                .checkData("reviews[0].reviewReportType[3].key", "COPYRIGHT")
                .checkData("reviews[0].reviewReportType[3].value", "저작권 침해 및 기타 사유")
    }

    @Test
    fun `위메프픽 상품 구매후기 조회 - 한 줄 리뷰가 노출 불가하고 베스트 리뷰가 존재하지 않는 경우 빈 리스트를 보내준다`() {
        val prodNo = 10001875.toBigInteger()
        val setupResult = feedReviewAndAttach(prodNo)

        setupResult.tbReviews[0].apply {
            this.delYn = YnFlag.Const.Y
        }.run {
            tbReviewRepository.save(this)
        }

        mvc.perform(
                RestDocumentationRequestBuilders.get("$prefix/$API_VERSION_3_0/product/review/info")
                        .headers(getHeaders.apply {
                            set(WmpHeaderKey.MID, "1111")
                        })
                        .param("productNo", prodNo.toString())
                        .param("reviewSeq", setupResult.tbReviews[0].reviewSeq.toString()))
                .andDo(MockMvcResultHandlers.print())
                .andExpect(MockMvcResultMatchers.status().isOk)
                .checkData("reviewCount", 0)
                .checkSize("reviews", 0)
    }

    @Test
    fun `위메프픽 상품 구매후기 조회 - 리뷰의 상품번호와 파라미터로 전달된 상품번호가 다를 경우`() {
        val prodNo = 10001875.toBigInteger()
        val setupResult = feedReviewAndAttach(prodNo)

        setupResult.tbReviews.apply {
            forEach {
                it.regDate = Date()
            }
        }.run {
            tbReviewRepository.saveAll(this)
        }

        mvc.perform(
                RestDocumentationRequestBuilders.get("$prefix/$API_VERSION_3_0/product/review/info")
                        .headers(getHeaders.apply {
                            set(WmpHeaderKey.MID, "1111")
                        })
                        .param("productNo", "11")
                        .param("reviewSeq", setupResult.tbReviews[0].reviewSeq.toString()))
                .andExpect(MockMvcResultMatchers.status().isBadRequest)
                .andDo(MockMvcResultHandlers.print())
    }

    @Test
    fun `위메프픽 딜 구매후기 조회 - 정상 조회`() {
        val prodNo = 10001875.toBigInteger()

        val tbReviews = mutableListOf<TbReview>().apply {
            add(DefaultObjectCreator.getTbReview.also {
                it.totalSatisfaction = 2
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
        }.apply {
            forEach {
                it.regDate = Date()
            }
        }.run {
            tbReviewRepository.saveAll(this)
        }

        tbUserRepository.save(DefaultObjectCreator.getTbUser.apply {
            mId = 1345895
        })
        tbViewBasicMemberInfoRepository.save(DefaultObjectCreator.getTbViewBasicMemberInfo.apply {
            mId = 1345895
        })
        tbViewBasicProdInfoRepository.save(DefaultObjectCreator.getTbViewBasicProdInfo.apply {
            this.prodNo = prodNo
        })
        tbViewMngRestrictionInfoRepository.save(DefaultObjectCreator.getTbViewMngRestrictionInfo)
        dealProdRepository.save(DefaultObjectCreator.getDealProd)
        prodRepository.save(DefaultObjectCreator.getProd.apply {
            this.prodNo = prodNo
        })
        tbReviewProdInfoRepository.save(DefaultObjectCreator.getTbReviewProdInfo.apply {
            this.prodNo = prodNo
            this.totalReviewCount = 6
        })
        tbReviews.forEach {
            tbViewOrderShippingInfoRepository.save(DefaultObjectCreator.getTbViewOrderShippingInfo.apply {
                this.orderOptNo = it.orderOptNo!!
                this.prodNo = it.prodNo
                this.orderMId = it.reviewMId
            })
        }

        tbReviews.apply {
            this.forEach { review ->
                review.content = "당신이 떠나시던 그 날은 그렇게 비가 왔어요"
                review.orderSatisfaction = 4
                tbReviewRepository.save(review)
            }
        }

        mvc.perform(
                RestDocumentationRequestBuilders.get("$prefix/$API_VERSION_3_0/deal/review/info")
                        .headers(getHeaders.apply {
                            set(WmpHeaderKey.MID, "1111")
                        })
                        .param("dealNo", "1234567890")
                        .param("reviewSeq", tbReviews[0].reviewSeq.toString()))
                .andDo(MockMvcResultHandlers.print())
                .andExpect(MockMvcResultMatchers.status().isOk)
                .checkData("reviewCount", 6)
                .checkSize("reviews", 6)
                .checkData("reviews[0].isExposeReview", true)
                .checkData("reviews[0].productOption.productNo", 10001875)
                .checkData("reviews[0].productOption.productName", "[TEST]출고일미정 상품4")
                .checkData("reviews[0].productOption.optionName", "옵션명은 이것")
                .checkData("reviews[0].review.reviewSeq", tbReviews[0].reviewSeq!!.toInt())
                .checkData("reviews[0].review.productName", "양말")
                .checkData("reviews[0].review.optionName", "양말 15")
                .checkData("reviews[0].review.userName", "테스터")
                .checkData("reviews[0].review.profileImageUri", "https://internal.example.com/profile/test.jpg")
                .checkData("reviews[0].review.satisfaction", 4)
                .checkData("reviews[0].review.reviewContent", "당신이 떠나시던 그 날은 그렇게 비가 왔어요")
                .checkData("reviews[0].review.helpfulCount", 1)
                .checkSize("reviews[0].review.reviewImages", 0)
                .checkData("reviews[0].review.isAdult", false)
                .checkData("reviews[0].review.isMine", false)
                .checkData("reviews[0].review.mId", "MTM0NTg5NQ==")
                .checkData("reviews[0].review.isWithdraw", false)
                .checkData("reviews[0].review.isHelpful", false)
                .checkData("reviews[0].review.isReported", false)
                .checkData("reviews[0].review.isBlind", false)
                .checkData("reviews[0].review.isBlind", false)
                .checkData("reviews[0].user.profileImageUri", "https://internal.example.com/profile/test.jpg")
                .checkData("reviews[0].user.userName", "테스터")
                .checkData("reviews[0].reviewReportType[0].key", "ABUSE")
                .checkData("reviews[0].reviewReportType[0].value", "욕설 또는 비방")
                .checkData("reviews[0].reviewReportType[1].key", "ADVERTISE")
                .checkData("reviews[0].reviewReportType[1].value", "부적절한 홍보, 광고")
                .checkData("reviews[0].reviewReportType[2].key", "SEXUAL")
                .checkData("reviews[0].reviewReportType[2].value", "음란성 및 청소년에게 부적합한 내용")
                .checkData("reviews[0].reviewReportType[3].key", "COPYRIGHT")
                .checkData("reviews[0].reviewReportType[3].value", "저작권 침해 및 기타 사유")
                .andDo(
                        MockMvcRestDocumentation.document(
                                "wepick-deal-$API_VERSION_3_0",
                                HeaderDocumentation.requestHeaders(
                                        HeaderDocumentation.headerWithName(WmpHeaderKey.MID).description("MID")
                                ),
                                RequestDocumentation.requestParameters(
                                        RequestDocumentation.parameterWithName("dealNo").description("딜 번호"),
                                        RequestDocumentation.parameterWithName("reviewSeq").description("리뷰 시퀀스")
                                ),
                                PayloadDocumentation.responseFields(
                                        PayloadDocumentation.fieldWithPath("data.reviewCount")
                                                .description("리뷰 개수"),
                                        PayloadDocumentation.fieldWithPath("data.reviews[]")
                                                .description("리뷰 목록"),
                                        PayloadDocumentation.fieldWithPath("data.reviews[].productOption")
                                                .description("상품옵션정보"),
                                        PayloadDocumentation.fieldWithPath("data.reviews[].productOption.optionName")
                                                .description("옵션명"),
                                        PayloadDocumentation.fieldWithPath("data.reviews[].productOption.productName")
                                                .description("상품명"),
                                        PayloadDocumentation.fieldWithPath("data.reviews[].productOption.productNo")
                                                .description("상품번호"),
                                        PayloadDocumentation.fieldWithPath("data.reviews[].productOption.thumbnailUri")
                                                .description("섬네일 이미지 주소"),
                                        PayloadDocumentation.fieldWithPath("data.reviews[].review").description("리뷰정보"),
                                        PayloadDocumentation.fieldWithPath("data.reviews[].review.reviewSeq")
                                                .description("리뷰 시퀀스"),
                                        PayloadDocumentation.fieldWithPath("data.reviews[].review.productNo")
                                                .description("상품번호"),
                                        PayloadDocumentation.fieldWithPath("data.reviews[].review.productName")
                                                .description("상품명"),
                                        PayloadDocumentation.fieldWithPath("data.reviews[].review.optionName")
                                                .description("옵션명"),
                                        PayloadDocumentation.fieldWithPath("data.reviews[].review.userName")
                                                .description("유저명(마스킹ID | 실명)"),
                                        PayloadDocumentation.fieldWithPath("data.reviews[].review.profileImageUri")
                                                .description("유저 이미지 uri"),
                                        PayloadDocumentation.fieldWithPath("data.reviews[].review.satisfaction")
                                                .description("상품 만족도"),
                                        PayloadDocumentation.fieldWithPath("data.reviews[].review.reviewDate")
                                                .description("리뷰 작성일"),
                                        PayloadDocumentation.fieldWithPath("data.reviews[].review.reviewContent")
                                                .description("리뷰 내용"),
                                        PayloadDocumentation.fieldWithPath("data.reviews[].review.helpfulCount")
                                                .description("도움된 회수"),
                                        PayloadDocumentation.fieldWithPath("data.reviews[].review.reviewImages")
                                                .description("리뷰에 포함된 이미지 uri들"),
                                        PayloadDocumentation.fieldWithPath("data.reviews[].review.reviewImages[].attachSeq")
                                                .description("첨부파일 시퀀스").optional().type(JsonFieldType.STRING),
                                        PayloadDocumentation.fieldWithPath("data.reviews[].review.reviewImages[].sortNo")
                                                .description("정렬 순번").optional().type(JsonFieldType.STRING),
                                        PayloadDocumentation.fieldWithPath("data.reviews[].review.reviewImages[].uri")
                                                .description("이미지 URI").optional().type(JsonFieldType.STRING),
                                        PayloadDocumentation.fieldWithPath("data.reviews[].review.reviewImages[].width")
                                                .description("이미지 넓이").optional().type(JsonFieldType.STRING),
                                        PayloadDocumentation.fieldWithPath("data.reviews[].review.reviewImages[].height")
                                                .description("이미지 높이").optional().type(JsonFieldType.STRING),
                                        PayloadDocumentation.fieldWithPath("data.reviews[].review.reviewImages[].attachType")
                                                .description("첨부파일 종류[IMG, VOD]").optional().type(JsonFieldType.STRING),
                                        PayloadDocumentation.fieldWithPath("data.reviews[].review.mId")
                                                .description("암호화 된 리뷰어 m_id"),
                                        PayloadDocumentation.fieldWithPath("data.reviews[].review.isWithdraw")
                                                .description("탈퇴 여부"),
                                        PayloadDocumentation.fieldWithPath("data.reviews[].review.isAdult")
                                                .description("성인 상품 여부"),
                                        PayloadDocumentation.fieldWithPath("data.reviews[].review.isMine")
                                                .description("자신이 작성한 여부"),
                                        PayloadDocumentation.fieldWithPath("data.reviews[].review.isBlind")
                                                .description("블라인드 여부"),
                                        PayloadDocumentation.fieldWithPath("data.reviews[].review.isHelpful")
                                                .description("도움이 돼요 눌림 여부"),
                                        PayloadDocumentation.fieldWithPath("data.reviews[].review.isReported")
                                                .description("본인 신고 여부"),
                                        PayloadDocumentation.fieldWithPath("data.reviews[].review.isBanned")
                                                .description("차단 여부"),
                                        PayloadDocumentation.fieldWithPath("data.reviews[].review.isWishlist")
                                                .description("위시 상품 여부"),
                                        PayloadDocumentation.fieldWithPath("data.reviews[].review.badge")
                                                .description("유저가 가진 배지들"),
                                        PayloadDocumentation.fieldWithPath("data.reviews[].review.badge.userRanking")
                                                .description("유저 랭킹 배지 url").optional().type(JsonFieldType.STRING),
                                        PayloadDocumentation.fieldWithPath("data.reviews[].review.thumbnailUri")
                                                .description("섬네일 이미지 주소"),
                                        PayloadDocumentation.fieldWithPath("data.reviews[].review.linkShareReview.type")
                                                .description("리뷰 공유 타입"),
                                        PayloadDocumentation.fieldWithPath("data.reviews[].review.linkShareReview.value")
                                                .description("리뷰 공유 URL"),
                                        PayloadDocumentation.fieldWithPath("data.reviews[].review.isUserReported")
                                                .description("유저 신고 여부"),
                                        PayloadDocumentation.fieldWithPath("data.reviews[].isExposeReview")
                                                .description("구매후기 노출 여부"),
                                        PayloadDocumentation.fieldWithPath("data.reviews[].helpfulMessage")
                                                .description("도움됨 메세지"),
                                        PayloadDocumentation.fieldWithPath("data.reviews[].badgeViewInfo")
                                                .description("배지 마우스 오버 중 보일 메세지들"),
                                        PayloadDocumentation.fieldWithPath("data.reviews[].badgeViewInfo.userRankingBadge")
                                                .description("유저 랭킹 배지"),
                                        PayloadDocumentation.fieldWithPath("data.reviews[].user.profileImageUri")
                                                .description("유저 이미지 uri"),
                                        PayloadDocumentation.fieldWithPath("data.reviews[].user.userName")
                                                .description("유저명(마스킹ID or 닉네임)"),
                                        PayloadDocumentation.fieldWithPath("data.reviews[].reviewReportType[]")
                                                .description("신고사유"),
                                        PayloadDocumentation.fieldWithPath("data.reviews[].reviewReportType[].key")
                                                .description("신고사유 key"),
                                        PayloadDocumentation.fieldWithPath("data.reviews[].reviewReportType[].value")
                                                .description("신고사유 value")
                                )
                        )
                )
    }

    @Test
    fun `위메프픽 딜 구매후기 조회 - 한 줄 리뷰가 베스트 리뷰 중 하나일 경우 베스트 리뷰에서 해당 리뷰는 제외한다`() {
        val prodNo = 10001875.toBigInteger()

        val tbReviews = mutableListOf<TbReview>().apply {
            add(DefaultObjectCreator.getTbReview.also {
                it.totalSatisfaction = 2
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
        }.apply {
            forEach {
                it.regDate = Date()
            }
        }.run {
            tbReviewRepository.saveAll(this)
        }

        tbUserRepository.save(DefaultObjectCreator.getTbUser.apply {
            mId = 1345895
        })
        tbViewBasicMemberInfoRepository.save(DefaultObjectCreator.getTbViewBasicMemberInfo.apply {
            mId = 1345895
        })
        tbViewBasicProdInfoRepository.save(DefaultObjectCreator.getTbViewBasicProdInfo.apply {
            this.prodNo = prodNo
        })
        tbViewMngRestrictionInfoRepository.save(DefaultObjectCreator.getTbViewMngRestrictionInfo)
        dealProdRepository.save(DefaultObjectCreator.getDealProd)
        prodRepository.save(DefaultObjectCreator.getProd.apply {
            this.prodNo = prodNo
        })
        tbReviewProdInfoRepository.save(DefaultObjectCreator.getTbReviewProdInfo.apply {
            this.prodNo = prodNo
            this.totalReviewCount = 6
        })
        tbReviews.forEach {
            tbViewOrderShippingInfoRepository.save(DefaultObjectCreator.getTbViewOrderShippingInfo.apply {
                this.orderOptNo = it.orderOptNo!!
                this.prodNo = it.prodNo
                this.orderMId = it.reviewMId
            })
        }

        tbReviews.apply {
            this.forEach { review ->
                review.content = "당신이 떠나시던 그 날은 그렇게 비가 왔어요"
                review.orderSatisfaction = 4
                tbReviewRepository.save(review)
            }
        }

        mvc.perform(
                RestDocumentationRequestBuilders.get("$prefix/$API_VERSION_3_0/deal/review/info")
                        .headers(getHeaders.apply {
                            set(WmpHeaderKey.MID, "1111")
                        })
                        .param("dealNo", "1234567890")
                        .param("reviewSeq", tbReviews[1].reviewSeq.toString()))
                .andDo(MockMvcResultHandlers.print())
                .andExpect(MockMvcResultMatchers.status().isOk)
                .checkData("reviewCount", 5)
                .checkSize("reviews", 5)
                .checkData("reviews[0].isExposeReview", true)
                .checkData("reviews[0].productOption.productNo", 10001875)
                .checkData("reviews[0].productOption.productName", "[TEST]출고일미정 상품4")
                .checkData("reviews[0].productOption.optionName", "옵션명은 이것")
                .checkData("reviews[0].review.reviewSeq", tbReviews[1].reviewSeq!!.toInt())
                .checkData("reviews[0].review.productName", "양말")
                .checkData("reviews[0].review.optionName", "양말 15")
                .checkData("reviews[0].review.userName", "테스터")
                .checkData("reviews[0].review.profileImageUri", "https://internal.example.com/profile/test.jpg")
                .checkData("reviews[0].review.satisfaction", 4)
                .checkData("reviews[0].review.reviewContent", "당신이 떠나시던 그 날은 그렇게 비가 왔어요")
                .checkData("reviews[0].review.helpfulCount", 1)
                .checkSize("reviews[0].review.reviewImages", 0)
                .checkData("reviews[0].review.isAdult", false)
                .checkData("reviews[0].review.isMine", false)
                .checkData("reviews[0].review.mId", "MTM0NTg5NQ==")
                .checkData("reviews[0].review.isWithdraw", false)
                .checkData("reviews[0].review.isHelpful", false)
                .checkData("reviews[0].review.isReported", false)
                .checkData("reviews[0].review.isBlind", false)
                .checkData("reviews[0].review.isBlind", false)
                .checkData("reviews[0].user.profileImageUri", "https://internal.example.com/profile/test.jpg")
                .checkData("reviews[0].user.userName", "테스터")
                .checkData("reviews[0].reviewReportType[0].key", "ABUSE")
                .checkData("reviews[0].reviewReportType[0].value", "욕설 또는 비방")
                .checkData("reviews[0].reviewReportType[1].key", "ADVERTISE")
                .checkData("reviews[0].reviewReportType[1].value", "부적절한 홍보, 광고")
                .checkData("reviews[0].reviewReportType[2].key", "SEXUAL")
                .checkData("reviews[0].reviewReportType[2].value", "음란성 및 청소년에게 부적합한 내용")
                .checkData("reviews[0].reviewReportType[3].key", "COPYRIGHT")
                .checkData("reviews[0].reviewReportType[3].value", "저작권 침해 및 기타 사유")
    }

    @Test
    fun `위메프픽 딜 구매후기 조회 - 한 줄 리뷰가 노출 불가한 경우 베스트 리뷰만 보여준다`() {
        val prodNo = 10001875.toBigInteger()

        val tbReviews = mutableListOf<TbReview>().apply {
            add(DefaultObjectCreator.getTbReview.also {
                it.totalSatisfaction = 2
                it.delYn = YnFlag.Const.Y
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
        }.apply {
            forEach {
                it.regDate = Date()
            }
        }.run {
            tbReviewRepository.saveAll(this)
        }

        tbUserRepository.save(DefaultObjectCreator.getTbUser.apply {
            mId = 1345895
        })
        tbViewBasicMemberInfoRepository.save(DefaultObjectCreator.getTbViewBasicMemberInfo.apply {
            mId = 1345895
        })
        tbViewBasicProdInfoRepository.save(DefaultObjectCreator.getTbViewBasicProdInfo.apply {
            this.prodNo = prodNo
        })
        tbViewMngRestrictionInfoRepository.save(DefaultObjectCreator.getTbViewMngRestrictionInfo)
        dealProdRepository.save(DefaultObjectCreator.getDealProd)
        prodRepository.save(DefaultObjectCreator.getProd.apply {
            this.prodNo = prodNo
        })
        tbReviewProdInfoRepository.save(DefaultObjectCreator.getTbReviewProdInfo.apply {
            this.prodNo = prodNo
            this.totalReviewCount = 6
        })
        tbReviews.forEach {
            tbViewOrderShippingInfoRepository.save(DefaultObjectCreator.getTbViewOrderShippingInfo.apply {
                this.orderOptNo = it.orderOptNo!!
                this.prodNo = it.prodNo
                this.orderMId = it.reviewMId
            })
        }

        tbReviews.apply {
            this.forEach { review ->
                review.content = "당신이 떠나시던 그 날은 그렇게 비가 왔어요"
                review.orderSatisfaction = 4
                tbReviewRepository.save(review)
            }
        }

        mvc.perform(
                RestDocumentationRequestBuilders.get("$prefix/$API_VERSION_3_0/deal/review/info")
                        .headers(getHeaders.apply {
                            set(WmpHeaderKey.MID, "1111")
                        })
                        .param("dealNo", "1234567890")
                        .param("reviewSeq", tbReviews[0].reviewSeq.toString()))
                .andDo(MockMvcResultHandlers.print())
                .andExpect(MockMvcResultMatchers.status().isOk)
                .checkData("reviewCount", 5)
                .checkSize("reviews", 5)
                .checkData("reviews[0].isExposeReview", true)
                .checkData("reviews[0].productOption.productNo", 10001875)
                .checkData("reviews[0].productOption.productName", "[TEST]출고일미정 상품4")
                .checkData("reviews[0].productOption.optionName", "옵션명은 이것")
                .checkData("reviews[0].review.reviewSeq", tbReviews[1].reviewSeq!!.toInt())
                .checkData("reviews[0].review.productName", "양말")
                .checkData("reviews[0].review.optionName", "양말 15")
                .checkData("reviews[0].review.userName", "테스터")
                .checkData("reviews[0].review.profileImageUri", "https://internal.example.com/profile/test.jpg")
                .checkData("reviews[0].review.satisfaction", 4)
                .checkData("reviews[0].review.reviewContent", "당신이 떠나시던 그 날은 그렇게 비가 왔어요")
                .checkData("reviews[0].review.helpfulCount", 1)
                .checkSize("reviews[0].review.reviewImages", 0)
                .checkData("reviews[0].review.isAdult", false)
                .checkData("reviews[0].review.isMine", false)
                .checkData("reviews[0].review.mId", "MTM0NTg5NQ==")
                .checkData("reviews[0].review.isWithdraw", false)
                .checkData("reviews[0].review.isHelpful", false)
                .checkData("reviews[0].review.isReported", false)
                .checkData("reviews[0].review.isBlind", false)
                .checkData("reviews[0].review.isBlind", false)
                .checkData("reviews[0].user.profileImageUri", "https://internal.example.com/profile/test.jpg")
                .checkData("reviews[0].user.userName", "테스터")
                .checkData("reviews[0].reviewReportType[0].key", "ABUSE")
                .checkData("reviews[0].reviewReportType[0].value", "욕설 또는 비방")
                .checkData("reviews[0].reviewReportType[1].key", "ADVERTISE")
                .checkData("reviews[0].reviewReportType[1].value", "부적절한 홍보, 광고")
                .checkData("reviews[0].reviewReportType[2].key", "SEXUAL")
                .checkData("reviews[0].reviewReportType[2].value", "음란성 및 청소년에게 부적합한 내용")
                .checkData("reviews[0].reviewReportType[3].key", "COPYRIGHT")
                .checkData("reviews[0].reviewReportType[3].value", "저작권 침해 및 기타 사유")
    }

    @Test
    fun `위메프픽 딜 구매후기 조회 - 한 줄 리뷰가 노출 불가하고 베스트 리뷰가 존재하지 않는 경우 빈 리스트를 보내준다`() {
        val prodNo = 10001875.toBigInteger()

        val tbReviews = mutableListOf<TbReview>().apply {
            add(DefaultObjectCreator.getTbReview.also {
                it.totalSatisfaction = 2
                it.delYn = YnFlag.Const.Y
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
        tbViewBasicProdInfoRepository.save(DefaultObjectCreator.getTbViewBasicProdInfo.apply {
            this.prodNo = prodNo
        })
        tbViewMngRestrictionInfoRepository.save(DefaultObjectCreator.getTbViewMngRestrictionInfo)
        dealProdRepository.save(DefaultObjectCreator.getDealProd)
        prodRepository.save(DefaultObjectCreator.getProd.apply {
            this.prodNo = prodNo
        })
        tbReviewProdInfoRepository.save(DefaultObjectCreator.getTbReviewProdInfo.apply {
            this.prodNo = prodNo
            this.totalReviewCount = 6
        })
        tbReviews.forEach {
            tbViewOrderShippingInfoRepository.save(DefaultObjectCreator.getTbViewOrderShippingInfo.apply {
                this.orderOptNo = it.orderOptNo!!
                this.prodNo = it.prodNo
                this.orderMId = it.reviewMId
            })
        }

        mvc.perform(
                RestDocumentationRequestBuilders.get("$prefix/$API_VERSION_3_0/deal/review/info")
                        .headers(getHeaders.apply {
                            set(WmpHeaderKey.MID, "1111")
                        })
                        .param("dealNo", "1234567890")
                        .param("reviewSeq", tbReviews[0].reviewSeq.toString()))
                .andDo(MockMvcResultHandlers.print())
                .andExpect(MockMvcResultMatchers.status().isOk)
                .checkData("reviewCount", 0)
                .checkSize("reviews", 0)
    }

    @Test
    fun `위메프픽 딜 구매후기 조회 - 리뷰의 상품번호가 파라미터로 전달된 딜번호와 매칭되지 않을 경우`() {
        val prodNo = 10001875.toBigInteger()

        val tbReviews = mutableListOf<TbReview>().apply {
            add(DefaultObjectCreator.getTbReview.also {
                it.totalSatisfaction = 2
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
        }.apply {
            forEach {
                it.regDate = Date()
            }
        }.run {
            tbReviewRepository.saveAll(this)
        }

        tbUserRepository.save(DefaultObjectCreator.getTbUser.apply {
            mId = 1345895
        })
        tbViewBasicMemberInfoRepository.save(DefaultObjectCreator.getTbViewBasicMemberInfo.apply {
            mId = 1345895
        })
        tbViewBasicProdInfoRepository.save(DefaultObjectCreator.getTbViewBasicProdInfo.apply {
            this.prodNo = prodNo
        })
        tbViewMngRestrictionInfoRepository.save(DefaultObjectCreator.getTbViewMngRestrictionInfo)
        dealProdRepository.save(DefaultObjectCreator.getDealProd.apply {
            this.prodNo = 1.toBigInteger()
        })
        prodRepository.save(DefaultObjectCreator.getProd.apply {
            this.prodNo = prodNo
        })
        tbReviewProdInfoRepository.save(DefaultObjectCreator.getTbReviewProdInfo.apply {
            this.prodNo = prodNo
            this.totalReviewCount = 6
        })
        tbReviews.forEach {
            tbViewOrderShippingInfoRepository.save(DefaultObjectCreator.getTbViewOrderShippingInfo.apply {
                this.orderOptNo = it.orderOptNo!!
                this.prodNo = it.prodNo
                this.orderMId = it.reviewMId
            })
        }

        mvc.perform(
                RestDocumentationRequestBuilders.get("$prefix/$API_VERSION_3_0/deal/review/info")
                        .headers(getHeaders.apply {
                            set(WmpHeaderKey.MID, "1111")
                        })
                        .param("dealNo", "1234567890")
                        .param("reviewSeq", tbReviews[1].reviewSeq.toString()))
                .andExpect(MockMvcResultMatchers.status().isBadRequest)
                .andDo(MockMvcResultHandlers.print())
    }

    @Test
    fun `위메프픽 상품 구매후기 조회 - 한 줄 리뷰를 신고하고 베스트 리뷰가 존재하지 않는 경우 빈 리스트를 보내준다`() {
        val prodNo = 10001875.toBigInteger()
        val setupResult = feedReviewAndAttach(prodNo)

        mvc.perform(
                RestDocumentationRequestBuilders.get("$prefix/$API_VERSION_3_0/product/review/info")
                        .headers(getHeaders.apply {
                            set(WmpHeaderKey.MID, "1111")
                        })
                        .param("productNo", prodNo.toString())
                        .param("reviewSeq", setupResult.tbReviews[0].reviewSeq.toString()))
                .andDo(MockMvcResultHandlers.print())
                .andExpect(MockMvcResultMatchers.status().isOk)
                .checkData("reviewCount", 1)
                .checkSize("reviews", 1)

        tbReviewReportRepository.save(DefaultObjectCreator.getTbReviewReport.apply {
            this.reviewSeq = setupResult.tbReviews[0].reviewSeq!!
            this.reportMId = 1111L
        })

        mvc.perform(
                RestDocumentationRequestBuilders.get("$prefix/$API_VERSION_3_0/product/review/info")
                        .headers(getHeaders.apply {
                            set(WmpHeaderKey.MID, "1111")
                        })
                        .param("productNo", prodNo.toString())
                        .param("reviewSeq", setupResult.tbReviews[0].reviewSeq.toString()))
                .andDo(MockMvcResultHandlers.print())
                .andExpect(MockMvcResultMatchers.status().isOk)
                .checkData("reviewCount", 0)
                .checkSize("reviews", 0)
    }
}