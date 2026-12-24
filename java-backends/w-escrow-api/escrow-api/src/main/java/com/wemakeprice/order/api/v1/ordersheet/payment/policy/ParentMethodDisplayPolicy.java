package com.wemakeprice.order.api.v1.ordersheet.payment.policy;

import com.wemakeprice.order.adaptor.v1.ordersheet.payment.method.PaymentParentMethod;
import java.util.Arrays;
import java.util.Collections;
import java.util.Map;
import java.util.stream.Collectors;
import lombok.Getter;

/**
 * 모바일주문서 pushOrderSheetPurchaseGtm 에서 전달할 payType 값
 * 카카오페이의 경우 AvailablePaymentMethodList.wpayEasyList 에 있는지로 체크
 */
public enum ParentMethodDisplayPolicy {

    CARD(PaymentParentMethod.of("CARD", "신용카드", 1)),
    KAKAO(PaymentParentMethod.of("KAKAO", "카카오페이", 2)),
    VBANK(PaymentParentMethod.of("VBANK", "무통장입금", 3)),
    RBANK(PaymentParentMethod.of("RBANK", "실시간계좌이체", 4)),
    PHONE(PaymentParentMethod.of("MOBILE", "휴대폰결제", 5)),
    EASY(PaymentParentMethod.of("EASY", "간편결제", 6));

    @Getter
    private final PaymentParentMethod method;

    ParentMethodDisplayPolicy(PaymentParentMethod method) {
        this.method = method;
    }

    private static final Map<String, PaymentParentMethod> POLICY_MAP = Collections.unmodifiableMap(Arrays.stream(values())
        .collect(Collectors.toMap(ParentMethodDisplayPolicy::name, ParentMethodDisplayPolicy::getMethod)));

    public static Map<String, PaymentParentMethod> getPolicyMap() {
        return POLICY_MAP;
    }
}