package com.wemakeprice.order;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class ActiveProfile {
    @Value("${spring.profiles.active}")
    private String activeProfile;

    public static final String PROD = "prod";

    public boolean isProduction() {
        return PROD.equals(activeProfile);
    }
}
