package com.wemakeprice.order.discount.paymentmethod.apply;

import com.wemakeprice.escrow.api.service.order.discount.paymentmethod.PaymentMethodDto;
import com.wemakeprice.escrow.api.service.order.discount.paymentmethod.apply.CouponDiscountContext;
import com.wemakeprice.escrow.api.service.order.discount.paymentmethod.apply.DiscountApplication;
import com.wemakeprice.escrow.api.service.order.discount.paymentmethod.apply.DiscountAppliedCart;
import com.wemakeprice.escrow.api.service.order.discount.paymentmethod.apply.DiscountAppliedProduct;
import com.wemakeprice.escrow.api.service.order.discount.paymentmethod.apply.DiscountAppliedBundle;
import com.wemakeprice.order.adaptor.v1.ordersheet.discount.CouponDiscount;
import com.wemakeprice.order.adaptor.v1.ordersheet.discount.DirectDiscount;
import com.wemakeprice.order.adaptor.v1.ordersheet.discount.DiscountBundle;
import com.wemakeprice.order.adaptor.v1.ordersheet.discount.DiscountProduct;
import com.wemakeprice.order.adaptor.v1.ordersheet.discount.DiscountType;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import org.junit.BeforeClass;
import org.junit.Test;

import static com.wemakeprice.order.discount.paymentmethod.PaymentMethodDiscountTestFactory.*;
import static org.junit.Assert.*;

public class DiscountApplicationTest {

    private static final String PARENT_METHOD_CD = PAYMENT_METHOD_SH[0];
    private static final String PAYMENT_METHOD = PAYMENT_METHOD_SH[1];

    private static List<DiscountBundle> discountBundles;

    private final DiscountApplication discountApplication = new DiscountApplication();

