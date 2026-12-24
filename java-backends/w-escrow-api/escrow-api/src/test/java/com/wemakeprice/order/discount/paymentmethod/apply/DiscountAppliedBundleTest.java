package com.wemakeprice.order.discount.paymentmethod.apply;

import com.wemakeprice.escrow.api.service.order.discount.paymentmethod.apply.DiscountAppliedBundle;
import com.wemakeprice.order.adaptor.v1.ordersheet.discount.CouponDiscount;
import com.wemakeprice.order.adaptor.v1.ordersheet.discount.DiscountType;
import org.junit.BeforeClass;
import org.junit.Test;

import static org.junit.Assert.*;

import static com.wemakeprice.order.discount.paymentmethod.PaymentMethodDiscountTestFactory.*;

public class DiscountAppliedBundleTest {

    private static DiscountAppliedBundle shipping1;
    private static DiscountAppliedBundle shipping2;
    private static DiscountAppliedBundle shipping3;
    private static DiscountAppliedBundle shipping4;

    @BeforeClass
    public static void init() {

        CouponDiscount shippingCoupon1 = discountBuilder(DiscountType.PRICE)
            .shipFee(3000)
            .discountPrice(1000)
            .buildCouponDiscount();

        CouponDiscount shippingCoupon2 = discountBuilder(DiscountType.PRICE)
            .shipFee(700)
            .discountPrice(1000)
            .buildCouponDiscount();

        CouponDiscount shippingCoupon3 = discountBuilder(DiscountType.RATE)
            .shipFee(3000)
            .discountRate(15)
            .discountMax(2500)
            .buildCouponDiscount();

        CouponDiscount shippingCoupon4 = discountBuilder(DiscountType.RATE)
            .shipFee(30000)
            .discountRate(15)
            .discountMax(2500)
            .buildCouponDiscount();

        int bundleKey = 0;
        shipping1 = DiscountAppliedBundle.create(bundleKey++, shippingCoupon1);
        shipping2 = DiscountAppliedBundle.create(bundleKey++, shippingCoupon2);
        shipping3 = DiscountAppliedBundle.create(bundleKey++, shippingCoupon3);
        shipping4 = DiscountAppliedBundle.create(bundleKey, shippingCoupon4);
    }

    @Test
    public void testTotalDiscountAmt() {
        assertEquals(1000, shipping1.getTotalDiscountAmt());
        assertEquals(0, shipping2.getTotalDiscountAmt());
        assertEquals(450, shipping3.getTotalDiscountAmt());
        assertEquals(2500, shipping4.getTotalDiscountAmt());
    }
}
