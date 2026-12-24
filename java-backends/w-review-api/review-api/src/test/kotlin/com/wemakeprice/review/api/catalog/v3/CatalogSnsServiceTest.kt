package com.wemakeprice.review.api.catalog.v3

import com.wemakeprice.review.DefaultObjectCreator.getTbProdParentMapping
import com.wemakeprice.review.DefaultObjectCreator.getTbReview
import com.wemakeprice.review.DefaultObjectCreator.getTbReviewAttachFile
import com.wemakeprice.review.DefaultObjectCreator.getTbReviewProdInfo
import com.wemakeprice.review.DefaultObjectCreator.getTbReviewProdInfoInherit
import com.wemakeprice.review.DefaultObjectCreator.getTbUser
import com.wemakeprice.review.DefaultObjectCreator.getTbViewBasicMemberInfo
import com.wemakeprice.review.DefaultObjectCreator.getTbViewBasicProdInfo
import com.wemakeprice.review.DefaultObjectCreator.getWsinCtlgBuycdtSetProdMapping
import com.wemakeprice.review.abstracts.ReviewControllerTestAbstract
import com.wemakeprice.review.common.constants.ReviewExposeFlag
import com.wemakeprice.review.common.enums.ReviewSnsSortType
import com.wemakeprice.review.common.enums.WmpUserAgentType
import com.wemakeprice.review.config.RedisCacheConfig
import com.wemakeprice.review.dao.wmp_review.entity.TbViewBasicMemberInfo
import com.wemakeprice.review.dao.wmp_review.entity.TbViewBasicProdInfo
import com.wemakeprice.review.dao.wmp_review.repository.*
import com.wemakeprice.review.enums.AttachType
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.data.redis.cache.RedisCacheManager
import java.math.BigInteger
import kotlin.test.assertEquals

class CatalogSnsServiceTest : ReviewControllerTestAbstract() {
    @Autowired
    private lateinit var catalogSnsService: CatalogSnsService

    @Autowired
    private lateinit var tbUserRepository: TbUserRepository

    @Autowired
    private lateinit var tbReviewRepository: TbReviewRepository

    @Autowired
    private lateinit var tbReviewAttachFileRepository: TbReviewAttachFileRepository

    @Autowired
    private lateinit var tbReviewProdInfoRepository: TbReviewProdInfoRepository

    @Autowired
    private lateinit var tbReviewProdInfoInheritRepository: TbReviewProdInfoInheritRepository

    @Autowired
    private lateinit var tbViewBasicMemberInfoRepository: TbViewBasicMemberInfoRepository

    @Autowired
    private lateinit var tbViewBasicProdInfoRepository: TbViewBasicProdInfoRepository

    @Autowired
    private lateinit var wsinCtlgBuycdtSetProdMappingRepository: WsinCtlgBuycdtSetProdMappingRepository

    @Autowired
    private lateinit var tbProdParentMappingRepository: TbProdParentMappingRepository

    @Autowired
    private lateinit var redisCacheManager: RedisCacheManager

    private val userAgentType = WmpUserAgentType.PC.name

    @Before
    fun before() {
        clear()
    }

    @After
    fun after() {
        clear()
    }

    fun clear() {
        tbUserRepository.deleteAllInBatch()
        tbReviewRepository.deleteAllInBatch()
        tbReviewAttachFileRepository.deleteAllInBatch()
        tbReviewProdInfoRepository.deleteAllInBatch()
        tbReviewProdInfoInheritRepository.deleteAllInBatch()
        tbViewBasicMemberInfoRepository.deleteAllInBatch()
        tbViewBasicProdInfoRepository.deleteAllInBatch()
        wsinCtlgBuycdtSetProdMappingRepository.deleteAllInBatch()
        clearAllCache()
    }

