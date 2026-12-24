package com.wemakeprice.review.api.deal.v3

import com.wemakeprice.review.DefaultObjectCreator
import com.wemakeprice.review.DefaultObjectCreator.getDealProd
import com.wemakeprice.review.DefaultObjectCreator.getProd
import com.wemakeprice.review.DefaultObjectCreator.getTbReview
import com.wemakeprice.review.DefaultObjectCreator.getTbReviewAttachFile
import com.wemakeprice.review.DefaultObjectCreator.getTbReviewProdInfo
import com.wemakeprice.review.DefaultObjectCreator.getTbViewBasicProdInfo
import com.wemakeprice.review.abstracts.ReviewTestAbstract
import com.wemakeprice.review.common.constants.ReviewExposeFlag
import com.wemakeprice.review.common.enums.ReviewSnsSortType
import com.wemakeprice.review.common.enums.WmpUserAgentType
import com.wemakeprice.review.config.RedisCacheConfig
import com.wemakeprice.review.dao.wmp_public.repository.DealProdRepository
import com.wemakeprice.review.dao.wmp_public.repository.ProdRepository
import com.wemakeprice.review.dao.wmp_review.entity.TbViewBasicMemberInfo
import com.wemakeprice.review.dao.wmp_review.repository.*
import com.wemakeprice.review.enums.AttachType
import com.wemakeprice.review.lib.ceil
import com.wemakeprice.review.lib.toDate
import org.junit.Before
import org.junit.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.data.redis.cache.RedisCacheManager
import java.math.BigInteger
import java.time.LocalDate
import kotlin.math.roundToInt
import kotlin.test.assertEquals
import kotlin.test.assertNull

class DealSnsServiceTest : ReviewTestAbstract() {
    @Autowired
    private lateinit var dealProdRepository: DealProdRepository

    @Autowired
    private lateinit var tbReviewRepository: TbReviewRepository

    @Autowired
    private lateinit var tbReviewAttachFileRepository: TbReviewAttachFileRepository

    @Autowired
    private lateinit var tbReviewProdInfoRepository: TbReviewProdInfoRepository

    @Autowired
    private lateinit var tbUserRepository: TbUserRepository

    @Autowired
    private lateinit var tbViewBasicMemberInfoRepository: TbViewBasicMemberInfoRepository

    @Autowired
    private lateinit var tbViewBasicProdInfoRepository: TbViewBasicProdInfoRepository

    @Autowired
    private lateinit var tbViewMngRestrictionInfoRepository: TbViewMngRestrictionInfoRepository

    @Autowired
    private lateinit var prodRepository: ProdRepository

    @Autowired
    private lateinit var tbProdParentMappingRepository: TbProdParentMappingRepository

    @Autowired
    private lateinit var dealSnsService: DealSnsService

    @Autowired
    private lateinit var redisCacheManager: RedisCacheManager

    private val userAgentType = WmpUserAgentType.APP.name

    @Before
    fun before() {
        dealProdRepository.deleteAllInBatch()
        tbReviewRepository.deleteAllInBatch()
        tbReviewAttachFileRepository.deleteAllInBatch()
        tbReviewProdInfoRepository.deleteAllInBatch()
        tbUserRepository.deleteAllInBatch()
        tbViewBasicMemberInfoRepository.deleteAllInBatch()
        tbViewBasicProdInfoRepository.deleteAllInBatch()
        tbViewMngRestrictionInfoRepository.deleteAllInBatch()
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
        redisCacheManager.getCache(RedisCacheConfig.DEAL_BEST_REVIEWS_SNS_CACHE_KEY)?.clear()
        redisCacheManager.getCache(RedisCacheConfig.DEAL_REVIEWS_SNS_CACHE_KEY)?.clear()
        redisCacheManager.getCache(RedisCacheConfig.DEAL_PROD_SUMMARY_INFOS_CACHE_KEY)?.clear()
        redisCacheManager.getCache(RedisCacheConfig.DEAL_ORIGIN_REVIEW_COUNTS_CACHE_KEY)?.clear()
    }

