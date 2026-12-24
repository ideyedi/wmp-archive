package com.wemakeprice.order.adaptor.v1.ordersheet.payment.method;

import lombok.Getter;

@Getter
public class PaymentParentMethod {

    private final String parentMethodCd;
    private final String displayText; // 프론트에 노출할 문자
    private final int displayOrder; // 노출 순서

    private PaymentParentMethod(String parentMethodCd, String displayText, int displayOrder) {
        this.parentMethodCd = parentMethodCd;
        this.displayText = displayText;
        this.displayOrder = displayOrder;
    }

    public static PaymentParentMethod of(String parentMethodCd, String displayText, int displayOrder) {
        return new PaymentParentMethod(parentMethodCd, displayText, displayOrder);
    }
}
