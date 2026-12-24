package com.wemakeprice.order.discount.coupon;

import com.google.common.base.MoreObjects;
import com.wemakeprice.escrow.support.coupon.RemoteCoupon;
import com.wemakeprice.escrow.support.coupon.RemoteUseRestrictionType;
import com.wemakeprice.order.discount.DiscountCalculateType;
import com.wemakeprice.order.discount.DiscountRule;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.experimental.Delegate;

@AllArgsConstructor
public class Coupon implements DiscountRule {
    @Getter
    @Delegate
    private RemoteCoupon dto;

    public static Coupon create(RemoteCoupon remoteCoupon) {
        return new Coupon(remoteCoupon);
    }

    public Long getDiscountPrice(Long totalSalePrice) {

        return calculateDiscountPrice(totalSalePrice);
    }

    public boolean isDirectVisit() {
        return RemoteUseRestrictionType.DV == getFirstBuyLimit();
    }

    public String getApplyTypeCode() {
        return getApplyType().getCode();
    }

    @Override
    public DiscountCalculateType getDiscountCalculateType() {
        return DiscountCalculateType.fromCode(getDiscountType().getCode());
    }

    @Override
    public String toString() {
        return MoreObjects.toStringHelper(this.getClass())
                .add("couponType", getCouponType())
                .add("couponNo", getCouponNo())
                .add("issueNo", getIssueNo())
                .add("use", getIsCouponUse())
                .add("paymentMethod", getPaymentMethod())
                .add("isWpay", getWpayYn())
                .toString();
    }
}
