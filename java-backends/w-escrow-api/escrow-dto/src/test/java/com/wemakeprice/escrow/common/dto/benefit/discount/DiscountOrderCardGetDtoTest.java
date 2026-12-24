package com.wemakeprice.escrow.common.dto.benefit.discount;

import com.wemakeprice.escrow.common.dto.order.coupon.OrderCouponPaymentPolicy;
import org.assertj.core.util.Lists;
import org.junit.Test;

import static org.assertj.core.api.Assertions.assertThat;

public class DiscountOrderCardGetDtoTest {

    @Test
    public void testIsApplicable_특정정책허용() {
        DiscountOrderCardGetDto dto = new DiscountOrderCardGetDto();
        dto.setPaymentMethod("ST");

        OrderCouponPaymentPolicy paymentPolicy = new OrderCouponPaymentPolicy(Lists.newArrayList("ST", "AT"));

        assertThat(dto.isApplicable(paymentPolicy)).isTrue();
    }

    @Test
    public void testIsApplicable_전체() {
        DiscountOrderCardGetDto dto = new DiscountOrderCardGetDto();

        OrderCouponPaymentPolicy paymentPolicy = new OrderCouponPaymentPolicy(Lists.newArrayList("A"));

        assertThat(dto.isApplicable(paymentPolicy)).isTrue();
    }

    @Test
    public void testIsApplicable_적용정책없음() {
        DiscountOrderCardGetDto dto = new DiscountOrderCardGetDto();
        dto.setPaymentMethod("B");

        OrderCouponPaymentPolicy paymentPolicy = new OrderCouponPaymentPolicy(Lists.newArrayList("A"));

        assertThat(dto.isApplicable(paymentPolicy)).isFalse();
    }
}