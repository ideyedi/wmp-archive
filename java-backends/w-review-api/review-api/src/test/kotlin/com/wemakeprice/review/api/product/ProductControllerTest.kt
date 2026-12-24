package com.wemakeprice.review.api.product

import com.fasterxml.jackson.databind.ObjectMapper
import com.nhaarman.mockitokotlin2.whenever
import com.wemakeprice.green.web.client.header.WmpHeaderKey
import com.wemakeprice.review.DefaultObjectCreator
import com.wemakeprice.review.DefaultObjectCreator.getReviewRequest
import com.wemakeprice.review.DefaultObjectCreator.getReviewRequestSurveyAnswer
import com.wemakeprice.review.DefaultObjectCreator.getTbReview
import com.wemakeprice.review.DefaultObjectCreator.getTbReviewAttachFile
import com.wemakeprice.review.DefaultObjectCreator.getTbReviewProdInfo
import com.wemakeprice.review.DefaultObjectCreator.getTbSurveyQuestion
import com.wemakeprice.review.DefaultObjectCreator.getTbSurveyQuestionAttrObjective
import com.wemakeprice.review.DefaultObjectCreator.getTbSurveyQuestionAttrSubjective
import com.wemakeprice.review.DefaultObjectCreator.getTbSurveyQuestionCategoryMapping
import com.wemakeprice.review.DefaultObjectCreator.getTbUser
import com.wemakeprice.review.DefaultObjectCreator.getTbViewBasicMemberInfo
import com.wemakeprice.review.DefaultObjectCreator.getTbViewBasicProdInfo
import com.wemakeprice.review.DefaultObjectCreator.getTbViewCategoryDivide
import com.wemakeprice.review.DefaultObjectCreator.getTbViewOrderShippingInfo
import com.wemakeprice.review.`object`.ReviewInfoTestUtil
import com.wemakeprice.review.`object`.ReviewListTestUtil
import com.wemakeprice.review.abstracts.*
import com.wemakeprice.review.api.product.dto.ReviewSearchFilter
import com.wemakeprice.review.api.survey.answer.dto.SurveyAnswerData
import com.wemakeprice.review.api.survey.answer.dto.SurveyAnswerDataForSave
import com.wemakeprice.review.api.survey.dto.SurveyTypes
import com.wemakeprice.review.common.constants.API_VERSION_2_0
import com.wemakeprice.review.common.constants.API_VERSION_2_1
import com.wemakeprice.review.common.constants.API_VERSION_3_0
import com.wemakeprice.review.common.constants.ReviewExposeFlag
import com.wemakeprice.review.common.enums.Review20SortType
import com.wemakeprice.review.common.enums.Review20ViewScoreType
import com.wemakeprice.review.common.enums.WmpUserAgentType
import com.wemakeprice.review.config.RedisCacheConfig
import com.wemakeprice.review.config.SurveyConfig
import com.wemakeprice.review.constants.UserStatus
import com.wemakeprice.review.core.ResponseCode
import com.wemakeprice.review.dao.wmp_review.entity.TbReview
import com.wemakeprice.review.dao.wmp_review.entity.TbReviewAttachFile
import com.wemakeprice.review.dao.wmp_review.repository.*
import com.wemakeprice.review.enums.SurveyInputType
import com.wemakeprice.review.enums.SurveyType
import com.wemakeprice.review.enums.YnFlag
import com.wemakeprice.review.isNew
import com.wemakeprice.review.version
import org.junit.Before
import org.junit.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.mock.mockito.MockBean
import org.springframework.data.redis.cache.RedisCacheManager
import org.springframework.http.HttpHeaders
import org.springframework.http.MediaType
import org.springframework.restdocs.headers.HeaderDocumentation.headerWithName
import org.springframework.restdocs.headers.HeaderDocumentation.requestHeaders
import org.springframework.restdocs.mockmvc.MockMvcRestDocumentation.document
import org.springframework.restdocs.mockmvc.RestDocumentationRequestBuilders
import org.springframework.restdocs.payload.JsonFieldType
import org.springframework.restdocs.payload.PayloadDocumentation.*
import org.springframework.restdocs.payload.RequestFieldsSnippet
import org.springframework.restdocs.payload.ResponseFieldsSnippet
import org.springframework.restdocs.request.RequestDocumentation.*
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders
import org.springframework.test.web.servlet.result.MockMvcResultHandlers
import org.springframework.test.web.servlet.result.MockMvcResultMatchers
import java.math.BigInteger
import kotlin.test.assertEquals
import kotlin.test.fail

class ProductControllerTest : ReviewControllerTestAbstract() {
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
    private lateinit var tbReviewSurveyAnswerRepository: TbReviewSurveyAnswerRepository

    @Autowired
    private lateinit var tbSurveyQuestionRepository: TbSurveyQuestionRepository

    @Autowired
    private lateinit var tbSurveyQuestionCategoryMappingRepository: TbSurveyQuestionCategoryMappingRepository

    @Autowired
    private lateinit var tbViewCategoryDivideRepository: TbViewCategoryDivideRepository

    @Autowired
    private lateinit var tbViewCategorySmallRepository: TbViewCategorySmallRepository

    @Autowired
    private lateinit var tbViewCategoryMiddleRepository: TbViewCategoryMiddleRepository

    @Autowired
    private lateinit var tbViewCategoryLargeRepository: TbViewCategoryLargeRepository

    @Autowired
    private lateinit var tbSurveyQuestionAttrObjectiveRepository: TbSurveyQuestionAttrObjectiveRepository

    @Autowired
    private lateinit var tbSurveyQuestionAttrSubjectiveRepository: TbSurveyQuestionAttrSubjectiveRepository

    @Autowired
    private lateinit var tbReviewSurveyRatingSummaryByProdRepository: TbReviewSurveyRatingSummaryByProdRepository

    @Autowired
    private lateinit var tbReviewSurveyObjectiveSummaryByProdRepository: TbReviewSurveyObjectiveSummaryByProdRepository

    @Autowired
    private lateinit var redisCacheManager: RedisCacheManager

    @Autowired
    private lateinit var objectMapper: ObjectMapper

    @Autowired
    private lateinit var reviewListTestUtil: ReviewListTestUtil

    @Autowired
    private lateinit var reviewInfoTestUtil: ReviewInfoTestUtil

    @MockBean
    @Autowired
    private lateinit var surveyConfig: SurveyConfig

    @Before
    fun before() {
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
        tbReviewSurveyAnswerRepository.deleteAllInBatch()
        tbSurveyQuestionRepository.deleteAllInBatch()
        tbSurveyQuestionCategoryMappingRepository.deleteAllInBatch()
        tbViewCategoryDivideRepository.deleteAllInBatch()
        tbViewCategorySmallRepository.deleteAllInBatch()
        tbViewCategoryMiddleRepository.deleteAllInBatch()
        tbViewCategoryLargeRepository.deleteAllInBatch()
        tbSurveyQuestionAttrObjectiveRepository.deleteAllInBatch()
        tbSurveyQuestionAttrSubjectiveRepository.deleteAllInBatch()
        tbReviewSurveyRatingSummaryByProdRepository.deleteAllInBatch()
        tbReviewSurveyObjectiveSummaryByProdRepository.deleteAllInBatch()

        redisCacheManager.getCache(RedisCacheConfig.PRODUCT_BEST_REVIEWS_CACHE_KEY)?.clear()
        redisCacheManager.getCache(RedisCacheConfig.PRODUCT_REVIEWS_CACHE_KEY)?.clear()
        redisCacheManager.getCache(RedisCacheConfig.PRODUCT_BASIC_PROD_INFOS_CACHE_KEY)?.clear()
        redisCacheManager.getCache(RedisCacheConfig.PRODUCT_SATISFACTIONS_CACHE_KEY)?.clear()
        redisCacheManager.getCache(RedisCacheConfig.PRODUCT_SATISFACTION_RATES_CACHE_KEY)?.clear()
        redisCacheManager.getCache(RedisCacheConfig.PRODUCT_REVIEW_COUNTS_CACHE_KEY)?.clear()
        redisCacheManager.getCache(RedisCacheConfig.PRODUCT_PHOTO_REVIEW_COUNTS_CACHE_KEY)?.clear()
        redisCacheManager.getCache(RedisCacheConfig.SURVEY_ANSWERS_CACHE_KEY)?.clear()

        whenever(
                surveyConfig.summaryImpressionMinimumAnswer
        ).then {
            1L // 최소 응답 갯수 변경
        }
    }

    private val getHeaders
        get() = HttpHeaders().apply {
            set(WmpHeaderKey.MID, "73742548")
        }

    private val prefix = "/product"

    @Test
    fun `구매후기 리스트 조회 - 없는 상품 조회`() {
        mvc.perform(MockMvcRequestBuilders.get("$prefix/{prodNo}/review", 11)
                            .param("page", "1"))
                .andDo(MockMvcResultHandlers.print())
                .checkData("reviewCount", 0)
                .checkData("photoReviewCount", 0)
                .checkSize("reviews", 0)
                .checkData("pagination.blockStart", 1)
                .checkData("pagination.blockEnd", 1)
                .checkData("pagination.page", 1)
                .checkData("pagination.limit", 10)
                .checkData("pagination.totalCount", 0)
                .checkData("pagination.totalPage", 0)
    }

    @Test
    fun `v2_0 - 구매후기 리스트 조회 - 리뷰 리스트는 해당 상품 번호로 정렬 방식에 따라 바뀌어야 한다`() {
        val prodNo = 10001875.toBigInteger()
        val setupResult = reviewListTestUtil.reviewListDataSetup(prodNo)

        mvc.perform(MockMvcRequestBuilders.get("$prefix/{productNo}/review", prodNo)
                            .headers(getHeaders)
                            .header(WmpHeaderKey.USER_AGENT_TYPE, WmpUserAgentType.APP.name)
                            .param("page", "1")
                            .param("limit", "2"))
                .andExpect(MockMvcResultMatchers.status().isOk)
                .andDo(MockMvcResultHandlers.print())
                .checkData("reviewCount", 6)
                .checkSize("reviews", 2)
                .checkData("reviews[0].reviewSeq", setupResult.tbReviews[1].reviewSeq!!.toInt())
                .checkData("reviews[1].reviewSeq", setupResult.tbReviews[5].reviewSeq!!.toInt())
                .doesNotExist("reviews[1].influencerPreview")
                .checkData("pagination.blockStart", 1)
                .checkData("pagination.blockEnd", 3)
                .checkData("pagination.page", 1)
                .checkData("pagination.limit", 2)
                .checkData("pagination.totalCount", 6)
                .checkData("pagination.totalPage", 3)

        mvc.perform(MockMvcRequestBuilders.get("$prefix/{productNo}/review", prodNo)
                            .headers(getHeaders)
                            .param("page", "1")
                            .param("limit", "2")
                            .param("sortType", Review20SortType.RECENTLY.name))
                .andExpect(MockMvcResultMatchers.status().isOk)
                .andDo(MockMvcResultHandlers.print())
                .checkData("reviewCount", 6)
                .checkSize("reviews", 2)
                .checkData("reviews[0].reviewSeq", setupResult.tbReviews[5].reviewSeq!!.toInt())
                .checkData("reviews[1].reviewSeq", setupResult.tbReviews[4].reviewSeq!!.toInt())
                .checkData("pagination.blockStart", 1)
                .checkData("pagination.blockEnd", 3)
                .checkData("pagination.page", 1)
                .checkData("pagination.limit", 2)
                .checkData("pagination.totalCount", 6)
                .checkData("pagination.totalPage", 3)

        mvc.perform(MockMvcRequestBuilders.get("$prefix/{productNo}/review", prodNo)
                            .headers(getHeaders)
                            .param("page", "1")
                            .param("limit", "2")
                            .param("sortType", Review20SortType.RECENTLY.name)
                            .param("viewScoreType", Review20ViewScoreType.SCORE4.name))
                .andExpect(MockMvcResultMatchers.status().isOk)
                .andDo(MockMvcResultHandlers.print())
                .checkData("reviewCount", 2)
                .checkSize("reviews", 2)
                .checkData("reviews[0].reviewSeq", setupResult.tbReviews[4].reviewSeq!!.toInt())
                .checkData("reviews[1].reviewSeq", setupResult.tbReviews[2].reviewSeq!!.toInt())
                .checkData("pagination.blockStart", 1)
                .checkData("pagination.blockEnd", 1)
                .checkData("pagination.page", 1)
                .checkData("pagination.limit", 2)
                .checkData("pagination.totalCount", 2)
                .checkData("pagination.totalPage", 1)

        mvc.perform(
                RestDocumentationRequestBuilders.get("$prefix/{productNo}/review", prodNo)
                        .headers(getHeaders)
                        .param("page", "1")
                        .param("limit", "2")
                        .param("sortType", Review20SortType.BEST.name)
                        .param("viewScoreType", Review20ViewScoreType.SCORE5.name)
        )
                .andExpect(MockMvcResultMatchers.status().isOk)
                .andDo(MockMvcResultHandlers.print())
                .checkData("reviewCount", 3)
                .checkSize("reviews", 2)
                .checkData("reviews[0].reviewSeq", setupResult.tbReviews[1].reviewSeq!!.toInt())
                .checkData("reviews[1].reviewSeq", setupResult.tbReviews[5].reviewSeq!!.toInt())
                .checkData("pagination.blockStart", 1)
                .checkData("pagination.blockEnd", 2)
                .checkData("pagination.page", 1)
                .checkData("pagination.limit", 2)
                .checkData("pagination.totalCount", 3)
                .checkData("pagination.totalPage", 2)
                .andDo(
                        document(
                                "product-review-list-$API_VERSION_2_0",
                                requestHeaders(
                                        headerWithName(WmpHeaderKey.MID).description("MID")
                                ),
                                requestParameters(
                                        parameterWithName("page").description("페이지 번호"),
                                        parameterWithName("limit").description("리턴 개수"),
                                        parameterWithName("sortType").description("정렬 유형. 베스트: BEST, 최신: RECENTLY"),
                                        parameterWithName("viewScoreType").description("평점 조건 필터. 전체: TOTAL, 1점: SCORE1, 2점: SCORE2, 3점: SCORE3, 4점: SCORE4, 5점: SCORE5")
                                ),
                                pathParameters(
                                        parameterWithName("productNo").description("상품번호")
                                ),
                                reviewListTestUtil.reviewListResponseDocument(API_VERSION_2_0)
                        )
                )
    }