    private fun givenMember(mId: Long): TbViewBasicMemberInfo {
        tbUserRepository.save(DefaultObjectCreator.getTbUser.apply {
            this.mId = mId
        })

        return tbViewBasicMemberInfoRepository.save(DefaultObjectCreator.getTbViewBasicMemberInfo.apply {
            this.mId = mId
        })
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

    private fun givenPublicProdAndDeal(dealNo: BigInteger, vararg prodNoList: BigInteger) {
        prodRepository.saveAll(prodNoList.map {
            getProd.apply {
                this.prodNo = it
            }
        })

        dealProdRepository.saveAll(prodNoList.map {
            getDealProd.apply {
                this.dealNo = dealNo
                this.prodNo = it
            }
        })

        tbViewBasicProdInfoRepository.saveAll(prodNoList.map {
            getTbViewBasicProdInfo.apply {
                this.prodNo = it
            }
        })
    }

    @Test
    fun `딜의 베스트 리뷰 조회`() {
        val mId = 1L
        val dealNo = 1111.toBigInteger()
        val prodNo = 10001875.toBigInteger()
        val prodNo2 = 10001876.toBigInteger()

        givenMember(mId)
        givenProdAndDeal(dealNo, prodNo, prodNo2)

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

                    this.originPhotoCount = 2
                    this.originOrderTotalPoint = 9
                    this.originTotalReviewCount = 2
                },
                getTbReviewProdInfo.apply {
                    this.prodNo = prodNo2
                    this.totalReviewCount = 3
                    this.photoCount = 1
                    this.orderTotalPoint = 11

                    this.originPhotoCount = 1
                    this.originOrderTotalPoint = 11
                    this.originTotalReviewCount = 3
                }
        ))

        dealSnsService.getBestReviewsSns(0, dealNo, userAgentType).also {
            assertEquals(4F, it.satisfactionRate)
            assertEquals(true, it.isExposeReview)
            assertEquals(5, it.reviewList.reviewCount)
            assertEquals(5, it.reviewList.reviews.size)
            assertEquals(attachType, it.reviewList.reviews[2].reviewImages[0].attachType)
            assertEquals(attachUrl, it.reviewList.reviews[2].reviewImages[0].vod!!.uri)
            assertEquals("00:30", it.reviewList.reviews[2].reviewImages[0].vod!!.duration)
            assertEquals(AttachType.IMG.name, it.reviewList.reviews[4].reviewImages[0].attachType)
            assertNull(it.reviewList.reviews[4].reviewImages[0].vod)
        }
    }

    @Test
    fun `딜 리뷰 전체 보기`() {
        val mId = 1L
        val dealNo = 1111.toBigInteger()
        val prodNo = 10001875.toBigInteger()
        val prodNo2 = 10001876.toBigInteger()

        givenMember(mId)
        givenProdAndDeal(dealNo, prodNo, prodNo2)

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

                    this.originTotalReviewCount = 2
                    this.originPhotoCount = 2
                    this.originOrderTotalPoint = 9
                },
                getTbReviewProdInfo.apply {
                    this.prodNo = prodNo2
                    this.totalReviewCount = 3
                    this.photoCount = 1
                    this.orderTotalPoint = 11

                    this.originPhotoCount = 1
                    this.originOrderTotalPoint = 11
                    this.originTotalReviewCount = 3
                }
        ))

        dealSnsService.getAllReviewsSns(0, dealNo, 10, userAgentType).also {
            assertEquals(4F, it.satisfactionRate.satisfaction)
            assertEquals(true, it.isExposeReview)
            assertEquals(5, it.reviewList.reviewCount)
            assertEquals(5, it.reviewList.reviews.size)
            assertEquals(attachType, it.reviewList.reviews[2].reviewImages[0].attachType)
            assertEquals(attachUrl, it.reviewList.reviews[2].reviewImages[0].vod!!.uri)
            assertEquals("00:30", it.reviewList.reviews[2].reviewImages[0].vod!!.duration)
        }
    }

    @Test
    fun `특정 딜의 리뷰 읽어오기 (리스팅)`() {
        val mId = 1L
        val dealNo = 1111.toBigInteger()
        val prodNo = 10001875.toBigInteger()
        val prodNo2 = 10001876.toBigInteger()

        givenMember(mId)
        givenProdAndDeal(dealNo, prodNo, prodNo2)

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

        dealSnsService.getDealReviewsSns(0, dealNo, ReviewSnsSortType.RECENTLY, 1, 10, userAgentType, false).also {
            assertEquals(5, it.reviewCount)
            assertEquals(5, it.reviews.size)
            assertEquals(attachType, it.reviews[2].reviewImages[0].attachType)
            assertEquals(attachUrl, it.reviews[2].reviewImages[0].vod!!.uri)
            assertEquals("00:30", it.reviews[2].reviewImages[0].vod!!.duration)
        }
    }

    @Test
    fun `특정 딜의 리뷰 읽어오기, 사진리뷰만 보기`() {
        val mId = 1L
        val dealNo = 1111.toBigInteger()
        val prodNo = 10001875.toBigInteger()
        val prodNo2 = 10001876.toBigInteger()

        givenMember(mId)
        givenProdAndDeal(dealNo, prodNo, prodNo2)

        val tbReviews = tbReviewRepository.saveAll(listOf(
                getTbReview.apply {
                    this.prodNo = prodNo
                    this.reviewMId = mId
                    this.attachCount = 2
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
                    this.attachCount = 1
                    this.regDate = LocalDate.now().toDate()
                },
                getTbReview.apply {
                    this.prodNo = prodNo2
                    this.reviewMId = mId
                    this.attachVodCount = 1
                },
                getTbReview.apply {
                    this.prodNo = prodNo2
                    this.reviewMId = mId
                    this.regDate = LocalDate.now().toDate()
                }
        ))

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
                },
                getTbReviewAttachFile.apply {
                    this.reviewSeq = tbReviews[3].reviewSeq!!
                    this.sortNo = 1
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
                }
        ))

        dealSnsService.getDealReviewsSns(0, dealNo, ReviewSnsSortType.RECENTLY, 1, 10, userAgentType, true).also {
            assertEquals(3, it.reviewCount)
            assertEquals(3, it.reviews.size)
        }

        val tbViewBasicProdInfo = tbViewBasicProdInfoRepository.findByProdNo(prodNo)
        val tbViewBasicProdInfo2 = tbViewBasicProdInfoRepository.findByProdNo(prodNo2)

        tbViewBasicProdInfoRepository.save(tbViewBasicProdInfo2!!.apply { dcateCd = 1 })

        tbViewMngRestrictionInfoRepository.save(DefaultObjectCreator.getTbViewMngRestrictionInfo.apply {
            this.prodNo = tbViewBasicProdInfo!!.prodNo
            cateCd = tbViewBasicProdInfo.dcateCd
            useYn = ReviewExposeFlag.UnExposeLowerCase
        })

        // 리뷰노출제한된 상품의 리뷰는 조회되면 안된다
        dealSnsService.getDealReviewsSns(0, dealNo, ReviewSnsSortType.RECENTLY, 1, 10, userAgentType, true).also {
            assertEquals(2, it.reviewCount)
            assertEquals(2, it.reviews.size)
        }
    }

    @Test
    fun getDealProdSummaryInfo() {
        var mId = 111L
        var dealNo = 123.toBigInteger()
        var prodNo = 1234.toBigInteger()
        var prodNo2 = 1235.toBigInteger()
        var prodNo3 = 1236.toBigInteger()

        givenMember(mId)
        givenPublicProdAndDeal(dealNo, prodNo, prodNo2, prodNo3)

        tbReviewRepository.save(getTbReview.apply {
            this.prodNo = prodNo
            this.orderSatisfaction = 3
            this.reviewMId = mId
        })

        tbReviewRepository.save(getTbReview.apply {
            this.prodNo = prodNo
            this.orderSatisfaction = 5
            this.reviewMId = mId
        })

        tbReviewRepository.save(getTbReview.apply {
            this.prodNo = prodNo2
            this.orderSatisfaction = 2
            this.reviewMId = mId
        })

        tbReviewRepository.save(getTbReview.apply {
            this.prodNo = prodNo3
            this.orderSatisfaction = 2
            this.reviewMId = mId
        })

        tbReviewRepository.save(getTbReview.apply {
            this.prodNo = prodNo3
            this.orderSatisfaction = 4
            this.reviewMId = mId
        })

        tbReviewRepository.save(getTbReview.apply {
            this.prodNo = prodNo3
            this.orderSatisfaction = 5
            this.reviewMId = mId
        })

        tbReviewProdInfoRepository.save(getTbReviewProdInfo.apply {
            this.prodNo = prodNo
            this.totalReviewCount = 2
            this.orderTotalPoint = 8
        })

        tbReviewProdInfoRepository.save(getTbReviewProdInfo.apply {
            this.prodNo = prodNo2
            this.totalReviewCount = 1
            this.orderTotalPoint = 2
        })

        tbReviewProdInfoRepository.save(getTbReviewProdInfo.apply {
            this.prodNo = prodNo3
            this.totalReviewCount = 3
            this.orderTotalPoint = 11
        })

        dealSnsService.getProdReviewSummaryInfo(dealNo).also {
            assertEquals(it.size, 3)

            assertEquals(it[0].prodNo, prodNo)
            assertEquals(it[0].satisfactionRate, 4F)
            assertEquals(it[0].reviewCount, 2)

            assertEquals(it[1].prodNo, prodNo2)
            assertEquals(it[1].satisfactionRate, 2F)
            assertEquals(it[1].reviewCount, 1)

            assertEquals(it[2].prodNo, prodNo3)
            assertEquals(it[2].satisfactionRate,
                         (((11F / 3F * 10000).roundToInt()).toFloat() / 10000).ceil(1))
            assertEquals(it[2].reviewCount, 3)
        }
    }

    @Test
    fun `getDealProdSummaryInfo - 상품 미 존재 `() {
        var mId = 111L
        var dealNo = 123.toBigInteger()

        givenMember(mId)
        givenPublicProdAndDeal(dealNo)

        dealSnsService.getProdReviewSummaryInfo(dealNo).also {
            assert(it.isEmpty())
        }
    }

    @Test
    fun `getDealProdSummaryInfo - 상품리뷰 미 존재 `() {
        var mId = 111L
        var dealNo = 123.toBigInteger()
        var prodNo = 1234.toBigInteger()
        var prodNo2 = 1235.toBigInteger()

        givenMember(mId)
        givenPublicProdAndDeal(dealNo, prodNo, prodNo2)

        dealSnsService.getProdReviewSummaryInfo(dealNo).also {
            assertEquals(it.size, 2)
        }
    }

    @Test
    fun `getDealProdSummaryInfo - 상품리뷰 미 존재 및 존재 혼합 `() {
        var mId = 111L
        var dealNo = 123.toBigInteger()
        var prodNo = 1234.toBigInteger()
        var prodNo2 = 1235.toBigInteger()

        givenMember(mId)
        givenPublicProdAndDeal(dealNo, prodNo, prodNo2)

        tbReviewRepository.save(getTbReview.apply {
            this.prodNo = prodNo2
            this.orderSatisfaction = 2
            this.reviewMId = mId
        })

        tbReviewProdInfoRepository.save(getTbReviewProdInfo.apply {
            this.prodNo = prodNo2
            this.totalReviewCount = 1
            this.orderTotalPoint = 2
        })

        dealSnsService.getProdReviewSummaryInfo(dealNo).also {
            assertEquals(it.size, 2)
            assertEquals(it[0].prodNo, prodNo)
            assertEquals(it[0].satisfactionRate, 0F)
            assertEquals(it[0].reviewCount, 0)

            assertEquals(it[1].prodNo, prodNo2)
            assertEquals(it[1].satisfactionRate, 2F)
            assertEquals(it[1].reviewCount, 1)
        }
    }

    @Test
    fun `특정 딜의 리뷰 읽어오기 (리스팅) - 부모상품 추가`() {
        val mId = 1L
        val dealNo = 1111.toBigInteger()
        val prodNo = 10001875.toBigInteger()
        val prodNo2 = 10001876.toBigInteger()
        val parentProdNo = 1000.toBigInteger()
        val parentProdNo2 = 10000.toBigInteger()

        givenMember(mId)
        givenProdAndDeal(dealNo, prodNo, prodNo2)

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

        dealSnsService.getDealReviewsSns(0, dealNo, ReviewSnsSortType.RECENTLY, 1, 20, userAgentType, false).also {
            assertEquals(5, it.reviewCount)
            assertEquals(5, it.reviews.size)
            assertEquals(attachType, it.reviews[2].reviewImages[0].attachType)
            assertEquals(attachUrl, it.reviews[2].reviewImages[0].vod!!.uri)
            assertEquals("00:30", it.reviews[2].reviewImages[0].vod!!.duration)
        }

        tbProdParentMappingRepository.save(DefaultObjectCreator.getTbProdParentMapping.apply {
            this.prodNo = prodNo
            this.parentProdNo = parentProdNo
        })
        tbProdParentMappingRepository.save(DefaultObjectCreator.getTbProdParentMapping.apply {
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
        Thread.sleep(5000L)
        // 부모 상품 추가
        dealSnsService.getDealReviewsSns(0, dealNo, ReviewSnsSortType.RECENTLY, 1, 20, userAgentType, false, isIncludeParentProd = true).also {
            assertEquals(10, it.reviewCount)
            assertEquals(10, it.reviews.size)
        }
    }


    @Test
    fun `특정 딜의 리뷰 읽어오기, 사진리뷰만 보기 - 부모상품추가`() {
        val mId = 1L
        val dealNo = 1111.toBigInteger()
        val parentDealNo = 12.toBigInteger()
        val prodNo = 10001875.toBigInteger()
        val prodNo2 = 10001876.toBigInteger()
        val parentProdNo = 1.toBigInteger()
        val parentProdNo2 = 12.toBigInteger()


        givenMember(mId)
        givenProdAndDeal(dealNo, prodNo, prodNo2)
        givenProdAndDeal(parentDealNo, parentProdNo, parentProdNo2)

        val tbReviews = tbReviewRepository.saveAll(listOf(
                getTbReview.apply {
                    this.prodNo = prodNo
                    this.reviewMId = mId
                    this.attachCount = 2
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
                    this.attachCount = 1
                    this.regDate = LocalDate.now().toDate()
                },
                getTbReview.apply {
                    this.prodNo = prodNo2
                    this.reviewMId = mId
                    this.attachVodCount = 1
                },
                getTbReview.apply {
                    this.prodNo = prodNo2
                    this.reviewMId = mId
                    this.regDate = LocalDate.now().toDate()
                },
                getTbReview.apply {
                    this.prodNo = parentProdNo
                    this.reviewMId = mId
                    this.attachCount = 2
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
                },
                getTbReview.apply {
                    this.prodNo = parentProdNo2
                    this.reviewMId = mId
                    this.attachVodCount = 1
                },
                getTbReview.apply {
                    this.prodNo = parentProdNo2
                    this.reviewMId = mId
                    this.regDate = LocalDate.now().toDate()
                }
        ))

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
                },
                getTbReviewAttachFile.apply {
                    this.reviewSeq = tbReviews[3].reviewSeq!!
                    this.sortNo = 1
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
        Thread.sleep(5000L)

        dealSnsService.getDealReviewsSns(0, dealNo, ReviewSnsSortType.RECENTLY, 1, 10, userAgentType, true).also {
            assertEquals(3, it.reviewCount)
            assertEquals(3, it.reviews.size)
        }

        tbProdParentMappingRepository.save(DefaultObjectCreator.getTbProdParentMapping.apply {
            this.prodNo = prodNo
            this.parentProdNo = parentProdNo
        })
        tbProdParentMappingRepository.save(DefaultObjectCreator.getTbProdParentMapping.apply {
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
        Thread.sleep(5000L)
        // 부모 상품 추가
        dealSnsService.getDealReviewsSns(0, dealNo, ReviewSnsSortType.RECENTLY, 1, 20, userAgentType, false, isIncludeParentProd = true).also {
            assertEquals(10, it.reviewCount)
            assertEquals(10, it.reviews.size)
        }
    }

    @Test
    fun `딜의 베스트리뷰 조회시 origin_review_count컬럼도 포함되어야한다`() {
        val mId = 1L
        val dealNo = 1111.toBigInteger()
        val prodNo = 10001875.toBigInteger()
        val prodNo2 = 10001876.toBigInteger()

        givenMember(mId)
        givenProdAndDeal(dealNo, prodNo, prodNo2)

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

                    this.originPhotoCount = 2
                    this.originOrderTotalPoint = 9
                    this.originTotalReviewCount = 2
                },
                getTbReviewProdInfo.apply {
                    this.prodNo = prodNo2
                    this.totalReviewCount = 3
                    this.photoCount = 1
                    this.orderTotalPoint = 11

                    this.originTotalReviewCount = 3
                    this.originPhotoCount = 1
                    this.originOrderTotalPoint = 11
                }
        ))

        dealSnsService.getBestReviewsSns(0, dealNo, userAgentType).also {
            assertEquals(4F, it.satisfactionRate)
            assertEquals(true, it.isExposeReview)
            assertEquals(5, it.reviewList.reviewCount)
            assertEquals(5, it.reviewList.reviews.size)
            assertEquals(attachType, it.reviewList.reviews[2].reviewImages[0].attachType)
            assertEquals(attachUrl, it.reviewList.reviews[2].reviewImages[0].vod!!.uri)
            assertEquals("00:30", it.reviewList.reviews[2].reviewImages[0].vod!!.duration)
            assertEquals(AttachType.IMG.name, it.reviewList.reviews[4].reviewImages[0].attachType)
            assertNull(it.reviewList.reviews[4].reviewImages[0].vod)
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

        givenMember(mId)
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

        tbProdParentMappingRepository.save(DefaultObjectCreator.getTbProdParentMapping.apply {
            this.prodNo = prodNo
            this.parentProdNo = parentProdNo
        })
        tbProdParentMappingRepository.save(DefaultObjectCreator.getTbProdParentMapping.apply {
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

        tbProdParentMappingRepository.save(DefaultObjectCreator.getTbProdParentMapping.apply {
            this.prodNo = prodNo
            this.parentProdNo = parentProdNo
        })
        tbProdParentMappingRepository.save(DefaultObjectCreator.getTbProdParentMapping.apply {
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
        dealSnsService.getDealReviewsSns(0, dealNo, ReviewSnsSortType.RECENTLY, 1, 20, userAgentType, false, isIncludeParentProd = true).also {
            // 중복되지 않으면 4 중복되면 6개
            assertEquals(4, it.reviews.size)
        }
    }
}