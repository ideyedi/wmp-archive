package com.wemakeprice.escrow.api.service.order.discount.direct;


import com.wemakeprice.escrow.api.service.order.discount.BenefitRequestFactory;
import com.wemakeprice.escrow.common.Constants;
import com.wemakeprice.escrow.common.dto.benefit.BenefitForOrderSetDto;
import com.wemakeprice.escrow.common.dto.cart.CartOption;
import com.wemakeprice.escrow.common.dto.order.coupon.OrderCoupon;
import com.wemakeprice.escrow.support.coupon.CouponAdaptor;
import com.wemakeprice.escrow.support.coupon.RemoteBenefitRequest;
import com.wemakeprice.escrow.support.discount.RemoteDiscount;
import com.wemakeprice.order.discount.DiscountCalculateType;
import com.wemakeprice.order.product.SaleStatus;
import java.util.Collections;
import java.util.Map;
import org.assertj.core.util.Lists;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.data.util.Pair;

import java.util.HashMap;
import java.util.List;

import static com.wemakeprice.escrow.common.dto.order.coupon.OrderCouponBuilder.anOrderCoupon;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.BDDMockito.given;

@RunWith(MockitoJUnitRunner.class)
public class ProductDirectDiscountServiceTest {

    @InjectMocks
    private ProductDirectDiscountService service;

    @Mock
    private CouponAdaptor couponAdaptor;

    @Mock
    private BenefitRequestFactory benefitRequestFactory;

    private BenefitForOrderSetDto request = new BenefitForOrderSetDto();

    private RemoteBenefitRequest remoteBenefitRequest;

    @Before
    public void setUp() {
        remoteBenefitRequest = benefitRequestFactory.create(request);
    }

    @Test
    public void testInjectCoupons_product_discount() {
        List<OrderCoupon> target = Lists.newArrayList(anOrderCoupon().prodNo(190).salePrice(1000).build());

        given(couponAdaptor.getProdDiscount(remoteBenefitRequest)).willReturn(discountMap(Pair.of("190", productDiscount(100))));


        service.injectCoupons(target, request);

        assertThat(target.get(0).getDirectProdList().size()).isEqualTo(1);
        assertThat(target.get(0).getDirectProdList().get(0).getSalePriceDiscount()).isEqualTo(100);
        assertThat(target.get(0).isAffiDiscountExist()).isFalse();
    }

    @Test
    public void testInjectCoupons_product_discount_not_available() {
        List<OrderCoupon> target = Lists.newArrayList(anOrderCoupon().prodNo(190).salePrice(1000).build());

        RemoteDiscount productDiscount = productDiscount(1000);
        given(couponAdaptor.getProdDiscount(remoteBenefitRequest)).willReturn(discountMap(Pair.of("190", productDiscount)));

        service.injectCoupons(target, request);

        assertThat(target.get(0).getDirectProdList()).isNullOrEmpty();
    }

    @Test
    public void testInjectCoupons_affi_discount() {
        List<OrderCoupon> target = Lists.newArrayList(anOrderCoupon().prodNo(190).salePrice(1000).build());

        given(couponAdaptor.getProdDiscount(remoteBenefitRequest)).willReturn(discountMap(Pair.of("190", affiDiscount(100))));

        service.injectCoupons(target, request);

        assertThat(target.get(0).getDirectProdList().size()).isEqualTo(1);
        assertThat(target.get(0).getDirectProdList().get(0).getSalePriceDiscount()).isEqualTo(100);
        assertThat(target.get(0).isAffiDiscountExist()).isTrue();
    }

    @Test
    public void testInjectCoupons_empty_discount() {
        List<OrderCoupon> target = Lists.newArrayList(anOrderCoupon().prodNo(190).salePrice(1000).build());

        given(couponAdaptor.getProdDiscount(remoteBenefitRequest)).willReturn(Collections.emptyMap());

        service.injectCoupons(target, request);

        assertThat(target.get(0).getDirectProdList()).isNullOrEmpty();
    }

