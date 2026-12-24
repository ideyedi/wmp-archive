package com.wemakeprice.order.api.v1.ordersheet.payment.method.card;

import com.wemakeprice.order.adaptor.v1.ordersheet.payment.method.card.AdditionalCardInstallmentMonth;
import java.util.Arrays;
import java.util.Collections;
import java.util.Map;
import java.util.stream.Collectors;
import lombok.Getter;

@Getter
public enum AdditionalCardInstallmentMonthPolicy {

    SAMSUNG("W160", AdditionalCardInstallmentMonth.of(0, new int[] { 24 })), // 삼성카드 : 24개월
    HYUNDAI("W170", AdditionalCardInstallmentMonth.of(0, new int[] { 18 })), // 현대카드 : 18개월
    BC("W040", AdditionalCardInstallmentMonth.of(300000, new int[] { 24 })), // BC카드 : 30만원 이상 24개월
    KB("W010", AdditionalCardInstallmentMonth.of(0, new int[] { 18 })), // 국민카드 : 18개월
    HANA("W050", AdditionalCardInstallmentMonth.of(0, new int[] { 22, 23, 24 })); // 하나카드 : 22,23,24개월

    private final String code;
    private final AdditionalCardInstallmentMonth additionalCardInstallmentMonth;

    AdditionalCardInstallmentMonthPolicy(String code, AdditionalCardInstallmentMonth additionalCardInstallmentMonth) {
        this.code = code;
        this.additionalCardInstallmentMonth = additionalCardInstallmentMonth;
    }

    private static final Map<String, AdditionalCardInstallmentMonth> POLICY_MAP = Collections.unmodifiableMap(Arrays.stream(values())
        .collect(Collectors.toMap(AdditionalCardInstallmentMonthPolicy::getCode, AdditionalCardInstallmentMonthPolicy::getAdditionalCardInstallmentMonth)));

    public static Map<String, AdditionalCardInstallmentMonth> getPolicyMap() {
        return POLICY_MAP;
    }
}