    @Test
    fun `v2_1 - 구매후기 리스트 조회 - 리뷰 리스트는 해당 상품 번호로 정렬 방식에 따라 바뀌어야 한다`() {
        val prodNo = 10001875.toBigInteger()
        val setupResult = reviewListTestUtil.reviewListDataSetup(prodNo)

        run {
            val reviewSearchFilterJson = ObjectMapper().writeValueAsString(
                    ReviewSearchFilter(
                            page = 1,
                            limit = 2
                    )
            )

            mvc.perform(
                    MockMvcRequestBuilders.post("$prefix/$API_VERSION_2_1/{productNo}/review/search", prodNo)
                            .headers(getHeaders)
                            .header(WmpHeaderKey.USER_AGENT_TYPE, WmpUserAgentType.APP.name)
                            .content(reviewSearchFilterJson)
                            .contentType(MediaType.APPLICATION_JSON_UTF8)
            )
                    .andDo(MockMvcResultHandlers.print())
                    .andExpect(MockMvcResultMatchers.status().isOk)
                    .checkData("reviewCount", 6)
                    .checkSize("reviews", 2)
                    .checkData("reviews[0].reviewSeq", setupResult.tbReviews[1].reviewSeq!!.toInt())
                    .checkSize("reviews[0].surveyAnswers", 4)
                    .checkData("reviews[1].reviewSeq", setupResult.tbReviews[5].reviewSeq!!.toInt())
                    .doesNotExist("reviews[1].influencerPreview")
                    .checkSize("reviews[1].surveyAnswers", 0)
                    .checkData("pagination.blockStart", 1)
                    .checkData("pagination.blockEnd", 3)
                    .checkData("pagination.page", 1)
                    .checkData("pagination.limit", 2)
                    .checkData("pagination.totalCount", 6)
                    .checkData("pagination.totalPage", 3)
        }

        run {
            val reviewSearchFilterJson = ObjectMapper().writeValueAsString(
                    ReviewSearchFilter(
                            page = 1,
                            limit = 2,
                            sortType = Review20SortType.RECENTLY
                    )
            )

            mvc.perform(
                    MockMvcRequestBuilders.post("$prefix/$API_VERSION_2_1/{productNo}/review/search", prodNo)
                            .headers(getHeaders)
                            .content(reviewSearchFilterJson)
                            .contentType(MediaType.APPLICATION_JSON_UTF8)
            )
                    .andDo(MockMvcResultHandlers.print())
                    .andExpect(MockMvcResultMatchers.status().isOk)
                    .checkData("reviewCount", 6)
                    .checkSize("reviews", 2)
                    .checkData("reviews[0].reviewSeq", setupResult.tbReviews[5].reviewSeq!!.toInt())
                    .checkSize("reviews[0].surveyAnswers", 0)
                    .checkData("reviews[1].reviewSeq", setupResult.tbReviews[4].reviewSeq!!.toInt())
                    .checkSize("reviews[1].surveyAnswers", 0)
                    .checkData("pagination.blockStart", 1)
                    .checkData("pagination.blockEnd", 3)
                    .checkData("pagination.page", 1)
                    .checkData("pagination.limit", 2)
                    .checkData("pagination.totalCount", 6)
                    .checkData("pagination.totalPage", 3)

        }

        run {
            val reviewSearchFilterJson = ObjectMapper().writeValueAsString(
                    ReviewSearchFilter(
                            page = 1,
                            limit = 2,
                            sortType = Review20SortType.RECENTLY,
                            viewScoreType = Review20ViewScoreType.SCORE4
                    )
            )

            mvc.perform(
                    MockMvcRequestBuilders.post("$prefix/$API_VERSION_2_1/{productNo}/review/search", prodNo)
                            .headers(getHeaders)
                            .content(reviewSearchFilterJson)
                            .contentType(MediaType.APPLICATION_JSON_UTF8)
            )
                    .andDo(MockMvcResultHandlers.print())
                    .andExpect(MockMvcResultMatchers.status().isOk)
                    .checkData("reviewCount", 2)
                    .checkSize("reviews", 2)
                    .checkData("reviews[0].reviewSeq", setupResult.tbReviews[4].reviewSeq!!.toInt())
                    .checkSize("reviews[0].surveyAnswers", 0)
                    .checkData("reviews[1].reviewSeq", setupResult.tbReviews[2].reviewSeq!!.toInt())
                    .checkSize("reviews[1].surveyAnswers", 0)
                    .checkData("pagination.blockStart", 1)
                    .checkData("pagination.blockEnd", 1)
                    .checkData("pagination.page", 1)
                    .checkData("pagination.limit", 2)
                    .checkData("pagination.totalCount", 2)
                    .checkData("pagination.totalPage", 1)
        }

        run {
            val reviewSearchFilterJson = ObjectMapper().writeValueAsString(
                    ReviewSearchFilter(
                            page = 1,
                            limit = 2,
                            sortType = Review20SortType.BEST,
                            viewScoreType = Review20ViewScoreType.SCORE5
                    )
            )

            mvc.perform(
                    MockMvcRequestBuilders.post("$prefix/$API_VERSION_2_1/{productNo}/review/search", prodNo)
                            .headers(getHeaders)
                            .content(reviewSearchFilterJson)
                            .contentType(MediaType.APPLICATION_JSON_UTF8)
            )
                    .andDo(MockMvcResultHandlers.print())
                    .andExpect(MockMvcResultMatchers.status().isOk)
                    .checkData("reviewCount", 3)
                    .checkSize("reviews", 2)
                    .checkData("reviews[0].reviewSeq", setupResult.tbReviews[1].reviewSeq!!.toInt())
                    .checkSize("reviews[0].surveyAnswers", 4)
                    .checkData("reviews[1].reviewSeq", setupResult.tbReviews[5].reviewSeq!!.toInt())
                    .checkSize("reviews[1].surveyAnswers", 0)
                    .checkData("pagination.blockStart", 1)
                    .checkData("pagination.blockEnd", 2)
                    .checkData("pagination.page", 1)
                    .checkData("pagination.limit", 2)
                    .checkData("pagination.totalCount", 3)
                    .checkData("pagination.totalPage", 2)
        }

        run {
            val reviewSearchFilterJson = ObjectMapper().writeValueAsString(
                    ReviewSearchFilter(
                            page = 1,
                            limit = 2,
                            sortType = Review20SortType.BEST,
                            viewScoreType = Review20ViewScoreType.SCORE5,
                            surveySearchFilterParams = listOf(
                                    SurveyTypes.SearchFilterParamItem(
                                            filterId = setupResult.surveyQuestionCustomerSubjective.questionSeq!!,
                                            filterType = SurveyTypes.SearchFilterParamItem.FilterType.RANGE,
                                            rangeStart = 160,
                                            rangeEnd = 180,
                                            valueIds = listOf()
                                    )
                            )
                    )
            )

            mvc.perform(
                    RestDocumentationRequestBuilders.post("$prefix/$API_VERSION_2_1/{productNo}/review/search", prodNo)
                            .headers(getHeaders)
                            .content(reviewSearchFilterJson)
                            .contentType(MediaType.APPLICATION_JSON_UTF8)
            )
                    .andDo(MockMvcResultHandlers.print())
                    .andExpect(MockMvcResultMatchers.status().isOk)
                    .checkData("reviewCount", 1)
                    .checkSize("reviews", 1)
                    .checkData("reviews[0].reviewSeq", setupResult.tbReviews[1].reviewSeq!!.toInt())
                    .checkData("reviews[0].surveyAnswers[0].questionText", "사이즈")
                    .checkData("reviews[0].surveyAnswers[0].answerType", "TEXT")
                    .checkData("reviews[0].surveyAnswers[0].answerTextValue", "사이즈 응답 항목 1")
                    .checkData("reviews[0].surveyAnswers[0].answerRatingValue", 0.0)

                    .checkData("reviews[0].surveyAnswers[1].questionText", "만족도")
                    .checkData("reviews[0].surveyAnswers[1].answerType", "RATING")
                    .checkData("reviews[0].surveyAnswers[1].answerTextValue", "")
                    .checkData("reviews[0].surveyAnswers[1].answerRatingValue", 4.0)

                    .checkData("reviews[0].surveyAnswers[2].questionText", "키")
                    .checkData("reviews[0].surveyAnswers[2].answerType", "TEXT")
                    .checkData("reviews[0].surveyAnswers[2].answerTextValue", "170cm")
                    .checkData("reviews[0].surveyAnswers[2].answerRatingValue", 0.0)

                    .checkData("reviews[0].surveyAnswers[3].questionText", "허리 사이즈")
                    .checkData("reviews[0].surveyAnswers[3].answerType", "TEXT")
                    .checkData("reviews[0].surveyAnswers[3].answerTextValue", "30")
                    .checkData("reviews[0].surveyAnswers[3].answerRatingValue", 0.0)

                    .checkSize("reviews[0].surveyAnswers", 4)
                    .checkData("pagination.blockStart", 1)
                    .checkData("pagination.blockEnd", 1)
                    .checkData("pagination.page", 1)
                    .checkData("pagination.limit", 2)
                    .checkData("pagination.totalCount", 1)
                    .checkData("pagination.totalPage", 1)
        }

        run {
            val reviewSearchFilterJson = ObjectMapper().writeValueAsString(
                    ReviewSearchFilter(
                            page = 1,
                            limit = 2,
                            sortType = Review20SortType.BEST,
                            viewScoreType = Review20ViewScoreType.SCORE5,
                            surveySearchFilterParams = listOf(
                                    SurveyTypes.SearchFilterParamItem(
                                            filterId = setupResult.surveyQuestionCustomerObjective.questionSeq!!,
                                            filterType = SurveyTypes.SearchFilterParamItem.FilterType.LIST,
                                            rangeStart = 0,
                                            rangeEnd = 0,
                                            valueIds = listOf(setupResult.surveyQuestionAttrObjective[1].attrSeq!!)
                                    )
                            )
                    )
            )

            mvc.perform(
                    RestDocumentationRequestBuilders.post("$prefix/$API_VERSION_2_1/{productNo}/review/search", prodNo)
                            .headers(getHeaders)
                            .content(reviewSearchFilterJson)
                            .contentType(MediaType.APPLICATION_JSON_UTF8)
            )
                    .andDo(MockMvcResultHandlers.print())
                    .andExpect(MockMvcResultMatchers.status().isOk)
                    .checkData("reviewCount", 1)
                    .checkSize("reviews", 1)
                    .checkData("reviews[0].reviewSeq", setupResult.tbReviews[1].reviewSeq!!.toInt())
                    .checkData("reviews[0].surveyAnswers[0].questionText", "사이즈")
                    .checkData("reviews[0].surveyAnswers[0].answerType", "TEXT")
                    .checkData("reviews[0].surveyAnswers[0].answerTextValue", "사이즈 응답 항목 1")
                    .checkData("reviews[0].surveyAnswers[0].answerRatingValue", 0.0)

                    .checkData("reviews[0].surveyAnswers[1].questionText", "만족도")
                    .checkData("reviews[0].surveyAnswers[1].answerType", "RATING")
                    .checkData("reviews[0].surveyAnswers[1].answerTextValue", "")
                    .checkData("reviews[0].surveyAnswers[1].answerRatingValue", 4.0)

                    .checkData("reviews[0].surveyAnswers[2].questionText", "키")
                    .checkData("reviews[0].surveyAnswers[2].answerType", "TEXT")
                    .checkData("reviews[0].surveyAnswers[2].answerTextValue", "170cm")
                    .checkData("reviews[0].surveyAnswers[2].answerRatingValue", 0.0)

                    .checkData("reviews[0].surveyAnswers[3].questionText", "허리 사이즈")
                    .checkData("reviews[0].surveyAnswers[3].answerType", "TEXT")
                    .checkData("reviews[0].surveyAnswers[3].answerTextValue", "30")
                    .checkData("reviews[0].surveyAnswers[3].answerRatingValue", 0.0)

                    .checkSize("reviews[0].surveyAnswers", 4)
                    .checkData("pagination.blockStart", 1)
                    .checkData("pagination.blockEnd", 1)
                    .checkData("pagination.page", 1)
                    .checkData("pagination.limit", 2)
                    .checkData("pagination.totalCount", 1)
                    .checkData("pagination.totalPage", 1)
                    .andDo(
                            document(
                                    "product-review-list-$API_VERSION_2_1",
                                    requestHeaders(
                                            headerWithName(WmpHeaderKey.MID).description("MID")
                                    ),
                                    pathParameters(
                                            parameterWithName("productNo").description("상품번호")
                                    ),
                                    reviewListTestUtil.reviewListRequestDocument(API_VERSION_2_1),
                                    reviewListTestUtil.reviewListResponseDocument(API_VERSION_2_1)
                            )
                    )
        }

        run {
            val reviewSearchFilterJson = ObjectMapper().writeValueAsString(
                    ReviewSearchFilter(
                            page = 1,
                            limit = 2,
                            sortType = Review20SortType.BEST,
                            viewScoreType = Review20ViewScoreType.SCORE5,
                            surveySearchFilterParams = listOf(
                                    SurveyTypes.SearchFilterParamItem(
                                            filterId = setupResult.surveyQuestionCustomerSubjective.questionSeq!!,
                                            filterType = SurveyTypes.SearchFilterParamItem.FilterType.RANGE,
                                            rangeStart = 160,
                                            rangeEnd = 180,
                                            valueIds = listOf()
                                    ),
                                    SurveyTypes.SearchFilterParamItem(
                                            filterId = setupResult.surveyQuestionCustomerObjective.questionSeq!!,
                                            filterType = SurveyTypes.SearchFilterParamItem.FilterType.LIST,
                                            rangeStart = 0,
                                            rangeEnd = 0,
                                            valueIds = listOf(setupResult.surveyQuestionAttrObjective[1].attrSeq!!)
                                    )
                            )
                    )
            )

            mvc.perform(
                    RestDocumentationRequestBuilders.post("$prefix/$API_VERSION_2_1/{productNo}/review/search", prodNo)
                            .headers(getHeaders)
                            .content(reviewSearchFilterJson)
                            .contentType(MediaType.APPLICATION_JSON_UTF8)
            )
                    .andDo(MockMvcResultHandlers.print())
                    .andExpect(MockMvcResultMatchers.status().isOk)
                    .checkData("reviewCount", 1)
                    .checkSize("reviews", 1)
                    .checkData("reviews[0].reviewSeq", setupResult.tbReviews[1].reviewSeq!!.toInt())
                    .checkData("reviews[0].surveyAnswers[0].questionText", "사이즈")
                    .checkData("reviews[0].surveyAnswers[0].answerType", "TEXT")
                    .checkData("reviews[0].surveyAnswers[0].answerTextValue", "사이즈 응답 항목 1")
                    .checkData("reviews[0].surveyAnswers[0].answerRatingValue", 0.0)

                    .checkData("reviews[0].surveyAnswers[1].questionText", "만족도")
                    .checkData("reviews[0].surveyAnswers[1].answerType", "RATING")
                    .checkData("reviews[0].surveyAnswers[1].answerTextValue", "")
                    .checkData("reviews[0].surveyAnswers[1].answerRatingValue", 4.0)

                    .checkData("reviews[0].surveyAnswers[2].questionText", "키")
                    .checkData("reviews[0].surveyAnswers[2].answerType", "TEXT")
                    .checkData("reviews[0].surveyAnswers[2].answerTextValue", "170cm")
                    .checkData("reviews[0].surveyAnswers[2].answerRatingValue", 0.0)

                    .checkData("reviews[0].surveyAnswers[3].questionText", "허리 사이즈")
                    .checkData("reviews[0].surveyAnswers[3].answerType", "TEXT")
                    .checkData("reviews[0].surveyAnswers[3].answerTextValue", "30")
                    .checkData("reviews[0].surveyAnswers[3].answerRatingValue", 0.0)

                    .checkSize("reviews[0].surveyAnswers", 4)
                    .checkData("pagination.blockStart", 1)
                    .checkData("pagination.blockEnd", 1)
                    .checkData("pagination.page", 1)
                    .checkData("pagination.limit", 2)
                    .checkData("pagination.totalCount", 1)
                    .checkData("pagination.totalPage", 1)
        }

        run {
            val reviewSearchFilterJson = ObjectMapper().writeValueAsString(
                    ReviewSearchFilter(
                            page = 1,
                            limit = 2,
                            sortType = Review20SortType.BEST,
                            viewScoreType = Review20ViewScoreType.TOTAL,
                            surveySearchFilterParams = listOf(
                                    SurveyTypes.SearchFilterParamItem(
                                            filterId = setupResult.surveyQuestionCustomerSubjective.questionSeq!!,
                                            filterType = SurveyTypes.SearchFilterParamItem.FilterType.RANGE,
                                            rangeStart = 160,
                                            rangeEnd = 180,
                                            valueIds = listOf()
                                    )
                            )
                    )
            )

            mvc.perform(
                    RestDocumentationRequestBuilders.post("$prefix/$API_VERSION_2_1/{productNo}/review/search", prodNo)
                            .headers(getHeaders)
                            .content(reviewSearchFilterJson)
                            .contentType(MediaType.APPLICATION_JSON_UTF8)
            )
                    .andDo(MockMvcResultHandlers.print())
                    .andExpect(MockMvcResultMatchers.status().isOk)
                    .checkData("reviewCount", 1)
                    .checkSize("reviews", 1)
                    .checkData("reviews[0].reviewSeq", setupResult.tbReviews[1].reviewSeq!!.toInt())
                    .checkData("reviews[0].surveyAnswers[0].questionText", "사이즈")
                    .checkData("reviews[0].surveyAnswers[0].answerType", "TEXT")
                    .checkData("reviews[0].surveyAnswers[0].answerTextValue", "사이즈 응답 항목 1")
                    .checkData("reviews[0].surveyAnswers[0].answerRatingValue", 0.0)

                    .checkData("reviews[0].surveyAnswers[1].questionText", "만족도")
                    .checkData("reviews[0].surveyAnswers[1].answerType", "RATING")
                    .checkData("reviews[0].surveyAnswers[1].answerTextValue", "")
                    .checkData("reviews[0].surveyAnswers[1].answerRatingValue", 4.0)

                    .checkData("reviews[0].surveyAnswers[2].questionText", "키")
                    .checkData("reviews[0].surveyAnswers[2].answerType", "TEXT")
                    .checkData("reviews[0].surveyAnswers[2].answerTextValue", "170cm")
                    .checkData("reviews[0].surveyAnswers[2].answerRatingValue", 0.0)

                    .checkData("reviews[0].surveyAnswers[3].questionText", "허리 사이즈")
                    .checkData("reviews[0].surveyAnswers[3].answerType", "TEXT")
                    .checkData("reviews[0].surveyAnswers[3].answerTextValue", "30")
                    .checkData("reviews[0].surveyAnswers[3].answerRatingValue", 0.0)

                    .checkSize("reviews[0].surveyAnswers", 4)
                    .checkData("pagination.blockStart", 1)
                    .checkData("pagination.blockEnd", 1)
                    .checkData("pagination.page", 1)
                    .checkData("pagination.limit", 2)
                    .checkData("pagination.totalCount", 1)
                    .checkData("pagination.totalPage", 1)
        }
    }

