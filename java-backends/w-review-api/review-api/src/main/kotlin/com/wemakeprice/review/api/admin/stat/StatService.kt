package com.wemakeprice.review.api.admin.stat

import com.wemakeprice.review.api.admin.stat.dto.StatWeeklyResult
import com.wemakeprice.review.config.db.WmpReviewDbConfiguration
import com.wemakeprice.review.dao.wmp_review.repository.TbReviewStatWeeklyRepository
import com.wemakeprice.review.lib.toDate
import lombok.extern.slf4j.Slf4j
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Propagation
import org.springframework.transaction.annotation.Transactional
import java.time.DayOfWeek
import java.time.LocalDate
import java.util.*

@Transactional(transactionManager = WmpReviewDbConfiguration.TRANSACTION_MANAGER,
               propagation = Propagation.REQUIRES_NEW,
               readOnly = true)
@Slf4j
@Service
class StatService(
        private val tbReviewStatWeeklyRepository: TbReviewStatWeeklyRepository
) {
    fun getWeekly(startDate: LocalDate?, endDate: LocalDate?): List<StatWeeklyResult> {
        val mondayOfStartDate: Date = (startDate ?: LocalDate.now()).with(DayOfWeek.MONDAY).toDate()
        val mondayOfEndDate: Date = (endDate ?: LocalDate.now()).with(DayOfWeek.MONDAY).toDate()

        return tbReviewStatWeeklyRepository.findByAggStartDateOrAggEndDate(mondayOfStartDate, mondayOfEndDate).map {
            StatWeeklyResult(it)
        }
    }
}