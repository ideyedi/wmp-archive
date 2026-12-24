package com.wemakeprice.escrow.api.service.order.discount;

import com.wemakeprice.escrow.common.dto.benefit.BenefitForOrderSetDto;
import com.wemakeprice.escrow.common.dto.order.coupon.OrderCoupon;
import lombok.Getter;

import java.util.List;

@Getter
public class CartDiscountRequest implements OrderDiscountRequest {
    private List<OrderCoupon> items;
    private BenefitForOrderSetDto benefitForOrderSetDto;


    public static CartDiscountRequest create(List<OrderCoupon> items, BenefitForOrderSetDto benefitForOrderSetDto) {
        CartDiscountRequest request = new CartDiscountRequest();
        request.items = items;
        request.benefitForOrderSetDto = benefitForOrderSetDto;
        return request;
    }
}
