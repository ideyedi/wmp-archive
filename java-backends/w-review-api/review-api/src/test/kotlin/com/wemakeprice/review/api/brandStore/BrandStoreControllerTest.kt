package com.wemakeprice.review.api.brandStore

import com.wemakeprice.green.web.client.header.WmpHeaderKey
import com.wemakeprice.review.DefaultObjectCreator.getTbReview
import com.wemakeprice.review.DefaultObjectCreator.getTbUser
import com.wemakeprice.review.DefaultObjectCreator.getTbViewBasicMemberInfo
import com.wemakeprice.review.DefaultObjectCreator.getTbViewBasicProdInfo
import com.wemakeprice.review.abstracts.ReviewControllerTestAbstract
import com.wemakeprice.review.abstracts.checkData
import com.wemakeprice.review.abstracts.checkSize
import com.wemakeprice.review.api.brandStore.BrandStoreObjectCreator.getTbViewBasicBrandInfo
import com.wemakeprice.review.api.brandStore.BrandStoreObjectCreator.getTbViewBrandStoreBrandInfo
import com.wemakeprice.review.api.brandStore.BrandStoreObjectCreator.getTbViewBrandStorePartnerInfo
import com.wemakeprice.review.common.constants.API_VERSION_2_3
import com.wemakeprice.review.common.enums.WmpUserAgentType.Const.PC
import com.wemakeprice.review.config.RedisCacheConfig
import com.wemakeprice.review.dao.wmp_review.entity.TbReview
import com.wemakeprice.review.dao.wmp_review.repository.*
import org.junit.Before
import org.junit.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.data.redis.cache.RedisCacheManager
import org.springframework.http.HttpHeaders
import org.springframework.restdocs.headers.HeaderDocumentation.headerWithName
import org.springframework.restdocs.headers.HeaderDocumentation.requestHeaders
import org.springframework.restdocs.mockmvc.MockMvcRestDocumentation.document
import org.springframework.restdocs.mockmvc.RestDocumentationRequestBuilders
import org.springframework.restdocs.payload.JsonFieldType
import org.springframework.restdocs.payload.PayloadDocumentation.fieldWithPath
import org.springframework.restdocs.payload.PayloadDocumentation.responseFields
import org.springframework.restdocs.request.RequestDocumentation.*
import org.springframework.test.web.servlet.result.MockMvcResultHandlers
import org.springframework.test.web.servlet.result.MockMvcResultMatchers

class BrandStoreControllerTest : ReviewControllerTestAbstract() {
    @Autowired
    private lateinit var tbReviewRepository: TbReviewRepository

    @Autowired
    private lateinit var tbUserRepository: TbUserRepository

    @Autowired
    private lateinit var tbViewBasicMemberInfoRepository: TbViewBasicMemberInfoRepository

    @Autowired
    private lateinit var tbViewBasicProdInfoRepository: TbViewBasicProdInfoRepository

    @Autowired
    private lateinit var tbViewBasicBrandInfoRepository: TbViewBasicBrandInfoRepository

    @Autowired
    private lateinit var tbViewBrandStorePartnerInfoRepository: TbViewBrandStorePartnerInfoRepository

    @Autowired
    private lateinit var tbViewBrandStoreBrandInfoRepository: TbViewBrandStoreBrandInfoRepository

    @Autowired
    private lateinit var redisCacheManager: RedisCacheManager

    @Before
    fun cleanUp() {
        tbReviewRepository.deleteAllInBatch()
        tbUserRepository.deleteAllInBatch()
        tbViewBasicMemberInfoRepository.deleteAllInBatch()
        tbViewBasicProdInfoRepository.deleteAllInBatch()
        tbViewBasicBrandInfoRepository.deleteAllInBatch()
        tbViewBrandStorePartnerInfoRepository.deleteAllInBatch()
        tbViewBrandStoreBrandInfoRepository.deleteAllInBatch()
        clearAllCache()
    }

