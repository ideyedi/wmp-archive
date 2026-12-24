package com.wemakeprice.escrow.api.service.order.discount.auto.apply;

import com.google.common.collect.Sets;
import com.wemakeprice.escrow.common.dto.benefit.coupon.CouponOrderGetDto;

import java.util.Set;

/**
 * 쿠폰 자동 적용으로 인해 사용 한 쿠폰 상태 저장
 */
public class AutoDiscountContext {
    private Set<Long> issueNos = Sets.newHashSet();

    void useCoupon(CouponOrderGetDto coupon) {
        if (coupon != null && coupon.getIssueNo() > 0) {
            issueNos.add(coupon.getIssueNo());
        }
    }

    public boolean isNotUse(CouponOrderGetDto coupon) {
        return !issueNos.contains(coupon.getIssueNo());
    }
}
