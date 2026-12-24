package com.wemakeprice.order.adaptor.v1.ordersheet.payment.method;

import lombok.Getter;

@Getter
public class AvailablePaymentMethod {

    private final String parentMethodCd;
    private final String methodCd;
    private final String methodNm;

    protected AvailablePaymentMethod(String parentMethodCd, String methodCd, String methodNm) {
        this.parentMethodCd = parentMethodCd;
        this.methodCd = methodCd;
        this.methodNm = methodNm;
    }

    public static AvailablePaymentMethod of(String parentMethodCd, String methodCd, String methodNm) {
        return new AvailablePaymentMethod(parentMethodCd, methodCd, methodNm);
    }
}
