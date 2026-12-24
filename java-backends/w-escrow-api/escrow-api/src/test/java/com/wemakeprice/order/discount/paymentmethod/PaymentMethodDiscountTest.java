package com.wemakeprice.order.discount.paymentmethod;

import com.wemakeprice.escrow.api.service.order.discount.paymentmethod.PaymentMethodDiscount;
import com.wemakeprice.escrow.api.service.order.discount.paymentmethod.PaymentMethodDto;
import com.wemakeprice.escrow.api.service.order.discount.paymentmethod.apply.DiscountAppliedCart;
import com.wemakeprice.escrow.api.service.order.discount.paymentmethod.apply.DiscountAppliedProduct;
import com.wemakeprice.escrow.api.service.order.discount.paymentmethod.apply.DiscountAppliedBundle;
import com.wemakeprice.order.adaptor.v1.ordersheet.discount.CouponDiscount;
import com.wemakeprice.order.adaptor.v1.ordersheet.discount.DirectDiscount;
import com.wemakeprice.order.adaptor.v1.ordersheet.discount.DiscountProduct;
import com.wemakeprice.order.adaptor.v1.ordersheet.discount.DiscountType;
import java.util.Arrays;
import java.util.List;
import org.junit.BeforeClass;
import org.junit.Test;

import static org.junit.Assert.*;
import static com.wemakeprice.order.discount.paymentmethod.PaymentMethodDiscountTestFactory.*;

public class PaymentMethodDiscountTest {

    private static PaymentMethodDiscount paymentMethodDiscount;
    private static PaymentMethodDiscount emptyPaymentMethodDiscount;

    @BeforeClass
    public static void init() {

        DiscountProduct discountProduct = DiscountProduct.builder()
            .prodNo(getProdNo())
            .salePrice(5000L)
            .salePriceQty(10L)
            .build();

        DirectDiscount directDiscount1 = discountBuilder(DiscountType.PRICE)
            .discountProduct(discountProduct)
            .discountPrice(500)
            .buildDirectDiscount();

        CouponDiscount couponProdBasic1 = discountBuilder(DiscountType.PRICE)
            .discountProduct(discountProduct)
            .discountPrice(1000)
            .validDate(10L)
            .paymentMethod(PAYMENT_METHOD_WPAY_SH)
            .buildCouponDiscount();

        CouponDiscount couponProdBasic2 = discountBuilder(DiscountType.RATE)
            .discountProduct(discountProduct)
            .discountRate(20)
            .paymentMethod(PAYMENT_METHOD_WPAY_SH)
            .buildCouponDiscount();

        CouponDiscount couponAdd = discountBuilder(DiscountType.PRICE)
            .discountProduct(discountProduct)
            .discountPrice(2000)
            .validDate(5L)
            .paymentMethod(PAYMENT_METHOD_WPAY_SH)
            .buildCouponDiscount();

        CouponDiscount couponShipping1 = discountBuilder(DiscountType.RATE)
            .shipFee(2500)
            .discountRate(100)
            .discountMax(3000)
            .paymentMethod(PAYMENT_METHOD_WPAY_SH)
            .buildCouponDiscount();

        CouponDiscount couponShipping2 = discountBuilder(DiscountType.PRICE)
            .shipFee(3000)
            .discountPrice(2500)
            .paymentMethod(PAYMENT_METHOD_WPAY_SH)
            .buildCouponDiscount();

        CouponDiscount cartCoupon = discountBuilder(DiscountType.RATE)
            .discountRate(10)
            .discountMax(10000)
            .validDate(1L)
            .paymentMethod(PAYMENT_METHOD_WPAY_SH)
            .buildCouponDiscount();

        PaymentMethodDto paymentMethod = PaymentMethodDto.create(couponProdBasic1);

        // 50000 - 5000 - 2000 = 43000
        DiscountAppliedProduct discountedProduct1 = DiscountAppliedProduct.create(discountProduct)
            .setDirectDiscount(directDiscount1)
            .setProdAddDiscount(couponAdd);

        // 50000 - 10000 = 40000
        DiscountAppliedProduct discountedProduct2 = DiscountAppliedProduct.create(discountProduct)
            .setProdBasicDiscount(couponProdBasic2);

        // 50000 - 2000 = 48000
        DiscountAppliedProduct discountedProduct3 = DiscountAppliedProduct.create(discountProduct)
            .setProdAddDiscount(couponAdd);

        List<DiscountAppliedProduct> discountedProdList = Arrays.asList(discountedProduct1, discountedProduct2, discountedProduct3);

        // 2500 - 2500 = 0
        DiscountAppliedBundle discountedShipping1 = DiscountAppliedBundle.create(getBundleKey(), couponShipping1);

        // 3000 - 2500 = 500
        DiscountAppliedBundle discountedShipping2 = DiscountAppliedBundle.create(getBundleKey(), couponShipping2);

        // 43000 + 40000 + 48000 = 131000
        long totalPrice = discountedProdList.stream()
            .mapToLong(discountedProduct -> discountedProduct.getTotalSalePrice() - discountedProduct.getTotalDiscountAmt())
            .sum();

        // 133000 - 10000 = 123000
        DiscountAppliedCart discountedCart = DiscountAppliedCart.create(cartCoupon, totalPrice);

        paymentMethodDiscount = PaymentMethodDiscount.create(paymentMethod, discountedProdList
            , Arrays.asList(discountedShipping1, discountedShipping2), discountedCart);

        emptyPaymentMethodDiscount = PaymentMethodDiscount.create(paymentMethod, null, null, null);
    }

    @Test
    public void testPaymentMethodDiscount() {

        assertEquals(PAYMENT_METHOD_WPAY_SH[0], paymentMethodDiscount.getPaymentMethod().getParentMethodCd());
        assertEquals(PAYMENT_METHOD_WPAY_SH[1], paymentMethodDiscount.getPaymentMethod().getPaymentMethodCd());
        assertEquals(PAYMENT_METHOD_WPAY_SH[2], paymentMethodDiscount.getPaymentMethod().getPaymentMethodNm());

        assertNotNull(paymentMethodDiscount.getCouponCart());

        // prod(5000 + 2000 + 10000 + 2000) + ship(2500 + 2500) + cart(10000)
        assertEquals(34000L, paymentMethodDiscount.getTotalDiscountAmt());
    }

    @Test
    public void testPaymentMethodDiscountNull() {

        assertNull(emptyPaymentMethodDiscount.getCouponCart());

        assertEquals(0L, emptyPaymentMethodDiscount.getTotalDiscountAmt());
    }
}
