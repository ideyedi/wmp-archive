package com.wemakeprice.escrow.api.config.mq;

import org.springframework.context.annotation.Condition;
import org.springframework.context.annotation.ConditionContext;
import org.springframework.core.type.AnnotatedTypeMetadata;

/**
 * MqCondition - RabbitMqConfig Bean생성 처리여부
 * - 로컬이나 특정서버에서 불필요한 Bean을 생성하지 않기위함
 */
public class MqCondition implements Condition {

    public static final String MQ_ENABLED = "mq.enabled";

    @Override
    public boolean matches(ConditionContext context, AnnotatedTypeMetadata metadata) {
        // ConditionContext에서 application.yml에 설정값을 가져와서 처리함
        return Boolean.parseBoolean(context.getEnvironment().getProperty(MQ_ENABLED, "false"));
    }
}