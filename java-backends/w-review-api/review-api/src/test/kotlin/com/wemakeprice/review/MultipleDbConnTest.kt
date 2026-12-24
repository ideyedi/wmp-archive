package com.wemakeprice.review

import com.wemakeprice.review.abstracts.ReviewTestAbstract
import com.wemakeprice.review.dao.wmp_public.repository.DealProdRepository
import com.wemakeprice.review.dao.wmp_review.repository.TbReviewRepository
import com.wemakeprice.review.enums.YnFlag
import com.wemakeprice.review.lib.toDate
import org.junit.Before
import org.junit.Test
import org.springframework.beans.factory.annotation.Autowired
import kotlin.test.assertEquals

class MultipleDbConnTest : ReviewTestAbstract() {
    // wmp_review
    @Autowired
    lateinit var tbReviewRepository: TbReviewRepository

    // wmp_public
    @Autowired
    lateinit var dealProdRepository: DealProdRepository

    val tbReview = DefaultObjectCreator.getTbReview.apply {
        reviewSeq = 2722791.toBigInteger()
        blindYn = YnFlag.Const.Y
        exposureYn = YnFlag.Const.Y
        delYn = YnFlag.Const.Y
        regDate = "2019-11-25 10:19:52".toDate()
        modifyDate = "2019-11-25 10:19:53".toDate()
    }

    val dealProd = DefaultObjectCreator.getDealProd

    @Before
    fun `각 레파지토리를 사용하는 save가 성공해야 한다`() {
        tbReviewRepository.deleteAll()
        dealProdRepository.deleteAll()

        tbReviewRepository.save(tbReview)
        dealProdRepository.save(dealProd)
    }

    @Test
    fun `여러 커넥션을 사용하는 레파지토리의 호출도 성공해야 한다`() {
        tbReviewRepository.findAll().also {
            assertEquals(1, it.size)
        }.forEach {
            assertEquals(tbReview.orderNo, it.orderNo)
            assertEquals(tbReview.prodNo, it.prodNo)
            assertEquals(tbReview.prodNm, it.prodNm)
            assertEquals(tbReview.optNo, it.optNo)
            assertEquals(tbReview.orderOptNo, it.orderOptNo)
            assertEquals(tbReview.optTitle, it.optTitle)
            assertEquals(tbReview.reviewContent, it.reviewContent)
            assertEquals(tbReview.reviewMId, it.reviewMId)
            assertEquals(tbReview.reviewUserId, it.reviewUserId)
            assertEquals(tbReview.reviewUserName, it.reviewUserName)
            assertEquals(tbReview.companyId, it.companyId)
            assertEquals(tbReview.companyName, it.companyName)
            assertEquals(tbReview.blindYn, it.blindYn)
            assertEquals(tbReview.exposureYn, it.exposureYn)
            assertEquals(tbReview.reportCount, it.reportCount)
            assertEquals(tbReview.likeCount, it.likeCount)
            assertEquals(tbReview.totalSatisfaction, it.totalSatisfaction)
            assertEquals(tbReview.orderSatisfaction, it.orderSatisfaction)
            assertEquals(tbReview.shipSatisfaction, it.shipSatisfaction)
            assertEquals(tbReview.userAgentCd, it.userAgentCd)
            assertEquals(tbReview.attachCount, it.attachCount)
            assertEquals(tbReview.delYn, it.delYn)
            assertEquals(tbReview.serviceCd, it.serviceCd)
        }

        dealProdRepository.findAll().also {
            assertEquals(1, it.size)
        }.forEach {
            assertEquals(dealProd.dealNo, it.dealNo)
            assertEquals(dealProd.mainYn, it.mainYn)
            assertEquals(dealProd.prodNo, it.prodNo)
            assertEquals(dealProd.priority, it.priority)
        }
    }
}