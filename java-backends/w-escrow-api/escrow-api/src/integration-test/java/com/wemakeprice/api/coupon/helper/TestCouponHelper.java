package com.wemakeprice.api.coupon.helper;

import static org.assertj.core.api.Assertions.assertThat;

import com.wemakeprice.escrow.api.service.order.OrderCouponService;
import com.wemakeprice.escrow.common.dto.order.coupon.OrderCouponDiscountCheckParam;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Autowired;

public class TestCouponHelper {

    @Autowired
    private OrderCouponService orderCouponService;

    public String directPopUpCheck(CouponRequest couponRequest) throws Exception {
        OrderCouponDiscountCheckParam orderCouponDiscountCheckParam = new OrderCouponDiscountCheckParam();
        couponRequest.setProdCoupon(Optional.ofNullable(couponRequest.getProdCoupon()).orElse(CouponBuilder.builder()));
        couponRequest.setCardDiscount(Optional.ofNullable(couponRequest.getCardDiscount()).orElse(CouponBuilder.builder()));
        couponRequest.setCartCoupon(Optional.ofNullable(couponRequest.getCartCoupon()).orElse(CouponBuilder.builder()));
        couponRequest.setDiscount(Optional.ofNullable(couponRequest.getDiscount()).orElse(CouponBuilder.builder()));
        couponRequest.setShipCoupon(Optional.ofNullable(couponRequest.getShipCoupon()).orElse(CouponBuilder.builder()));

        orderCouponDiscountCheckParam.setMid(couponRequest.getMid());
        orderCouponDiscountCheckParam.setUserAgentType(couponRequest.getUserAgentType());
        orderCouponDiscountCheckParam.setAffiliateCd(couponRequest.getAffiliateCd());
        orderCouponDiscountCheckParam.setPlatform(couponRequest.getPlatform());
        orderCouponDiscountCheckParam.setProdCouponCheck(couponRequest.getProdCoupon().build());
        orderCouponDiscountCheckParam.setCardDiscountCheck(couponRequest.getCardDiscount().build());
        orderCouponDiscountCheckParam.setCartCouponCheck(couponRequest.getCartCoupon().build());
        orderCouponDiscountCheckParam.setDiscountCheck(couponRequest.getDiscount().build());
        orderCouponDiscountCheckParam.setShipCouponCheck(couponRequest.getShipCoupon().build());

        String result = orderCouponService.orderCouponPopupCheck(orderCouponDiscountCheckParam);

        assertThat(result).isNotEmpty();

        return result;
    }
}