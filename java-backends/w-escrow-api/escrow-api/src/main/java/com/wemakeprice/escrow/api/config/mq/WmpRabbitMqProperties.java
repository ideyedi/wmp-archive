package com.wemakeprice.escrow.api.config.mq;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;
import org.springframework.validation.annotation.Validated;

@Validated
@ConfigurationProperties(prefix = "mq.wmp")
@Configuration
public class WmpRabbitMqProperties extends RabbitMqProperties {
}
