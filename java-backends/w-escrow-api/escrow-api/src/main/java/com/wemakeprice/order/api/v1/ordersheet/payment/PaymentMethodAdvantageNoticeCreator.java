package com.wemakeprice.order.api.v1.ordersheet.payment;

import com.wemakeprice.escrow.common.dto.admin.ParentMethodCd;
import com.wemakeprice.escrow.common.dto.payment.EasyPaymentMethodCd;
import com.wemakeprice.order.adaptor.v1.ordersheet.payment.PaymentAdvantage;
import com.wemakeprice.order.adaptor.v1.ordersheet.payment.PaymentMethodAdvantageNoticeResponse;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.function.Predicate;
import java.util.stream.Collectors;

@Deprecated // TODO: 결제수단 노출방식 개선 후 삭제 예정
@Component
public class PaymentMethodAdvantageNoticeCreator {
    private final Predicate<PaymentAdvantage> wPayFilter = p -> ParentMethodCd.EASY.getName().equals(p.getParentMethodCd()) && EasyPaymentMethodCd.WDPY.getCode().equals(p.getMethodCd());

    public PaymentMethodAdvantageNoticeResponse create(List<PaymentAdvantage> paymentAdvantages) {
        if (CollectionUtils.isEmpty(paymentAdvantages)) {
            return new PaymentMethodAdvantageNoticeResponse();
        }

        PaymentMethodAdvantageNoticeResponse response = new PaymentMethodAdvantageNoticeResponse();

        response.setPaymentMethodAdvantageNoticeList(paymentAdvantages);

        long wPayCount = paymentAdvantages.stream()
                .filter(wPayFilter)
                .count();

        // 원더페이 혜택문구가 존재할경우,
        if (wPayCount > 0) {
            paymentAdvantages.stream()
                    .filter(wPayFilter)
                    .findFirst()
                    .ifPresent(response::setWPayMethodAdvantageNotice);
        } else {
            // 일반결제 혜택문구가 존재할경우
            if (wPayCount != paymentAdvantages.size()) {
                response.setPaymentMethodAdvantageNoticeList(paymentAdvantages.stream()
                        .filter(p -> wPayFilter.negate().test(p))
                        .collect(Collectors.toList()));
            }
        }

        return response;
    }
}
