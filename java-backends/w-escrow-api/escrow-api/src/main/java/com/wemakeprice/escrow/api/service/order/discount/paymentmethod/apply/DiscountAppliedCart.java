package com.wemakeprice.escrow.api.service.order.discount.paymentmethod.apply;

import com.wemakeprice.escrow.api.service.order.discount.auto.AutoDiscount;
import com.wemakeprice.order.adaptor.v1.ordersheet.discount.CouponDiscount;
import com.wemakeprice.order.adaptor.v1.ordersheet.discount.DiscountCalculateType;
import com.wemakeprice.order.adaptor.v1.ordersheet.discount.DiscountType;
import lombok.Getter;

@Getter
public class DiscountAppliedCart implements AutoDiscount {

    private final CouponDiscount cartDiscount;
    private final long totalPrice;

    private DiscountAppliedCart(CouponDiscount cartDiscount, Long totalPrice) {
        this.cartDiscount = cartDiscount;
        this.totalPrice = totalPrice;
    }

    public static DiscountAppliedCart create(CouponDiscount cartDiscount, Long totalPrice) {
        return new DiscountAppliedCart(cartDiscount, totalPrice);
    }

    @Override
    public long getApplyPriority() {
        return getTotalDiscountAmt();
    }

    @Override
    public long getValidSecond() {
        return this.cartDiscount.getValidTimeToSecond();
    }

    @Override
    public long getCouponNoPriority() {
        return this.cartDiscount.getCouponNo();
    }

    @Override
    public long getTotalDiscountAmt() {
        DiscountType discountType = this.cartDiscount.getDiscountType();
        DiscountCalculateType type = discountType == null ? null : DiscountCalculateType.fromCode(discountType.name());
        if (type == null) {
            return 0;
        }

        return type.calculate(this.totalPrice, this.cartDiscount.getDiscountPrice()
            , this.cartDiscount.getDiscountRate(), this.cartDiscount.getDiscountMax());
    }
}
