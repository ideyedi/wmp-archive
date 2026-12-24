package com.wemakeprice.review.api.product.v3

import com.nhaarman.mockitokotlin2.any
import com.nhaarman.mockitokotlin2.doNothing
import com.wemakeprice.review.DefaultObjectCreator
import com.wemakeprice.review.DefaultObjectCreator.getTbReview
import com.wemakeprice.review.DefaultObjectCreator.getTbReviewAttachFile
import com.wemakeprice.review.DefaultObjectCreator.getTbReviewProdInfo
import com.wemakeprice.review.DefaultObjectCreator.getTbViewBasicProdInfo
import com.wemakeprice.review.abstracts.ReviewTestAbstract
import com.wemakeprice.review.api.review.dto.ReviewRequest
import com.wemakeprice.review.common.MessageService
import com.wemakeprice.review.common.enums.ReviewSnsSortType
import com.wemakeprice.review.common.enums.WmpUserAgentType
import com.wemakeprice.review.config.RedisCacheConfig
import com.wemakeprice.review.dao.wmp_review.entity.TbViewBasicMemberInfo
import com.wemakeprice.review.dao.wmp_review.repository.*
import com.wemakeprice.review.enums.AttachType
import com.wemakeprice.review.lib.toDate
import org.junit.Before
import org.junit.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.mock.mockito.MockBean
import org.springframework.data.redis.cache.RedisCacheManager
import java.math.BigInteger
import java.time.LocalDate
import kotlin.test.assertEquals
import kotlin.test.assertNull

class ProductSnsServiceTest : ReviewTestAbstract() {
    @Autowired
    private lateinit var tbReviewRepository: TbReviewRepository

    @Autowired
    private lateinit var tbReviewProdInfoRepository: TbReviewProdInfoRepository

    @Autowired
    private lateinit var tbReviewAttachFileRepository: TbReviewAttachFileRepository

    @Autowired
    private lateinit var tbUserRepository: TbUserRepository

    @Autowired
    private lateinit var tbViewBasicMemberInfoRepository: TbViewBasicMemberInfoRepository

    @Autowired
    private lateinit var tbViewBasicProdInfoRepository: TbViewBasicProdInfoRepository

    @Autowired
    private lateinit var tbViewMngRestrictionInfoRepository: TbViewMngRestrictionInfoRepository

    @Autowired
    private lateinit var tbProdParentMappingRepository: TbProdParentMappingRepository

    @Autowired
    private lateinit var tbViewOrderShippingInfoRepository: TbViewOrderShippingInfoRepository

    @Autowired
    private lateinit var productSnsService: ProductSnsService

    @Autowired
    private lateinit var redisCacheManager: RedisCacheManager

    private val userAgentType = WmpUserAgentType.APP.name

    @MockBean
    private lateinit var messageService: MessageService

    @Before
    fun before() {
        doNothing().`when`(messageService).sendMessageNewFeed(any())

        tbReviewRepository.deleteAllInBatch()
        tbReviewProdInfoRepository.deleteAllInBatch()
        tbReviewAttachFileRepository.deleteAllInBatch()
        tbUserRepository.deleteAllInBatch()
        tbViewBasicMemberInfoRepository.deleteAllInBatch()
        tbViewBasicProdInfoRepository.deleteAllInBatch()
        tbViewMngRestrictionInfoRepository.deleteAllInBatch()

        clearAllCache()
    }

