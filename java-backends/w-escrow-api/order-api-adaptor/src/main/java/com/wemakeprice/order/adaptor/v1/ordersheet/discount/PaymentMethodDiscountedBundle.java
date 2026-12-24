package com.wemakeprice.order.adaptor.v1.ordersheet.discount;

import lombok.Builder;
import lombok.Getter;

@Getter
public class PaymentMethodDiscountedBundle {

    private final int bundleKey;
    private final long shipFee;
    private final CouponDiscount shippingDiscount;

    private final long totalDiscountAmt;

    @Builder
    private PaymentMethodDiscountedBundle(int bundleKey, long shipFee, CouponDiscount shippingDiscount, long totalDiscountAmt) {
        this.bundleKey = bundleKey;
        this.shipFee = shipFee;
        this.shippingDiscount = shippingDiscount;
        this.totalDiscountAmt = totalDiscountAmt;
    }
}
