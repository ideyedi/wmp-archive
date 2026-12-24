package com.wemakeprice.review.api.brandStore

import com.wemakeprice.review.DefaultObjectCreator.getTbReview
import com.wemakeprice.review.DefaultObjectCreator.getTbUser
import com.wemakeprice.review.DefaultObjectCreator.getTbViewBasicMemberInfo
import com.wemakeprice.review.DefaultObjectCreator.getTbViewBasicProdInfo
import com.wemakeprice.review.abstracts.ReviewTestAbstract
import com.wemakeprice.review.api.brandStore.BrandStoreObjectCreator.getTbViewBasicBrandInfo
import com.wemakeprice.review.api.brandStore.BrandStoreObjectCreator.getTbViewBrandStoreBrandInfo
import com.wemakeprice.review.api.brandStore.BrandStoreObjectCreator.getTbViewBrandStorePartnerInfo
import com.wemakeprice.review.common.enums.WmpUserAgentType
import com.wemakeprice.review.common.enums.WmpUserAgentType.Const.PC
import com.wemakeprice.review.config.RedisCacheConfig
import com.wemakeprice.review.dao.wmp_review.entity.TbReview
import com.wemakeprice.review.dao.wmp_review.repository.*
import org.junit.Before
import org.junit.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.data.redis.cache.RedisCacheManager
import kotlin.test.assertEquals
import kotlin.test.assertNull

class BrandStoreServiceTest : ReviewTestAbstract() {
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
    private lateinit var brandStoreService: BrandStoreService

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

    private val userAgentType = WmpUserAgentType.MWEB.name
    private val mId = 1142397L

    @Test
    fun `단독 브랜드스토어 베스트 리뷰 리스트 - 브랜드스토어 없음, 빈 Array`() {
        brandStoreService.getBestReviews(mId, userAgentType, 11.toBigInteger()).also {
            assertEquals(0, it.reviews.size)
        }
    }