    private fun clearAllCache() {
        redisCacheManager.getCache(RedisCacheConfig.PRODUCT_BEST_REVIEWS_CACHE_KEY)?.clear()
        redisCacheManager.getCache(RedisCacheConfig.PRODUCT_BEST_REVIEWS_SNS_CACHE_KEY)?.clear()
        redisCacheManager.getCache(RedisCacheConfig.PRODUCT_REVIEWS_CACHE_KEY)?.clear()
        redisCacheManager.getCache(RedisCacheConfig.PRODUCT_BASIC_PROD_INFOS_CACHE_KEY)?.clear()
        redisCacheManager.getCache(RedisCacheConfig.PRODUCT_SATISFACTIONS_CACHE_KEY)?.clear()
        redisCacheManager.getCache(RedisCacheConfig.PRODUCT_SATISFACTION_RATES_CACHE_KEY)?.clear()
        redisCacheManager.getCache(RedisCacheConfig.PRODUCT_REVIEW_COUNTS_CACHE_KEY)?.clear()
        redisCacheManager.getCache(RedisCacheConfig.PRODUCT_PHOTO_REVIEW_COUNTS_CACHE_KEY)?.clear()
        redisCacheManager.getCache(RedisCacheConfig.PRODUCT_CATALOG_IDS_CACHE_KEY)?.clear()
        redisCacheManager.getCache(RedisCacheConfig.PRODUCT_ORIGIN_REVIEW_COUNTS_CACHE_KEY)?.clear()
        redisCacheManager.getCache(RedisCacheConfig.CATALOG_SATISFACTIONS_CACHE_KEY)?.clear()
        redisCacheManager.getCache(RedisCacheConfig.CATALOG_BEST_REVIEWS_SNS_CACHE_KEY)?.clear()
        redisCacheManager.getCache(RedisCacheConfig.CATALOG_SATISFACTIONS_CACHE_KEY)?.clear()
        redisCacheManager.getCache(RedisCacheConfig.CATALOG_ORIGIN_REVIEW_COUNTS_CACHE_KEY)?.clear()
    }

    private fun givenMember(mId: Long): TbViewBasicMemberInfo {
        tbUserRepository.save(DefaultObjectCreator.getTbUser.apply {
            this.mId = mId
        })

        return tbViewBasicMemberInfoRepository.save(DefaultObjectCreator.getTbViewBasicMemberInfo.apply {
            this.mId = mId
        })
    }

    private fun givenProd(vararg prodNoList: BigInteger) {
        tbViewBasicProdInfoRepository.saveAll(prodNoList.map {
            getTbViewBasicProdInfo.apply {
                this.prodNo = it
            }
        })
    }

    private fun givenOrder(mId: Long, prodNo: BigInteger) =
            tbViewOrderShippingInfoRepository.save(
                    DefaultObjectCreator.getTbViewOrderShippingInfo.apply {
                        this.orderMId = mId
                        this.prodNo = prodNo
                    }
            )

