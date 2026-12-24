package com.wemakeprice.order.adaptor.v1.ordersheet.payment;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Deprecated // TODO: 결제수단 노출방식 개선 후 삭제 예정
@Setter
@Getter
public class PaymentMethodAdvantageNoticeResponse {
    private List<PaymentAdvantage> paymentMethodAdvantageNoticeList;
    private PaymentAdvantage wPayMethodAdvantageNotice; // 구 필드명 : wonderAdvantage
}
