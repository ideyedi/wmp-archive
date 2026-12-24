package com.wemakeprice.order.discount.paymentmethod.apply;

import com.wemakeprice.escrow.api.service.order.discount.paymentmethod.PaymentMethodDto;
import com.wemakeprice.escrow.api.service.order.discount.paymentmethod.apply.CouponDiscountApplier;
import com.wemakeprice.escrow.api.service.order.discount.paymentmethod.apply.CouponDiscountContext;
import com.wemakeprice.escrow.api.service.order.discount.paymentmethod.apply.DirectDiscountApplier;
import com.wemakeprice.escrow.api.service.order.discount.paymentmethod.apply.DiscountAppliedProduct;
import com.wemakeprice.escrow.api.service.order.discount.paymentmethod.apply.PartnerDirectDiscountApplier;
import com.wemakeprice.escrow.common.dto.benefit.ProdDiscountProvider;
import com.wemakeprice.order.adaptor.v1.ordersheet.discount.CouponDiscount;
import com.wemakeprice.order.adaptor.v1.ordersheet.discount.DirectDiscount;
import com.wemakeprice.order.adaptor.v1.ordersheet.discount.DiscountProduct;
import com.wemakeprice.order.adaptor.v1.ordersheet.discount.DiscountType;
import java.util.Arrays;
import java.util.Collections;
import java.util.Optional;
import org.junit.BeforeClass;
import org.junit.Test;

import static com.wemakeprice.order.discount.paymentmethod.PaymentMethodDiscountTestFactory.*;

import static org.junit.Assert.*;

public class DiscountApplierTest {

    private static final String PARENT_METHOD_CD = "TEST";
    private static final String PAYMENT_METHOD = "T001";

    private static DiscountProduct discountProduct1;
    private static DiscountProduct discountProduct2;
    private static DiscountProduct discountProduct3;
    private static DiscountProduct discountProduct4;

    private final DirectDiscountApplier directDiscountApplier = new DirectDiscountApplier();
    private final CouponDiscountApplier couponDiscountApplier = new CouponDiscountApplier();
    private final PartnerDirectDiscountApplier partnerDirectDiscountApplier = new PartnerDirectDiscountApplier();

