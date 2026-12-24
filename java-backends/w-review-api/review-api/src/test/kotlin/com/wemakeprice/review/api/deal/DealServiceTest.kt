package com.wemakeprice.review.api.deal

import com.wemakeprice.review.DefaultObjectCreator.getDealProd
import com.wemakeprice.review.DefaultObjectCreator.getTbProdParentMapping
import com.wemakeprice.review.DefaultObjectCreator.getTbReview
import com.wemakeprice.review.DefaultObjectCreator.getTbReviewAttachFile
import com.wemakeprice.review.DefaultObjectCreator.getTbReviewProdInfo
import com.wemakeprice.review.DefaultObjectCreator.getTbReviewProdInfoInherit
import com.wemakeprice.review.DefaultObjectCreator.getTbReviewReport
import com.wemakeprice.review.DefaultObjectCreator.getTbUser
import com.wemakeprice.review.DefaultObjectCreator.getTbUserRanking
import com.wemakeprice.review.DefaultObjectCreator.getTbUserRankingDaily
import com.wemakeprice.review.DefaultObjectCreator.getTbViewBasicMemberInfo
import com.wemakeprice.review.DefaultObjectCreator.getTbViewBasicProdInfo
import com.wemakeprice.review.abstracts.ReviewTestAbstract
import com.wemakeprice.review.common.constants.ProductStatus
import com.wemakeprice.review.common.constants.ReviewExposeFlag
import com.wemakeprice.review.common.enums.Review20SortType
import com.wemakeprice.review.common.enums.Review20ViewScoreType
import com.wemakeprice.review.common.enums.WmpUserAgentType
import com.wemakeprice.review.config.RedisCacheConfig
import com.wemakeprice.review.dao.wmp_public.repository.DealProdRepository
import com.wemakeprice.review.dao.wmp_review.entity.TbReview
import com.wemakeprice.review.dao.wmp_review.entity.TbReviewAttachFile
import com.wemakeprice.review.dao.wmp_review.repository.*
import com.wemakeprice.review.enums.YnFlag
import com.wemakeprice.review.lib.plusDays
import com.wemakeprice.review.lib.toDate
import org.junit.Before
import org.junit.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.data.redis.cache.RedisCacheManager
import java.math.BigInteger
import java.time.LocalDate
import java.util.*
import kotlin.test.assertEquals

class DealServiceTest : ReviewTestAbstract() {
    @Autowired
    private lateinit var dealProdRepository: DealProdRepository

    @Autowired
    private lateinit var tbReviewRepository: TbReviewRepository

    @Autowired
    private lateinit var tbReviewProdInfoInheritRepository: TbReviewProdInfoInheritRepository

    @Autowired
    private lateinit var tbReviewAttachFileRepository: TbReviewAttachFileRepository

    @Autowired
    private lateinit var tbReviewProdInfoRepository: TbReviewProdInfoRepository

    @Autowired
    private lateinit var tbUserRepository: TbUserRepository

    @Autowired
    private lateinit var tbUserRankingRepository: TbUserRankingRepository

    @Autowired
    private lateinit var tbUserRankingDailyRepository: TbUserRankingDailyRepository

    @Autowired
    private lateinit var tbViewBasicMemberInfoRepository: TbViewBasicMemberInfoRepository

    @Autowired
    private lateinit var tbViewBasicProdInfoRepository: TbViewBasicProdInfoRepository

    @Autowired
    private lateinit var tbReviewReportRepository: TbReviewReportRepository

    @Autowired
    private lateinit var tbProdParentMappingRepository: TbProdParentMappingRepository

    @Autowired
    private lateinit var dealService: DealService

    @Autowired
    private lateinit var redisCacheManager: RedisCacheManager


    private val userAgentType = WmpUserAgentType.PC.name

