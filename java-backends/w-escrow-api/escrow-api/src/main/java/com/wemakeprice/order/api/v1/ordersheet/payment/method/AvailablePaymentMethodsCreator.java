package com.wemakeprice.order.api.v1.ordersheet.payment.method;

import com.google.common.collect.ImmutableList;
import com.wemakeprice.escrow.common.dto.admin.PaymentMethod;
import com.wemakeprice.order.adaptor.v1.ordersheet.payment.method.AvailableCardPaymentMethod;
import com.wemakeprice.order.adaptor.v1.ordersheet.payment.method.AvailableEasyPaymentMethod;
import com.wemakeprice.order.adaptor.v1.ordersheet.payment.method.AvailablePaymentMethod;
import com.wemakeprice.order.adaptor.v1.ordersheet.payment.method.AvailablePaymentMethodList;
import com.wemakeprice.order.adaptor.v1.ordersheet.user.ParentMethodCd;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

@Component
@RequiredArgsConstructor
public class AvailablePaymentMethodsCreator {

    private final AvailableCardPaymentMethodCreator availableCardPaymentMethodCreator;
    private final AvailableEasyPaymentMethodCreator availableEasyPaymentMethodCreator;

    private static final List<String> EXCLUDE_WPAY_EASY_PAYMENT_METHOD_CDS = ImmutableList.of("WDPY", "NPAY", "WKAO");

    public AvailablePaymentMethodList fromAvailablePaymentMethodList(List<PaymentMethod> paymentMethod, boolean useWPay) {
        List<AvailableCardPaymentMethod> cardPaymentMethods = this.makeCardPaymentMethods(paymentMethod, useWPay);
        List<AvailablePaymentMethod> vbankPaymentMethods = this.makeVBankPaymentMethods(paymentMethod);
        List<AvailablePaymentMethod> phonePaymentMethods = this.makePhonePaymentMethods(paymentMethod);
        List<AvailableEasyPaymentMethod> easyPaymentMethods = this.makeEasyPaymentMethods(paymentMethod);

        return AvailablePaymentMethodList.builder()
            .cardList(cardPaymentMethods)
            .vbankList(vbankPaymentMethods)
            .phoneList(phonePaymentMethods)
            .easyList(easyPaymentMethods)
            .wpayEasyList(Collections.emptyList())
            .wpayEtcEasyList(Collections.emptyList())
            .wpayAcctList(Collections.emptyList())
            .rbank(true)
            .build();
    }

    protected List<AvailableCardPaymentMethod> makeCardPaymentMethods(List<PaymentMethod> paymentMethods, boolean useWPay) {
        if (CollectionUtils.isEmpty(paymentMethods)) {
            return Collections.emptyList();
        }

        return paymentMethods.stream()
            .filter(method -> ParentMethodCd.CARD.getName().equals(method.getParentMethodCd()))
            .map(availableCardPaymentMethodCreator::fromAvailableCardPaymentMethod)
            .filter(method -> !method.isWpayAffiliateCard() || (useWPay && method.isWpayAffiliateCard())) // 위메프페이 제휴카드인 경우 위메프페이 사용여부 체크
            .collect(Collectors.toList());
    }

    protected List<AvailablePaymentMethod> makeVBankPaymentMethods(List<PaymentMethod> paymentMethods) {
        if (CollectionUtils.isEmpty(paymentMethods)) {
            return Collections.emptyList();
        }

        return paymentMethods.stream()
            .filter(method -> ParentMethodCd.VBANK.getName().equals(method.getParentMethodCd()))
            .map(method -> AvailablePaymentMethod.of(method.getParentMethodCd(), method.getMethodCd(), method.getMethodNm()))
            .collect(Collectors.toList());
    }

    protected List<AvailablePaymentMethod> makePhonePaymentMethods(List<PaymentMethod> paymentMethods) {
        if (CollectionUtils.isEmpty(paymentMethods)) {
            return Collections.emptyList();
        }

        return paymentMethods.stream()
            .filter(method -> ParentMethodCd.PHONE.getName().equals(method.getParentMethodCd()))
            .map(method -> AvailablePaymentMethod.of(method.getParentMethodCd(), method.getMethodCd(), method.getMethodNm()))
            .collect(Collectors.toList());
    }

    protected List<AvailableEasyPaymentMethod> makeEasyPaymentMethods(List<PaymentMethod> paymentMethods) {
        if (CollectionUtils.isEmpty(paymentMethods)) {
            return Collections.emptyList();
        }

        return paymentMethods.stream()
            .filter(method -> ParentMethodCd.EASY.getName().equals(method.getParentMethodCd())
                    && !EXCLUDE_WPAY_EASY_PAYMENT_METHOD_CDS.contains(method.getMethodCd()))
            .map(availableEasyPaymentMethodCreator::fromAvailableEasyPaymentMethod)
            .collect(Collectors.toList());
    }
}