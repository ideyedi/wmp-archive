package com.wemakeprice.review.api.app

import com.fasterxml.jackson.databind.ObjectMapper
import com.wemakeprice.green.web.client.header.WmpHeaderKey
import com.wemakeprice.review.DefaultObjectCreator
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
import com.wemakeprice.review.DefaultObjectCreator.getTbViewCategoryLarge
import com.wemakeprice.review.DefaultObjectCreator.getTbViewCategoryMiddle
import com.wemakeprice.review.DefaultObjectCreator.getTbViewCategorySmall
import com.wemakeprice.review.DefaultObjectCreator.getTbViewMngRestrictionInfo
import com.wemakeprice.review.DefaultObjectCreator.getTbViewOrderShippingInfo
import com.wemakeprice.review.abstracts.*
import com.wemakeprice.review.api.product.ProductControllerTest.Companion.reviewWritableResponseDocument
import com.wemakeprice.review.api.product.ProductControllerTest.Companion.reviewWriteRequestDocument
import com.wemakeprice.review.api.survey.answer.dto.SurveyAnswerData
import com.wemakeprice.review.api.survey.answer.dto.SurveyAnswerDataForSave
import com.wemakeprice.review.common.constants.API_VERSION_2_0
import com.wemakeprice.review.common.constants.API_VERSION_2_1
import com.wemakeprice.review.config.RedisCacheConfig
import com.wemakeprice.review.core.ResponseCode
import com.wemakeprice.review.dao.wmp_review.entity.TbReview
import com.wemakeprice.review.dao.wmp_review.entity.TbReviewAttachFile
import com.wemakeprice.review.dao.wmp_review.repository.*
import com.wemakeprice.review.enums.SurveyInputType
import com.wemakeprice.review.enums.SurveyType
import com.wemakeprice.review.enums.YnFlag
import org.junit.Before
import org.junit.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.restdocs.AutoConfigureRestDocs
import org.springframework.data.redis.cache.RedisCacheManager
import org.springframework.http.HttpHeaders
import org.springframework.http.MediaType
import org.springframework.restdocs.headers.HeaderDocumentation.headerWithName
import org.springframework.restdocs.headers.HeaderDocumentation.requestHeaders
import org.springframework.restdocs.mockmvc.MockMvcRestDocumentation.document
import org.springframework.restdocs.mockmvc.RestDocumentationRequestBuilders
import org.springframework.restdocs.payload.PayloadDocumentation
import org.springframework.restdocs.request.RequestDocumentation.parameterWithName
import org.springframework.restdocs.request.RequestDocumentation.pathParameters
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders
import org.springframework.test.web.servlet.result.MockMvcResultHandlers
import org.springframework.test.web.servlet.result.MockMvcResultMatchers
import java.math.BigInteger
import kotlin.test.assertEquals

@AutoConfigureRestDocs
class AppProductControllerTest : ReviewControllerTestAbstract() {
    @Autowired
    private lateinit var tbReviewRepository: TbReviewRepository

    @Autowired
    private lateinit var tbReviewAttachFileRepository: TbReviewAttachFileRepository

    @Autowired
    private lateinit var tbReviewProdInfoRepository: TbReviewProdInfoRepository

    @Autowired
    private lateinit var tbUserRepository: TbUserRepository

    @Autowired
    private lateinit var tbViewOrderShippingInfoRepository: TbViewOrderShippingInfoRepository

    @Autowired
    private lateinit var tbViewBasicProdInfoRepository: TbViewBasicProdInfoRepository

    @Autowired
    private lateinit var tbViewMngRestrictionInfoRepository: TbViewMngRestrictionInfoRepository

    @Autowired
    private lateinit var tbViewBasicMemberInfoRepository: TbViewBasicMemberInfoRepository

    @Autowired
    private lateinit var tbViewCategoryDivideRepository: TbViewCategoryDivideRepository

    @Autowired
    private lateinit var tbViewCategorySmallRepository: TbViewCategorySmallRepository

    @Autowired
    private lateinit var tbViewCategoryMiddleRepository: TbViewCategoryMiddleRepository

    @Autowired
    private lateinit var tbViewCategoryLargeRepository: TbViewCategoryLargeRepository

