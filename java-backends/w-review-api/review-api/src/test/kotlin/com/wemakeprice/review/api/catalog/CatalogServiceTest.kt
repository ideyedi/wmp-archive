package com.wemakeprice.review.api.catalog

import com.wemakeprice.review.DefaultObjectCreator
import com.wemakeprice.review.DefaultObjectCreator.getTbReview
import com.wemakeprice.review.DefaultObjectCreator.getTbReviewAttachFile
import com.wemakeprice.review.DefaultObjectCreator.getTbReviewProdInfo
import com.wemakeprice.review.DefaultObjectCreator.getTbReviewProdInfoInherit
import com.wemakeprice.review.DefaultObjectCreator.getTbUser
import com.wemakeprice.review.DefaultObjectCreator.getTbViewBasicMemberInfo
import com.wemakeprice.review.DefaultObjectCreator.getTbViewBasicProdInfo
import com.wemakeprice.review.DefaultObjectCreator.getWsinCtlgBuycdtSetProdMapping
import com.wemakeprice.review.abstracts.ReviewControllerTestAbstract
import com.wemakeprice.review.common.constants.CatalogExposureUnitType
import com.wemakeprice.review.common.constants.ProductStatus
import com.wemakeprice.review.common.enums.Review20SortType
import com.wemakeprice.review.common.enums.Review20ViewScoreType
import com.wemakeprice.review.common.enums.WmpUserAgentType
import com.wemakeprice.review.config.RedisCacheConfig
import com.wemakeprice.review.dao.wmp_review.entity.TbReview
import com.wemakeprice.review.dao.wmp_review.entity.TbReviewAttachFile
import com.wemakeprice.review.dao.wmp_review.entity.TbViewBasicMemberInfo
import com.wemakeprice.review.dao.wmp_review.entity.TbViewBasicProdInfo
import com.wemakeprice.review.dao.wmp_review.repository.*
import com.wemakeprice.review.lib.toDate
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.data.redis.cache.RedisCacheManager
import java.math.BigInteger
import java.time.LocalDate
import kotlin.test.assertEquals

class CatalogServiceTest : ReviewControllerTestAbstract() {
    @Autowired
    private lateinit var catalogService: CatalogService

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
    private lateinit var tbViewMngRestrictionInfoRepository: TbViewMngRestrictionInfoRepository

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
        tbViewMngRestrictionInfoRepository.deleteAllInBatch()
        wsinCtlgBuycdtSetProdMappingRepository.deleteAllInBatch()
        tbProdParentMappingRepository.deleteAllInBatch()

