package com.wemakeprice.api.coupon;

import static org.assertj.core.api.Assertions.assertThat;

import com.wemakeprice.api.order.AbstractIntegrationTest;
import com.wemakeprice.api.coupon.helper.CouponBuilder;
import com.wemakeprice.api.coupon.helper.CouponFixture;
import com.wemakeprice.api.coupon.helper.CouponRequest;
import com.wemakeprice.api.coupon.helper.TestCouponHelper;
import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;

public class Coupon_PopUp_IntegrationTest extends AbstractIntegrationTest {

    @Autowired
    private TestCouponHelper couponHelper;

    @Test
    public void 상품_기본할인_쿠폰유효성() throws Exception {
        // given
        CouponBuilder baseProdCoupon = CouponFixture.baseProdCoupon();
        CouponRequest couponRequest =  CouponRequest.builder()
                                            .prodCoupon(baseProdCoupon).build();

        // when
        String result = couponHelper.directPopUpCheck(couponRequest);

        // then
        assertThat(result).isEqualTo("Y");
    }

    @Test
    public void 상품_추가할인_쿠폰유효성() throws Exception {
        // given
        CouponBuilder addProdCoupon = CouponFixture.addProdCoupon();
        CouponRequest couponRequest =  CouponRequest.builder()
                                            .prodCoupon(addProdCoupon).build();

        // when
        String result = couponHelper.directPopUpCheck(couponRequest);

        // then
        assertThat(result).isEqualTo("Y");
    }

    @Test
    public void 배송비_쿠폰유효성() throws Exception {
        // given
        CouponBuilder shipCoupon = CouponFixture.shipCoupon();
        CouponRequest couponRequest =  CouponRequest.builder()
                                            .shipCoupon(shipCoupon).build();

        // when
        String result = couponHelper.directPopUpCheck(couponRequest);

        // then
        assertThat(result).isEqualTo("Y");
    }

    @Test
    public void 상품_즉시할인_쿠폰유효성() throws Exception {
        // given
        CouponBuilder discountProdCoupon = CouponFixture.discountProdCoupon();
        CouponRequest couponRequest =  CouponRequest.builder()
                                            .discount(discountProdCoupon).build();

        // when
        String result = couponHelper.directPopUpCheck(couponRequest);

        // then
        assertThat(result).isEqualTo("Y");
    }

    @Test
    public void 제휴할인_쿠폰유효성() throws Exception {
        // given
        CouponBuilder affiliateCoupon = CouponFixture.affiliateCoupon();
        CouponRequest couponRequest =  CouponRequest.builder()
                                            .affiliateCd(1000034L)
                                            .discount(affiliateCoupon).build();

        // when
        String result = couponHelper.directPopUpCheck(couponRequest);

        // then
        assertThat(result).isEqualTo("Y");
    }

    @Test
    public void 제휴할인_배송비쿠폰_동시사용_유효성() throws Exception {
        // given
        CouponBuilder affiliateCoupon = CouponFixture.affiliateCoupon();
        CouponBuilder shipCoupon = CouponFixture.shipCoupon();
        CouponRequest couponRequest =  CouponRequest.builder()
                                            .affiliateCd(1000034L)
                                            .discount(affiliateCoupon)
                                            .shipCoupon(shipCoupon).build();

        // when
        String result = couponHelper.directPopUpCheck(couponRequest);

        // then
        assertThat(result).isEqualTo("Y");
    }
}
