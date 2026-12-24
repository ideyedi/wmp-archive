package com.wemakeprice.escrow.api.config.mq;

import lombok.Getter;
import lombok.Setter;
import org.hibernate.validator.constraints.NotBlank;

@Setter
@Getter
public abstract class RabbitMqProperties {

    @NotBlank
    private String queueName;

    @NotBlank
    private String exchangeName;

    public String getRoutingKey() {
        return queueName;
    }
}
