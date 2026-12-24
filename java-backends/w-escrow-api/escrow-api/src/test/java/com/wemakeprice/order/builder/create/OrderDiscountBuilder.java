package com.wemakeprice.order.builder.create;

import com.wemakeprice.escrow.common.dto.order.production.OrderDiscount;
import com.wemakeprice.escrow.order.coupon.OrderDiscountType;

public class OrderDiscountBuilder {
    private String discountKind;
    private int couponNo = 1;
    private Long issueNo;
    private long discountPrice;

    public static OrderDiscountBuilder anOrderDiscount() {
        return new OrderDiscountBuilder();
    }

    public OrderDiscount build() {
        OrderDiscount orderDiscount = new OrderDiscount();
        orderDiscount.setDiscountKind(discountKind);
        orderDiscount.setIssueNo(issueNo);
        orderDiscount.setCouponNo(couponNo);
        orderDiscount.setDiscountPrice(discountPrice);
        return orderDiscount;
    }

    public OrderDiscountBuilder withDiscountType(OrderDiscountType orderDiscountType) {
        this.discountKind = orderDiscountType.getCode();
        return this;
    }

    public OrderDiscountBuilder withCouponNo(int couponNo) {
        this.couponNo = couponNo;
        return this;
    }

    public OrderDiscountBuilder withIssueNo(Long issueNo) {
        this.issueNo = issueNo;
        return this;
    }

    public OrderDiscountBuilder withDiscountPrice(long discountPrice) {
        this.discountPrice = discountPrice;
        return this;
    }
}
