package com.wemakeprice.review.config

import org.springframework.beans.factory.annotation.Value
import org.springframework.context.annotation.Configuration

@Configuration
class SurveyConfig {
    @Value("\${survey.summary.impression.minimum.answer:10}")
    private lateinit var _summaryImpressionMinimumAnswer: String
    val summaryImpressionMinimumAnswer: Long
        get() {
            return _summaryImpressionMinimumAnswer.toLong()
        }
}