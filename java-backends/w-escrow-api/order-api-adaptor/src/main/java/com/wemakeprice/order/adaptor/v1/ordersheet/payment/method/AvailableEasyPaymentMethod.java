package com.wemakeprice.order.adaptor.v1.ordersheet.payment.method;

import lombok.Builder;
import lombok.Getter;

@Getter
public class AvailableEasyPaymentMethod extends AvailablePaymentMethod {

    private final String imgUrlMobile; // 노출 이미지

    @Builder
    public AvailableEasyPaymentMethod(String parentMethodCd, String methodCd, String methodNm, String imgUrlMobile) {
        super(parentMethodCd, methodCd, methodNm);
        this.imgUrlMobile = imgUrlMobile;
    }
}
