package com.wemakeprice.escrow.api.service.order.discount;

import com.wemakeprice.escrow.api.service.order.discount.coupon.ProductCouponService;
import com.wemakeprice.escrow.api.service.order.discount.direct.ProductDirectDiscountService;
import com.wemakeprice.escrow.common.dto.order.coupon.OrderCoupon;
import com.wemakeprice.escrow.common.dto.order.coupon.OrderCouponBundle;
import com.wemakeprice.escrow.common.dto.order.coupon.OrderCouponPaymentPolicy;
import org.assertj.core.util.Lists;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.Collections;
import java.util.List;

import static org.assertj.core.api.Java6Assertions.assertThat;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;


@RunWith(MockitoJUnitRunner.class)
public class OrderSheetDiscountFinderTest {

    @InjectMocks
    private OrderSheetDiscountFinder finder;

    @Mock
    private ProductCouponService productCouponService;

    @Mock
    private ProductDirectDiscountService productDirectDiscountService;

    @Test
    public void testGet() throws Exception {
        List<OrderCoupon > items = Lists.newArrayList(new OrderCoupon());
        OrderCouponPaymentPolicy orderCouponPaymentPolicy = new OrderCouponPaymentPolicy(Lists.newArrayList());
        OrderSheetDiscountRequest request = OrderSheetDiscountRequest.create(null, items, orderCouponPaymentPolicy);

        OrderCouponBundle result = finder.get(request);

        assertThat(result.getOrderCouponShipNoList()).isNotEmpty();
        verify(productCouponService).injectCoupons(request);
        verify(productDirectDiscountService).injectCoupons(request);
    }

    @Test
    public void testGet_empty_items() throws Exception {
        List<OrderCoupon > items = Collections.emptyList();
        OrderCouponPaymentPolicy orderCouponPaymentPolicy = new OrderCouponPaymentPolicy(Lists.newArrayList());
        OrderSheetDiscountRequest request = OrderSheetDiscountRequest.create(null, items, orderCouponPaymentPolicy);

        OrderCouponBundle result = finder.get(request);

        assertThat(result.getOrderCouponShipNoList()).isEmpty();
        verify(productCouponService, never()).injectCoupons(request);
        verify(productDirectDiscountService, never()).injectCoupons(request);
    }
}