    @Test
    fun `상품 베스트 리뷰`() {
        val mId = 1L
        val prodNo = 10001875.toBigInteger()
        val prodNo2 = 10001876.toBigInteger()

        givenMember(mId)
        givenProd(prodNo, prodNo2)

        val tbReviews = tbReviewRepository.saveAll(listOf(
                getTbReview.apply {
                    this.prodNo = prodNo
                    this.reviewMId = mId
                    this.regDate = LocalDate.now().toDate()
                },
                getTbReview.apply {
                    this.prodNo = prodNo
                    this.reviewMId = mId
                    this.regDate = LocalDate.now().toDate()
                },
                getTbReview.apply {
                    this.prodNo = prodNo2
                    this.reviewMId = mId
                    this.regDate = LocalDate.now().toDate()
                },
                getTbReview.apply {
                    this.prodNo = prodNo2
                    this.reviewMId = mId
                    this.regDate = LocalDate.now().toDate()
                },
                getTbReview.apply {
                    this.prodNo = prodNo2
                    this.reviewMId = mId
                    this.regDate = LocalDate.now().toDate()
                }
        ))

        tbReviews.apply {
            this.forEach { review ->
                review.content = "당신이 떠나시던 그 날은 그렇게 비가 왔어요"
                review.orderSatisfaction = 4
                tbReviewRepository.save(review)
            }
        }

        // 동영상 노출 확인
        val attachUrl = "https://internal.example.com/00/aos_sample.mp4"
        val attachType = AttachType.VOD.name
        val vodDuration = 30

        tbReviewAttachFileRepository.saveAll(listOf(
                getTbReviewAttachFile.apply {
                    this.reviewSeq = tbReviews[0].reviewSeq!!
                    this.sortNo = 1
                },
                getTbReviewAttachFile.apply {
                    this.reviewSeq = tbReviews[0].reviewSeq!!
                    this.sortNo = 2
                },
                getTbReviewAttachFile.apply {
                    this.reviewSeq = tbReviews[2].reviewSeq!!
                    this.sortNo = 1
                    this.attachUrl = attachUrl
                    this.attachType = attachType
                    this.vodDuration = vodDuration
                }
        ))

        tbReviewProdInfoRepository.saveAll(listOf(
                getTbReviewProdInfo.apply {
                    this.prodNo = prodNo
                    this.totalReviewCount = 2
                    this.photoCount = 2
                    this.orderTotalPoint = 9
                    this.totalReviewCount = 2
                },
                getTbReviewProdInfo.apply {
                    this.prodNo = prodNo2
                    this.totalReviewCount = 3
                    this.photoCount = 1
                    this.orderTotalPoint = 11
                    this.totalReviewCount = 3
                }
        ))

        productSnsService.getBestReviewsSns(mId, prodNo, userAgentType).also {
            assertEquals(4.5F, it.satisfactionRate)
            assertEquals(true, it.isExposeReview)
            assertEquals(2, it.reviewList.reviewCount)
            assertEquals(2, it.reviewList.reviews.size)
            assertEquals(AttachType.IMG.name, it.reviewList.reviews[1].reviewImages[0].attachType)
            assertNull(it.reviewList.reviews[1].reviewImages[0].vod)
            assertEquals(AttachType.IMG.name, it.reviewList.reviews[1].reviewImages[1].attachType)
            assertNull(it.reviewList.reviews[1].reviewImages[1].vod)
        }
        productSnsService.getBestReviewsSns(mId, prodNo2, userAgentType).also {
            assertEquals(3.7F, it.satisfactionRate)
            assertEquals(true, it.isExposeReview)
            assertEquals(3, it.reviewList.reviewCount)
            assertEquals(3, it.reviewList.reviews.size)
            assertEquals(attachType, it.reviewList.reviews[2].reviewImages[0].attachType)
            assertEquals(attachUrl, it.reviewList.reviews[2].reviewImages[0].vod!!.uri)
            assertEquals("00:30", it.reviewList.reviews[2].reviewImages[0].vod!!.duration)
            assertEquals(0, it.reviewList.reviews[1].reviewImages.size)
            assertEquals(0, it.reviewList.reviews[0].reviewImages.size)
        }
    }

    @Test
    fun `상품 리뷰 전체 보기`() {
        val mId = 1L
        val prodNo = 10001875.toBigInteger()
        val prodNo2 = 10001876.toBigInteger()

        givenMember(mId)
        givenProd(prodNo, prodNo2)

        val tbReviews = tbReviewRepository.saveAll(listOf(
                getTbReview.apply {
                    this.prodNo = prodNo
                    this.reviewMId = mId
                    this.regDate = LocalDate.now().toDate()
                },
                getTbReview.apply {
                    this.prodNo = prodNo
                    this.reviewMId = mId
                    this.regDate = LocalDate.now().toDate()
                },
                getTbReview.apply {
                    this.prodNo = prodNo2
                    this.reviewMId = mId
                    this.regDate = LocalDate.now().toDate()
                },
                getTbReview.apply {
                    this.prodNo = prodNo2
                    this.reviewMId = mId
                    this.regDate = LocalDate.now().toDate()
                },
                getTbReview.apply {
                    this.prodNo = prodNo2
                    this.reviewMId = mId
                    this.regDate = LocalDate.now().toDate()
                }
        ))

        // 동영상 노출 확인
        val attachUrl = "https://internal.example.com/00/aos_sample.mp4"
        val attachType = AttachType.VOD.name
        val vodDuration = 30

        tbReviewAttachFileRepository.saveAll(listOf(
                getTbReviewAttachFile.apply {
                    this.reviewSeq = tbReviews[0].reviewSeq!!
                    this.sortNo = 1
                },
                getTbReviewAttachFile.apply {
                    this.reviewSeq = tbReviews[0].reviewSeq!!
                    this.sortNo = 2
                },
                getTbReviewAttachFile.apply {
                    this.reviewSeq = tbReviews[2].reviewSeq!!
                    this.sortNo = 1
                    this.attachUrl = attachUrl
                    this.attachType = attachType
                    this.vodDuration = vodDuration
                }
        ))

        tbReviewProdInfoRepository.saveAll(listOf(
                getTbReviewProdInfo.apply {
                    this.prodNo = prodNo
                    this.totalReviewCount = 2
                    this.photoCount = 2
                    this.orderTotalPoint = 9
                    this.totalReviewCount = 2
                },
                getTbReviewProdInfo.apply {
                    this.prodNo = prodNo2
                    this.totalReviewCount = 3
                    this.photoCount = 1
                    this.orderTotalPoint = 11
                    this.totalReviewCount = 3
                }
        ))

        productSnsService.getAllReviewsSns(mId, prodNo, 10, userAgentType).also {
            assertEquals(4.5F, it.satisfactionRate.satisfaction)
            assertEquals(true, it.isExposeReview)
            assertEquals(2, it.reviewList.reviewCount)
            assertEquals(2, it.reviewList.reviews.size)
            assertEquals(AttachType.IMG.name, it.reviewList.reviews[1].reviewImages[0].attachType)
            assertEquals(AttachType.IMG.name, it.reviewList.reviews[1].reviewImages[1].attachType)
        }
        productSnsService.getAllReviewsSns(mId, prodNo2, 10, userAgentType).also {
            assertEquals(3.7F, it.satisfactionRate.satisfaction)
            assertEquals(true, it.isExposeReview)
            assertEquals(3, it.reviewList.reviewCount)
            assertEquals(3, it.reviewList.reviews.size)
            assertEquals(attachType, it.reviewList.reviews[2].reviewImages[0].attachType)
            assertEquals(attachUrl, it.reviewList.reviews[2].reviewImages[0].vod!!.uri)
            assertEquals("00:30", it.reviewList.reviews[2].reviewImages[0].vod!!.duration)
            assertEquals(0, it.reviewList.reviews[1].reviewImages.size)
            assertEquals(0, it.reviewList.reviews[0].reviewImages.size)
        }
    }

