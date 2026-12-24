package com.wemakeprice.escrow.support.client.config;

import org.springframework.cloud.netflix.feign.EnableFeignClients;
import org.springframework.context.annotation.Configuration;

@EnableFeignClients(basePackages = "com.wemakeprice.escrow.support.client.api")
@Configuration
public class FeignApiClientConfiguration {

}
