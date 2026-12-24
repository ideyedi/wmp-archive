package com.wemakeprice.order.discount.paymentmethod;

import static org.junit.Assert.*;
import static com.wemakeprice.order.discount.paymentmethod.PaymentMethodDiscountTestFactory.*;

import com.wemakeprice.escrow.api.service.order.discount.paymentmethod.PaymentMethodCollector;
import com.wemakeprice.escrow.api.service.order.discount.paymentmethod.PaymentMethodDiscountCalculator;
import com.wemakeprice.escrow.api.service.order.discount.paymentmethod.WPayCardMerger;
import com.wemakeprice.escrow.api.service.order.discount.paymentmethod.apply.DiscountApplication;
import com.wemakeprice.escrow.common.dto.benefit.ProdDiscountProvider;
import com.wemakeprice.order.adaptor.v1.ordersheet.discount.CouponDiscount;
import com.wemakeprice.order.adaptor.v1.ordersheet.discount.DirectDiscount;
import com.wemakeprice.order.adaptor.v1.ordersheet.discount.DiscountBundle;
import com.wemakeprice.order.adaptor.v1.ordersheet.discount.DiscountOpt;
import com.wemakeprice.order.adaptor.v1.ordersheet.discount.DiscountProduct;
import com.wemakeprice.order.adaptor.v1.ordersheet.discount.DiscountType;
import com.wemakeprice.order.adaptor.v1.ordersheet.discount.PaymentMethodDiscountResponse;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import org.junit.BeforeClass;
import org.junit.Test;

public class PaymentMethodDiscountCalculatorTest {

    private static List<DiscountBundle> discountBundles;
    private static List<CouponDiscount> cartDiscounts;

    private final PaymentMethodCollector collector = new PaymentMethodCollector();
    private final PaymentMethodDiscountCalculator calculator = new PaymentMethodDiscountCalculator(
        collector, new DiscountApplication(), new WPayCardMerger());