    fun clearAllCache() {
        redisCacheManager.getCache(RedisCacheConfig.CATALOG_REVIEWS_CACHE_KEY)?.clear()
        redisCacheManager.getCache(RedisCacheConfig.CATALOG_SATISFACTION_RATES_CACHE_KEY)?.clear()
        redisCacheManager.getCache(RedisCacheConfig.CATALOG_REVIEW_COUNTS_CACHE_KEY)?.clear()
        redisCacheManager.getCache(RedisCacheConfig.CATALOG_PHOTO_REVIEW_COUNTS_CACHE_KEY)?.clear()
        redisCacheManager.getCache(RedisCacheConfig.CATALOG_BEST_REVIEWS_SNS_CACHE_KEY)?.clear()
        redisCacheManager.getCache(RedisCacheConfig.CATALOG_REVIEWS_SNS_CACHE_KEY)?.clear()
        redisCacheManager.getCache(RedisCacheConfig.CATALOG_IS_EXPOSE_REVIEWS_CACHE_KEY)?.clear()
    }

    private fun givenMember(mId: Long): TbViewBasicMemberInfo {
        tbUserRepository.save(getTbUser.apply {
            this.mId = mId
        })

        return tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo.apply {
            this.mId = mId
        })
    }

    private fun givenProdAndCatalog(prodNo: BigInteger, catalogSeq: Long): TbViewBasicProdInfo {
        return tbViewBasicProdInfoRepository.save(getTbViewBasicProdInfo.apply {
            this.prodNo = prodNo
        }).also {
            wsinCtlgBuycdtSetProdMappingRepository.save(getWsinCtlgBuycdtSetProdMapping.apply {
                this.prodNo = prodNo
                this.ctlgSeq = catalogSeq
            })
        }
    }

    @Test
    fun `카탈로그 리뷰 전체보기 - 동영상 노출`() {
        val mId = 1111L
        val prodNo = 1234.toBigInteger()
        val catalogSeq = 11L

        givenMember(mId)
        givenProdAndCatalog(prodNo, catalogSeq)

        val tbReview = tbReviewRepository.save(getTbReview.apply {
            this.prodNo = prodNo
            this.reviewMId = mId
            this.orderSatisfaction = 3
        })

        val attachUrl = "https://internal.example.com/00/aos_sample.mp4"
        val attachType = AttachType.VOD.name
        val vodDuration = 30
        tbReviewAttachFileRepository.save(getTbReviewAttachFile.apply {
            this.reviewSeq = tbReview.reviewSeq!!
            this.attachUrl = attachUrl
            this.attachType = attachType
            this.vodDuration = vodDuration
        })
        tbReviewAttachFileRepository.save(getTbReviewAttachFile.apply {
            this.reviewSeq = tbReview.reviewSeq!!
            this.attachUrl = attachUrl
            this.attachType = attachType
            this.vodDuration = vodDuration
        })
        tbReviewProdInfoRepository.save(getTbReviewProdInfo.apply {
            this.prodNo = prodNo
            this.orderTotalPoint = 3
            this.totalReviewCount = 1
            this.photoCount = 2
            this.originOrderTotalPoint = 3
            this.originTotalReviewCount = 1
        })
        tbReviewProdInfoInheritRepository.save(getTbReviewProdInfoInherit.apply {
            this.prodNo = prodNo
            this.totalReviewCount = 1
        })

        catalogSnsService.getAllReviewsSns(0, catalogSeq, 10, userAgentType).also {
            assertEquals(null, it.isExposeLegacyReview)
            assertEquals(true, it.isExposeReview)
            assertEquals(0, it.legacyReviewCount)
            assertEquals(3F, it.satisfactionRate.satisfaction)
            assertEquals("5점", it.satisfactionRate.rateItems[0].itemName)
            assertEquals(0, it.satisfactionRate.rateItems[0].percentage)
            assertEquals("4점", it.satisfactionRate.rateItems[1].itemName)
            assertEquals(0, it.satisfactionRate.rateItems[1].percentage)
            assertEquals("3점", it.satisfactionRate.rateItems[2].itemName)
            assertEquals(100, it.satisfactionRate.rateItems[2].percentage)
            assertEquals("2점", it.satisfactionRate.rateItems[3].itemName)
            assertEquals(0, it.satisfactionRate.rateItems[3].percentage)
            assertEquals("1점", it.satisfactionRate.rateItems[4].itemName)
            assertEquals(0, it.satisfactionRate.rateItems[4].percentage)
            assertEquals(1, it.reviewList.reviewCount)
            assertEquals(1, it.reviewList.reviews.size)
            assertEquals(false, it.reviewList.reviews[0].isMine)
            assertEquals(attachType, it.reviewList.reviews[0].reviewImages[0].attachType)
            assertEquals(attachUrl, it.reviewList.reviews[0].reviewImages[0].vod!!.uri)
            assertEquals("00:30", it.reviewList.reviews[0].reviewImages[0].vod!!.duration)
        }
    }

    @Test
    fun `카탈로그 리뷰 리스트 - 동영상 노출`() {
        val mId = 1111L
        val prodNo = 1234.toBigInteger()
        val catalogSeq = 11L

        givenMember(mId)
        givenProdAndCatalog(prodNo, catalogSeq)

        val tbReview = tbReviewRepository.save(getTbReview.apply {
            this.prodNo = prodNo
            this.reviewMId = mId
            this.orderSatisfaction = 3
        })

        val attachUrl = "https://internal.example.com/00/aos_sample.mp4"
        val attachType = AttachType.VOD.name
        val vodDuration = 30
        tbReviewAttachFileRepository.save(getTbReviewAttachFile.apply {
            this.reviewSeq = tbReview.reviewSeq!!
            this.attachUrl = attachUrl
            this.attachType = attachType
            this.vodDuration = vodDuration
        })
        tbReviewAttachFileRepository.save(getTbReviewAttachFile.apply {
            this.reviewSeq = tbReview.reviewSeq!!
            this.attachUrl = attachUrl
            this.attachType = attachType
            this.vodDuration = vodDuration
        })
        tbReviewProdInfoRepository.save(getTbReviewProdInfo.apply {
            this.prodNo = prodNo
            this.orderTotalPoint = 3
            this.totalReviewCount = 1
            this.photoCount = 2
        })
        tbReviewProdInfoInheritRepository.save(getTbReviewProdInfoInherit.apply {
            this.prodNo = prodNo
            this.totalReviewCount = 1
        })

        catalogSnsService.getCatalogReviewsSns(mId, catalogSeq, ReviewSnsSortType.RECENTLY,
                                               1, 10, userAgentType, false)
                .also {
                    // review.count
                    assertEquals(1, it.reviewCount)
                    // review.list
                    assertEquals(1, it.reviews.size)
                    assertEquals(tbReview.reviewSeq!!, it.reviews[0].reviewSeq)
                    assertEquals(true, it.reviews[0].isMine)
                    assertEquals(attachType, it.reviews[0].reviewImages[0].attachType)
                    assertEquals(attachUrl, it.reviews[0].reviewImages[0].vod!!.uri)
                    assertEquals("00:30", it.reviews[0].reviewImages[0].vod!!.duration)
                    // review.page
                    assertEquals(1, it.pagination.page)
                    assertEquals(1, it.pagination.blockEnd)
                    assertEquals(10, it.pagination.limit)
                    assertEquals(1, it.pagination.totalPage)
                }
    }

    @Test
    fun `카탈로그 리뷰노출여부조회 - 캐시 테스트`() {
        val mId = 1111L
        val prodNo = 1234.toBigInteger()
        val catalogSeq = 11L

        givenMember(mId)
        val prod = givenProdAndCatalog(prodNo, catalogSeq)

        tbReviewRepository.save(getTbReview.apply {
            this.prodNo = prodNo
            this.reviewMId = mId
            this.orderSatisfaction = 3
        })

        tbReviewProdInfoInheritRepository.save(getTbReviewProdInfoInherit.apply {
            this.prodNo = prodNo
            this.totalReviewCount = 1
        })

        catalogSnsService.getIsExposeReviewByCtlgSeq(catalogSeq)
                .also {
                    assertEquals(true, it!!)
                }

        tbViewBasicProdInfoRepository.save(prod.apply {
            this.reviewDisp = ReviewExposeFlag.UnExpose
        })

        catalogSnsService.getIsExposeReviewByCtlgSeq(catalogSeq)
                .also {
                    assertEquals(true, it!!)
                }

        Thread.sleep(5000)

        catalogSnsService.getIsExposeReviewByCtlgSeq(catalogSeq)
                .also {
                    assertEquals(false, it!!)
                }

    }

    @Test
    fun `카탈로그 리뷰 전체보기 - 부모상품의 리뷰가 보여야한다`() {
        val mId = 1111L
        val mId2 = 111L
        val prodNo = 1234.toBigInteger()
        val parentProdNo = 123.toBigInteger()
        val catalogSeq = 11L

        givenMember(mId)
        givenMember(mId2)
        givenProdAndCatalog(prodNo, catalogSeq)

        val tbReview = tbReviewRepository.save(getTbReview.apply {
            this.prodNo = prodNo
            this.reviewMId = mId
            this.orderSatisfaction = 3
        })

        val tbParentProdReview = tbReviewRepository.save(getTbReview.apply {
            this.prodNo = parentProdNo
            this.reviewMId = mId
            this.orderSatisfaction = 3
        })

        val attachUrl = "https://internal.example.com/00/aos_sample.mp4"
        val attachType = AttachType.VOD.name
        val vodDuration = 30
        tbReviewAttachFileRepository.save(getTbReviewAttachFile.apply {
            this.reviewSeq = tbReview.reviewSeq!!
            this.attachUrl = attachUrl
            this.attachType = attachType
            this.vodDuration = vodDuration
        })
        tbReviewAttachFileRepository.save(getTbReviewAttachFile.apply {
            this.reviewSeq = tbReview.reviewSeq!!
            this.attachUrl = attachUrl
            this.attachType = attachType
            this.vodDuration = vodDuration
        })
        tbReviewProdInfoRepository.save(getTbReviewProdInfo.apply {
            this.prodNo = prodNo
            this.orderTotalPoint = 3
            this.totalReviewCount = 1
            this.photoCount = 2
        })
        tbReviewProdInfoInheritRepository.save(getTbReviewProdInfoInherit.apply {
            this.prodNo = prodNo
            this.totalReviewCount = 1
        })
        tbReviewProdInfoRepository.save(getTbReviewProdInfo.apply {
            this.prodNo = parentProdNo
            this.orderTotalPoint = 3
            this.totalReviewCount = 1
            this.photoCount = 2
        })
        tbReviewProdInfoInheritRepository.save(getTbReviewProdInfoInherit.apply {
            this.prodNo = parentProdNo
            this.totalReviewCount = 1
        })
        tbViewBasicProdInfoRepository.save(getTbViewBasicProdInfo.apply {
            this.prodNo = parentProdNo
        })

        catalogSnsService.getAllReviewsSns(0, catalogSeq, 10, userAgentType, false).also {
            assertEquals(null, it.isExposeLegacyReview)
            assertEquals(1, it.reviewList.reviewCount)
            assertEquals(1, it.reviewList.reviews.size)

        }
        tbProdParentMappingRepository.save(getTbProdParentMapping.apply {
            this.prodNo = tbReview.prodNo
            this.parentProdNo = tbParentProdReview.prodNo
        })

        catalogSnsService.getAllReviewsSns(0, catalogSeq, 10, userAgentType, true).also {
            // 1 -> 2
            assertEquals(2, it.reviewList.reviews.size)
        }
    }

    @Test
    fun `카탈로그 리뷰 리스트 - 부모상품의 리뷰가 보여야한다`() {
        val mId = 1111L
        val prodNo = 1234.toBigInteger()
        val parentProdNo = 123.toBigInteger()
        val catalogSeq = 11L

        givenMember(mId)
        givenProdAndCatalog(prodNo, catalogSeq)

        val tbReview = tbReviewRepository.save(getTbReview.apply {
            this.prodNo = prodNo
            this.reviewMId = mId
            this.orderSatisfaction = 3
        })
        val tbParentProdReview = tbReviewRepository.save(getTbReview.apply {
            this.prodNo = parentProdNo
            this.reviewMId = mId
            this.orderSatisfaction = 3
        })
        tbReviewRepository.save(getTbReview.apply {
            this.prodNo = parentProdNo
            this.reviewMId = mId
            this.orderSatisfaction = 3
        })


        val attachUrl = "https://internal.example.com/00/aos_sample.mp4"
        val attachType = AttachType.VOD.name
        val vodDuration = 30
        tbReviewAttachFileRepository.save(getTbReviewAttachFile.apply {
            this.reviewSeq = tbReview.reviewSeq!!
            this.attachUrl = attachUrl
            this.attachType = attachType
            this.vodDuration = vodDuration
        })
        tbReviewAttachFileRepository.save(getTbReviewAttachFile.apply {
            this.reviewSeq = tbReview.reviewSeq!!
            this.attachUrl = attachUrl
            this.attachType = attachType
            this.vodDuration = vodDuration
        })
        tbReviewProdInfoRepository.save(getTbReviewProdInfo.apply {
            this.prodNo = prodNo
            this.orderTotalPoint = 3
            this.totalReviewCount = 2
            this.photoCount = 2
        })
        tbReviewProdInfoInheritRepository.save(getTbReviewProdInfoInherit.apply {
            this.prodNo = prodNo
            this.totalReviewCount = 1
        })
        tbReviewProdInfoRepository.save(getTbReviewProdInfo.apply {
            this.prodNo = parentProdNo
            this.orderTotalPoint = 3
            this.totalReviewCount = 1
            this.photoCount = 2
        })
        tbReviewProdInfoInheritRepository.save(getTbReviewProdInfoInherit.apply {
            this.prodNo = parentProdNo
            this.totalReviewCount = 2
        })
        tbViewBasicProdInfoRepository.save(getTbViewBasicProdInfo.apply {
            this.prodNo = parentProdNo
        })



        catalogSnsService.getCatalogReviewsSns(mId, catalogSeq, ReviewSnsSortType.RECENTLY,
                                               1, 10, userAgentType, false, isIncludeParentProd = false)
                .also {
                    // review.count
                    assertEquals(1, it.reviewCount)
                    // review.list
                    assertEquals(1, it.reviews.size)
                    assertEquals(tbReview.reviewSeq!!, it.reviews[0].reviewSeq)
                    assertEquals(true, it.reviews[0].isMine)
                    assertEquals(attachType, it.reviews[0].reviewImages[0].attachType)
                    assertEquals(attachUrl, it.reviews[0].reviewImages[0].vod!!.uri)
                    assertEquals("00:30", it.reviews[0].reviewImages[0].vod!!.duration)
                    // review.page
                    assertEquals(1, it.pagination.page)
                    assertEquals(1, it.pagination.blockEnd)
                    assertEquals(10, it.pagination.limit)
                    assertEquals(1, it.pagination.totalPage)
                }


        // 부모상품 리뷰 추가
        tbProdParentMappingRepository.save(getTbProdParentMapping.apply {
            this.prodNo = tbReview.prodNo
            this.parentProdNo = tbParentProdReview.prodNo
        })
        Thread.sleep(5000L)
        catalogSnsService.getCatalogReviewsSns(mId, catalogSeq, ReviewSnsSortType.RECENTLY,
                                               1, 10, userAgentType, false, isIncludeParentProd = true)
                .also {
                    // 부모상품 리뷰 연결 1->3
                    assertEquals(3, it.reviewCount)
                    assertEquals(3, it.reviews.size)
                }
    }

    @Test
    fun `카탈로그 리뷰 리스트 - 중복 상품의 리뷰를 제거해야 한다 `() {
        val mId = 1111L
        val prodNo = 100.toBigInteger()
        val parentProdNo = 10.toBigInteger()
        val parentProdNo2 = 20.toBigInteger()
        val catalogSeq = 11L

        givenMember(mId)
        givenProdAndCatalog(prodNo, catalogSeq)
        givenProdAndCatalog(parentProdNo, catalogSeq)
        givenProdAndCatalog(parentProdNo2, catalogSeq)

        val tbReview = tbReviewRepository.save(getTbReview.apply {
            this.prodNo = prodNo
            this.reviewMId = mId
            this.orderSatisfaction = 3
        })
        tbReviewRepository.save(getTbReview.apply {
            this.prodNo = parentProdNo
            this.reviewMId = mId
            this.orderSatisfaction = 3
        })
        tbReviewRepository.save(getTbReview.apply {
            this.prodNo = parentProdNo2
            this.reviewMId = mId
            this.orderSatisfaction = 3
        })
        tbReviewProdInfoRepository.save(getTbReviewProdInfo.apply {
            this.prodNo = prodNo
            this.orderTotalPoint = 3
            this.totalReviewCount = 2
            this.photoCount = 2
        })
        tbReviewProdInfoInheritRepository.save(getTbReviewProdInfoInherit.apply {
            this.prodNo = prodNo
            this.totalReviewCount = 1
        })

        tbReviewProdInfoRepository.save(getTbReviewProdInfo.apply {
            this.prodNo = parentProdNo
            this.orderTotalPoint = 3
            this.totalReviewCount = 1
            this.photoCount = 2
        })
        tbReviewProdInfoInheritRepository.save(getTbReviewProdInfoInherit.apply {
            this.prodNo = parentProdNo
            this.totalReviewCount = 2
        })
        tbViewBasicProdInfoRepository.save(getTbViewBasicProdInfo.apply {
            this.prodNo = parentProdNo
        })

        tbReviewProdInfoRepository.save(getTbReviewProdInfo.apply {
            this.prodNo = parentProdNo2
            this.orderTotalPoint = 3
            this.totalReviewCount = 1
            this.photoCount = 2
        })
        tbReviewProdInfoInheritRepository.save(getTbReviewProdInfoInherit.apply {
            this.prodNo = parentProdNo2
            this.totalReviewCount = 2
        })
        tbViewBasicProdInfoRepository.save(getTbViewBasicProdInfo.apply {
            this.prodNo = parentProdNo2
        })

        // 부모상품 리뷰 추가
        tbProdParentMappingRepository.save(getTbProdParentMapping.apply {
            this.prodNo = tbReview.prodNo
            this.parentProdNo = parentProdNo
        })
        tbProdParentMappingRepository.save(getTbProdParentMapping.apply {
            this.prodNo = parentProdNo2
            this.parentProdNo = prodNo
        })

        /*
        prodNo = 100
        parentProdNo = 10
        parentProdNo2 = 20

            자식-부모 관계
            100-10
            20-100

            카탈로그(11) 포함 상품 리스트
            100, 20, 10

            위의 데이터를 조회시
            100, 10, 20이 중복없이 조회되어야 한다.
         */
        catalogSnsService.getCatalogReviewsSns(mId, catalogSeq, ReviewSnsSortType.RECENTLY,
                                               1, 10, userAgentType, false, isIncludeParentProd = true)
                .also {
                    // 중복되지 않으면 3 중복되면 6개
                    assertEquals(3, it.reviewCount)
                    assertEquals(3, it.reviews.size)
                }
    }

}