    @Test
    fun `v2_1 - 구매후기 리스트 조회 - 구매후기 미노출인 경우 서베이 응답 정보가 조회되지 않아야 한다`() {
        val prodNo = 10001875.toBigInteger()
        val setupResult = reviewListTestUtil.reviewListDataSetup(prodNo)

        // 구매후기 미노출로 변경
        tbViewBasicProdInfoRepository.findAll().run {
            forEach {
                tbViewBasicProdInfoRepository.save(it.copy(reviewDisp = ReviewExposeFlag.UnExpose))
            }
        }

        run {
            val reviewSearchFilterJson = ObjectMapper().writeValueAsString(
                    ReviewSearchFilter(
                            page = 1,
                            limit = 2,
                            sortType = Review20SortType.BEST,
                            viewScoreType = Review20ViewScoreType.SCORE5,
                            surveySearchFilterParams = listOf(
                                    SurveyTypes.SearchFilterParamItem(
                                            filterId = setupResult.surveyQuestionCustomerSubjective.questionSeq!!,
                                            filterType = SurveyTypes.SearchFilterParamItem.FilterType.RANGE,
                                            rangeStart = 160,
                                            rangeEnd = 180,
                                            valueIds = listOf()
                                    )
                            )
                    )
            )

            mvc.perform(
                    RestDocumentationRequestBuilders.post("$prefix/$API_VERSION_2_1/{productNo}/review/search", prodNo)
                            .headers(getHeaders)
                            .content(reviewSearchFilterJson)
                            .contentType(MediaType.APPLICATION_JSON_UTF8)
            )
                    .andDo(MockMvcResultHandlers.print())
                    .andExpect(MockMvcResultMatchers.status().isOk)
                    .checkData("reviewCount", 1)
                    .checkSize("reviews", 1)
                    .checkData("reviews[0].reviewSeq", setupResult.tbReviews[1].reviewSeq!!.toInt())
                    .checkSize("reviews[0].surveyAnswers", 0)
                    .checkData("pagination.blockStart", 1)
                    .checkData("pagination.blockEnd", 1)
                    .checkData("pagination.page", 1)
                    .checkData("pagination.limit", 2)
                    .checkData("pagination.totalCount", 1)
                    .checkData("pagination.totalPage", 1)
        }
    }

    @Test
    fun `구매후기 사진 전체 조회 - 등록되지 않은 상품`() {
        val prodNo = 2222.toBigInteger()

        getTbReview.also {
            tbReviewRepository.save(it)
        }.also {
            tbUserRepository.save(getTbUser.apply {
                mId = it.reviewMId
            })
        }.let { tbReview ->
            getTbReviewAttachFile.also {
                it.reviewSeq = tbReview.reviewSeq!!
                tbReviewAttachFileRepository.save(it)
            }
        }
        tbReviewProdInfoRepository.save(getTbReviewProdInfo.apply {
            this.prodNo = prodNo
            this.photoCount = 0
        })
        tbViewBasicProdInfoRepository.save(getTbViewBasicProdInfo.apply {
            this.prodNo = prodNo
        })

        mvc.perform(MockMvcRequestBuilders.get("$prefix/{prodNo}/review/photo", prodNo)
                            .headers(getHeaders.apply {
                                set(WmpHeaderKey.MID, "1111")
                            })
                            .param("page", "1"))
                .andExpect(MockMvcResultMatchers.status().isOk)
                .andDo(MockMvcResultHandlers.print())
                .checkData("photoReviewCount", 0)
                .checkEmpty("photoReviewImages")
    }

    @Test
    fun `구매후기 사진 전체 조회 - 정상 조회`() {
        val prodNo = 10001875.toBigInteger()
        val prodNo2 = 1000.toBigInteger()
        val mId = 1345895L

        val tbReviews = mutableListOf<TbReview>().apply {
            add(getTbReview.also {
                it.attachCount = 3
                tbReviewRepository.save(it)
            })
            add(getTbReview.also {
                it.attachCount = 2
                tbReviewRepository.save(it)
            })
            add(getTbReview.also {
                it.attachCount = 2
                tbReviewRepository.save(it)
            })
            add(getTbReview.also {
                it.prodNo = prodNo2
                it.attachCount = 1
                tbReviewRepository.save(it)
            })
        }

        val tbReviewAttachFiles = mutableListOf<TbReviewAttachFile>().apply {
            add(getTbReviewAttachFile.also {
                it.reviewSeq = tbReviews[0].reviewSeq!!
                it.sortNo = 1
                tbReviewAttachFileRepository.save(it)
            })
            add(getTbReviewAttachFile.also {
                it.reviewSeq = tbReviews[0].reviewSeq!!
                it.sortNo = 2
                it.delYn = YnFlag.Const.Y
                tbReviewAttachFileRepository.save(it)
            })
            add(getTbReviewAttachFile.also {
                it.reviewSeq = tbReviews[1].reviewSeq!!
                it.sortNo = 1
                tbReviewAttachFileRepository.save(it)
            })
            add(getTbReviewAttachFile.also {
                it.reviewSeq = tbReviews[0].reviewSeq!!
                it.sortNo = 3
                tbReviewAttachFileRepository.save(it)
            })
            add(getTbReviewAttachFile.also {
                it.reviewSeq = tbReviews[1].reviewSeq!!
                it.sortNo = 2
                tbReviewAttachFileRepository.save(it)
            })
            add(getTbReviewAttachFile.also {
                it.reviewSeq = tbReviews[2].reviewSeq!!
                it.sortNo = 1
                tbReviewAttachFileRepository.save(it)
            })
            add(getTbReviewAttachFile.also {
                it.reviewSeq = tbReviews[2].reviewSeq!!
                it.sortNo = 2
                tbReviewAttachFileRepository.save(it)
            })
            add(getTbReviewAttachFile.also {
                it.reviewSeq = tbReviews[3].reviewSeq!!
                it.sortNo = 1
                tbReviewAttachFileRepository.save(it)
            })
        }

        tbUserRepository.save(getTbUser.apply {
            this.mId = mId
        })
        tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo.apply {
            this.mId = mId
        })
        tbReviewProdInfoRepository.save(getTbReviewProdInfo.apply {
            this.prodNo = prodNo
            this.photoCount = 6
        })
        tbReviewProdInfoRepository.save(getTbReviewProdInfo.apply {
            this.prodNo = prodNo2
            this.photoCount = 1
        })
        tbViewBasicProdInfoRepository.save(getTbViewBasicProdInfo.apply {
            this.prodNo = prodNo
        })

