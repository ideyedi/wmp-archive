package com.wemakeprice.order.product;

import java.util.Arrays;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum DesiredDelivery {

    N(""), // 사용안함
    LG("L"), // 엘지물류
    SAMSUNG("S"); // 삼성물류

    private final String hopeDeliveryType;

    public static DesiredDelivery from(String desiredDelivery) {
        return Arrays.stream(DesiredDelivery.values())
            .filter(value -> value.name().equals(desiredDelivery))
            .findFirst()
            .orElse(DesiredDelivery.N);
    }
}
