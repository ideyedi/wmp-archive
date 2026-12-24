package com.wemakeprice.order.builder.create;

import com.wemakeprice.escrow.common.dto.order.production.OrderDiscountCart;
import com.wemakeprice.escrow.order.coupon.OrderDiscountType;

public class OrderDiscountCartBuilder {
    private String discountKind;
    private int couponNo = 1;
    private Long issueNo;
    private long discountPrice;

    public static OrderDiscountCartBuilder anOrderDiscountCart() {
        return new OrderDiscountCartBuilder();
    }

    public OrderDiscountCart build() {
        OrderDiscountCart orderDiscountCart = new OrderDiscountCart();
        orderDiscountCart.setDiscountKind(discountKind);
        orderDiscountCart.setIssueNo(issueNo);
        orderDiscountCart.setCouponNo(couponNo);
        orderDiscountCart.setDiscountPrice(discountPrice);
        return orderDiscountCart;
    }

    public OrderDiscountCartBuilder withDiscountType(OrderDiscountType orderDiscountType) {
        this.discountKind = orderDiscountType.getCode();
        return this;
    }

    public OrderDiscountCartBuilder withIssueNo(Long issueNo) {
        this.issueNo = issueNo;
        return this;
    }

    public OrderDiscountCartBuilder withCouponNo(int couponNo) {
        this.couponNo = couponNo;
        return this;
    }

    public OrderDiscountCartBuilder withDiscountPrice(long discountPrice) {
        this.discountPrice = discountPrice;
        return this;
    }
}