    @Test
    fun `특정 상품의 리뷰 읽어오기 (리스팅)`() {
        val mId = 1L
        val prodNo = 10001875.toBigInteger()
        val prodNo2 = 10001876.toBigInteger()

        givenMember(mId)
        givenProd(prodNo, prodNo2)

        val tbReviews = tbReviewRepository.saveAll(listOf(
                getTbReview.apply {
                    this.prodNo = prodNo
                    this.reviewMId = mId
                    this.regDate = LocalDate.now().toDate()
                },
                getTbReview.apply {
                    this.prodNo = prodNo
                    this.reviewMId = mId
                    this.regDate = LocalDate.now().toDate()
                },
                getTbReview.apply {
                    this.prodNo = prodNo2
                    this.reviewMId = mId
                    this.regDate = LocalDate.now().toDate()
                },
                getTbReview.apply {
                    this.prodNo = prodNo2
                    this.reviewMId = mId
                    this.regDate = LocalDate.now().toDate()
                },
                getTbReview.apply {
                    this.prodNo = prodNo2
                    this.reviewMId = mId
                    this.regDate = LocalDate.now().toDate()
                }
        ))

        // 동영상 노출 확인
        val attachUrl = "https://internal.example.com/00/aos_sample.mp4"
        val attachType = AttachType.VOD.name
        val vodDuration = 30

        tbReviewAttachFileRepository.saveAll(listOf(
                getTbReviewAttachFile.apply {
                    this.reviewSeq = tbReviews[0].reviewSeq!!
                    this.sortNo = 1
                },
                getTbReviewAttachFile.apply {
                    this.reviewSeq = tbReviews[0].reviewSeq!!
                    this.sortNo = 2
                },
                getTbReviewAttachFile.apply {
                    this.reviewSeq = tbReviews[2].reviewSeq!!
                    this.sortNo = 1
                    this.attachUrl = attachUrl
                    this.attachType = attachType
                    this.vodDuration = vodDuration
                }
        ))

        tbReviewProdInfoRepository.saveAll(listOf(
                getTbReviewProdInfo.apply {
                    this.prodNo = prodNo
                    this.totalReviewCount = 2
                    this.photoCount = 2
                    this.orderTotalPoint = 9
                    this.totalReviewCount = 2
                },
                getTbReviewProdInfo.apply {
                    this.prodNo = prodNo2
                    this.totalReviewCount = 3
                    this.photoCount = 1
                    this.orderTotalPoint = 11
                    this.totalReviewCount = 3
                }
        ))

        productSnsService.getProductReviewsSns(mId, prodNo, ReviewSnsSortType.RECENTLY, false, 1, 10, userAgentType)
                .also {
                    assertEquals(2, it.reviewCount)
                    assertEquals(2, it.reviews.size)
                    assertEquals(AttachType.IMG.name, it.reviews[1].reviewImages[0].attachType)
                    assertEquals(AttachType.IMG.name, it.reviews[1].reviewImages[1].attachType)
                }
        productSnsService.getProductReviewsSns(mId, prodNo2, ReviewSnsSortType.RECENTLY, false, 1, 10, userAgentType)
                .also {
                    assertEquals(3, it.reviewCount)
                    assertEquals(3, it.reviews.size)
                    assertEquals(attachType, it.reviews[2].reviewImages[0].attachType)
                    assertEquals(attachUrl, it.reviews[2].reviewImages[0].vod!!.uri)
                    assertEquals("00:30", it.reviews[2].reviewImages[0].vod!!.duration)
                    assertEquals(0, it.reviews[1].reviewImages.size)
                    assertEquals(0, it.reviews[0].reviewImages.size)
                }
    }