    @Test
    fun cacheTest() {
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
            add(getTbReview.also {
                it.prodNo = prodInfo[0].prodNo
                it.companyId = prodInfo[0].companyId
                it.orderSatisfaction = 4
                tbReviewRepository.save(it)
            })
            add(getTbReview.also {
                it.prodNo = prodInfo[0].prodNo
                it.companyId = prodInfo[0].companyId
                it.orderSatisfaction = 5
                tbReviewRepository.save(it)
            })
            add(getTbReview.also {
                it.prodNo = prodInfo[0].prodNo
                it.companyId = prodInfo[0].companyId
                it.orderSatisfaction = 5
                tbReviewRepository.save(it)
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

        brandStoreService.getBestReviews(mId, userAgentType, brandStoreSeq).also {
            assertEquals(4, it.reviews.size)
            assertEquals(tbReviews[4].prodNo, it.reviews[0].productNo)
            assertEquals(tbReviews[3].prodNo, it.reviews[1].productNo)
            assertEquals(tbReviews[2].prodNo, it.reviews[2].productNo)
            assertEquals(tbReviews[1].prodNo, it.reviews[3].productNo)
        }

        tbReviewRepository.deleteById(tbReviews[2].reviewSeq!!)

        brandStoreService.getBestReviews(mId, userAgentType, brandStoreSeq).also {
            assertEquals(4, it.reviews.size)
            assertEquals(tbReviews[4].prodNo, it.reviews[0].productNo)
            assertEquals(tbReviews[3].prodNo, it.reviews[1].productNo)
            assertEquals(tbReviews[2].prodNo, it.reviews[2].productNo)
            assertEquals(tbReviews[1].prodNo, it.reviews[3].productNo)
        }

        Thread.sleep(30000)

        brandStoreService.getBestReviews(mId, userAgentType, brandStoreSeq).also {
            assertEquals(3, it.reviews.size)
            assertEquals(tbReviews[3].prodNo, it.reviews[0].productNo)
            assertEquals(tbReviews[2].prodNo, it.reviews[1].productNo)
            assertEquals(tbReviews[1].prodNo, it.reviews[2].productNo)
        }
    }

    @Test
    fun `단독 브랜드스토어 베스트 리뷰 리스트 - 판매업체-브랜드 = 1-1`() {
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
            add(getTbReview.also {
                it.prodNo = prodInfo[0].prodNo
                it.companyId = prodInfo[0].companyId
                it.orderSatisfaction = 4
                tbReviewRepository.save(it)
            })
            add(getTbReview.also {
                it.prodNo = prodInfo[0].prodNo
                it.companyId = prodInfo[0].companyId
                it.orderSatisfaction = 5
                tbReviewRepository.save(it)
            })
            add(getTbReview.also {
                it.prodNo = prodInfo[1].prodNo
                it.companyId = prodInfo[1].companyId
                it.orderSatisfaction = 5
                tbReviewRepository.save(it)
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
        brandStoreService.getBestReviews(mId, userAgentType, brandStoreSeq).also {
            assertEquals(3, it.reviews.size)
            assertEquals(tbReviews[3].reviewSeq, it.reviews[0].reviewResponse.reviewSeq)
            assertEquals(tbReviews[3].prodNo, it.reviews[0].productNo)
            assertEquals(tbReviews[2].reviewSeq, it.reviews[1].reviewResponse.reviewSeq)
            assertEquals(tbReviews[2].prodNo, it.reviews[1].productNo)
            assertEquals(tbReviews[1].reviewSeq, it.reviews[2].reviewResponse.reviewSeq)
            assertEquals(tbReviews[1].prodNo, it.reviews[2].productNo)
            assertEquals(1, it.pagination.page)
            assertEquals(9, it.pagination.limit)
            assertEquals(3, it.pagination.totalCount)
            assertEquals(1, it.pagination.totalPage)
        }
    }

    @Test
    fun `멀티 브랜드스토어 베스트 리뷰 리스트 - 판매업체-브랜드 = 1-N`() {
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
            add(getTbReview.also {
                it.prodNo = prodInfo[0].prodNo
                it.companyId = prodInfo[0].companyId
                it.orderSatisfaction = 4
                tbReviewRepository.save(it)
            })
            add(getTbReview.also {
                it.prodNo = prodInfo[1].prodNo
                it.companyId = prodInfo[1].companyId
                it.orderSatisfaction = 5
                tbReviewRepository.save(it)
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
                },
                getTbViewBrandStoreBrandInfo.apply {
                    this.brandNo = brandInfo[1].brandNo
                    this.brandStoreSeq = brandStoreSeq
                }))

        // then
        brandStoreService.getBestReviews(mId, userAgentType, brandStoreSeq).also {
            assertEquals(3, it.reviews.size)
            assertEquals(tbReviews[3].reviewSeq, it.reviews[0].reviewResponse.reviewSeq)
            assertEquals(tbReviews[3].prodNo, it.reviews[0].productNo)
            assertEquals(tbReviews[2].reviewSeq, it.reviews[1].reviewResponse.reviewSeq)
            assertEquals(tbReviews[2].prodNo, it.reviews[1].productNo)
            assertEquals(tbReviews[1].reviewSeq, it.reviews[2].reviewResponse.reviewSeq)
            assertEquals(tbReviews[1].prodNo, it.reviews[2].productNo)
            assertEquals(1, it.pagination.page)
            assertEquals(9, it.pagination.limit)
            assertEquals(3, it.pagination.totalCount)
            assertEquals(1, it.pagination.totalPage)
        }
    }

    @Test
    fun `통합 브랜드스토어 베스트 리뷰 리스트 - 판매업체-브랜드 = N-1`() {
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
        val prodNo2 = 10001877.toBigInteger()

        val companyId1 = "wmp0001"
        val companyId2 = "wmp0002"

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
                },
                getTbViewBasicProdInfo.apply {
                    this.prodNo = prodNo2
                    this.companyId = companyId2
                    this.brandNo = brandInfo[0].brandNo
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
            add(getTbReview.also {
                it.prodNo = prodInfo[0].prodNo
                it.companyId = prodInfo[0].companyId
                it.orderSatisfaction = 4
                tbReviewRepository.save(it)
            })
            add(getTbReview.also {
                it.prodNo = prodInfo[1].prodNo
                it.companyId = prodInfo[1].companyId
                it.orderSatisfaction = 5
                tbReviewRepository.save(it)
            })
            add(getTbReview.also {
                it.prodNo = prodInfo[1].prodNo
                it.companyId = prodInfo[1].companyId
                it.orderSatisfaction = 4
                tbReviewRepository.save(it)
            })
            add(getTbReview.also {
                it.prodNo = prodInfo[2].prodNo
                it.companyId = prodInfo[2].companyId
                it.orderSatisfaction = 5
                tbReviewRepository.save(it)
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
                getTbViewBrandStorePartnerInfo.apply { partnerId = companyId1 },
                getTbViewBrandStorePartnerInfo.apply { partnerId = companyId2 }))
        tbViewBrandStoreBrandInfoRepository.saveAll(listOf(
                getTbViewBrandStoreBrandInfo.apply {
                    this.brandNo = brandInfo[0].brandNo
                    this.brandStoreSeq = brandStoreSeq
                }))

        // then
        brandStoreService.getBestReviews(mId, userAgentType, brandStoreSeq).also {
            assertEquals(3, it.reviews.size)
            assertEquals(tbReviews[5].reviewSeq, it.reviews[0].reviewResponse.reviewSeq)
            assertEquals(tbReviews[5].prodNo, it.reviews[0].productNo)
            assertEquals(tbReviews[2].reviewSeq, it.reviews[1].reviewResponse.reviewSeq)
            assertEquals(tbReviews[2].prodNo, it.reviews[1].productNo)
            assertEquals(tbReviews[1].reviewSeq, it.reviews[2].reviewResponse.reviewSeq)
            assertEquals(tbReviews[1].prodNo, it.reviews[2].productNo)
            assertEquals(1, it.pagination.page)
            assertEquals(9, it.pagination.limit)
            assertEquals(3, it.pagination.totalCount)
            assertEquals(1, it.pagination.totalPage)
        }
    }

    @Test
    fun `리뷰 리스트 노출 조건 - 만족도 3 이상, 최대 9개까지, score 순, 최신순 정렬`() {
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
            addAll(MutableList(8) {
                getTbReview.also {
                    it.prodNo = prodInfo[0].prodNo
                    it.companyId = prodInfo[0].companyId
                    it.orderSatisfaction = 3
                    tbReviewRepository.save(it)
                }
            })
            add(getTbReview.also {
                it.prodNo = prodInfo[0].prodNo
                it.companyId = prodInfo[0].companyId
                it.orderSatisfaction = 5
                it.score = 1F
                tbReviewRepository.save(it)
            })
            add(getTbReview.also {
                it.prodNo = prodInfo[0].prodNo
                it.companyId = prodInfo[0].companyId
                it.orderSatisfaction = 5
                it.score = 1F
                tbReviewRepository.save(it)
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
        brandStoreService.getBestReviews(mId, userAgentType, brandStoreSeq).also {
            assertEquals(9, it.reviews.size)
            assertEquals(tbReviews[8].reviewSeq, it.reviews[0].reviewResponse.reviewSeq)
            assertEquals(tbReviews[7].reviewSeq, it.reviews[1].reviewResponse.reviewSeq)
            assertEquals(tbReviews[6].reviewSeq, it.reviews[2].reviewResponse.reviewSeq)
            assertEquals(tbReviews[5].reviewSeq, it.reviews[3].reviewResponse.reviewSeq)
            assertEquals(tbReviews[4].reviewSeq, it.reviews[4].reviewResponse.reviewSeq)
            assertEquals(tbReviews[3].reviewSeq, it.reviews[5].reviewResponse.reviewSeq)
            assertEquals(tbReviews[2].reviewSeq, it.reviews[6].reviewResponse.reviewSeq)
            assertEquals(tbReviews[1].reviewSeq, it.reviews[7].reviewResponse.reviewSeq)
            assertEquals(tbReviews[10].reviewSeq, it.reviews[8].reviewResponse.reviewSeq)
            assertEquals(1, it.pagination.page)
            assertEquals(9, it.pagination.limit)
            assertEquals(9, it.pagination.totalCount)
            assertEquals(1, it.pagination.totalPage)
        }
    }

    @Test
    fun `리뷰 리스트 노출 조건 - 만족도 3 이상 개수가 3개 미만일때 미노출`() {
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
                it.orderSatisfaction = 5
                it.score = 1F
                tbReviewRepository.save(it)
            })
            add(getTbReview.also {
                it.prodNo = prodInfo[0].prodNo
                it.companyId = prodInfo[0].companyId
                it.orderSatisfaction = 5
                it.score = 1F
                tbReviewRepository.save(it)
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
        brandStoreService.getBestReviews(mId, userAgentType, brandStoreSeq, 1, 3).also {
            assertEquals(0, it.reviews.size)
            assertNull(it.pagination.page)
            assertNull(it.pagination.limit)
            assertNull(it.pagination.totalCount)
            assertNull(it.pagination.totalPage)
        }
    }

    @Test
    fun `리뷰 리스트 페이징 (브랜드스토어 메인)`() {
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
            addAll(MutableList(8) {
                getTbReview.also {
                    it.prodNo = prodInfo[0].prodNo
                    it.companyId = prodInfo[0].companyId
                    it.orderSatisfaction = 3
                    tbReviewRepository.save(it)
                }
            })
            add(getTbReview.also {
                it.prodNo = prodInfo[0].prodNo
                it.companyId = prodInfo[0].companyId
                it.orderSatisfaction = 5
                it.score = 1F
                tbReviewRepository.save(it)
            })
            add(getTbReview.also {
                it.prodNo = prodInfo[0].prodNo
                it.companyId = prodInfo[0].companyId
                it.orderSatisfaction = 5
                it.score = 1F
                tbReviewRepository.save(it)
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
        brandStoreService.getBestReviews(mId, userAgentType, brandStoreSeq, 1, 3).also {
            assertEquals(3, it.reviews.size)
            assertEquals(tbReviews[8].reviewSeq, it.reviews[0].reviewResponse.reviewSeq)
            assertEquals(tbReviews[7].reviewSeq, it.reviews[1].reviewResponse.reviewSeq)
            assertEquals(tbReviews[6].reviewSeq, it.reviews[2].reviewResponse.reviewSeq)
            assertEquals(1, it.pagination.page)
            assertEquals(3, it.pagination.limit)
            assertEquals(9, it.pagination.totalCount)
            assertEquals(3, it.pagination.totalPage)
        }
        brandStoreService.getBestReviews(mId, userAgentType, brandStoreSeq, 2, 3).also {
            assertEquals(3, it.reviews.size)
            assertEquals(tbReviews[5].reviewSeq, it.reviews[0].reviewResponse.reviewSeq)
            assertEquals(tbReviews[4].reviewSeq, it.reviews[1].reviewResponse.reviewSeq)
            assertEquals(tbReviews[3].reviewSeq, it.reviews[2].reviewResponse.reviewSeq)
            assertEquals(2, it.pagination.page)
            assertEquals(3, it.pagination.limit)
            assertEquals(9, it.pagination.totalCount)
            assertEquals(3, it.pagination.totalPage)
        }
        brandStoreService.getBestReviews(mId, userAgentType, brandStoreSeq, 3, 3).also {
            assertEquals(3, it.reviews.size)
            assertEquals(tbReviews[2].reviewSeq, it.reviews[0].reviewResponse.reviewSeq)
            assertEquals(tbReviews[1].reviewSeq, it.reviews[1].reviewResponse.reviewSeq)
            assertEquals(tbReviews[10].reviewSeq, it.reviews[2].reviewResponse.reviewSeq)
            assertEquals(3, it.pagination.page)
            assertEquals(3, it.pagination.limit)
            assertEquals(9, it.pagination.totalCount)
            assertEquals(3, it.pagination.totalPage)
        }
    }

    @Test
    fun `리뷰 리스트 노출 조건 (PC) - 1~2개는 미표시`() {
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
            addAll(MutableList(1) {
                getTbReview.also {
                    it.prodNo = prodInfo[0].prodNo
                    it.companyId = prodInfo[0].companyId
                    it.orderSatisfaction = 3
                    tbReviewRepository.save(it)
                }
            })
            add(getTbReview.also {
                it.prodNo = prodInfo[0].prodNo
                it.companyId = prodInfo[0].companyId
                it.orderSatisfaction = 5
                it.score = 1F
                tbReviewRepository.save(it)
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
        brandStoreService.getBestReviews(mId, PC, brandStoreSeq, 1, 3).also {
            assertEquals(0, it.reviews.size)
        }
    }

    @Test
    fun `리뷰 리스트 노출 조건 (PC) - 3~5개는 상위 3개`() {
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
            addAll(MutableList(3) {
                getTbReview.also {
                    it.prodNo = prodInfo[0].prodNo
                    it.companyId = prodInfo[0].companyId
                    it.orderSatisfaction = 3
                    it.score = 10F
                    tbReviewRepository.save(it)
                }
            })
            add(getTbReview.also {
                it.prodNo = prodInfo[0].prodNo
                it.companyId = prodInfo[0].companyId
                it.orderSatisfaction = 5
                it.score = 1F
                tbReviewRepository.save(it)
            })
            add(getTbReview.also {
                it.prodNo = prodInfo[0].prodNo
                it.companyId = prodInfo[0].companyId
                it.orderSatisfaction = 5
                it.score = 1F
                tbReviewRepository.save(it)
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
        // 1page
        brandStoreService.getBestReviews(mId, PC, brandStoreSeq, 1, 3).also {
            assertEquals(3, it.reviews.size)
            assertEquals(tbReviews[3].reviewSeq, it.reviews[0].reviewResponse.reviewSeq)
            assertEquals(tbReviews[2].reviewSeq, it.reviews[1].reviewResponse.reviewSeq)
            assertEquals(tbReviews[1].reviewSeq, it.reviews[2].reviewResponse.reviewSeq)
            assertEquals(1, it.pagination.page)
            assertEquals(3, it.pagination.limit)
            assertEquals(3, it.pagination.totalCount)
            assertEquals(1, it.pagination.totalPage)
        }
    }

    @Test
    fun `리뷰 리스트 노출 조건 (PC) - 6~8개는 상위 6개`() {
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
            addAll(MutableList(6) {
                getTbReview.also {
                    it.prodNo = prodInfo[0].prodNo
                    it.companyId = prodInfo[0].companyId
                    it.orderSatisfaction = 3
                    it.score = 10F
                    tbReviewRepository.save(it)
                }
            })
            add(getTbReview.also {
                it.prodNo = prodInfo[0].prodNo
                it.companyId = prodInfo[0].companyId
                it.orderSatisfaction = 5
                it.score = 1F
                tbReviewRepository.save(it)
            })
            add(getTbReview.also {
                it.prodNo = prodInfo[0].prodNo
                it.companyId = prodInfo[0].companyId
                it.orderSatisfaction = 5
                it.score = 1F
                tbReviewRepository.save(it)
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
        // 1page
        brandStoreService.getBestReviews(mId, PC, brandStoreSeq, 1, 3).also {
            assertEquals(3, it.reviews.size)
            assertEquals(tbReviews[6].reviewSeq, it.reviews[0].reviewResponse.reviewSeq)
            assertEquals(tbReviews[5].reviewSeq, it.reviews[1].reviewResponse.reviewSeq)
            assertEquals(tbReviews[4].reviewSeq, it.reviews[2].reviewResponse.reviewSeq)
            assertEquals(1, it.pagination.page)
            assertEquals(3, it.pagination.limit)
            assertEquals(6, it.pagination.totalCount)
            assertEquals(2, it.pagination.totalPage)
        }
        // 2page
        brandStoreService.getBestReviews(mId, PC, brandStoreSeq, 2, 3).also {
            assertEquals(3, it.reviews.size)
            assertEquals(tbReviews[3].reviewSeq, it.reviews[0].reviewResponse.reviewSeq)
            assertEquals(tbReviews[2].reviewSeq, it.reviews[1].reviewResponse.reviewSeq)
            assertEquals(tbReviews[1].reviewSeq, it.reviews[2].reviewResponse.reviewSeq)
            assertEquals(2, it.pagination.page)
            assertEquals(3, it.pagination.limit)
            assertEquals(6, it.pagination.totalCount)
            assertEquals(2, it.pagination.totalPage)
        }
    }

    @Test
    fun `리뷰 리스트 노출 조건 (PC) - 9개 이상은 상위 9개만 반환`() {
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
            addAll(MutableList(7) {
                getTbReview.also {
                    it.prodNo = prodInfo[0].prodNo
                    it.companyId = prodInfo[0].companyId
                    it.orderSatisfaction = 3
                    it.score = 10F
                    tbReviewRepository.save(it)
                }
            })
            add(getTbReview.also {
                it.prodNo = prodInfo[0].prodNo
                it.companyId = prodInfo[0].companyId
                it.orderSatisfaction = 5
                it.score = 1F
                tbReviewRepository.save(it)
            })
            add(getTbReview.also {
                it.prodNo = prodInfo[0].prodNo
                it.companyId = prodInfo[0].companyId
                it.orderSatisfaction = 5
                it.score = 1F
                tbReviewRepository.save(it)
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
        // 1page
        brandStoreService.getBestReviews(mId, PC, brandStoreSeq, 1, 3).also {
            assertEquals(3, it.reviews.size)
            assertEquals(tbReviews[7].reviewSeq, it.reviews[0].reviewResponse.reviewSeq)
            assertEquals(tbReviews[6].reviewSeq, it.reviews[1].reviewResponse.reviewSeq)
            assertEquals(tbReviews[5].reviewSeq, it.reviews[2].reviewResponse.reviewSeq)
            assertEquals(1, it.pagination.page)
            assertEquals(3, it.pagination.limit)
            assertEquals(9, it.pagination.totalCount)
            assertEquals(3, it.pagination.totalPage)
        }
        // 2page
        brandStoreService.getBestReviews(mId, PC, brandStoreSeq, 2, 3).also {
            assertEquals(3, it.reviews.size)
            assertEquals(tbReviews[4].reviewSeq, it.reviews[0].reviewResponse.reviewSeq)
            assertEquals(tbReviews[3].reviewSeq, it.reviews[1].reviewResponse.reviewSeq)
            assertEquals(tbReviews[2].reviewSeq, it.reviews[2].reviewResponse.reviewSeq)
            assertEquals(2, it.pagination.page)
            assertEquals(3, it.pagination.limit)
            assertEquals(9, it.pagination.totalCount)
            assertEquals(3, it.pagination.totalPage)
        }
        // 3page
        brandStoreService.getBestReviews(mId, PC, brandStoreSeq, 3, 3).also {
            assertEquals(3, it.reviews.size)
            assertEquals(tbReviews[1].reviewSeq, it.reviews[0].reviewResponse.reviewSeq)
            assertEquals(tbReviews[9].reviewSeq, it.reviews[1].reviewResponse.reviewSeq)
            assertEquals(tbReviews[8].reviewSeq, it.reviews[2].reviewResponse.reviewSeq)
            assertEquals(3, it.pagination.page)
            assertEquals(3, it.pagination.limit)
            assertEquals(9, it.pagination.totalCount)
            assertEquals(3, it.pagination.totalPage)
        }
    }
}