package com.wemakeprice.review.api.config.properties;

/**
 * 포인트 관련 프로퍼티 클래스.
 */

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Data
@Component
@ConfigurationProperties(prefix = "resource.api.point" )
public class PointProperties {

    // TODO 사용하는 곳의 소스 정리할 것
    private int reviewRegistPoint;

}
