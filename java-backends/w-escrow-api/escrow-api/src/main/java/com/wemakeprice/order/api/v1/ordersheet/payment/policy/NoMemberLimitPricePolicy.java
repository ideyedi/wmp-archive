package com.wemakeprice.order.api.v1.ordersheet.payment.policy;

import java.util.Arrays;
import java.util.Collections;
import java.util.Map;
import java.util.stream.Collectors;
import lombok.Getter;

public enum NoMemberLimitPricePolicy {

    CARD(500000),
    VBANK(500000),
    RBANK(1000000),
    PHONE(300000),
    EASY(500000),
    KAKAO(500000);

    @Getter
    private final Integer limitPrice;

    NoMemberLimitPricePolicy(Integer limitPrice) {
        this.limitPrice = limitPrice;
    }

    private static final Map<String, Integer> POLICY_MAP = Collections.unmodifiableMap(Arrays.stream(values())
        .collect(Collectors.toMap(NoMemberLimitPricePolicy::name, NoMemberLimitPricePolicy::getLimitPrice)));

    public static Map<String, Integer> getPolicyMap() {
        return POLICY_MAP;
    }
}