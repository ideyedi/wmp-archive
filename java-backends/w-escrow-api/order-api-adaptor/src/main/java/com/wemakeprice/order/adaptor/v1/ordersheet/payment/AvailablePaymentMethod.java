package com.wemakeprice.order.adaptor.v1.ordersheet.payment;

import lombok.Getter;

@Deprecated // TODO: 결제수단 노출방식 개선 후 삭제 예정
@Getter
public class AvailablePaymentMethod {
    private String methodNm;
    private String methodCd;

    public AvailablePaymentMethod(String methodNm, String methodCd){
        this.methodNm = methodNm;
        this.methodCd = methodCd;
    }
}
