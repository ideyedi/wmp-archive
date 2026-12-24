package com.wemakeprice.review.config

import com.fasterxml.jackson.core.JsonGenerator
import com.fasterxml.jackson.databind.JsonSerializer
import com.fasterxml.jackson.databind.Module
import com.fasterxml.jackson.databind.SerializerProvider
import com.fasterxml.jackson.databind.module.SimpleModule
import com.wemakeprice.review.core.DateTime
import org.springframework.beans.factory.annotation.Value
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import java.text.SimpleDateFormat
import java.util.*

@Configuration
class JsonConfiguration {
    @Value("\${json.dateFormat}")
    private lateinit var dateFormat: String
    @Value("\${json.timeFormat}")
    private lateinit var timeFormat: String

    @Bean
    fun dateTimeSerializer(): Module {
        return SimpleModule()
                .addSerializer(Date::class.java, object : JsonSerializer<Date>() {
                    override fun serialize(value: Date?, gen: JsonGenerator?, serializers: SerializerProvider?) {
                        gen!!.writeString(getDateFormatter(gen).format(value))
                    }
                })
    }

    private fun getDateFormatter(gen: JsonGenerator?): SimpleDateFormat {
        val simpleDateFormat = SimpleDateFormat(dateFormat)
        val simpleDateTimeFormat = SimpleDateFormat("$dateFormat $timeFormat")

        return gen?.let {
            if (it.currentValue.javaClass.getDeclaredField(it.outputContext.currentName)
                            .isAnnotationPresent(DateTime::class.java)) {
                return@let simpleDateTimeFormat
            }
            simpleDateFormat
        } ?: simpleDateTimeFormat
    }
}