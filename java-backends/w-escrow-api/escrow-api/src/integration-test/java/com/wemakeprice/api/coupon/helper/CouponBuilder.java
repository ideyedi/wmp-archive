package com.wemakeprice.api.coupon.helper;

import com.wemakeprice.escrow.common.dto.order.coupon.OrderCouponDiscountCheck;
import org.assertj.core.util.Lists;

import java.util.List;

public class CouponBuilder {

    private List<OrderCouponDiscountCheck> coupon = Lists.newArrayList();

    public static CouponBuilder builder() {
        return new CouponBuilder();
    }

    public List<OrderCouponDiscountCheck> build() {
        return coupon;
    }

    public CouponBuilder withCoupons(OrderCouponDiscountCheck ... coupon) {
        this.coupon =  Lists.newArrayList(coupon);
        return this;
    }
}
