package com.wemakeprice.order.builder.create;

import com.wemakeprice.escrow.common.dto.admin.ParentMethodCd;
import com.wemakeprice.escrow.common.dto.payment.Payment;

public class PaymentBuilder {
    private String completedDt;

    private ParentMethodCd parentMethodCd;

    private String methodCd;

    public static PaymentBuilder aPayment() {
        return new PaymentBuilder();
    }

    public PaymentBuilder completedDt(String completedDt) {
        this.completedDt = completedDt;
        return this;
    }

    public PaymentBuilder parentMethodCd(ParentMethodCd parentMethodCd) {
        this.parentMethodCd = parentMethodCd;
        return this;
    }

    public PaymentBuilder methodCd(String methodCd){
        this.methodCd = methodCd;
        return this;
    }

    public Payment build() {
        Payment payment = new Payment();
        payment.setParentMethodCd(parentMethodCd);
        payment.setMethodCd(methodCd);
        payment.setCompletedDt(completedDt);
        return payment;
    }
}
