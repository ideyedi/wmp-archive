package com.wemakeprice.review.config

import org.springframework.beans.factory.annotation.Value
import org.springframework.context.annotation.Configuration

@Configuration
class ExperienceGroupConfig {
    @Value("\${experience-group.prod.dcate-code}")
    private lateinit var _prodDcateCode: String
    val prodDcateCode: Long
        get() {
            return _prodDcateCode.toLong()
        }
}