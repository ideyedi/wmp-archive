package com.wemakeprice.order.adaptor.v1.ordersheet.discount;

import org.junit.Test;

import static org.assertj.core.api.Assertions.assertThat;

public class DiscountTest {

    @Test
    public void fixedPaymentMethod_true() {
        CouponDiscount discount = CouponDiscount.builder()
                .parentMethodCd("CARD")
                .paymentMethod("W130")
                .build();
        assertThat(discount.fixedPaymentMethod()).isTrue();
    }

    @Test
    public void fixedPaymentMethod_false() {
        CouponDiscount discount = CouponDiscount.builder().build();
        assertThat(discount.fixedPaymentMethod()).isFalse();
    }
}