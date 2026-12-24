package com.wemakeprice.escrow.api.service.order.discount;

import com.wemakeprice.escrow.common.dto.benefit.BenefitForOrderSetDto;
import com.wemakeprice.escrow.common.dto.order.coupon.OrderCoupon;

import java.util.List;

public interface OrderDiscountRequest {
    List<OrderCoupon> getItems();

    BenefitForOrderSetDto getBenefitForOrderSetDto();
}
