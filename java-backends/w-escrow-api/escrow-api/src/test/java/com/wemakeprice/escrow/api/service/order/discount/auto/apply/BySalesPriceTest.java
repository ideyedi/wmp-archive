package com.wemakeprice.escrow.api.service.order.discount.auto.apply;

import com.wemakeprice.escrow.api.service.order.discount.auto.AutoDiscountProduct;
import com.wemakeprice.escrow.api.service.order.discount.auto.OrderCouponTestCase;
import com.wemakeprice.escrow.common.dto.order.coupon.OrderCoupon;
import org.junit.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

public class BySalesPriceTest {

    @Test
    public void discountApplicationBySalesPrice() {
        List<OrderCoupon> orderCoupons = OrderCouponTestCase.directAndCoupon2Prods();
        DiscountApplication discountApplication = new BySalesPrice();
        List<AutoDiscountProduct> discountCases = discountApplication.createAutoDiscountProducts(orderCoupons);

        assertThat(discountCases.stream().mapToLong(AutoDiscountProduct::getTotalDiscountAmt).sum()).isEqualTo(1000);
    }

    @Test
    public void discountApplicationBySalesPrice_10Coupons4Prods() {
        List<OrderCoupon> orderCoupons = OrderCouponTestCase.directAnd10Coupons4Prods();
        DiscountApplication discountApplication = new BySalesPrice();
        List<AutoDiscountProduct> discountCases = discountApplication.createAutoDiscountProducts(orderCoupons);

        assertThat(discountCases.stream().mapToLong(AutoDiscountProduct::getTotalDiscountAmt).sum()).isEqualTo(4300L);
    }

    @Test
    public void testCase_1Coupon2Prods() {
        List<OrderCoupon> orderCoupons = OrderCouponTestCase.rateCoupon_1Coupon_2Prods();
        DiscountApplication discountApplication = new BySalesPrice();
        List<AutoDiscountProduct> discountCases = discountApplication.createAutoDiscountProducts(orderCoupons);

        assertThat(discountCases.stream().mapToLong(AutoDiscountProduct::getTotalDiscountAmt).sum()).isEqualTo(5000L);
    }

    @Test
    public void testCase_DirectAndCouponDiscount_SameCase() {
        List<OrderCoupon> orderCoupons = OrderCouponTestCase.directAndCouponDiscountSamePrice();
        DiscountApplication discountApplication = new BySalesPrice();
        List<AutoDiscountProduct> discountCases = discountApplication.createAutoDiscountProducts(orderCoupons);

        assertThat(discountCases.stream().mapToLong(AutoDiscountProduct::getTotalDiscountAmt).sum()).isEqualTo(1000L);
    }

    @Test
    public void testCase_PartnerDirectAndCouponDiscount_SameCase() {
        List<OrderCoupon> orderCoupons = OrderCouponTestCase.partnerDirectAndCouponDiscountSamePrice();
        DiscountApplication discountApplication = new BySalesPrice();
        List<AutoDiscountProduct> discountCases = discountApplication.createAutoDiscountProducts(orderCoupons);

        assertThat(discountCases.stream().mapToLong(AutoDiscountProduct::getTotalDiscountAmt).sum()).isEqualTo(2000L);
    }

    @Test
    public void testCase_PartnerDirectAndCouponDiscount_priority() {
        List<OrderCoupon> orderCoupons = OrderCouponTestCase.partnerDirectAndCouponDiscount_2prod();
        DiscountApplication discountApplication = new BySalesPrice();
        List<AutoDiscountProduct> discountCases = discountApplication.createAutoDiscountProducts(orderCoupons);

        assertThat(discountCases.stream().mapToLong(AutoDiscountProduct::getTotalDiscountAmt).sum()).isEqualTo(20500L);
    }

}