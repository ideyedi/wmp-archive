package com.wemakeprice.order.api.v1.ordersheet.payment.advantage;

import com.wemakeprice.order.adaptor.v1.ordersheet.payment.advantage.PaymentAdvantage;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

@Component
public class PaymentAdvantageConverter {

    public List<PaymentAdvantage> toPaymentAdvantages(List<com.wemakeprice.escrow.common.dto.payment.PaymentAdvantage> paymentAdvantages) {
        if (CollectionUtils.isEmpty(paymentAdvantages)) {
            return Collections.emptyList();
        }

        return paymentAdvantages.stream()
            .map(p -> PaymentAdvantage.builder()
                .platform(p.getPlatform())
                .parentMethodCd(p.getParentMethodCd())
                .methodCd(p.getMethodCd())
                .methodNm(p.getMethodNm())
                .message1(p.getMessage1())
                .message2(p.getMessage2())
                .message3(p.getMessage3())
                .imgUrlMobile(p.getImgUrlMobile())
                .build())
            .collect(Collectors.toList());
    }
}