    @Test
    fun `상품 리뷰 전체 보기 - 부모상품추가`() {
        val mId = 1L
        val prodNo = 10001875.toBigInteger()
        val prodNo2 = 10001876.toBigInteger()
        val parentProdNo = 1000.toBigInteger()
        val parentProdNo2 = 10000.toBigInteger()

        givenMember(mId)
        givenProd(prodNo, prodNo2)

        val tbReviews = tbReviewRepository.saveAll(listOf(
                getTbReview.apply {
                    this.prodNo = prodNo
                    this.reviewMId = mId
                    this.regDate = LocalDate.now().toDate()
                },
                getTbReview.apply {
                    this.prodNo = prodNo
                    this.reviewMId = mId
                    this.regDate = LocalDate.now().toDate()
                },
                getTbReview.apply {
                    this.prodNo = prodNo2
                    this.reviewMId = mId
                    this.regDate = LocalDate.now().toDate()
                },
                getTbReview.apply {
                    this.prodNo = prodNo2
                    this.reviewMId = mId
                    this.regDate = LocalDate.now().toDate()
                },
                getTbReview.apply {
                    this.prodNo = prodNo2
                    this.reviewMId = mId
                    this.regDate = LocalDate.now().toDate()
                },
                getTbReview.apply {
                    this.prodNo = parentProdNo
                    this.reviewMId = mId
                    this.regDate = LocalDate.now().toDate()
                },
                getTbReview.apply {
                    this.prodNo = parentProdNo
                    this.reviewMId = mId
                    this.regDate = LocalDate.now().toDate()
                },
                getTbReview.apply {
                    this.prodNo = parentProdNo2
                    this.reviewMId = mId
                    this.regDate = LocalDate.now().toDate()
                },
                getTbReview.apply {
                    this.prodNo = parentProdNo2
                    this.reviewMId = mId
                    this.regDate = LocalDate.now().toDate()
                },
                getTbReview.apply {
                    this.prodNo = parentProdNo2
                    this.reviewMId = mId
                    this.regDate = LocalDate.now().toDate()
                }
        ))

        // 동영상 노출 확인
        val attachUrl = "https://internal.example.com/00/aos_sample.mp4"
        val attachType = AttachType.VOD.name
        val vodDuration = 30

        tbReviewAttachFileRepository.saveAll(listOf(
                getTbReviewAttachFile.apply {
                    this.reviewSeq = tbReviews[0].reviewSeq!!
                    this.sortNo = 1
                },
                getTbReviewAttachFile.apply {
                    this.reviewSeq = tbReviews[0].reviewSeq!!
                    this.sortNo = 2
                },
                getTbReviewAttachFile.apply {
                    this.reviewSeq = tbReviews[2].reviewSeq!!
                    this.sortNo = 1
                    this.attachUrl = attachUrl
                    this.attachType = attachType
                    this.vodDuration = vodDuration
                }
        ))

        tbReviewProdInfoRepository.saveAll(listOf(
                getTbReviewProdInfo.apply {
                    this.prodNo = prodNo
                    this.totalReviewCount = 2
                    this.photoCount = 2
                    this.orderTotalPoint = 9
                    this.totalReviewCount = 2
                },
                getTbReviewProdInfo.apply {
                    this.prodNo = prodNo2
                    this.totalReviewCount = 3
                    this.photoCount = 1
                    this.orderTotalPoint = 11
                    this.totalReviewCount = 3
                },
                getTbReviewProdInfo.apply {
                    this.prodNo = parentProdNo
                    this.totalReviewCount = 3
                    this.photoCount = 1
                    this.orderTotalPoint = 11
                    this.totalReviewCount = 3
                },

                getTbReviewProdInfo.apply {
                    this.prodNo = parentProdNo2
                    this.totalReviewCount = 2
                    this.photoCount = 1
                    this.orderTotalPoint = 11
                    this.totalReviewCount = 3
                }
        ))

        tbProdParentMappingRepository.deleteAllInBatch()
        productSnsService.getAllReviewsSns(mId, prodNo, 10, userAgentType, isIncludeParentProd = false).also {
            assertEquals(4.5F, it.satisfactionRate.satisfaction)
            assertEquals(true, it.isExposeReview)

            // 부모상품 연결 X
            assertEquals(2, it.reviewList.reviewCount)
            assertEquals(2, it.reviewList.reviews.size)
        }
        tbViewBasicProdInfoRepository.saveAll(listOf(
                getTbViewBasicProdInfo.apply {
                    this.prodNo = parentProdNo
                }
        ))
        Thread.sleep(5000L)
        tbProdParentMappingRepository.save(DefaultObjectCreator.getTbProdParentMapping.apply {
            this.prodNo = prodNo
            this.parentProdNo = parentProdNo
        })

        productSnsService.getAllReviewsSns(mId, prodNo, 10, userAgentType, isIncludeParentProd = true).also {
            // 부모상품 리뷰 추가 2->4
            assertEquals(4, it.reviewList.reviews.size)
        }
    }

