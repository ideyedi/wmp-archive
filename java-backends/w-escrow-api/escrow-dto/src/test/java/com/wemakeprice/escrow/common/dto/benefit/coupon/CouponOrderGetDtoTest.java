package com.wemakeprice.escrow.common.dto.benefit.coupon;


import com.wemakeprice.escrow.common.dto.order.coupon.OrderCouponPaymentPolicy;
import com.wemakeprice.order.user.UserClassifyType;
import org.junit.Test;

import java.util.Arrays;

import static com.wemakeprice.escrow.common.dto.payment.EasyPaymentMethodCd.WDPY;
import static org.assertj.core.api.Assertions.assertThat;

public class CouponOrderGetDtoTest {

    @Test
    public void 일반() {

        OrderCouponPaymentPolicy orderCouponPaymentPolicy = new OrderCouponPaymentPolicy();

        CouponOrderGetDto couponOrderGetDto = new CouponOrderGetDto();

        boolean response = couponOrderGetDto.isApplicable(orderCouponPaymentPolicy);

        assertThat(response).isTrue();
    }

    @Test
    public void 신용카드_위메프전용쿠폰_결제수단_없는경우() {

        OrderCouponPaymentPolicy orderCouponPaymentPolicy = new OrderCouponPaymentPolicy();

        CouponOrderGetDto couponOrderGetDto = new CouponOrderGetDto();
        couponOrderGetDto.setWpayYn("Y");

        boolean response = couponOrderGetDto.isApplicable(orderCouponPaymentPolicy);

        assertThat(response).isFalse();
    }

    @Test
    public void 신용카드_위메프전용쿠폰_결제수단_있는경우() {

        OrderCouponPaymentPolicy orderCouponPaymentPolicy = new OrderCouponPaymentPolicy(Arrays.asList(WDPY.getCode()));

        CouponOrderGetDto couponOrderGetDto = new CouponOrderGetDto();
        couponOrderGetDto.setWpayYn("Y");

        boolean response = couponOrderGetDto.isApplicable(orderCouponPaymentPolicy);

        assertThat(response).isTrue();
    }

    @Test
    public void 간편결제_위메프전용쿠폰_결제수단있음_일반회원_인경우() {

        OrderCouponPaymentPolicy orderCouponPaymentPolicy = new OrderCouponPaymentPolicy(Arrays.asList(WDPY.getCode()));

        orderCouponPaymentPolicy.setUserClassifyType(UserClassifyType.NORMAL);
        CouponOrderGetDto couponOrderGetDto = new CouponOrderGetDto();
        couponOrderGetDto.setPaymentMethod(WDPY.getCode());

        boolean response = couponOrderGetDto.isApplicable(orderCouponPaymentPolicy);

        assertThat(response).isTrue();
    }

    @Test
    public void 간편결제_위메프전용쿠폰_결제수단없음_일반회원_인경우() {

        OrderCouponPaymentPolicy orderCouponPaymentPolicy = new OrderCouponPaymentPolicy();

        orderCouponPaymentPolicy.setUserClassifyType(UserClassifyType.NORMAL);
        CouponOrderGetDto couponOrderGetDto = new CouponOrderGetDto();
        couponOrderGetDto.setPaymentMethod(WDPY.getCode());

        boolean response = couponOrderGetDto.isApplicable(orderCouponPaymentPolicy);

        assertThat(response).isFalse();
    }

    @Test
    public void 간편결제_위메프전용쿠폰_사업자_인경우() {

        OrderCouponPaymentPolicy orderCouponPaymentPolicy = new OrderCouponPaymentPolicy(Arrays.asList(WDPY.getCode()));
        orderCouponPaymentPolicy.setUserClassifyType(UserClassifyType.SELLER);

        CouponOrderGetDto couponOrderGetDto = new CouponOrderGetDto();
        couponOrderGetDto.setPaymentMethod(WDPY.getCode());

        boolean response = couponOrderGetDto.isApplicable(orderCouponPaymentPolicy);

        assertThat(response).isFalse();
    }

    @Test
    public void 간편결제_위메프전용쿠폰_결제수단없음_사업자_인경우() {

        OrderCouponPaymentPolicy orderCouponPaymentPolicy = new OrderCouponPaymentPolicy();
        orderCouponPaymentPolicy.setUserClassifyType(UserClassifyType.SELLER);

        CouponOrderGetDto couponOrderGetDto = new CouponOrderGetDto();
        couponOrderGetDto.setPaymentMethod(WDPY.getCode());

        boolean response = couponOrderGetDto.isApplicable(orderCouponPaymentPolicy);

        assertThat(response).isFalse();
    }

    @Test
    public void 간편결제_위메프전용쿠폰_사용자분류_없는경우() {

        OrderCouponPaymentPolicy orderCouponPaymentPolicy = new OrderCouponPaymentPolicy(Arrays.asList("W100"));

        CouponOrderGetDto couponOrderGetDto = new CouponOrderGetDto();
        couponOrderGetDto.setPaymentMethod(WDPY.getCode());

        boolean response = couponOrderGetDto.isApplicable(orderCouponPaymentPolicy);

        assertThat(response).isFalse();
    }
}