    @BeforeClass
    public static void init() {

        // 상품 할인
        // 즉시할인 O, 파트너 즉시할인 X
        DiscountProduct discountProduct1 = DiscountProduct.builder()
            .prodNo(1L)
            .salePrice(10000L)
            .salePriceQty(7L)
            .build();

        // 즉시할인 O, 파트너 즉시할인 O
        DiscountProduct discountProduct2 = DiscountProduct.builder()
            .prodNo(2L)
            .salePrice(10000L)
            .salePriceQty(7L)
            .build();

        // 장바구니 할인 제외용 상품
        DiscountProduct discountProduct3 = DiscountProduct.builder()
            .prodNo(3L)
            .salePrice(2200L)
            .salePriceQty(2L)
            .build();

        DiscountBundle discountBundle1 = DiscountBundle.builder()
            .bundleKey(getBundleKey())
            .shipFee(8000)
            .build();

        DiscountBundle discountBundle2 = DiscountBundle.builder()
            .bundleKey(getBundleKey())
            .shipFee(2500)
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
            .buildDirectDiscount();

        DirectDiscount directDiscount21 = discountBuilder(DiscountType.PRICE)
            .discountProduct(discountProduct2)
            .discountPrice(2000)
            .buildDirectDiscount();

        DirectDiscount directDiscount22 = discountBuilder(DiscountType.RATE)
            .discountProduct(discountProduct2)
            .discountRate(35)
            .discountMax(50000)
            .buildDirectDiscount();

        DirectDiscount directDiscount31 = discountBuilder(DiscountType.PRICE)
            .discountProduct(discountProduct3)
            .discountPrice(2000)
            .buildDirectDiscount();

        // 상품할인 쿠폰
        CouponDiscount couponProdBasic12 = discountBuilder(DiscountType.RATE)
            .discountProduct(discountProduct3)
            .discountRate(50)
            .discountMax(3000)
            .validDate(10L)
            .buildCouponDiscount();

        CouponDiscount couponProdBasic13 = discountBuilder(DiscountType.PRICE)
            .discountProduct(discountProduct1)
            .discountPrice(10000)
            .paymentMethod(PAYMENT_METHOD_NPAY)
            .buildCouponDiscount();

        CouponDiscount couponProdBasic21 = discountBuilder(DiscountType.PRICE)
            .discountProduct(discountProduct2)
            .discountPrice(30000)
            .paymentMethod(PAYMENT_METHOD_SH)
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
            .paymentMethod(PAYMENT_METHOD_NPAY)
            .buildCouponDiscount();

        // 추가할인 쿠폰
        CouponDiscount couponProdAdd1 = discountBuilder(DiscountType.RATE)
            .discountProduct(discountProduct1)
            .discountRate(8)
            .paymentMethod(PAYMENT_METHOD_SH)
            .buildCouponDiscount();

        CouponDiscount couponProdAdd2 = discountBuilder(DiscountType.RATE)
            .discountProduct(discountProduct2)
            .discountRate(8)
            .paymentMethod(PAYMENT_METHOD_SH)
            .buildCouponDiscount();

        // 배송비 쿠폰
        CouponDiscount shippingCoupon11 = discountBuilder(DiscountType.PRICE)
            .shipFee(discountBundle1.getShipFee())
            .discountPrice(1000)
            .validDate(10L)
            .buildCouponDiscount();

        CouponDiscount shippingCoupon12 = discountBuilder(DiscountType.PRICE)
            .shipFee(discountBundle1.getShipFee())
            .discountPrice(1000)
            .paymentMethod(PAYMENT_METHOD_SH)
            .validDate(30L)
            .buildCouponDiscount();

        CouponDiscount shippingCoupon22 = discountBuilder(DiscountType.PRICE)
            .shipFee(discountBundle2.getShipFee())
            .discountPrice(1000)
            .paymentMethod(PAYMENT_METHOD_SH)
            .validDate(30L)
            .buildCouponDiscount();

        CouponDiscount shippingCoupon23 = discountBuilder(DiscountType.RATE)
            .shipFee(discountBundle2.getShipFee())
            .discountRate(50)
            .paymentMethod(PAYMENT_METHOD_SH)
            .validDate(30L)
            .buildCouponDiscount();


        discountProduct1.setDirectProdList(Arrays.asList(directDiscount11, directDiscount12));
        discountProduct1.setCouponProdBasicList(Arrays.asList(couponProdBasic12, couponProdBasic13));
        discountProduct1.setCouponProdAddList(Collections.singletonList(couponProdAdd1));

        discountProduct2.setDirectProdList(Arrays.asList(directDiscount22, directDiscount21));
        discountProduct2.setCouponProdBasicList(Arrays.asList(couponProdBasic21, couponProdBasic22, couponProdBasic23));
        discountProduct2.setCouponProdAddList(Collections.singletonList(couponProdAdd2));

        discountProduct3.setDirectProdList(Collections.singletonList(directDiscount31));

        discountBundle1.setDiscountProducts(Arrays.asList(discountProduct1, discountProduct2, discountProduct3));
        discountBundle1.setCouponShipList(Arrays.asList(shippingCoupon11, shippingCoupon12));

        discountBundle2.setCouponShipList(Arrays.asList(shippingCoupon22, shippingCoupon23));

        discountBundles = Arrays.asList(discountBundle1, discountBundle2);
    }

