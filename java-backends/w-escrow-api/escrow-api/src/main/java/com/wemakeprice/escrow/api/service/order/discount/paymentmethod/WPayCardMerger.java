package com.wemakeprice.escrow.api.service.order.discount.paymentmethod;

import com.wemakeprice.escrow.common.model.YesNoType;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;

import static java.util.Comparator.*;

@Service
public class WPayCardMerger {

    public List<PaymentMethodDiscount> merge(List<PaymentMethodDiscount> paymentMethodDiscountList) {
        if (paymentMethodDiscountList.isEmpty()) {
            return Collections.emptyList();
        }

        // 위메프페이 전용 결제수단
        List<PaymentMethodDto> wpayOnlyPaymentMethods = paymentMethodDiscountList.stream()
            .map(PaymentMethodDiscount::getPaymentMethod)
            .filter(paymentMethod -> YesNoType.isYes(paymentMethod.getWpayYn()))
            .collect(Collectors.toList());

        List<PaymentMethodDiscount> mergedDiscountList = new ArrayList<>();
        this.mergeWpayOnlyDiscount(mergedDiscountList, wpayOnlyPaymentMethods, paymentMethodDiscountList);
        this.mergeNoneWpayOnlyDiscount(mergedDiscountList, wpayOnlyPaymentMethods, paymentMethodDiscountList);

        return mergedDiscountList;
    }

    /*
     * 위메프페이 전용 결제수단 할인
     */
    private void mergeWpayOnlyDiscount(List<PaymentMethodDiscount> mergedDiscountList, List<PaymentMethodDto> wpayOnlyPaymentMethods
            , List<PaymentMethodDiscount> paymentMethodDiscountList) {

        // 위메프페이 전용 여부 상관없이 위메프페이 전용 결제수단에 해당되는 할인 중 가장 큰 것
        for (PaymentMethodDto paymentMethod : wpayOnlyPaymentMethods) {
            paymentMethodDiscountList.stream()
                .filter(discount -> paymentMethod.equalsIgnoreWpayYn(discount.getPaymentMethod()))
                .max(comparing(PaymentMethodDiscount::getTotalDiscountAmt))
                .ifPresent(mergedDiscountList::add);
        }
    }

    /*
     * 위메프페이 전용 결제수단이 아닌 할인
     */
    private void mergeNoneWpayOnlyDiscount(List<PaymentMethodDiscount> mergedDiscountList, List<PaymentMethodDto> wpayOnlyPaymentMethods
            , List<PaymentMethodDiscount> paymentMethodDiscountList) {

        paymentMethodDiscountList.stream()
            .filter(discount -> wpayOnlyPaymentMethods.stream()
                .noneMatch(discount.getPaymentMethod()::equalsIgnoreWpayYn))
            .forEach(mergedDiscountList::add);
    }
}
