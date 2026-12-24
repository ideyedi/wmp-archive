package com.wemakeprice.order.api.v1.ordersheet.payment;


import com.wemakeprice.escrow.common.dto.admin.PaymentMethod;
import org.springframework.stereotype.Component;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Deprecated // TODO: 결제수단 노출방식 개선 후 삭제 예정
@Component
public class WPayPaymentMethodCdMapConverter {

    public Map<String/* methodCd */, String /* wonderCd */> convert(List<PaymentMethod> paymentMethods) {
        return paymentMethods.stream()
                .sorted(Comparator.comparingInt(PaymentMethod::getPriority))
                .collect(Collectors.toMap(PaymentMethod::getMethodCd, PaymentMethod::getWonderCd,  (e1, e2) -> e1));
    }
}