    @BeforeClass
    public static void init() {

        DiscountOpt discountOpt1 = DiscountOpt.create(1L, 2L, 3000L);
        DiscountOpt discountOpt2 = DiscountOpt.create(1L, 5L, 3000L);
        DiscountOpt discountOpt3 = DiscountOpt.create(1L, 3L, 3000L);

        /*
         * 상품
         */
        DiscountProduct discountProduct1 = DiscountProduct.builder()
            .prodNo(1L)
            .salePrice(100000)
            .salePriceQty(1)
            .build();

        DiscountProduct discountProduct2 = DiscountProduct.builder()
            .prodNo(2L)
            .discountOptList(Arrays.asList(discountOpt1, discountOpt2, discountOpt3))
            .build();

        DiscountProduct discountProduct3 = DiscountProduct.builder()
            .prodNo(3L)
            .salePrice(10000)
            .salePriceQty(5)
            .build();

        // 즉시 할인
        DirectDiscount directDiscount = discountBuilder(DiscountType.RATE)
            .discountProduct(discountProduct1)
            .discountRate(8)
            .discountMax(10000)
            .provider(ProdDiscountProvider.PARTNER)
            .buildDirectDiscount();

        /*
         * 상품 할인 쿠폰
         */
        CouponDiscount prodBasicDiscount2 = discountBuilder(DiscountType.RATE)
            .discountProduct(discountProduct2)
            .discountRate(50)
            .discountMax(3000)
            .buildCouponDiscount();

        CouponDiscount prodBasicDiscountWpayKm2 = discountBuilder(DiscountType.PRICE)
            .discountProduct(discountProduct2)
            .discountPrice(5000)
            .paymentMethod(PAYMENT_METHOD_WPAY_KM)
            .buildCouponDiscount();

        CouponDiscount prodBasicDiscountNPay2 = discountBuilder(DiscountType.PRICE)
            .discountProduct(discountProduct2)
            .discountPrice(5000)
            .paymentMethod(PAYMENT_METHOD_NPAY)
            .buildCouponDiscount();

        CouponDiscount prodBasicDiscountWpayLo2 = discountBuilder(DiscountType.PRICE)
            .discountProduct(discountProduct2)
            .discountPrice(5000)
            .paymentMethod(PAYMENT_METHOD_WPAY_LO)
            .buildCouponDiscount();

        CouponDiscount prodBasicDiscountWpaySh2 = discountBuilder(DiscountType.PRICE)
            .discountProduct(discountProduct2)
            .discountPrice(5000)
            .paymentMethod(PAYMENT_METHOD_WPAY_SH)
            .buildCouponDiscount();

        CouponDiscount prodBasicDiscountNPay3 = discountBuilder(DiscountType.PRICE)
            .discountProduct(discountProduct3)
            .discountPrice(5000)
            .paymentMethod(PAYMENT_METHOD_NPAY)
            .buildCouponDiscount();

        CouponDiscount prodBasicDiscountWpaySh3 = discountBuilder(DiscountType.PRICE)
            .discountProduct(discountProduct3)
            .discountPrice(5000)
            .paymentMethod(PAYMENT_METHOD_WPAY_SH)
            .buildCouponDiscount();

        CouponDiscount prodBasicDiscountSh3 = discountBuilder(DiscountType.PRICE)
            .discountProduct(discountProduct3)
            .discountPrice(5000)
            .paymentMethod(PAYMENT_METHOD_SH)
            .buildCouponDiscount();

        /*
         * 추가 할인 쿠폰
         */
        CouponDiscount prodAddDiscount1 = discountBuilder(DiscountType.PRICE)
            .discountProduct(discountProduct1)
            .discountPrice(3000)
            .buildCouponDiscount();

        CouponDiscount prodAddDiscountWPayLo1 = discountBuilder(DiscountType.RATE)
            .discountProduct(discountProduct1)
            .discountRate(8)
            .paymentMethod(PAYMENT_METHOD_WPAY_LO)
            .buildCouponDiscount();

        CouponDiscount prodAddDiscountLo1 = discountBuilder(DiscountType.RATE)
            .discountProduct(discountProduct1)
            .discountRate(8)
            .paymentMethod(PAYMENT_METHOD_LO)
            .buildCouponDiscount();

        CouponDiscount prodAddDiscountHn1 = discountBuilder(DiscountType.RATE)
            .discountProduct(discountProduct1)
            .discountRate(8)
            .paymentMethod(PAYMENT_METHOD_HN)
            .buildCouponDiscount();

        CouponDiscount prodAddDiscountNPay1 = discountBuilder(DiscountType.RATE)
            .discountProduct(discountProduct1)
            .discountRate(8)
            .paymentMethod(PAYMENT_METHOD_NPAY)
            .buildCouponDiscount();

        CouponDiscount prodAddDiscountWpaySh3 = discountBuilder(DiscountType.RATE)
            .discountProduct(discountProduct3)
            .discountRate(8)
            .paymentMethod(PAYMENT_METHOD_WPAY_SH)
            .buildCouponDiscount();

        CouponDiscount prodAddDiscountSh3 = discountBuilder(DiscountType.RATE)
            .discountProduct(discountProduct3)
            .discountRate(8)
            .paymentMethod(PAYMENT_METHOD_SH)
            .buildCouponDiscount();

        /*
         * 상품
         */
        discountProduct1.setDirectProdList(Collections.singletonList(directDiscount));
        discountProduct1.setCouponProdAddList(Arrays.asList(prodAddDiscount1, prodAddDiscountWPayLo1, prodAddDiscountLo1, prodAddDiscountNPay1, prodAddDiscountHn1));

        discountProduct2.setCouponProdBasicList(Arrays.asList(prodBasicDiscount2, prodBasicDiscountNPay2
                , prodBasicDiscountWpayKm2, prodBasicDiscountWpayLo2, prodBasicDiscountWpaySh2));

        discountProduct3.setCouponProdBasicList(Arrays.asList(prodBasicDiscountNPay3, prodBasicDiscountWpaySh3, prodBasicDiscountSh3));
        discountProduct3.setCouponProdAddList(Arrays.asList(prodAddDiscountWpaySh3, prodAddDiscountSh3));


        /*
         * DiscountBundle
         */
        DiscountBundle discountBundle1 = DiscountBundle.builder()
            .bundleKey(getBundleKey())
            .shipFee(2500L)
            .build();

        // 배송비 무료
        DiscountBundle discountBundle2 = DiscountBundle.builder()
            .bundleKey(getBundleKey())
            .build();

        /*
         * 배송비 쿠폰
         */
        CouponDiscount discountShippingPrice = discountBuilder(DiscountType.PRICE)
            .shipFee(discountBundle1.getShipFee())
            .discountPrice(3000)
            .buildCouponDiscount();

        CouponDiscount discountShippingRate = discountBuilder(DiscountType.RATE)
            .shipFee(discountBundle1.getShipFee())
            .discountRate(50)
            .discountMax(2000)
            .buildCouponDiscount();

        /*
         * DiscountBundle
         */
        discountBundle1.setDiscountProducts(Arrays.asList(discountProduct1, discountProduct2));
        discountBundle1.setCouponShipList(Arrays.asList(discountShippingPrice, discountShippingRate));

        // 배송비 무료
        discountBundle2.setDiscountProducts(Collections.singletonList(discountProduct3));

        /*
         * 장바구니 쿠폰
         */
        CouponDiscount discountCart1 = discountBuilder(DiscountType.PRICE)
            .discountPrice(5000)
            .prodNoList(Arrays.asList(2L, 3L))
            .paymentMethod(PAYMENT_METHOD_SH)
            .buildCouponDiscount();

        CouponDiscount discountCart2 = discountBuilder(DiscountType.RATE)
            .discountRate(3)
            .prodNoList(Collections.singletonList(1L))
            .buildCouponDiscount();


        discountBundles = Arrays.asList(discountBundle1, discountBundle2);
        cartDiscounts = Arrays.asList(discountCart1, discountCart2);
    }

