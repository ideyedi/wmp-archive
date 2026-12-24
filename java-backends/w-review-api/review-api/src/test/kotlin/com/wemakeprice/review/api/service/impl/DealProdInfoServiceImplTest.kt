package com.wemakeprice.review.api.service.impl

import com.wemakeprice.review.DefaultObjectCreator
import com.wemakeprice.review.DefaultObjectCreator.getTbViewBasicProdInfo
import com.wemakeprice.review.abstracts.ReviewTestAbstract
import com.wemakeprice.review.api.mobile.controller.MyPageReviewData
import com.wemakeprice.review.dao.wmp_public.repository.DealProdRepository
import com.wemakeprice.review.dao.wmp_public.repository.ProdRepository
import com.wemakeprice.review.dao.wmp_review.entity.TbUserRankingDaily
import com.wemakeprice.review.dao.wmp_review.repository.*
import com.wemakeprice.review.dto.model.ProdInfoParam
import com.wemakeprice.review.enums.YnFlag
import com.wemakeprice.review.lib.toDate
import org.junit.Before
import org.junit.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders
import javax.servlet.ServletContext
import kotlin.test.assertEquals
import kotlin.test.assertNotNull

class DealProdInfoServiceImplTest : ReviewTestAbstract() {
    @Autowired
    lateinit var dealProdInfoServiceImpl: DealProdInfoServiceImpl

    @Autowired
    private lateinit var tbReviewRepository: TbReviewRepository

    @Autowired
    private lateinit var tbReviewHelpfulRepository: TbReviewHelpfulRepository

    @Autowired
    private lateinit var tbUserRankingDailyRepository: TbUserRankingDailyRepository

    @Autowired
    private lateinit var prodRepository: ProdRepository

    @Autowired
    private lateinit var dealProdRepository: DealProdRepository

    @Autowired
    private lateinit var tbReviewProdInfoRepository: TbReviewProdInfoRepository

    @Autowired
    lateinit var tbViewBasicProdInfoRepository: TbViewBasicProdInfoRepository

    @Autowired
    var context: ServletContext? = null

    private val getProdInfoParam
        get() = ProdInfoParam.builder()
                .prodNo(MyPageReviewData.prodNo.toLong())
                .mId(MyPageReviewData.wmpMId)
                .sortCd("1")
                .page(1)
                .offset(0)
                .limit(10)
                .clientType("1")
                .outputType(1)
                .build()

    @Before
    fun cleanUp() {
        tbReviewRepository.deleteAllInBatch()
        tbReviewHelpfulRepository.deleteAllInBatch()
        tbUserRankingDailyRepository.deleteAllInBatch()
        tbReviewProdInfoRepository.deleteAllInBatch()
        dealProdRepository.deleteAllInBatch()
        prodRepository.deleteAllInBatch()
        tbViewBasicProdInfoRepository.deleteAllInBatch()
    }

    @Test
    fun `getProdReviewList`() {
        tbViewBasicProdInfoRepository.save(getTbViewBasicProdInfo.also { it.prodNo = MyPageReviewData.prodNo })

        tbReviewRepository.save(MyPageReviewData.getTbReview)
        tbUserRankingDailyRepository.save(TbUserRankingDaily(
                rankingDate = "2020-02-19".toDate(),
                mId = MyPageReviewData.wmpMId,
                ranking = 1,
                regDt = "2020-02-19 01:10:00".toDate(),
                chgDt = "2020-02-19 01:10:00".toDate()
        ))

        dealProdInfoServiceImpl.getProdReviewList(MockMvcRequestBuilders.get("/").buildRequest(context!!),
                                                  getProdInfoParam)!!
                .run {
                    assertEquals(1, data.reviewList.list.count(), "")

                    data.reviewList.list.forEach {
                        assertNotNull(it.reviewSeq, "reviewSeq")
                        assertEquals(MyPageReviewData.getTbReview.reviewContent, it.content, "content")
                        assertEquals(MyPageReviewData.getTbReview.totalSatisfaction,
                                     it.totalSatisfaction,
                                     "totalSatisfaction")
                        assertEquals(5.0F, it.totalSatisfactionPoint, "totalSatisfactionPoint")
                        assertEquals(false, it.isAdult, "isAdult")
                        assertEquals("yol****", it.userId, "userId")
                        assertEquals(false, it.isExperienceGroup, "isExperienceGroup")
                        assertEquals("top1", it.rankingBadge, "rankingBadge")
                    }
                }
    }

