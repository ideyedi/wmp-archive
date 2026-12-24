package com.wemakeprice.escrow.api.service.order.discount.paymentmethod;

import com.wemakeprice.escrow.api.service.order.discount.paymentmethod.apply.CouponDiscountContext;
import com.wemakeprice.escrow.api.service.order.discount.paymentmethod.apply.DiscountApplication;
import com.wemakeprice.escrow.api.service.order.discount.paymentmethod.apply.DiscountAppliedCart;
import com.wemakeprice.escrow.api.service.order.discount.paymentmethod.apply.DiscountAppliedProduct;
import com.wemakeprice.escrow.api.service.order.discount.paymentmethod.apply.DiscountAppliedBundle;
import com.wemakeprice.order.adaptor.v1.ordersheet.discount.CouponDiscount;
import com.wemakeprice.order.adaptor.v1.ordersheet.discount.DiscountBundle;
import com.wemakeprice.order.adaptor.v1.ordersheet.discount.PaymentMethodDiscountResponse;
import com.wemakeprice.order.api.v1.ordersheet.discount.PaymentMethodDiscountConverter;
import java.util.Collections;
import java.util.LinkedList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import static java.util.Comparator.*;

@Service
@RequiredArgsConstructor
public class PaymentMethodDiscountCalculator {

    private final PaymentMethodCollector paymentMethodCollector;
    private final DiscountApplication discountApplication;
    private final WPayCardMerger wPayCardMerger;

    public List<PaymentMethodDiscountResponse> calculate(List<DiscountBundle> discountBundles, List<CouponDiscount> cartDiscounts) {

        Set<PaymentMethodDto> parentPaymentMethods = paymentMethodCollector.getPaymentMethodSet(discountBundles, cartDiscounts);
        if (parentPaymentMethods.isEmpty()) {
            return Collections.emptyList();
        }

        // 기본 할인
        PaymentMethodDiscount defaultDiscount = getPaymentMethodDiscount(PaymentMethodDto.create(), discountBundles, cartDiscounts);

        List<PaymentMethodDiscount> paymentDiscountList = parentPaymentMethods.stream()
            .map(paymentMethod -> getPaymentMethodDiscount(paymentMethod, discountBundles, cartDiscounts)
                .setDiffDiscountAmt(defaultDiscount.getTotalDiscountAmt()))
            // 기본 할인금액보다 큰 결제수단만 적용
            .filter(discount -> discount.getDiffDiscountAmt() > 0)
            .collect(Collectors.toList());

        // 결제수단 적용 할인이 없는 경우
        if (paymentDiscountList.isEmpty()) {
            return Collections.emptyList();
        }

        // 위메프페이 전용 or 제휴카드사 할인은 할인금액 가장 큰것만 남김
        paymentDiscountList = wPayCardMerger.merge(paymentDiscountList).stream()
            // 할인 금액이 큰 순서대로 정렬
            .sorted(comparing(PaymentMethodDiscount::getTotalDiscountAmt, reverseOrder()))
            .collect(Collectors.toCollection(LinkedList::new));

        // 기본 할인수단을 우선순위 가장 높게 함
        paymentDiscountList.add(0, defaultDiscount);

        return PaymentMethodDiscountConverter.fromPaymentMethodDiscount(paymentDiscountList);
    }

    /**
     * 결제수단 적용했을 때의 할인금액이 가장 큰 할인 조합 리턴
     *
     * @param paymentMethod
     * @param discountBundles
     * @param cartDiscounts
     * @return
     */
    private PaymentMethodDiscount getPaymentMethodDiscount(PaymentMethodDto paymentMethod
            , List<DiscountBundle> discountBundles, List<CouponDiscount> cartDiscounts) {

        CouponDiscountContext context = new CouponDiscountContext();

        // 상품별 할인금액이 가장 높은 할인 조합(즉시할인/상품할인/추가할인)
        List<DiscountAppliedProduct> discountAppliedProducts = discountApplication.createMaximumDiscountProducts(
            paymentMethod, discountBundles, context);

        // 묶음별 할인금액이 가장 높은 배송비 쿠폰
        List<DiscountAppliedBundle> discountAppliedBundles = discountApplication.createMaximumDiscountBundles(
            paymentMethod, discountBundles, context);

        // 할인금액이 가장 높은 장바구니 쿠폰
        DiscountAppliedCart discountAppliedCart = discountApplication.createMaximumDiscountCart(
            paymentMethod, cartDiscounts, context, discountAppliedProducts);

        return PaymentMethodDiscount.create(paymentMethod, discountAppliedProducts, discountAppliedBundles, discountAppliedCart);
    }
}
