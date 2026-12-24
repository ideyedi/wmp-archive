package com.wemakeprice.order.discount;

public class DiscountCalculateRule {

    private DiscountCalculateType calculateType;

    private int discountPrice;
    private int discountRate;
    private int discountMax;

    public static DiscountCalculateRule create(DiscountCalculateType calculateType, int discountPrice, int discountRate, int discountMax) {
        DiscountCalculateRule rule = new DiscountCalculateRule();
        rule.calculateType = calculateType;
        rule.discountPrice = discountPrice;
        rule.discountRate = discountRate;
        rule.discountMax = discountMax;
        return rule;
    }

    public static DiscountCalculateRule create(DiscountRule discount) {
        return create(discount.getDiscountCalculateType(), discount.getDiscountPrice(), discount.getDiscountRate(), discount.getDiscountMax());
    }

    public long calculate(long totalSalePrice) {
        return calculateType.calculate(totalSalePrice, discountPrice, discountRate, discountMax);
    }
}
