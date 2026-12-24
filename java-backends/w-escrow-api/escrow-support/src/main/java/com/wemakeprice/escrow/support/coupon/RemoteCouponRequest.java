package com.wemakeprice.escrow.support.coupon;

import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode
public class RemoteCouponRequest {
    private Integer couponNo;
    private Long issueNo;

    public static RemoteCouponRequest of(Integer couponNo, Long issueNo) {
        return new RemoteCouponRequest(couponNo, issueNo);
    }
}
