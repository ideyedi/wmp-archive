package com.wemakeprice.order.adaptor.v1.ordersheet.payment;

import java.util.Arrays;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Deprecated // TODO: 결제수단 노출방식 개선 후 삭제 예정
public enum PaymentPolicyType {
    NORMAL("0", "일반"),
    GIFT_CARD("1", "상품권"),
    GOLD("2", "순금"),
    CULTURE("3", "문화비소득공제"),
    PROMOTION("4", "프로모션");

    String code;
    String description;

    PaymentPolicyType(String code, String description) {
        this.code = code;
        this.description = description;
    }

    public String getCode() {
        return code;
    }

    private static final Map<String, PaymentPolicyType> POLICY_TYPE_MAP = Arrays.stream(PaymentPolicyType.values()).collect(
        Collectors.toMap(PaymentPolicyType::getCode, Function.identity()));

    public static PaymentPolicyType findByCode(String code) {
        return POLICY_TYPE_MAP.get(code);
    }
}