        clearAllCache()
    }

    fun clearAllCache() {
        redisCacheManager.getCache(RedisCacheConfig.CATALOG_REVIEWS_CACHE_KEY)?.clear()
        redisCacheManager.getCache(RedisCacheConfig.CATALOG_SATISFACTION_RATES_CACHE_KEY)?.clear()
        redisCacheManager.getCache(RedisCacheConfig.CATALOG_REVIEW_COUNTS_CACHE_KEY)?.clear()
        redisCacheManager.getCache(RedisCacheConfig.CATALOG_PHOTO_REVIEW_COUNTS_CACHE_KEY)?.clear()
        redisCacheManager.getCache(RedisCacheConfig.CATALOG_ORIGIN_REVIEW_COUNTS_CACHE_KEY)?.clear()
    }

    @Test
    fun `카탈로그 번호가 없으면 빈 객체가 리턴돼야 한다`() {
        catalogService.getAllReviews(0, 0, 10, userAgentType).also {
            assertEquals(null, it.isExposeLegacyReview)
            assertEquals(true, it.isExposeReview)
            assertEquals(0F, it.satisfactionRate.satisfaction)
            assertEquals(0, it.satisfactionRate.rateItems.size)
            assertEquals(0, it.reviewList.reviewCount)
            assertEquals(0, it.reviewList.photoReviewCount)
            assertEquals(0, it.reviewList.reviews.size)
            assertEquals(0, it.photoReviewList.photoReviewCount)
            assertEquals(0, it.photoReviewList.photoReviewImages.size)
        }
    }

    @Test
    fun `mId가 없어도 검색은 가능해야 한다`() {
        val mId = 1111L
        val prodNo = 1234.toBigInteger()
        val catalogSeq = 11L

        tbUserRepository.save(getTbUser.apply {
            this.mId = mId
        })
        val tbReview = tbReviewRepository.save(getTbReview.apply {
            this.prodNo = prodNo
            this.reviewMId = mId
            this.orderSatisfaction = 3
        })
        tbReviewAttachFileRepository.save(getTbReviewAttachFile.apply {
            this.reviewSeq = tbReview.reviewSeq!!
        })
        tbReviewAttachFileRepository.save(getTbReviewAttachFile.apply {
            this.reviewSeq = tbReview.reviewSeq!!
        })
        tbReviewProdInfoRepository.save(getTbReviewProdInfo.apply {
            this.prodNo = prodNo
            this.orderTotalPoint = 3
            this.totalReviewCount = 1
            this.photoCount = 2

            this.originOrderTotalPoint = 3
            this.originTotalReviewCount = 1
            this.originPhotoCount = 2
        })
        tbReviewProdInfoInheritRepository.save(getTbReviewProdInfoInherit.apply {
            this.prodNo = prodNo
            this.totalReviewCount = 1
        })
        tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo.apply {
            this.mId = mId
        })
        tbViewBasicProdInfoRepository.save(getTbViewBasicProdInfo.apply {
            this.prodNo = prodNo
        })
        wsinCtlgBuycdtSetProdMappingRepository.save(getWsinCtlgBuycdtSetProdMapping.apply {
            this.prodNo = prodNo
            this.ctlgSeq = catalogSeq
        })

        catalogService.getAllReviews(0, catalogSeq, 10, userAgentType).also {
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
            assertEquals(2, it.reviewList.photoReviewCount)
            assertEquals(1, it.reviewList.reviews.size)
            assertEquals(false, it.reviewList.reviews[0].isMine)
            assertEquals(2, it.photoReviewList.photoReviewCount)
            assertEquals(2, it.photoReviewList.photoReviewImages.size)
        }
    }

    @Test
    fun `본인의 리뷰면 isMine = true 가 돼야 한다`() {
        val mId = 1111L
        val prodNo = 1234.toBigInteger()
        val catalogSeq = 11L

        tbUserRepository.save(getTbUser.apply {
            this.mId = mId
        })
        val tbReview = tbReviewRepository.save(getTbReview.apply {
            this.prodNo = prodNo
            this.reviewMId = mId
            this.orderSatisfaction = 3
        })
        tbReviewAttachFileRepository.saveAll(listOf(
                getTbReviewAttachFile.apply {
                    this.reviewSeq = tbReview.reviewSeq!!
                },
                getTbReviewAttachFile.apply {
                    this.reviewSeq = tbReview.reviewSeq!!
                }
        ))
        tbReviewProdInfoRepository.save(getTbReviewProdInfo.apply {
            this.prodNo = prodNo
            this.orderTotalPoint = 3
            this.totalReviewCount = 1
            this.photoCount = 2

            this.originOrderTotalPoint = 3
            this.originTotalReviewCount = 1
            this.originPhotoCount = 2
        })
        tbReviewProdInfoInheritRepository.save(getTbReviewProdInfoInherit.apply {
            this.prodNo = prodNo
            this.totalReviewCount = 1
        })
        tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo.apply {
            this.mId = mId
        })
        tbViewBasicProdInfoRepository.save(getTbViewBasicProdInfo.apply {
            this.prodNo = prodNo
        })
        wsinCtlgBuycdtSetProdMappingRepository.save(getWsinCtlgBuycdtSetProdMapping.apply {
            this.prodNo = prodNo
            this.ctlgSeq = catalogSeq
        })

        catalogService.getAllReviews(mId, catalogSeq, 10, userAgentType).also {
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
            assertEquals(2, it.reviewList.photoReviewCount)
            assertEquals(1, it.reviewList.reviews.size)
            assertEquals(true, it.reviewList.reviews[0].isMine)
            assertEquals(2, it.photoReviewList.photoReviewCount)
            assertEquals(2, it.photoReviewList.photoReviewImages.size)
        }
    }

    @Test
    fun `전체 검색은 캐시가 적용돼야 한다`() {
        val catalogId = 1111L
        val prodNo = 10001875.toBigInteger()
        val prodNo2 = 10001876.toBigInteger()

        wsinCtlgBuycdtSetProdMappingRepository.saveAll(listOf(
                getWsinCtlgBuycdtSetProdMapping.apply {
                    this.ctlgSeq = catalogId
                    this.prodNo = prodNo
                },
                getWsinCtlgBuycdtSetProdMapping.apply {
                    this.ctlgSeq = catalogId
                    this.prodNo = prodNo2
                }
        ))

        val tbReviews = tbReviewRepository.saveAll(listOf(
                getTbReview.apply {
                    this.prodNo = prodNo
                },
                getTbReview.apply {
                    this.prodNo = prodNo
                },
                getTbReview.apply {
                    this.prodNo = prodNo2
                }
        ))
        val tbReviewAttachFiles = tbReviewAttachFileRepository.saveAll(listOf(
                getTbReviewAttachFile.apply {
                    this.reviewSeq = tbReviews[2].reviewSeq!!
                    this.sortNo = 1
                },
                getTbReviewAttachFile.apply {
                    this.reviewSeq = tbReviews[2].reviewSeq!!
                    this.sortNo = 2
                },
                getTbReviewAttachFile.apply {
                    this.reviewSeq = tbReviews[0].reviewSeq!!
                    this.sortNo = 1
                },
                getTbReviewAttachFile.apply {
                    this.reviewSeq = tbReviews[2].reviewSeq!!
                    this.sortNo = 3
                },
                getTbReviewAttachFile.apply {
                    this.reviewSeq = tbReviews[0].reviewSeq!!
                    this.sortNo = 2
                }
        ))

        tbReviewProdInfoRepository.saveAll(listOf(
                getTbReviewProdInfo.apply {
                    this.prodNo = prodNo
                    this.totalReviewCount = 0
                    this.photoCount = 0

                    this.originPhotoCount = 0
                    this.originTotalReviewCount = 0
                },
                getTbReviewProdInfo.apply {
                    this.prodNo = prodNo2
                    this.totalReviewCount = 0
                    this.photoCount = 0

                    this.originPhotoCount = 0
                    this.originTotalReviewCount = 0
                }
        ))

        tbReviewProdInfoInheritRepository.saveAll(listOf(
                getTbReviewProdInfoInherit.apply {
                    this.prodNo = prodNo
                    this.totalReviewCount = 6
                },
                getTbReviewProdInfoInherit.apply {
                    this.prodNo = prodNo2
                    this.totalReviewCount = 2
                }
        ))

        tbUserRepository.save(getTbUser.apply {
            mId = 1345895
        })
        tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo.apply {
            mId = 1345895
        })

        tbViewBasicProdInfoRepository.saveAll(listOf(
                getTbViewBasicProdInfo.apply {
                    this.prodNo = prodNo
                },
                getTbViewBasicProdInfo.apply {
                    this.prodNo = prodNo2
                }
        ))

        catalogService.getAllReviews(0, catalogId, 10, userAgentType).also {
            assertEquals(null, it.dealId)
            assertEquals(null, it.optionId)
            assertEquals(null, it.isExposeLegacyReview)
            assertEquals(0, it.legacyReviewCount)
            assertEquals(true, it.isExposeReview)
            assertEquals(0F, it.satisfactionRate.satisfaction)
            assertEquals(0, it.satisfactionRate.rateItems.size)
            assertEquals(0, it.reviewList.reviewCount)
            assertEquals(0, it.reviewList.photoReviewCount)
            assertEquals(0, it.reviewList.reviews.size)
            assertEquals(0, it.photoReviewList.photoReviewCount)
            assertEquals(0, it.photoReviewList.photoReviewImages.size)
        }

        tbReviewProdInfoRepository.saveAll(listOf(
                getTbReviewProdInfo.apply {
                    this.prodNo = prodNo
                    this.totalReviewCount = 2
                    this.photoCount = 2

                    this.originTotalReviewCount = 2
                    this.originPhotoCount = 2
                },
                getTbReviewProdInfo.apply {
                    this.prodNo = prodNo2
                    this.totalReviewCount = 1
                    this.photoCount = 3

                    this.originTotalReviewCount = 1
                    this.originPhotoCount = 3
                }
        ))

        catalogService.getAllReviews(0, catalogId, 10, userAgentType).also {
            assertEquals(null, it.dealId)
            assertEquals(null, it.optionId)
            assertEquals(null, it.isExposeLegacyReview)
            assertEquals(0, it.legacyReviewCount)
            assertEquals(true, it.isExposeReview)
            assertEquals(0F, it.satisfactionRate.satisfaction)
            assertEquals(0, it.satisfactionRate.rateItems.size)
            assertEquals(0, it.reviewList.reviewCount)
            assertEquals(0, it.reviewList.photoReviewCount)
            assertEquals(0, it.reviewList.reviews.size)
            assertEquals(0, it.photoReviewList.photoReviewCount)
            assertEquals(0, it.photoReviewList.photoReviewImages.size)
        }

        Thread.sleep(5000)

        catalogService.getAllReviews(0, catalogId, 10, userAgentType).also {
            assertEquals(3, it.reviewList.reviewCount)
            assertEquals(5, it.reviewList.photoReviewCount)
            assertEquals(3, it.reviewList.reviews.size)
            assertEquals(tbReviews[2].reviewSeq!!, it.reviewList.reviews[0].reviewSeq)
            assertEquals(tbReviews[1].reviewSeq!!, it.reviewList.reviews[1].reviewSeq)
            assertEquals(tbReviews[0].reviewSeq!!, it.reviewList.reviews[2].reviewSeq)
            assertEquals(5, it.photoReviewList.photoReviewCount)
            assertEquals(5, it.photoReviewList.photoReviewImages.size)
            assertEquals(tbReviewAttachFiles[0].attachSeq!!, it.photoReviewList.photoReviewImages[0].attachSeq)
            assertEquals(tbReviewAttachFiles[1].attachSeq!!, it.photoReviewList.photoReviewImages[1].attachSeq)
            assertEquals(tbReviewAttachFiles[3].attachSeq!!, it.photoReviewList.photoReviewImages[2].attachSeq)
            assertEquals(tbReviewAttachFiles[2].attachSeq!!, it.photoReviewList.photoReviewImages[3].attachSeq)
            assertEquals(tbReviewAttachFiles[4].attachSeq!!, it.photoReviewList.photoReviewImages[4].attachSeq)
        }
    }

    @Test
    fun `카탈로그 유닛 타입이 CATALG가 아니면 카탈로그 보기 조건에서 제외해야 한다`() {
        val mId = 1111L
        val prodNo = 1234.toBigInteger()
        val prodNo2 = 1235.toBigInteger()
        val prodNo3 = 1236.toBigInteger()
        val catalogSeq = 11L

        tbUserRepository.save(getTbUser.apply {
            this.mId = mId
        })
        val tbReviews = tbReviewRepository.saveAll(listOf(
                getTbReview.apply {
                    this.prodNo = prodNo
                    this.reviewMId = mId
                    this.orderSatisfaction = 1
                },
                getTbReview.apply {
                    this.prodNo = prodNo2
                    this.reviewMId = mId
                    this.orderSatisfaction = 2
                },
                getTbReview.apply {
                    this.prodNo = prodNo3
                    this.reviewMId = mId
                    this.orderSatisfaction = 4
                }
        ))

        val tbReviewAttachFiles = tbReviewAttachFileRepository.saveAll(
                mutableListOf<TbReviewAttachFile>().apply {
                    addAll(getTbReviewAttachFileList(tbReviews[0].reviewSeq!!, 2))
                    addAll(getTbReviewAttachFileList(tbReviews[1].reviewSeq!!, 3))
                    addAll(getTbReviewAttachFileList(tbReviews[2].reviewSeq!!, 6))
                }
        )
        tbReviewProdInfoRepository.saveAll(listOf(
                getTbReviewProdInfo.apply {
                    this.prodNo = prodNo
                    this.orderTotalPoint = 1
                    this.totalReviewCount = 1
                    this.photoCount = 2

                    this.originOrderTotalPoint = 1
                    this.originTotalReviewCount = 1
                    this.originPhotoCount = 2
                },
                getTbReviewProdInfo.apply {
                    this.prodNo = prodNo2
                    this.orderTotalPoint = 2
                    this.totalReviewCount = 1
                    this.photoCount = 3

                    this.originOrderTotalPoint = 2
                    this.originTotalReviewCount = 1
                    this.originPhotoCount = 3
                },
                getTbReviewProdInfo.apply {
                    this.prodNo = prodNo3
                    this.orderTotalPoint = 4
                    this.totalReviewCount = 1
                    this.photoCount = 6

                    this.originOrderTotalPoint = 4
                    this.originTotalReviewCount = 1
                    this.originPhotoCount = 6
                }
        ))
        tbReviewProdInfoInheritRepository.saveAll(listOf(
                getTbReviewProdInfoInherit.apply {
                    this.prodNo = prodNo
                    this.totalReviewCount = 5
                },
                getTbReviewProdInfoInherit.apply {
                    this.prodNo = prodNo2
                    this.totalReviewCount = 6
                },
                getTbReviewProdInfoInherit.apply {
                    this.prodNo = prodNo3
                    this.totalReviewCount = 7
                }
        ))
        tbViewBasicMemberInfoRepository.save(
                getTbViewBasicMemberInfo.apply {
                    this.mId = mId
                }
        )
        tbViewBasicProdInfoRepository.saveAll(listOf(
                getTbViewBasicProdInfo.apply {
                    this.prodNo = prodNo
                },
                getTbViewBasicProdInfo.apply {
                    this.prodNo = prodNo2
                },
                getTbViewBasicProdInfo.apply {
                    this.prodNo = prodNo3
                }
        ))
        wsinCtlgBuycdtSetProdMappingRepository.saveAll(listOf(
                getWsinCtlgBuycdtSetProdMapping.apply {
                    this.prodNo = prodNo
                    this.ctlgSeq = catalogSeq
                    this.exposureUnitType = null
                },
                getWsinCtlgBuycdtSetProdMapping.apply {
                    this.prodNo = prodNo2
                    this.ctlgSeq = catalogSeq
                    this.exposureUnitType = CatalogExposureUnitType.PRODUCT
                },
                getWsinCtlgBuycdtSetProdMapping.apply {
                    this.prodNo = prodNo3
                    this.ctlgSeq = catalogSeq
                    this.exposureUnitType = CatalogExposureUnitType.CATALOG
                }
        ))

        catalogService.getAllReviews(mId, catalogSeq, 10, userAgentType).also {
            assertEquals(null, it.isExposeLegacyReview)
            assertEquals(true, it.isExposeReview)
            assertEquals(0, it.legacyReviewCount)
            // satisfaction
            assertEquals(4F, it.satisfactionRate.satisfaction)
            assertEquals("5점", it.satisfactionRate.rateItems[0].itemName)
            assertEquals(0, it.satisfactionRate.rateItems[0].percentage)
            assertEquals("4점", it.satisfactionRate.rateItems[1].itemName)
            assertEquals(100, it.satisfactionRate.rateItems[1].percentage)
            assertEquals("3점", it.satisfactionRate.rateItems[2].itemName)
            assertEquals(0, it.satisfactionRate.rateItems[2].percentage)
            assertEquals("2점", it.satisfactionRate.rateItems[3].itemName)
            assertEquals(0, it.satisfactionRate.rateItems[3].percentage)
            assertEquals("1점", it.satisfactionRate.rateItems[4].itemName)
            assertEquals(0, it.satisfactionRate.rateItems[4].percentage)

            // review.count
            assertEquals(1, it.reviewList.reviewCount)
            assertEquals(6, it.reviewList.photoReviewCount)
            // review.list
            assertEquals(1, it.reviewList.reviews.size)
            assertEquals(tbReviews[2].reviewSeq!!, it.reviewList.reviews[0].reviewSeq)
            assertEquals(true, it.reviewList.reviews[0].isMine)
            // review.page
            assertEquals(1, it.reviewList.pagination.page)
            assertEquals(1, it.reviewList.pagination.blockEnd)
            assertEquals(10, it.reviewList.pagination.limit)
            assertEquals(1, it.reviewList.pagination.totalPage)

            // photo.count
            assertEquals(6, it.photoReviewList.photoReviewCount)
            // photo.list
            assertEquals(6, it.photoReviewList.photoReviewImages.size)
            assertEquals(tbReviewAttachFiles[5].attachSeq!!, it.photoReviewList.photoReviewImages[0].attachSeq)
            assertEquals(tbReviewAttachFiles[10].attachSeq!!, it.photoReviewList.photoReviewImages[5].attachSeq)
            // photo.page
            assertEquals(1, it.photoReviewList.pagination!!.page)
            assertEquals(1, it.photoReviewList.pagination!!.blockEnd)
            assertEquals(20, it.photoReviewList.pagination!!.limit)
            assertEquals(1, it.photoReviewList.pagination!!.totalPage)
        }
    }

    @Test
    fun `카탈로그 전체 보기는 limit에 따라 리턴 개수가 바뀌어야 한다`() {
        val mId = 1111L
        val tempMId1 = 12L
        val tempMId2 = 123L
        val prodNo = 1234.toBigInteger()
        val prodNo2 = 1235.toBigInteger()
        val catalogSeq = 11L

        tbUserRepository.save(getTbUser.apply {
            this.mId = mId
        })
        tbUserRepository.save(getTbUser.apply {
            this.mId = tempMId1
        })
        tbUserRepository.save(getTbUser.apply {
            this.mId = tempMId2
        })
        val tbReviews = tbReviewRepository.saveAll(listOf(
                getTbReview.apply {
                    this.prodNo = prodNo
                    this.reviewMId = mId
                    this.orderSatisfaction = 4
                },
                getTbReview.apply {
                    this.prodNo = prodNo
                    this.reviewMId = tempMId1
                    this.orderSatisfaction = 1
                },
                getTbReview.apply {
                    this.prodNo = prodNo2
                    this.reviewMId = tempMId2
                    this.orderSatisfaction = 4
                }
        ))

        val tbReviewAttachFiles = tbReviewAttachFileRepository.saveAll(
                mutableListOf<TbReviewAttachFile>().apply {
                    addAll(getTbReviewAttachFileList(tbReviews[0].reviewSeq!!, 8))
                    addAll(getTbReviewAttachFileList(tbReviews[1].reviewSeq!!, 7))
                    addAll(getTbReviewAttachFileList(tbReviews[2].reviewSeq!!, 6))
                }
        )
        tbReviewProdInfoRepository.save(getTbReviewProdInfo.apply {
            this.prodNo = prodNo
            this.orderTotalPoint = 5
            this.totalReviewCount = 2
            this.photoCount = 15

            this.originOrderTotalPoint = 5
            this.originTotalReviewCount = 2
            this.originPhotoCount = 15
        })
        tbReviewProdInfoRepository.save(getTbReviewProdInfo.apply {
            this.prodNo = prodNo2
            this.orderTotalPoint = 4
            this.totalReviewCount = 1
            this.photoCount = 6

            this.originOrderTotalPoint = 4
            this.originTotalReviewCount = 1
            this.originPhotoCount = 6
        })
        tbReviewProdInfoInheritRepository.save(getTbReviewProdInfoInherit.apply {
            this.prodNo = prodNo
            this.totalReviewCount = 1
        })
        tbReviewProdInfoInheritRepository.save(getTbReviewProdInfoInherit.apply {
            this.prodNo = prodNo2
            this.totalReviewCount = 2
        })
        tbViewBasicMemberInfoRepository.saveAll(listOf(
                getTbViewBasicMemberInfo.apply {
                    this.mId = mId
                },
                getTbViewBasicMemberInfo.apply {
                    this.mId = tempMId1
                },
                getTbViewBasicMemberInfo.apply {
                    this.mId = tempMId2
                }
        ))
        tbViewBasicProdInfoRepository.save(getTbViewBasicProdInfo.apply {
            this.prodNo = prodNo
        })
        tbViewBasicProdInfoRepository.save(getTbViewBasicProdInfo.apply {
            this.prodNo = prodNo2
        })
        wsinCtlgBuycdtSetProdMappingRepository.save(getWsinCtlgBuycdtSetProdMapping.apply {
            this.prodNo = prodNo
            this.ctlgSeq = catalogSeq
        })
        wsinCtlgBuycdtSetProdMappingRepository.save(getWsinCtlgBuycdtSetProdMapping.apply {
            this.prodNo = prodNo2
            this.ctlgSeq = catalogSeq
        })

        catalogService.getAllReviews(mId, catalogSeq, 10, userAgentType).also {
            assertEquals(null, it.isExposeLegacyReview)
            assertEquals(true, it.isExposeReview)
            assertEquals(0, it.legacyReviewCount)
            // satisfaction
            assertEquals(3F, it.satisfactionRate.satisfaction)
            assertEquals("5점", it.satisfactionRate.rateItems[0].itemName)
            assertEquals(0, it.satisfactionRate.rateItems[0].percentage)
            assertEquals("4점", it.satisfactionRate.rateItems[1].itemName)
            assertEquals(67, it.satisfactionRate.rateItems[1].percentage)
            assertEquals("3점", it.satisfactionRate.rateItems[2].itemName)
            assertEquals(0, it.satisfactionRate.rateItems[2].percentage)
            assertEquals("2점", it.satisfactionRate.rateItems[3].itemName)
            assertEquals(0, it.satisfactionRate.rateItems[3].percentage)
            assertEquals("1점", it.satisfactionRate.rateItems[4].itemName)
            assertEquals(33, it.satisfactionRate.rateItems[4].percentage)

            // review.count
            assertEquals(3, it.reviewList.reviewCount)
            assertEquals(21, it.reviewList.photoReviewCount)
            // review.list
            assertEquals(3, it.reviewList.reviews.size)
            assertEquals(tbReviews[2].reviewSeq!!, it.reviewList.reviews[0].reviewSeq)
            assertEquals(false, it.reviewList.reviews[0].isMine)
            assertEquals(tbReviews[1].reviewSeq!!, it.reviewList.reviews[1].reviewSeq)
            assertEquals(false, it.reviewList.reviews[1].isMine)
            assertEquals(tbReviews[0].reviewSeq!!, it.reviewList.reviews[2].reviewSeq)
            assertEquals(true, it.reviewList.reviews[2].isMine)
            // review.page
            assertEquals(1, it.reviewList.pagination.page)
            assertEquals(1, it.reviewList.pagination.blockEnd)
            assertEquals(10, it.reviewList.pagination.limit)
            assertEquals(1, it.reviewList.pagination.totalPage)

            // photo.count
            assertEquals(21, it.photoReviewList.photoReviewCount)
            // photo.list
            assertEquals(20, it.photoReviewList.photoReviewImages.size)
            assertEquals(tbReviewAttachFiles[15].attachSeq!!, it.photoReviewList.photoReviewImages[0].attachSeq)
            assertEquals(false, it.photoReviewList.photoReviewImages[0].isMine)
            assertEquals(tbReviewAttachFiles[8].attachSeq!!, it.photoReviewList.photoReviewImages[6].attachSeq)
            assertEquals(false, it.photoReviewList.photoReviewImages[6].isMine)
            assertEquals(tbReviewAttachFiles[0].attachSeq!!, it.photoReviewList.photoReviewImages[13].attachSeq)
            assertEquals(true, it.photoReviewList.photoReviewImages[13].isMine)
            // photo.page
            assertEquals(1, it.photoReviewList.pagination!!.page)
            assertEquals(2, it.photoReviewList.pagination!!.blockEnd)
            assertEquals(20, it.photoReviewList.pagination!!.limit)
            assertEquals(2, it.photoReviewList.pagination!!.totalPage)
        }

        catalogService.getAllReviews(mId, catalogSeq, 2, userAgentType).also {
            assertEquals(null, it.isExposeLegacyReview)
            assertEquals(true, it.isExposeReview)
            assertEquals(0, it.legacyReviewCount)
            // satisfaction
            assertEquals(3F, it.satisfactionRate.satisfaction)
            assertEquals("5점", it.satisfactionRate.rateItems[0].itemName)
            assertEquals(0, it.satisfactionRate.rateItems[0].percentage)
            assertEquals("4점", it.satisfactionRate.rateItems[1].itemName)
            assertEquals(67, it.satisfactionRate.rateItems[1].percentage)
            assertEquals("3점", it.satisfactionRate.rateItems[2].itemName)
            assertEquals(0, it.satisfactionRate.rateItems[2].percentage)
            assertEquals("2점", it.satisfactionRate.rateItems[3].itemName)
            assertEquals(0, it.satisfactionRate.rateItems[3].percentage)
            assertEquals("1점", it.satisfactionRate.rateItems[4].itemName)
            assertEquals(33, it.satisfactionRate.rateItems[4].percentage)

            // review.count
            assertEquals(3, it.reviewList.reviewCount)
            assertEquals(21, it.reviewList.photoReviewCount)
            // review.list
            assertEquals(2, it.reviewList.reviews.size)
            assertEquals(tbReviews[2].reviewSeq!!, it.reviewList.reviews[0].reviewSeq)
            assertEquals(false, it.reviewList.reviews[0].isMine)
            assertEquals(tbReviews[1].reviewSeq!!, it.reviewList.reviews[1].reviewSeq)
            assertEquals(false, it.reviewList.reviews[1].isMine)
            // review.page
            assertEquals(1, it.reviewList.pagination.page)
            assertEquals(2, it.reviewList.pagination.blockEnd)
            assertEquals(2, it.reviewList.pagination.limit)
            assertEquals(2, it.reviewList.pagination.totalPage)

            // photo.count
            assertEquals(21, it.photoReviewList.photoReviewCount)
            // photo.list
            assertEquals(20, it.photoReviewList.photoReviewImages.size)
            assertEquals(tbReviewAttachFiles[15].attachSeq!!, it.photoReviewList.photoReviewImages[0].attachSeq)
            assertEquals(false, it.photoReviewList.photoReviewImages[0].isMine)
            assertEquals(tbReviewAttachFiles[8].attachSeq!!, it.photoReviewList.photoReviewImages[6].attachSeq)
            assertEquals(false, it.photoReviewList.photoReviewImages[6].isMine)
            assertEquals(tbReviewAttachFiles[0].attachSeq!!, it.photoReviewList.photoReviewImages[13].attachSeq)
            assertEquals(true, it.photoReviewList.photoReviewImages[13].isMine)
            // photo.page
            assertEquals(1, it.photoReviewList.pagination!!.page)
            assertEquals(2, it.photoReviewList.pagination!!.blockEnd)
            assertEquals(20, it.photoReviewList.pagination!!.limit)
            assertEquals(2, it.photoReviewList.pagination!!.totalPage)
        }
    }

    @Test
    fun `리뷰 더 보기는 정렬 조건에 따라 반환값이 바뀌어야 한다`() {
        val mId = 1111L
        val tempMId1 = 12L
        val tempMId2 = 123L
        val prodNo = 1234.toBigInteger()
        val prodNo2 = 1235.toBigInteger()
        val catalogSeq = 11L

        tbUserRepository.save(getTbUser.apply {
            this.mId = mId
        })
        tbUserRepository.save(getTbUser.apply {
            this.mId = tempMId1
        })
        tbUserRepository.save(getTbUser.apply {
            this.mId = tempMId2
        })
        val tbReviews = tbReviewRepository.saveAll(listOf(
                getTbReview.apply {
                    this.prodNo = prodNo
                    this.reviewMId = mId
                    this.orderSatisfaction = 4
                    this.score = 40F
                },
                getTbReview.apply {
                    this.prodNo = prodNo
                    this.reviewMId = tempMId1
                    this.orderSatisfaction = 1
                    this.score = 35F
                },
                getTbReview.apply {
                    this.prodNo = prodNo2
                    this.reviewMId = tempMId2
                    this.orderSatisfaction = 4
                    this.score = 11F
                },
                getTbReview.apply {
                    this.prodNo = prodNo
                    this.reviewMId = mId
                    this.orderSatisfaction = 5
                    this.score = 32F
                },
                getTbReview.apply {
                    this.prodNo = prodNo2
                    this.reviewMId = tempMId2
                    this.orderSatisfaction = 1
                    this.score = 15F
                },
                getTbReview.apply {
                    this.prodNo = prodNo
                    this.reviewMId = tempMId2
                    this.orderSatisfaction = 1
                    this.score = 23F
                },
                getTbReview.apply {
                    this.prodNo = prodNo
                    this.reviewMId = mId
                    this.orderSatisfaction = 3
                    this.score = 28F
                },
                getTbReview.apply {
                    this.prodNo = prodNo2
                    this.reviewMId = mId
                    this.orderSatisfaction = 2
                    this.score = 40F
                }
        ))

        tbReviewProdInfoRepository.save(getTbReviewProdInfo.apply {
            this.prodNo = prodNo
            this.orderTotalPoint = 14
            this.totalReviewCount = 5
            this.photoCount = 0

            this.originOrderTotalPoint = 14
            this.originTotalReviewCount = 5
            this.originPhotoCount = 0
        })
        tbReviewProdInfoRepository.save(getTbReviewProdInfo.apply {
            this.prodNo = prodNo2
            this.orderTotalPoint = 7
            this.totalReviewCount = 3
            this.photoCount = 0

            this.originOrderTotalPoint = 7
            this.originTotalReviewCount = 3
            this.originPhotoCount = 0
        })
        tbViewBasicMemberInfoRepository.saveAll(listOf(
                getTbViewBasicMemberInfo.apply {
                    this.mId = mId
                },
                getTbViewBasicMemberInfo.apply {
                    this.mId = tempMId1
                },
                getTbViewBasicMemberInfo.apply {
                    this.mId = tempMId2
                }
        ))
        tbViewBasicProdInfoRepository.save(getTbViewBasicProdInfo.apply {
            this.prodNo = prodNo
        })
        tbViewBasicProdInfoRepository.save(getTbViewBasicProdInfo.apply {
            this.prodNo = prodNo2
        })
        wsinCtlgBuycdtSetProdMappingRepository.save(getWsinCtlgBuycdtSetProdMapping.apply {
            this.prodNo = prodNo
            this.ctlgSeq = catalogSeq
        })
        wsinCtlgBuycdtSetProdMappingRepository.save(getWsinCtlgBuycdtSetProdMapping.apply {
            this.prodNo = prodNo2
            this.ctlgSeq = catalogSeq
        })

        catalogService.getCatalogReviews(mId,
                                         catalogSeq,
                                         Review20SortType.RECENTLY,
                                         Review20ViewScoreType.TOTAL,
                                         1,
                                         10,
                                         userAgentType)
                .also {
                    // review.count
                    assertEquals(8, it.reviewCount)
                    assertEquals(0, it.photoReviewCount)
                    // review.list
                    assertEquals(8, it.reviews.size)
                    assertEquals(tbReviews[7].reviewSeq!!, it.reviews[0].reviewSeq)
                    assertEquals(true, it.reviews[0].isMine)
                    assertEquals(tbReviews[6].reviewSeq!!, it.reviews[1].reviewSeq)
                    assertEquals(true, it.reviews[1].isMine)
                    assertEquals(tbReviews[5].reviewSeq!!, it.reviews[2].reviewSeq)
                    assertEquals(false, it.reviews[2].isMine)
                    assertEquals(tbReviews[4].reviewSeq!!, it.reviews[3].reviewSeq)
                    assertEquals(false, it.reviews[3].isMine)
                    assertEquals(tbReviews[3].reviewSeq!!, it.reviews[4].reviewSeq)
                    assertEquals(true, it.reviews[4].isMine)
                    assertEquals(tbReviews[2].reviewSeq!!, it.reviews[5].reviewSeq)
                    assertEquals(false, it.reviews[5].isMine)
                    assertEquals(tbReviews[1].reviewSeq!!, it.reviews[6].reviewSeq)
                    assertEquals(false, it.reviews[6].isMine)
                    assertEquals(tbReviews[0].reviewSeq!!, it.reviews[7].reviewSeq)
                    assertEquals(true, it.reviews[7].isMine)
                    // review.page
                    assertEquals(1, it.pagination.page)
                    assertEquals(1, it.pagination.blockEnd)
                    assertEquals(10, it.pagination.limit)
                    assertEquals(1, it.pagination.totalPage)
                }

        catalogService.getCatalogReviews(mId,
                                         catalogSeq,
                                         Review20SortType.BEST,
                                         Review20ViewScoreType.TOTAL,
                                         1,
                                         10,
                                         userAgentType)
                .also {
                    // review.count
                    assertEquals(8, it.reviewCount)
                    assertEquals(0, it.photoReviewCount)
                    // review.list
                    assertEquals(8, it.reviews.size)
                    assertEquals(tbReviews[7].reviewSeq!!, it.reviews[0].reviewSeq)
                    assertEquals(tbReviews[0].reviewSeq!!, it.reviews[1].reviewSeq)
                    assertEquals(tbReviews[1].reviewSeq!!, it.reviews[2].reviewSeq)
                    assertEquals(tbReviews[3].reviewSeq!!, it.reviews[3].reviewSeq)
                    assertEquals(tbReviews[6].reviewSeq!!, it.reviews[4].reviewSeq)
                    assertEquals(tbReviews[5].reviewSeq!!, it.reviews[5].reviewSeq)
                    assertEquals(tbReviews[4].reviewSeq!!, it.reviews[6].reviewSeq)
                    assertEquals(tbReviews[2].reviewSeq!!, it.reviews[7].reviewSeq)
                    // review.page
                    assertEquals(1, it.pagination.page)
                    assertEquals(1, it.pagination.blockEnd)
                    assertEquals(10, it.pagination.limit)
                    assertEquals(1, it.pagination.totalPage)
                }
    }

    @Test
    fun `리뷰 더 보기는 평점 조건에 따라 반환값이 바뀌어야 한다`() {
        val mId = 1111L
        val tempMId1 = 12L
        val tempMId2 = 123L
        val prodNo = 1234.toBigInteger()
        val prodNo2 = 1235.toBigInteger()
        val catalogSeq = 11L

        tbUserRepository.save(getTbUser.apply {
            this.mId = mId
        })
        tbUserRepository.save(getTbUser.apply {
            this.mId = tempMId1
        })
        tbUserRepository.save(getTbUser.apply {
            this.mId = tempMId2
        })
        val tbReviews = tbReviewRepository.saveAll(listOf(
                getTbReview.apply {
                    this.prodNo = prodNo
                    this.reviewMId = mId
                    this.orderSatisfaction = 4
                    this.score = 40F
                },
                getTbReview.apply {
                    this.prodNo = prodNo
                    this.reviewMId = tempMId1
                    this.orderSatisfaction = 1
                    this.score = 35F
                },
                getTbReview.apply {
                    this.prodNo = prodNo2
                    this.reviewMId = tempMId2
                    this.orderSatisfaction = 4
                    this.score = 11F
                },
                getTbReview.apply {
                    this.prodNo = prodNo
                    this.reviewMId = mId
                    this.orderSatisfaction = 5
                    this.score = 32F
                },
                getTbReview.apply {
                    this.prodNo = prodNo2
                    this.reviewMId = tempMId2
                    this.orderSatisfaction = 1
                    this.score = 15F
                },
                getTbReview.apply {
                    this.prodNo = prodNo
                    this.reviewMId = tempMId2
                    this.orderSatisfaction = 1
                    this.score = 23F
                },
                getTbReview.apply {
                    this.prodNo = prodNo
                    this.reviewMId = mId
                    this.orderSatisfaction = 3
                    this.score = 28F
                },
                getTbReview.apply {
                    this.prodNo = prodNo2
                    this.reviewMId = mId
                    this.orderSatisfaction = 2
                    this.score = 40F
                }
        ))

        tbReviewProdInfoRepository.save(getTbReviewProdInfo.apply {
            this.prodNo = prodNo
            this.orderTotalPoint = 14
            this.totalReviewCount = 5
            this.photoCount = 0

            this.originOrderTotalPoint = 14
            this.originTotalReviewCount = 5
            this.originPhotoCount = 0
        })
        tbReviewProdInfoRepository.save(getTbReviewProdInfo.apply {
            this.prodNo = prodNo2
            this.orderTotalPoint = 7
            this.totalReviewCount = 3
            this.photoCount = 0

            this.originOrderTotalPoint = 7
            this.originTotalReviewCount = 3
            this.originPhotoCount = 0
        })
        tbViewBasicMemberInfoRepository.saveAll(listOf(
                getTbViewBasicMemberInfo.apply {
                    this.mId = mId
                },
                getTbViewBasicMemberInfo.apply {
                    this.mId = tempMId1
                },
                getTbViewBasicMemberInfo.apply {
                    this.mId = tempMId2
                }
        ))
        tbViewBasicProdInfoRepository.save(getTbViewBasicProdInfo.apply {
            this.prodNo = prodNo
        })
        tbViewBasicProdInfoRepository.save(getTbViewBasicProdInfo.apply {
            this.prodNo = prodNo2
        })
        wsinCtlgBuycdtSetProdMappingRepository.save(getWsinCtlgBuycdtSetProdMapping.apply {
            this.prodNo = prodNo
            this.ctlgSeq = catalogSeq
        })
        wsinCtlgBuycdtSetProdMappingRepository.save(getWsinCtlgBuycdtSetProdMapping.apply {
            this.prodNo = prodNo2
            this.ctlgSeq = catalogSeq
        })

        catalogService.getCatalogReviews(mId,
                                         catalogSeq,
                                         Review20SortType.RECENTLY,
                                         Review20ViewScoreType.SCORE5,
                                         1,
                                         10,
                                         userAgentType)
                .also {
                    // review.count
                    assertEquals(1, it.reviewCount)
                    assertEquals(0, it.photoReviewCount)
                    // review.list
                    assertEquals(1, it.reviews.size)
                    assertEquals(tbReviews[3].reviewSeq!!, it.reviews[0].reviewSeq)
                    // review.page
                    assertEquals(1, it.pagination.page)
                    assertEquals(1, it.pagination.blockEnd)
                    assertEquals(10, it.pagination.limit)
                    assertEquals(1, it.pagination.totalPage)
                }

        catalogService.getCatalogReviews(mId,
                                         catalogSeq,
                                         Review20SortType.BEST,
                                         Review20ViewScoreType.SCORE4,
                                         1,
                                         10,
                                         userAgentType)
                .also {
                    // review.count
                    assertEquals(2, it.reviewCount)
                    assertEquals(0, it.photoReviewCount)
                    // review.list
                    assertEquals(2, it.reviews.size)
                    assertEquals(tbReviews[0].reviewSeq!!, it.reviews[0].reviewSeq)
                    assertEquals(tbReviews[2].reviewSeq!!, it.reviews[1].reviewSeq)
                    // review.page
                    assertEquals(1, it.pagination.page)
                    assertEquals(1, it.pagination.blockEnd)
                    assertEquals(10, it.pagination.limit)
                    assertEquals(1, it.pagination.totalPage)
                }

        catalogService.getCatalogReviews(mId,
                                         catalogSeq,
                                         Review20SortType.BEST,
                                         Review20ViewScoreType.SCORE1,
                                         1,
                                         10,
                                         userAgentType)
                .also {
                    // review.count
                    assertEquals(3, it.reviewCount)
                    assertEquals(0, it.photoReviewCount)
                    // review.list
                    assertEquals(3, it.reviews.size)
                    assertEquals(tbReviews[1].reviewSeq!!, it.reviews[0].reviewSeq)
                    assertEquals(tbReviews[5].reviewSeq!!, it.reviews[1].reviewSeq)
                    assertEquals(tbReviews[4].reviewSeq!!, it.reviews[2].reviewSeq)
                    // review.page
                    assertEquals(1, it.pagination.page)
                    assertEquals(1, it.pagination.blockEnd)
                    assertEquals(10, it.pagination.limit)
                    assertEquals(1, it.pagination.totalPage)
                }

        catalogService.getCatalogReviews(mId,
                                         catalogSeq,
                                         Review20SortType.RECENTLY,
                                         Review20ViewScoreType.SCORE1,
                                         1,
                                         10,
                                         userAgentType)
                .also {
                    // review.count
                    assertEquals(3, it.reviewCount)
                    assertEquals(0, it.photoReviewCount)
                    // review.list
                    assertEquals(3, it.reviews.size)
                    assertEquals(tbReviews[5].reviewSeq!!, it.reviews[0].reviewSeq)
                    assertEquals(tbReviews[4].reviewSeq!!, it.reviews[1].reviewSeq)
                    assertEquals(tbReviews[1].reviewSeq!!, it.reviews[2].reviewSeq)
                    // review.page
                    assertEquals(1, it.pagination.page)
                    assertEquals(1, it.pagination.blockEnd)
                    assertEquals(10, it.pagination.limit)
                    assertEquals(1, it.pagination.totalPage)
                }
    }

    @Test
    fun `리뷰 더 보기는 page, limit 조건에 따라 반환값이 바뀌어야 한다`() {
        val mId = 1111L
        val tempMId1 = 12L
        val tempMId2 = 123L
        val prodNo = 1234.toBigInteger()
        val prodNo2 = 1235.toBigInteger()
        val catalogSeq = 11L

        tbUserRepository.save(getTbUser.apply {
            this.mId = mId
        })
        tbUserRepository.save(getTbUser.apply {
            this.mId = tempMId1
        })
        tbUserRepository.save(getTbUser.apply {
            this.mId = tempMId2
        })
        val tbReviews = tbReviewRepository.saveAll(listOf(
                getTbReview.apply {
                    this.prodNo = prodNo
                    this.reviewMId = mId
                    this.orderSatisfaction = 4
                    this.score = 40F
                },
                getTbReview.apply {
                    this.prodNo = prodNo
                    this.reviewMId = tempMId1
                    this.orderSatisfaction = 1
                    this.score = 35F
                },
                getTbReview.apply {
                    this.prodNo = prodNo2
                    this.reviewMId = tempMId2
                    this.orderSatisfaction = 4
                    this.score = 11F
                },
                getTbReview.apply {
                    this.prodNo = prodNo
                    this.reviewMId = mId
                    this.orderSatisfaction = 5
                    this.score = 32F
                },
                getTbReview.apply {
                    this.prodNo = prodNo2
                    this.reviewMId = tempMId2
                    this.orderSatisfaction = 1
                    this.score = 15F
                },
                getTbReview.apply {
                    this.prodNo = prodNo
                    this.reviewMId = tempMId2
                    this.orderSatisfaction = 1
                    this.score = 23F
                },
                getTbReview.apply {
                    this.prodNo = prodNo
                    this.reviewMId = mId
                    this.orderSatisfaction = 3
                    this.score = 28F
                },
                getTbReview.apply {
                    this.prodNo = prodNo2
                    this.reviewMId = mId
                    this.orderSatisfaction = 2
                    this.score = 40F
                }
        ))

        tbReviewProdInfoRepository.save(getTbReviewProdInfo.apply {
            this.prodNo = prodNo
            this.orderTotalPoint = 14
            this.totalReviewCount = 5
            this.photoCount = 0

            this.originOrderTotalPoint = 14
            this.originTotalReviewCount = 5
            this.originPhotoCount = 0
        })
        tbReviewProdInfoRepository.save(getTbReviewProdInfo.apply {
            this.prodNo = prodNo2
            this.orderTotalPoint = 7
            this.totalReviewCount = 3
            this.photoCount = 0

            this.originOrderTotalPoint = 7
            this.originTotalReviewCount = 3
            this.originPhotoCount = 0
        })
        tbViewBasicMemberInfoRepository.saveAll(listOf(
                getTbViewBasicMemberInfo.apply {
                    this.mId = mId
                },
                getTbViewBasicMemberInfo.apply {
                    this.mId = tempMId1
                },
                getTbViewBasicMemberInfo.apply {
                    this.mId = tempMId2
                }
        ))
        tbViewBasicProdInfoRepository.save(getTbViewBasicProdInfo.apply {
            this.prodNo = prodNo
        })
        tbViewBasicProdInfoRepository.save(getTbViewBasicProdInfo.apply {
            this.prodNo = prodNo2
        })
        wsinCtlgBuycdtSetProdMappingRepository.save(getWsinCtlgBuycdtSetProdMapping.apply {
            this.prodNo = prodNo
            this.ctlgSeq = catalogSeq
        })
        wsinCtlgBuycdtSetProdMappingRepository.save(getWsinCtlgBuycdtSetProdMapping.apply {
            this.prodNo = prodNo2
            this.ctlgSeq = catalogSeq
        })

        catalogService.getCatalogReviews(mId,
                                         catalogSeq,
                                         Review20SortType.BEST,
                                         Review20ViewScoreType.SCORE1,
                                         1,
                                         2,
                                         userAgentType)
                .also {
                    // review.count
                    assertEquals(3, it.reviewCount)
                    assertEquals(0, it.photoReviewCount)
                    // review.list
                    assertEquals(2, it.reviews.size)
                    assertEquals(tbReviews[1].reviewSeq!!, it.reviews[0].reviewSeq)
                    assertEquals(tbReviews[5].reviewSeq!!, it.reviews[1].reviewSeq)
                    // review.page
                    assertEquals(1, it.pagination.page)
                    assertEquals(2, it.pagination.blockEnd)
                    assertEquals(2, it.pagination.limit)
                    assertEquals(2, it.pagination.totalPage)
                }

        catalogService.getCatalogReviews(mId,
                                         catalogSeq,
                                         Review20SortType.BEST,
                                         Review20ViewScoreType.SCORE1,
                                         2,
                                         2,
                                         userAgentType)
                .also {
                    // review.count
                    assertEquals(3, it.reviewCount)
                    assertEquals(0, it.photoReviewCount)
                    // review.list
                    assertEquals(1, it.reviews.size)
                    assertEquals(tbReviews[4].reviewSeq!!, it.reviews[0].reviewSeq)
                    // review.page
                    assertEquals(2, it.pagination.page)
                    assertEquals(2, it.pagination.blockEnd)
                    assertEquals(2, it.pagination.limit)
                    assertEquals(2, it.pagination.totalPage)
                }

        catalogService.getCatalogReviews(mId,
                                         catalogSeq,
                                         Review20SortType.RECENTLY,
                                         Review20ViewScoreType.SCORE1,
                                         1,
                                         2,
                                         userAgentType)
                .also {
                    // review.count
                    assertEquals(3, it.reviewCount)
                    assertEquals(0, it.photoReviewCount)
                    // review.list
                    assertEquals(2, it.reviews.size)
                    assertEquals(tbReviews[5].reviewSeq!!, it.reviews[0].reviewSeq)
                    assertEquals(tbReviews[4].reviewSeq!!, it.reviews[1].reviewSeq)
                    // review.page
                    assertEquals(1, it.pagination.page)
                    assertEquals(2, it.pagination.blockEnd)
                    assertEquals(2, it.pagination.limit)
                    assertEquals(2, it.pagination.totalPage)
                }
    }

    @Test
    fun `포토후기는 page, limit에 따라 리턴 개수가 바뀌어야 한다`() {
        val mId = 1111L
        val tempMId1 = 12L
        val tempMId2 = 123L
        val prodNo = 1234.toBigInteger()
        val prodNo2 = 1235.toBigInteger()
        val catalogSeq = 11L

        tbUserRepository.save(getTbUser.apply {
            this.mId = mId
        })
        tbUserRepository.save(getTbUser.apply {
            this.mId = tempMId1
        })
        tbUserRepository.save(getTbUser.apply {
            this.mId = tempMId2
        })
        val tbReviews = tbReviewRepository.saveAll(listOf(
                getTbReview.apply {
                    this.prodNo = prodNo
                    this.reviewMId = mId
                    this.orderSatisfaction = 4
                },
                getTbReview.apply {
                    this.prodNo = prodNo
                    this.reviewMId = tempMId1
                    this.orderSatisfaction = 1
                },
                getTbReview.apply {
                    this.prodNo = prodNo2
                    this.reviewMId = tempMId2
                    this.orderSatisfaction = 4
                }
        ))

        val tbReviewAttachFiles = tbReviewAttachFileRepository.saveAll(
                mutableListOf<TbReviewAttachFile>().apply {
                    addAll(getTbReviewAttachFileList(tbReviews[0].reviewSeq!!, 8))
                    addAll(getTbReviewAttachFileList(tbReviews[1].reviewSeq!!, 7))
                    addAll(getTbReviewAttachFileList(tbReviews[2].reviewSeq!!, 6))
                }
        )
        tbReviewProdInfoRepository.save(getTbReviewProdInfo.apply {
            this.prodNo = prodNo
            this.orderTotalPoint = 5
            this.totalReviewCount = 2
            this.photoCount = 15

            this.originOrderTotalPoint = 5
            this.originTotalReviewCount = 2
            this.originPhotoCount = 15
        })
        tbReviewProdInfoRepository.save(getTbReviewProdInfo.apply {
            this.prodNo = prodNo2
            this.orderTotalPoint = 4
            this.totalReviewCount = 1
            this.photoCount = 6

            this.originOrderTotalPoint = 4
            this.originTotalReviewCount = 1
            this.originPhotoCount = 6
        })
        tbViewBasicMemberInfoRepository.saveAll(listOf(
                getTbViewBasicMemberInfo.apply {
                    this.mId = mId
                },
                getTbViewBasicMemberInfo.apply {
                    this.mId = tempMId1
                },
                getTbViewBasicMemberInfo.apply {
                    this.mId = tempMId2
                }
        ))
        tbViewBasicProdInfoRepository.save(getTbViewBasicProdInfo.apply {
            this.prodNo = prodNo
        })
        tbViewBasicProdInfoRepository.save(getTbViewBasicProdInfo.apply {
            this.prodNo = prodNo2
        })
        wsinCtlgBuycdtSetProdMappingRepository.save(getWsinCtlgBuycdtSetProdMapping.apply {
            this.prodNo = prodNo
            this.ctlgSeq = catalogSeq
        })
        wsinCtlgBuycdtSetProdMappingRepository.save(getWsinCtlgBuycdtSetProdMapping.apply {
            this.prodNo = prodNo2
            this.ctlgSeq = catalogSeq
        })

        catalogService.getPhotoReviews(mId, catalogSeq, 1, 20).also {
            // photo.count
            assertEquals(21, it.photoReviewCount)
            // photo.list
            assertEquals(20, it.photoReviewImages.size)
            assertEquals(tbReviewAttachFiles[15].attachSeq!!, it.photoReviewImages[0].attachSeq)
            assertEquals(false, it.photoReviewImages[0].isMine)
            assertEquals(tbReviewAttachFiles[8].attachSeq!!, it.photoReviewImages[6].attachSeq)
            assertEquals(false, it.photoReviewImages[6].isMine)
            assertEquals(tbReviewAttachFiles[0].attachSeq!!, it.photoReviewImages[13].attachSeq)
            assertEquals(true, it.photoReviewImages[13].isMine)
            // photo.page
            assertEquals(1, it.pagination!!.page)
            assertEquals(2, it.pagination!!.blockEnd)
            assertEquals(20, it.pagination!!.limit)
            assertEquals(2, it.pagination!!.totalPage)
        }

        catalogService.getPhotoReviews(mId, catalogSeq, 2, 20).also {
            // photo.count
            assertEquals(21, it.photoReviewCount)
            // photo.list
            assertEquals(1, it.photoReviewImages.size)
            assertEquals(tbReviewAttachFiles[7].attachSeq!!, it.photoReviewImages[0].attachSeq)
            // photo.page
            assertEquals(2, it.pagination!!.page)
            assertEquals(2, it.pagination!!.blockEnd)
            assertEquals(20, it.pagination!!.limit)
            assertEquals(2, it.pagination!!.totalPage)
        }

        catalogService.getPhotoReviews(mId, catalogSeq, 1, 10).also {
            // photo.count
            assertEquals(21, it.photoReviewCount)
            // photo.list
            assertEquals(10, it.photoReviewImages.size)
            assertEquals(tbReviewAttachFiles[15].attachSeq!!, it.photoReviewImages[0].attachSeq)
            assertEquals(tbReviewAttachFiles[11].attachSeq!!, it.photoReviewImages[9].attachSeq)
            // photo.page
            assertEquals(1, it.pagination!!.page)
            assertEquals(3, it.pagination!!.blockEnd)
            assertEquals(10, it.pagination!!.limit)
            assertEquals(3, it.pagination!!.totalPage)
        }

        catalogService.getPhotoReviews(mId, catalogSeq, 2, 10).also {
            // photo.count
            assertEquals(21, it.photoReviewCount)
            // photo.list
            assertEquals(10, it.photoReviewImages.size)
            assertEquals(tbReviewAttachFiles[12].attachSeq!!, it.photoReviewImages[0].attachSeq)
            assertEquals(tbReviewAttachFiles[6].attachSeq!!, it.photoReviewImages[9].attachSeq)
            // photo.page
            assertEquals(2, it.pagination!!.page)
            assertEquals(3, it.pagination!!.blockEnd)
            assertEquals(10, it.pagination!!.limit)
            assertEquals(3, it.pagination!!.totalPage)
        }

        catalogService.getPhotoReviews(mId, catalogSeq, 3, 10).also {
            // photo.count
            assertEquals(21, it.photoReviewCount)
            // photo.list
            assertEquals(1, it.photoReviewImages.size)
            assertEquals(tbReviewAttachFiles[7].attachSeq!!, it.photoReviewImages[0].attachSeq)
            // photo.page
            assertEquals(3, it.pagination!!.page)
            assertEquals(3, it.pagination!!.blockEnd)
            assertEquals(10, it.pagination!!.limit)
            assertEquals(3, it.pagination!!.totalPage)
        }
    }

    @Test
    fun `구매후기 전체 조회 - 판매중지 상품의 리뷰는 포함되면 안된다`() {
        val catalogSeq = 1111L
        val prodNo = 10001875.toBigInteger()
        val prodNo2 = 10001876.toBigInteger()
        val prodNo3 = 10001877.toBigInteger()
        val prodNo4 = 10001878.toBigInteger()

        wsinCtlgBuycdtSetProdMappingRepository.save(getWsinCtlgBuycdtSetProdMapping.apply {
            this.prodNo = prodNo
            this.ctlgSeq = catalogSeq
        })
        wsinCtlgBuycdtSetProdMappingRepository.saveAll(listOf(
                getWsinCtlgBuycdtSetProdMapping.apply {
                    this.ctlgSeq = catalogSeq
                    this.prodNo = prodNo
                },
                getWsinCtlgBuycdtSetProdMapping.apply {
                    this.ctlgSeq = catalogSeq
                    this.prodNo = prodNo2
                },
                getWsinCtlgBuycdtSetProdMapping.apply {
                    this.ctlgSeq = catalogSeq
                    this.prodNo = prodNo3
                },
                getWsinCtlgBuycdtSetProdMapping.apply {
                    this.ctlgSeq = catalogSeq
                    this.prodNo = prodNo4
                }
        ))

        val tbReviews = tbReviewRepository.saveAll(mutableListOf<TbReview>().also {
            it.addAll(getTbReviewList(prodNo, 1))
            it.addAll(getTbReviewList(prodNo2, 2))
            it.addAll(getTbReviewList(prodNo3, 3))
            it.addAll(getTbReviewList(prodNo4, 4))
        })
        val tbReviewAttachFiles = tbReviewAttachFileRepository.saveAll(mutableListOf<TbReviewAttachFile>().also {
            it.addAll(getTbReviewAttachFileList(tbReviews[0].reviewSeq!!, 1))
            it.addAll(getTbReviewAttachFileList(tbReviews[1].reviewSeq!!, 2))
            it.addAll(getTbReviewAttachFileList(tbReviews[3].reviewSeq!!, 3))
            it.addAll(getTbReviewAttachFileList(tbReviews[6].reviewSeq!!, 4))
        })

        tbReviewProdInfoRepository.saveAll(listOf(
                getTbReviewProdInfo.apply {
                    this.prodNo = prodNo
                    this.totalReviewCount = 1
                    this.photoCount = 1
                    this.shipTotalPoint = 1
                    this.orderTotalPoint = 1
                    this.totalPoint = 2

                    this.originTotalReviewCount = 1
                    this.originPhotoCount = 1
                    this.originOrderTotalPoint = 1
                },
                getTbReviewProdInfo.apply {
                    this.prodNo = prodNo2
                    this.totalReviewCount = 2
                    this.photoCount = 2
                    this.shipTotalPoint = 3
                    this.orderTotalPoint = 3
                    this.totalPoint = 6

                    this.originTotalReviewCount = 2
                    this.originPhotoCount = 2
                    this.originOrderTotalPoint = 3
                },
                getTbReviewProdInfo.apply {
                    this.prodNo = prodNo3
                    this.totalReviewCount = 3
                    this.photoCount = 3
                    this.shipTotalPoint = 6
                    this.orderTotalPoint = 6
                    this.totalPoint = 12

                    this.originTotalReviewCount = 3
                    this.originPhotoCount = 3
                    this.originOrderTotalPoint = 6
                },
                getTbReviewProdInfo.apply {
                    this.prodNo = prodNo4
                    this.totalReviewCount = 4
                    this.photoCount = 4
                    this.shipTotalPoint = 10
                    this.orderTotalPoint = 10
                    this.totalPoint = 20

                    this.originTotalReviewCount = 4
                    this.originPhotoCount = 4
                    this.originOrderTotalPoint = 10
                }
        ))

        tbUserRepository.save(getTbUser.apply {
            mId = 1345895
        })
        tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo.apply {
            mId = 1345895
        })

        tbViewBasicProdInfoRepository.saveAll(listOf(
                getTbViewBasicProdInfo.apply {
                    this.prodNo = prodNo
                    this.prodStatus = ProductStatus.STOP_SALE
                },
                getTbViewBasicProdInfo.apply {
                    this.prodNo = prodNo2
                    this.prodStatus = ProductStatus.ON_SALE
                    this.saleEndDt = LocalDate.now().toDate()
                },
                getTbViewBasicProdInfo.apply {
                    this.prodNo = prodNo3
                    this.prodStatus = ProductStatus.ON_SALE
                },
                getTbViewBasicProdInfo.apply {
                    this.prodNo = prodNo4
                    this.prodStatus = ProductStatus.TEMPORARY_SAVE
                }
        ))

        catalogService.getAllReviews(0, catalogSeq, 10, userAgentType).also {
            assertEquals(2.0F, it.satisfactionRate.satisfaction)
            assertEquals("5점", it.satisfactionRate.rateItems[0].itemName)
            assertEquals(0, it.satisfactionRate.rateItems[0].percentage)
            assertEquals("4점", it.satisfactionRate.rateItems[1].itemName)
            assertEquals(0, it.satisfactionRate.rateItems[1].percentage)
            assertEquals("3점", it.satisfactionRate.rateItems[2].itemName)
            assertEquals(34, it.satisfactionRate.rateItems[2].percentage)
            assertEquals("2점", it.satisfactionRate.rateItems[3].itemName)
            assertEquals(33, it.satisfactionRate.rateItems[3].percentage)
            assertEquals("1점", it.satisfactionRate.rateItems[4].itemName)
            assertEquals(33, it.satisfactionRate.rateItems[4].percentage)

            assertEquals(3, it.reviewList.reviewCount)
            assertEquals(3, it.reviewList.photoReviewCount)
            assertEquals(3, it.reviewList.reviews.size)
            assertEquals(tbReviews[5].reviewSeq!!, it.reviewList.reviews[0].reviewSeq)
            assertEquals(tbReviews[4].reviewSeq!!, it.reviewList.reviews[1].reviewSeq)
            assertEquals(tbReviews[3].reviewSeq!!, it.reviewList.reviews[2].reviewSeq)

            assertEquals(3, it.photoReviewList.photoReviewCount)
            assertEquals(3, it.photoReviewList.photoReviewImages.size)
            assertEquals(tbReviewAttachFiles[3].attachSeq!!, it.photoReviewList.photoReviewImages[0].attachSeq)
            assertEquals(tbReviewAttachFiles[4].attachSeq!!, it.photoReviewList.photoReviewImages[1].attachSeq)
            assertEquals(tbReviewAttachFiles[5].attachSeq!!, it.photoReviewList.photoReviewImages[2].attachSeq)
        }
    }

    @Test
    fun `카탈로그 전체 보기는 limit에 따라 리턴 개수가 바뀌어야 한다 - 부모상품 리뷰 추가`() {
        val mId = 1111L
        val tempMId1 = 12L
        val tempMId2 = 123L
        val prodNo = 1234.toBigInteger()
        val prodNo2 = 1235.toBigInteger()
        val parentProdNo = 1233.toBigInteger()
        val parentProdNo2 = 12.toBigInteger()
        val catalogSeq = 11L

        tbUserRepository.save(getTbUser.apply {
            this.mId = mId
        })
        tbUserRepository.save(getTbUser.apply {
            this.mId = tempMId1
        })
        tbUserRepository.save(getTbUser.apply {
            this.mId = tempMId2
        })
        val tbReviews = tbReviewRepository.saveAll(listOf(
                getTbReview.apply {
                    this.prodNo = prodNo
                    this.reviewMId = mId
                    this.orderSatisfaction = 4
                },
                getTbReview.apply {
                    this.prodNo = prodNo
                    this.reviewMId = tempMId1
                    this.orderSatisfaction = 1
                },
                getTbReview.apply {
                    this.prodNo = prodNo2
                    this.reviewMId = tempMId2
                    this.orderSatisfaction = 4
                },
                getTbReview.apply {
                    this.prodNo = parentProdNo
                    this.reviewMId = tempMId2
                    this.orderSatisfaction = 4
                },
                getTbReview.apply {
                    this.prodNo = parentProdNo
                    this.reviewMId = tempMId2
                    this.orderSatisfaction = 4
                },
                getTbReview.apply {
                    this.prodNo = parentProdNo2
                    this.reviewMId = tempMId2
                    this.orderSatisfaction = 4
                },
                getTbReview.apply {
                    this.prodNo = parentProdNo2
                    this.reviewMId = tempMId2
                    this.orderSatisfaction = 4
                }
        ))

        val tbReviewAttachFiles = tbReviewAttachFileRepository.saveAll(
                mutableListOf<TbReviewAttachFile>().apply {
                    addAll(getTbReviewAttachFileList(tbReviews[0].reviewSeq!!, 8))
                    addAll(getTbReviewAttachFileList(tbReviews[1].reviewSeq!!, 7))
                    addAll(getTbReviewAttachFileList(tbReviews[2].reviewSeq!!, 6))
                }
        )
        tbReviewProdInfoRepository.saveAll(listOf(
                getTbReviewProdInfo.apply {
                    this.prodNo = prodNo
                    this.orderTotalPoint = 5
                    this.totalReviewCount = 2
                    this.photoCount = 15

                    this.originOrderTotalPoint = 5
                    this.originTotalReviewCount = 2
                    this.originPhotoCount = 15
                },
                getTbReviewProdInfo.apply {
                    this.prodNo = prodNo2
                    this.orderTotalPoint = 4
                    this.totalReviewCount = 1
                    this.photoCount = 6

                    this.originOrderTotalPoint = 4
                    this.originTotalReviewCount = 1
                    this.originPhotoCount = 6
                },
                getTbReviewProdInfo.apply {
                    this.prodNo = parentProdNo
                    this.orderTotalPoint = 5
                    this.totalReviewCount = 2
                    this.photoCount = 15

                    this.originOrderTotalPoint = 5
                    this.originTotalReviewCount = 2
                    this.originPhotoCount = 15
                },
                getTbReviewProdInfo.apply {
                    this.prodNo = parentProdNo2
                    this.orderTotalPoint = 4
                    this.totalReviewCount = 2
                    this.photoCount = 6

                    this.originOrderTotalPoint = 4
                    this.originTotalReviewCount = 2
                    this.originPhotoCount = 6
                }))


        tbReviewProdInfoInheritRepository.save(getTbReviewProdInfoInherit.apply {
            this.prodNo = prodNo
            this.totalReviewCount = 1
        })
        tbReviewProdInfoInheritRepository.save(getTbReviewProdInfoInherit.apply {
            this.prodNo = prodNo2
            this.totalReviewCount = 2
        })

        tbViewBasicMemberInfoRepository.saveAll(listOf(
                getTbViewBasicMemberInfo.apply {
                    this.mId = mId
                },
                getTbViewBasicMemberInfo.apply {
                    this.mId = tempMId1
                },
                getTbViewBasicMemberInfo.apply {
                    this.mId = tempMId2
                }
        ))
        tbViewBasicProdInfoRepository.saveAll(listOf(
                getTbViewBasicProdInfo.apply {
                    this.prodNo = prodNo
                },
                getTbViewBasicProdInfo.apply {
                    this.prodNo = prodNo2
                },
                getTbViewBasicProdInfo.apply {
                    this.prodNo = parentProdNo
                },
                getTbViewBasicProdInfo.apply {
                    this.prodNo = parentProdNo2
                }
        ))


        wsinCtlgBuycdtSetProdMappingRepository.save(getWsinCtlgBuycdtSetProdMapping.apply {
            this.prodNo = prodNo
            this.ctlgSeq = catalogSeq
        })
        wsinCtlgBuycdtSetProdMappingRepository.save(getWsinCtlgBuycdtSetProdMapping.apply {
            this.prodNo = prodNo2
            this.ctlgSeq = catalogSeq
        })

        // 부모 상품 추가 전
        catalogService.getAllReviews(mId, catalogSeq, 10, userAgentType).also {
            assertEquals(3, it.reviewList.reviewCount)
            assertEquals(3, it.reviewList.reviews.size)
        }


        tbProdParentMappingRepository.save(DefaultObjectCreator.getTbProdParentMapping.apply {
            this.prodNo = prodNo
            this.parentProdNo = parentProdNo
        })
        tbProdParentMappingRepository.save(DefaultObjectCreator.getTbProdParentMapping.apply {
            this.prodNo = prodNo2
            this.parentProdNo = parentProdNo2
        })

        Thread.sleep(5000L)
        // 부모 상품 추가
        catalogService.getAllReviews(mId, catalogSeq, 10, userAgentType, true).also {
            // 3- > 7
            assertEquals(7, it.reviewList.reviews.size)
        }
    }

    @Test
    fun `카탈로그 조회시 origin_review_count컬럼도 조회되어야 한다`() {
        val mId = 1111L
        val tempMId1 = 12L
        val tempMId2 = 123L
        val prodNo = 1234.toBigInteger()
        val prodNo2 = 1235.toBigInteger()
        val catalogSeq = 11L

        tbUserRepository.save(getTbUser.apply {
            this.mId = mId
        })
        tbUserRepository.save(getTbUser.apply {
            this.mId = tempMId1
        })
        tbUserRepository.save(getTbUser.apply {
            this.mId = tempMId2
        })
        val tbReviews = tbReviewRepository.saveAll(listOf(
                getTbReview.apply {
                    this.prodNo = prodNo
                    this.reviewMId = mId
                    this.orderSatisfaction = 4
                },
                getTbReview.apply {
                    this.prodNo = prodNo
                    this.reviewMId = tempMId1
                    this.orderSatisfaction = 1
                },
                getTbReview.apply {
                    this.prodNo = prodNo2
                    this.reviewMId = tempMId2
                    this.orderSatisfaction = 4
                }
        ))

        val tbReviewAttachFiles = tbReviewAttachFileRepository.saveAll(
                mutableListOf<TbReviewAttachFile>().apply {
                    addAll(getTbReviewAttachFileList(tbReviews[0].reviewSeq!!, 8))
                    addAll(getTbReviewAttachFileList(tbReviews[1].reviewSeq!!, 7))
                    addAll(getTbReviewAttachFileList(tbReviews[2].reviewSeq!!, 6))
                }
        )
        tbReviewProdInfoRepository.save(getTbReviewProdInfo.apply {
            this.prodNo = prodNo
            this.orderTotalPoint = 5
            this.totalReviewCount = 2
            this.photoCount = 15

            this.originOrderTotalPoint = 5
            this.originTotalReviewCount = 2
            this.originPhotoCount = 15
        })
        tbReviewProdInfoRepository.save(getTbReviewProdInfo.apply {
            this.prodNo = prodNo2
            this.orderTotalPoint = 4
            this.totalReviewCount = 1
            this.photoCount = 6

            this.originOrderTotalPoint = 4
            this.originTotalReviewCount = 1
            this.originPhotoCount = 6
        })
        tbReviewProdInfoInheritRepository.save(getTbReviewProdInfoInherit.apply {
            this.prodNo = prodNo
            this.totalReviewCount = 1
        })
        tbReviewProdInfoInheritRepository.save(getTbReviewProdInfoInherit.apply {
            this.prodNo = prodNo2
            this.totalReviewCount = 2
        })
        tbViewBasicMemberInfoRepository.saveAll(listOf(
                getTbViewBasicMemberInfo.apply {
                    this.mId = mId
                },
                getTbViewBasicMemberInfo.apply {
                    this.mId = tempMId1
                },
                getTbViewBasicMemberInfo.apply {
                    this.mId = tempMId2
                }
        ))
        tbViewBasicProdInfoRepository.save(getTbViewBasicProdInfo.apply {
            this.prodNo = prodNo
        })
        tbViewBasicProdInfoRepository.save(getTbViewBasicProdInfo.apply {
            this.prodNo = prodNo2
        })
        wsinCtlgBuycdtSetProdMappingRepository.save(getWsinCtlgBuycdtSetProdMapping.apply {
            this.prodNo = prodNo
            this.ctlgSeq = catalogSeq
        })
        wsinCtlgBuycdtSetProdMappingRepository.save(getWsinCtlgBuycdtSetProdMapping.apply {
            this.prodNo = prodNo2
            this.ctlgSeq = catalogSeq
        })

        catalogService.getAllReviews(mId, catalogSeq, 10, userAgentType).also {
            assertEquals(null, it.isExposeLegacyReview)
            assertEquals(true, it.isExposeReview)
            assertEquals(0, it.legacyReviewCount)
            // satisfaction
            assertEquals(3F, it.satisfactionRate.satisfaction)
            assertEquals("5점", it.satisfactionRate.rateItems[0].itemName)
            assertEquals(0, it.satisfactionRate.rateItems[0].percentage)
            assertEquals("4점", it.satisfactionRate.rateItems[1].itemName)
            assertEquals(67, it.satisfactionRate.rateItems[1].percentage)
            assertEquals("3점", it.satisfactionRate.rateItems[2].itemName)
            assertEquals(0, it.satisfactionRate.rateItems[2].percentage)
            assertEquals("2점", it.satisfactionRate.rateItems[3].itemName)
            assertEquals(0, it.satisfactionRate.rateItems[3].percentage)
            assertEquals("1점", it.satisfactionRate.rateItems[4].itemName)
            assertEquals(33, it.satisfactionRate.rateItems[4].percentage)

            // review.count
            assertEquals(3, it.reviewList.reviewCount)
            assertEquals(21, it.reviewList.photoReviewCount)
            // origin review count
            assertEquals(3, it.reviewList.originReviewCount)
            // review.list
            assertEquals(3, it.reviewList.reviews.size)
            assertEquals(tbReviews[2].reviewSeq!!, it.reviewList.reviews[0].reviewSeq)
            assertEquals(false, it.reviewList.reviews[0].isMine)
            assertEquals(tbReviews[1].reviewSeq!!, it.reviewList.reviews[1].reviewSeq)
            assertEquals(false, it.reviewList.reviews[1].isMine)
            assertEquals(tbReviews[0].reviewSeq!!, it.reviewList.reviews[2].reviewSeq)
            assertEquals(true, it.reviewList.reviews[2].isMine)
            // review.page
            assertEquals(1, it.reviewList.pagination.page)
            assertEquals(1, it.reviewList.pagination.blockEnd)
            assertEquals(10, it.reviewList.pagination.limit)
            assertEquals(1, it.reviewList.pagination.totalPage)

            // photo.count
            assertEquals(21, it.photoReviewList.photoReviewCount)
            // photo.list
            assertEquals(20, it.photoReviewList.photoReviewImages.size)
            assertEquals(tbReviewAttachFiles[15].attachSeq!!, it.photoReviewList.photoReviewImages[0].attachSeq)
            assertEquals(false, it.photoReviewList.photoReviewImages[0].isMine)
            assertEquals(tbReviewAttachFiles[8].attachSeq!!, it.photoReviewList.photoReviewImages[6].attachSeq)
            assertEquals(false, it.photoReviewList.photoReviewImages[6].isMine)
            assertEquals(tbReviewAttachFiles[0].attachSeq!!, it.photoReviewList.photoReviewImages[13].attachSeq)
            assertEquals(true, it.photoReviewList.photoReviewImages[13].isMine)
            // photo.page
            assertEquals(1, it.photoReviewList.pagination!!.page)
            assertEquals(2, it.photoReviewList.pagination!!.blockEnd)
            assertEquals(20, it.photoReviewList.pagination!!.limit)
            assertEquals(2, it.photoReviewList.pagination!!.totalPage)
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
        tbProdParentMappingRepository.save(DefaultObjectCreator.getTbProdParentMapping.apply {
            this.prodNo = tbReview.prodNo
            this.parentProdNo = parentProdNo
        })
        tbProdParentMappingRepository.save(DefaultObjectCreator.getTbProdParentMapping.apply {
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
        catalogService.getAllReviews(mId, catalogSeq, 10, userAgentType, true).also {
            // 중복되지 않으면 3 중복되면 6개
            assertEquals(3, it.reviewList.reviews.size)
        }
    }

    @Test
    fun `카탈로그 리뷰 리스트 - 리뷰데이터가 없으면 count == 0으로 노출되어야 한다`() {
        catalogService.getReviewCountByCatalogId(catalogId = 11L, viewScoreType = Review20ViewScoreType.SCORE1, isIncludeParentProd = true).apply {
            assertEquals(0L, this)
        }
        catalogService.getReviewCountByCatalogId(catalogId = 11L, viewScoreType = Review20ViewScoreType.SCORE2, isIncludeParentProd = true).apply {
            assertEquals(0L, this)
        }
        catalogService.getReviewCountByCatalogId(catalogId = 11L, viewScoreType = Review20ViewScoreType.SCORE3, isIncludeParentProd = true).apply {
            assertEquals(0L, this)
        }
        catalogService.getReviewCountByCatalogId(catalogId = 11L, viewScoreType = Review20ViewScoreType.SCORE4, isIncludeParentProd = true).apply {
            assertEquals(0L, this)
        }
        catalogService.getReviewCountByCatalogId(catalogId = 11L, viewScoreType = Review20ViewScoreType.SCORE5, isIncludeParentProd = true).apply {
            assertEquals(0L, this)
        }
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

    private fun givenMember(mId: Long): TbViewBasicMemberInfo {
        tbUserRepository.save(getTbUser.apply {
            this.mId = mId
        })

        return tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo.apply {
            this.mId = mId
        })
    }

    private fun getTbReviewList(prodNo: BigInteger, count: Int) =
            mutableListOf<TbReview>().also {
                for (i in 1..count) {
                    it.add(getTbReview.apply {
                        this.prodNo = prodNo
                        this.shipSatisfaction = i
                        this.orderSatisfaction = i
                        this.totalSatisfaction = i * 2
                    })
                }
            }

    private fun getTbReviewAttachFileList(reviewSeq: BigInteger, count: Long) =
            mutableListOf<TbReviewAttachFile>().apply {
                for (sortNo in 1..count) {
                    add(getTbReviewAttachFile.apply {
                        this.reviewSeq = reviewSeq
                        this.sortNo = sortNo
                    })
                }
            }
}