    @Test
    fun `getReviewDealInfo - 딜에 해당하는 상품들의 구매후기 카운트 정보를 조회`() {
        val prodNo = 10000.toBigInteger()
        val dealNo = 20000.toBigInteger()
        val totalPoint = 30
        val totalReviewCount = 10
        val photoCount = 3

        tbReviewProdInfoRepository.save(DefaultObjectCreator.getTbReviewProdInfo.apply {
            this.prodNo = prodNo
            this.totalPoint = totalPoint
            this.totalReviewCount = totalReviewCount
            this.photoCount = photoCount
        })

        dealProdRepository.save(DefaultObjectCreator.getDealProd.apply {
            this.prodNo = prodNo
            this.dealNo = dealNo
        })

        prodRepository.save(DefaultObjectCreator.getProd.apply {
            this.prodNo = prodNo
        })

        dealProdInfoServiceImpl.getReviewDealInfo(dealNo.toLong()).also {
            assertEquals(dealNo.toLong(), it.dealNo)
            assertEquals(totalReviewCount, it.totalReviewCount)
            assertEquals(photoCount, it.photoCount)
            assertEquals(totalPoint.toLong(), it.totalPoint)
        }
    }

    @Test
    fun `getReviewDealInfo - 딜에 해당하는 정보가 없을 경우`() {
        val prodNo = 10000.toBigInteger()
        val dealNo = 20000.toBigInteger()
        val differentDealNo = 20001.toBigInteger()

        tbReviewProdInfoRepository.save(DefaultObjectCreator.getTbReviewProdInfo.apply {
            this.prodNo = prodNo
            this.totalPoint = 30
            this.totalReviewCount = 10
            this.photoCount = 3
        })

        dealProdRepository.save(DefaultObjectCreator.getDealProd.apply {
            this.prodNo = prodNo
            this.dealNo = dealNo
        })

        prodRepository.save(DefaultObjectCreator.getProd.apply {
            this.prodNo = prodNo
        })

        dealProdInfoServiceImpl.getReviewDealInfo(differentDealNo.toLong()).also {
            assertEquals(differentDealNo.toLong(), it.dealNo)
            assertEquals(0, it.totalReviewCount)
            assertEquals(0.0f, it.avgTotalPoint)
            assertEquals(0, it.photoCount)
            assertEquals(YnFlag.Const.N, it.delYn)
        }
    }

    @Test
    fun `상품 상세에 출력할 구매후기 정보(총 개수, 상품 평점) - 실사용 평점 계산, totalReviewCount(분모)가 0일때 0이 반환되어야한다`() {
        val prodNo = 10001875.toBigInteger()
        tbReviewProdInfoRepository.save(DefaultObjectCreator.getTbReviewProdInfo.apply {
            this.prodNo = prodNo
            this.totalReviewCount = 0
        })

        dealProdInfoServiceImpl.getReviewProdInfo(prodNo.toLong()).also {
            assertEquals(0.0f, it.avgTotalPoint, "avgTotalPoint")
        }
    }

    @Test
    fun `상품 상세에 출력할 구매후기 정보(총 개수, 상품 평점) - 실사용 평점 계산`() {
        tbReviewProdInfoRepository.save(DefaultObjectCreator.getTbReviewProdInfo.apply {
            this.prodNo = 10001875.toBigInteger()
            this.totalReviewCount = 2
            this.totalPoint = 0
        })

        dealProdInfoServiceImpl.getReviewProdInfo(10001875.toLong()).also {
            assertEquals(0.0f, it.avgTotalPoint, "avgTotalPoint")
        }

        tbReviewProdInfoRepository.save(DefaultObjectCreator.getTbReviewProdInfo.apply {
            this.prodNo = 10001876.toBigInteger()
            this.totalReviewCount = 4
            this.totalPoint = 6
        })

        dealProdInfoServiceImpl.getReviewProdInfo(10001876.toLong()).also {
            assertEquals(0.8f, it.avgTotalPoint, "avgTotalPoint")
        }

        tbReviewProdInfoRepository.save(DefaultObjectCreator.getTbReviewProdInfo.apply {
            this.prodNo = 10001877.toBigInteger()
            this.totalReviewCount = 2
            this.totalPoint = 9
        })

        dealProdInfoServiceImpl.getReviewProdInfo(10001877.toLong()).also {
            assertEquals(2.3f, it.avgTotalPoint, "avgTotalPoint")
        }
    }

}
