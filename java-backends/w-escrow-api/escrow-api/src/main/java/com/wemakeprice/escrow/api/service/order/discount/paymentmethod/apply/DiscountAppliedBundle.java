package com.wemakeprice.escrow.api.service.order.discount.paymentmethod.apply;

import com.wemakeprice.escrow.api.service.order.discount.auto.AutoDiscount;
import com.wemakeprice.order.adaptor.v1.ordersheet.discount.CouponDiscount;
import lombok.Getter;
import lombok.ToString;

@ToString
@Getter
public class DiscountAppliedBundle implements AutoDiscount {

    private final int bundleKey;
    private final CouponDiscount shippingDiscount;

    private DiscountAppliedBundle(int bundleKey, CouponDiscount shippingDiscount) {
        this.shippingDiscount = shippingDiscount;
        this.bundleKey = bundleKey;
    }

    public static DiscountAppliedBundle create(int bundleKey, CouponDiscount shippingDiscount) {
        return new DiscountAppliedBundle(bundleKey, shippingDiscount);
    }

    @Override
    public long getApplyPriority() {
        return getTotalDiscountAmt();
    }

    @Override
    public long getValidSecond() {
        return this.shippingDiscount.getValidTimeToSecond();
    }

    @Override
    public long getCouponNoPriority() {
        return this.shippingDiscount.getCouponNo();
    }

    @Override
    public long getTotalDiscountAmt() {
        return this.shippingDiscount.getSalePriceDiscount();
    }
}
