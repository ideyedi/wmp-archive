package com.wemakeprice.order.adaptor.v1.ordersheet.discount;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Builder
public class DiscountedBundle {
    private String shipProdNo;
    private long shippingCouponIssueNo;
}
