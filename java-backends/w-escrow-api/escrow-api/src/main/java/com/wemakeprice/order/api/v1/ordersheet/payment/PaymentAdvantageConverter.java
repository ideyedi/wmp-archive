package com.wemakeprice.order.api.v1.ordersheet.payment;

import com.wemakeprice.order.adaptor.v1.ordersheet.payment.PaymentAdvantage;

import java.util.List;
import java.util.stream.Collectors;

@Deprecated // TODO: 결제수단 노출방식 개선 후 삭제 예정
public class PaymentAdvantageConverter {

    private PaymentAdvantageConverter() {
    }

    public static List<PaymentAdvantage> toAdaptorDto(List<com.wemakeprice.escrow.common.dto.payment.PaymentAdvantage> paymentAdvantages) {
        return paymentAdvantages.stream()
                .map(p -> PaymentAdvantage.builder()
                        .platform(p.getPlatform())
                        .parentMethodCd(p.getParentMethodCd())
                        .methodCd(p.getMethodCd())
                        .message1(p.getMessage1())
                        .message2(p.getMessage2())
                        .message3(p.getMessage3())
                        .build())
                .collect(Collectors.toList());
    }
}
