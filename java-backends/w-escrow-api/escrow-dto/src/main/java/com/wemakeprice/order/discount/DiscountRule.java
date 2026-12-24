package com.wemakeprice.order.discount;

/**
 * 쿠폰 정책 http://internal.example.com/pages/viewpage.action?pageId=110106227
 */
public interface DiscountRule {
    DiscountCalculateType getDiscountCalculateType();
    int getDiscountPrice();
    int getDiscountRate();
    int getDiscountMax();

    default long calculateDiscountPrice(long salePrice) {
        return DiscountCalculateRule.create(this).calculate(salePrice);
    }
}
