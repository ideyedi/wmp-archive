package com.wemakeprice.order.discount.paymentmethod;

import com.wemakeprice.escrow.api.service.order.discount.paymentmethod.PaymentMethodDiscount;
import com.wemakeprice.escrow.api.service.order.discount.paymentmethod.PaymentMethodDto;
import com.wemakeprice.escrow.api.service.order.discount.paymentmethod.WPayCardMerger;
import com.wemakeprice.escrow.api.service.order.discount.paymentmethod.apply.DiscountAppliedProduct;
import com.wemakeprice.order.adaptor.v1.ordersheet.discount.CouponDiscount;
import com.wemakeprice.order.adaptor.v1.ordersheet.discount.DiscountProduct;
import com.wemakeprice.order.adaptor.v1.ordersheet.discount.DiscountType;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import org.junit.BeforeClass;
import org.junit.Test;

import static org.junit.Assert.*;
import static com.wemakeprice.order.discount.paymentmethod.PaymentMethodDiscountTestFactory.*;

public class WPayCardMergerTest {

    private static List<PaymentMethodDiscount> paymentMethodDiscounts;

    private final WPayCardMerger collator = new WPayCardMerger();

    @BeforeClass
    public static void init() {

        DiscountProduct discountProduct = DiscountProduct.builder()
            .prodNo(getProdNo())
            .salePrice(100000L)
            .salePriceQty(1L)
            .build();

        CouponDiscount couponDiscount1 = discountBuilder(DiscountType.PRICE)
            .discountProduct(discountProduct)
            .discountPrice(5000)
            .paymentMethod(PAYMENT_METHOD_TEST)
            .buildCouponDiscount();

        CouponDiscount couponDiscount2 = discountBuilder(DiscountType.PRICE)
            .discountProduct(discountProduct)
            .discountPrice(1300)
            .paymentMethod(PAYMENT_METHOD_HN)
            .buildCouponDiscount();

        CouponDiscount couponDiscount3 = discountBuilder(DiscountType.PRICE)
            .discountProduct(discountProduct)
            .discountPrice(2000)
            .paymentMethod(PAYMENT_METHOD_WPAY_LO)
            .wpayYn("Y")
            .buildCouponDiscount();

        CouponDiscount couponDiscount4 = discountBuilder(DiscountType.PRICE)
            .discountProduct(discountProduct)
            .discountPrice(800)
            .paymentMethod(PAYMENT_METHOD_LO)
            .buildCouponDiscount();

        CouponDiscount couponDiscount5 = discountBuilder(DiscountType.PRICE)
            .discountProduct(discountProduct)
            .discountPrice(2500)
            .paymentMethod(PAYMENT_METHOD_NPAY)
            .buildCouponDiscount();

        CouponDiscount couponDiscount6 = discountBuilder(DiscountType.PRICE)
            .discountProduct(discountProduct)
            .discountPrice(500)
            .paymentMethod(PAYMENT_METHOD_WPAY_KM)
            .buildCouponDiscount();

        CouponDiscount couponDiscount7 = discountBuilder(DiscountType.PRICE)
            .discountProduct(discountProduct)
            .discountPrice(1100)
            .paymentMethod(PAYMENT_METHOD_KM)
            .buildCouponDiscount();

        CouponDiscount couponDiscount8 = discountBuilder(DiscountType.PRICE)
            .discountProduct(discountProduct)
            .discountPrice(1000)
            .paymentMethod(PAYMENT_METHOD_SH)
            .buildCouponDiscount();

        CouponDiscount couponDiscount9 = discountBuilder(DiscountType.PRICE)
            .discountProduct(discountProduct)
            .discountPrice(1500)
            .paymentMethod(PAYMENT_METHOD_WPAY_LO)
            .buildCouponDiscount();

        DiscountAppliedProduct discountedProduct1 = DiscountAppliedProduct.create(discountProduct)
            .setProdBasicDiscount(couponDiscount1);

        DiscountAppliedProduct discountedProduct2 = DiscountAppliedProduct.create(discountProduct)
            .setProdBasicDiscount(couponDiscount2);

        DiscountAppliedProduct discountedProduct3 = DiscountAppliedProduct.create(discountProduct)
            .setProdBasicDiscount(couponDiscount3);

        DiscountAppliedProduct discountedProduct4 = DiscountAppliedProduct.create(discountProduct)
            .setProdBasicDiscount(couponDiscount4);

        DiscountAppliedProduct discountedProduct5 = DiscountAppliedProduct.create(discountProduct)
            .setProdBasicDiscount(couponDiscount5);

        DiscountAppliedProduct discountedProduct6 = DiscountAppliedProduct.create(discountProduct)
            .setProdBasicDiscount(couponDiscount6);

        DiscountAppliedProduct discountedProduct7 = DiscountAppliedProduct.create(discountProduct)
            .setProdBasicDiscount(couponDiscount7);

        DiscountAppliedProduct discountedProduct8 = DiscountAppliedProduct.create(discountProduct)
            .setProdBasicDiscount(couponDiscount8);

        DiscountAppliedProduct discountedProduct9 = DiscountAppliedProduct.create(discountProduct)
            .setProdBasicDiscount(couponDiscount9);

        PaymentMethodDiscount paymentMethodDiscount1 = PaymentMethodDiscount.create(PaymentMethodDto.create(couponDiscount1)
            , Collections.singletonList(discountedProduct1), null, null);

        PaymentMethodDiscount paymentMethodDiscount2 = PaymentMethodDiscount.create(PaymentMethodDto.create(couponDiscount2)
            , Collections.singletonList(discountedProduct2), null, null);

        PaymentMethodDiscount paymentMethodDiscount3 = PaymentMethodDiscount.create(PaymentMethodDto.create(couponDiscount3)
            , Collections.singletonList(discountedProduct3), null, null);

        PaymentMethodDiscount paymentMethodDiscount4 = PaymentMethodDiscount.create(PaymentMethodDto.create(couponDiscount4)
            , Collections.singletonList(discountedProduct4), null, null);

        PaymentMethodDiscount paymentMethodDiscount5 = PaymentMethodDiscount.create(PaymentMethodDto.create(couponDiscount5)
            , Collections.singletonList(discountedProduct5), null, null);

        PaymentMethodDiscount paymentMethodDiscount6 = PaymentMethodDiscount.create(PaymentMethodDto.create(couponDiscount6)
            , Collections.singletonList(discountedProduct6), null, null);

        PaymentMethodDiscount paymentMethodDiscount7 = PaymentMethodDiscount.create(PaymentMethodDto.create(couponDiscount7)
            , Collections.singletonList(discountedProduct7), null, null);

        PaymentMethodDiscount paymentMethodDiscount8 = PaymentMethodDiscount.create(PaymentMethodDto.create(couponDiscount8)
            , Collections.singletonList(discountedProduct8), null, null);

        PaymentMethodDiscount paymentMethodDiscount9 = PaymentMethodDiscount.create(PaymentMethodDto.create(couponDiscount9)
            , Collections.singletonList(discountedProduct9), null, null);

        paymentMethodDiscounts = Arrays.asList(paymentMethodDiscount1, paymentMethodDiscount2, paymentMethodDiscount3
            , paymentMethodDiscount4, paymentMethodDiscount5, paymentMethodDiscount6, paymentMethodDiscount7
            , paymentMethodDiscount8, paymentMethodDiscount9);
    }

    @Test
    public void testMerge() {

        List<PaymentMethodDiscount> merged = collator.merge(paymentMethodDiscounts);

        assertEquals(8, merged.size());

        assertTrue(merged.stream().anyMatch(discount
            -> PAYMENT_METHOD_WPAY_LO[1].equals(discount.getPaymentMethod().getPaymentMethodCd())
                && "Y".equals(discount.getPaymentMethod().getWpayYn())));
        assertTrue(merged.stream().noneMatch(discount
            -> PAYMENT_METHOD_WPAY_LO[1].equals(discount.getPaymentMethod().getPaymentMethodCd())
                && !"Y".equals(discount.getPaymentMethod().getWpayYn())));
        assertTrue(merged.stream().anyMatch(discount -> PAYMENT_METHOD_LO[1].equals(discount.getPaymentMethod().getPaymentMethodCd())));

        assertTrue(merged.stream().anyMatch(discount -> PAYMENT_METHOD_KM[1].equals(discount.getPaymentMethod().getPaymentMethodCd())));
        assertTrue(merged.stream().anyMatch(discount -> PAYMENT_METHOD_WPAY_KM[1].equals(discount.getPaymentMethod().getPaymentMethodCd())));
    }
}
