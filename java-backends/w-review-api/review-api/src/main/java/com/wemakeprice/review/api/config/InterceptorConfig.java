package com.wemakeprice.review.api.config;

import brave.Tracer;
import com.wemakeprice.review.api.config.interceptor.SleuthInterceptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurerAdapter;

@Configuration
public class InterceptorConfig extends WebMvcConfigurerAdapter {

    @Autowired
    private Tracer tracer;

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(sleuthIntercepter()).addPathPatterns("/**/*");
    }

    public SleuthInterceptor sleuthIntercepter() {
        return new SleuthInterceptor(tracer);
    }
}