    @BeforeClass
    public static void init() {

        // 즉시할인 O, 파트너 즉시할인 X
        discountProduct1 = DiscountProduct.builder()
            .prodNo(getProdNo())
            .salePrice(10000L)
            .salePriceQty(7L)
            .build();

        // 즉시할인 O, 파트너 즉시할인 O
        discountProduct2 = DiscountProduct.builder()
            .prodNo(getProdNo())
            .salePrice(10000L)
            .salePriceQty(7L)
            .build();

        // 할인 X
        discountProduct3 = DiscountProduct.builder()
            .prodNo(getProdNo())
            .salePrice(10000L)
            .salePriceQty(7L)
            .build();

        discountProduct4 = DiscountProduct.builder()
            .prodNo(getProdNo())
            .salePrice(10000L)
            .salePriceQty(7L)
            .build();


        // 즉시할인 쿠폰
        DirectDiscount directDiscount11 = discountBuilder(DiscountType.PRICE)
            .discountProduct(discountProduct1)
            .discountPrice(2000)
            .buildDirectDiscount();

        DirectDiscount directDiscount12 = discountBuilder(DiscountType.RATE)
            .discountProduct(discountProduct1)
            .discountRate(35)
            .discountMax(50000)
            .provider(ProdDiscountProvider.PARTNER)
            .buildDirectDiscount();

        DirectDiscount directDiscount2 = discountBuilder(DiscountType.RATE)
            .discountProduct(discountProduct2)
            .discountRate(35)
            .discountMax(50000)
            .provider(ProdDiscountProvider.PARTNER)
            .buildDirectDiscount();

        // 상품할인 쿠폰
        CouponDiscount couponProdBasic11 = discountBuilder(DiscountType.PRICE)
            .discountProduct(discountProduct1)
            .discountPrice(1000)
            .paymentMethod(PAYMENT_METHOD_TEST)
            .buildCouponDiscount();

        CouponDiscount couponProdBasic12 = discountBuilder(DiscountType.RATE)
            .discountProduct(discountProduct1)
            .discountRate(50)
            .discountMax(3000)
            .validDate(10L)
            .buildCouponDiscount();

        CouponDiscount couponProdBasic13 = discountBuilder(DiscountType.PRICE)
            .discountProduct(discountProduct1)
            .discountPrice(10000)
            .paymentMethod(PAYMENT_METHOD_HN)
            .buildCouponDiscount();

        CouponDiscount couponProdBasic15 = discountBuilder(DiscountType.RATE)
            .discountProduct(discountProduct1)
            .discountRate(50)
            .discountMax(3000)
            .validDate(5L)
            .buildCouponDiscount();

        CouponDiscount couponProdBasic21 = discountBuilder(DiscountType.PRICE)
            .discountProduct(discountProduct2)
            .discountPrice(1000)
            .paymentMethod(PAYMENT_METHOD_TEST)
            .buildCouponDiscount();

        CouponDiscount couponProdBasic22 = discountBuilder(DiscountType.RATE)
            .discountProduct(discountProduct2)
            .discountRate(50)
            .discountMax(3000)
            .validDate(10L)
            .buildCouponDiscount();

        CouponDiscount couponProdBasic23 = discountBuilder(DiscountType.PRICE)
            .discountProduct(discountProduct2)
            .discountPrice(10000)
            .paymentMethod(PAYMENT_METHOD_HN)
            .buildCouponDiscount();

        CouponDiscount couponProdBasic41 = discountBuilder(DiscountType.PRICE)
            .discountProduct(discountProduct4)
            .discountProduct(discountProduct4)
            .discountPrice(1000)
            .paymentMethod(PAYMENT_METHOD_TEST)
            .buildCouponDiscount();

        CouponDiscount couponProdBasic42 = discountBuilder(DiscountType.RATE)
            .discountProduct(discountProduct4)
            .discountRate(50)
            .discountMax(3000)
            .validDate(10L)
            .buildCouponDiscount();

        CouponDiscount couponProdBasic43 = discountBuilder(DiscountType.PRICE)
            .discountProduct(discountProduct4)
            .discountPrice(10000)
            .paymentMethod(PAYMENT_METHOD_HN)
            .buildCouponDiscount();

        CouponDiscount couponProdBasic44 = discountBuilder(DiscountType.RATE)
            .discountProduct(discountProduct4)
            .discountRate(50)
            .discountMax(1000)
            .validDate(5L)
            .buildCouponDiscount();

        CouponDiscount couponProdBasic45 = discountBuilder(DiscountType.RATE)
            .discountProduct(discountProduct4)
            .discountRate(50)
            .discountMax(3000)
            .validDate(5L)
            .buildCouponDiscount();

        // 추가할인 쿠폰
        CouponDiscount couponProdAdd1 = discountBuilder(DiscountType.RATE)
            .discountProduct(discountProduct1)
            .discountRate(8)
            .paymentMethod(PAYMENT_METHOD_TEST)
            .buildCouponDiscount();

        CouponDiscount couponProdAdd2 = discountBuilder(DiscountType.RATE)
            .discountProduct(discountProduct2)
            .discountRate(8)
            .paymentMethod(PAYMENT_METHOD_TEST)
            .buildCouponDiscount();

        // 즉시할인 O, 파트너 즉시할인 X
        discountProduct1.setDirectProdList(Arrays.asList(directDiscount11, directDiscount12));
        discountProduct1.setCouponProdBasicList(Arrays.asList(couponProdBasic11, couponProdBasic12, couponProdBasic13, couponProdBasic15));
        discountProduct1.setCouponProdAddList(Collections.singletonList(couponProdAdd1));

        // 즉시할인 O, 파트너 즉시할인 O
        discountProduct2.setDirectProdList(Collections.singletonList(directDiscount2));
        discountProduct2.setCouponProdBasicList(Arrays.asList(couponProdBasic21, couponProdBasic22, couponProdBasic23));
        discountProduct2.setCouponProdAddList(Collections.singletonList(couponProdAdd2));

        discountProduct4.setCouponProdBasicList(Arrays.asList(couponProdBasic41, couponProdBasic42, couponProdBasic43, couponProdBasic44, couponProdBasic45));
    }

