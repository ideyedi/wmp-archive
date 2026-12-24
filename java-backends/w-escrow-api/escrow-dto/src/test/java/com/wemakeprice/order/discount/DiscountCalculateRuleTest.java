package com.wemakeprice.order.discount;

import org.junit.Test;

import static org.assertj.core.api.Assertions.assertThat;

public class DiscountCalculateRuleTest {

    @Test
    public void testCalculate_price() {
        int discountPrice = 1000;
        int discountRate = 0;
        int discountMax = 1;

        DiscountCalculateRule rule = DiscountCalculateRule.create(DiscountCalculateType.PRICE, discountPrice, discountRate, discountMax);
        assertThat(rule.calculate(2000)).isEqualTo(1);
    }

    @Test
    public void testCalculate_rate() {
        long salePrice = 3000;
        int discountRate = 10;
        int discountMax = 1000;

        DiscountCalculateRule rule = DiscountCalculateRule.create(DiscountCalculateType.RATE, 100, discountRate, discountMax);
        assertThat(rule.calculate(salePrice)).isEqualTo(300);
    }

    @Test
    public void testCalculate_rate_max_200() {
        long salePrice = 3000;
        int discountRate = 10;
        int discountMax = 200;

        DiscountCalculateRule rule = DiscountCalculateRule.create(DiscountCalculateType.RATE, 100, discountRate, discountMax);
        assertThat(rule.calculate(salePrice)).isEqualTo(200);
    }

    @Test
    public void testCalculate_rate_max_0() {
        long salePrice = 3000;
        int discountRate = 10;
        int discountMax = 0;

        DiscountCalculateRule rule = DiscountCalculateRule.create(DiscountCalculateType.RATE, 100, discountRate, discountMax);
        assertThat(rule.calculate(salePrice)).isEqualTo(300);
    }

    @Test
    public void testCalculate_rate_원단위절삭() {
        long salePrice = 1000;
        int discountRate = 3;
        int discountMax = 200;

        DiscountCalculateRule rule = DiscountCalculateRule.create(DiscountCalculateType.RATE, 100, discountRate, discountMax);
        assertThat(rule.calculate(salePrice)).isEqualTo(30);
    }
}