    @Before
    fun before() {
        dealProdRepository.deleteAllInBatch()
        tbReviewRepository.deleteAllInBatch()
        tbReviewProdInfoInheritRepository.deleteAllInBatch()
        tbReviewAttachFileRepository.deleteAllInBatch()
        tbReviewProdInfoRepository.deleteAllInBatch()
        tbUserRepository.deleteAllInBatch()
        tbUserRankingRepository.deleteAllInBatch()
        tbUserRankingDailyRepository.deleteAllInBatch()
        tbViewBasicMemberInfoRepository.deleteAllInBatch()
        tbViewBasicProdInfoRepository.deleteAllInBatch()
        tbReviewReportRepository.deleteAllInBatch()
        tbProdParentMappingRepository.deleteAllInBatch()

        clearAllCache()
    }

    fun clearAllCache() {
        redisCacheManager.getCache(RedisCacheConfig.DEAL_BEST_REVIEWS_CACHE_KEY)?.clear()
        redisCacheManager.getCache(RedisCacheConfig.DEAL_REVIEWS_CACHE_KEY)?.clear()
        redisCacheManager.getCache(RedisCacheConfig.DEAL_SATISFACTIONS_CACHE_KEY)?.clear()
        redisCacheManager.getCache(RedisCacheConfig.DEAL_SATISFACTION_RATES_CACHE_KEY)?.clear()
        redisCacheManager.getCache(RedisCacheConfig.DEAL_REVIEW_COUNTS_CACHE_KEY)?.clear()
        redisCacheManager.getCache(RedisCacheConfig.DEAL_PHOTO_REVIEW_COUNTS_CACHE_KEY)?.clear()
        redisCacheManager.getCache(RedisCacheConfig.DEAL_ORIGIN_REVIEW_COUNTS_CACHE_KEY)?.clear()
    }

