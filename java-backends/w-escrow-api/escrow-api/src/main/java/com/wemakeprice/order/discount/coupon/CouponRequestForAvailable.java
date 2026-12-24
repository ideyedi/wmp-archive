package com.wemakeprice.order.discount.coupon;

import com.wemakeprice.escrow.common.dto.benefit.BenefitForOrderSetDto;
import com.wemakeprice.escrow.common.dto.order.coupon.OrderCouponPaymentPolicy;
import com.wemakeprice.order.discount.coupon.temp.CouponRequestContext;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@AllArgsConstructor
@NoArgsConstructor
public class CouponRequestForAvailable {
    private BenefitForOrderSetDto benefitForOrderSetDto;
    private OrderCouponPaymentPolicy orderCouponPaymentPolicy;

    public static CouponRequestForAvailable create(CouponRequestContext couponRequestContext) {
        CouponRequestForAvailable request = new CouponRequestForAvailable();
        request.benefitForOrderSetDto = couponRequestContext.getBenefitForOrderSetDto();
        request.orderCouponPaymentPolicy = couponRequestContext.getOrderCouponPaymentPolicy();
        if (request.orderCouponPaymentPolicy != null) {
            request.orderCouponPaymentPolicy.setUserClassifyType(couponRequestContext.getUserClassifyType());
        }
        return request;
    }
}
