package com.wemakeprice.order.api.v1.ordersheet.payment.method;

import com.wemakeprice.escrow.common.dto.admin.PaymentMethod;
import com.wemakeprice.order.adaptor.v1.ordersheet.payment.method.AvailableEasyPaymentMethod;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class AvailableEasyPaymentMethodCreator {

    public AvailableEasyPaymentMethod fromAvailableEasyPaymentMethod(PaymentMethod paymentMethod) {
        return AvailableEasyPaymentMethod.builder()
            .parentMethodCd(paymentMethod.getParentMethodCd())
            .methodCd(paymentMethod.getMethodCd())
            .methodNm(paymentMethod.getMethodNm())
            .imgUrlMobile(paymentMethod.getImgUrlMobile())
            .build();
    }
}