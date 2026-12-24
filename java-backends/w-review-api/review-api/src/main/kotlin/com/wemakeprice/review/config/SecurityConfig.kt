package com.wemakeprice.review.config

import org.springframework.beans.factory.annotation.Value
import org.springframework.context.annotation.Configuration
import org.springframework.core.env.Environment
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder
import org.springframework.security.config.annotation.web.builders.HttpSecurity
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity
import org.springframework.security.config.annotation.web.configuration.WebSecurityConfigurerAdapter

@Configuration
@EnableWebSecurity
class SecurityConfig(
        private val env: Environment,
        @Value("\${spring.security.user.name}") private val username: String,
        @Value("\${spring.security.user.password}") private val password: String
) : WebSecurityConfigurerAdapter() {
    private val roleWmp = "WMP"

    override fun configure(auth: AuthenticationManagerBuilder) {
        auth.inMemoryAuthentication().withUser(username).password("{noop}${password}").roles(roleWmp)
    }

    override fun configure(http: HttpSecurity) {
        http.csrf().disable()
                .authorizeRequests()
                .also {
                    if (env.activeProfiles.contains("qa")
                        || env.activeProfiles.contains("stg")
                        || env.activeProfiles.contains("perf")
                        || env.activeProfiles.contains("prod")) {
                        it.antMatchers("/",
                                       "/common/dto",
                                       "/swagger-ui.html",
                                       "/v2/api-docs",
                                       "/configuration/ui",
                                       "/swagger-resources",
                                       "/configuration/security",
                                       "/servicemanager",
                                       "/webjars/**").hasRole(roleWmp).and().formLogin()
                    }
                }
                .anyRequest().permitAll()
    }
}