package com.wemakeprice.review.api.admin.stat

import com.wemakeprice.review.abstracts.ReviewControllerTestAbstract
import com.wemakeprice.review.api.admin.stat.StatWeeklyObjectCreator.getTbReviewStatWeekly
import com.wemakeprice.review.dao.wmp_review.repository.TbReviewStatWeeklyRepository
import com.wemakeprice.review.lib.toDate
import org.junit.Before
import org.junit.Test
import org.springframework.beans.factory.annotation.Autowired
import java.time.DayOfWeek
import java.time.LocalDate
import kotlin.test.assertEquals

class StatServiceTest : ReviewControllerTestAbstract() {
    @Autowired
    lateinit var tbReviewStatWeeklyRepository: TbReviewStatWeeklyRepository

    @Autowired
    lateinit var statService: StatService

    @Before
    override fun setUp() {
        cleanUp()
        super.setUp()
    }

    fun cleanUp() {
        tbReviewStatWeeklyRepository.deleteAllInBatch()
    }

    @Test
    fun `getWeekly - 지정한 시작날짜, 종료날짜 사이 기간의 주간지표를 조회한다`() {
        // given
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

        // then
        statService.getWeekly(startDate = LocalDate.parse("2020-09-10"),
                              endDate = LocalDate.parse("2020-09-25")
        ).also {
            assertEquals(it.size, 3)
            assertEquals(it[0].aggStartDate, aggStartDate)
            assertEquals(it[0].aggEndDate, aggEndDate)
            assertEquals(it[1].aggStartDate, aggStartDate1.toString())
            assertEquals(it[1].aggEndDate, aggEndDate1.toString())
            assertEquals(it[2].aggStartDate, aggStartDate2.toString())
            assertEquals(it[2].aggEndDate, aggEndDate2.toString())
        }
    }

    @Test
    fun `getWeekly - 날짜 인자값 null 이면 현재 날짜로 초기화 한다`() {
        // given
        val aggStartDate = LocalDate.now().with(DayOfWeek.MONDAY)
        val aggEndDate = LocalDate.now().with(DayOfWeek.SUNDAY)

        val aggStartDate1 = aggStartDate.minusWeeks(1)
        val aggEndDate1 = aggEndDate.minusWeeks(1)

        val aggStartDate2 = aggStartDate.minusWeeks(2)
        val aggEndDate2 = aggEndDate.minusWeeks(2)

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

        // then
        statService.getWeekly(startDate = null,
                              endDate = LocalDate.now()
        ).also {
            assertEquals(it.size, 1)
            assertEquals(it[0].aggStartDate, aggStartDate.toString())
            assertEquals(it[0].aggEndDate, aggEndDate.toString())
        }

        statService.getWeekly(startDate = LocalDate.now(),
                              endDate = null
        ).also {
            assertEquals(it.size, 1)
            assertEquals(it[0].aggStartDate, aggStartDate.toString())
            assertEquals(it[0].aggEndDate, aggEndDate.toString())
        }

        statService.getWeekly(startDate = null,
                              endDate = null
        ).also {
            assertEquals(it.size, 1)
            assertEquals(it[0].aggStartDate, aggStartDate.toString())
            assertEquals(it[0].aggEndDate, aggEndDate.toString())
        }
    }
}