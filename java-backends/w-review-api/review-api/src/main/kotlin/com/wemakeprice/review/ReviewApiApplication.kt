package com.wemakeprice.review

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.builder.SpringApplicationBuilder
import org.springframework.boot.runApplication
import org.springframework.boot.web.servlet.support.SpringBootServletInitializer
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.ComponentScan
import java.time.Clock

@ComponentScan("com.wemakeprice.review.*")
@SpringBootApplication
class ReviewApiApplication : SpringBootServletInitializer() {

    @Bean
    fun appClock(): Clock {
        return Clock.systemDefaultZone()
    }

    override fun configure(builder: SpringApplicationBuilder?): SpringApplicationBuilder {
        return builder!!.sources(ReviewApiApplication::class.java)
    }

}

fun main(args: Array<String>) {
    runApplication<ReviewApiApplication>(*args)
}