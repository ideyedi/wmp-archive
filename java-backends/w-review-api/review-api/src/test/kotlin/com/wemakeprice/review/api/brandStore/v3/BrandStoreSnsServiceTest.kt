package com.wemakeprice.review.api.brandStore.v3

import com.wemakeprice.review.DefaultObjectCreator
import com.wemakeprice.review.DefaultObjectCreator.getTbReview
import com.wemakeprice.review.DefaultObjectCreator.getTbViewBasicProdInfo
import com.wemakeprice.review.abstracts.ReviewTestAbstract
import com.wemakeprice.review.api.brandStore.BrandStoreObjectCreator.getTbViewBasicBrandInfo
import com.wemakeprice.review.api.brandStore.BrandStoreObjectCreator.getTbViewBrandStoreBrandInfo
import com.wemakeprice.review.api.brandStore.BrandStoreObjectCreator.getTbViewBrandStorePartnerInfo
import com.wemakeprice.review.common.enums.WmpUserAgentType
import com.wemakeprice.review.config.RedisCacheConfig
import com.wemakeprice.review.dao.wmp_review.entity.TbReview
import com.wemakeprice.review.dao.wmp_review.entity.TbViewBasicMemberInfo
import com.wemakeprice.review.dao.wmp_review.repository.*
import com.wemakeprice.review.enums.AttachType
import org.junit.Before
import org.junit.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.data.redis.cache.RedisCacheManager
import kotlin.test.assertEquals

class BrandStoreSnsServiceTest : ReviewTestAbstract() {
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
    private lateinit var tbReviewAttachFileRepository: TbReviewAttachFileRepository

    @Autowired
    private lateinit var brandStoreService: BrandStoreSnsService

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
        tbReviewAttachFileRepository.deleteAllInBatch()

        clearAllCache()
    }

    fun clearAllCache() {
        redisCacheManager.getCache(RedisCacheConfig.BRANDSTORE_BEST_REVIEWS_CACHE_KEY)?.clear()
    }

    private val userAgentType = WmpUserAgentType.APP.name
    private val mId = 1142397L

    fun givenMemberData(): TbViewBasicMemberInfo {
        // member and user info
        val tbViewBasicMemberInfo = tbViewBasicMemberInfoRepository.save(DefaultObjectCreator.getTbViewBasicMemberInfo)

        tbUserRepository.save(DefaultObjectCreator.getTbUser.apply {
            this.mId = tbViewBasicMemberInfo.mId
        })

        return tbViewBasicMemberInfo
    }

    @Test
    fun `브랜드스토어 베스트 리뷰 리스트 - 동영상 노출`() {
        val memberInfo = givenMemberData()

        val prodNo0 = 10001875.toBigInteger()
        val prodNo1 = 10001876.toBigInteger()
        val companyId1 = "wmp0001"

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

        // 판매업체 wmp0001의 판매상품 2개 각각 다른 브랜드
        val products = tbViewBasicProdInfoRepository.saveAll(listOf(
                getTbViewBasicProdInfo.apply {
                    this.prodNo = prodNo0
                    this.companyId = companyId1
                    this.brandNo = brandInfo[0].brandNo
                    this.saleEndDt
                },
                getTbViewBasicProdInfo.apply {
                    this.prodNo = prodNo1
                    this.companyId = companyId1
                    this.brandNo = brandInfo[1].brandNo
                }
        ))

        val mockAttachUrl = "https://internal.example.com/00/aos_sample.mp4"
        val tbReviews = mutableListOf<TbReview>().apply {
            add(getTbReview.also {
                it.reviewMId = memberInfo.mId
                it.prodNo = products[0].prodNo
                it.companyId = products[0].companyId
                it.orderSatisfaction = 2
                tbReviewRepository.save(it)
            })
            addAll(MutableList(8) {
                getTbReview.also {
                    it.reviewMId = memberInfo.mId
                    it.prodNo = products[0].prodNo
                    it.companyId = products[0].companyId
                    it.orderSatisfaction = 3
                    tbReviewRepository.save(it)
                }
            })
            add(getTbReview.also {
                it.reviewMId = memberInfo.mId
                it.prodNo = products[0].prodNo
                it.companyId = products[0].companyId
                it.orderSatisfaction = 5
                it.score = 1F
                tbReviewRepository.save(it)
            })
            add(getTbReview.also {
                it.reviewMId = memberInfo.mId
                it.prodNo = products[0].prodNo
                it.companyId = products[0].companyId
                it.orderSatisfaction = 5
                it.score = 1F
                tbReviewRepository.save(it)
            })
        }

        tbReviews.forEach {
            tbReviewAttachFileRepository.save(DefaultObjectCreator.getTbReviewAttachFile.apply {
                reviewSeq = it.reviewSeq!!
                attachUrl = mockAttachUrl
                attachType = AttachType.VOD.name
                vodDuration = 30
            })
        }

        val brandStoreSeq = 1.toBigInteger()

        tbViewBrandStorePartnerInfoRepository.saveAll(listOf(
                getTbViewBrandStorePartnerInfo.apply { partnerId = products[0].companyId }
        ))
        tbViewBrandStoreBrandInfoRepository.saveAll(listOf(
                getTbViewBrandStoreBrandInfo.apply {
                    this.brandNo = brandInfo[0].brandNo
                    this.brandStoreSeq = brandStoreSeq
                }))

        // then
        brandStoreService.getBestReviews(mId, userAgentType, brandStoreSeq).also {
            assertEquals(AttachType.VOD.name, it.reviews[0].reviewResponse.reviewImages[0].attachType)
            assertEquals(mockAttachUrl, it.reviews[0].reviewResponse.reviewImages[0].vod!!.uri)
            assertEquals("00:30", it.reviews[0].reviewResponse.reviewImages[0].vod!!.duration)
        }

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
}