package com.wemakeprice.escrow.api.service.order.discount.auto;

public interface AutoDiscount {
    long getApplyPriority();
    long getValidSecond();
    long getCouponNoPriority();
    long getTotalDiscountAmt();
}