    fun clearAllCache() {
        redisCacheManager.getCache(RedisCacheConfig.BRANDSTORE_BEST_REVIEWS_CACHE_KEY)?.clear()
    }

    private val getHeaders
        get() = HttpHeaders().apply {
            set(WmpHeaderKey.MID, "1142397")
        }

    val prefix = "/brandStore"

    @Test
    fun `브랜드스토어 베스트 리뷰 (전체조회 9개)`() {
        // given
        val brandInfo = tbViewBasicBrandInfoRepository.saveAll(listOf(
                getTbViewBasicBrandInfo.apply {
                    brandNo = 1.toBigInteger()
                    brandNm = "삼성전자"
                },
                getTbViewBasicBrandInfo.apply {
                    brandNo = 2.toBigInteger()
                    brandNm = "삼성전자2"
                }
        ))

        val prodNo0 = 10001875.toBigInteger()
        val prodNo1 = 10001876.toBigInteger()

        val companyId1 = "wmp0001"

        // 판매업체 wmp0001의 판매상품 2개 각각 다른 브랜드
        val prodInfo = tbViewBasicProdInfoRepository.saveAll(listOf(
                getTbViewBasicProdInfo.apply {
                    this.prodNo = prodNo0
                    this.companyId = companyId1
                    this.brandNo = brandInfo[0].brandNo
                },
                getTbViewBasicProdInfo.apply {
                    this.prodNo = prodNo1
                    this.companyId = companyId1
                    this.brandNo = brandInfo[1].brandNo
                }
        ))

        val tbReviews = mutableListOf<TbReview>().apply {
            add(getTbReview.also {
                it.prodNo = prodInfo[0].prodNo
                it.companyId = prodInfo[0].companyId
                it.orderSatisfaction = 2
                tbReviewRepository.save(it)
            })
            add(getTbReview.also {
                it.prodNo = prodInfo[0].prodNo
                it.companyId = prodInfo[0].companyId
                it.orderSatisfaction = 3
                tbReviewRepository.save(it)
            })
            addAll(MutableList(8) {
                getTbReview.also {
                    it.prodNo = prodInfo[0].prodNo
                    it.companyId = prodInfo[0].companyId
                    it.orderSatisfaction = 4
                    tbReviewRepository.save(it)
                }
            })
        }
        tbUserRepository.save(getTbUser.apply {
            mId = getTbReview.reviewMId
        })
        tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo.apply {
            mId = getTbReview.reviewMId
        })

        val brandStoreSeq = 1.toBigInteger()

        tbViewBrandStorePartnerInfoRepository.saveAll(listOf(
                getTbViewBrandStorePartnerInfo.apply { partnerId = companyId1 }
        ))
        tbViewBrandStoreBrandInfoRepository.saveAll(listOf(
                getTbViewBrandStoreBrandInfo.apply {
                    this.brandNo = brandInfo[0].brandNo
                    this.brandStoreSeq = brandStoreSeq
                }))

        getHeaders.set(WmpHeaderKey.USER_AGENT_TYPE, PC)

