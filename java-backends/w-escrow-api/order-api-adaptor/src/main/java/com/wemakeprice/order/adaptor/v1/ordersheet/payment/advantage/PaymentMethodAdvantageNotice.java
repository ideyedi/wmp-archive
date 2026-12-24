package com.wemakeprice.order.adaptor.v1.ordersheet.payment.advantage;

import java.util.List;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
public class PaymentMethodAdvantageNotice {

    private List<PaymentAdvantage> paymentMethodAdvantageNoticeList;
    private PaymentAdvantage wPayMethodAdvantageNotice; // 구 필드명 : wonderAdvantage

    private PaymentMethodAdvantageNotice(List<PaymentAdvantage> paymentMethodAdvantageNoticeList, PaymentAdvantage wPayMethodAdvantageNotice) {
        this.paymentMethodAdvantageNoticeList = paymentMethodAdvantageNoticeList;
        this.wPayMethodAdvantageNotice = wPayMethodAdvantageNotice;
    }

    public static PaymentMethodAdvantageNotice of(List<PaymentAdvantage> paymentMethodAdvantageNoticeList, PaymentAdvantage wPayMethodAdvantageNotice) {
        return new PaymentMethodAdvantageNotice(paymentMethodAdvantageNoticeList, wPayMethodAdvantageNotice);
    }
}