    @Test
    public void testCalculate() {

        // 0. 기본 할인금액 : 17,920 (O)

        // 1`. 네이버페이 : 29,770 (O)
        // 2. 신한카드 : 29,250 (O)
        // 3. 위메프페이 롯데카드 : 24,770 (O)
        // 4. 하나카드 : 22,770 (O)
        // 5. 위메프페이 국민카드 : 19,920 (O)
        // 위메프페이 신한카드 : 26,920 (O) -> (X)
        // 롯데카드 : 22,770 (O) -> (X)
        // 국민카드 : 17,920 (X)

        List<PaymentMethodDiscountResponse> paymentMethodDiscountList = calculator.calculate(discountBundles, cartDiscounts);
        assertEquals(8, paymentMethodDiscountList.size());

        // 기본 할인금액보다 낮거나 카드사 중복으로 제외
        assertTrue(paymentMethodDiscountList.stream().anyMatch(discount -> PAYMENT_METHOD_WPAY_SH[1].equals(discount.getPaymentMethod())));
        assertTrue(paymentMethodDiscountList.stream().anyMatch(discount -> PAYMENT_METHOD_LO[1].equals(discount.getPaymentMethod())));
        assertTrue(paymentMethodDiscountList.stream().noneMatch(discount -> PAYMENT_METHOD_KM[1].equals(discount.getPaymentMethod())));

        // 할인 금액 높은순으로 정렬
        assertEquals("", paymentMethodDiscountList.get(0).getPaymentMethod());
        assertEquals(PAYMENT_METHOD_WPAY_SH[1], paymentMethodDiscountList.get(1).getPaymentMethod());
        assertEquals(PAYMENT_METHOD_NPAY[1], paymentMethodDiscountList.get(2).getPaymentMethod());
        assertEquals(PAYMENT_METHOD_SH[1], paymentMethodDiscountList.get(3).getPaymentMethod());
        assertEquals(PAYMENT_METHOD_WPAY_LO[1], paymentMethodDiscountList.get(4).getPaymentMethod());
        assertEquals(PAYMENT_METHOD_HN[1], paymentMethodDiscountList.get(5).getPaymentMethod());
    }
}
