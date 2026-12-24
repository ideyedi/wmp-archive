package com.wemakeprice.order.api.v1.ordersheet.discount;

import com.wemakeprice.escrow.common.dto.order.coupon.OrderCoupon;
import com.wemakeprice.escrow.common.dto.order.coupon.OrderCouponBundle;
import com.wemakeprice.order.adaptor.v1.ordersheet.discount.DiscountBundle;
import org.assertj.core.util.Lists;
import org.junit.Test;

import java.util.List;

import static com.wemakeprice.escrow.common.dto.order.coupon.OrderCouponBuilder.anOrderCoupon;
import static org.assertj.core.api.Assertions.assertThat;

public class DiscountBundleConverterTest {

    @Test
    public void discountBundleConverterTest_bundleAndSingle() {

        List<OrderCoupon> target = Lists.newArrayList(
                anOrderCoupon().shipPolicyNo("10").bundle().prodNo(100).build(),
                anOrderCoupon().shipPolicyNo("10").bundle().prodNo(110).build(),
                anOrderCoupon().shipPolicyNo("10").prodNo(120).build(),
                anOrderCoupon().shipPolicyNo("20").prodNo(200).build(),
                anOrderCoupon().shipPolicyNo("20").prodNo(210).build(),
                anOrderCoupon().shipPolicyNo("30").prodNo(300).build()
        );

        OrderCouponBundle result = OrderCouponBundle.create(target);

        List<DiscountBundle> discountBundles = DiscountBundleConverter.from(result);
        assertThat(discountBundles.size()).isEqualTo(5);

    }

    @Test
    public void discountBundleConverterTest_bundle() {

        List<OrderCoupon> target = Lists.newArrayList(
                anOrderCoupon().shipPolicyNo("10").bundle().prodNo(100).build(),
                anOrderCoupon().shipPolicyNo("10").bundle().prodNo(110).build(),
                anOrderCoupon().shipPolicyNo("10").bundle().prodNo(120).build(),
                anOrderCoupon().shipPolicyNo("20").bundle().prodNo(200).build(),
                anOrderCoupon().shipPolicyNo("20").bundle().prodNo(210).build(),
                anOrderCoupon().shipPolicyNo("30").bundle().prodNo(300).build()
        );

        OrderCouponBundle result = OrderCouponBundle.create(target);

        List<DiscountBundle> discountBundles = DiscountBundleConverter.from(result);
        assertThat(discountBundles.size()).isEqualTo(3);

    }

    @Test
    public void discountBundleConverterTest_single() {

        List<OrderCoupon> target = Lists.newArrayList(
                anOrderCoupon().shipPolicyNo("10").prodNo(100).build(),
                anOrderCoupon().shipPolicyNo("10").prodNo(110).build(),
                anOrderCoupon().shipPolicyNo("10").prodNo(120).build(),
                anOrderCoupon().shipPolicyNo("20").prodNo(200).build(),
                anOrderCoupon().shipPolicyNo("20").prodNo(210).build(),
                anOrderCoupon().shipPolicyNo("30").prodNo(300).build()
        );

        OrderCouponBundle result = OrderCouponBundle.create(target);

        List<DiscountBundle> discountBundles = DiscountBundleConverter.from(result);
        assertThat(discountBundles.size()).isEqualTo(6);

    }

}