        // then
        mvc.perform(RestDocumentationRequestBuilders.get("$prefix/$API_VERSION_2_3/{brandStoreSeq}/review/best",
                                                         brandStoreSeq)
                            .param("page", "1")
                            .param("limit", "9")
                            .headers(getHeaders)
        )
                .andDo(MockMvcResultHandlers.print())
                .andExpect(MockMvcResultMatchers.status().isOk)
                .checkSize("reviews", 9)
                .checkData("reviews[0].reviewSeq", tbReviews[9].reviewSeq!!.toInt())
                .checkData("reviews[1].reviewSeq", tbReviews[8].reviewSeq!!.toInt())
                .checkData("reviews[2].reviewSeq", tbReviews[7].reviewSeq!!.toInt())
                .checkData("reviews[3].reviewSeq", tbReviews[6].reviewSeq!!.toInt())
                .checkData("reviews[4].reviewSeq", tbReviews[5].reviewSeq!!.toInt())
                .checkData("reviews[5].reviewSeq", tbReviews[4].reviewSeq!!.toInt())
                .checkData("reviews[6].reviewSeq", tbReviews[3].reviewSeq!!.toInt())
                .checkData("reviews[7].reviewSeq", tbReviews[2].reviewSeq!!.toInt())
                .checkData("reviews[8].reviewSeq", tbReviews[1].reviewSeq!!.toInt())
                .checkData("pagination.page", 1)
                .checkData("pagination.limit", 9)
                .checkData("pagination.totalCount", 9)
                .checkData("pagination.totalPage", 1)
                .andDo(
                        document(
                                "brandStore-review-best",
                                requestHeaders(
                                        headerWithName(WmpHeaderKey.MID).description("MID").optional(),
                                        headerWithName(WmpHeaderKey.USER_AGENT_TYPE).description("유저 에이전트 유형")
                                                .optional()
                                ),
                                pathParameters(
                                        parameterWithName("brandStoreSeq").description("브랜드스토어 번호")
                                ),
                                requestParameters(
                                        parameterWithName("page").description("요청 페이지 번호 (default=1)"),
                                        parameterWithName("limit").description("페이지당 개수 (default=9)")
                                ),
                                responseFields(
                                        fieldWithPath("data.reviews[]").description("리뷰 리스트"),
                                        fieldWithPath("data.reviews[].reviewSeq").description("리뷰 키"),
                                        fieldWithPath("data.reviews[].productName").description("상품명"),
                                        fieldWithPath("data.reviews[].optionName").description("옵션명"),
                                        fieldWithPath("data.reviews[].mId").description("암호화 된 리뷰어 m_id"),
                                        fieldWithPath("data.reviews[].userName").description("유저명(마스킹ID | 실명)"),
                                        fieldWithPath("data.reviews[].isAdult").description("성인 상품 여부"),
                                        fieldWithPath("data.reviews[].isReported").description("본인 신고 여부"),
                                        fieldWithPath("data.reviews[].isBlind").description("블라인드 여부"),
                                        fieldWithPath("data.reviews[].isMine").description("자신이 작성한 여부"),
                                        fieldWithPath("data.reviews[].isHelpful").description("도움이 돼요 눌림 여부"),
                                        fieldWithPath("data.reviews[].isUnhelpful").description("도움이 안돼요 눌림 여부"),
                                        fieldWithPath("data.reviews[].isWithdraw").description("탈퇴 여부"),
                                        fieldWithPath("data.reviews[].profileImageUri").description("유저 이미지 uri"),
                                        fieldWithPath("data.reviews[].satisfaction").description("상품 만족도"),
                                        fieldWithPath("data.reviews[].reviewDate").description("리뷰 작성일"),
                                        fieldWithPath("data.reviews[].badge").description("유저가 가진 배지들"),
                                        fieldWithPath("data.reviews[].badge.userRanking").description("유저 랭킹 배지 (top1,top2 ... top10, top50, top100, top500, top1000)")
                                                .optional().type(JsonFieldType.STRING),
                                        fieldWithPath("data.reviews[].badge.hasRealName").description("(PC 사용) 실명노출 배지 사용 여부"),
                                        fieldWithPath("data.reviews[].badge.sortedBadge").description("(앱에서 사용) 순서가 보장된 배지")
                                                .optional().type(JsonFieldType.ARRAY),
                                        fieldWithPath("data.reviews[].reviewContent").description("리뷰 내용"),
                                        fieldWithPath("data.reviews[].helpfulCount").description("도움된 회수"),
                                        fieldWithPath("data.reviews[].influencerPreview").description("인플루언서 미리보기")
                                                .optional().type(JsonFieldType.OBJECT),
                                        fieldWithPath("data.reviews[].reviewImages").description("리뷰에 포함된 이미지 uri들"),
                                        fieldWithPath("data.reviews[].productNo").description("상품번호"),
                                        fieldWithPath("data.reviews[].thumbnailUri").description("상품 섬네일 이미지 uri"),
                                        fieldWithPath("data.pagination").description("페이징 정보"),
                                        fieldWithPath("data.pagination.blockStart").description("블럭 시작 번호"),
                                        fieldWithPath("data.pagination.blockEnd").description("블럭 끝 번호"),
                                        fieldWithPath("data.pagination.page").description("현재 페이지"),
                                        fieldWithPath("data.pagination.limit").description("페이지당 게시물 수"),
                                        fieldWithPath("data.pagination.totalCount").description("전체 게시물 수"),
                                        fieldWithPath("data.pagination.totalPage").description("전체 페이지 수")
                                )
                        )
                )
    }


    @Test
    fun `브랜드스토어 베스트 리뷰 (MWEB) - 메인화면 3개씩 페이징`() {
        // given
        val brandInfo = tbViewBasicBrandInfoRepository.saveAll(listOf(
                getTbViewBasicBrandInfo.apply {
                    brandNo = 1.toBigInteger()
                    brandNm = "삼성전자"
                },
                getTbViewBasicBrandInfo.apply {
                    brandNo = 2.toBigInteger()
                    brandNm = "삼성전자2"
                }
        ))

        val prodNo0 = 10001875.toBigInteger()
        val prodNo1 = 10001876.toBigInteger()

        val companyId1 = "wmp0001"

        // 판매업체 wmp0001의 판매상품 2개 각각 다른 브랜드
        val prodInfo = tbViewBasicProdInfoRepository.saveAll(listOf(
                getTbViewBasicProdInfo.apply {
                    this.prodNo = prodNo0
                    this.companyId = companyId1
                    this.brandNo = brandInfo[0].brandNo
                },
                getTbViewBasicProdInfo.apply {
                    this.prodNo = prodNo1
                    this.companyId = companyId1
                    this.brandNo = brandInfo[1].brandNo
                }
        ))

        val tbReviews = mutableListOf<TbReview>().apply {
            add(getTbReview.also {
                it.prodNo = prodInfo[0].prodNo
                it.companyId = prodInfo[0].companyId
                it.orderSatisfaction = 2
                tbReviewRepository.save(it)
            })
            add(getTbReview.also {
                it.prodNo = prodInfo[0].prodNo
                it.companyId = prodInfo[0].companyId
                it.orderSatisfaction = 3
                tbReviewRepository.save(it)
            })
            addAll(MutableList(8) {
                getTbReview.also {
                    it.prodNo = prodInfo[0].prodNo
                    it.companyId = prodInfo[0].companyId
                    it.orderSatisfaction = 4
                    tbReviewRepository.save(it)
                }
            })
        }
        tbUserRepository.save(getTbUser.apply {
            mId = getTbReview.reviewMId
        })
        tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo.apply {
            mId = getTbReview.reviewMId
        })

        val brandStoreSeq = 1.toBigInteger()

        tbViewBrandStorePartnerInfoRepository.saveAll(listOf(
                getTbViewBrandStorePartnerInfo.apply { partnerId = companyId1 }
        ))
        tbViewBrandStoreBrandInfoRepository.saveAll(listOf(
                getTbViewBrandStoreBrandInfo.apply {
                    this.brandNo = brandInfo[0].brandNo
                    this.brandStoreSeq = brandStoreSeq
                }))

        // then
        mvc.perform(RestDocumentationRequestBuilders.get("$prefix/$API_VERSION_2_3/{brandStoreSeq}/review/best",
                                                         brandStoreSeq)
                            .param("page", "1")
                            .param("limit", "3")
                            .headers(getHeaders)
        )
                .andDo(MockMvcResultHandlers.print())
                .andExpect(MockMvcResultMatchers.status().isOk)
                .checkSize("reviews", 3)
                .checkData("reviews[0].reviewSeq", tbReviews[9].reviewSeq!!.toInt())
                .checkData("reviews[1].reviewSeq", tbReviews[8].reviewSeq!!.toInt())
                .checkData("reviews[2].reviewSeq", tbReviews[7].reviewSeq!!.toInt())
                .checkData("pagination.page", 1)
                .checkData("pagination.limit", 3)
                .checkData("pagination.totalCount", 9)
                .checkData("pagination.totalPage", 3)
        mvc.perform(RestDocumentationRequestBuilders.get("$prefix/$API_VERSION_2_3/{brandStoreSeq}/review/best",
                                                         brandStoreSeq)
                            .param("page", "2")
                            .param("limit", "3")
                            .headers(getHeaders)
        )
                .andDo(MockMvcResultHandlers.print())
                .andExpect(MockMvcResultMatchers.status().isOk)
                .checkSize("reviews", 3)
                .checkData("reviews[0].reviewSeq", tbReviews[6].reviewSeq!!.toInt())
                .checkData("reviews[1].reviewSeq", tbReviews[5].reviewSeq!!.toInt())
                .checkData("reviews[2].reviewSeq", tbReviews[4].reviewSeq!!.toInt())
                .checkData("pagination.page", 2)
                .checkData("pagination.limit", 3)
                .checkData("pagination.totalCount", 9)
                .checkData("pagination.totalPage", 3)
        mvc.perform(RestDocumentationRequestBuilders.get("$prefix/$API_VERSION_2_3/{brandStoreSeq}/review/best",
                                                         brandStoreSeq)
                            .param("page", "3")
                            .param("limit", "3")
                            .headers(getHeaders)
        )
                .andDo(MockMvcResultHandlers.print())
                .andExpect(MockMvcResultMatchers.status().isOk)
                .checkSize("reviews", 3)
                .checkData("reviews[0].reviewSeq", tbReviews[3].reviewSeq!!.toInt())
                .checkData("reviews[1].reviewSeq", tbReviews[2].reviewSeq!!.toInt())
                .checkData("reviews[2].reviewSeq", tbReviews[1].reviewSeq!!.toInt())
                .checkData("pagination.page", 3)
                .checkData("pagination.limit", 3)
                .checkData("pagination.totalCount", 9)
                .checkData("pagination.totalPage", 3)
    }


    @Test
    fun `브랜드스토어 베스트 리뷰 (PC) - 메인화면 3개씩 페이징`() {
        // given
        val brandInfo = tbViewBasicBrandInfoRepository.saveAll(listOf(
                getTbViewBasicBrandInfo.apply {
                    brandNo = 1.toBigInteger()
                    brandNm = "삼성전자"
                },
                getTbViewBasicBrandInfo.apply {
                    brandNo = 2.toBigInteger()
                    brandNm = "삼성전자2"
                }
        ))

        val prodNo0 = 10001875.toBigInteger()
        val prodNo1 = 10001876.toBigInteger()

        val companyId1 = "wmp0001"

        // 판매업체 wmp0001의 판매상품 2개 각각 다른 브랜드
        val prodInfo = tbViewBasicProdInfoRepository.saveAll(listOf(
                getTbViewBasicProdInfo.apply {
                    this.prodNo = prodNo0
                    this.companyId = companyId1
                    this.brandNo = brandInfo[0].brandNo
                },
                getTbViewBasicProdInfo.apply {
                    this.prodNo = prodNo1
                    this.companyId = companyId1
                    this.brandNo = brandInfo[1].brandNo
                }
        ))

        val tbReviews = mutableListOf<TbReview>().apply {
            add(getTbReview.also {
                it.prodNo = prodInfo[0].prodNo
                it.companyId = prodInfo[0].companyId
                it.orderSatisfaction = 2
                tbReviewRepository.save(it)
            })
            add(getTbReview.also {
                it.prodNo = prodInfo[0].prodNo
                it.companyId = prodInfo[0].companyId
                it.orderSatisfaction = 3
                tbReviewRepository.save(it)
            })
            addAll(MutableList(8) {
                getTbReview.also {
                    it.prodNo = prodInfo[0].prodNo
                    it.companyId = prodInfo[0].companyId
                    it.orderSatisfaction = 4
                    tbReviewRepository.save(it)
                }
            })
        }
        tbUserRepository.save(getTbUser.apply {
            mId = getTbReview.reviewMId
        })
        tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo.apply {
            mId = getTbReview.reviewMId
        })

        val brandStoreSeq = 1.toBigInteger()

        tbViewBrandStorePartnerInfoRepository.saveAll(listOf(
                getTbViewBrandStorePartnerInfo.apply { partnerId = companyId1 }
        ))
        tbViewBrandStoreBrandInfoRepository.saveAll(listOf(
                getTbViewBrandStoreBrandInfo.apply {
                    this.brandNo = brandInfo[0].brandNo
                    this.brandStoreSeq = brandStoreSeq
                }))

        // then
        mvc.perform(RestDocumentationRequestBuilders.get("$prefix/$API_VERSION_2_3/{brandStoreSeq}/review/best",
                                                         brandStoreSeq)
                            .param("page", "1")
                            .param("limit", "3")
                            .headers(getHeaders)
        )
                .andDo(MockMvcResultHandlers.print())
                .andExpect(MockMvcResultMatchers.status().isOk)
                .checkSize("reviews", 3)
                .checkData("reviews[0].reviewSeq", tbReviews[9].reviewSeq!!.toInt())
                .checkData("reviews[1].reviewSeq", tbReviews[8].reviewSeq!!.toInt())
                .checkData("reviews[2].reviewSeq", tbReviews[7].reviewSeq!!.toInt())
                .checkData("pagination.page", 1)
                .checkData("pagination.limit", 3)
                .checkData("pagination.totalCount", 9)
                .checkData("pagination.totalPage", 3)
        mvc.perform(RestDocumentationRequestBuilders.get("$prefix/$API_VERSION_2_3/{brandStoreSeq}/review/best",
                                                         brandStoreSeq)
                            .param("page", "2")
                            .param("limit", "3")
                            .headers(getHeaders)
        )
                .andDo(MockMvcResultHandlers.print())
                .andExpect(MockMvcResultMatchers.status().isOk)
                .checkSize("reviews", 3)
                .checkData("reviews[0].reviewSeq", tbReviews[6].reviewSeq!!.toInt())
                .checkData("reviews[1].reviewSeq", tbReviews[5].reviewSeq!!.toInt())
                .checkData("reviews[2].reviewSeq", tbReviews[4].reviewSeq!!.toInt())
                .checkData("pagination.page", 2)
                .checkData("pagination.limit", 3)
                .checkData("pagination.totalCount", 9)
                .checkData("pagination.totalPage", 3)
        mvc.perform(RestDocumentationRequestBuilders.get("$prefix/$API_VERSION_2_3/{brandStoreSeq}/review/best",
                                                         brandStoreSeq)
                            .param("page", "3")
                            .param("limit", "3")
                            .headers(getHeaders)
        )
                .andDo(MockMvcResultHandlers.print())
                .andExpect(MockMvcResultMatchers.status().isOk)
                .checkSize("reviews", 3)
                .checkData("reviews[0].reviewSeq", tbReviews[3].reviewSeq!!.toInt())
                .checkData("reviews[1].reviewSeq", tbReviews[2].reviewSeq!!.toInt())
                .checkData("reviews[2].reviewSeq", tbReviews[1].reviewSeq!!.toInt())
                .checkData("pagination.page", 3)
                .checkData("pagination.limit", 3)
                .checkData("pagination.totalCount", 9)
                .checkData("pagination.totalPage", 3)
    }
}