    @Test
    public void testNoPaymentMethodMax() {
        CouponDiscountContext context = new CouponDiscountContext();
        PaymentMethodDto paymentMethod = PaymentMethodDto.create();
        Optional<DiscountAppliedProduct> directDiscounted = directDiscountApplier.apply(paymentMethod, discountProduct1, context);
        Optional<DiscountAppliedProduct> couponDiscounted = couponDiscountApplier.apply(paymentMethod, discountProduct1, context);
        Optional<DiscountAppliedProduct> partnerDirectDiscounted = partnerDirectDiscountApplier.apply(paymentMethod, discountProduct1, context);

        assert directDiscounted.isPresent();
        assert couponDiscounted.isPresent();

        assertEquals(14000, directDiscounted.get().getTotalDiscountAmt());
        assertEquals(3000, couponDiscounted.get().getTotalDiscountAmt());
        assertTrue(couponDiscounted.get().getProdBasicDiscount().getCouponNo() > 0);
        assertFalse(partnerDirectDiscounted.isPresent());
    }

    @Test
    public void testPaymentMethodMax() {
        CouponDiscountContext context = new CouponDiscountContext();
        PaymentMethodDto paymentMethod = PaymentMethodDto.create(CouponDiscount.builder()
            .parentMethodCd(PARENT_METHOD_CD)
            .paymentMethod(PAYMENT_METHOD)
            .build());
        Optional<DiscountAppliedProduct> directDiscounted = directDiscountApplier.apply(paymentMethod, discountProduct2, context);
        Optional<DiscountAppliedProduct> couponDiscounted = couponDiscountApplier.apply(paymentMethod, discountProduct2, context);
        Optional<DiscountAppliedProduct> partnerDirectDiscounted = partnerDirectDiscountApplier.apply(paymentMethod, discountProduct2, context);

        assert directDiscounted.isPresent();
        assert couponDiscounted.isPresent();
        assert partnerDirectDiscounted.isPresent();

        assertEquals(24500, directDiscounted.get().getTotalDiscountAmt());
        assertEquals(8600, couponDiscounted.get().getTotalDiscountAmt());
        assertEquals(30100, partnerDirectDiscounted.get().getTotalDiscountAmt());
    }

    @Test
    public void testNoCoupons() {
        CouponDiscountContext context = new CouponDiscountContext();
        PaymentMethodDto paymentMethod = PaymentMethodDto.create(CouponDiscount.builder()
            .parentMethodCd(PARENT_METHOD_CD)
            .paymentMethod(PAYMENT_METHOD)
            .build());
        Optional<DiscountAppliedProduct> directDiscounted = directDiscountApplier.apply(paymentMethod, discountProduct3, context);
        Optional<DiscountAppliedProduct> couponDiscounted = couponDiscountApplier.apply(paymentMethod, discountProduct3, context);
        Optional<DiscountAppliedProduct> partnerDirectDiscounted = partnerDirectDiscountApplier.apply(paymentMethod, discountProduct3, context);

        assertFalse(directDiscounted.isPresent());
        assertFalse(couponDiscounted.isPresent());
        assertFalse(partnerDirectDiscounted.isPresent());
    }

    @Test
    public void testCouponPriority() {
        CouponDiscountContext context = new CouponDiscountContext();
        Optional<DiscountAppliedProduct> couponDiscounted = couponDiscountApplier.apply(PaymentMethodDto.create(), discountProduct4, context);

        assert couponDiscounted.isPresent();

        assertTrue(couponDiscounted.get().getProdBasicDiscount().getCouponNo() > 0);
    }
}
