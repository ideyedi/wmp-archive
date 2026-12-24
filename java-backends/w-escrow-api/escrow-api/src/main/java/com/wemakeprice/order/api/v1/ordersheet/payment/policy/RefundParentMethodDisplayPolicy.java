package com.wemakeprice.order.api.v1.ordersheet.payment.policy;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 환불이 가능한 결제수단
 */
public enum RefundParentMethodDisplayPolicy {

    VBANK,
    PHONE;

    private static final List<String> POLICY_LIST = Arrays.stream(values())
        .map(RefundParentMethodDisplayPolicy::name)
        .collect(Collectors.toList());

    public static List<String> getPolicyList() {
        return POLICY_LIST;
    }
}