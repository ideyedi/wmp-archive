package com.wemakeprice.escrow.api.config;

import com.wemakeprice.escrow.api.config.logging.MdcInterceptor;
import com.wemakeprice.escrow.support.configuration.MembershipHeaderInterceptor;
import com.wemakeprice.escrow.api.core.interceptor.SleuthInterceptor;
import lombok.RequiredArgsConstructor;
import org.springframework.cloud.sleuth.Tracer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurerAdapter;

/**
 * jennifer GUID 적용을 위한 Interceptor 추가
 */
@RequiredArgsConstructor
@Configuration
public class InterceptorConfig extends WebMvcConfigurerAdapter {

    private final Tracer tracer;

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(this.sleuthInterceptor())
            .addPathPatterns("/**/*");
        registry.addInterceptor(this.mdcInterceptor())
            .addPathPatterns("/**/*");
        registry.addInterceptor(this.membershipInterceptor())
            .addPathPatterns("/**/*");
    }

    public SleuthInterceptor sleuthInterceptor() {
        return new SleuthInterceptor(tracer);
    }

    public MdcInterceptor mdcInterceptor() {
        return new MdcInterceptor();
    }

    @Bean
    public MembershipHeaderInterceptor membershipInterceptor() {
        return new MembershipHeaderInterceptor();
    }
}
