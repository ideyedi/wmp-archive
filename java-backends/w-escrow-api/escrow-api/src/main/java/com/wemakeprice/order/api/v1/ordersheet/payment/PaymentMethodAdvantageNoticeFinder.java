package com.wemakeprice.order.api.v1.ordersheet.payment;

import com.wemakeprice.escrow.api.service.order.PaymentAdvantageService;
import com.wemakeprice.escrow.common.dto.payment.Platform;
import com.wemakeprice.order.adaptor.v1.ordersheet.payment.PaymentAdvantage;
import com.wemakeprice.order.adaptor.v1.ordersheet.payment.PaymentMethodAdvantageNoticeResponse;
import lombok.RequiredArgsConstructor;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Service;

import java.util.List;

@Deprecated // TODO: 결제수단 노출방식 개선 후 삭제 예정
@Service
@RequiredArgsConstructor
public class PaymentMethodAdvantageNoticeFinder {
    private final PaymentAdvantageService paymentAdvantageService;
    private final PaymentMethodAdvantageNoticeCreator paymentMethodAdvantageNoticeCreator;

    public PaymentMethodAdvantageNoticeResponse find(Platform platform) throws Exception {

        List<PaymentAdvantage> noticeList = PaymentAdvantageConverter.toAdaptorDto(paymentAdvantageService.selectPaymentAdvantage(platform.name()));

        if (CollectionUtils.isEmpty(noticeList)) {
            return null;
        }

        return paymentMethodAdvantageNoticeCreator.create(noticeList);
    }
}