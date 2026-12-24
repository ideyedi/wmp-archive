package com.wemakeprice.order.adaptor.v1.ordersheet.discount;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class AutoDiscountResponse {

    private List<DiscountedProduct> autoDiscounts;
    private List<String> paymentCouponMethodCd;
    private long couponCount;
    private long totalDiscountAmt;

    public long getTotalDiscountAmt() {
        return autoDiscounts.stream().mapToLong(c -> c.getDirectDiscountAmt() + c.getProductCouponAmt() + c.getAddCouponAmt()).sum();
    }
}
