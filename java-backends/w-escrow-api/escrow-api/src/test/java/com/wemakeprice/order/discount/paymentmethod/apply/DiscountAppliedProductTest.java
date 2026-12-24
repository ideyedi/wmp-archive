package com.wemakeprice.order.discount.paymentmethod.apply;

import com.wemakeprice.escrow.api.service.order.discount.paymentmethod.apply.DiscountAppliedProduct;
import com.wemakeprice.order.adaptor.v1.ordersheet.discount.CouponDiscount;
import com.wemakeprice.order.adaptor.v1.ordersheet.discount.DirectDiscount;
import com.wemakeprice.order.adaptor.v1.ordersheet.discount.DiscountOpt;
import com.wemakeprice.order.adaptor.v1.ordersheet.discount.DiscountProduct;
import com.wemakeprice.order.adaptor.v1.ordersheet.discount.DiscountType;
import java.util.Arrays;
import java.util.Collections;
import org.junit.BeforeClass;
import org.junit.Test;

import static com.wemakeprice.order.discount.paymentmethod.PaymentMethodDiscountTestFactory.*;
import static org.junit.Assert.*;
import static org.assertj.core.api.Assertions.*;

public class DiscountAppliedProductTest {

    private static DiscountAppliedProduct product1;
    private static DiscountAppliedProduct product2;
    private static DiscountAppliedProduct product3;

    @BeforeClass
    public static void init() {

        DiscountOpt opt1 = DiscountOpt.create(1L, 1L, 10000L);
        DiscountOpt opt2 = DiscountOpt.create(2L, 5L, 3000L);
        DiscountOpt opt3 = DiscountOpt.create(3L, 3L, 5000L);

        // discountProduct
        DiscountProduct discountProduct1 = DiscountProduct.builder()
            .prodNo(getProdNo())
            .salePrice(10000L)
            .salePriceQty(3L)
            .build();

        DiscountProduct discountProduct2 = DiscountProduct.builder()
            .prodNo(getProdNo())
            .discountOptList(Collections.singletonList(opt3))
            .build();

        DiscountProduct discountProduct3 = DiscountProduct.builder()
            .prodNo(getProdNo())
            .discountOptList(Arrays.asList(opt1, opt2))
            .build();

        // directDiscount
        DirectDiscount directDiscount1 = discountBuilder(DiscountType.PRICE)
            .discountProduct(discountProduct1)
            .discountPrice(1000)
            .buildDirectDiscount();

        DirectDiscount directDiscount2 = discountBuilder(DiscountType.PRICE)
            .discountProduct(discountProduct2)
            .discountPrice(1000)
            .buildDirectDiscount();

        CouponDiscount couponProdBasicDiscount2 = discountBuilder(DiscountType.RATE)
            .discountProduct(discountProduct2)
            .discountRate(15)
            .discountMax(10000)
            .validDate(30L)
            .buildCouponDiscount();

        CouponDiscount couponProdBasicDiscount3 = discountBuilder(DiscountType.PRICE)
            .discountProduct(discountProduct3)
            .discountPrice(3000)
            .validDate(30L)
            .buildCouponDiscount();

        CouponDiscount couponProdAddDiscount1 = discountBuilder(DiscountType.PRICE)
            .discountProduct(discountProduct1)
            .discountPrice(500)
            .validDate(30L)
            .buildCouponDiscount();

        CouponDiscount couponProdAddDiscount2 = discountBuilder(DiscountType.PRICE)
            .discountProduct(discountProduct2)
            .discountPrice(500)
            .validDate(30L)
            .buildCouponDiscount();

        CouponDiscount couponProdAddDiscount3 = discountBuilder(DiscountType.PRICE)
            .discountProduct(discountProduct3)
            .discountPrice(500)
            .validDate(30L)
            .buildCouponDiscount();


        // 즉시 할인, 추가 쿠폰 상품, 옵션 X
        product1 = DiscountAppliedProduct.create(discountProduct1)
            .setDirectDiscount(directDiscount1) // 1000 * 3
            .setProdAddDiscount(couponProdAddDiscount1); // 500

        // 즉시 할인, 정률/추가 쿠폰 상품, 옵션 O
        product2 = DiscountAppliedProduct.create(discountProduct2)
            .setDirectDiscount(directDiscount2) // 1000 * 3
            .setProdBasicDiscount(couponProdBasicDiscount2) // 2250
            .setProdAddDiscount(couponProdAddDiscount2); // 500

        // 정액/추가 쿠폰 상품, 옵션 O
        product3 = DiscountAppliedProduct.create(discountProduct3)
            .setProdBasicDiscount(couponProdBasicDiscount3) // 3000
            .setProdAddDiscount(couponProdAddDiscount3); // 500
    }

    @Test
    public void testApplyPriority() {
        assertEquals(3501, product1.getApplyPriority());
        assertEquals(5751, product2.getApplyPriority());
        assertEquals(3500, product3.getApplyPriority());
    }

    @Test
    public void testValidSecond() {
        assertTrue(product2.getValidSecond() > 0L);
        assertThat(product1.getValidSecond()).isBetween(0L, product2.getValidSecond());
        assertThat(product3.getValidSecond()).isBetween(0L, product2.getValidSecond());
    }

    @Test
    public void testCouponNoPriority() {
        assertTrue(product1.getCouponNoPriority() > 0);
        assertTrue(product2.getCouponNoPriority() > 0);
        assertTrue(product3.getCouponNoPriority() > 0);
    }

    @Test
    public void testTotalDiscountAmt() {
        assertEquals(3500, product1.getTotalDiscountAmt());
        assertEquals(5750, product2.getTotalDiscountAmt());
        assertEquals(3500, product3.getTotalDiscountAmt());
    }

    @Test
    public void testTotalSalePrice() {
        assertEquals(30000, product1.getTotalSalePrice());
        assertEquals(15000, product2.getTotalSalePrice());
        assertEquals(25000, product3.getTotalSalePrice());
    }
}
