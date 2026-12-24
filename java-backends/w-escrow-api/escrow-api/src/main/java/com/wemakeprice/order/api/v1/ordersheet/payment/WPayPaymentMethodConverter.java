package com.wemakeprice.order.api.v1.ordersheet.payment;


import com.wemakeprice.escrow.common.dto.order.payment.WPayPaymentMethod;
import com.wemakeprice.order.adaptor.v1.ordersheet.payment.WPayPaymentMethodResponse;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Deprecated // TODO: 결제수단 노출방식 개선 후 삭제 예정
@Component
public class WPayPaymentMethodConverter {

    public List<WPayPaymentMethodResponse> convert(List<WPayPaymentMethod> wPayPaymentMethods) {
        return wPayPaymentMethods.stream()
                .map(w -> WPayPaymentMethodResponse.builder()
                        .activeEvent(w.isActiveEvent())
                        .type(w.getType())
                        .wpayPayMthd(w.getWpayPayMthd())
                        .wpayPayCd(w.getWpayPayCd())
                        .name(w.getName())
                        .eventName(w.getEventName())
                        .mobileImgUrl(w.getMobileImgUrl())
                        .activeMobileImgUrl(w.getActiveMobileImgUrl())
                        .build())
                .collect(Collectors.toList());
    }
}
