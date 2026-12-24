package com.wemakeprice.escrow.api.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Contact;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.info.License;
import org.springdoc.core.GroupedOpenApi;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@OpenAPIDefinition(
    info = @Info(
        title = "주문개발팀 API 명세서"
        , description = "주문개발팀 API 명세서"
        , version = "v1"
        , contact = @Contact(name = "주문개발팀", email = "user@example.com")
        , license = @License(name = "Apache 2.0", url = "http://www.apache.org/licenses/LICENSE-2.0.html")
    )
)
@Configuration
public class OpenApiConfig {

    @Bean
    public GroupedOpenApi openApiV1() {
        String[] paths = { "com.wemakeprice.escrow.api" };
        return GroupedOpenApi.builder()
            .group("V1-API")
            .packagesToScan(paths)
            .build();
    }

    @Bean
    public GroupedOpenApi openApiV2() {
        String[] paths = { "com.wemakeprice.order" };
        return GroupedOpenApi.builder()
            .group("V2-API")
            .packagesToScan(paths)
            .build();
    }
}
