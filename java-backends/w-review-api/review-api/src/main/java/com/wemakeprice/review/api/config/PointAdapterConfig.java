package com.wemakeprice.review.api.config;

import com.wmp.point.adapter.PointAdapterException;
import com.wmp.point.adapter.support.WdsPointAdapter;
import com.wmp.point.adapter.support.WdsPointAdapterImpl;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class PointAdapterConfig {

    @Bean
    public WdsPointAdapter getWdsPointAdapter() throws PointAdapterException {
        return new WdsPointAdapterImpl("WMP");
    }
}
