package com.wemakeprice.escrow.api.service.order.discount.auto.apply;

import com.google.common.collect.Lists;
import com.wemakeprice.escrow.api.service.order.discount.auto.AutoDiscountProduct;
import com.wemakeprice.escrow.common.dto.order.coupon.OrderCoupon;
import org.apache.commons.lang.StringUtils;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import static java.util.Collections.reverseOrder;
import static java.util.Comparator.comparing;

/**
 * 상품 기본 + 추가 쿠폰 계산
 */
public class CouponDiscount implements DiscountPolicy {
    @Override
    public Optional<AutoDiscountProduct> apply(OrderCoupon item, AutoDiscountContext context) {
        List<AutoDiscountProduct> productCouponDiscounts = item.getCouponProdBasicList().stream()
                .filter(context::isNotUse)
                .filter(c -> StringUtils.isBlank(c.getParentMethodCd()))    // 결재수단 쿠폰 제외
                .map(d -> {
                    AutoDiscountProduct autoDiscount = AutoDiscountProduct.create(item);
                    autoDiscount.setProductCoupon(d);
                    return autoDiscount;
                })
                .collect(Collectors.toList());

        List<AutoDiscountProduct> addCouponDiscounts = item.getCouponProdAddList().stream()
                .filter(context::isNotUse)
                .filter(c -> StringUtils.isBlank(c.getParentMethodCd()))    // 결재수단 쿠폰 제외
                .map(d -> {
                    AutoDiscountProduct autoDiscount = AutoDiscountProduct.create(item);
                    autoDiscount.setAddCoupon(d);
                    return autoDiscount;
                })
                .collect(Collectors.toList());

        List<AutoDiscountProduct> mixDiscounts = Lists.newArrayList();
        for (AutoDiscountProduct productDiscount : productCouponDiscounts) {
            for (AutoDiscountProduct addDiscount : addCouponDiscounts) {
                AutoDiscountProduct discountCase = AutoDiscountProduct.create(item);
                discountCase.setProductCoupon(productDiscount.getProductCoupon());
                discountCase.setAddCoupon(addDiscount.getAddCoupon());

                if (discountCase.getTotalDiscountAmt() <= discountCase.getTotalSalePrice()) {
                    mixDiscounts.add(discountCase);
                }
            }
        }

        mixDiscounts.addAll(productCouponDiscounts);
        mixDiscounts.addAll(addCouponDiscounts);

        // 할인 가격이 높고, 할인 가격이 같다면 남은 유효기간이 짧은게 우선, 유효기간도 같다면 쿠폰번호가 빠른순서
        return mixDiscounts.stream().max(
                comparing(AutoDiscountProduct::getTotalDiscountAmt)
                        .thenComparing(AutoDiscountProduct::getValidSecond, reverseOrder())
                        .thenComparing(AutoDiscountProduct::getCouponNoPriority, reverseOrder()));
    }
}
