package com.wemakeprice.order.discount.paymentmethod.apply;

import static org.junit.Assert.*;

import com.wemakeprice.escrow.api.service.order.discount.paymentmethod.apply.DiscountAppliedCart;
import com.wemakeprice.order.adaptor.v1.ordersheet.discount.CouponDiscount;
import com.wemakeprice.order.adaptor.v1.ordersheet.discount.DiscountType;
import org.junit.BeforeClass;
import org.junit.Test;

public class DiscountAppliedCartTest {

    private static DiscountAppliedCart cart1;
    private static DiscountAppliedCart cart2;
    private static DiscountAppliedCart cart3;

    @BeforeClass
    public static void init() {

        CouponDiscount cartCoupon1 = CouponDiscount.builder()
            .discountType(DiscountType.PRICE)
            .discountPrice(1000)
            .build();
        cartCoupon1.setCouponNo(3);

        CouponDiscount cartCoupon2 = CouponDiscount.builder()
            .discountType(DiscountType.RATE)
            .discountRate(15)
            .discountMax(3000)
            .build();
        cartCoupon2.setCouponNo(4);

        cart1 = DiscountAppliedCart.create(cartCoupon1, 30000L);
        cart2 = DiscountAppliedCart.create(cartCoupon2, 10000L);
        cart3 = DiscountAppliedCart.create(cartCoupon2, 30000L);
    }

    @Test
    public void testTotalDiscountAmt() {

        assertEquals(1000, cart1.getTotalDiscountAmt());
        assertEquals(1500, cart2.getTotalDiscountAmt());
        assertEquals(3000, cart3.getTotalDiscountAmt());
    }
}