    @Test
    fun `상품 리뷰 전체 보기 - best리뷰 조회시 origin_review_count컬럼도 조회되어야 한다`() {
        val mId = 1L
        val prodNo = 10001875.toBigInteger()
        val prodNo2 = 10001876.toBigInteger()
        val parentProdNo = 1000.toBigInteger()
        val parentProdNo2 = 10000.toBigInteger()

        givenMember(mId)
        givenProd(prodNo, prodNo2)

        val tbReviews = tbReviewRepository.saveAll(listOf(
                getTbReview.apply {
                    this.prodNo = prodNo
                    this.reviewMId = mId
                    this.regDate = LocalDate.now().toDate()
                },
                getTbReview.apply {
                    this.prodNo = prodNo
                    this.reviewMId = mId
                    this.regDate = LocalDate.now().toDate()
                },
                getTbReview.apply {
                    this.prodNo = prodNo2
                    this.reviewMId = mId
                    this.regDate = LocalDate.now().toDate()
                },
                getTbReview.apply {
                    this.prodNo = prodNo2
                    this.reviewMId = mId
                    this.regDate = LocalDate.now().toDate()
                },
                getTbReview.apply {
                    this.prodNo = prodNo2
                    this.reviewMId = mId
                    this.regDate = LocalDate.now().toDate()
                },
                getTbReview.apply {
                    this.prodNo = parentProdNo
                    this.reviewMId = mId
                    this.regDate = LocalDate.now().toDate()
                },
                getTbReview.apply {
                    this.prodNo = parentProdNo
                    this.reviewMId = mId
                    this.regDate = LocalDate.now().toDate()
                },
                getTbReview.apply {
                    this.prodNo = parentProdNo2
                    this.reviewMId = mId
                    this.regDate = LocalDate.now().toDate()
                },
                getTbReview.apply {
                    this.prodNo = parentProdNo2
                    this.reviewMId = mId
                    this.regDate = LocalDate.now().toDate()
                },
                getTbReview.apply {
                    this.prodNo = parentProdNo2
                    this.reviewMId = mId
                    this.regDate = LocalDate.now().toDate()
                }
        ))

        // 동영상 노출 확인
        val attachUrl = "https://internal.example.com/00/aos_sample.mp4"
        val attachType = AttachType.VOD.name
        val vodDuration = 30

        tbReviewAttachFileRepository.saveAll(listOf(
                getTbReviewAttachFile.apply {
                    this.reviewSeq = tbReviews[0].reviewSeq!!
                    this.sortNo = 1
                },
                getTbReviewAttachFile.apply {
                    this.reviewSeq = tbReviews[0].reviewSeq!!
                    this.sortNo = 2
                },
                getTbReviewAttachFile.apply {
                    this.reviewSeq = tbReviews[2].reviewSeq!!
                    this.sortNo = 1
                    this.attachUrl = attachUrl
                    this.attachType = attachType
                    this.vodDuration = vodDuration
                }
        ))

        tbReviewProdInfoRepository.saveAll(listOf(
                getTbReviewProdInfo.apply {
                    this.prodNo = prodNo
                    this.totalReviewCount = 2
                    this.photoCount = 2
                    this.orderTotalPoint = 9
                    this.totalReviewCount = 2
                },
                getTbReviewProdInfo.apply {
                    this.prodNo = prodNo2
                    this.totalReviewCount = 3
                    this.photoCount = 1
                    this.orderTotalPoint = 11
                    this.totalReviewCount = 3
                },
                getTbReviewProdInfo.apply {
                    this.prodNo = parentProdNo
                    this.totalReviewCount = 3
                    this.photoCount = 1
                    this.orderTotalPoint = 11
                    this.totalReviewCount = 3
                },

                getTbReviewProdInfo.apply {
                    this.prodNo = parentProdNo2
                    this.totalReviewCount = 2
                    this.photoCount = 1
                    this.orderTotalPoint = 11
                    this.totalReviewCount = 3
                }
        ))

        tbProdParentMappingRepository.deleteAllInBatch()
        tbViewBasicProdInfoRepository.saveAll(listOf(
                getTbViewBasicProdInfo.apply {
                    this.prodNo = parentProdNo
                }
        ))
        tbProdParentMappingRepository.save(DefaultObjectCreator.getTbProdParentMapping.apply {
            this.prodNo = prodNo
            this.parentProdNo = parentProdNo
        })

        productSnsService.getBestReviewsSns(mId, prodNo, userAgentType, isIncludeParentProd = true).also {
            assertEquals(2, it.reviewList.reviewCount)
            assertEquals(1, it.reviewList.originReviewCount)
        }
    }

