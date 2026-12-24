package com.wemakeprice.escrow.api.service.order.discount.coupon;

import com.google.common.collect.Maps;
import com.wemakeprice.escrow.api.service.order.discount.BenefitRequestFactory;
import com.wemakeprice.escrow.api.service.order.discount.OrderSheetDiscountRequest;
import com.wemakeprice.escrow.common.dto.benefit.coupon.CouponOrderGetDto;
import com.wemakeprice.escrow.common.dto.order.coupon.OrderCoupon;
import com.wemakeprice.escrow.common.dto.order.coupon.OrderCouponParam;
import com.wemakeprice.escrow.common.dto.order.coupon.OrderCouponPaymentPolicy;
import com.wemakeprice.escrow.support.coupon.CouponAdaptor;
import com.wemakeprice.escrow.support.coupon.RemoteApplyType;
import com.wemakeprice.escrow.support.coupon.RemoteCoupon;
import com.wemakeprice.escrow.support.coupon.RemoteCouponType;
import com.wemakeprice.escrow.support.coupon.RemoteDiscountCalculateType;
import com.wemakeprice.order.discount.coupon.CouponDtoConverter;
import com.wemakeprice.order.product.ProductType;
import org.assertj.core.util.Lists;
import org.jetbrains.annotations.NotNull;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.stream.Collectors;

import static com.wemakeprice.escrow.common.dto.order.coupon.OrderCouponBuilder.anOrderCoupon;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

@RunWith(MockitoJUnitRunner.class)
public class ProductCouponServiceTest {

    @InjectMocks
    private ProductCouponService productCouponService;

    @Mock
    private CouponAdaptor couponAdaptor;

    @Mock
    private BenefitRequestFactory benefitRequestFactory;

    @Mock
    private AvailableProductCouponService availableProductCouponService;

    @Test
    public void testInjectCoupons() throws Exception {
        OrderSheetDiscountRequest request = anRequest(Lists.newArrayList(
                anOrderCoupon().prodNo(1).build(),
                anOrderCoupon().prodNo(2).build())
        );

        HashMap<String, List<RemoteCoupon>> couponMap = Maps.newHashMap();
        List<RemoteCoupon> remoteCoupons = Lists.newArrayList(aRemoteCoupon());
        couponMap.put("1", remoteCoupons);
        couponMap.put("2", remoteCoupons);

        List<CouponOrderGetDto> coupons = remoteCoupons.stream().map(CouponDtoConverter::toCouponOrderGetDto).collect(Collectors.toList());

        given(couponAdaptor.getProdCoupon(benefitRequestFactory.create(request))).willReturn(couponMap);

        AvailableProductCoupon availableProductCoupon = mock(AvailableProductCoupon.class);
        given(availableProductCoupon.getCouponProdBasicList()).willReturn(coupons);
        given(availableProductCouponService.getAvailable(any(OrderCoupon.class), eq(coupons), any(OrderCouponPaymentPolicy.class)))
                .willReturn(availableProductCoupon);

        productCouponService.injectCoupons(request);

        assertThat(request.getItems().get(0).getCouponProdBasicList()).isEqualTo(coupons);
    }


    @Test
    public void testInjectCoupons_emptyItem() throws Exception {
        OrderSheetDiscountRequest request = anRequest(Lists.newArrayList());

        productCouponService.injectCoupons(request);

        verify(couponAdaptor, never()).getProdCoupon(benefitRequestFactory.create(request));
    }

    @Test
    public void testInjectCoupons_지역상품포함() throws Exception {
        OrderSheetDiscountRequest request = anRequest(Lists.newArrayList(
                anOrderCoupon().prodNo(1).productType(ProductType.LOCAL).build(),
                anOrderCoupon().prodNo(2).build())
        );

        productCouponService.injectCoupons(request);

        verify(couponAdaptor, never()).getProdCoupon(benefitRequestFactory.create(request));
    }

    @NotNull
    private OrderSheetDiscountRequest anRequest(List<OrderCoupon> items) {
        return OrderSheetDiscountRequest.create(
                new OrderCouponParam(),
                items,
                new OrderCouponPaymentPolicy(Lists.newArrayList())
        );
    }

    private RemoteCoupon aRemoteCoupon(){
        RemoteCoupon remoteCoupon = new RemoteCoupon();
        remoteCoupon.setCouponType(RemoteCouponType.PRODUCT);
        remoteCoupon.setApplyType(RemoteApplyType.BASIC);
        remoteCoupon.setDiscountType(RemoteDiscountCalculateType.PRICE);
        return remoteCoupon;
    }
}