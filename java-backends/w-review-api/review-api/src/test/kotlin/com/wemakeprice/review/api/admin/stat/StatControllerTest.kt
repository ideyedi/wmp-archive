package com.wemakeprice.review.api.admin.stat

import com.wemakeprice.review.abstracts.ReviewControllerTestAbstract
import com.wemakeprice.review.abstracts.checkData
import com.wemakeprice.review.abstracts.checkSize
import com.wemakeprice.review.api.admin.stat.StatWeeklyObjectCreator.getTbReviewStatWeekly
import com.wemakeprice.review.dao.wmp_review.repository.TbReviewStatWeeklyRepository
import com.wemakeprice.review.lib.toDate
import org.junit.Before
import org.junit.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders
import org.springframework.test.web.servlet.result.MockMvcResultHandlers
import org.springframework.test.web.servlet.result.MockMvcResultMatchers
import java.time.DayOfWeek
import java.time.LocalDate

class StatControllerTest : ReviewControllerTestAbstract() {
    @Autowired
    lateinit var tbReviewStatWeeklyRepository: TbReviewStatWeeklyRepository

    @Before
    override fun setUp() {
        cleanUp()
        super.setUp()
    }

    fun cleanUp() {
        tbReviewStatWeeklyRepository.deleteAllInBatch()
    }

    @Test
    fun `getWeekly - 이번주 주간 지표를 조회 한다 (파라미터 없음)`() {
        val aggStartDate = LocalDate.now().with(DayOfWeek.MONDAY)
        val aggEndDate = LocalDate.now().with(DayOfWeek.SUNDAY)

        tbReviewStatWeeklyRepository.saveAll(
                listOf(
                        getTbReviewStatWeekly.apply {
                            this.aggStartDate = aggStartDate.minusWeeks(2).toDate()
                            this.aggEndDate = aggEndDate.minusWeeks(2).toDate()
                        },
                        getTbReviewStatWeekly.apply {
                            this.aggStartDate = aggStartDate.minusWeeks(1).toDate()
                            this.aggEndDate = aggEndDate.minusWeeks(1).toDate()
                        },
                        getTbReviewStatWeekly.apply {
                            this.aggStartDate = aggStartDate.toDate()
                            this.aggEndDate = aggEndDate.toDate()
                        }
                ))

        mvc.perform(MockMvcRequestBuilders.get("/admin/stat/weekly"))
                .andDo(MockMvcResultHandlers.print())
                .andExpect(MockMvcResultMatchers.status().isOk)
                .checkSize("", 1)
                .checkData("[0].aggStartDate", aggStartDate.toString())
                .checkData("[0].aggEndDate", aggEndDate.toString())
    }

    @Test
    fun `getWeekly - 지정한 시작날짜, 종료날짜 사이 기간의 주간지표를 조회한다`() {
        val aggStartDate = "2020-09-07"
        val aggEndDate = "2020-09-13"

        val aggStartDate1 = LocalDate.parse(aggStartDate).plusWeeks(1)
        val aggEndDate1 = LocalDate.parse(aggEndDate).plusWeeks(1)

        val aggStartDate2 = LocalDate.parse(aggStartDate).plusWeeks(2)
        val aggEndDate2 = LocalDate.parse(aggEndDate).plusWeeks(2)

        tbReviewStatWeeklyRepository.saveAll(
                listOf(
                        getTbReviewStatWeekly.apply {
                            this.aggStartDate = aggStartDate.toDate()
                            this.aggEndDate = aggEndDate.toDate()
                        },
                        getTbReviewStatWeekly.apply {
                            this.aggStartDate = aggStartDate1.toDate()
                            this.aggEndDate = aggEndDate1.toDate()
                        },
                        getTbReviewStatWeekly.apply {
                            this.aggStartDate = aggStartDate2.toDate()
                            this.aggEndDate = aggEndDate2.toDate()
                        }
                ))

        mvc.perform(MockMvcRequestBuilders.get("/admin/stat/weekly")
                            .param("startDate", "2020-09-10")
                            .param("endDate", "2020-09-25"))
                .andDo(MockMvcResultHandlers.print())
                .andExpect(MockMvcResultMatchers.status().isOk)
                .checkSize("", 3)
                .checkData("[0].aggStartDate", aggStartDate)
                .checkData("[0].aggEndDate", aggEndDate)
                .checkData("[1].aggStartDate", aggStartDate1.toString())
                .checkData("[1].aggEndDate", aggEndDate1.toString())
                .checkData("[2].aggStartDate", aggStartDate2.toString())
                .checkData("[2].aggEndDate", aggEndDate2.toString())
    }
}