        mvc.perform(MockMvcRequestBuilders.get("$prefix/{prodNo}/review/photo", prodNo)
                            .headers(getHeaders.apply {
                                set(WmpHeaderKey.MID, "1111")
                            })
                            .param("page", "1"))
                .andExpect(MockMvcResultMatchers.status().isOk)
                .andDo(MockMvcResultHandlers.print())
                .checkData("photoReviewCount", 6)
                .checkSize("photoReviewImages", 6)
                .checkData("photoReviewImages[0].mId", "MTM0NTg5NQ==")
                .checkData("photoReviewImages[0].reviewSeq", tbReviews[2].reviewSeq!!.toInt())
                .checkData("photoReviewImages[0].attachSeq", tbReviewAttachFiles[5].attachSeq!!.toInt())
                .checkData("photoReviewImages[1].reviewSeq", tbReviews[2].reviewSeq!!.toInt())
                .checkData("photoReviewImages[1].attachSeq", tbReviewAttachFiles[6].attachSeq!!.toInt())
                .checkData("photoReviewImages[2].reviewSeq", tbReviews[1].reviewSeq!!.toInt())
                .checkData("photoReviewImages[2].attachSeq", tbReviewAttachFiles[2].attachSeq!!.toInt())
                .checkData("photoReviewImages[3].reviewSeq", tbReviews[1].reviewSeq!!.toInt())
                .checkData("photoReviewImages[3].attachSeq", tbReviewAttachFiles[4].attachSeq!!.toInt())
                .checkData("photoReviewImages[4].reviewSeq", tbReviews[0].reviewSeq!!.toInt())
                .checkData("photoReviewImages[4].attachSeq", tbReviewAttachFiles[0].attachSeq!!.toInt())
                .checkData("photoReviewImages[5].reviewSeq", tbReviews[0].reviewSeq!!.toInt())
                .checkData("photoReviewImages[5].attachSeq", tbReviewAttachFiles[3].attachSeq!!.toInt())
    }

    @Test
    fun `v2_0 - 구매후기 전체 조회 - 정상 조회`() {
        val prodNo = 10001875.toBigInteger()
        val setupResult = reviewInfoTestUtil.setupReviewInfoTestData(prodNo)

        mvc.perform(
                RestDocumentationRequestBuilders.get("$prefix/{productNo}/review/info", prodNo)
                        .headers(getHeaders.apply {
                            set(WmpHeaderKey.MID, "1111")
                        })
                        .param("limit", "10")
        )
                .andExpect(MockMvcResultMatchers.status().isOk)
                .andDo(MockMvcResultHandlers.print())
                .checkData("isExposeReview", true)
                .checkData("isExposeLegacyReview", false)
                .checkData("legacyReviewCount", 0)

                .checkData("satisfactionRate.satisfaction", 1.7)
                .checkData("satisfactionRate.rateItems[0].itemName", "5점")
                .checkData("satisfactionRate.rateItems[0].percentage", 0)
                .checkData("satisfactionRate.rateItems[1].itemName", "4점")
                .checkData("satisfactionRate.rateItems[1].percentage", 0)
                .checkData("satisfactionRate.rateItems[2].itemName", "3점")
                .checkData("satisfactionRate.rateItems[2].percentage", 34)
                .checkData("satisfactionRate.rateItems[3].itemName", "2점")
                .checkData("satisfactionRate.rateItems[3].percentage", 0)
                .checkData("satisfactionRate.rateItems[4].itemName", "1점")
                .checkData("satisfactionRate.rateItems[4].percentage", 66)

                .checkData("reviewList.reviewCount", 3)
                .checkSize("reviewList.reviews", 3)
                .checkData("reviewList.reviews[0].reviewSeq", setupResult.tbReviews[2].reviewSeq!!.toInt())
                .checkData("reviewList.reviews[0].isMine", false)
                .checkData("reviewList.reviews[1].reviewSeq", setupResult.tbReviews[1].reviewSeq!!.toInt())
                .checkData("reviewList.reviews[1].isMine", false)
                .checkData("reviewList.reviews[2].reviewSeq", setupResult.tbReviews[0].reviewSeq!!.toInt())
                .checkData("reviewList.reviews[2].isMine", true)
                .checkData("reviewList.pagination.blockStart", 1)
                .checkData("reviewList.pagination.blockEnd", 1)
                .checkData("reviewList.pagination.page", 1)
                .checkData("reviewList.pagination.limit", 10)
                .checkData("reviewList.pagination.totalCount", 3)
                .checkData("reviewList.pagination.totalPage", 1)

                .checkData("photoReviewList.photoReviewCount", 6)
                .checkSize("photoReviewList.photoReviewImages", 6)
                .checkData("photoReviewList.photoReviewImages[0].mId", "MTM0NTg5NQ==")
                .checkData("photoReviewList.photoReviewImages[0].reviewSeq",
                           setupResult.tbReviews[2].reviewSeq!!.toInt())
                .checkData("photoReviewList.photoReviewImages[0].attachSeq",
                           setupResult.tbReviewAttachFiles[5].attachSeq!!.toInt())
                .checkData("photoReviewList.photoReviewImages[1].reviewSeq",
                           setupResult.tbReviews[2].reviewSeq!!.toInt())
                .checkData("photoReviewList.photoReviewImages[1].attachSeq",
                           setupResult.tbReviewAttachFiles[6].attachSeq!!.toInt())
                .checkData("photoReviewList.photoReviewImages[2].reviewSeq",
                           setupResult.tbReviews[1].reviewSeq!!.toInt())
                .checkData("photoReviewList.photoReviewImages[2].attachSeq",
                           setupResult.tbReviewAttachFiles[2].attachSeq!!.toInt())
                .checkData("photoReviewList.photoReviewImages[3].reviewSeq",
                           setupResult.tbReviews[1].reviewSeq!!.toInt())
                .checkData("photoReviewList.photoReviewImages[3].attachSeq",
                           setupResult.tbReviewAttachFiles[4].attachSeq!!.toInt())
                .checkData("photoReviewList.photoReviewImages[4].reviewSeq",
                           setupResult.tbReviews[0].reviewSeq!!.toInt())
                .checkData("photoReviewList.photoReviewImages[4].attachSeq",
                           setupResult.tbReviewAttachFiles[0].attachSeq!!.toInt())
                .checkData("photoReviewList.photoReviewImages[5].reviewSeq",
                           setupResult.tbReviews[0].reviewSeq!!.toInt())
                .checkData("photoReviewList.photoReviewImages[5].attachSeq",
                           setupResult.tbReviewAttachFiles[3].attachSeq!!.toInt())
                .checkData("photoReviewList.pagination.blockStart", 1)
                .checkData("photoReviewList.pagination.blockEnd", 1)
                .checkData("photoReviewList.pagination.page", 1)
                .checkData("photoReviewList.pagination.limit", 20)
                .checkData("photoReviewList.pagination.totalCount", 6)
                .checkData("photoReviewList.pagination.totalPage", 1)
                // TODO need to add more assertions
                .andDo(
                        document(
                                "product-review-info-$API_VERSION_2_0",
                                requestHeaders(
                                        headerWithName(WmpHeaderKey.MID).description("MID")
                                ),
                                requestParameters(
                                        parameterWithName("limit").description("리턴 개수")
                                ),
                                pathParameters(
                                        parameterWithName("productNo").description("상품번호")
                                ),
                                reviewInfoTestUtil.reviewInfoResponseDocument(API_VERSION_2_0)
                        )
                )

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

                .checkData("satisfactionRate.satisfaction", 1.7)
                .checkData("satisfactionRate.rateItems[0].itemName", "5점")
                .checkData("satisfactionRate.rateItems[0].percentage", 0)
                .checkData("satisfactionRate.rateItems[1].itemName", "4점")
                .checkData("satisfactionRate.rateItems[1].percentage", 0)
                .checkData("satisfactionRate.rateItems[2].itemName", "3점")
                .checkData("satisfactionRate.rateItems[2].percentage", 34)
                .checkData("satisfactionRate.rateItems[3].itemName", "2점")
                .checkData("satisfactionRate.rateItems[3].percentage", 0)
                .checkData("satisfactionRate.rateItems[4].itemName", "1점")
                .checkData("satisfactionRate.rateItems[4].percentage", 66)

                .checkData("reviewList.reviewCount", 3)
                .checkSize("reviewList.reviews", 2)
                .checkData("reviewList.reviews[0].reviewSeq", setupResult.tbReviews[2].reviewSeq!!.toInt())
                .checkData("reviewList.reviews[1].reviewSeq", setupResult.tbReviews[1].reviewSeq!!.toInt())
                .checkData("reviewList.pagination.blockStart", 1)
                .checkData("reviewList.pagination.blockEnd", 2)
                .checkData("reviewList.pagination.page", 1)
                .checkData("reviewList.pagination.limit", 2)
                .checkData("reviewList.pagination.totalCount", 3)
                .checkData("reviewList.pagination.totalPage", 2)

                .checkData("photoReviewList.photoReviewCount", 6)
                .checkSize("photoReviewList.photoReviewImages", 6)
                .checkData("photoReviewList.photoReviewImages[0].mId", "MTM0NTg5NQ==")
                .checkData("photoReviewList.photoReviewImages[0].reviewSeq",
                           setupResult.tbReviews[2].reviewSeq!!.toInt())
                .checkData("photoReviewList.photoReviewImages[0].attachSeq",
                           setupResult.tbReviewAttachFiles[5].attachSeq!!.toInt())
                .checkData("photoReviewList.photoReviewImages[1].reviewSeq",
                           setupResult.tbReviews[2].reviewSeq!!.toInt())
                .checkData("photoReviewList.photoReviewImages[1].attachSeq",
                           setupResult.tbReviewAttachFiles[6].attachSeq!!.toInt())
                .checkData("photoReviewList.pagination.blockStart", 1)
                .checkData("photoReviewList.pagination.blockEnd", 1)
                .checkData("photoReviewList.pagination.page", 1)
                .checkData("photoReviewList.pagination.limit", 20)
                .checkData("photoReviewList.pagination.totalCount", 6)
                .checkData("photoReviewList.pagination.totalPage", 1)
    }

    @Test
    fun `v2_1 - 구매후기 전체 조회 - 정상 조회`() {
        val prodNo = 10001875.toBigInteger()
        val setupResult = reviewInfoTestUtil.setupReviewInfoTestData(prodNo)

        mvc.perform(
                RestDocumentationRequestBuilders.get("$prefix/$API_VERSION_2_1/{productNo}/review/info", prodNo)
                        .headers(getHeaders.apply {
                            set(WmpHeaderKey.MID, "1111")
                        })
                        .param("limit", "10")
        )
                .andDo(MockMvcResultHandlers.print())
                .andExpect(MockMvcResultMatchers.status().isOk)
                .checkData("isExposeReview", true)
                .checkData("isExposeLegacyReview", false)
                .checkData("legacyReviewCount", 0)

                .checkData("satisfactionRate.satisfaction", 1.7)
                .checkData("satisfactionRate.rateItems[0].itemName", "5점")
                .checkData("satisfactionRate.rateItems[0].percentage", 0)
                .checkData("satisfactionRate.rateItems[1].itemName", "4점")
                .checkData("satisfactionRate.rateItems[1].percentage", 0)
                .checkData("satisfactionRate.rateItems[2].itemName", "3점")
                .checkData("satisfactionRate.rateItems[2].percentage", 34)
                .checkData("satisfactionRate.rateItems[3].itemName", "2점")
                .checkData("satisfactionRate.rateItems[3].percentage", 0)
                .checkData("satisfactionRate.rateItems[4].itemName", "1점")
                .checkData("satisfactionRate.rateItems[4].percentage", 66)

                .checkData("reviewList.reviewCount", 3)

                .checkSize("reviewList.reviews", 3)
                .checkData("reviewList.reviews[0].reviewSeq", setupResult.tbReviews[2].reviewSeq!!.toInt())
                .checkData("reviewList.reviews[0].productName", "양말")
                .checkData("reviewList.reviews[0].optionName", "양말 15")
                .checkData("reviewList.reviews[0].userName", "테스터")
                .checkData("reviewList.reviews[0].profileImageUri", "https://internal.example.com/profile/test.jpg")
                .checkData("reviewList.reviews[0].satisfaction", 3)
                .checkData("reviewList.reviews[0].reviewDate", "2019.11.19")
                .checkData("reviewList.reviews[0].badge.hasRealName", false)
                .checkData("reviewList.reviews[0].reviewContent", "당신이 떠나시던 그 날은 그렇게 비가 왔어요")
                .checkData("reviewList.reviews[0].helpfulCount", 1)
                .checkData("reviewList.reviews[0].reviewImages[0].sortNo", 1)
                .checkData("reviewList.reviews[0].reviewImages[0].uri",
                           "https://internal.example.com/review/24/201706/28/k72cvtnzg6f0t8sk.jpeg")
                .checkData("reviewList.reviews[0].reviewImages[0].width", 640)
                .checkData("reviewList.reviews[0].reviewImages[0].height", 358)
                .checkData("reviewList.reviews[0].reviewImages[1].sortNo", 2)
                .checkData("reviewList.reviews[0].reviewImages[1].uri",
                           "https://internal.example.com/review/24/201706/28/k72cvtnzg6f0t8sk.jpeg")
                .checkData("reviewList.reviews[0].reviewImages[1].width", 640)
                .checkData("reviewList.reviews[0].reviewImages[1].height", 358)
                .checkData("reviewList.reviews[0].isBlind", false)
                .checkData("reviewList.reviews[0].isWithdraw", false)
                .checkData("reviewList.reviews[0].isMine", false)
                .checkData("reviewList.reviews[0].mId", "MTM0NTg5NQ==")
                .checkData("reviewList.reviews[0].isUnhelpful", false)
                .checkData("reviewList.reviews[0].isHelpful", false)
                .checkData("reviewList.reviews[0].isReported", false)
                .checkData("reviewList.reviews[0].isAdult", false)
                .checkSize("reviewList.reviews[0].surveyAnswers", 4)

                .checkData("reviewList.reviews[0].surveyAnswers[0].questionText", "사이즈")
                .checkData("reviewList.reviews[0].surveyAnswers[0].answerType", "TEXT")
                .checkData("reviewList.reviews[0].surveyAnswers[0].answerTextValue", "사이즈 응답 항목 1")
                .checkData("reviewList.reviews[0].surveyAnswers[0].answerRatingValue", 0.0f.toDouble())

                .checkData("reviewList.reviews[0].surveyAnswers[1].questionText", "만족도")
                .checkData("reviewList.reviews[0].surveyAnswers[1].answerType", "RATING")
                .checkData("reviewList.reviews[0].surveyAnswers[1].answerTextValue", "")
                .checkData("reviewList.reviews[0].surveyAnswers[1].answerRatingValue", 4.0f.toDouble())

                .checkData("reviewList.reviews[0].surveyAnswers[2].questionText", "키")
                .checkData("reviewList.reviews[0].surveyAnswers[2].answerType", "TEXT")
                .checkData("reviewList.reviews[0].surveyAnswers[2].answerTextValue", "170cm")
                .checkData("reviewList.reviews[0].surveyAnswers[2].answerRatingValue", 0.0f.toDouble())

                .checkData("reviewList.reviews[0].surveyAnswers[3].questionText", "허리 사이즈")
                .checkData("reviewList.reviews[0].surveyAnswers[3].answerType", "TEXT")
                .checkData("reviewList.reviews[0].surveyAnswers[3].answerTextValue", "30")
                .checkData("reviewList.reviews[0].surveyAnswers[3].answerRatingValue", 0.0f.toDouble())

                .checkData("reviewList.reviews[1].reviewSeq", setupResult.tbReviews[1].reviewSeq!!.toInt())
                .checkData("reviewList.reviews[1].isMine", false)

                .checkData("reviewList.reviews[2].reviewSeq", setupResult.tbReviews[0].reviewSeq!!.toInt())
                .checkData("reviewList.reviews[2].badge.userRanking", "top10")
                .checkData("reviewList.reviews[2].isMine", true)

                .checkData("reviewList.pagination.blockStart", 1)
                .checkData("reviewList.pagination.blockEnd", 1)
                .checkData("reviewList.pagination.page", 1)
                .checkData("reviewList.pagination.limit", 10)
                .checkData("reviewList.pagination.totalCount", 3)
                .checkData("reviewList.pagination.totalPage", 1)

                .checkData("photoReviewList.photoReviewCount", 6)

                .checkSize("photoReviewList.photoReviewImages", 6)
                .checkData("photoReviewList.photoReviewImages[0].mId", "MTM0NTg5NQ==")
                .checkData("photoReviewList.photoReviewImages[0].reviewSeq",
                           setupResult.tbReviews[2].reviewSeq!!.toInt())
                .checkData("photoReviewList.photoReviewImages[0].attachSeq",
                           setupResult.tbReviewAttachFiles[5].attachSeq!!.toInt())
                .checkData("photoReviewList.photoReviewImages[1].reviewSeq",
                           setupResult.tbReviews[2].reviewSeq!!.toInt())
                .checkData("photoReviewList.photoReviewImages[1].attachSeq",
                           setupResult.tbReviewAttachFiles[6].attachSeq!!.toInt())
                .checkData("photoReviewList.photoReviewImages[2].reviewSeq",
                           setupResult.tbReviews[1].reviewSeq!!.toInt())
                .checkData("photoReviewList.photoReviewImages[2].attachSeq",
                           setupResult.tbReviewAttachFiles[2].attachSeq!!.toInt())
                .checkData("photoReviewList.photoReviewImages[3].reviewSeq",
                           setupResult.tbReviews[1].reviewSeq!!.toInt())
                .checkData("photoReviewList.photoReviewImages[3].attachSeq",
                           setupResult.tbReviewAttachFiles[4].attachSeq!!.toInt())
                .checkData("photoReviewList.photoReviewImages[4].reviewSeq",
                           setupResult.tbReviews[0].reviewSeq!!.toInt())
                .checkData("photoReviewList.photoReviewImages[4].attachSeq",
                           setupResult.tbReviewAttachFiles[0].attachSeq!!.toInt())
                .checkData("photoReviewList.photoReviewImages[5].reviewSeq",
                           setupResult.tbReviews[0].reviewSeq!!.toInt())
                .checkData("photoReviewList.photoReviewImages[5].attachSeq",
                           setupResult.tbReviewAttachFiles[3].attachSeq!!.toInt())

                .checkData("photoReviewList.pagination.blockStart", 1)
                .checkData("photoReviewList.pagination.blockEnd", 1)
                .checkData("photoReviewList.pagination.page", 1)
                .checkData("photoReviewList.pagination.limit", 20)
                .checkData("photoReviewList.pagination.totalCount", 6)
                .checkData("photoReviewList.pagination.totalPage", 1)

                .checkData("surveySummary.highLevelSummaries[0].questionText", "사이즈")
                .checkData("surveySummary.highLevelSummaries[0].answerType", "TEXT")
                .checkData("surveySummary.highLevelSummaries[0].answerTextValue", "사이즈 응답 항목 1")
                .checkData("surveySummary.highLevelSummaries[0].answerTextPct", "100%")
                .checkData("surveySummary.highLevelSummaries[0].answerRatingValue", 0.0)
                .checkSize("surveySummary.lowLevelSummaries", 1)
                .checkData("surveySummary.lowLevelSummaries[0].questionText", "사이즈")
                .checkData("surveySummary.lowLevelSummaries[0].answers[0].answerType", "TEXT")
                .checkData("surveySummary.lowLevelSummaries[0].answers[0].answerTextValue", "사이즈 응답 항목 1")
                .checkData("surveySummary.lowLevelSummaries[0].answers[0].answerTextPct", "100%")
                .checkData("surveySummary.lowLevelSummaries[0].answers[0].answerRatingValue", 0.0)
                .checkData("surveySummary.lowLevelSummaries[0].answers[0].isMax", true)

                .checkSize("reviewListFilter.surveySearchFilters", 2)
                .checkData("reviewListFilter.surveySearchFilters[0].filterId",
                           setupResult.surveyQuestionCustomerSubjective.questionSeq!!.toInt())
                .checkData("reviewListFilter.surveySearchFilters[0].filterText", "키")
                .checkData("reviewListFilter.surveySearchFilters[0].filterType", "RANGE")
                .checkData("reviewListFilter.surveySearchFilters[0].rangeStart", 100)
                .checkData("reviewListFilter.surveySearchFilters[0].rangeEnd", 300)
                .checkData("reviewListFilter.surveySearchFilters[0].rangeStep", 5)
                .checkData("reviewListFilter.surveySearchFilters[0].rangeUnit", "cm")
                .checkSize("reviewListFilter.surveySearchFilters[0].values", 0)
                .checkData("reviewListFilter.surveySearchFilters[1].filterId",
                           setupResult.surveyQuestionCustomerObjective.questionSeq!!.toInt())
                .checkData("reviewListFilter.surveySearchFilters[1].filterText", "허리 사이즈")
                .checkData("reviewListFilter.surveySearchFilters[1].filterType", "LIST")
                .checkData("reviewListFilter.surveySearchFilters[1].rangeStart", 0)
                .checkData("reviewListFilter.surveySearchFilters[1].rangeEnd", 0)
                .checkData("reviewListFilter.surveySearchFilters[1].rangeStep", 0)
                .checkData("reviewListFilter.surveySearchFilters[1].rangeUnit", "")
                .checkSize("reviewListFilter.surveySearchFilters[1].values", 2)
                .checkData("reviewListFilter.surveySearchFilters[1].values[0].value", "30")
                .checkData("reviewListFilter.surveySearchFilters[1].values[1].value", "32")
                .andDo(
                        document(
                                "product-review-info-$API_VERSION_2_1",
                                requestHeaders(
                                        headerWithName(WmpHeaderKey.MID).description("MID")
                                ),
                                requestParameters(
                                        parameterWithName("limit").description("리턴 개수")
                                ),
                                pathParameters(
                                        parameterWithName("productNo").description("상품번호")
                                ),
                                reviewInfoTestUtil.reviewInfoResponseDocument(API_VERSION_2_1)
                        )
                )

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

                .checkData("satisfactionRate.satisfaction", 1.7)
                .checkData("satisfactionRate.rateItems[0].itemName", "5점")
                .checkData("satisfactionRate.rateItems[0].percentage", 0)
                .checkData("satisfactionRate.rateItems[1].itemName", "4점")
                .checkData("satisfactionRate.rateItems[1].percentage", 0)
                .checkData("satisfactionRate.rateItems[2].itemName", "3점")
                .checkData("satisfactionRate.rateItems[2].percentage", 34)
                .checkData("satisfactionRate.rateItems[3].itemName", "2점")
                .checkData("satisfactionRate.rateItems[3].percentage", 0)
                .checkData("satisfactionRate.rateItems[4].itemName", "1점")
                .checkData("satisfactionRate.rateItems[4].percentage", 66)

                .checkData("reviewList.reviewCount", 3)
                .checkSize("reviewList.reviews", 2)
                .checkData("reviewList.reviews[0].reviewSeq", setupResult.tbReviews[2].reviewSeq!!.toInt())
                .checkData("reviewList.reviews[1].reviewSeq", setupResult.tbReviews[1].reviewSeq!!.toInt())
                .checkData("reviewList.pagination.blockStart", 1)
                .checkData("reviewList.pagination.blockEnd", 2)
                .checkData("reviewList.pagination.page", 1)
                .checkData("reviewList.pagination.limit", 2)
                .checkData("reviewList.pagination.totalCount", 3)
                .checkData("reviewList.pagination.totalPage", 2)

                .checkData("photoReviewList.photoReviewCount", 6)
                .checkSize("photoReviewList.photoReviewImages", 6)
                .checkData("photoReviewList.photoReviewImages[0].mId", "MTM0NTg5NQ==")
                .checkData("photoReviewList.photoReviewImages[0].reviewSeq",
                           setupResult.tbReviews[2].reviewSeq!!.toInt())
                .checkData("photoReviewList.photoReviewImages[0].attachSeq",
                           setupResult.tbReviewAttachFiles[5].attachSeq!!.toInt())
                .checkData("photoReviewList.photoReviewImages[1].reviewSeq",
                           setupResult.tbReviews[2].reviewSeq!!.toInt())
                .checkData("photoReviewList.photoReviewImages[1].attachSeq",
                           setupResult.tbReviewAttachFiles[6].attachSeq!!.toInt())
                .checkData("photoReviewList.pagination.blockStart", 1)
                .checkData("photoReviewList.pagination.blockEnd", 1)
                .checkData("photoReviewList.pagination.page", 1)
                .checkData("photoReviewList.pagination.limit", 20)
                .checkData("photoReviewList.pagination.totalCount", 6)
                .checkData("photoReviewList.pagination.totalPage", 1)
    }

    @Test
    fun `v2_1 - 구매후기 전체 조회 - 구매후기 미노출일 경우 서베이 관련 정보가 미노출되어야 한다`() {
        val prodNo = 10001875.toBigInteger()
        val setupResult = reviewInfoTestUtil.setupReviewInfoTestData(prodNo)

        // 구매후기 미노출로 변경
        tbViewBasicProdInfoRepository.findAll().run {
            forEach {
                tbViewBasicProdInfoRepository.save(it.copy(reviewDisp = ReviewExposeFlag.UnExpose))
            }
        }

        mvc.perform(
                RestDocumentationRequestBuilders.get("$prefix/$API_VERSION_2_1/{productNo}/review/info", prodNo)
                        .headers(getHeaders.apply {
                            set(WmpHeaderKey.MID, "1111")
                        })
                        .param("limit", "10")
        )
                .andDo(MockMvcResultHandlers.print())
                .andExpect(MockMvcResultMatchers.status().isOk)
                .checkData("isExposeReview", false)
                .checkData("isExposeLegacyReview", false)
                .checkData("legacyReviewCount", 0)

                .checkData("satisfactionRate.satisfaction", 1.7)
                .checkData("satisfactionRate.rateItems[0].itemName", "5점")
                .checkData("satisfactionRate.rateItems[0].percentage", 0)
                .checkData("satisfactionRate.rateItems[1].itemName", "4점")
                .checkData("satisfactionRate.rateItems[1].percentage", 0)
                .checkData("satisfactionRate.rateItems[2].itemName", "3점")
                .checkData("satisfactionRate.rateItems[2].percentage", 34)
                .checkData("satisfactionRate.rateItems[3].itemName", "2점")
                .checkData("satisfactionRate.rateItems[3].percentage", 0)
                .checkData("satisfactionRate.rateItems[4].itemName", "1점")
                .checkData("satisfactionRate.rateItems[4].percentage", 66)

                .checkData("reviewList.reviewCount", 3)

                .checkSize("reviewList.reviews", 3)
                .checkData("reviewList.reviews[0].reviewSeq", setupResult.tbReviews[2].reviewSeq!!.toInt())
                .checkData("reviewList.reviews[0].productName", "양말")
                .checkData("reviewList.reviews[0].optionName", "양말 15")
                .checkData("reviewList.reviews[0].userName", "테스터")
                .checkData("reviewList.reviews[0].profileImageUri", "https://internal.example.com/profile/test.jpg")
                .checkData("reviewList.reviews[0].satisfaction", 3)
                .checkData("reviewList.reviews[0].reviewDate", "2019.11.19")
                .checkData("reviewList.reviews[0].badge.hasRealName", false)
                .checkData("reviewList.reviews[0].reviewContent", "")
                .checkData("reviewList.reviews[0].helpfulCount", 1)
                .checkSize("reviewList.reviews[0].reviewImages", 0)
                .checkData("reviewList.reviews[0].isBlind", false)
                .checkData("reviewList.reviews[0].isWithdraw", false)
                .checkData("reviewList.reviews[0].isMine", false)
                .checkData("reviewList.reviews[0].mId", "MTM0NTg5NQ==")
                .checkData("reviewList.reviews[0].isUnhelpful", false)
                .checkData("reviewList.reviews[0].isHelpful", false)
                .checkData("reviewList.reviews[0].isReported", false)
                .checkData("reviewList.reviews[0].isAdult", false)
                .checkSize("reviewList.reviews[0].surveyAnswers", 0)

                .checkData("reviewList.reviews[1].reviewSeq", setupResult.tbReviews[1].reviewSeq!!.toInt())
                .checkData("reviewList.reviews[1].isMine", false)

                .checkData("reviewList.reviews[2].reviewSeq", setupResult.tbReviews[0].reviewSeq!!.toInt())
                .checkData("reviewList.reviews[2].badge.userRanking", "top10")
                .checkData("reviewList.reviews[2].isMine", true)

                .checkData("reviewList.pagination.blockStart", 1)
                .checkData("reviewList.pagination.blockEnd", 1)
                .checkData("reviewList.pagination.page", 1)
                .checkData("reviewList.pagination.limit", 10)
                .checkData("reviewList.pagination.totalCount", 3)
                .checkData("reviewList.pagination.totalPage", 1)

                .checkData("photoReviewList.photoReviewCount", 0)
                .checkSize("photoReviewList.photoReviewImages", 0)

                .doesNotExist("photoReviewList.pagination")

                .checkSize("surveySummary.highLevelSummaries", 0)
                .checkSize("surveySummary.lowLevelSummaries", 0)
                .checkSize("reviewListFilter.surveySearchFilters", 0)
    }

    @Test
    fun `구매후기 작성창 - 헤더에 mId가 없으면 에러가 발생해야 한다`() {
        mvc.perform(MockMvcRequestBuilders.get("$prefix/{orderOptionNo}/writable", 64528))
                .andDo(MockMvcResultHandlers.print())
                .checkError(ResponseCode.REQUIRE_LOGIN)
    }

    @Test
    fun `구매후기 작성창 - 미수취 신고 응대여부 == 'N'이면 에러가 발생해야 한다`() {
        tbViewOrderShippingInfoRepository.save(getTbViewOrderShippingInfo.apply {
            unreceivedReplyYn = YnFlag.Const.N
        })
        tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo.apply {
            mId = 73742548
        })

        mvc.perform(MockMvcRequestBuilders.get("$prefix/{orderOptionNo}/writable", 64528)
                            .headers(getHeaders))
                .andDo(MockMvcResultHandlers.print())
                .checkError(ResponseCode.NOT_ALLOW_WRITE_PRODUCT)
    }

    @Test
    fun `구매후기 작성창 - 미수취 신고 응대여부 == null 이면 등록돼야 한다`() {
        val prodNo = 100017825.toBigInteger()

        tbViewOrderShippingInfoRepository.save(getTbViewOrderShippingInfo.apply {
            unreceivedReplyYn = null
        })
        tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo.apply {
            mId = 73742548
        })
        tbViewBasicProdInfoRepository.save(getTbViewBasicProdInfo.apply {
            this.prodNo = prodNo
        })

        mvc.perform(MockMvcRequestBuilders.get("$prefix/{orderOptionNo}/writable", 64528)
                            .headers(getHeaders))
                .andDo(MockMvcResultHandlers.print())
                .andExpect(MockMvcResultMatchers.status().isOk)
    }

    @Test
    fun `구매후기 작성창 - 미수취 신고 응대여부 == 'Y' 이면 등록돼야 한다`() {
        val prodNo = 100017825.toBigInteger()

        tbViewOrderShippingInfoRepository.save(getTbViewOrderShippingInfo.apply {
            unreceivedReplyYn = YnFlag.Const.Y
        })
        tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo.apply {
            mId = 73742548
        })
        tbViewBasicProdInfoRepository.save(getTbViewBasicProdInfo.apply {
            this.prodNo = prodNo
        })

        mvc.perform(MockMvcRequestBuilders.get("$prefix/{orderOptionNo}/writable", 64528)
                            .headers(getHeaders))
                .andDo(MockMvcResultHandlers.print())
                .andExpect(MockMvcResultMatchers.status().isOk)
    }

    @Test
    fun `구매후기 작성창 - 클레임 진행중 여부가 == 'Y'이면 에러가 발생해야 한다`() {
        tbViewOrderShippingInfoRepository.save(getTbViewOrderShippingInfo.apply {
            claimInProgressYn = YnFlag.Const.Y
        })
        tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo.apply {
            mId = 73742548
        })

        mvc.perform(MockMvcRequestBuilders.get("$prefix/{orderOptionNo}/writable", 64528)
                            .headers(getHeaders))
                .andDo(MockMvcResultHandlers.print())
                .checkError(ResponseCode.NOT_ALLOW_WRITE_PRODUCT)
    }

    @Test
    fun `구매후기 작성창 - 클레임 진행중 여부가 == 'N'이면 등록돼야 한다`() {
        val prodNo = 100017825.toBigInteger()

        tbViewOrderShippingInfoRepository.save(getTbViewOrderShippingInfo.apply {
            claimInProgressYn = YnFlag.Const.N
        })
        tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo.apply {
            mId = 73742548
        })
        tbViewBasicProdInfoRepository.save(getTbViewBasicProdInfo.apply {
            this.prodNo = prodNo
        })

        mvc.perform(MockMvcRequestBuilders.get("$prefix/{orderOptionNo}/writable", 64528)
                            .headers(getHeaders))
                .andDo(MockMvcResultHandlers.print())
                .andExpect(MockMvcResultMatchers.status().isOk)
    }

    @Test
    fun `구매후기 작성창 - (주문수량 - 클레임 수량이) 0보다 같거나 작으면 에러가 발생해야 한다`() {
        tbViewOrderShippingInfoRepository.save(getTbViewOrderShippingInfo.apply {
            orderOptQty = 1
            claimOptQty = 1
        })
        tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo.apply {
            mId = 73742548
        })

        mvc.perform(MockMvcRequestBuilders.get("$prefix/{orderOptionNo}/writable", 64528)
                            .headers(getHeaders))
                .andDo(MockMvcResultHandlers.print())
                .checkError(ResponseCode.NOT_ALLOW_WRITE_PRODUCT)
    }

    @Test
    fun `구매후기 작성창 - (주문수량 - 클레임 수량이) 0보다 크면 등록돼야 한다`() {
        val prodNo = 100017825.toBigInteger()

        tbViewOrderShippingInfoRepository.save(getTbViewOrderShippingInfo.apply {
            orderOptQty = 1
            claimOptQty = 0
        })
        tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo.apply {
            mId = 73742548
        })
        tbViewBasicProdInfoRepository.save(getTbViewBasicProdInfo.apply {
            this.prodNo = prodNo
        })

        mvc.perform(MockMvcRequestBuilders.get("$prefix/{orderOptionNo}/writable", 64528)
                            .headers(getHeaders))
                .andDo(MockMvcResultHandlers.print())
                .andExpect(MockMvcResultMatchers.status().isOk)
    }

    @Test
    fun `구매후기 작성창 - 탈퇴한 mId면 에러가 발생해야 한다 1`() {
        tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo.apply {
            mId = 73742548
            userStatus = UserStatus.WITHDRAW
        })

        mvc.perform(MockMvcRequestBuilders.get("$prefix/{orderOptionNo}/writable", 64528)
                            .headers(getHeaders))
                .andDo(MockMvcResultHandlers.print())
                .checkError(ResponseCode.INACTIVE_USER)
    }

    @Test
    fun `구매후기 작성창 - 탈퇴한 mId면 에러가 발생해야 한다 2`() {
        tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo.apply {
            mId = 73742548
            userStatus = UserStatus.WITHDRAW_DONE
        })

        mvc.perform(MockMvcRequestBuilders.get("$prefix/{orderOptionNo}/writable", 64528)
                            .headers(getHeaders))
                .andDo(MockMvcResultHandlers.print())
                .checkError(ResponseCode.INACTIVE_USER)
    }

    @Test
    fun `구매후기 작성창 - 없는 주문 상품 정보로 조회하면 에러가 발생해야 한다`() {
        tbViewOrderShippingInfoRepository.save(getTbViewOrderShippingInfo)
        tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo.apply {
            mId = 73742548
        })

        mvc.perform(MockMvcRequestBuilders.get("$prefix/{orderOptionNo}/writable", 1234)
                            .headers(getHeaders))
                .andDo(MockMvcResultHandlers.print())
                .checkError(ResponseCode.NOT_FOUND_REVIEW_PRODUCT)
    }

    @Test
    fun `구매후기 작성창 - 본인이 주문한 상품이 아니면 에러가 발생해야 한다`() {
        tbViewOrderShippingInfoRepository.save(getTbViewOrderShippingInfo)
        tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo.apply {
            mId = 1111
        })

        mvc.perform(MockMvcRequestBuilders.get("$prefix/{orderOptionNo}/writable", 64528)
                            .headers(getHeaders.apply {
                                set(WmpHeaderKey.MID, "1111")
                            }))
                .andDo(MockMvcResultHandlers.print())
                .checkError(ResponseCode.NOT_ORDERED_USER)
    }

    companion object {
        fun reviewWritableResponseDocument(version: String, isApp: Boolean = false): ResponseFieldsSnippet {
            val surveyAppPart = if (isApp) {
                listOf(
                        fieldWithPath("data.survey.messageInfo").description("메세지 정보")
                                .optional().version(version).isNew(true),
                        fieldWithPath("data.survey.messageInfo.productQuestionTitle").description("상품질문 제목")
                                .optional().version(version).isNew(true),
                        fieldWithPath("data.survey.messageInfo.customerQuestionTitle").description("고객질문 제목")
                                .optional().version(version).isNew(true)
                )
            } else {
                listOf()
            }

            val surveyPart = when (version) {
                API_VERSION_2_0 -> listOf()
                API_VERSION_2_1 -> listOf(
                        fieldWithPath("data.survey.productQuestions[]").description("상품정보 질문").version(version)
                                .isNew(true),
                        fieldWithPath("data.survey.productQuestions[].questionSeq").description("질문 시퀀스")
                                .version(version)
                                .isNew(true),
                        fieldWithPath("data.survey.productQuestions[].priority").description("질문 순서")
                                .version(version).isNew(true),
                        fieldWithPath("data.survey.productQuestions[].answerType").description("응답 유형. 별점: RATING, 선택: RADIO")
                                .version(version)
                                .isNew(true),
                        fieldWithPath("data.survey.productQuestions[].name").description("질문명").version(version)
                                .isNew(true),
                        fieldWithPath("data.survey.productQuestions[].attrs[]").description("질문 속성. RATING 인 경우 사용하지 않음")
                                .optional()
                                .version(version)
                                .isNew(true),
                        fieldWithPath("data.survey.productQuestions[].attrs[].attrSeq").description("질문 속성 시퀀스")
                                .optional()
                                .version(version)
                                .isNew(true),
                        fieldWithPath("data.survey.productQuestions[].attrs[].itemValue").description("응답 항목")
                                .optional()
                                .version(version)
                                .isNew(true),
                        fieldWithPath("data.survey.customerQuestions[]").description("고객정보 질문")
                                .optional()
                                .version(version)
                                .isNew(true),
                        fieldWithPath("data.survey.customerQuestions[].questionSeq").description("질문 시퀀스")
                                .optional()
                                .version(version)
                                .isNew(true),
                        fieldWithPath("data.survey.customerQuestions[].priority").description("질문 순서")
                                .optional().version(version).isNew(true),
                        fieldWithPath("data.survey.customerQuestions[].answerType").description("응답 유형. 입력: TEXT, 선택: SELECT")
                                .optional()
                                .version(version)
                                .isNew(true),
                        fieldWithPath("data.survey.customerQuestions[].name").description("질문명")
                                .optional()
                                .version(version)
                                .isNew(true),
                        fieldWithPath("data.survey.customerQuestions[].attrs[]").description("질문 속성 (객관식일 경우 사용)")
                                .optional().version(version).isNew(true),
                        fieldWithPath("data.survey.customerQuestions[].attrs[].attrSeq").description("질문 속성 시퀀스")
                                .optional().version(version).isNew(true),
                        fieldWithPath("data.survey.customerQuestions[].attrs[].itemValue").description("응답 항목. 응답 유형이 SELECT 인 경우")
                                .optional().version(version).isNew(true),
                        fieldWithPath("data.survey.customerQuestions[].attr").description("질문 속성 (주관식일 경우 사용)")
                                .optional().version(version).isNew(true),
                        fieldWithPath("data.survey.customerQuestions[].attr.attrSeq").description("질문 속성 시퀀스")
                                .optional().version(version).isNew(true),
                        fieldWithPath("data.survey.customerQuestions[].attr.itemUnit").description("단위. 응답 유형이 TEXT 인 경우")
                                .optional().version(version).isNew(true),
                        fieldWithPath("data.survey.customerQuestions[].attr.validRangeStart").description("유효 범위 시작값. 응답 유형이 TEXT 인 경우")
                                .optional().version(version).isNew(true),
                        fieldWithPath("data.survey.customerQuestions[].attr.validRangeEnd").description("유효 범위 종료값. 응답 유형이 TEXT 인 경우")
                                .optional().version(version).isNew(true),
                        *surveyAppPart.toTypedArray()
                )
                API_VERSION_3_0 -> listOf()
                else            -> fail()
            }

            val appPart = if (isApp) {
                listOf(
                        fieldWithPath("data.satisfactionMessage").description("상품만족도 메세지 (앱에서만 쓰임)"),
                        fieldWithPath("data.satisfactionScore[]").description("상품만족도 별점 메세지 (앱에서만 쓰임)"),
                        fieldWithPath("data.satisfactionScore[].text").description("노출 텍스트"),
                        fieldWithPath("data.satisfactionScore[].content").description("텍스트에 담긴 내용"),
                        fieldWithPath("data.contentTitleMessage").description("내용 제목 (앱에서만 쓰임)"),
                        fieldWithPath("data.contentDefaultMessage").description("내용 기본 메세지 (앱에서만 쓰임)"),
                        fieldWithPath("data.warning").description("작성시 유의사항 (앱에서만 쓰임)"),
                        fieldWithPath("data.warning.text").description("노출 텍스트"),
                        fieldWithPath("data.warning.content[]").description("텍스트에 담긴 내용")
                )
            } else {
                listOf()
            }

            return responseFields(
                    fieldWithPath("data.productOption.productNo").description("상품번호"),
                    fieldWithPath("data.productOption.productName").description("상품명"),
                    fieldWithPath("data.productOption.optionName").description("옵션명"),
                    fieldWithPath("data.productOption.thumbnailUri").description("섬네일 이미지 주소"),
                    fieldWithPath("data.isExposeReview").description("구매후기 노출 딜 여부"),
                    fieldWithPath("data.isBrandnewItemExperienceGroupTarget").description("신상체험단 상품 여부"),
                    *appPart.toTypedArray(),
                    *surveyPart.toTypedArray()
            )
        }

        fun reviewWriteRequestDocument(version: String): RequestFieldsSnippet {
            val surveyPart = when (version) {
                API_VERSION_2_0 -> listOf()
                API_VERSION_2_1 -> listOf(
                        fieldWithPath("surveyAnswers[]").description("서베이 응답값. 질문이 없을 경우, null로 전송.")
                                .optional().type(JsonFieldType.ARRAY).version(version).isNew(true),
                        fieldWithPath("surveyAnswers[].questionSeq").description("질문 시퀀스")
                                .optional().type(JsonFieldType.NUMBER).version(version).isNew(true),
                        fieldWithPath("surveyAnswers[].answer").description("응답 내용")
                                .optional().type(JsonFieldType.OBJECT).version(version).isNew(true),
                        fieldWithPath("surveyAnswers[].answer.chosenObjectiveAttrSeq").description("선택한 객관식 속성 시퀀스")
                                .optional().type(JsonFieldType.NUMBER).version(version).isNew(true),
                        fieldWithPath("surveyAnswers[].answer.ratingValue").description("별점 값")
                                .optional().type(JsonFieldType.NUMBER).version(version).isNew(true),
                        fieldWithPath("surveyAnswers[].answer.inputValue").description("주관식 입력 값")
                                .optional().type(JsonFieldType.NUMBER).version(version).isNew(true)
                )
                API_VERSION_3_0 -> listOf()
                else            -> fail()
            }

            return requestFields(
                    fieldWithPath("satisfaction").description("상품 만족도"),
                    fieldWithPath("content").description("리뷰 내용"),
                    fieldWithPath("imageAttachSeqList[]").description("첨부 이미지 시퀀스 목록"),
                    *surveyPart.toTypedArray()
            )
        }
    }

    @Test
    fun `구매후기 작성창 - 정상 조회`() {
        val prodNo = 100017825.toBigInteger()

        tbViewOrderShippingInfoRepository.save(getTbViewOrderShippingInfo)
        tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo.apply {
            mId = 73742548
        })
        tbViewBasicProdInfoRepository.save(getTbViewBasicProdInfo.apply {
            this.prodNo = prodNo
        })

        mvc.perform(
                RestDocumentationRequestBuilders.get("$prefix/{orderOptionNo}/writable", 64528)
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
                        document(
                                "product-review-writable-$API_VERSION_2_0",
                                requestHeaders(
                                        headerWithName(WmpHeaderKey.MID).description("MID")
                                ),
                                pathParameters(
                                        parameterWithName("orderOptionNo").description("주문옵션번호")
                                ),
                                reviewWritableResponseDocument(API_VERSION_2_0)
                        )
                )
    }

    @Test
    fun `v2_1 - 구매후기 작성창 - 정상 조회`() {
        val prodNo = 100017825.toBigInteger()
        val orderOptNo = tbViewOrderShippingInfoRepository.save(getTbViewOrderShippingInfo).orderOptNo
        tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo.apply {
            mId = 73742548
        })
        val cateCd = 4104849L
        tbViewBasicProdInfoRepository.save(getTbViewBasicProdInfo.apply {
            this.prodNo = prodNo
            this.dcateCd = cateCd
        })

        tbViewCategoryDivideRepository.save(getTbViewCategoryDivide.apply {
            dcateCd = 4104849
            lcateCd = 1100024
            mcateCd = 2100400
            scateCd = 3101949
            dcateNm = "스키니진"
            priority = 36
        })
        tbViewCategorySmallRepository.save(DefaultObjectCreator.getTbViewCategorySmall)
        tbViewCategoryMiddleRepository.save(DefaultObjectCreator.getTbViewCategoryMiddle)
        tbViewCategoryLargeRepository.save(DefaultObjectCreator.getTbViewCategoryLarge)

        // 상품 별점형
        tbSurveyQuestionRepository.save(
                getTbSurveyQuestion.apply {
                    typeCd = SurveyType.PRODUCT.code
                    inputTypeCd = SurveyInputType.RATING.code
                    name = "가격"
                    managedName = "가격"
                }
        ).also {
            tbSurveyQuestionCategoryMappingRepository.save(getTbSurveyQuestionCategoryMapping.apply {
                this.cateCd = cateCd
                this.questionSeq = it.questionSeq!!
                this.priority = 1
            })
        }
        // 상품 객관식
        tbSurveyQuestionRepository.save(
                getTbSurveyQuestion.apply {
                    typeCd = SurveyType.PRODUCT.code
                    inputTypeCd = SurveyInputType.OBJECTIVE.code
                    name = "사이즈"
                    managedName = "사이즈"
                }
        ).also {
            tbSurveyQuestionCategoryMappingRepository.save(getTbSurveyQuestionCategoryMapping.apply {
                this.cateCd = cateCd
                this.questionSeq = it.questionSeq!!
                this.priority = 2
            })
        }.let {
            tbSurveyQuestionAttrObjectiveRepository.saveAll(
                    listOf(
                            getTbSurveyQuestionAttrObjective.apply {
                                questionSeq = it.questionSeq!!
                                itemValue = "커요"
                            },
                            getTbSurveyQuestionAttrObjective.apply {
                                questionSeq = it.questionSeq!!
                                itemValue = "정사이즈에요"
                            },
                            getTbSurveyQuestionAttrObjective.apply {
                                questionSeq = it.questionSeq!!
                                itemValue = "작아요"
                            }
                    ))
        }

        // 내정보 질문 객관식
        tbSurveyQuestionRepository.save(
                getTbSurveyQuestion.apply {
                    typeCd = SurveyType.CUSTOMER.code
                    inputTypeCd = SurveyInputType.OBJECTIVE.code
                    name = "평소 사이즈"
                    managedName = "평소 사이즈"
                }
        ).also {
            tbSurveyQuestionCategoryMappingRepository.save(getTbSurveyQuestionCategoryMapping.apply {
                this.cateCd = cateCd
                this.questionSeq = it.questionSeq!!
                this.priority = 3
            })
        }.let {
            tbSurveyQuestionAttrObjectiveRepository.saveAll(
                    listOf(
                            getTbSurveyQuestionAttrObjective.apply {
                                questionSeq = it.questionSeq!!
                                itemValue = "44"
                            },
                            getTbSurveyQuestionAttrObjective.apply {
                                questionSeq = it.questionSeq!!
                                itemValue = "55"
                            },
                            getTbSurveyQuestionAttrObjective.apply {
                                questionSeq = it.questionSeq!!
                                itemValue = "66"
                            }
                    ))
        }

        // 내정보 질문 주관식
        tbSurveyQuestionRepository.save(
                getTbSurveyQuestion.apply {
                    questionSeq = 21L
                    typeCd = SurveyType.CUSTOMER.code
                    inputTypeCd = SurveyInputType.SUBJECTIVE.code
                    name = "키"
                    managedName = "키"
                }
        ).also {
            tbSurveyQuestionCategoryMappingRepository.save(getTbSurveyQuestionCategoryMapping.apply {
                this.cateCd = cateCd
                this.questionSeq = it.questionSeq!!
                this.priority = 4
            })
        }.let {
            tbSurveyQuestionAttrSubjectiveRepository.save(
                    getTbSurveyQuestionAttrSubjective.apply {
                        questionSeq = it.questionSeq!!
                        itemUnit = "Cm"
                        validRangeStart = 0
                        validRangeEnd = 300
                    }
            )
        }


        mvc.perform(
                RestDocumentationRequestBuilders.get("$prefix/$API_VERSION_2_1/{orderOptionNo}/writable", orderOptNo)
                        .headers(getHeaders)
        )
                .andDo(MockMvcResultHandlers.print())
                .andExpect(MockMvcResultMatchers.status().isOk)
                .checkData("productOption.productName", "[TEST]출고일미정 상품4")
                .checkData("productOption.optionName", "옵션명은 이것")
                .checkData("productOption.thumbnailUri",
                           "https://internal.example.com/wmp-product/5/782/100017825/100017825_small.jpg")
                .checkData("isExposeReview", true)
                .checkData("isBrandnewItemExperienceGroupTarget", false)
                .andDo(
                        document(
                                "product-review-writable-$API_VERSION_2_1",
                                requestHeaders(
                                        headerWithName(WmpHeaderKey.MID).description("MID")
                                ),
                                pathParameters(
                                        parameterWithName("orderOptionNo").description("주문옵션번호")
                                ),
                                reviewWritableResponseDocument(API_VERSION_2_1)
                        )
                )
    }

    @Test
    fun `구매후기 등록 - 헤더에 mId가 없으면 에러가 발생해야 한다`() {
        mvc.perform(MockMvcRequestBuilders.post("$prefix/{orderOptionNo}/review", 64528))
                .andDo(MockMvcResultHandlers.print())
                .checkError(ResponseCode.REQUIRE_LOGIN)
    }

    @Test
    fun `구매후기 등록 - 탈퇴한 mId면 에러가 발생해야 한다 1`() {
        tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo.apply {
            mId = 73742548
            userStatus = UserStatus.WITHDRAW
        })

        mvc.perform(MockMvcRequestBuilders.post("$prefix/{orderOptionNo}/review", 64528)
                            .headers(getHeaders)
                            .content(objectMapper.writeValueAsString(getReviewRequest))
                            .contentType(MediaType.APPLICATION_JSON))
                .andDo(MockMvcResultHandlers.print())
                .checkError(ResponseCode.INACTIVE_USER)
    }

    @Test
    fun `구매후기 등록 - 탈퇴한 mId면 에러가 발생해야 한다 2`() {
        tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo.apply {
            mId = 73742548
            userStatus = UserStatus.WITHDRAW_DONE
        })

        mvc.perform(MockMvcRequestBuilders.post("$prefix/{orderOptionNo}/review", 64528)
                            .headers(getHeaders)
                            .content(objectMapper.writeValueAsString(getReviewRequest))
                            .contentType(MediaType.APPLICATION_JSON))
                .andDo(MockMvcResultHandlers.print())
                .checkError(ResponseCode.INACTIVE_USER)
    }

    @Test
    fun `구매후기 등록 - 미수취 신고 응대여부 == 'N'이면 에러가 발생해야 한다`() {
        tbViewOrderShippingInfoRepository.save(getTbViewOrderShippingInfo.apply {
            unreceivedReplyYn = YnFlag.Const.N
        })
        tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo.apply {
            mId = 73742548
        })

        mvc.perform(MockMvcRequestBuilders.post("$prefix/{orderOptionNo}/review", 64528)
                            .headers(getHeaders)
                            .content(objectMapper.writeValueAsString(getReviewRequest))
                            .contentType(MediaType.APPLICATION_JSON))
                .andDo(MockMvcResultHandlers.print())
                .checkError(ResponseCode.NOT_ALLOW_WRITE_PRODUCT)
    }

    @Test
    fun `구매후기 등록 - 미수취 신고 응대여부 == null 이면 등록돼야 한다`() {
        val prodNo = 100017825.toBigInteger()

        tbViewOrderShippingInfoRepository.save(getTbViewOrderShippingInfo.apply {
            unreceivedReplyYn = null
        })
        tbViewBasicProdInfoRepository.save(getTbViewBasicProdInfo.apply {
            this.prodNo = prodNo
        })
        tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo.apply {
            mId = 73742548
        })

        mvc.perform(MockMvcRequestBuilders.post("$prefix/{orderOptionNo}/review", 64528)
                            .headers(getHeaders)
                            .content(objectMapper.writeValueAsString(getReviewRequest.copy(
                                    imageAttachSeqList = listOf()
                            )))
                            .contentType(MediaType.APPLICATION_JSON))
                .andDo(MockMvcResultHandlers.print())
                .checkData("isSuccess", true)
    }

    @Test
    fun `구매후기 등록 - 미수취 신고 응대여부 == 'Y' 이면 등록돼야 한다`() {
        val prodNo = 100017825.toBigInteger()

        tbViewBasicProdInfoRepository.save(getTbViewBasicProdInfo.apply {
            this.prodNo = prodNo
        })
        tbViewOrderShippingInfoRepository.save(getTbViewOrderShippingInfo.apply {
            unreceivedReplyYn = YnFlag.Const.Y
        })
        tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo.apply {
            mId = 73742548
        })

        mvc.perform(MockMvcRequestBuilders.post("$prefix/{orderOptionNo}/review", 64528)
                            .headers(getHeaders)
                            .content(objectMapper.writeValueAsString(getReviewRequest.copy(
                                    imageAttachSeqList = listOf()
                            )))
                            .contentType(MediaType.APPLICATION_JSON))
                .andDo(MockMvcResultHandlers.print())
                .checkData("isSuccess", true)
    }

    @Test
    fun `구매후기 등록 - 클레임 진행중 여부가 == 'Y'이면 에러가 발생해야 한다`() {
        tbViewOrderShippingInfoRepository.save(getTbViewOrderShippingInfo.apply {
            claimInProgressYn = YnFlag.Const.Y
        })
        tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo.apply {
            mId = 73742548
        })

        mvc.perform(MockMvcRequestBuilders.post("$prefix/{orderOptionNo}/review", 64528)
                            .headers(getHeaders)
                            .content(objectMapper.writeValueAsString(getReviewRequest))
                            .contentType(MediaType.APPLICATION_JSON))
                .andDo(MockMvcResultHandlers.print())
                .checkError(ResponseCode.NOT_ALLOW_WRITE_PRODUCT)
    }

    @Test
    fun `구매후기 등록 - 클레임 진행중 여부가 == 'N'이면 등록돼야 한다`() {
        val prodNo = 100017825.toBigInteger()

        tbViewBasicProdInfoRepository.save(getTbViewBasicProdInfo.apply {
            this.prodNo = prodNo
        })
        tbViewOrderShippingInfoRepository.save(getTbViewOrderShippingInfo.apply {
            claimInProgressYn = YnFlag.Const.N
        })
        tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo.apply {
            mId = 73742548
        })

        mvc.perform(MockMvcRequestBuilders.post("$prefix/{orderOptionNo}/review", 64528)
                            .headers(getHeaders)
                            .content(objectMapper.writeValueAsString(getReviewRequest.copy(
                                    imageAttachSeqList = listOf()
                            )))
                            .contentType(MediaType.APPLICATION_JSON))
                .andDo(MockMvcResultHandlers.print())
                .checkData("isSuccess", true)
    }

    @Test
    fun `구매후기 등록 - (주문수량 - 클레임 수량이) 0보다 같거나 작으면 에러가 발생해야 한다`() {
        tbViewOrderShippingInfoRepository.save(getTbViewOrderShippingInfo.apply {
            orderOptQty = 1
            claimOptQty = 1
        })
        tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo.apply {
            mId = 73742548
        })

        mvc.perform(MockMvcRequestBuilders.post("$prefix/{orderOptionNo}/review", 64528)
                            .headers(getHeaders)
                            .content(objectMapper.writeValueAsString(getReviewRequest.copy(
                                    imageAttachSeqList = listOf()
                            )))
                            .contentType(MediaType.APPLICATION_JSON))
                .andDo(MockMvcResultHandlers.print())
                .checkError(ResponseCode.NOT_ALLOW_WRITE_PRODUCT)
    }

    @Test
    fun `구매후기 등록 - (주문수량 - 클레임 수량이) 0보다 크면 등록돼야 한다`() {
        val prodNo = 100017825.toBigInteger()

        tbViewBasicProdInfoRepository.save(getTbViewBasicProdInfo.apply {
            this.prodNo = prodNo
        })
        tbViewOrderShippingInfoRepository.save(getTbViewOrderShippingInfo.apply {
            orderOptQty = 1
            claimOptQty = 0
        })
        tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo.apply {
            mId = 73742548
        })

        mvc.perform(MockMvcRequestBuilders.post("$prefix/{orderOptionNo}/review", 64528)
                            .headers(getHeaders)
                            .content(objectMapper.writeValueAsString(getReviewRequest.copy(
                                    imageAttachSeqList = listOf()
                            )))
                            .contentType(MediaType.APPLICATION_JSON))
                .andDo(MockMvcResultHandlers.print())
                .checkData("isSuccess", true)
    }

    @Test
    fun `구매후기 등록 - 이미 작성한 리뷰가 있으면 에러가 발생해야 한다`() {
        val tbReview = tbReviewRepository.save(getTbReview)

        tbViewOrderShippingInfoRepository.save(getTbViewOrderShippingInfo.apply {
            orderOptNo = tbReview.orderOptNo!!
            orderMId = 1111
        })
        tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo.apply {
            mId = 1111
        })

        mvc.perform(MockMvcRequestBuilders.post("$prefix/{orderOptionNo}/review", tbReview.orderOptNo)
                            .headers(getHeaders.apply {
                                set(WmpHeaderKey.MID, "1111")
                            })
                            .content(objectMapper.writeValueAsString(getReviewRequest))
                            .contentType(MediaType.APPLICATION_JSON))
                .checkError(ResponseCode.HAVE_WRITTEN_REVIEW)
    }

    @Test
    fun `구매후기 등록 - 구매후기 작성 제한 딜인데 내용이 있으면 에러가 발생해야 한다`() {
        val prodNo = 12345.toBigInteger()

        tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo.apply {
            mId = 1111
        })

        tbViewOrderShippingInfoRepository.save(getTbViewOrderShippingInfo.apply {
            this.orderNo = 1234.toBigInteger()
            this.prodNo = prodNo
            this.optNo = 123456.toBigInteger()
            this.orderMId = 1111
        })

        tbViewBasicProdInfoRepository.save(getTbViewBasicProdInfo.apply {
            this.prodNo = prodNo
            this.reviewDisp = ReviewExposeFlag.UnExpose
        })

        mvc.perform(MockMvcRequestBuilders.post("$prefix/{orderOptionNo}/review", 64528)
                            .headers(getHeaders.apply {
                                set(WmpHeaderKey.MID, "1111")
                            })
                            .content(objectMapper.writeValueAsString(getReviewRequest.apply {
                                imageAttachSeqList = listOf()
                            }))
                            .contentType(MediaType.APPLICATION_JSON))
                .checkError(ResponseCode.CAN_NOT_WRITABLE_PRODUCT)
    }

    @Test
    fun `구매후기 등록 - 구매후기 작성 제한 딜인데 이미지가 있으면 에러가 발생해야 한다`() {
        val prodNo = 12345.toBigInteger()

        tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo.apply {
            mId = 1111
        })

        tbViewOrderShippingInfoRepository.save(getTbViewOrderShippingInfo.apply {
            this.orderNo = 1234.toBigInteger()
            this.prodNo = prodNo
            this.optNo = 123456.toBigInteger()
            this.orderMId = 1111
        })

        tbViewBasicProdInfoRepository.save(getTbViewBasicProdInfo.apply {
            this.prodNo = prodNo
            this.reviewDisp = ReviewExposeFlag.UnExpose
        })

        mvc.perform(MockMvcRequestBuilders.post("$prefix/{orderOptionNo}/review", 64528)
                            .headers(getHeaders.apply {
                                set(WmpHeaderKey.MID, "1111")
                            })
                            .content(objectMapper.writeValueAsString(getReviewRequest.copy(
                                    content = ""
                            )))
                            .contentType(MediaType.APPLICATION_JSON))
                .checkError(ResponseCode.CAN_NOT_WRITABLE_PRODUCT)
    }

    @Test
    fun `구매후기 등록 - 구매후기 작성 제한 딜에 상품만족도만 있으면 등록돼야 한다`() {
        val prodNo = 12345.toBigInteger()

        tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo.apply {
            mId = 1111
        })

        tbViewBasicProdInfoRepository.save(getTbViewBasicProdInfo.apply {
            this.prodNo = prodNo
            this.reviewDisp = ReviewExposeFlag.UnExpose
        })

        tbViewOrderShippingInfoRepository.save(getTbViewOrderShippingInfo.apply {
            this.orderNo = 1234.toBigInteger()
            this.prodNo = prodNo
            this.optNo = 123456.toBigInteger()
            this.orderMId = 1111
        })

        mvc.perform(MockMvcRequestBuilders.post("$prefix/{orderOptionNo}/review", 64528)
                            .headers(getHeaders.apply {
                                set(WmpHeaderKey.MID, "1111")
                            })
                            .content(objectMapper.writeValueAsString(mapOf(Pair("satisfaction", 4),
                                                                           Pair("content", ""),
                                                                           Pair("imageAttachSeqList", listOf<Int>()))))
                            .contentType(MediaType.APPLICATION_JSON))
                .checkData("isSuccess", true)
    }

    @Test
    fun `구매후기 등록 - 평점이 없거나 1 ~ 5를 벗어나면 에러가 발생해야 한다`() {
        val prodNo = 12345.toBigInteger()

        tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo.apply {
            mId = 1111
        })

        tbViewOrderShippingInfoRepository.save(getTbViewOrderShippingInfo.apply {
            this.orderNo = 1234.toBigInteger()
            this.prodNo = prodNo
            this.optNo = 123456.toBigInteger()
            this.orderMId = 1111
        })

        tbViewBasicProdInfoRepository.save(getTbViewBasicProdInfo.apply {
            this.prodNo = prodNo
        })

        val imageAttachSeqs = listOf(
                tbReviewAttachFileRepository.save(getTbReviewAttachFile).attachSeq!!,
                tbReviewAttachFileRepository.save(getTbReviewAttachFile).attachSeq!!
        )

        mvc.perform(MockMvcRequestBuilders.post("$prefix/{orderOptionNo}/review", 64528)
                            .headers(getHeaders.apply {
                                set(WmpHeaderKey.MID, "1111")
                            })
                            .content(objectMapper.writeValueAsString(getReviewRequest.copy(
                                    satisfaction = null,
                                    imageAttachSeqList = imageAttachSeqs
                            )))
                            .contentType(MediaType.APPLICATION_JSON))
                .checkError(ResponseCode.NEED_REVIEW_SATISFACTION)

        mvc.perform(MockMvcRequestBuilders.post("$prefix/{orderOptionNo}/review", 64528)
                            .headers(getHeaders.apply {
                                set(WmpHeaderKey.MID, "1111")
                            })
                            .content(objectMapper.writeValueAsString(getReviewRequest.copy(
                                    satisfaction = 0,
                                    imageAttachSeqList = imageAttachSeqs
                            )))
                            .contentType(MediaType.APPLICATION_JSON))
                .checkError(ResponseCode.NOT_VALID_REVIEW_SATISFACTION)

        mvc.perform(MockMvcRequestBuilders.post("$prefix/{orderOptionNo}/review", 64528)
                            .headers(getHeaders.apply {
                                set(WmpHeaderKey.MID, "1111")
                            })
                            .content(objectMapper.writeValueAsString(getReviewRequest.copy(
                                    satisfaction = 6,
                                    imageAttachSeqList = imageAttachSeqs
                            )))
                            .contentType(MediaType.APPLICATION_JSON))
                .checkError(ResponseCode.NOT_VALID_REVIEW_SATISFACTION)
    }

    @Test
    fun `구매후기 등록 - trim 후 내용의 길이가 10 ~ 65000 글자를 벗어나면 에러가 발생해야 한다`() {
        tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo.apply {
            mId = 1111
        })

        tbViewOrderShippingInfoRepository.save(getTbViewOrderShippingInfo.apply {
            orderNo = 1234.toBigInteger()
            prodNo = 12345.toBigInteger()
            optNo = 123456.toBigInteger()
            orderMId = 1111
        })

        tbViewBasicProdInfoRepository.save(getTbViewBasicProdInfo.apply {
            prodNo = 12345.toBigInteger()
        })

        val content = "12345"

        // 9글자
        mvc.perform(MockMvcRequestBuilders.post("$prefix/{orderOptionNo}/review", 64528)
                            .headers(getHeaders.apply {
                                set(WmpHeaderKey.MID, "1111")
                            })
                            .content(objectMapper.writeValueAsString(getReviewRequest.copy(
                                    content = "  1234$content   "
                            )))
                            .contentType(MediaType.APPLICATION_JSON))
                .checkError(ResponseCode.NOT_VALID_REVIEW_LENGTH)

        // 65001글자
        mvc.perform(MockMvcRequestBuilders.post("$prefix/{orderOptionNo}/review", 64528)
                            .headers(getHeaders.apply {
                                set(WmpHeaderKey.MID, "1111")
                            })
                            .content(objectMapper.writeValueAsString(getReviewRequest.copy(
                                    content = "a${content.repeat(13000)}"
                            )))
                            .contentType(MediaType.APPLICATION_JSON))
                .checkError(ResponseCode.NOT_VALID_REVIEW_LENGTH)

        mvc.perform(MockMvcRequestBuilders.post("$prefix/{orderOptionNo}/review", 64528)
                            .headers(getHeaders.apply {
                                set(WmpHeaderKey.MID, "1111")
                            })
                            .content(objectMapper.writeValueAsString(getReviewRequest.copy(
                                    content = "12345$content",
                                    imageAttachSeqList = listOf()
                            )))
                            .contentType(MediaType.APPLICATION_JSON))
                .andExpect(MockMvcResultMatchers.status().isOk)
                .andDo(MockMvcResultHandlers.print())
    }

    @Test
    fun `구매후기 등록 - 해당 주문이 없으면 에러가 발생해야 한다`() {
        tbViewOrderShippingInfoRepository.save(getTbViewOrderShippingInfo.apply {
            orderNo = 1111.toBigInteger()
            prodNo = 10001875.toBigInteger()
            optNo = 403778341.toBigInteger()
        })
        tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo.apply {
            mId = 1111
        })

        mvc.perform(MockMvcRequestBuilders.post("$prefix/{orderOptionNo}/review", 1234)
                            .headers(getHeaders.apply {
                                set(WmpHeaderKey.MID, "1111")
                            })
                            .content(objectMapper.writeValueAsString(getReviewRequest))
                            .contentType(MediaType.APPLICATION_JSON))
                .checkError(ResponseCode.NOT_FOUND_REVIEW_PRODUCT)
    }

    @Test
    fun `구매후기 등록 - 업로드 안된 이미지를 등록하면 에러가 발생해야 한다`() {
        val prodNo = 10001875.toBigInteger()

        tbViewOrderShippingInfoRepository.save(getTbViewOrderShippingInfo.apply {
            this.orderNo = 1111.toBigInteger()
            this.prodNo = prodNo
            this.optNo = 403778341.toBigInteger()
            this.orderMId = 1111
        })

        tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo.apply {
            mId = 1111
        })
        tbViewBasicProdInfoRepository.save(getTbViewBasicProdInfo.apply {
            this.prodNo = prodNo
        })

        mvc.perform(MockMvcRequestBuilders.post("$prefix/{orderOptionNo}/review", 64528)
                            .headers(getHeaders.apply {
                                set(WmpHeaderKey.MID, "1111")
                                set(WmpHeaderKey.USER_AGENT_TYPE, "PC")
                            })
                            .content(objectMapper.writeValueAsString(getReviewRequest.copy(
                                    satisfaction = 4
                            )))
                            .contentType(MediaType.APPLICATION_JSON))
                .checkError(ResponseCode.IMAGES_REGISTERED_IN_OTHER_REVIEWS)
    }

    @Test
    fun `구매후기 등록 - 조건에 이상이 없으면 성공해야 한다`() {
        val prodNo = 10001875.toBigInteger()

        tbViewBasicProdInfoRepository.save(getTbViewBasicProdInfo.apply {
            this.prodNo = prodNo
        })

        tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo.apply {
            mId = 1111
        })

        tbViewOrderShippingInfoRepository.save(getTbViewOrderShippingInfo.apply {
            this.orderNo = 1111.toBigInteger()
            this.prodNo = prodNo
            this.optNo = 403778341.toBigInteger()
            this.orderMId = 1111
        })

        val imageAttachSeqs = mutableListOf<BigInteger>().apply {
            add(tbReviewAttachFileRepository.save(getTbReviewAttachFile).attachSeq!!)
            add(tbReviewAttachFileRepository.save(getTbReviewAttachFile).attachSeq!!)
        }

        mvc.perform(
                RestDocumentationRequestBuilders.post("$prefix/{orderOptionNo}/review", 64528)
                        .headers(getHeaders.apply {
                            set(WmpHeaderKey.MID, "1111")
                            set(WmpHeaderKey.USER_AGENT_TYPE, "MWEB")
                        })
                        .content(objectMapper.writeValueAsString(getReviewRequest.copy(
                                satisfaction = 4,
                                imageAttachSeqList = imageAttachSeqs
                        )))
                        .contentType(MediaType.APPLICATION_JSON)
        )
                .andDo(MockMvcResultHandlers.print())
                .andExpect(MockMvcResultMatchers.status().isOk)
                .checkData("isSuccess", true)
                .andDo(
                        document(
                                "product-review-write-$API_VERSION_2_0",
                                requestHeaders(
                                        headerWithName(WmpHeaderKey.MID).description("MID"),
                                        headerWithName(WmpHeaderKey.USER_AGENT_TYPE).description("유저 에이전트 유형")
                                ),
                                pathParameters(
                                        parameterWithName("orderOptionNo").description("주문옵션번호")
                                ),
                                reviewWriteRequestDocument(API_VERSION_2_0),
                                responseFields(
                                        fieldWithPath("data.isSuccess").description("등록 성공 여부")
                                )
                        )
                )

        tbUserRepository.findByMId(1111)!!.also {
            assertEquals("mor*****", it.nickname)
            assertEquals("", it.profileImageUri)
            assertEquals(YnFlag.Const.N, it.exposeNameYn)
            assertEquals(0, it.helpfulCount)
            assertEquals(1, it.reviewCount)
            assertEquals(60.9F, it.reviewScore)
            assertEquals(0F, it.feedbackScore)
            assertEquals(60.9F, it.totalScore)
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
            assertEquals(60.9F, it.score)

            tbReviewAttachFileRepository.findByReviewSeqOrderByAttachSeq(it.reviewSeq!!).also { attachFiles ->
                assertEquals(imageAttachSeqs[0], attachFiles[0].attachSeq)
                assertEquals(imageAttachSeqs[1], attachFiles[1].attachSeq)
            }
        }
    }

    @Test
    fun `v2_1 - 구매후기 등록`() {
        val prodNo = 10001875.toBigInteger()
        val cateCd = 4104849L

        tbViewBasicProdInfoRepository.save(getTbViewBasicProdInfo.apply {
            this.prodNo = prodNo
            this.dcateCd = cateCd
        })

        tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo.apply {
            mId = 1111
        })

        val orderOptNo = tbViewOrderShippingInfoRepository.save(getTbViewOrderShippingInfo.apply {
            this.orderNo = 1111.toBigInteger()
            this.prodNo = prodNo
            this.optNo = 403778341.toBigInteger()
            this.orderMId = 1111
        }).orderOptNo

        val imageAttachSeqs = mutableListOf<BigInteger>().apply {
            add(tbReviewAttachFileRepository.save(getTbReviewAttachFile).attachSeq!!)
            add(tbReviewAttachFileRepository.save(getTbReviewAttachFile).attachSeq!!)
        }

        val surveyAnswers = mutableListOf<SurveyAnswerDataForSave>()

        tbViewCategoryDivideRepository.save(getTbViewCategoryDivide.apply {
            dcateCd = 4104849
            lcateCd = 1100024
            mcateCd = 2100400
            scateCd = 3101949
            dcateNm = "스키니진"
            priority = 36
        })
        tbViewCategorySmallRepository.save(DefaultObjectCreator.getTbViewCategorySmall)
        tbViewCategoryMiddleRepository.save(DefaultObjectCreator.getTbViewCategoryMiddle)
        tbViewCategoryLargeRepository.save(DefaultObjectCreator.getTbViewCategoryLarge)

        // 상품 별점형
        tbSurveyQuestionRepository.save(
                getTbSurveyQuestion.apply {
                    typeCd = SurveyType.PRODUCT.code
                    inputTypeCd = SurveyInputType.RATING.code
                    name = "가격"
                    managedName = "가격"
                }
        ).also {
            tbSurveyQuestionCategoryMappingRepository.save(getTbSurveyQuestionCategoryMapping.apply {
                this.cateCd = cateCd
                this.questionSeq = it.questionSeq!!
                this.priority = 1
            })
        }.also {
            surveyAnswers.add(SurveyAnswerDataForSave(
                    questionSeq = it.questionSeq!!,
                    answer = SurveyAnswerData(
                            chosenObjectiveAttrSeq = null,
                            inputValue = null,
                            ratingValue = 3
                    )
            ))
        }

        // 상품 객관식
        tbSurveyQuestionRepository.save(
                getTbSurveyQuestion.apply {
                    typeCd = SurveyType.PRODUCT.code
                    inputTypeCd = SurveyInputType.OBJECTIVE.code
                    name = "사이즈"
                    managedName = "사이즈"
                }
        ).also {
            tbSurveyQuestionCategoryMappingRepository.save(getTbSurveyQuestionCategoryMapping.apply {
                this.cateCd = cateCd
                this.questionSeq = it.questionSeq!!
                this.priority = 2
            })
        }.let {
            tbSurveyQuestionAttrObjectiveRepository.saveAll(
                    listOf(
                            getTbSurveyQuestionAttrObjective.apply {
                                questionSeq = it.questionSeq!!
                                itemValue = "커요"
                            },
                            getTbSurveyQuestionAttrObjective.apply {
                                questionSeq = it.questionSeq!!
                                itemValue = "정사이즈에요"
                            },
                            getTbSurveyQuestionAttrObjective.apply {
                                questionSeq = it.questionSeq!!
                                itemValue = "작아요"
                            }
                    ))
        }.also { attr ->
            surveyAnswers.add(SurveyAnswerDataForSave(
                    questionSeq = attr[0].questionSeq,
                    answer = SurveyAnswerData(
                            chosenObjectiveAttrSeq = attr[0].attrSeq,
                            inputValue = null,
                            ratingValue = null
                    )
            ))
        }

        // 내정보 질문 객관식
        tbSurveyQuestionRepository.save(
                getTbSurveyQuestion.apply {
                    typeCd = SurveyType.CUSTOMER.code
                    inputTypeCd = SurveyInputType.OBJECTIVE.code
                    name = "평소 사이즈"
                    managedName = "평소 사이즈"
                }
        ).also {
            tbSurveyQuestionCategoryMappingRepository.save(getTbSurveyQuestionCategoryMapping.apply {
                this.cateCd = cateCd
                this.questionSeq = it.questionSeq!!
                this.priority = 3
            })
        }.let {
            tbSurveyQuestionAttrObjectiveRepository.saveAll(
                    listOf(
                            getTbSurveyQuestionAttrObjective.apply {
                                questionSeq = it.questionSeq!!
                                itemValue = "44"
                            },
                            getTbSurveyQuestionAttrObjective.apply {
                                questionSeq = it.questionSeq!!
                                itemValue = "55"
                            },
                            getTbSurveyQuestionAttrObjective.apply {
                                questionSeq = it.questionSeq!!
                                itemValue = "66"
                            }
                    ))
        }.also { attr ->
            surveyAnswers.add(SurveyAnswerDataForSave(
                    questionSeq = attr[0].questionSeq,
                    answer = SurveyAnswerData(
                            chosenObjectiveAttrSeq = attr[0].attrSeq,
                            inputValue = null,
                            ratingValue = null
                    )
            ))
        }

        // 내정보 질문 주관식
        tbSurveyQuestionRepository.save(
                getTbSurveyQuestion.apply {
                    questionSeq = 21L
                    typeCd = SurveyType.CUSTOMER.code
                    inputTypeCd = SurveyInputType.SUBJECTIVE.code
                    name = "키"
                    managedName = "키"
                }
        ).also {
            tbSurveyQuestionCategoryMappingRepository.save(getTbSurveyQuestionCategoryMapping.apply {
                this.cateCd = cateCd
                this.questionSeq = it.questionSeq!!
                this.priority = 4
            })
        }.let {
            tbSurveyQuestionAttrSubjectiveRepository.save(
                    getTbSurveyQuestionAttrSubjective.apply {
                        questionSeq = it.questionSeq!!
                        itemUnit = "Cm"
                        validRangeStart = 0
                        validRangeEnd = 300
                    }
            )
        }.also { attr ->
            surveyAnswers.add(SurveyAnswerDataForSave(
                    questionSeq = attr.questionSeq,
                    answer = SurveyAnswerData(
                            chosenObjectiveAttrSeq = null,
                            inputValue = 160,
                            ratingValue = null
                    )
            ))
        }

        mvc.perform(
                RestDocumentationRequestBuilders.post("$prefix/$API_VERSION_2_1/{orderOptionNo}/review", orderOptNo)
                        .headers(getHeaders.apply {
                            set(WmpHeaderKey.MID, "1111")
                            set(WmpHeaderKey.USER_AGENT_TYPE, "MWEB")
                        })
                        .content(objectMapper.writeValueAsString(getReviewRequestSurveyAnswer.copy(
                                satisfaction = 4,
                                imageAttachSeqList = imageAttachSeqs,
                                surveyAnswers = surveyAnswers
                        )))
                        .contentType(MediaType.APPLICATION_JSON)
        )
                .andDo(MockMvcResultHandlers.print())
                .andExpect(MockMvcResultMatchers.status().isOk)
                .checkData("isSuccess", true)
                .andDo(
                        document(
                                "product-review-write-$API_VERSION_2_1",
                                requestHeaders(
                                        headerWithName(WmpHeaderKey.MID).description("MID"),
                                        headerWithName(WmpHeaderKey.USER_AGENT_TYPE).description("유저 에이전트 유형")
                                ),
                                pathParameters(
                                        parameterWithName("orderOptionNo").description("주문옵션번호")
                                ),
                                reviewWriteRequestDocument(API_VERSION_2_1),
                                responseFields(
                                        fieldWithPath("data.isSuccess").description("등록 성공 여부")
                                )
                        )
                )

        tbUserRepository.findByMId(1111)!!.also {
            assertEquals("mor*****", it.nickname)
            assertEquals("", it.profileImageUri)
            assertEquals(YnFlag.Const.N, it.exposeNameYn)
            assertEquals(0, it.helpfulCount)
            assertEquals(1, it.reviewCount)
            assertEquals(64.9F, it.reviewScore)
            assertEquals(0F, it.feedbackScore)
            assertEquals(64.9F, it.totalScore)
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
            assertEquals(64.9F, it.score)

            tbReviewAttachFileRepository.findByReviewSeqOrderByAttachSeq(it.reviewSeq!!).also { attachFiles ->
                assertEquals(imageAttachSeqs[0], attachFiles[0].attachSeq)
                assertEquals(imageAttachSeqs[1], attachFiles[1].attachSeq)
            }
        }
    }

    @Test
    fun `구매후기 등록 - 이미지는 후기 등록에 입력된 순서대로 sort_no가 부여되어야 한다`() {
        val prodNo = 10001875.toBigInteger()

        tbViewBasicProdInfoRepository.save(getTbViewBasicProdInfo.apply {
            this.prodNo = prodNo
        })
        tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo.apply {
            mId = 1111
        })

        tbViewOrderShippingInfoRepository.save(getTbViewOrderShippingInfo.apply {
            this.orderNo = 1111.toBigInteger()
            this.prodNo = 10001875.toBigInteger()
            this.optNo = 403778341.toBigInteger()
            this.orderMId = 1111
        })

        val imageAttachSeqs = mutableListOf<BigInteger>().apply {
            add(tbReviewAttachFileRepository.save(getTbReviewAttachFile).attachSeq!!)
            add(tbReviewAttachFileRepository.save(getTbReviewAttachFile).attachSeq!!)
            add(tbReviewAttachFileRepository.save(getTbReviewAttachFile).attachSeq!!)
            add(tbReviewAttachFileRepository.save(getTbReviewAttachFile).attachSeq!!)
            add(tbReviewAttachFileRepository.save(getTbReviewAttachFile).attachSeq!!)
        }

        mvc.perform(MockMvcRequestBuilders.post("$prefix/{orderOptionNo}/review", 64528)
                            .headers(getHeaders.apply {
                                set(WmpHeaderKey.MID, "1111")
                                set(WmpHeaderKey.USER_AGENT_TYPE, "PC")
                            })
                            .content(objectMapper.writeValueAsString(getReviewRequest.copy(
                                    satisfaction = 4,
                                    imageAttachSeqList = mutableListOf<BigInteger>().apply {
                                        add(imageAttachSeqs[4])
                                        add(imageAttachSeqs[1])
                                        add(imageAttachSeqs[0])
                                        add(imageAttachSeqs[2])
                                        add(imageAttachSeqs[3])
                                    }
                            )))
                            .contentType(MediaType.APPLICATION_JSON))
                .andExpect(MockMvcResultMatchers.status().isOk)
                .andDo(MockMvcResultHandlers.print())
                .checkData("isSuccess", true)

        tbReviewRepository.findByOrderOptNo(64528.toBigInteger())!!.also {
            assertEquals(1, it.userAgentCd)
            assertEquals(1, it.serviceCd)

            it.reviewSeq!!.also { reviewSeq ->
                tbReviewAttachFileRepository.findByReviewSeqOrderByAttachSeq(reviewSeq).also {
                    assertEquals(imageAttachSeqs[4], it[4].attachSeq)
                    assertEquals(1, it[4].sortNo)
                    assertEquals(imageAttachSeqs[1], it[1].attachSeq)
                    assertEquals(2, it[1].sortNo)
                    assertEquals(imageAttachSeqs[0], it[0].attachSeq)
                    assertEquals(3, it[0].sortNo)
                    assertEquals(imageAttachSeqs[2], it[2].attachSeq)
                    assertEquals(4, it[2].sortNo)
                    assertEquals(imageAttachSeqs[3], it[3].attachSeq)
                    assertEquals(5, it[3].sortNo)
                }

                tbReviewAttachFileRepository.findByReviewSeqAndDelYnOrderBySortNo(reviewSeq, YnFlag.Const.N).also {
                    assertEquals(imageAttachSeqs[4], it[0].attachSeq)
                    assertEquals(imageAttachSeqs[1], it[1].attachSeq)
                    assertEquals(imageAttachSeqs[0], it[2].attachSeq)
                    assertEquals(imageAttachSeqs[2], it[3].attachSeq)
                    assertEquals(imageAttachSeqs[3], it[4].attachSeq)
                }
            }
        }
    }

    @Test
    fun `구매후기 등록 (이메일 아이디 사용 유저)`() {
        val prodNo = 10001875.toBigInteger()

        tbViewBasicProdInfoRepository.save(getTbViewBasicProdInfo.apply {
            this.prodNo = prodNo
        })
        tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo.apply {
            mId = 1111
            userId = "eml@1575454317976"
            email = "b6ee4649bae1285661386b65a952e0dbf087b66e4103c89acef8467ce63da261"
        })

        tbViewOrderShippingInfoRepository.save(getTbViewOrderShippingInfo.apply {
            this.orderNo = 1111.toBigInteger()
            this.prodNo = prodNo
            this.optNo = 403778341.toBigInteger()
            this.orderMId = 1111
        })

        mvc.perform(MockMvcRequestBuilders.post("$prefix/{orderOptionNo}/review", 64528)
                            .headers(getHeaders.apply {
                                set(WmpHeaderKey.MID, "1111")
                                set(WmpHeaderKey.USER_AGENT_TYPE, "MWEB")
                            })
                            .content(objectMapper.writeValueAsString(getReviewRequest.copy(
                                    satisfaction = 4,
                                    imageAttachSeqList = listOf()
                            )))
                            .contentType(MediaType.APPLICATION_JSON))
                .andExpect(MockMvcResultMatchers.status().isOk)
                .andDo(MockMvcResultHandlers.print())
                .checkData("isSuccess", true)

        tbUserRepository.findByMId(1111)!!.also {
            assertEquals("mel*****", it.nickname)
            assertEquals("", it.profileImageUri)
            assertEquals(YnFlag.Const.N, it.exposeNameYn)
            assertEquals(0, it.helpfulCount)
            assertEquals(1, it.reviewCount)
            assertEquals(0.9F, it.reviewScore)
            assertEquals(0F, it.feedbackScore)
            assertEquals(0.9F, it.totalScore)
        }

        tbReviewRepository.findByOrderOptNo(64528.toBigInteger())!!.also {
            assertEquals("mel*****@hanmail.net", it.reviewUserId)
            assertEquals("유*호", it.reviewUserName)
        }
    }

    @Test
    fun `구매후기 등록 (기존에 있던 유저)`() {
        val prodNo = 10001875.toBigInteger()

        tbViewBasicProdInfoRepository.save(getTbViewBasicProdInfo.apply {
            this.prodNo = prodNo
        })
        tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo.apply {
            mId = 1111
            userId = "eml@1575454317976"
            email = "b6ee4649bae1285661386b65a952e0dbf087b66e4103c89acef8467ce63da261"
        })

        tbViewOrderShippingInfoRepository.save(getTbViewOrderShippingInfo.apply {
            this.orderNo = 1111.toBigInteger()
            this.prodNo = prodNo
            this.optNo = 403778341.toBigInteger()
            this.orderMId = 1111
        })

        val testImageUri = "http://test.jpb"

        tbUserRepository.save(getTbUser.apply {
            mId = 1111
            exposeNameYn = YnFlag.Const.Y
            profileImageUri = testImageUri
        })

        tbReviewRepository.save(getTbReview.apply {
            orderNo = 1234.toBigInteger()
            reviewMId = 1111
        })

        mvc.perform(MockMvcRequestBuilders.post("$prefix/{orderOptionNo}/review", 64528)
                            .headers(getHeaders.apply {
                                set(WmpHeaderKey.MID, "1111")
                                set(WmpHeaderKey.USER_AGENT_TYPE, "PC")
                            })
                            .content(objectMapper.writeValueAsString(getReviewRequest.copy(
                                    satisfaction = 4,
                                    imageAttachSeqList = listOf()
                            )))
                            .contentType(MediaType.APPLICATION_JSON))
                .andExpect(MockMvcResultMatchers.status().isOk)
                .andDo(MockMvcResultHandlers.print())
                .checkData("isSuccess", true)

        tbUserRepository.findByMId(1111)!!.also {
            assertEquals("테스터", it.nickname)
            assertEquals(testImageUri, it.profileImageUri)
            assertEquals(YnFlag.Const.Y, it.exposeNameYn)
            assertEquals(1, it.helpfulCount)
            assertEquals(2, it.reviewCount)
            assertEquals(11.1F, it.reviewScore)
            assertEquals(0F, it.feedbackScore)
            assertEquals(11.1F, it.totalScore)
        }

        tbReviewRepository.findByOrderOptNo(64528.toBigInteger())!!.also {
            assertEquals("mel*****@hanmail.net", it.reviewUserId)
            assertEquals("유*호", it.reviewUserName)
        }
    }
}