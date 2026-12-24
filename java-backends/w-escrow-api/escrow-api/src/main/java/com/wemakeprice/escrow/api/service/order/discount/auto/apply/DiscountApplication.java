package com.wemakeprice.escrow.api.service.order.discount.auto.apply;

import com.google.common.collect.Lists;
import com.wemakeprice.escrow.api.service.order.discount.auto.AutoDiscountShipping;
import com.wemakeprice.escrow.api.service.order.discount.auto.AutoDiscountProduct;
import com.wemakeprice.escrow.common.dto.order.coupon.OrderCoupon;
import com.wemakeprice.escrow.common.dto.order.coupon.OrderCouponBundle;
import com.wemakeprice.escrow.common.dto.order.coupon.OrderCouponShipNo;
import org.apache.commons.lang.StringUtils;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import static java.util.Comparator.comparing;
import static java.util.Comparator.reverseOrder;

public abstract class DiscountApplication {

    public abstract List<AutoDiscountProduct> createAutoDiscountProducts(List<OrderCoupon> item);

    public abstract List<AutoDiscountShipping> createAutoDiscountBundles(OrderCouponBundle orderCouponBundle);

    /**
     * 상품에 적용 가능한 가장 높은 할인 케이스를 리턴
     * @param item
     * @param context
     * @return
     */
    Optional<AutoDiscountProduct> getDiscountsByProd(OrderCoupon item, AutoDiscountContext context) {

        List<AutoDiscountProduct> discountCases = Lists.newArrayList(AutoDiscountProduct.create(item));  // 쿠폰팝업에서 할인이 없는 상품 정보도 필요하여 빈 할인 정보 추가함
        List<DiscountPolicy> discountApplies = Lists.newArrayList(
                new DirectDiscount(),
                new CouponDiscount(),
                new PartnerDirectDiscount());
        discountApplies.forEach(c -> c.apply(item, context).ifPresent(discountCases::add));

        Optional<AutoDiscountProduct> discount = discountCases.stream().max(comparing(AutoDiscountProduct::getApplyPriority));
        if (discount.isPresent()) {
            // 쿠폰 사용 처리
            context.useCoupon(discount.get().getProductCoupon());
            context.useCoupon(discount.get().getAddCoupon());
        }

        return discount;
    }

    /**
     * 배송정책(번들)에 적용 가능한 가장 할인액이 큰 배송비 쿠폰을 리턴
     * @param orderCouponShipNo
     * @param context
     * @return
     */
    Optional<AutoDiscountShipping> getDiscountsByShipping(OrderCouponShipNo orderCouponShipNo, AutoDiscountContext context) {

        List<AutoDiscountShipping> shippingDiscounts = orderCouponShipNo.getCouponShipList().stream()
                .filter(context::isNotUse)      // 미사용 쿠폰만
                .filter(c -> StringUtils.isBlank(c.getParentMethodCd()))    // 결재수단 쿠폰 제외
                .map(d -> AutoDiscountShipping.create(d, orderCouponShipNo.getShipProdNo(), orderCouponShipNo.getShipFee()))
                .collect(Collectors.toList());

        // 할인 가격이 높고, 할인 가격이 같다면 남은 유효기간이 짧은게 우선, 유효기간도 같다면 쿠폰번호가 빠른순서
        Optional<AutoDiscountShipping> discount = shippingDiscounts.stream().max(
                comparing(AutoDiscountShipping::getTotalDiscountAmt)
                    .thenComparing(AutoDiscountShipping::getValidSecond, reverseOrder())
                    .thenComparing(AutoDiscountShipping::getCouponNoPriority, reverseOrder())
        );

        // 쿠폰 사용 처리
        discount.ifPresent(autoDiscountShipping -> context.useCoupon(autoDiscountShipping.getShippingCoupon()));

        return discount;
    }
}
