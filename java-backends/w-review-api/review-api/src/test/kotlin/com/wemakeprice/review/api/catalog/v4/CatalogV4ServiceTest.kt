package com.wemakeprice.review.api.catalog.v4

import com.wemakeprice.review.DefaultEpReviewCreator.getEpReview
import com.wemakeprice.review.DefaultEpReviewCreator.getImage
import com.wemakeprice.review.DefaultObjectCreator
import com.wemakeprice.review.DefaultObjectCreator.getTbReview
import com.wemakeprice.review.DefaultObjectCreator.getTbReviewProdInfo
import com.wemakeprice.review.abstracts.ReviewTestAbstract
import com.wemakeprice.review.api.catalog.v4.dto.CatalogSearchFilter
import com.wemakeprice.review.common.ReviewDtoConverter
import com.wemakeprice.review.common.constants.EpReviewConst
import com.wemakeprice.review.common.enums.ReviewSnsSortType
import com.wemakeprice.review.config.RedisCacheConfig
import com.wemakeprice.review.dao.mongo.entity.EpReview
import com.wemakeprice.review.dao.wmp_review.entity.TbReview
import com.wemakeprice.review.dao.wmp_review.entity.TbViewBasicMemberInfo
import com.wemakeprice.review.dao.wmp_review.entity.TbViewBasicProdInfo
import com.wemakeprice.review.dao.wmp_review.entity.custom.ReviewSns
import com.wemakeprice.review.dao.wmp_review.repository.*
import com.wemakeprice.review.dao.wsin.entity.BuycdtSet
import com.wemakeprice.review.dao.wsin.entity.CtlgWsProdMap
import com.wemakeprice.review.dao.wsin.repository.BuycdtSetRepository
import com.wemakeprice.review.dao.wsin.repository.CtlgWsProdMapRepository
import com.wemakeprice.review.enums.YnFlag
import com.wemakeprice.review.lib.plusDays
import com.wemakeprice.review.lib.toDate
import com.wemakeprice.review.lib.toString
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.data.mongodb.core.ReactiveMongoTemplate
import org.springframework.data.redis.cache.RedisCacheManager
import java.math.BigInteger
import java.time.LocalDateTime
import java.util.*
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class CatalogV4ServiceTest : ReviewTestAbstract(
) {
    @Autowired
    private lateinit var tbUserRepository: TbUserRepository

    @Autowired
    private lateinit var tbViewBasicMemberInfoRepository: TbViewBasicMemberInfoRepository

    @Autowired
    private lateinit var tbViewBasicProdInfoRepository: TbViewBasicProdInfoRepository

    @Autowired
    private lateinit var wsinCtlgBuycdtSetProdMappingRepository: WsinCtlgBuycdtSetProdMappingRepository

    @Autowired
    private lateinit var tbReviewRepository: TbReviewRepository

    @Autowired
    private lateinit var tbReviewProdInfoRepository: TbReviewProdInfoRepository

    @Autowired
    private lateinit var ctlgWsProdMapRepository: CtlgWsProdMapRepository

    @Autowired
    private lateinit var buycdtSetRepository: BuycdtSetRepository

    @Autowired
    private lateinit var mongoTemplate: ReactiveMongoTemplate

    @Autowired
    private lateinit var catalogV4Service: CatalogV4Service

    @Autowired
    private lateinit var redisCacheManager: RedisCacheManager

    @Autowired
    private lateinit var reviewDtoConverter: ReviewDtoConverter

    companion object {
        const val mongoReviewId1 = "7b642019e64309ac86c866061e7ede7e"
        const val mongoReviewId2 = "7b642019e64309ac86c866061e7ede7a"
        const val mongoReviewId3 = "7b642019e64309ac86c866061e7ede7d"
        const val mongoReviewId4 = "7b642019e64309ac86c866061e7ede7f"
        const val mongoReviewId5 = "7b642019e64309ac86c866061e7ede7g"
        const val mongoReviewId6 = "7b642019e64309ac86c866061e7ede7h"
        const val mongoReviewId7 = "7b642019e64309ac86c866061e7ede7i"
        const val mongoReviewId8 = "7b642019e64309ac86c866061e7ede7j"
        const val mongoProdId1 = "6dcbf42eb60f7bd770953c14b2521cb6"
        const val mongoProdId2 = "6dcbf42eb60f7bd770953c14b2521cb2"
        const val mongoProdId3 = "6dcbf42eb60f7bd770953c14b2521cb5"
        const val mongoProdId4 = "6dcbf42eb60f7bd770953c14b2521cb9"
        const val mongoProdId5 = "6dcbf42eb60f7bd770953c14b2521cf2"
        const val mongoProdId6 = "6dcbf42eb60f7bd770953c14b2521cf3"
        const val mongoProdId7 = "6dcbf42eb60f7bd770953c14b2521cf4"
        const val mongoProdId8 = "6dcbf42eb60f7bd770953c14b2521cf5"
    }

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
        tbViewBasicMemberInfoRepository.deleteAllInBatch()
        tbViewBasicProdInfoRepository.deleteAllInBatch()
        wsinCtlgBuycdtSetProdMappingRepository.deleteAllInBatch()
        tbReviewProdInfoRepository.deleteAllInBatch()
        buycdtSetRepository.deleteAllInBatch()
        mongoTemplate.dropCollection("ep_review").block()
        mongoTemplate.createCollection("ep_review").block()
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

    private fun givenProdAndCatalog(prodNo: BigInteger, catalogSeq: Long): TbViewBasicProdInfo {
        return tbViewBasicProdInfoRepository.save(DefaultObjectCreator.getTbViewBasicProdInfo.apply {
            this.prodNo = prodNo
        }).also {
            wsinCtlgBuycdtSetProdMappingRepository.save(DefaultObjectCreator.getWsinCtlgBuycdtSetProdMapping.apply {
                this.prodNo = prodNo
                this.ctlgSeq = catalogSeq
            })
        }
    }

    fun createMongoData(prodString: String, catalogSeq: BigInteger, epReview: EpReview): EpReview? {
        val returnData = mongoTemplate.insert(epReview, EpReviewConst.COLLECTION_NAME).block()
        buycdtSetRepository.save(BuycdtSet(
                buycdtSetSeq = null,
                ctlgSeq = catalogSeq,
                ctlgNm = "Test",
                dfltYn = "Y",
                naverMainType = "A"
        )).also {
            ctlgWsProdMapRepository.save(CtlgWsProdMap(
                    wsProdSeq = prodString,
                    buycdtSetSeq = it.buycdtSetSeq!!,
                    regId = "mongoTest",
                    regDt = Date(),
                    chgId = "mongoTest",
                    chgDt = Date(),
                    validDt = Date(),
                    validYn = YnFlag.Const.Y
            ))
        }

        return returnData
    }

    @Test
    fun `getAllReviews - 기본`() {
        val mId = 1111L
        val prodNo = 1234.toBigInteger()
        val catalogSeq = 11L

        givenMember(mId)
        givenProdAndCatalog(prodNo, catalogSeq)
        createMongoData(mongoProdId1, catalogSeq.toBigInteger(), getEpReview.apply {
            reviewId = mongoReviewId1
            productId = mongoProdId1
        })

        tbReviewRepository.save(getTbReview.apply {
            this.prodNo = prodNo
            this.reviewMId = mId
            this.orderSatisfaction = 3
        })

        tbReviewProdInfoRepository.save(getTbReviewProdInfo.apply {
            this.prodNo = prodNo
            this.orderTotalPoint = 3
            this.totalReviewCount = 1
        })

        catalogV4Service.getAllReviewsCatalog(mId, catalogSeq, 20L, true).also {
            assert(it.reviewList.reviews.size == 2)
            assert(it.reviewList.reviewCount == 2L)
            assert(it.satisfactionRate.satisfaction == 4F)
            assert(it.satisfactionRate.rateItems[2].percentage == 50)
            assert(it.isExistBothWmpAndEp)
        }
    }

    @Test
    fun `getAllReviews - WMP 리뷰가 20개이상 최신`() {
        val mId = 1111L
        val prodNo = 1234.toBigInteger()
        val catalogSeq = 11L

        givenMember(mId)
        givenProdAndCatalog(prodNo, catalogSeq)
        createMongoData(mongoProdId1, catalogSeq.toBigInteger(), getEpReview.apply {
            reviewId = mongoReviewId1
            productId = mongoProdId1
            registeredTime = LocalDateTime.now().minusMonths(2).toDate()
        })

        for (i in 1..30) {
            tbReviewRepository.save(getTbReview.apply {
                this.prodNo = prodNo
                this.reviewMId = mId
                this.orderSatisfaction = 3
                this.regDate = Date().plusDays(i.toLong())
            })
        }

        tbReviewProdInfoRepository.save(getTbReviewProdInfo.apply {
            this.prodNo = prodNo
            this.orderTotalPoint = 3
            this.totalReviewCount = 30
            this.originTotalReviewCount = 30
        })

        catalogV4Service.getAllReviewsCatalog(mId, catalogSeq, 20L, true).also {
            assert(it.reviewList.reviews.size == 20)
            assert(it.reviewList.reviewCount == 31L)
            assert(it.isExistBothWmpAndEp)

            assert(it.reviewList.reviews.none { reviews -> reviews.mallId != EpReviewConst.WMP_REVIEW })
        }
    }

    @Test
    fun `getAllReviews - EP 리뷰가 20개이상 최신 베스트 1개 포함`() {
        val mId = 1111L
        val prodNo = 1234.toBigInteger()
        val catalogSeq = 11L

        givenMember(mId)
        givenProdAndCatalog(prodNo, catalogSeq)

        for (i in 1..30) {
            val regDate = LocalDateTime.now().minusDays(i.toLong()).toDate()
            createMongoData(mongoProdId1,
                            catalogSeq.toBigInteger(),
                            getEpReview.apply {
                                reviewId = mongoReviewId1.replace("7e", i.toString())
                                productId = mongoProdId1
                                content += i
                                registeredTime = regDate
                            })
        }

        tbReviewRepository.save(getTbReview.apply {
            this.prodNo = prodNo
            this.reviewMId = mId
            this.orderSatisfaction = 5
            this.regDate = LocalDateTime.now().minusMonths(2).toDate()
            this.attachCount = 1
            this.content = "BestReview1"
        })

        tbReviewProdInfoRepository.save(getTbReviewProdInfo.apply {
            this.prodNo = prodNo
            this.orderTotalPoint = 3
            this.totalReviewCount = 1
        })

        catalogV4Service.getAllReviewsCatalog(mId, catalogSeq, 20L, true).also {
            assert(it.reviewList.reviews.size == 20)
            assert(it.reviewList.reviewCount == 31L)
            assert(it.isExistBothWmpAndEp)

            for (i in 1..19) {
                assert(it.reviewList.reviews[i].mallId != EpReviewConst.WMP_REVIEW)
            }
        }
    }

    @Test
    fun `getAllReviews - WMP 리뷰만 존재`() {
        val mId = 1111L
        val prodNo = 1234.toBigInteger()
        val catalogSeq = 11L

        givenMember(mId)
        givenProdAndCatalog(prodNo, catalogSeq)

        for (i in 1..30) {
            tbReviewRepository.save(getTbReview.apply {
                this.prodNo = prodNo
                this.reviewMId = mId
                this.orderSatisfaction = 3
                this.regDate = LocalDateTime.now().minusDays(i.toLong()).toDate()
            })
        }

        tbReviewProdInfoRepository.save(getTbReviewProdInfo.apply {
            this.prodNo = prodNo
            this.orderTotalPoint = 3
            this.totalReviewCount = 30
            this.originTotalReviewCount = 30
        })

        catalogV4Service.getAllReviewsCatalog(mId, catalogSeq, 20L, true).also {
            assert(it.reviewList.reviews.size == 20)
            assert(it.reviewList.reviewCount == 30L)
            assert(!it.isExistBothWmpAndEp)

            for (i in 0..19) {
                assert(it.reviewList.reviews[i].mallId == EpReviewConst.WMP_REVIEW)
            }
        }
    }

    @Test
    fun `getAllReviews - EP 리뷰만 존재`() {
        val mId = 1111L
        val prodNo = 1234.toBigInteger()
        val catalogSeq = 11L

        givenMember(mId)
        givenProdAndCatalog(prodNo, catalogSeq)

        for (i in 1..30) {
            val regDate = LocalDateTime.now().minusDays(i.toLong()).toDate()
            createMongoData(prodNo.toString(),
                            catalogSeq.toBigInteger(),
                            getEpReview.apply {
                                reviewId = mongoReviewId1.replace("7e", i.toString())
                                productId = prodNo.toString()
                                content += i
                                registeredTime = regDate
                            })
        }

        catalogV4Service.getAllReviewsCatalog(mId, catalogSeq, 20L, true).also {
            assert(it.reviewList.reviews.size == 20)
            assert(it.reviewList.reviewCount == 30L)
            assert(!it.isExistBothWmpAndEp)

            for (i in 0..19) {
                assert(it.reviewList.reviews[i].mallId != EpReviewConst.WMP_REVIEW)
            }
        }
    }

    @Test
    fun `getAllReviews - 베스트5개 - EP - WMP - WMP - EP 최신순`() {
        val mId = 1111L
        val prodNo = 1234.toBigInteger()
        val catalogSeq = 11L

        givenMember(mId)
        givenProdAndCatalog(prodNo, catalogSeq)

        createMongoData(mongoProdId1,
                        catalogSeq.toBigInteger(),
                        getEpReview.apply {
                            reviewId = mongoReviewId1
                            productId = mongoProdId1
                            registeredTime = LocalDateTime.now().minusDays(1).toDate()
                        })


        createMongoData(mongoProdId2,
                        catalogSeq.toBigInteger(),
                        getEpReview.apply {
                            reviewId = mongoReviewId1
                            productId = mongoProdId2
                            registeredTime = LocalDateTime.now().minusDays(4).toDate()
                        })

        tbReviewRepository.save(getTbReview.apply {
            this.prodNo = prodNo
            this.reviewMId = mId
            this.orderSatisfaction = 3
            this.regDate = LocalDateTime.now().minusDays(2.toLong()).toDate()
        })

        tbReviewRepository.save(getTbReview.apply {
            this.prodNo = prodNo
            this.reviewMId = mId
            this.orderSatisfaction = 3
            this.regDate = LocalDateTime.now().minusDays(3.toLong()).toDate()
        })

        for (i in 1..5) {
            tbReviewRepository.save(getTbReview.apply {
                this.prodNo = prodNo
                this.reviewMId = mId
                this.orderSatisfaction = 5
                this.regDate = LocalDateTime.now().minusMonths(i.toLong()).toDate()
                this.score = 500F
                this.attachCount = 1
                this.content = "BestReview$i"
            })
        }

        tbReviewProdInfoRepository.save(getTbReviewProdInfo.apply {
            this.prodNo = prodNo
            this.orderTotalPoint = 3
            this.totalReviewCount = 7
            this.originTotalReviewCount = 7
        })

        catalogV4Service.getAllReviewsCatalog(mId, catalogSeq, 20L, true).also {
            assert(it.reviewList.reviews.size == 9)
            assert(it.reviewList.reviewCount == 9L)

            for (i in 0..4) {
                assert(it.reviewList.reviews[i].mallId == EpReviewConst.WMP_REVIEW)
            }

            assert(it.reviewList.reviews[5].mallId != EpReviewConst.WMP_REVIEW)
            assert(it.reviewList.reviews[6].mallId == EpReviewConst.WMP_REVIEW)
            assert(it.reviewList.reviews[7].mallId == EpReviewConst.WMP_REVIEW)
            assert(it.reviewList.reviews[8].mallId != EpReviewConst.WMP_REVIEW)

            assert(it.isExistBothWmpAndEp)
        }
    }

    @Test
    fun `getAllReviews - EP 리뷰 같은 날짜 정렬`() {
        val mId = 1111L
        val prodNo = 1234.toBigInteger()
        val catalogSeq = 11L

        givenMember(mId)
        givenProdAndCatalog(prodNo, catalogSeq)

        createMongoData(mongoProdId1,
                        catalogSeq.toBigInteger(),
                        getEpReview.apply {
                            reviewId = mongoReviewId1
                            productId = mongoProdId1
                            registeredTime = "2022-10-01".toDate()
                        })

        createMongoData(mongoProdId2,
                        catalogSeq.toBigInteger(),
                        getEpReview.apply {
                            reviewId = mongoReviewId2
                            productId = mongoProdId2
                            registeredTime = "2022-10-01".toDate()
                        })

        createMongoData(mongoProdId3,
                        catalogSeq.toBigInteger(),
                        getEpReview.apply {
                            reviewId = mongoReviewId3
                            productId = mongoProdId3
                            registeredTime = "2022-10-01".toDate()
                        })

        catalogV4Service.getAllReviewsCatalog(mId, catalogSeq, 20L, true).also {
            assert(it.reviewList.reviews.size == 3)
            assert(it.reviewList.reviewCount == 3L)
            assert(it.reviewList.reviews[0].reviewSeqEp == mongoReviewId1)
            assert(it.reviewList.reviews[1].reviewSeqEp == mongoReviewId3)
            assert(it.reviewList.reviews[2].reviewSeqEp == mongoReviewId2)
            assert(it.reviewList.lastReviewSeqEP == mongoReviewId2)
        }
    }

    @Test
    fun `getCatalogReviews - 사진만 보기 photoOnly=true, images 한개 이상 존재`() {
        val mId = 1111L
        val prodNo = 1234.toBigInteger()
        val catalogSeq = 11L

        givenMember(mId)
        givenProdAndCatalog(prodNo, catalogSeq)

        // save wmp reviews
        val tbReviews = mutableListOf<TbReview>()

        for (i in 30 downTo 1) {
            tbReviews.add(getTbReview.apply {
                this.prodNo = prodNo
                this.reviewMId = mId
                this.orderSatisfaction = 3
                this.content = "WMP REVIEW"
                this.regDate = LocalDateTime.now().minusDays(i.toLong()).toDate()
            })
        }

        tbReviews[29].attachCount = 1
        tbReviews[28].attachCount = 1
        tbReviews[27].attachVodCount = 1

        tbReviewRepository.saveAll(tbReviews)
        tbReviewProdInfoRepository.save(getTbReviewProdInfo.apply {
            this.prodNo = prodNo
            this.orderTotalPoint = 3
            this.totalReviewCount = tbReviews.size
        })

        // save ep reviews
        for (i in 30 downTo 1) {
            val regDate = LocalDateTime.now().minusDays(i.toLong()).toDate()

            createMongoData(prodNo.toString(),
                            catalogSeq.toBigInteger(),
                            getEpReview.apply {
                                productId = prodNo.toString()
                                content += i
                                images = if (i % 2 == 1) listOf(getImage) else listOf()
                                registeredTime = regDate.toString("yyyy-MM-dd").toDate()
                            }
            )
        }

        var catalogSearchFilter = CatalogSearchFilter(
                limit = 20,
                sortType = ReviewSnsSortType.RECENTLY,
                photoReviewOnly = false,
                isIncludeEp = true)

        catalogV4Service.getCatalogReviews(mId, catalogSeq, catalogSearchFilter).also {
            assert(it.reviews.size == 20)
            assert(it.reviewCount == 60L)
            it.reviews.forEachIndexed { i, r ->
                if (i % 2 == 0) {
                    assert(r.mallId == EpReviewConst.WMP_REVIEW)
                } else {
                    assert(r.mallId != EpReviewConst.WMP_REVIEW)
                }
            }
        }

        catalogSearchFilter = CatalogSearchFilter(
                limit = 20,
                sortType = ReviewSnsSortType.RECENTLY,
                photoReviewOnly = true,
                isIncludeEp = true)

        catalogV4Service.getCatalogReviews(mId, catalogSeq, catalogSearchFilter).also {
            assert(it.reviews.size == 18)
            assert(it.reviewCount == 18L)
            var wmpCount = 0
            var epCount = 0
            it.reviews.forEach { r ->
                if (r.mallId == EpReviewConst.WMP_REVIEW) {
                    wmpCount++
                } else {
                    epCount++
                    assert(r.reviewImages!![0].uri == getImage.cdnImageLink)
                }
            }
            assert(wmpCount == 3)
            assert(epCount == 15)
        }
    }

    @Test
    fun `getCatalogReviews - 사진만 보기 photoOnly=true images 개수 케이스별 노출`() {
        val mId = 1111L
        val prodNo = 1234.toBigInteger()
        val catalogSeq = 11L

        givenMember(mId)
        givenProdAndCatalog(prodNo, catalogSeq)

        // save wmp reviews
        val tbReviews = mutableListOf<TbReview>()

        for (i in 30 downTo 1) {
            tbReviews.add(getTbReview.apply {
                this.prodNo = prodNo
                this.reviewMId = mId
                this.orderSatisfaction = 3
                this.content = "WMP REVIEW"
                this.regDate = LocalDateTime.now().minusDays(i.toLong()).toDate()
                this.attachCount = if (i % 2 == 1) 1 else 0
            })
        }

        tbReviewRepository.saveAll(tbReviews)
        tbReviewProdInfoRepository.save(getTbReviewProdInfo.apply {
            this.prodNo = prodNo
            this.orderTotalPoint = 3
            this.totalReviewCount = tbReviews.size
        })

        // save ep reviews
        // SUCCESS
        val nowDate = LocalDateTime.now()
        createMongoData(prodNo.toString(),
                        catalogSeq.toBigInteger(),
                        getEpReview.apply {
                            productId = prodNo.toString()
                            images = listOf(getImage)
                            registeredTime = nowDate.minusDays(1).toDate().toString("yyyy-MM-dd").toDate()
                        }
        )

        createMongoData(prodNo.toString(),
                        catalogSeq.toBigInteger(),
                        getEpReview.apply {
                            productId = prodNo.toString()
                            images = listOf()
                            registeredTime = nowDate.minusDays(2).toDate().toString("yyyy-MM-dd").toDate()
                        }
        )
        // ERROR
        createMongoData(prodNo.toString(),
                        catalogSeq.toBigInteger(),
                        getEpReview.apply {
                            productId = prodNo.toString()
                            images = listOf(getImage)
                            registeredTime = nowDate.minusDays(3).toDate().toString("yyyy-MM-dd").toDate()
                        }
        )
        createMongoData(prodNo.toString(),
                        catalogSeq.toBigInteger(),
                        getEpReview.apply {
                            productId = prodNo.toString()
                            images = listOf()
                            registeredTime = nowDate.minusDays(4).toDate().toString("yyyy-MM-dd").toDate()
                        }
        )

        var catalogSearchFilter = CatalogSearchFilter(
                limit = 20,
                sortType = ReviewSnsSortType.RECENTLY,
                photoReviewOnly = false,
                isIncludeEp = true)

        catalogV4Service.getCatalogReviews(mId, catalogSeq, catalogSearchFilter).also {
            assert(it.reviews.size == 20)
            assert(it.reviewCount == 34L)

            var wmpCount = 0
            var epCount = 0
            it.reviews.forEach { r ->
                if (r.mallId == EpReviewConst.WMP_REVIEW) {
                    wmpCount++
                } else {
                    epCount++
                }
            }
            assert(wmpCount == 16)
            assert(epCount == 4)

            assert(it.reviews[0].mallId == EpReviewConst.WMP_REVIEW)
            assert(it.reviews[1].mallId != EpReviewConst.WMP_REVIEW)
            assert(it.reviews[1].reviewImages!![0].uri == getImage.cdnImageLink)
            assert(it.reviews[2].mallId == EpReviewConst.WMP_REVIEW)
            assert(it.reviews[3].mallId != EpReviewConst.WMP_REVIEW)
            assert(it.reviews[3].reviewImages!!.isEmpty())
            assert(it.reviews[4].mallId == EpReviewConst.WMP_REVIEW)
            assert(it.reviews[5].mallId != EpReviewConst.WMP_REVIEW)
            assert(it.reviews[5].reviewImages!![0].uri == getImage.cdnImageLink)
            assert(it.reviews[6].mallId == EpReviewConst.WMP_REVIEW)
            assert(it.reviews[7].mallId != EpReviewConst.WMP_REVIEW)
            assert(it.reviews[7].reviewImages!!.isEmpty())
        }

        catalogSearchFilter = CatalogSearchFilter(
                limit = 20,
                sortType = ReviewSnsSortType.RECENTLY,
                photoReviewOnly = true,
                isIncludeEp = true)

        catalogV4Service.getCatalogReviews(mId, catalogSeq, catalogSearchFilter).also {
            assert(it.reviews.size == 17)
            assert(it.reviewCount == 17L)

            var wmpCount = 0
            var epCount = 0
            it.reviews.forEach { r ->
                if (r.mallId == EpReviewConst.WMP_REVIEW) {
                    wmpCount++
                } else {
                    epCount++
                }
            }
            assert(wmpCount == 15)
            assert(epCount == 2)

            assert(it.reviews[0].mallId == EpReviewConst.WMP_REVIEW)
            assert(it.reviews[1].mallId != EpReviewConst.WMP_REVIEW)
            assert(it.reviews[1].reviewImages!![0].uri == getImage.cdnImageLink)
            assert(it.reviews[2].mallId == EpReviewConst.WMP_REVIEW)
            assert(it.reviews[3].mallId != EpReviewConst.WMP_REVIEW)
            assert(it.reviews[3].reviewImages!![0].uri == getImage.cdnImageLink)
        }
    }

    @Test
    fun `wmp best 리뷰만 존재`() {
        val mId = 1111L
        val prodNo = 1234.toBigInteger()
        val catalogSeq = 11L

        givenMember(mId)
        givenProdAndCatalog(prodNo, catalogSeq)

        tbReviewRepository.save(getTbReview.apply {
            this.prodNo = prodNo
            this.reviewMId = mId
            this.orderSatisfaction = 5
            this.regDate = LocalDateTime.now().toDate()
            this.content = "best"
        })

        tbReviewProdInfoRepository.save(getTbReviewProdInfo.apply {
            this.prodNo = prodNo
            this.orderTotalPoint = 5
            this.totalReviewCount = 1
        })

        catalogV4Service.getAllReviewsCatalog(0, 11, 10, false)
    }

    @Test
    fun `getAllReviews - isIncludeEp == false 시 요약정보`() {
        val mId = 1111L
        val prodNo = 1234.toBigInteger()
        val catalogSeq = 11L

        givenMember(mId)
        givenProdAndCatalog(prodNo, catalogSeq)

        for (i in 1..30) {
            val regDate = LocalDateTime.now().minusDays(i.toLong()).toDate()
            createMongoData(mongoProdId1,
                            catalogSeq.toBigInteger(),
                            getEpReview.apply {
                                reviewId = mongoReviewId1.replace("7e", i.toString())
                                productId = mongoProdId1
                                content += i
                                registeredTime = regDate
                            })
        }

        tbReviewRepository.save(getTbReview.apply {
            this.prodNo = prodNo
            this.reviewMId = mId
            this.orderSatisfaction = 3
        })

        tbReviewProdInfoRepository.save(getTbReviewProdInfo.apply {
            this.prodNo = prodNo
            this.orderTotalPoint = 3
            this.totalReviewCount = 1
        })

        catalogV4Service.getAllReviewsCatalog(mId, catalogSeq, 20L, false).also {
            assert(it.satisfactionRate.satisfaction == 3F)
        }
    }

    @Test
    fun `getReviewBestReviewSeqList - 반환 데이터 확인`() {
        val mId = 1111L
        val bestReviewSeqs = listOf<BigInteger>(BigInteger.ONE, BigInteger.TEN)
        val reviewSns = listOf<ReviewSns>(
                ReviewSns().apply { reviewSeq = bestReviewSeqs.first() },
                ReviewSns().apply { reviewSeq = bestReviewSeqs.last() }
        )

        val catalogSearchFilter =
                CatalogSearchFilter(bestReviewSeqs = bestReviewSeqs,
                                    sortType = ReviewSnsSortType.BEST_PLUS_RECENTLY)
        val reviewBest = reviewDtoConverter.convertEntityToReviewDtoCatalog(
                mId,
                reviewSns)
        // 첫페이지 일시
        val returnData = catalogV4Service.getBestReviewSeqsForExclude(catalogSearchFilter, reviewBest)
        assert(returnData!!.size == 2)
        assertTrue { returnData.contains(reviewBest.get(0).reviewSeq) }
        assertTrue { returnData.contains(reviewBest.get(1).reviewSeq) }
        assert(reviewBest.get(0).isUserReported == false)
        assert(reviewBest.get(1).isUserReported == false)

        // 두번페 페이지 이상 & bestReviewSeqs가 존재할시
        val bestReviewSeqs2 = listOf<BigInteger>(BigInteger.valueOf(11))
        val catalogSearchFilter2 =
                CatalogSearchFilter(sortType = ReviewSnsSortType.BEST_PLUS_RECENTLY,
                                    bestReviewSeqs = bestReviewSeqs2,
                                    lastCommonInfo = 10L)
        val returnData2 = catalogV4Service.getBestReviewSeqsForExclude(catalogSearchFilter2, reviewBest)
        assert(returnData2!!.size == 1)
        assertTrue { returnData2.contains(bestReviewSeqs2.get(0)) }
    }

    @Test
    fun `getReviewEp - sortType=RECENTLY 일때 mongoDB 조회 데이터 확인`() {
        val mId = 1111L
        val prodNo = 1234.toBigInteger()
        val catalogSeq = 11L
        val epProductIdList = listOf(mongoProdId1, mongoProdId2, mongoProdId3, mongoProdId4)

        givenMember(mId)
        givenProdAndCatalog(prodNo, catalogSeq)

        val nowDate = LocalDateTime.now()
        createMongoData(mongoProdId1,
                        catalogSeq.toBigInteger(),
                        getEpReview.apply {
                            reviewId = mongoReviewId1
                            productId = mongoProdId1
                            registeredTime = nowDate.minusDays(1).toDate()
                        })

        createMongoData(mongoProdId2,
                        catalogSeq.toBigInteger(),
                        getEpReview.apply {
                            reviewId = mongoReviewId2
                            productId = mongoProdId2
                            registeredTime = nowDate.minusDays(2).toDate()
                        })

        createMongoData(mongoProdId3,
                        catalogSeq.toBigInteger(),
                        getEpReview.apply {
                            reviewId = mongoReviewId3
                            productId = mongoProdId3
                            registeredTime = nowDate.minusDays(3).toDate()
                        })

        createMongoData(mongoProdId3,
                        catalogSeq.toBigInteger(),
                        getEpReview.apply {
                            reviewId = mongoReviewId4
                            productId = mongoProdId4
                            registeredTime = nowDate.minusDays(4).toDate()
                        })
        val getReviewEpList = catalogV4Service.getReviewEp(epProductIdList,
                                                           ReviewSnsSortType.RECENTLY,
                                                           20,
                                                           lastReviewId = mongoReviewId2,
                                                           lastParameter = nowDate.toDate().time,
                                                           photoReviewOnly = false)!!.block()!!
        assert(getReviewEpList.size == 4)
        assert(getReviewEpList[0].reviewId == mongoReviewId1)
        assert(getReviewEpList[1].reviewId == mongoReviewId2)
        assert(getReviewEpList[2].reviewId == mongoReviewId3)
        assert(getReviewEpList[3].reviewId == mongoReviewId4)

        assert(getReviewEpList[0].productId == mongoProdId1)
        assert(getReviewEpList[1].productId == mongoProdId2)
        assert(getReviewEpList[2].productId == mongoProdId3)
        assert(getReviewEpList[3].productId == mongoProdId4)
    }

    @Test
    fun `getReviewEp - sortType=BEST_PLUS_RECENTLY 일때 mongoDB 조회 데이터 확인`() {
        val mId = 1111L
        val prodNo = 1234.toBigInteger()
        val catalogSeq = 11L
        val epProductIdList = listOf(mongoProdId1, mongoProdId2, mongoProdId3, mongoProdId4)

        givenMember(mId)
        givenProdAndCatalog(prodNo, catalogSeq)

        val nowDate = LocalDateTime.now()
        createMongoData(mongoProdId1,
                        catalogSeq.toBigInteger(),
                        getEpReview.apply {
                            reviewId = mongoReviewId1
                            productId = mongoProdId1
                            registeredTime = nowDate.minusDays(1).toDate()
                        })

        createMongoData(mongoProdId2,
                        catalogSeq.toBigInteger(),
                        getEpReview.apply {
                            reviewId = mongoReviewId2
                            productId = mongoProdId2
                            registeredTime = nowDate.minusDays(2).toDate()
                        })

        createMongoData(mongoProdId3,
                        catalogSeq.toBigInteger(),
                        getEpReview.apply {
                            reviewId = mongoReviewId3
                            productId = mongoProdId3
                            registeredTime = nowDate.minusDays(3).toDate()
                        })

        createMongoData(mongoProdId3,
                        catalogSeq.toBigInteger(),
                        getEpReview.apply {
                            reviewId = mongoReviewId4
                            productId = mongoProdId4
                            registeredTime = nowDate.minusDays(4).toDate()
                        })
        val getReviewEpList = catalogV4Service.getReviewEp(epProductIdList,
                                                           ReviewSnsSortType.BEST_PLUS_RECENTLY,
                                                           20,
                                                           lastReviewId = mongoReviewId2,
                                                           lastParameter = nowDate.toDate().time,
                                                           photoReviewOnly = false)!!.block()!!
        assert(getReviewEpList.size == 4)
        assert(getReviewEpList[0].reviewId == mongoReviewId1)
        assert(getReviewEpList[1].reviewId == mongoReviewId2)
        assert(getReviewEpList[2].reviewId == mongoReviewId3)
        assert(getReviewEpList[3].reviewId == mongoReviewId4)

        assert(getReviewEpList[0].productId == mongoProdId1)
        assert(getReviewEpList[1].productId == mongoProdId2)
        assert(getReviewEpList[2].productId == mongoProdId3)
        assert(getReviewEpList[3].productId == mongoProdId4)
    }

    @Test
    fun `getReviewEp - sortType=LOWER_SATISFACTION 일때 mongoDB 조회 데이터 확인`() {
        val mId = 1111L
        val prodNo = 1234.toBigInteger()
        val catalogSeq = 11L
        val epProductIdList = listOf(mongoProdId1, mongoProdId2, mongoProdId3, mongoProdId4)

        givenMember(mId)
        givenProdAndCatalog(prodNo, catalogSeq)

        val nowDate = LocalDateTime.now()
        createMongoData(mongoProdId1,
                        catalogSeq.toBigInteger(),
                        getEpReview.apply {
                            reviewId = mongoReviewId1
                            productId = mongoProdId1
                            productSatisfyLevel = 1
                            registeredTime = nowDate.minusDays(1).toDate()
                        })

        createMongoData(mongoProdId2,
                        catalogSeq.toBigInteger(),
                        getEpReview.apply {
                            reviewId = mongoReviewId2
                            productId = mongoProdId2
                            productSatisfyLevel = 2
                            registeredTime = nowDate.minusDays(2).toDate()
                        })

        createMongoData(mongoProdId3,
                        catalogSeq.toBigInteger(),
                        getEpReview.apply {
                            reviewId = mongoReviewId3
                            productId = mongoProdId3
                            productSatisfyLevel = 3
                            registeredTime = nowDate.minusDays(3).toDate()
                        })

        createMongoData(mongoProdId3,
                        catalogSeq.toBigInteger(),
                        getEpReview.apply {
                            reviewId = mongoReviewId4
                            productId = mongoProdId4
                            productSatisfyLevel = 4
                            registeredTime = nowDate.minusDays(4).toDate()
                        })
        val getReviewEpList = catalogV4Service.getReviewEp(epProductIdList,
                                                           ReviewSnsSortType.LOWER_SATISFACTION,
                                                           20,
                                                           lastReviewId = mongoReviewId1,
                                                           lastParameter = 1,
                                                           photoReviewOnly = false)!!.block()!!
        assert(getReviewEpList.size == 3)
        assert(getReviewEpList[0].reviewId == mongoReviewId2)
        assert(getReviewEpList[1].reviewId == mongoReviewId3)
        assert(getReviewEpList[2].reviewId == mongoReviewId4)

        assert(getReviewEpList[0].productId == mongoProdId2)
        assert(getReviewEpList[1].productId == mongoProdId3)
        assert(getReviewEpList[2].productId == mongoProdId4)

        assert(getReviewEpList[0].productSatisfyLevel == 2)
        assert(getReviewEpList[1].productSatisfyLevel == 3)
        assert(getReviewEpList[2].productSatisfyLevel == 4)
    }

    @Test
    fun `getReviewEp - sortType=HIGHER_SATISFACTION 일때 mongoDB 조회 데이터 확인`() {
        val mId = 1111L
        val prodNo = 1234.toBigInteger()
        val catalogSeq = 11L
        val epProductIdList = listOf(mongoProdId1, mongoProdId2, mongoProdId3, mongoProdId4)

        givenMember(mId)
        givenProdAndCatalog(prodNo, catalogSeq)

        val nowDate = LocalDateTime.now()
        createMongoData(mongoProdId1,
                        catalogSeq.toBigInteger(),
                        getEpReview.apply {
                            reviewId = mongoReviewId1
                            productId = mongoProdId1
                            productSatisfyLevel = 1
                            registeredTime = nowDate.minusDays(1).toDate()
                        })

        createMongoData(mongoProdId2,
                        catalogSeq.toBigInteger(),
                        getEpReview.apply {
                            reviewId = mongoReviewId2
                            productId = mongoProdId2
                            productSatisfyLevel = 2
                            registeredTime = nowDate.minusDays(2).toDate()
                        })

        createMongoData(mongoProdId3,
                        catalogSeq.toBigInteger(),
                        getEpReview.apply {
                            reviewId = mongoReviewId3
                            productId = mongoProdId3
                            productSatisfyLevel = 3
                            registeredTime = nowDate.minusDays(3).toDate()
                        })

        createMongoData(mongoProdId3,
                        catalogSeq.toBigInteger(),
                        getEpReview.apply {
                            reviewId = mongoReviewId4
                            productId = mongoProdId4
                            productSatisfyLevel = 4
                            registeredTime = nowDate.minusDays(4).toDate()
                        })
        val getReviewEpList = catalogV4Service.getReviewEp(epProductIdList,
                                                           ReviewSnsSortType.HIGHER_SATISFACTION,
                                                           20,
                                                           lastReviewId = mongoReviewId4,
                                                           lastParameter = 5,
                                                           photoReviewOnly = false)!!.block()!!
        assert(getReviewEpList.size == 4)
        assert(getReviewEpList[0].reviewId == mongoReviewId4)
        assert(getReviewEpList[1].reviewId == mongoReviewId3)
        assert(getReviewEpList[2].reviewId == mongoReviewId2)
        assert(getReviewEpList[3].reviewId == mongoReviewId1)

        assert(getReviewEpList[0].productId == mongoProdId4)
        assert(getReviewEpList[1].productId == mongoProdId3)
        assert(getReviewEpList[2].productId == mongoProdId2)
        assert(getReviewEpList[3].productId == mongoProdId1)

        assert(getReviewEpList[0].productSatisfyLevel == 4)
        assert(getReviewEpList[1].productSatisfyLevel == 3)
        assert(getReviewEpList[2].productSatisfyLevel == 2)
        assert(getReviewEpList[3].productSatisfyLevel == 1)
    }

    @Test
    fun `getCatalogReviews - empty list return - lastSeq value`() {
        val mId = 1111L
        val prodNo = 1234.toBigInteger()
        val catalogSeq = 11L

        givenMember(mId)
        givenProdAndCatalog(prodNo, catalogSeq)

        val regDate = LocalDateTime.now().toDate()
        createMongoData(mongoProdId1,
                        catalogSeq.toBigInteger(),
                        getEpReview.apply {
                            productId = mongoProdId1
                            registeredTime = regDate
                        })

        tbReviewRepository.save(getTbReview.apply {
            this.prodNo = prodNo
            this.reviewMId = mId
            this.orderSatisfaction = 3
        })

        tbReviewProdInfoRepository.save(getTbReviewProdInfo.apply {
            this.prodNo = prodNo
            this.orderTotalPoint = 3
            this.totalReviewCount = 1
        })

        catalogV4Service.getAllReviewsCatalog(mId, catalogSeq, 10L, true).also {
            catalogV4Service.getCatalogReviews(mId, catalogSeq,
                                               CatalogSearchFilter(10,
                                                                   ReviewSnsSortType.BEST_PLUS_RECENTLY,
                                                                   false,
                                                                   listOf(),
                                                                   it.reviewList.lastReviewSeqWMP,
                                                                   it.reviewList.lastReviewSeqEP,
                                                                   it.reviewList.lastCommonInfo,
                                                                   true
                                               )).also { result ->

                assertEquals(result.lastReviewSeqEP, "-1")
                assertEquals(result.lastReviewSeqWMP, BigInteger.valueOf(-1))
            }
        }
    }

    @Test
    fun `getCatalogReviews - 위메프리뷰가 아직 조회되지 않을때 Null로 내려준다(위메프 리뷰 존재 O)`() {
        val mId = 1111L
        val prodNo = 1234.toBigInteger()
        val catalogSeq = 11L
        val mongoReviewId = "7b642019e64309ac86c866061e7ede0"

        givenMember(mId)
        givenProdAndCatalog(prodNo, catalogSeq)

        val regDate = LocalDateTime.now().toDate()
        val epReviewList = mutableListOf<EpReview>()
        for (i in 0..9) {
            epReviewList.add(createMongoData(mongoProdId1,
                                             catalogSeq.toBigInteger(),
                                             getEpReview.apply {
                                                 productId = mongoProdId1
                                                 registeredTime = regDate.plusDays((-i).toLong())
                                                 reviewId = mongoReviewId + i
                                                 productSatisfyLevel = 5
                                             })!!)
        }

        tbReviewRepository.save(getTbReview.apply {
            this.prodNo = prodNo
            this.reviewMId = mId
            this.orderSatisfaction = 1
            this.regDate = regDate.plusDays(-1000L)
        })
        tbReviewProdInfoRepository.save(getTbReviewProdInfo.apply {
            this.prodNo = prodNo
            this.orderTotalPoint = 1
            this.totalReviewCount = 1
        })

        // 위메프리뷰 오름차순 테스트코드 X
        // -> 위메프 리뷰는 베스트리뷰가 존재
        //최신순
        catalogV4Service.getCatalogReviews(mId, catalogSeq,
                                           CatalogSearchFilter(5,
                                                               ReviewSnsSortType.RECENTLY,
                                                               false,
                                                               listOf(),
                                                               null,
                                                               null,
                                                               null,
                                                               true))
                .also {
                    catalogV4Service.getCatalogReviews(mId, catalogSeq,
                                                       CatalogSearchFilter(5,
                                                                           ReviewSnsSortType.RECENTLY,
                                                                           false,
                                                                           listOf(),
                                                                           it.lastReviewSeqWMP,
                                                                           it.lastReviewSeqEP,
                                                                           it.lastCommonInfo,
                                                                           true
                                                       )).also { result ->
                        assert(result.lastReviewSeqWMP == null)
                    }
                }


        //내림차순
        catalogV4Service.getCatalogReviews(mId, catalogSeq,
                                           CatalogSearchFilter(5,
                                                               ReviewSnsSortType.HIGHER_SATISFACTION,
                                                               false,
                                                               listOf(),
                                                               null,
                                                               null,
                                                               null,
                                                               true))
                .also {
                    catalogV4Service.getCatalogReviews(mId, catalogSeq,
                                                       CatalogSearchFilter(5,
                                                                           ReviewSnsSortType.HIGHER_SATISFACTION,
                                                                           false,
                                                                           listOf(),
                                                                           it.lastReviewSeqWMP,
                                                                           it.lastReviewSeqEP,
                                                                           it.lastCommonInfo,
                                                                           true
                                                       )).also { result ->
                        assert(result.lastReviewSeqWMP == null)
                    }
                }
    }

    @Test
    fun `getCatalogReviews - Ep리뷰가 아직 조회되지 않을때 Null로 내려준다(EP 리뷰 존재 O)`() {
        val mId = 1111L
        val prodNo = 1234.toBigInteger()
        val catalogSeq = 11L

        givenMember(mId)
        givenProdAndCatalog(prodNo, catalogSeq)

        val regDate = LocalDateTime.now().toDate()
        createMongoData(mongoProdId1,
                        catalogSeq.toBigInteger(),
                        getEpReview.apply {
                            productId = mongoProdId1
                            registeredTime = regDate.plusDays(-180)
                            reviewId = mongoReviewId1
                            productSatisfyLevel = 1
                        })

        for (i in 1..10) {
            tbReviewRepository.save(getTbReview.apply {
                this.prodNo = prodNo
                this.reviewMId = mId
                this.orderSatisfaction = 5
                this.regDate = regDate
            })
        }
        tbReviewProdInfoRepository.save(getTbReviewProdInfo.apply {
            this.prodNo = prodNo
            this.orderTotalPoint = 5
            this.totalReviewCount = 10
        })

        //최신순
        catalogV4Service.getCatalogReviews(mId, catalogSeq,
                                           CatalogSearchFilter(3,
                                                               ReviewSnsSortType.RECENTLY,
                                                               false,
                                                               listOf(),
                                                               null,
                                                               null,
                                                               null,
                                                               true))
                .also {
                    catalogV4Service.getCatalogReviews(mId, catalogSeq,
                                                       CatalogSearchFilter(3,
                                                                           ReviewSnsSortType.RECENTLY,
                                                                           false,
                                                                           listOf(),
                                                                           it.lastReviewSeqWMP,
                                                                           it.lastReviewSeqEP,
                                                                           it.lastCommonInfo,
                                                                           true
                                                       )).also { result ->
                        assert(result.lastReviewSeqEP == null)
                    }
                }

        //내림차순
        catalogV4Service.getCatalogReviews(mId, catalogSeq,
                                           CatalogSearchFilter(3,
                                                               ReviewSnsSortType.HIGHER_SATISFACTION,
                                                               false,
                                                               listOf(),
                                                               null,
                                                               null,
                                                               null,
                                                               true))
                .also {
                    catalogV4Service.getCatalogReviews(mId, catalogSeq,
                                                       CatalogSearchFilter(3,
                                                                           ReviewSnsSortType.HIGHER_SATISFACTION,
                                                                           false,
                                                                           listOf(),
                                                                           it.lastReviewSeqWMP,
                                                                           it.lastReviewSeqEP,
                                                                           it.lastCommonInfo,
                                                                           true
                                                       )).also { result ->
                        assert(result.lastReviewSeqEP == null)
                    }
                }


        clear()
        givenMember(mId)
        givenProdAndCatalog(prodNo, catalogSeq)
        createMongoData(mongoProdId1,
                        catalogSeq.toBigInteger(),
                        getEpReview.apply {
                            productId = mongoProdId1
                            registeredTime = regDate.plusDays(-20)
                            reviewId = mongoReviewId1
                            productSatisfyLevel = 5
                        })

        val reviewList = mutableListOf<TbReview>()
        for (i in 1..30) {
            reviewList.add(getTbReview.apply {
                this.prodNo = prodNo
                this.reviewMId = mId
                this.orderSatisfaction = 1
                this.regDate = regDate
            })
        }
        tbReviewRepository.saveAll(reviewList)
        tbReviewProdInfoRepository.save(getTbReviewProdInfo.apply {
            this.prodNo = prodNo
            this.orderTotalPoint = 100
            this.totalReviewCount = 30
        })

        //오름차순
        catalogV4Service.getCatalogReviews(mId, catalogSeq,
                                           CatalogSearchFilter(3,
                                                               ReviewSnsSortType.LOWER_SATISFACTION,
                                                               false,
                                                               listOf(),
                                                               null,
                                                               null,
                                                               null,
                                                               true)).also {
            catalogV4Service.getCatalogReviews(mId, catalogSeq,
                                               CatalogSearchFilter(2,
                                                                   ReviewSnsSortType.LOWER_SATISFACTION,
                                                                   false,
                                                                   listOf(),
                                                                   it.lastReviewSeqWMP,
                                                                   it.lastReviewSeqEP,
                                                                   it.lastCommonInfo,
                                                                   true
                                               )).also { result ->
                assert(result.lastReviewSeqEP == null)
            }
        }
    }

    @Test
    fun `getAllReviews - origin_review_count컬럼도 조회되어야 한다`() {
        val mId = 1111L
        val prodNo = 1234.toBigInteger()
        val catalogSeq = 11L

        givenMember(mId)
        givenProdAndCatalog(prodNo, catalogSeq)
        createMongoData(mongoProdId1, catalogSeq.toBigInteger(), getEpReview.apply {
            reviewId = mongoReviewId1
            productId = mongoProdId1
        })

        tbReviewRepository.save(getTbReview.apply {
            this.prodNo = prodNo
            this.reviewMId = mId
            this.orderSatisfaction = 3
        })

        tbReviewProdInfoRepository.save(getTbReviewProdInfo.apply {
            this.prodNo = prodNo
            this.orderTotalPoint = 3
            this.totalReviewCount = 1
            this.originTotalReviewCount = 1
        })

        catalogV4Service.getAllReviewsCatalog(mId, catalogSeq, 20L, true).also {
            assertEquals(it.reviewList.reviews.size, 2)
            assertEquals(it.reviewList.reviewCount, 2L)
            assertEquals(it.satisfactionRate.satisfaction, 4F)
            assertEquals(it.satisfactionRate.rateItems[2].percentage, 50)
            assertEquals(it.isExistBothWmpAndEp, true)
            assertEquals(it.reviewList.originReviewCount, 1)
        }
    }

    @Test
    fun `getReviewEp - isDeleted=true인 ep리뷰는 조회가 안되어야한다`() {
        val mId = 1111L
        val prodNo = 1234.toBigInteger()
        val catalogSeq = 11L
        val epProductIdList = listOf(mongoProdId1, mongoProdId2, mongoProdId3, mongoProdId4)

        givenMember(mId)
        givenProdAndCatalog(prodNo, catalogSeq)

        val nowDate = LocalDateTime.now()
        createMongoData(mongoProdId1,
                        catalogSeq.toBigInteger(),
                        getEpReview.apply {
                            reviewId = mongoReviewId1
                            productId = mongoProdId1
                            registeredTime = nowDate.minusDays(1).toDate()
                            isDeleted = true
                        })

        createMongoData(mongoProdId2,
                        catalogSeq.toBigInteger(),
                        getEpReview.apply {
                            reviewId = mongoReviewId2
                            productId = mongoProdId2
                            registeredTime = nowDate.minusDays(2).toDate()
                            isDeleted = true
                        })

        createMongoData(mongoProdId3,
                        catalogSeq.toBigInteger(),
                        getEpReview.apply {
                            reviewId = mongoReviewId3
                            productId = mongoProdId3
                            registeredTime = nowDate.minusDays(3).toDate()
                            isDeleted = true
                        })

        createMongoData(mongoProdId3,
                        catalogSeq.toBigInteger(),
                        getEpReview.apply {
                            reviewId = mongoReviewId4
                            productId = mongoProdId4
                            registeredTime = nowDate.minusDays(4).toDate()
                            isDeleted = true
                        })
        val getReviewEpList = catalogV4Service.getReviewEp(epProductIdList,
                                                           ReviewSnsSortType.BEST_PLUS_RECENTLY,
                                                           20,
                                                           lastReviewId = mongoReviewId2,
                                                           lastParameter = nowDate.toDate().time,
                                                           photoReviewOnly = false)!!.block()!!
        assertEquals(getReviewEpList.size, 0)
    }

    @Test
    fun `EP리뷰조회 -  sortType=RECENTLY 이면서 다음 page 조회시 조회가되어야 한다`() {
        val mId = 1111L
        val prodNo = 1234.toBigInteger()
        val catalogSeq = 11L
        val epProductIdList = listOf(mongoProdId1, mongoProdId2, mongoProdId3, mongoProdId4)

        givenMember(mId)
        givenProdAndCatalog(prodNo, catalogSeq)

        val nowDate = LocalDateTime.now()
        createMongoData(mongoProdId1,
                        catalogSeq.toBigInteger(),
                        getEpReview.apply {
                            reviewId = mongoReviewId1
                            productId = mongoProdId1
                            registeredTime = nowDate.minusDays(1).toDate()
                        })

        createMongoData(mongoProdId2,
                        catalogSeq.toBigInteger(),
                        getEpReview.apply {
                            reviewId = mongoReviewId2
                            productId = mongoProdId2
                            registeredTime = nowDate.minusDays(2).toDate()
                        })

        createMongoData(mongoProdId3,
                        catalogSeq.toBigInteger(),
                        getEpReview.apply {
                            reviewId = mongoReviewId3
                            productId = mongoProdId3
                            registeredTime = nowDate.minusDays(3).toDate()
                        })

        createMongoData(mongoProdId4,
                        catalogSeq.toBigInteger(),
                        getEpReview.apply {
                            reviewId = mongoReviewId4
                            productId = mongoProdId4
                            registeredTime = nowDate.minusDays(4).toDate()
                        })
        val getReviewEpList = catalogV4Service.getAllReviewsCatalog(mId = mId, catalogId = catalogSeq, limit = 1L, isIncludeEp = true).apply {
            assertEquals(this.reviewList.reviews.size, 1)
            assertEquals(this.reviewList.lastReviewSeqEP, mongoReviewId1)
        }
        catalogV4Service.getCatalogReviews(mId = mId, catalogId = catalogSeq, catalogSearchFilter = CatalogSearchFilter(10,
                                                                                                                        ReviewSnsSortType.RECENTLY,
                                                                                                                        false,
                                                                                                                        listOf(),
                                                                                                                        getReviewEpList.reviewList.lastReviewSeqWMP,
                                                                                                                        getReviewEpList.reviewList.lastReviewSeqEP,
                                                                                                                        getReviewEpList.reviewList.lastCommonInfo,
                                                                                                                        true
        )).apply {
            assertEquals(this.reviews.size, 3)
            assertEquals(this.reviews[0].reviewSeqEp, mongoReviewId2)
            assertEquals(this.reviews[1].reviewSeqEp, mongoReviewId3)
            assertEquals(this.reviews[2].reviewSeqEp, mongoReviewId4)
        }
    }

    @Test
    fun `getReviewEp - images=null이라도 정상 조회되어야 한다`() {
        val mId = 1111L
        val prodNo = 1234.toBigInteger()
        val catalogSeq = 11L
        val epProductIdList = listOf(mongoProdId1, mongoProdId2, mongoProdId3, mongoProdId4)

        givenMember(mId)
        givenProdAndCatalog(prodNo, catalogSeq)

        val nowDate = LocalDateTime.now()
        createMongoData(mongoProdId1,
                        catalogSeq.toBigInteger(),
                        getEpReview.apply {
                            reviewId = mongoReviewId1
                            productId = mongoProdId1
                            registeredTime = nowDate.minusDays(1).toDate()
                            isDeleted = false
                            images = null
                        })

        createMongoData(mongoProdId2,
                        catalogSeq.toBigInteger(),
                        getEpReview.apply {
                            reviewId = mongoReviewId2
                            productId = mongoProdId2
                            registeredTime = nowDate.minusDays(2).toDate()
                            isDeleted = false
                            images = null
                        })

        createMongoData(mongoProdId3,
                        catalogSeq.toBigInteger(),
                        getEpReview.apply {
                            reviewId = mongoReviewId3
                            productId = mongoProdId3
                            registeredTime = nowDate.minusDays(3).toDate()
                            isDeleted = false
                            images = null
                        })

        createMongoData(mongoProdId3,
                        catalogSeq.toBigInteger(),
                        getEpReview.apply {
                            reviewId = mongoReviewId4
                            productId = mongoProdId4
                            registeredTime = nowDate.minusDays(4).toDate()
                            isDeleted = false
                            images = null
                        })
        val getReviewEpList = catalogV4Service.getReviewEp(epProductIdList,
                                                           ReviewSnsSortType.BEST_PLUS_RECENTLY,
                                                           20,
                                                           lastReviewId = mongoReviewId2,
                                                           lastParameter = nowDate.toDate().time,
                                                           photoReviewOnly = false)!!.block()!!
        assertEquals(getReviewEpList.size, 4)
        assertEquals(getReviewEpList[0].reviewId, mongoReviewId1)
        assertEquals(getReviewEpList[1].reviewId, mongoReviewId2)
        assertEquals(getReviewEpList[2].reviewId, mongoReviewId3)
        assertEquals(getReviewEpList[3].reviewId, mongoReviewId4)
        assertEquals(getReviewEpList[0].productId, mongoProdId1)
        assertEquals(getReviewEpList[1].productId, mongoProdId2)
        assertEquals(getReviewEpList[2].productId, mongoProdId3)
        assertEquals(getReviewEpList[3].productId, mongoProdId4)
    }

    @Test
    fun `getReviewEp - EP리뷰 최신순 조회 정렬 확인(miliSeconds desc)`() {
        val mId = 1111L
        val prodNo = 1234.toBigInteger()
        val catalogSeq = 11L
        val epProductIdList = listOf(mongoProdId1, mongoProdId2, mongoProdId3, mongoProdId4)

        givenMember(mId)
        givenProdAndCatalog(prodNo, catalogSeq)

        val nowDateTime = Date().time
        createMongoData(mongoProdId1,
                        catalogSeq.toBigInteger(),
                        getEpReview.apply {
                            reviewId = mongoReviewId1
                            productId = mongoProdId1
                            registeredTime = Date(nowDateTime + 1)
                            isDeleted = false
                            images = null
                        })

        createMongoData(mongoProdId2,
                        catalogSeq.toBigInteger(),
                        getEpReview.apply {
                            reviewId = mongoReviewId2
                            productId = mongoProdId2
                            registeredTime = Date(nowDateTime + 2)
                            isDeleted = false
                            images = null
                        })

        createMongoData(mongoProdId3,
                        catalogSeq.toBigInteger(),
                        getEpReview.apply {
                            reviewId = mongoReviewId3
                            productId = mongoProdId3
                            registeredTime = Date(nowDateTime + 3)
                            isDeleted = false
                            images = null
                        })

        createMongoData(mongoProdId3,
                        catalogSeq.toBigInteger(),
                        getEpReview.apply {
                            reviewId = mongoReviewId4
                            productId = mongoProdId4
                            registeredTime = Date(nowDateTime + 4)
                            isDeleted = false
                            images = null
                        })
        val getReviewEpList = catalogV4Service.getReviewEp(epProductIdList,
                                                           ReviewSnsSortType.BEST_PLUS_RECENTLY,
                                                           20,
                                                           lastReviewId = mongoReviewId2,
                                                           lastParameter = Date(nowDateTime + 4).time,
                                                           photoReviewOnly = false)!!.block()!!
        assertEquals(getReviewEpList.size, 3)
        assertEquals(getReviewEpList[0].reviewId, mongoReviewId3)
        assertEquals(getReviewEpList[1].reviewId, mongoReviewId2)
        assertEquals(getReviewEpList[2].reviewId, mongoReviewId1)
        assertEquals(getReviewEpList[0].productId, mongoProdId3)
        assertEquals(getReviewEpList[1].productId, mongoProdId2)
        assertEquals(getReviewEpList[2].productId, mongoProdId1)
    }

    @Test
    fun `EP리뷰조회 - EP리뷰 최신순 조회 정렬 확인(miliSeconds desc)`() {
        val mId = 1111L
        val prodNo = 1234.toBigInteger()
        val catalogSeq = 11L

        givenMember(mId)
        givenProdAndCatalog(prodNo, catalogSeq)

        val nowDateTime = Date().time
        createMongoData(mongoProdId1,
                        catalogSeq.toBigInteger(),
                        getEpReview.apply {
                            reviewId = mongoReviewId1
                            productId = mongoProdId1
                            registeredTime = Date(nowDateTime + 1)
                        })

        createMongoData(mongoProdId2,
                        catalogSeq.toBigInteger(),
                        getEpReview.apply {
                            reviewId = mongoReviewId2
                            productId = mongoProdId2
                            registeredTime = Date(nowDateTime + 2)
                        })

        createMongoData(mongoProdId3,
                        catalogSeq.toBigInteger(),
                        getEpReview.apply {
                            reviewId = mongoReviewId3
                            productId = mongoProdId3
                            registeredTime = Date(nowDateTime + 3)
                        })

        createMongoData(mongoProdId4,
                        catalogSeq.toBigInteger(),
                        getEpReview.apply {
                            reviewId = mongoReviewId4
                            productId = mongoProdId4
                            registeredTime = Date(nowDateTime + 4)
                        })

        createMongoData(mongoProdId5,
                        catalogSeq.toBigInteger(),
                        getEpReview.apply {
                            reviewId = mongoReviewId5
                            productId = mongoProdId5
                            registeredTime = Date(nowDateTime + 5)
                        })

        createMongoData(mongoProdId6,
                        catalogSeq.toBigInteger(),
                        getEpReview.apply {
                            reviewId = mongoReviewId6
                            productId = mongoProdId6
                            registeredTime = Date(nowDateTime + 6)
                        })

        createMongoData(mongoProdId7,
                        catalogSeq.toBigInteger(),
                        getEpReview.apply {
                            reviewId = mongoReviewId7
                            productId = mongoProdId7
                            registeredTime = Date(nowDateTime + 7)
                        })

        createMongoData(mongoProdId8,
                        catalogSeq.toBigInteger(),
                        getEpReview.apply {
                            reviewId = mongoReviewId8
                            productId = mongoProdId8
                            registeredTime = Date(nowDateTime + 8)
                        })

        val getReviewEpList = catalogV4Service.getAllReviewsCatalog(mId = mId, catalogId = catalogSeq, limit = 1L, isIncludeEp = true).apply {
            assertEquals(this.reviewList.reviews.size, 1)
            assertEquals(this.reviewList.lastReviewSeqEP, mongoReviewId8)
        }

        // 두번재 페이지 조회
        val getCatalogReviews = catalogV4Service.getCatalogReviews(mId = mId, catalogId = catalogSeq, catalogSearchFilter = CatalogSearchFilter(3,
                                                                                                                                                ReviewSnsSortType.RECENTLY,
                                                                                                                                                false,
                                                                                                                                                listOf(),
                                                                                                                                                getReviewEpList.reviewList.lastReviewSeqWMP,
                                                                                                                                                getReviewEpList.reviewList.lastReviewSeqEP,
                                                                                                                                                getReviewEpList.reviewList.lastCommonInfo,
                                                                                                                                                true
        )).apply {
            assertEquals(this.reviews.size, 3)
            assertEquals(this.reviews[0].reviewSeqEp, mongoReviewId7)
            assertEquals(this.reviews[1].reviewSeqEp, mongoReviewId6)
            assertEquals(this.reviews[2].reviewSeqEp, mongoReviewId5)

        }

        //세번재 페이지 조회
        catalogV4Service.getCatalogReviews(mId = mId, catalogId = catalogSeq, catalogSearchFilter = CatalogSearchFilter(4,
                                                                                                                        ReviewSnsSortType.RECENTLY,
                                                                                                                        false,
                                                                                                                        listOf(),
                                                                                                                        getCatalogReviews.lastReviewSeqWMP,
                                                                                                                        getCatalogReviews.lastReviewSeqEP,
                                                                                                                        getCatalogReviews.lastCommonInfo,
                                                                                                                        true
        )).apply {
            assertEquals(this.reviews.size, 4)
            assertEquals(this.reviews[0].reviewSeqEp, mongoReviewId4)
            assertEquals(this.reviews[1].reviewSeqEp, mongoReviewId3)
            assertEquals(this.reviews[2].reviewSeqEp, mongoReviewId2)
            assertEquals(this.reviews[3].reviewSeqEp, mongoReviewId1)
        }
    }
}