    @Autowired
    private lateinit var tbSurveyQuestionRepository: TbSurveyQuestionRepository

    @Autowired
    private lateinit var tbSurveyQuestionAttrObjectiveRepository: TbSurveyQuestionAttrObjectiveRepository

    @Autowired
    private lateinit var tbSurveyQuestionAttrSubjectiveRepository: TbSurveyQuestionAttrSubjectiveRepository

    @Autowired
    private lateinit var tbSurveyQuestionCategoryMappingRepository: TbSurveyQuestionCategoryMappingRepository

    @Autowired
    private lateinit var redisCacheManager: RedisCacheManager

    @Autowired
    private lateinit var objectMapper: ObjectMapper

    @Before
    fun before() {
        tbReviewRepository.deleteAllInBatch()
        tbReviewAttachFileRepository.deleteAllInBatch()
        tbReviewProdInfoRepository.deleteAllInBatch()
        tbUserRepository.deleteAllInBatch()
        tbViewOrderShippingInfoRepository.deleteAllInBatch()
        tbViewBasicProdInfoRepository.deleteAllInBatch()
        tbViewMngRestrictionInfoRepository.deleteAllInBatch()
        tbViewBasicMemberInfoRepository.deleteAllInBatch()
        tbViewCategoryDivideRepository.deleteAllInBatch()
        tbViewCategorySmallRepository.deleteAllInBatch()
        tbViewCategoryMiddleRepository.deleteAllInBatch()
        tbViewCategoryLargeRepository.deleteAllInBatch()
        tbSurveyQuestionRepository.deleteAllInBatch()
        tbSurveyQuestionAttrObjectiveRepository.deleteAllInBatch()
        tbSurveyQuestionAttrSubjectiveRepository.deleteAllInBatch()
        tbSurveyQuestionCategoryMappingRepository.deleteAllInBatch()

        redisCacheManager.getCache(RedisCacheConfig.PRODUCT_BEST_REVIEWS_CACHE_KEY)?.clear()
        redisCacheManager.getCache(RedisCacheConfig.PRODUCT_REVIEWS_CACHE_KEY)?.clear()
    }

    private val getHeaders
        get() = HttpHeaders().apply {
            set(WmpHeaderKey.MID, "73742548")
        }

    private val prefix = "/app/product"

    @Test
    fun `구매후기 작성창 - 헤더에 mId가 없으면 에러가 발생해야 한다`() {
        tbViewOrderShippingInfoRepository.save(getTbViewOrderShippingInfo)

        mvc.perform(MockMvcRequestBuilders.get("$prefix/{orderOptionNo}/writable", 64528))
                .andDo(MockMvcResultHandlers.print())
                .checkError(ResponseCode.REQUIRE_LOGIN)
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

    @Test
    fun `구매후기 작성창 - 정상 조회`() {
        tbViewOrderShippingInfoRepository.save(getTbViewOrderShippingInfo)
        tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo.apply {
            mId = 73742548
        })
        tbViewBasicProdInfoRepository.save(getTbViewBasicProdInfo.apply {
            prodNo = 100017825.toBigInteger()
        })

        mvc.perform(
                RestDocumentationRequestBuilders.get("$prefix/{orderOptionNo}/writable", 64528)
                        .headers(getHeaders)
        )
                .andDo(MockMvcResultHandlers.print())
                .andExpect(MockMvcResultMatchers.status().isOk)
                .checkData("satisfactionMessage", "별점을 눌러 상품을 평가해주세요.")
                .checkData("satisfactionScore[0].text", "그저 그래요")
                .checkData("satisfactionScore[0].content", 1)
                .checkData("satisfactionScore[1].text", "조금 아쉬워요")
                .checkData("satisfactionScore[1].content", 2)
                .checkData("satisfactionScore[2].text", "보통이에요")
                .checkData("satisfactionScore[2].content", 3)
                .checkData("satisfactionScore[3].text", "아주 좋아요!")
                .checkData("satisfactionScore[3].content", 4)
                .checkData("satisfactionScore[4].text", "강추 최고에요!")
                .checkData("satisfactionScore[4].content", 5)
                .checkData("contentTitleMessage", "후기를 작성해 주세요.")
                .checkData("contentDefaultMessage", "위메프 사용자 분들에게 도움이 되는 리뷰를 남겨주세요.")
                .checkData("warning.text", "작성시 유의사항")
                .checkData("warning.content[0]", "작성한 구매후기가 운영원칙에 위배될 경우 노출되지 않습니다.")
                .checkData("warning.content[1]", "구매후기 내용에 대한 책임은 작성자에게 있으며, 등록된 상품 페이지에 노출될 수 있습니다.")
                .checkData("warning.content[2]",
                           "본인이 작성하지 않았거나, 상품과 관련없는 이미지, 판매자가 등록한 상품 이미지, 광고, 비방, 무의미한 단어 반복의 경우 통보없이 비공개로 변경될 수 있습니다.")
                .checkData("warning.content[3]", "특정 성분에 관한 효능에 있어 오해의 소지가 있는 내용은 비공개로 변경될 수 있으며, 법적 처벌 대상이 될 수 있습니다.")
                .checkData("warning.content[4]",
                           "주민번호, 카드번호, 전화번호 등은 제 3자에게 노출되면 악용될 수 있으므로 개인정보 노출 시 통보없이 비공개 될 수 있습니다.")
                .checkData("productOption.productName", "[TEST]출고일미정 상품4")
                .checkData("productOption.optionName", "옵션명은 이것")
                .checkData("productOption.thumbnailUri",
                           "https://internal.example.com/wmp-product/5/782/100017825/100017825_small.jpg")
                .checkData("isExposeReview", true)
                .andDo(
                        document(
                                "app-product-review-writable-$API_VERSION_2_0",
                                requestHeaders(
                                        headerWithName(WmpHeaderKey.MID).description("MID")
                                ),
                                pathParameters(
                                        parameterWithName("orderOptionNo").description("주문옵션번호")
                                ),
                                reviewWritableResponseDocument(API_VERSION_2_0, isApp = true)
                        )
                )
    }

