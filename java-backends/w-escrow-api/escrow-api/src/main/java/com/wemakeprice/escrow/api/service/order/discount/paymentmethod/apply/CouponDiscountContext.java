package com.wemakeprice.escrow.api.service.order.discount.paymentmethod.apply;

import com.wemakeprice.order.adaptor.v1.ordersheet.discount.CouponDiscount;
import java.util.HashSet;
import java.util.Set;

public class CouponDiscountContext {

    private final Set<Long> issueNos;

    public CouponDiscountContext() {
        this.issueNos = new HashSet<>();
    }

    public void useCoupon(CouponDiscount coupon) {
        if (coupon != null && coupon.getIssueNo() > 0) {
            this.issueNos.add(coupon.getIssueNo());
        }
    }

    public boolean isNotUse(CouponDiscount coupon) {
        return !this.issueNos.contains(coupon.getIssueNo());
    }
}
