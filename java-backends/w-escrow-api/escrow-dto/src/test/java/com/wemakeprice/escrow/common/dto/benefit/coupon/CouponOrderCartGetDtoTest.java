package com.wemakeprice.escrow.common.dto.benefit.coupon;

import com.wemakeprice.escrow.common.Constants;
import com.wemakeprice.escrow.common.dto.order.coupon.OrderCouponPaymentPolicy;
import org.assertj.core.util.Lists;
import org.junit.Test;

import static org.assertj.core.api.Assertions.assertThat;

public class CouponOrderCartGetDtoTest {
    @Test
    public void testIsApplicable_WPAY() {
        CouponOrderCartGetDto cartCpn = new CouponOrderCartGetDto();
        cartCpn.setWpayYn(Constants.Y);

        OrderCouponPaymentPolicy orderCouponPaymentPolicy = new OrderCouponPaymentPolicy(Lists.newArrayList("WDPY"));

        assertThat(cartCpn.isApplicable(orderCouponPaymentPolicy)).isTrue();
    }

    @Test
    public void testIsApplicable_WPAY_NOT() {
        CouponOrderCartGetDto cartCpn = new CouponOrderCartGetDto();
        cartCpn.setWpayYn(Constants.Y);

        OrderCouponPaymentPolicy orderCouponPaymentPolicy = new OrderCouponPaymentPolicy(Lists.newArrayList("CARD"));

        assertThat(cartCpn.isApplicable(orderCouponPaymentPolicy)).isFalse();
    }

    @Test
    public void testIsApplicable_applyMethod() {
        CouponOrderCartGetDto cartCpn = new CouponOrderCartGetDto();
        cartCpn.setPaymentMethod("PAY");

        OrderCouponPaymentPolicy orderCouponPaymentPolicy = new OrderCouponPaymentPolicy(Lists.newArrayList("PAY"));

        assertThat(cartCpn.isApplicable(orderCouponPaymentPolicy)).isTrue();
    }

    @Test
    public void testIsApplicable_applyMethod_not() {
        CouponOrderCartGetDto cartCpn = new CouponOrderCartGetDto();
        cartCpn.setPaymentMethod("PAY1");

        OrderCouponPaymentPolicy orderCouponPaymentPolicy = new OrderCouponPaymentPolicy(Lists.newArrayList("PAY"));

        assertThat(cartCpn.isApplicable(orderCouponPaymentPolicy)).isFalse();
    }

    @Test
    public void testIsApplicable_all_apply() {
        CouponOrderCartGetDto cartCpn = new CouponOrderCartGetDto();
        cartCpn.setPaymentMethod("");

        OrderCouponPaymentPolicy orderCouponPaymentPolicy = new OrderCouponPaymentPolicy(Lists.newArrayList());

        assertThat(cartCpn.isApplicable(orderCouponPaymentPolicy)).isTrue();
    }

    @Test
    public void testGetValidDiffDay() {
        CouponOrderCartGetDto cartCpn = new CouponOrderCartGetDto();
        cartCpn.setValidDiffDay("3");

        assertThat(cartCpn.getValidDiffDay()).isEqualTo("3");
    }
}