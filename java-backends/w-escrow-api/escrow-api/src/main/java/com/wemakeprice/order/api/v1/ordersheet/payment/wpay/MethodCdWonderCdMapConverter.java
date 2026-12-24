package com.wemakeprice.order.api.v1.ordersheet.payment.wpay;

import com.wemakeprice.escrow.common.dto.admin.PaymentMethod;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

@Component
public class MethodCdWonderCdMapConverter {

    public Map<String, String> toMap(List<PaymentMethod> paymentMethods) {
        if (CollectionUtils.isEmpty(paymentMethods)) {
            return Collections.emptyMap();
        }

        return paymentMethods.stream()
            .sorted(Comparator.comparingInt(PaymentMethod::getPriority))
            .collect(Collectors.toMap(PaymentMethod::getMethodCd, PaymentMethod::getWonderCd, (e1, e2) -> e1));
    }
}