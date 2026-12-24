package com.wemakeprice.order.coupon;

import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;

@Getter
@AllArgsConstructor
@EqualsAndHashCode
public class CouponRequest {
    private int couponNo;
    private long issueNo;
}
