package com.wemakeprice.escrow.support.coupon;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.ToString;

@ToString
@Getter
public class RemoteCouponUse {
    private final long couponNo;
    private final long discountPrice;
    private final long issueNo;

    public RemoteCouponUse(Integer couponNo, Long discountPrice, Long issueNo) {
        this.couponNo = couponNo == null ? 0L : couponNo;
        this.discountPrice = discountPrice == null ? 0L : discountPrice;
        this.issueNo = issueNo == null ? 0L : issueNo;
    }
}