    @Test
    fun `v2_1 - 구매후기 작성창 - 정상 조회`() {
        val cateCd = 4104849L

        val orderOptNo = tbViewOrderShippingInfoRepository.save(getTbViewOrderShippingInfo).orderOptNo
        tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo.apply {
            mId = 73742548
        })
        tbViewBasicProdInfoRepository.save(getTbViewBasicProdInfo.apply {
            prodNo = 100017825.toBigInteger()
            dcateCd = cateCd
        })

        tbViewCategoryDivideRepository.save(getTbViewCategoryDivide.apply {
            dcateCd = 4104849
            lcateCd = 1100024
            mcateCd = 2100400
            scateCd = 3101949
            dcateNm = "스키니진"
            priority = 36
        })
        tbViewCategorySmallRepository.save(getTbViewCategorySmall)
        tbViewCategoryMiddleRepository.save(getTbViewCategoryMiddle)
        tbViewCategoryLargeRepository.save(getTbViewCategoryLarge)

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
                .checkData("satisfactionMessage", "별점을 눌러 상품을 평가해주세요.")
                .checkData("satisfactionScore[0].text", "그저 그래요")
                .checkData("satisfactionScore[0].content", 1)
                .checkData("satisfactionScore[1].text", "조금 아쉬워요")
                .checkData("satisfactionScore[1].content", 2)
                .checkData("satisfactionScore[2].text", "보통이에요")
                .checkData("satisfactionScore[2].content", 3)
                .checkData("satisfactionScore[3].text", "아주 좋아요!")
                .checkData("satisfactionScore[3].content", 4)
                .checkData("satisfactionScore[4].text", "강추 최고에요!")
                .checkData("satisfactionScore[4].content", 5)
                .checkData("contentTitleMessage", "후기를 작성해 주세요.")
                .checkData("contentDefaultMessage", "위메프 사용자 분들에게 도움이 되는 리뷰를 남겨주세요.")
                .checkData("warning.text", "작성시 유의사항")
                .checkData("warning.content[0]", "작성한 구매후기가 운영원칙에 위배될 경우 노출되지 않습니다.")
                .checkData("warning.content[1]", "구매후기 내용에 대한 책임은 작성자에게 있으며, 등록된 상품 페이지에 노출될 수 있습니다.")
                .checkData("warning.content[2]",
                           "본인이 작성하지 않았거나, 상품과 관련없는 이미지, 판매자가 등록한 상품 이미지, 광고, 비방, 무의미한 단어 반복의 경우 통보없이 비공개로 변경될 수 있습니다.")
                .checkData("warning.content[3]", "특정 성분에 관한 효능에 있어 오해의 소지가 있는 내용은 비공개로 변경될 수 있으며, 법적 처벌 대상이 될 수 있습니다.")
                .checkData("warning.content[4]",
                           "주민번호, 카드번호, 전화번호 등은 제 3자에게 노출되면 악용될 수 있으므로 개인정보 노출 시 통보없이 비공개 될 수 있습니다.")
                .checkData("productOption.productName", "[TEST]출고일미정 상품4")
                .checkData("productOption.optionName", "옵션명은 이것")
                .checkData("productOption.thumbnailUri",
                           "https://internal.example.com/wmp-product/5/782/100017825/100017825_small.jpg")
                .checkData("isExposeReview", true)
                .checkData("isBrandnewItemExperienceGroupTarget", false)
                .andDo(
                        document(
                                "app-product-review-writable-$API_VERSION_2_1",
                                requestHeaders(
                                        headerWithName(WmpHeaderKey.MID).description("MID")
                                ),
                                pathParameters(
                                        parameterWithName("orderOptionNo").description("주문옵션번호")
                                ),
                                reviewWritableResponseDocument(API_VERSION_2_1, isApp = true)
                        )
                )
    }

    @Test
    fun `구매후기 사진 전체 조회 - 등록되지 않은 상품`() {
        val tbReviewAttachFile = mutableListOf<TbReviewAttachFile>().apply {
            getTbReview.also {
                tbReviewRepository.save(it)
            }.also {
                tbUserRepository.save(getTbUser.apply {
                    mId = it.reviewMId
                })
            }.let { tbReview ->
                add(getTbReviewAttachFile.also {
                    it.reviewSeq = tbReview.reviewSeq!!
                    tbReviewAttachFileRepository.save(it)
                })
            }
        }

        mvc.perform(MockMvcRequestBuilders.get("$prefix/{prodNo}/review/photo", 2222)
                            .headers(getHeaders.apply {
                                set(WmpHeaderKey.MID, "1111")
                            })
                            .param("lastAttachSeq", tbReviewAttachFile[0].attachSeq!!.toString()))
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
                tbReviewRepository.save(it)
            })
            add(getTbReview.also {
                tbReviewRepository.save(it)
            })
            add(getTbReview.also {
                tbReviewRepository.save(it)
            })
            add(getTbReview.also {
                it.prodNo = prodNo2
                tbReviewRepository.save(it)
            })
        }

        tbUserRepository.save(getTbUser.apply {
            this.mId = mId
        })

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
                it.sortNo = 2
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

        tbReviewProdInfoRepository.save(getTbReviewProdInfo.apply {
            this.prodNo = prodNo
            this.photoCount = 6
        })
        tbReviewProdInfoRepository.save(getTbReviewProdInfo.apply {
            this.prodNo = prodNo2
            this.photoCount = 1
        })
        tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo.apply {
            this.mId = mId
        })
        tbViewBasicProdInfoRepository.save(getTbViewBasicProdInfo.apply {
            this.prodNo = prodNo
        })
        tbViewBasicProdInfoRepository.save(getTbViewBasicProdInfo.apply {
            this.prodNo = prodNo2
        })
        tbViewMngRestrictionInfoRepository.save(getTbViewMngRestrictionInfo.apply {
            this.prodNo = prodNo
        })
        tbViewMngRestrictionInfoRepository.save(getTbViewMngRestrictionInfo.apply {
            this.prodNo = prodNo2
        })

        mvc.perform(MockMvcRequestBuilders.get("$prefix/{prodNo}/review/photo", prodNo)
                            .headers(getHeaders.apply {
                                set(WmpHeaderKey.MID, "1111")
                            })
                            .param("lastAttachSeq", "-1"))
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

        mvc.perform(MockMvcRequestBuilders.get("$prefix/{prodNo}/review/photo", prodNo)
                            .headers(getHeaders.apply {
                                set(WmpHeaderKey.MID, "1111")
                            })
                            .param("lastAttachSeq", tbReviewAttachFiles[5].attachSeq!!.toString()))
                .andExpect(MockMvcResultMatchers.status().isOk)
                .andDo(MockMvcResultHandlers.print())
                .checkData("photoReviewCount", 6)
                .checkSize("photoReviewImages", 5)
                .checkData("photoReviewImages[0].mId", "MTM0NTg5NQ==")
                .checkData("photoReviewImages[0].reviewSeq", tbReviews[2].reviewSeq!!.toInt())
                .checkData("photoReviewImages[0].attachSeq", tbReviewAttachFiles[6].attachSeq!!.toInt())
                .checkData("photoReviewImages[1].reviewSeq", tbReviews[1].reviewSeq!!.toInt())
                .checkData("photoReviewImages[1].attachSeq", tbReviewAttachFiles[2].attachSeq!!.toInt())
                .checkData("photoReviewImages[2].reviewSeq", tbReviews[1].reviewSeq!!.toInt())
                .checkData("photoReviewImages[2].attachSeq", tbReviewAttachFiles[4].attachSeq!!.toInt())
                .checkData("photoReviewImages[3].reviewSeq", tbReviews[0].reviewSeq!!.toInt())
                .checkData("photoReviewImages[3].attachSeq", tbReviewAttachFiles[0].attachSeq!!.toInt())
                .checkData("photoReviewImages[4].reviewSeq", tbReviews[0].reviewSeq!!.toInt())
                .checkData("photoReviewImages[4].attachSeq", tbReviewAttachFiles[3].attachSeq!!.toInt())

        mvc.perform(MockMvcRequestBuilders.get("$prefix/{prodNo}/review/photo", prodNo)
                            .headers(getHeaders.apply {
                                set(WmpHeaderKey.MID, "1111")
                            })
                            .param("lastAttachSeq", tbReviewAttachFiles[4].attachSeq!!.toString())
                            .param("limit", "2"))
                .andExpect(MockMvcResultMatchers.status().isOk)
                .andDo(MockMvcResultHandlers.print())
                .checkData("photoReviewCount", 6)
                .checkSize("photoReviewImages", 2)
                .checkData("photoReviewImages[0].mId", "MTM0NTg5NQ==")
                .checkData("photoReviewImages[0].reviewSeq", tbReviews[0].reviewSeq!!.toInt())
                .checkData("photoReviewImages[0].attachSeq", tbReviewAttachFiles[0].attachSeq!!.toInt())
                .checkData("photoReviewImages[1].reviewSeq", tbReviews[0].reviewSeq!!.toInt())
                .checkData("photoReviewImages[1].attachSeq", tbReviewAttachFiles[3].attachSeq!!.toInt())

        mvc.perform(MockMvcRequestBuilders.get("$prefix/{prodNo}/review/photo", prodNo)
                            .headers(getHeaders.apply {
                                set(WmpHeaderKey.MID, "1111")
                            })
                            .param("lastAttachSeq", tbReviewAttachFiles[5].attachSeq!!.toString())
                            .param("limit", "3"))
                .andExpect(MockMvcResultMatchers.status().isOk)
                .andDo(MockMvcResultHandlers.print())
                .checkData("photoReviewCount", 6)
                .checkSize("photoReviewImages", 3)
                .checkData("photoReviewImages[0].mId", "MTM0NTg5NQ==")
                .checkData("photoReviewImages[0].reviewSeq", tbReviews[2].reviewSeq!!.toInt())
                .checkData("photoReviewImages[0].attachSeq", tbReviewAttachFiles[6].attachSeq!!.toInt())
                .checkData("photoReviewImages[1].reviewSeq", tbReviews[1].reviewSeq!!.toInt())
                .checkData("photoReviewImages[1].attachSeq", tbReviewAttachFiles[2].attachSeq!!.toInt())
                .checkData("photoReviewImages[2].reviewSeq", tbReviews[1].reviewSeq!!.toInt())
                .checkData("photoReviewImages[2].attachSeq", tbReviewAttachFiles[4].attachSeq!!.toInt())

        mvc.perform(MockMvcRequestBuilders.get("$prefix/{prodNo}/review/photo", prodNo2)
                            .headers(getHeaders.apply {
                                set(WmpHeaderKey.MID, "1111")
                            })
                            .param("lastAttachSeq", tbReviewAttachFiles[7].attachSeq!!.toString()))
                .andExpect(MockMvcResultMatchers.status().isOk)
                .andDo(MockMvcResultHandlers.print())
                .checkData("photoReviewCount", 1)
                .checkSize("photoReviewImages", 0)
    }

    @Test
    fun `구매후기 등록, 헤더 USER_AGENT_TYPE = APP`() {
        tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo.apply {
            mId = 1111
        })

        tbViewBasicProdInfoRepository.save(getTbViewBasicProdInfo)

        tbViewOrderShippingInfoRepository.save(getTbViewOrderShippingInfo.apply {
            orderNo = 1111.toBigInteger()
            prodNo = 10001875.toBigInteger()
            optNo = 403778341.toBigInteger()
            orderMId = 1111
        })

        mvc.perform(MockMvcRequestBuilders.post("$prefix/{orderOptionNo}/review", 64528)
                            .headers(getHeaders.apply {
                                set(WmpHeaderKey.MID, "1111")
                                set(WmpHeaderKey.USER_AGENT_TYPE, "APP")
                            })
                            .content(objectMapper.writeValueAsString(DefaultObjectCreator.getReviewRequest.copy(
                                    satisfaction = 4,
                                    imageAttachSeqList = listOf()
                            )))
                            .contentType(MediaType.APPLICATION_JSON))
                .andExpect(MockMvcResultMatchers.status().isOk)
                .andDo(MockMvcResultHandlers.print())
                .checkData("isSuccess", true)

        tbReviewRepository.findByOrderOptNo(64528.toBigInteger())!!.also {
            assertEquals(2, it.userAgentCd)
            assertEquals(1, it.serviceCd)
        }
    }

    @Test
    fun `구매후기 등록, 헤더 WMP_APP_NAME = WmpHiddenPrice, USER_AGENT_TYPE = APP`() {
        tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo.apply {
            mId = 1111
        })

        tbViewBasicProdInfoRepository.save(getTbViewBasicProdInfo)

        tbViewOrderShippingInfoRepository.save(getTbViewOrderShippingInfo.apply {
            orderNo = 1111.toBigInteger()
            prodNo = 10001875.toBigInteger()
            optNo = 403778341.toBigInteger()
            orderMId = 1111
        })

        mvc.perform(MockMvcRequestBuilders.post("$prefix/{orderOptionNo}/review", 64528)
                            .headers(getHeaders.apply {
                                set(WmpHeaderKey.MID, "1111")
                                set(WmpHeaderKey.USER_AGENT_TYPE, "APP")
                                set(WmpHeaderKey.WMP_APP_NAME, "WmpHiddenPrice")
                            })
                            .content(objectMapper.writeValueAsString(DefaultObjectCreator.getReviewRequest.copy(
                                    satisfaction = 4,
                                    imageAttachSeqList = listOf()
                            )))
                            .contentType(MediaType.APPLICATION_JSON))
                .andExpect(MockMvcResultMatchers.status().isOk)
                .andDo(MockMvcResultHandlers.print())
                .checkData("isSuccess", true)

        tbReviewRepository.findByOrderOptNo(64528.toBigInteger())!!.also {
            assertEquals(2, it.userAgentCd)
            // HiddenPrice 종료
            assertEquals(1, it.serviceCd)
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
        tbViewCategorySmallRepository.save(getTbViewCategorySmall)
        tbViewCategoryMiddleRepository.save(getTbViewCategoryMiddle)
        tbViewCategoryLargeRepository.save(getTbViewCategoryLarge)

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
                        .content(objectMapper.writeValueAsString(DefaultObjectCreator.getReviewRequestSurveyAnswer.copy(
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
                                "app-product-review-write-$API_VERSION_2_1",
                                requestHeaders(
                                        headerWithName(WmpHeaderKey.MID).description("MID"),
                                        headerWithName(WmpHeaderKey.USER_AGENT_TYPE).description("유저 에이전트 유형")
                                ),
                                pathParameters(
                                        parameterWithName("orderOptionNo").description("주문옵션번호")
                                ),
                                reviewWriteRequestDocument(API_VERSION_2_1),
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
}