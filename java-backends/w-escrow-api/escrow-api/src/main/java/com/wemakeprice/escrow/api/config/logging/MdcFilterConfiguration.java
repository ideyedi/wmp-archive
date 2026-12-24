package com.wemakeprice.escrow.api.config.logging;

import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.Ordered;

@Configuration
public class MdcFilterConfiguration {

    @Bean
    public FilterRegistrationBean mdcClearFilterRegistrationBean() {
        MdcClearFilter mdcClearFilter = new MdcClearFilter();
        FilterRegistrationBean registrationBean = new FilterRegistrationBean(mdcClearFilter);
        registrationBean.setOrder(Ordered.HIGHEST_PRECEDENCE);
        return registrationBean;
    }
}
