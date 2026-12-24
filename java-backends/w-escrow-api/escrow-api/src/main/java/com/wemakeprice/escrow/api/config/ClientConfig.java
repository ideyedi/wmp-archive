package com.wemakeprice.escrow.api.config;

import com.wemakeprice.green.web.client.ResourceClient;
import com.wemakeprice.green.web.client.ResourceRouteConfigure;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestTemplate;

/**
 * green-web ResourceClient 를 사용하기 위한 설정.
 *
 * application.yml 에 아래와 같이 추가 필요.
 *
 * green.resource-routes:
 * deal:
 * url: http://10.0.0.114:8080
 *
 * deal 이 ID가 되어서 호출 시 apiId 가 되며,
 * url 은 ResourceRoute 의 인자로 mapping 되어 사용한다.
 */
@Configuration
public class ClientConfig {

    /**
     * 기본 ResourceClient 설정.
     */
    @Bean
    public RestTemplate getRestTemplate() {
        return new RestTemplate();
    }

    @Bean
    public ResourceRouteConfigure getResourceRouteConfigure() {
        return new ResourceRouteConfigure();
    }

    @Bean
    public ResourceClient getResourceClient() {
        return new ResourceClient(this.getRestTemplate(), this.getResourceRouteConfigure());
    }
}
