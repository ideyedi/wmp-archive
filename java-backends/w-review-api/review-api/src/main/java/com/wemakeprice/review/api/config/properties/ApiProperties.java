package com.wemakeprice.review.api.config.properties;

import com.fasterxml.jackson.annotation.JsonInclude;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import lombok.Data;

@Data
@Component
@ConfigurationProperties(prefix = "review.api")
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ApiProperties {

    /**
     * Mobile APP route domain
     */
    private String appUrl;

    /**
     * PC front route domain
     */
    private String mwebUrl;

    /**
     * SNS 공유 기능 활성화 여부 설정.
     * TODO 관련 코드 제거후 삭제할 것
     */
    private boolean useSnsShare;
}
