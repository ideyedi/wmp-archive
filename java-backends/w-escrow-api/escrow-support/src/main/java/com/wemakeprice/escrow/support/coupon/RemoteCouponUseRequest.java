package com.wemakeprice.escrow.support.coupon;

import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.util.List;
import java.util.stream.Collectors;

@Getter
@Setter
@ToString
@EqualsAndHashCode
public class RemoteCouponUseRequest {
    private Long mid;

    private List<Long> issueNoList;

    private List<RemoteCouponUse> couponDiscountList;

    public static RemoteCouponUseRequest create(long mid, List<RemoteCouponUse> couponDiscountList) {
        RemoteCouponUseRequest request = new RemoteCouponUseRequest();
        request.mid = mid;
        request.couponDiscountList = couponDiscountList;
        request.issueNoList = couponDiscountList.stream().map(RemoteCouponUse::getIssueNo).collect(Collectors.toList());
        return request;
    }
}
