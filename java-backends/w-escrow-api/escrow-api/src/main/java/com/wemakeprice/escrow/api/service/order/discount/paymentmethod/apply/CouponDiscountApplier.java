package com.wemakeprice.escrow.api.service.order.discount.paymentmethod.apply;

import static java.util.Collections.reverseOrder;
import static java.util.Comparator.comparing;

import com.wemakeprice.escrow.api.service.order.discount.paymentmethod.PaymentMethodDto;
import com.wemakeprice.order.adaptor.v1.ordersheet.discount.DiscountProduct;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * 상품 기본 + 추가 쿠폰 계산
 */
public class CouponDiscountApplier implements PaymentMethodDiscountApplier {

    @Override
    public Optional<DiscountAppliedProduct> apply(PaymentMethodDto paymentMethod, DiscountProduct discountProduct, CouponDiscountContext context) {

        List<DiscountAppliedProduct> prodBasicCouponDiscounts = discountProduct.getCouponProdBasicList().stream()
            .filter(context::isNotUse)
            .filter(paymentMethod::available)
            .map(coupon -> DiscountAppliedProduct.create(discountProduct)
                .setProdBasicDiscount(coupon))
            .collect(Collectors.toList());

        List<DiscountAppliedProduct> prodAddCouponDiscounts = discountProduct.getCouponProdAddList().stream()
            .filter(context::isNotUse)
            .filter(paymentMethod::available)
            .map(coupon -> DiscountAppliedProduct.create(discountProduct)
                .setProdAddDiscount(coupon))
            .collect(Collectors.toList());

        List<DiscountAppliedProduct> mixDiscounts = new ArrayList<>();
        for (DiscountAppliedProduct prodBasicDiscount : prodBasicCouponDiscounts) {
            for (DiscountAppliedProduct prodAddDiscount : prodAddCouponDiscounts) {
                DiscountAppliedProduct discountCase = DiscountAppliedProduct.create(discountProduct)
                    .setProdBasicDiscount(prodBasicDiscount.getProdBasicDiscount())
                    .setProdAddDiscount(prodAddDiscount.getProdAddDiscount());

                if (discountCase.getTotalDiscountAmt() <= discountCase.getTotalSalePrice()) {
                    mixDiscounts.add(discountCase);
                }
            }
        }

        mixDiscounts.addAll(prodBasicCouponDiscounts);
        mixDiscounts.addAll(prodAddCouponDiscounts);

        // 할인 가격이 높고, 할인 가격이 같다면 남은 유효기간이 짧은게 우선, 유효기간도 같다면 쿠폰번호가 빠른순서
        return mixDiscounts.stream().max(
            comparing(DiscountAppliedProduct::getTotalDiscountAmt)
                .thenComparing(DiscountAppliedProduct::getValidSecond, reverseOrder())
                .thenComparing(DiscountAppliedProduct::getCouponNoPriority, reverseOrder()));
    }
}
