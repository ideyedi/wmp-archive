package com.wemakeprice.escrow.api.config.properties;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Data
@Component
@ConfigurationProperties(prefix = "accessAllowIp")
public class AccessAllowIpProperties {

    private List<String> payment = new ArrayList<>();
}
