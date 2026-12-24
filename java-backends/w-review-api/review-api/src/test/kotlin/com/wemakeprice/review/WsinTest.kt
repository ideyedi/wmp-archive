package com.wemakeprice.review

import com.wemakeprice.review.DefaultWsinCreator.getBuycdtSet
import com.wemakeprice.review.DefaultWsinCreator.getCtlgWsProdMap
import com.wemakeprice.review.abstracts.ReviewControllerTestAbstract
import com.wemakeprice.review.dao.wsin.repository.BuycdtSetRepository
import com.wemakeprice.review.dao.wsin.repository.CtlgWsProdMapRepository
import org.junit.Before
import org.junit.Test
import org.springframework.beans.factory.annotation.Autowired
import kotlin.test.assertEquals

class WsinTest : ReviewControllerTestAbstract() {
    @Autowired
    private lateinit var buycdtSetRepository: BuycdtSetRepository

    @Autowired
    private lateinit var ctlgWsProdMapRepository: CtlgWsProdMapRepository

    @Before
    fun before() {
        buycdtSetRepository.deleteAllInBatch()
        ctlgWsProdMapRepository.deleteAllInBatch()
    }

    @Test
    fun `카탈로그ID로 EP 상품 조회`() {
        val buycdtSet = buycdtSetRepository.save(getBuycdtSet)
        ctlgWsProdMapRepository.save(getCtlgWsProdMap.apply {
            buycdtSetSeq = buycdtSet.buycdtSetSeq!!
        })

        ctlgWsProdMapRepository.findByCtlgSeq(buycdtSet.ctlgSeq).also {
            assertEquals(buycdtSet.buycdtSetSeq!!, it[0].buycdtSetSeq)
        }
    }
}