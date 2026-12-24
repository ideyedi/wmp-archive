package com.wemakeprice.order.discount.coupon;

import com.google.common.collect.Lists;
import com.wemakeprice.escrow.api.service.order.production.request.OrderRequest;
import com.wemakeprice.escrow.common.dto.payment.PaymentOrder;
import com.wemakeprice.escrow.order.coupon.OrderDiscountType;
import com.wemakeprice.escrow.support.coupon.CouponAdaptor;
import com.wemakeprice.escrow.support.coupon.RemoteCoupon;
import com.wemakeprice.escrow.support.coupon.RemoteCouponRequest;
import com.wemakeprice.escrow.support.coupon.RemoteCouponUse;
import com.wemakeprice.order.create.PurchaseStep;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.List;

import static com.wemakeprice.order.builder.create.OrderDiscountBuilder.anOrderDiscount;
import static com.wemakeprice.order.builder.create.OrderDiscountCartBuilder.anOrderDiscountCart;
import static com.wemakeprice.order.builder.create.PaymentOrderBuilder.aPaymentOrder;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

@RunWith(MockitoJUnitRunner.class)
public class CouponServiceAdaptorTest {

    @InjectMocks
    private CouponServiceAdaptor serviceAdaptor;

    @Mock
    private CouponAdaptor couponAdaptor;

    @Test
    public void testGetCoupon() {
        PaymentOrder paymentOrder = aPaymentOrder()
                .withMid(3)
                .withOrderDiscountCart(
                        anOrderDiscountCart().withDiscountType(OrderDiscountType.CART_COUPON)
                                .withCouponNo(1).withIssueNo(11L)
                )
                .withOrderDiscounts(
                        anOrderDiscount().withDiscountType(OrderDiscountType.PROD_COUPON)
                                .withCouponNo(2).withIssueNo(21L),
                        anOrderDiscount().withDiscountType(OrderDiscountType.PROD_DISCOUNT)
                                .withCouponNo(3).withIssueNo(31L),
                        anOrderDiscount().withDiscountType(OrderDiscountType.SHIP_COUPON)
                                .withCouponNo(4).withIssueNo(41L)
                ).build();

        RemoteCoupon expected = new RemoteCoupon();
        expected.setIssueNo(231);
        given(couponAdaptor.getCoupons(Lists.newArrayList(
                new RemoteCouponRequest(2, 21L),
                new RemoteCouponRequest(4, 41L),
                new RemoteCouponRequest(1, 11L)
        ))).willReturn(Lists.newArrayList(expected));

        List<Coupon> result = serviceAdaptor.getCoupons(paymentOrder);

        assertThat(result.size()).isEqualTo(1);
        assertThat(result.get(0).getDto()).isEqualTo(expected);
    }

    @Test
    public void testCancel() {
        PaymentOrder paymentOrder = aPaymentOrder()
                .withMid(3)
                .withOrderDiscountCart(
                        anOrderDiscountCart().withDiscountType(OrderDiscountType.CART_COUPON)
                        .withIssueNo(1L)
                )
                .withOrderDiscounts(
                        anOrderDiscount().withDiscountType(OrderDiscountType.PROD_COUPON).withIssueNo(2L),
                        anOrderDiscount().withDiscountType(OrderDiscountType.PROD_DISCOUNT).withIssueNo(3L),
                        anOrderDiscount().withDiscountType(OrderDiscountType.SHIP_COUPON).withIssueNo(4L)
                ).build();

        OrderRequest orderRequest = new OrderRequest();
        orderRequest.setPaymentOrder(paymentOrder);
        orderRequest.addStep(PurchaseStep.Step.COUPON);
        serviceAdaptor.cancel(orderRequest);

        verify(couponAdaptor).cancel(anyLong(), anyList());
    }

    @Test
    public void testCancel_is_not_processed() {
        PaymentOrder paymentOrder = aPaymentOrder()
                .withMid(3)
                .withOrderDiscountCart(
                        anOrderDiscountCart().withDiscountType(OrderDiscountType.CART_COUPON)
                                .withIssueNo(1L)
                )
                .withOrderDiscounts(
                        anOrderDiscount().withDiscountType(OrderDiscountType.PROD_COUPON).withIssueNo(2L),
                        anOrderDiscount().withDiscountType(OrderDiscountType.PROD_DISCOUNT).withIssueNo(3L),
                        anOrderDiscount().withDiscountType(OrderDiscountType.SHIP_COUPON).withIssueNo(4L)
                ).build();

        OrderRequest orderRequest = new OrderRequest();
        orderRequest.setPaymentOrder(paymentOrder);

        serviceAdaptor.cancel(orderRequest);

        verify(couponAdaptor, never()).cancel(3, Lists.newArrayList(new RemoteCouponUse(2, 2L, 330L),
                new RemoteCouponUse(4, 4L, 330L), new RemoteCouponUse(2, 2L, 330L)));
    }

    @Test
    public void testCancel_order_discount_empty() {
        PaymentOrder paymentOrder = aPaymentOrder()
                .withMid(3)
                .withOrderDiscountCart(
                        anOrderDiscountCart().withDiscountType(OrderDiscountType.CART_COUPON)
                                .withIssueNo(1L)
                )
                .build();

        serviceAdaptor.cancel(paymentOrder);
        verify(couponAdaptor).cancel(anyLong(), anyList());
    }

    @Test
    public void testCancel_order_discount_cart_empty() {
        PaymentOrder paymentOrder = aPaymentOrder()
                .withMid(3)
                .build();

        serviceAdaptor.cancel(paymentOrder);

        verify(couponAdaptor, never()).cancel(anyLong(), anyList());
    }


    @Test
    public void testUse() {
        PaymentOrder paymentOrder = aPaymentOrder()
                .withMid(3)
                .withOrderDiscountCart(
                        anOrderDiscountCart().withCouponNo(10).withDiscountPrice(100L).withDiscountType(OrderDiscountType.CART_COUPON)
                                .withIssueNo(1L)
                )
                .withOrderDiscounts(
                        anOrderDiscount().withCouponNo(20).withDiscountPrice(200L).withDiscountType(OrderDiscountType.PROD_COUPON).withIssueNo(2L),
                        anOrderDiscount().withCouponNo(30).withDiscountPrice(300L).withDiscountType(OrderDiscountType.PROD_DISCOUNT).withIssueNo(3L),
                        anOrderDiscount().withCouponNo(40).withDiscountPrice(400L).withDiscountType(OrderDiscountType.SHIP_COUPON).withIssueNo(4L)
                ).build();

        OrderRequest orderRequest = new OrderRequest();
        orderRequest.setPaymentOrder(paymentOrder);

        serviceAdaptor.use(orderRequest);
        verify(couponAdaptor).use(anyLong(), anyList());

        assertThat(orderRequest.isProcessed(PurchaseStep.Step.COUPON)).isTrue();
    }
}
