package com.wemakeprice.order.discount.paymentmethod.apply;

import com.wemakeprice.escrow.api.service.order.discount.paymentmethod.apply.CouponDiscountContext;
import com.wemakeprice.order.adaptor.v1.ordersheet.discount.CouponDiscount;
import org.junit.Assert;
import org.junit.Test;

public class CouponDiscountContextTest {

    @Test
    public void testCouponDiscountContext() {
        CouponDiscountContext context = new CouponDiscountContext();

        CouponDiscount coupon1 = CouponDiscount.builder().build();
        coupon1.setIssueNo(1111);

        CouponDiscount coupon2 = CouponDiscount.builder().build();
        coupon2.setIssueNo(2222);

        CouponDiscount coupon3 = CouponDiscount.builder().build();
        coupon3.setIssueNo(3333);

        context.useCoupon(coupon1);
        context.useCoupon(coupon2);

        Assert.assertFalse(context.isNotUse(coupon1));
        Assert.assertFalse(context.isNotUse(coupon2));
        Assert.assertTrue(context.isNotUse(coupon3));
    }
}
