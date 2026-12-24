package com.wemakeprice.escrow.api.service.order.discount.auto.apply;

import com.wemakeprice.escrow.api.service.order.discount.auto.AutoDiscountShipping;
import com.wemakeprice.escrow.api.service.order.discount.auto.ShippingCouponTestCase;
import com.wemakeprice.escrow.common.dto.order.coupon.OrderCouponBundle;
import org.junit.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

public class ShippingDiscountTest {

    @Test
    public void testDiscountType() {
        OrderCouponBundle orderCouponBundle = OrderCouponBundle.create(ShippingCouponTestCase.discountType());
        DiscountApplication discountApplication = new BySalesPrice();
        List<AutoDiscountShipping> autoDiscountShippings = discountApplication.createAutoDiscountBundles(orderCouponBundle);

        assertThat(autoDiscountShippings.size()).isEqualTo(2);

        long discountAmt = autoDiscountShippings.stream().mapToLong(AutoDiscountShipping::getTotalDiscountAmt).sum();
        assertThat(discountAmt).isEqualTo(2500);
    }

    @Test
    public void testPaymentCoupon() {
        OrderCouponBundle orderCouponBundle = OrderCouponBundle.create(ShippingCouponTestCase.paymentCoupon());
        DiscountApplication discountApplication = new BySalesPrice();
        List<AutoDiscountShipping> autoDiscountShippings = discountApplication.createAutoDiscountBundles(orderCouponBundle);

        assertThat(autoDiscountShippings.size()).isEqualTo(1);

        long discountAmt = autoDiscountShippings.stream().mapToLong(AutoDiscountShipping::getTotalDiscountAmt).sum();
        assertThat(discountAmt).isEqualTo(200);
    }

    @Test
    public void testBundle() {
        OrderCouponBundle orderCouponBundle = OrderCouponBundle.create(ShippingCouponTestCase.bundle());
        DiscountApplication discountApplication = new BySalesPrice();
        List<AutoDiscountShipping> autoDiscountShippings = discountApplication.createAutoDiscountBundles(orderCouponBundle);

        assertThat(autoDiscountShippings.size()).isEqualTo(1);

        long discountAmt = autoDiscountShippings.stream().mapToLong(AutoDiscountShipping::getTotalDiscountAmt).sum();
        assertThat(discountAmt).isEqualTo(1500);
    }

    @Test
    public void testBundle2() {
        OrderCouponBundle orderCouponBundle = OrderCouponBundle.create(ShippingCouponTestCase.bundle2());
        DiscountApplication discountApplication = new BySalesPrice();
        List<AutoDiscountShipping> autoDiscountShippings = discountApplication.createAutoDiscountBundles(orderCouponBundle);

        assertThat(autoDiscountShippings.size()).isEqualTo(2);

        long discountAmt = autoDiscountShippings.stream().mapToLong(AutoDiscountShipping::getTotalDiscountAmt).sum();
        assertThat(discountAmt).isEqualTo(2500);
    }

    @Test
    public void compositeTest() {
        OrderCouponBundle orderCouponBundle = OrderCouponBundle.create(ShippingCouponTestCase.composite());
        DiscountApplication discountApplication = new BySalesPrice();
        List<AutoDiscountShipping> autoDiscountShippings = discountApplication.createAutoDiscountBundles(orderCouponBundle);

        assertThat(autoDiscountShippings.size()).isEqualTo(3);

        long discountAmt = autoDiscountShippings.stream().mapToLong(AutoDiscountShipping::getTotalDiscountAmt).sum();
        assertThat(discountAmt).isEqualTo(3250);
    }


}