    @Test
    fun `postReviewSns_증복제거된후기로 점수가 계산되어야 한다`() {
        // given
        val preTrimmedContent = "12345"
        val memberInfo = givenMember(100)
        givenProd(100.toBigInteger())
        val orderInfo = givenOrder(memberInfo.mId, 100.toBigInteger())

        // when
        productSnsService.postReviewSns(
                memberInfo.mId,
                "APP",
                orderInfo.orderOptNo,
                ReviewRequest(
                        5,
                        "123456",
                        listOf()
                ),
                preTrimmedContent
        )

        // then
        val tbReview = tbReviewRepository.findByOrderOptNo(orderInfo.orderOptNo)!!
        assert(tbReview.score == 0.5F)
    }

    @Test
    fun `postReviewSns_증복제거된후기를 파라미터로 안넘겨주면 원본후기로 점수가 계산되어야 한다`() {
        // given
        val memberInfo = givenMember(100)
        givenProd(100.toBigInteger())
        val orderInfo = givenOrder(memberInfo.mId, 100.toBigInteger())

        // when
        productSnsService.postReviewSns(
                memberInfo.mId,
                "APP",
                orderInfo.orderOptNo,
                ReviewRequest(
                        5,
                        "123456",
                        listOf()
                )
        )

        // then
        val tbReview = tbReviewRepository.findByOrderOptNo(orderInfo.orderOptNo)!!
        assert(tbReview.score == 0.6F)
    }
}
