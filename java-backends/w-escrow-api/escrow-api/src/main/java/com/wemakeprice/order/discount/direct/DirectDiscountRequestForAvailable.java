package com.wemakeprice.order.discount.direct;

import com.wemakeprice.escrow.common.dto.benefit.BenefitForOrderSetDto;
import com.wemakeprice.escrow.common.dto.order.coupon.OrderCouponPaymentPolicy;
import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
@Getter
public class DirectDiscountRequestForAvailable {
    private BenefitForOrderSetDto dto;
    private OrderCouponPaymentPolicy orderCouponPaymentPolicy;

    public static DirectDiscountRequestForAvailable create(BenefitForOrderSetDto dto, OrderCouponPaymentPolicy policy) {
        return new DirectDiscountRequestForAvailable(dto, policy);
    }
}