    @Test
    fun `구매후기 전체 조회 - 판매종료된 상품의 후기는 볼 수 없어야 한다`() {
        val dealNo = 1111.toBigInteger()
        val prodNo = 10001875.toBigInteger()
        val prodNo2 = 10001876.toBigInteger()

        dealProdRepository.saveAll(listOf(
                getDealProd.apply {
                    this.dealNo = dealNo
                    this.prodNo = prodNo
                },
                getDealProd.apply {
                    this.dealNo = dealNo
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

        tbUserRepository.save(getTbUser.apply {
            mId = 1345895
        })
        tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo.apply {
            mId = 1345895
        })

        val tbViewBasicProdInfos = tbViewBasicProdInfoRepository.saveAll(listOf(
                getTbViewBasicProdInfo.apply {
                    this.prodNo = prodNo
                },
                getTbViewBasicProdInfo.apply {
                    this.prodNo = prodNo2
                }
        ))

        dealService.getAllReviews(0, dealNo, 10, userAgentType).also {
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

        clearAllCache()

        tbViewBasicProdInfoRepository.save(tbViewBasicProdInfos[0].apply {
            saleEndDt = Date().plusDays(-1)
        })

        dealService.getAllReviews(0, dealNo, 10, userAgentType).also {
            assertEquals(1, it.reviewList.reviewCount)
            assertEquals(3, it.reviewList.photoReviewCount)
            assertEquals(1, it.reviewList.reviews.size)
            assertEquals(tbReviews[2].reviewSeq!!, it.reviewList.reviews[0].reviewSeq)
            assertEquals(3, it.photoReviewList.photoReviewCount)
            assertEquals(3, it.photoReviewList.photoReviewImages.size)
            assertEquals(tbReviewAttachFiles[0].attachSeq!!, it.photoReviewList.photoReviewImages[0].attachSeq)
            assertEquals(tbReviewAttachFiles[1].attachSeq!!, it.photoReviewList.photoReviewImages[1].attachSeq)
            assertEquals(tbReviewAttachFiles[3].attachSeq!!, it.photoReviewList.photoReviewImages[2].attachSeq)
        }
    }

    @Test
    fun `구매후기 전체 조회 - 전체 검색은 캐시가 적용돼야 한다`() {
        val dealNo = 1111.toBigInteger()
        val prodNo = 10001875.toBigInteger()
        val prodNo2 = 10001876.toBigInteger()

        dealProdRepository.saveAll(listOf(
                getDealProd.apply {
                    this.dealNo = dealNo
                    this.prodNo = prodNo
                },
                getDealProd.apply {
                    this.dealNo = dealNo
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

                    this.originTotalReviewCount = 0
                    this.originPhotoCount = 0
                },
                getTbReviewProdInfo.apply {
                    this.prodNo = prodNo2
                    this.totalReviewCount = 0
                    this.photoCount = 0

                    this.originTotalReviewCount = 0
                    this.originPhotoCount = 0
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

        dealService.getAllReviews(0, dealNo, 10, userAgentType).also {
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

        dealService.getAllReviews(0, dealNo, 10, userAgentType).also {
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

        dealService.getAllReviews(0, dealNo, 10, userAgentType).also {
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
    fun `구매후기 전체 조회 - 후기 미노출 상품의 이미지는 포토리뷰에서 제외되어야 한다`() {
        val dealNo = 1111.toBigInteger()
        val prodNo = 10001875.toBigInteger()
        val prodNo2 = 10001876.toBigInteger()

        dealProdRepository.saveAll(listOf(
                getDealProd.apply {
                    this.dealNo = dealNo
                    this.prodNo = prodNo
                },
                getDealProd.apply {
                    this.dealNo = dealNo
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
                    this.totalReviewCount = 2
                    this.photoCount = 2
                    this.originTotalReviewCount = 2
                    this.originPhotoCount = 2
                },
                getTbReviewProdInfo.apply {
                    this.prodNo = prodNo2
                    this.totalReviewCount = 0
                    this.photoCount = 0
                    this.originTotalReviewCount = 0
                    this.originPhotoCount = 0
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
                    this.reviewDisp = ReviewExposeFlag.UnExpose
                }
        ))

        dealService.getAllReviews(0, dealNo, 10, userAgentType).also {
            assertEquals(2, it.reviewList.reviewCount)
            assertEquals(2, it.reviewList.photoReviewCount)
            assertEquals(3, it.reviewList.reviews.size)
            assertEquals(tbReviews[2].reviewSeq!!, it.reviewList.reviews[0].reviewSeq)
            assertEquals(tbReviews[1].reviewSeq!!, it.reviewList.reviews[1].reviewSeq)
            assertEquals(tbReviews[0].reviewSeq!!, it.reviewList.reviews[2].reviewSeq)
            assertEquals(2, it.photoReviewList.photoReviewCount)
            assertEquals(2, it.photoReviewList.photoReviewImages.size)
            assertEquals(tbReviewAttachFiles[2].attachSeq!!, it.photoReviewList.photoReviewImages[0].attachSeq)
            assertEquals(tbReviewAttachFiles[4].attachSeq!!, it.photoReviewList.photoReviewImages[1].attachSeq)
        }
    }

    @Test
    fun `구매후기 전체 조회 - 판매중지 상품의 리뷰는 포함되면 안된다`() {
        val dealNo = 1111.toBigInteger()
        val prodNo = 10001875.toBigInteger()
        val prodNo2 = 10001876.toBigInteger()
        val prodNo3 = 10001877.toBigInteger()
        val prodNo4 = 10001878.toBigInteger()

        val getTbReviewList = fun(prodNo: BigInteger, count: Int) =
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

        val getTbReviewAttachFileList = fun(reviewSeq: BigInteger, count: Int) =
                mutableListOf<TbReviewAttachFile>().also {
                    for (i in 1L..count) {
                        it.add(getTbReviewAttachFile.apply {
                            this.reviewSeq = reviewSeq
                            this.sortNo = i
                        })
                    }
                }

        dealProdRepository.saveAll(listOf(
                getDealProd.apply {
                    this.dealNo = dealNo
                    this.prodNo = prodNo
                },
                getDealProd.apply {
                    this.dealNo = dealNo
                    this.prodNo = prodNo2
                },
                getDealProd.apply {
                    this.dealNo = dealNo
                    this.prodNo = prodNo3
                },
                getDealProd.apply {
                    this.dealNo = dealNo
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

        dealService.getAllReviews(0, dealNo, 10, userAgentType).also {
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
    fun `구매후기 리스트 조회 - 유저 랭킹은 현재 가장 마지막 랭킹날짜를 기준으로 보여져야 한다`() {
        val mId = 1234L
        val dealNo = 1111.toBigInteger()

        val tbReview = tbReviewRepository.save(getTbReview.apply {
            this.reviewMId = mId
        })
        tbReviewProdInfoRepository.save(getTbReviewProdInfo.apply {
            this.prodNo = tbReview.prodNo
            this.totalReviewCount = 1
        })
        tbViewBasicProdInfoRepository.save(getTbViewBasicProdInfo.apply {
            this.prodNo = tbReview.prodNo
        })
        dealProdRepository.save(getDealProd.apply {
            this.dealNo = dealNo
            this.prodNo = tbReview.prodNo
        })

        val now = LocalDate.now().toDate()

        tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo.apply {
            this.mId = mId
        })
        tbUserRepository.save(getTbUser.apply {
            this.mId = mId
            this.exposeNameYn = YnFlag.Const.Y
        })
        tbUserRankingRepository.save(getTbUserRanking.apply {
            rankingDate = now.plusDays(-1)
        })
        tbUserRankingDailyRepository.saveAll(listOf(
                getTbUserRankingDaily.apply {
                    this.mId = mId
                    this.ranking = 6
                    this.rankingDate = now.plusDays(-2)
                },
                getTbUserRankingDaily.apply {
                    this.mId = 1L
                    this.ranking = 4
                    this.rankingDate = now.plusDays(-1)
                },
                getTbUserRankingDaily.apply {
                    this.mId = mId
                    this.ranking = 1
                    this.rankingDate = now
                }
        ))

        dealService.getDealReviews(0L, dealNo,
                                   Review20SortType.BEST, Review20ViewScoreType.TOTAL,
                                   1, 2,
                                   userAgentType).also {
            assertEquals(null, it.reviews[0].badge.userRanking)
        }

        tbUserRankingDailyRepository.save(getTbUserRankingDaily.apply {
            this.mId = mId
            this.ranking = 3
            this.rankingDate = now.plusDays(-1)
        })

        dealService.getDealReviews(0L, dealNo,
                                   Review20SortType.BEST, Review20ViewScoreType.TOTAL,
                                   1, 2,
                                   userAgentType).also {
            assertEquals("top3", it.reviews[0].badge.userRanking)
        }

        tbUserRankingRepository.save(getTbUserRanking.apply {
            rankingDate = now
        })

        dealService.getDealReviews(0L, dealNo,
                                   Review20SortType.BEST, Review20ViewScoreType.TOTAL,
                                   1, 2,
                                   userAgentType).also {
            assertEquals("top1", it.reviews[0].badge.userRanking)
        }
    }

    @Test
    fun `구매후기 전체 조회 - 현재 사용자가 신고한 리뷰는 사진 리뷰에서 제거 되어야 한다`() {
        val dealNo = 1111.toBigInteger()
        val prodNo = 10001875.toBigInteger()
        val prodNo2 = 10001876.toBigInteger()

        tbUserRepository.save(getTbUser.apply {
            mId = 1345895
        })
        tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo.apply {
            mId = 1345895
        })

        dealProdRepository.saveAll(listOf(
                getDealProd.apply {
                    this.dealNo = dealNo
                    this.prodNo = prodNo
                },
                getDealProd.apply {
                    this.dealNo = dealNo
                    this.prodNo = prodNo2
                }
        ))

        tbViewBasicProdInfoRepository.saveAll(listOf(
                getTbViewBasicProdInfo.apply {
                    this.prodNo = prodNo
                },
                getTbViewBasicProdInfo.apply {
                    this.prodNo = prodNo2
                }
        ))

        val tbReviews = tbReviewRepository.saveAll(listOf(
                getTbReview.apply {
                    this.prodNo = prodNo
                    this.orderSatisfaction = 5
                },
                getTbReview.apply {
                    this.prodNo = prodNo
                    this.orderSatisfaction = 4

                },
                getTbReview.apply {
                    this.prodNo = prodNo2
                    this.orderSatisfaction = 5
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
        // 신고하기
        tbReviewReportRepository.save(getTbReviewReport.apply {
            reviewSeq = tbReviews[0].reviewSeq!!
            reportMId = 1234
        })

        // 내가 신고한글 차단 (APP)
        dealService.getAllReviews(1234, dealNo, 10, WmpUserAgentType.APP.name).also {
            assertEquals(3, it.reviewList.reviewCount)
            assertEquals(3, it.reviewList.photoReviewCount)
            assertEquals(1, it.reviewList.reportedReviewCount)
            assertEquals(3, it.reviewList.reviews.size)
            assertEquals(tbReviews[2].reviewSeq!!, it.reviewList.reviews[0].reviewSeq)
            assertEquals(tbReviews[1].reviewSeq!!, it.reviewList.reviews[1].reviewSeq)
            assertEquals(tbReviews[0].reviewSeq!!, it.reviewList.reviews[2].reviewSeq)
            assertEquals(3, it.photoReviewList.photoReviewCount)
            assertEquals(3, it.photoReviewList.photoReviewImages.size)
            assertEquals(tbReviewAttachFiles[0].attachSeq!!, it.photoReviewList.photoReviewImages[0].attachSeq)
            assertEquals(tbReviewAttachFiles[1].attachSeq!!, it.photoReviewList.photoReviewImages[1].attachSeq)
            assertEquals(tbReviewAttachFiles[3].attachSeq!!, it.photoReviewList.photoReviewImages[2].attachSeq)
        }

        // 신고하지 않은 사람은 모두 노출 (PC)
        dealService.getAllReviews(3333, dealNo, 10, WmpUserAgentType.PC.name).also {
            assertEquals(3, it.reviewList.reviewCount)
            assertEquals(5, it.reviewList.photoReviewCount)
            assertEquals(0, it.reviewList.reportedReviewCount)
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

        // 내가 신고한글 차단 (APP) + 스코어 필터
        dealService.getDealReviews(1234, dealNo, Review20SortType.BEST, Review20ViewScoreType.SCORE5, 1, 10, WmpUserAgentType.APP.name).also {
            assertEquals(2, it.reviewCount)
            assertEquals(5, it.photoReviewCount)
            assertEquals(1, it.reportedReviewCount)
            assertEquals(2, it.reviews.size)
            assertEquals(tbReviews[2].reviewSeq!!, it.reviews[0].reviewSeq)
            assertEquals(tbReviews[0].reviewSeq!!, it.reviews[1].reviewSeq)
        }
    }

    @Test
    fun `구매후기 리스트 조회 - 부모상품의 리뷰가 보여야한다`() {
        val mId = 1234L
        val mId2 = 12345L
        val mId3 = 123456L
        val mId4 = 1234567L
        val dealNo = 1111.toBigInteger()
        val prodNo = 102.toBigInteger()
        val parentProdNo = 101.toBigInteger()

        // 원상품 리뷰 3개
        val tbReview = tbReviewRepository.save(getTbReview.apply {
            this.reviewMId = mId
            this.prodNo = prodNo
        })
        tbReviewRepository.save(getTbReview.apply {
            this.reviewMId = mId
            this.prodNo = prodNo
        })
        tbReviewRepository.save(getTbReview.apply {
            this.reviewMId = mId
            this.prodNo = prodNo
        })
        tbReviewRepository.save(getTbReview.apply {
            this.reviewMId = mId2
        })
        tbReviewRepository.save(getTbReview.apply {
            this.reviewMId = mId3
        })
        tbReviewProdInfoRepository.save(getTbReviewProdInfo.apply {
            this.prodNo = tbReview.prodNo
            this.totalReviewCount = 7

            this.originTotalReviewCount = 7
        })
        tbViewBasicProdInfoRepository.save(getTbViewBasicProdInfo.apply {
            this.prodNo = tbReview.prodNo
        })
        dealProdRepository.save(getDealProd.apply {
            this.dealNo = dealNo
            this.prodNo = tbReview.prodNo
        })

        // 부모 상품 리뷰
        val tbParentProdReview = tbReviewRepository.save(getTbReview.apply {
            this.reviewMId = mId
            this.prodNo = parentProdNo
        })
        tbReviewRepository.save(getTbReview.apply {
            this.reviewMId = mId
            this.prodNo = parentProdNo
        })
        tbReviewRepository.save(getTbReview.apply {
            this.reviewMId = mId
            this.prodNo = parentProdNo
        })
        tbReviewRepository.save(getTbReview.apply {
            this.reviewMId = mId
            this.prodNo = parentProdNo
        })

        tbReviewProdInfoRepository.save(getTbReviewProdInfo.apply {
            this.prodNo = tbParentProdReview.prodNo
            this.totalReviewCount = 4

            this.originTotalReviewCount = 4
        })
        tbViewBasicProdInfoRepository.save(getTbViewBasicProdInfo.apply {
            this.prodNo = tbParentProdReview.prodNo
        })
        tbProdParentMappingRepository.save(getTbProdParentMapping.apply {
            this.prodNo = tbReview.prodNo
            this.parentProdNo = tbParentProdReview.prodNo
        })

        createTestUser(mId)
        createTestUser(mId2)
        createTestUser(mId3)
        createTestUser(mId4)

        dealService.getDealReviews(1L, dealNo,
                                   Review20SortType.BEST, Review20ViewScoreType.TOTAL,
                                   1, 10,
                                   WmpUserAgentType.APP.name, true).also {
            assertEquals(11, it.reviewCount)
            assertEquals(7, it.reviews.size)
            var parentReview = it.reviews.filter { review ->
                review.reviewSeq == tbParentProdReview.reviewSeq
            }
            assertEquals(tbParentProdReview.reviewSeq, parentReview.get(0).reviewSeq)
        }

        // 구매후기 신고(동영상)
        getTbReviewReport.apply {
            this.reviewSeq = tbParentProdReview.reviewSeq!!
            reportMId = mId4
        }.also {
            tbReviewReportRepository.save(it)
        }

        tbReviewAttachFileRepository.save(
                getTbReviewAttachFile.apply {
                    this.reviewSeq = tbParentProdReview.reviewSeq!!
                    this.sortNo = 1
                }
        )
        dealService.getDealReviews(mId4, dealNo,
                                   Review20SortType.BEST, Review20ViewScoreType.TOTAL,
                                   1, 10,
                                   WmpUserAgentType.APP.name, true).also {
            assertEquals(11, it.reviewCount)
            assertEquals(7, it.reviews.size)
            assertEquals(1, it.reportedReviewCount)
            var parentReview = it.reviews.filter { review ->
                review.reviewSeq == tbParentProdReview.reviewSeq
            }
            assertEquals(tbParentProdReview.reviewSeq, parentReview.get(0).reviewSeq)
            assertEquals(true, parentReview.get(0).isReported)
        }
    }

    @Test
    fun `구매후기 리스트 조회 - 베스트리뷰 조회시 origin_review_count컬럼도 포함되어야한다`() {
        val mId = 1234L
        val dealNo = 1111.toBigInteger()

        val tbReview = tbReviewRepository.save(getTbReview.apply {
            this.reviewMId = mId
        })
        tbReviewProdInfoRepository.save(getTbReviewProdInfo.apply {
            this.prodNo = tbReview.prodNo
            this.totalReviewCount = 1
            this.originTotalReviewCount = 5
        })
        tbViewBasicProdInfoRepository.save(getTbViewBasicProdInfo.apply {
            this.prodNo = tbReview.prodNo
        })
        dealProdRepository.save(getDealProd.apply {
            this.dealNo = dealNo
            this.prodNo = tbReview.prodNo
        })

        dealService.getBestReviews(0L, dealNo,userAgentType).also {
            assertEquals(5, it.reviewList.originReviewCount)
        }
    }

    @Test
    fun `특정 딜의 리뷰 읽어오기 - 중복 상품의 리뷰를 제거해야 한다`() {
        val mId = 1111L
        val prodNo = 100.toBigInteger()
        val prodNo2 = 101.toBigInteger()
        val parentProdNo = 10.toBigInteger()
        val parentProdNo2 = 20.toBigInteger()
        val dealNo = 1111.toBigInteger()

        createTestUser(mId)
        givenProdAndDeal(dealNo, prodNo, prodNo2, parentProdNo, parentProdNo2)

        val tbReviews = tbReviewRepository.saveAll(listOf(
                getTbReview.apply {
                    this.prodNo = prodNo
                    this.reviewMId = mId
                    this.attachCount = 2
                    this.regDate = LocalDate.now().toDate()
                },
                getTbReview.apply {
                    this.prodNo = prodNo2
                    this.reviewMId = mId
                    this.attachCount = 1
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
                    this.attachCount = 1
                    this.regDate = LocalDate.now().toDate()
                }
        ))

        tbReviewProdInfoRepository.saveAll(listOf(
                getTbReviewProdInfo.apply {
                    this.prodNo = prodNo
                    this.totalReviewCount = 2
                    this.photoCount = 2
                    this.orderTotalPoint = 9
                },
                getTbReviewProdInfo.apply {
                    this.prodNo = prodNo2
                    this.totalReviewCount = 2
                    this.photoCount = 1
                    this.vodCount = 1
                    this.orderTotalPoint = 11
                },

                getTbReviewProdInfo.apply {
                    this.prodNo = parentProdNo
                    this.totalReviewCount = 2
                    this.photoCount = 2
                    this.orderTotalPoint = 9
                },
                getTbReviewProdInfo.apply {
                    this.prodNo = parentProdNo2
                    this.totalReviewCount = 3
                    this.photoCount = 1
                    this.vodCount = 1
                    this.orderTotalPoint = 11
                }
        ))

        tbViewBasicProdInfoRepository.saveAll(listOf(
                getTbViewBasicProdInfo.apply {
                    this.prodNo = parentProdNo
                },
                getTbViewBasicProdInfo.apply {
                    this.prodNo = parentProdNo2
                }
        ))

        tbProdParentMappingRepository.save(getTbProdParentMapping.apply {
            this.prodNo = prodNo
            this.parentProdNo = parentProdNo
        })
        tbProdParentMappingRepository.save(getTbProdParentMapping.apply {
            this.prodNo = prodNo2
            this.parentProdNo = parentProdNo2
        })
        tbViewBasicProdInfoRepository.saveAll(listOf(
                getTbViewBasicProdInfo.apply {
                    this.prodNo = parentProdNo
                },
                getTbViewBasicProdInfo.apply {
                    this.prodNo = parentProdNo2
                }
        ))

        tbProdParentMappingRepository.save(getTbProdParentMapping.apply {
            this.prodNo = prodNo
            this.parentProdNo = parentProdNo
        })
        tbProdParentMappingRepository.save(getTbProdParentMapping.apply {
            this.prodNo = parentProdNo2
            this.parentProdNo = prodNo
        })

        /*
        prodNo = 100
        prodNo2 = 101
        parentProdNo = 10
        parentProdNo2 = 20

            자식-부모 관계
            100-10
            20-100

            딜(1111) 포함 상품 리스트
            100, 101, 20, 10

            위의 데이터를 조회시
            100, 101, 10, 20이 중복없이 조회되어야 한다.
         */
        dealService.getDealReviews(0L, dealNo,
                                   Review20SortType.BEST, Review20ViewScoreType.TOTAL,
                                   1, 20,
                                   userAgentType,
                                   isIncludeParentProd = true).also {
            // 중복되지 않으면 4 중복되면 6개
            assertEquals(4, it.reviews.size)
        }
    }

    private fun givenProdAndDeal(dealNo: BigInteger, vararg prodNoList: BigInteger) {
        tbViewBasicProdInfoRepository.saveAll(prodNoList.map {
            getTbViewBasicProdInfo.apply {
                this.prodNo = it
            }
        })

        dealProdRepository.saveAll(prodNoList.map {
            getDealProd.apply {
                this.dealNo = dealNo
                this.prodNo = it
            }
        })
    }

    private fun createTestUser(mId: Long) {
        tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo.apply {
            this.mId = mId
        })
        tbUserRepository.save(getTbUser.apply {
            this.mId = mId
            this.exposeNameYn = YnFlag.Const.Y
        })
    }
}