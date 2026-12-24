package com.wemakeprice.order.discount.paymentmethod;

import com.wemakeprice.escrow.api.service.order.discount.paymentmethod.PaymentMethodCollector;
import com.wemakeprice.escrow.api.service.order.discount.paymentmethod.PaymentMethodDto;
import com.wemakeprice.order.adaptor.v1.ordersheet.discount.CouponDiscount;
import com.wemakeprice.order.adaptor.v1.ordersheet.discount.DirectDiscount;
import com.wemakeprice.order.adaptor.v1.ordersheet.discount.DiscountBundle;
import com.wemakeprice.order.adaptor.v1.ordersheet.discount.DiscountProduct;
import com.wemakeprice.order.product.ShipType;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import org.junit.Assert;
import org.junit.Test;

public class PaymentMethodCollectorTest {

    private final PaymentMethodCollector collector = new PaymentMethodCollector();

    @Test
    public void testPaymentMethodCollect() {

        List<DiscountBundle> discountBundles = getDiscountBundles();
        List<CouponDiscount> cartDiscounts = getCartDiscounts();

        Set<PaymentMethodDto> paymentMethods = collector.getPaymentMethodSet(discountBundles, cartDiscounts);
        Assert.assertEquals(3, paymentMethods.size());
    }

    private List<DiscountBundle> getDiscountBundles() {

        DirectDiscount directDiscount = DirectDiscount.builder().build();
        CouponDiscount couponDiscount1 = CouponDiscount.builder()
            .parentMethodCd("CARD")
            .paymentMethod("C001")
            .paymentMethodNm("TestCard1")
            .build();
        CouponDiscount couponDiscount2 = CouponDiscount.builder()
            .parentMethodCd("CARD")
            .paymentMethod("C002")
            .paymentMethodNm("TestCard2")
            .build();

        List<DiscountProduct> discountProducts1 = Collections.singletonList(
            DiscountProduct.builder()
                .couponProdBasicList(Arrays.asList(couponDiscount1, couponDiscount2))
                .build()
        );

        List<DiscountProduct> discountProducts2 = Collections.singletonList(
            DiscountProduct.builder()
                .directProdList(Collections.singletonList(directDiscount))
                .couponProdAddList(Arrays.asList(couponDiscount1, couponDiscount2))
                .build()
        );

        DiscountBundle discountBundle1 = DiscountBundle.builder()
            .discountProducts(discountProducts1)
            .couponShipList(Collections.singletonList(couponDiscount2))
            .build();

        DiscountBundle discountBundle2 = DiscountBundle.builder()
            .discountProducts(discountProducts2)
            .build();

        // 배송비 무료
        DiscountBundle discountBundle3 = DiscountBundle.builder()
            .shipType(ShipType.FREE.getCode())
            .couponShipList(Collections.singletonList(CouponDiscount.builder()
                .parentMethodCd("EASY")
                .paymentMethod("E002")
                .paymentMethodNm("TestEasy2")
                .build()))
            .build();

        return Arrays.asList(discountBundle1, discountBundle2, discountBundle3);
    }

    private List<CouponDiscount> getCartDiscounts() {

        CouponDiscount couponDiscount1 = CouponDiscount.builder().build();
        CouponDiscount couponDiscount2 = CouponDiscount.builder()
            .parentMethodCd("EASY")
            .paymentMethod("E001")
            .paymentMethodNm("TestEasy1")
            .build();
        CouponDiscount couponDiscount3 = CouponDiscount.builder()
            .parentMethodCd("CARD")
            .paymentMethod("C002")
            .paymentMethodNm("TestCard2")
            .build();

        return Arrays.asList(couponDiscount1, couponDiscount2, couponDiscount3);
    }
}