    @Test
    public void testMaximumDiscountProducts() {

        // 결제수단 전용 쿠폰
        CouponDiscountContext context1 = new CouponDiscountContext();
        PaymentMethodDto paymentMethod = PaymentMethodDto.create(CouponDiscount.builder()
                .parentMethodCd(PARENT_METHOD_CD)
                .paymentMethod(PAYMENT_METHOD)
                .build());
        List<DiscountAppliedProduct> discountedProductList1 = discountApplication.createMaximumDiscountProducts(
            paymentMethod, discountBundles, context1);

        assert !discountedProductList1.isEmpty();
        discountedProductList1.forEach(prod -> {
            assert prod.getProdNo() == 1L || prod.getProdNo() == 2L || prod.getProdNo() == 3L;

            if (prod.getProdNo() == 1L) {
                assertEquals(14000, prod.getTotalDiscountAmt());
            } else if (prod.getProdNo() == 2L) {
                assertEquals(35600, prod.getTotalDiscountAmt());
            } else if (prod.getProdNo() == 3L) {
                assertEquals(4000, prod.getTotalDiscountAmt());
            }
        });

        // 일반 할인 쿠폰
        CouponDiscountContext context2 = new CouponDiscountContext();
        List<DiscountAppliedProduct> discountedProductList2 = discountApplication.createMaximumDiscountProducts(
            PaymentMethodDto.create(), discountBundles, context2);

        assert !discountedProductList2.isEmpty();
        discountedProductList2.forEach(prod -> {
            assert prod.getProdNo() == 1L || prod.getProdNo() == 2L || prod.getProdNo() == 3L;

            if (prod.getProdNo() == 1L) {
                assertEquals(14000, prod.getTotalDiscountAmt());
            } else if (prod.getProdNo() == 2L) {
                assertEquals(24500, prod.getTotalDiscountAmt());
            }
        });
    }

    @Test
    public void testMaximumDiscountShippings() {

        CouponDiscountContext context1 = new CouponDiscountContext();
        PaymentMethodDto paymentMethod = PaymentMethodDto.create(CouponDiscount.builder()
            .parentMethodCd(PARENT_METHOD_CD)
            .paymentMethod(PAYMENT_METHOD)
            .build());
        List<DiscountAppliedBundle> discountedShippingList = discountApplication.createMaximumDiscountBundles(
            paymentMethod, discountBundles, context1);

        assert !discountedShippingList.isEmpty();
        discountedShippingList
            .forEach(bundle -> assertTrue(bundle.getShippingDiscount().getIssueNo() > 0));
    }

    @Test
    public void testMaximumDiscountCart() {

        CouponDiscountContext context1 = new CouponDiscountContext();
        PaymentMethodDto paymentMethod = PaymentMethodDto.create(CouponDiscount.builder()
            .parentMethodCd(PARENT_METHOD_CD)
            .paymentMethod(PAYMENT_METHOD)
            .build());
        List<DiscountAppliedProduct> discountedProductList1 = discountApplication.createMaximumDiscountProducts(
            paymentMethod, discountBundles, context1);

        CouponDiscount cartCoupon1 = discountBuilder(DiscountType.PRICE)
            .discountPrice(10000)
            .paymentMethod(PAYMENT_METHOD_SH)
            .prodNoList(Arrays.asList(1L, 2L, 3L))
            .buildCouponDiscount();

        CouponDiscount cartCoupon2 = discountBuilder(DiscountType.RATE)
            .discountRate(30)
            .prodNoList(Arrays.asList(1L, 2L, 3L))
            .buildCouponDiscount();

        CouponDiscount cartCoupon3 = discountBuilder(DiscountType.RATE)
            .discountRate(30)
            .purchaseMin(50000)
            .prodNoList(Arrays.asList(2L, 3L))
            .buildCouponDiscount();

        DiscountAppliedCart discountedCart1 = discountApplication.createMaximumDiscountCart(paymentMethod
            , Collections.singletonList(cartCoupon1), context1, discountedProductList1);

        DiscountAppliedCart discountedCart2 = discountApplication.createMaximumDiscountCart(paymentMethod
            , Arrays.asList(cartCoupon1, cartCoupon2, cartCoupon3), context1, discountedProductList1);

        // 최저할인금액 미충족
        DiscountAppliedCart discountedCart3 = discountApplication.createMaximumDiscountCart(paymentMethod
            , Collections.singletonList(cartCoupon3), context1, discountedProductList1);

        assertEquals(10000, discountedCart1.getTotalDiscountAmt());
        assertEquals(27120, discountedCart2.getTotalDiscountAmt());
        assertNull(discountedCart3);
    }
}
