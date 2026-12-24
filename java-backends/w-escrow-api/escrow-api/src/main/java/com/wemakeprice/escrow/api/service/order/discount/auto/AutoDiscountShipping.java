package com.wemakeprice.escrow.api.service.order.discount.auto;

import com.wemakeprice.escrow.common.dto.benefit.coupon.CouponOrderGetDto;
import com.wemakeprice.order.discount.DiscountCalculateType;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class AutoDiscountShipping implements AutoDiscount {

    private CouponOrderGetDto shippingCoupon;
    private String shipProdNo;
    private long shipFee;

    public static AutoDiscountShipping create(CouponOrderGetDto shippingCoupon, String shipProdNo, long shipFee) {
        AutoDiscountShipping autoDiscountShipping = new AutoDiscountShipping();
        autoDiscountShipping.setShippingCoupon(shippingCoupon);
        autoDiscountShipping.setShipProdNo(shipProdNo);
        autoDiscountShipping.setShipFee(shipFee);
        return autoDiscountShipping;
    }

    @Override
    public long getTotalDiscountAmt() {
        DiscountCalculateType type = DiscountCalculateType.fromCode(shippingCoupon.getDiscountType());
        if (type == null) {
            return 0;
        }
        long discountAmt = type.calculate(shipFee, shippingCoupon.getDiscountPrice(), shippingCoupon.getDiscountRate(), shippingCoupon.getDiscountMax());
        if (discountAmt > shipFee) {
            return 0;
        } else {
            return discountAmt;
        }
    }

    @Override
    public long getApplyPriority() {
        return getTotalDiscountAmt();
    }

    @Override
    public long getValidSecond() {
        return shippingCoupon.getValidTimeToSecond();
    }

    @Override
    public long getCouponNoPriority() {
        return shippingCoupon.getCouponNo();
    }
}
