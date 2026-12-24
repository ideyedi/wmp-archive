package com.wemakeprice.order.adaptor.v1.ordersheet.payment;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Deprecated // TODO: 결제수단 노출방식 개선 후 삭제 예정
@Getter
@Setter
@NoArgsConstructor
public class PaymentParentMethod {
    private String parentMethodCd;
    private String displayText; //프론트에 노출할 문자
    private int displayOrder; //노출 순서

    public static PaymentParentMethod of(String parentMethodCd, String displayText, int displayOrder) {
        PaymentParentMethod paymentParentMethod = new PaymentParentMethod();
        paymentParentMethod.setParentMethodCd(parentMethodCd);
        paymentParentMethod.setDisplayText(displayText);
        paymentParentMethod.setDisplayOrder(displayOrder);
        return paymentParentMethod;
    }
}
