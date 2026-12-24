package com.wemakeprice.escrow.api.service.order.discount.auto.apply;

import com.wemakeprice.escrow.api.service.order.discount.auto.AutoDiscountProduct;
import com.wemakeprice.escrow.common.dto.order.coupon.OrderCoupon;

import java.util.Optional;

public interface DiscountPolicy {

    /**
     * 가장 할인이 높은 할인을 적용
     * @param item
     * @param context
     * @return
     */
    Optional<AutoDiscountProduct> apply(OrderCoupon item, AutoDiscountContext context);
}