    @Test
    public void testInjectCoupons_not_discount() {
        List<OrderCoupon> target = Lists.newArrayList(anOrderCoupon().prodNo(190).salePrice(1000).build());

        given(couponAdaptor.getProdDiscount(remoteBenefitRequest)).willReturn(discountMap(Pair.of("190", discount("ANY", 100))));

        service.injectCoupons(target, request);

        assertThat(target.get(0).getDirectProdList()).isNullOrEmpty();
    }

    @Test
    public void test_getSumDiscountPrice_prod() {
        CartOption cartOption1 = aCartOption();
        List<OrderCoupon> target = Lists.newArrayList(anOrderCoupon().prodNo(12354).salePrice(1000)
                .cartOption(cartOption1)
                .build());

        given(couponAdaptor.getProdDiscount(remoteBenefitRequest)).willReturn(discountMap(Pair.of("12354", productDiscount(100))));

        service.injectCoupons(target, request);

        assertThat(target.get(0).getDirectProdList().size()).isEqualTo(1);
        assertThat(target.get(0).getDirectProdList()).isNotNull();
    }

    @Test
    public void test_getSumDiscountPrice_affi() {

        CartOption cartOption1 = aCartOption();
        cartOption1.setOptSalePrice(500);

        CartOption cartOption2 = aCartOption();
        cartOption2.setOptSalePrice(1100);

        List<OrderCoupon> target = Lists.newArrayList(anOrderCoupon().prodNo(12354).salePrice(1000)
                .cartOption(cartOption1, cartOption2)
                .build());

        given(couponAdaptor.getProdDiscount(remoteBenefitRequest)).willReturn(discountMap(Pair.of("12354", affiDiscount(1000))));

        service.injectCoupons(target, request);

        assertThat(target.get(0).getDirectProdList().size()).isEqualTo(1);
        assertThat(target.get(0).getDirectProdList().get(0).getDiscountPrice()).isEqualTo(1000);
        assertThat(target.get(0).getDirectProdList()).isNotNull();
    }

    @Test
    public void test_getSumDiscountPrice_empty() {

        CartOption cartOption1 = aCartOption();

        List<OrderCoupon> target = Lists.newArrayList(anOrderCoupon().prodNo(12354).salePrice(1000)
                .cartOption(cartOption1)
                .build());
        given(couponAdaptor.getProdDiscount(remoteBenefitRequest)).willReturn(discountMap(Pair.of("12354", productDiscount(2500))));
        service.injectCoupons(target, request);

        assertThat(target.get(0).getDirectProdList()).isEmpty();
    }

    private Map<String, RemoteDiscount> discountMap(Pair<String, RemoteDiscount>... pairs) {
        Map<String, RemoteDiscount> couponMap = new HashMap<>();
        for (Pair<String, RemoteDiscount> pair : pairs) {
            couponMap.put(pair.getFirst(), pair.getSecond());
        }
        return couponMap;
    }

    private RemoteDiscount productDiscount(int price) {
        return discount(Constants.COUPON_TYPE_PROD, price);
    }

    private RemoteDiscount affiDiscount(int price) {
        return discount(Constants.COUPON_TYPE_AFFI, price);
    }

    private RemoteDiscount discount(String discountKind, int price) {
        RemoteDiscount discount = new RemoteDiscount();
        discount.setDiscountKind(discountKind);
        discount.setDiscountType(DiscountCalculateType.PRICE.getCode());
        discount.setDiscountPrice(price);
        return discount;
    }

    private CartOption aCartOption() {
        CartOption cartOption = new CartOption();

        cartOption.setQty(1);
        cartOption.setOptSalePrice(1000);
        cartOption.setOptPrice(100);
        cartOption.setSaleStatus(SaleStatus.SALE.getCode());
        cartOption.setTopt1Title("");
        cartOption.setTopt2Title("");

        return cartOption;
    }
}
