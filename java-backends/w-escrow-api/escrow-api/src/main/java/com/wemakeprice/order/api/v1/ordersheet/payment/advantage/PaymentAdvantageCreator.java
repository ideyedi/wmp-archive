package com.wemakeprice.order.api.v1.ordersheet.payment.advantage;

import com.wemakeprice.escrow.common.dto.admin.ParentMethodCd;
import com.wemakeprice.escrow.common.dto.payment.EasyPaymentMethodCd;
import com.wemakeprice.order.adaptor.v1.ordersheet.payment.advantage.PaymentAdvantage;
import com.wemakeprice.order.adaptor.v1.ordersheet.payment.advantage.PaymentMethodAdvantageNotice;
import java.util.List;
import java.util.Optional;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

@Component
public class PaymentAdvantageCreator {

    private static final Predicate<PaymentAdvantage> wPayFilter =
        p -> ParentMethodCd.EASY.getName().equals(p.getParentMethodCd()) && EasyPaymentMethodCd.WDPY.getCode().equals(p.getMethodCd());

    public PaymentMethodAdvantageNotice fromPaymentMethodAdvantageNotice(List<PaymentAdvantage> paymentAdvantages) {
        if (CollectionUtils.isEmpty(paymentAdvantages)) {
            return null;
        }

        List<PaymentAdvantage> paymentMethodAdvantageNoticeList = paymentAdvantages;
        PaymentAdvantage wPayMethodAdvantageNotice = null;
        long wPayCount = paymentAdvantages.stream()
            .filter(wPayFilter)
            .count();

        // 원더페이 혜택문구가 존재할 경우
        if (wPayCount > 0) {
            Optional<PaymentAdvantage> optPaymentAdvantage = paymentAdvantages.stream()
                .filter(wPayFilter)
                .findFirst();

            if (optPaymentAdvantage.isPresent()) {
                wPayMethodAdvantageNotice = optPaymentAdvantage.get();
            }
        } else {
            // 일반결제 혜택문구가 존재할 경우
            if (wPayCount != paymentAdvantages.size()) {
                paymentMethodAdvantageNoticeList = paymentAdvantages.stream()
                    .filter(p -> wPayFilter.negate().test(p))
                    .collect(Collectors.toList());
            }
        }

        return PaymentMethodAdvantageNotice.of(paymentMethodAdvantageNoticeList, wPayMethodAdvantageNotice);
    }
}