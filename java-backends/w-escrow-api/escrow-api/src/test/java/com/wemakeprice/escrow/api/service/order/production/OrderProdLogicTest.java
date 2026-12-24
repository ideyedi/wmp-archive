package com.wemakeprice.escrow.api.service.order.production;

import com.wemakeprice.HttpRequestHelper;
import com.wemakeprice.escrow.api.service.order.production.request.OrderRequest;
import com.wemakeprice.escrow.api.service.order.production.request.OrderRequestBuilder;
import com.wemakeprice.escrow.common.dto.order.PurchaseProdType;
import com.wemakeprice.escrow.common.dto.order.production.OrderDiscount;
import com.wemakeprice.escrow.common.dto.order.production.OrderDiscountCart;
import com.wemakeprice.escrow.common.dto.order.production.OrderProd;
import com.wemakeprice.escrow.common.dto.partner.AffiliateChannelInfo;
import com.wemakeprice.escrow.common.dto.payment.PaymentOrder;
import com.wemakeprice.escrow.order.coupon.OrderDiscountType;
import com.wemakeprice.escrow.support.coupon.RemoteCoupon;
import com.wemakeprice.escrow.support.coupon.RemoteUseRestrictionType;
import com.wemakeprice.escrow.support.wmember.dto.Membership;
import com.wemakeprice.order.discount.coupon.Coupon;
import java.util.Collections;
import org.assertj.core.util.Lists;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.runners.MockitoJUnitRunner;

import java.util.ArrayList;
import java.util.List;

import static com.wemakeprice.escrow.common.Constants.N;
import static com.wemakeprice.escrow.common.Constants.Y;
import static org.assertj.core.api.Java6Assertions.assertThat;

@RunWith(MockitoJUnitRunner.class)
public class OrderProdLogicTest {

    @InjectMocks
    OrderProdLogic orderProdLogic;

    @Before
    public void setup() {
        HttpRequestHelper.createWeMakePriceAppRequest();
    }

    @Test
    public void testIsEpCommissionYn_제휴정보없음() {
        OrderRequest orderRequest = OrderRequestBuilder.anOrderRequest().build();
        PaymentOrder paymentOrder = orderRequest.getPaymentOrder();
        AffiliateChannelInfo affiliateChannelInfo = new AffiliateChannelInfo();
        OrderProd orderProd = new OrderProd();
        List<OrderDiscount> orderDiscount = new ArrayList<>();

        paymentOrder.setAffiliateChannelInfo(affiliateChannelInfo);
        paymentOrder.setOrderDiscount(orderDiscount);

        assertThat(orderProdLogic.isEpCommissionYn(orderRequest, orderProd)).isFalse();
    }

    @Test
    public void testIsEpCommissionYn_파트너수수료N() {
        OrderRequest orderRequest = OrderRequestBuilder.anOrderRequest().build();
        PaymentOrder paymentOrder = orderRequest.getPaymentOrder();
        AffiliateChannelInfo affiliateChannelInfo = new AffiliateChannelInfo();
        affiliateChannelInfo.setEpCommissionYn(N);
        OrderProd orderProd = new OrderProd();
        List<OrderDiscount> orderDiscount = new ArrayList<>();

        paymentOrder.setAffiliateChannelInfo(affiliateChannelInfo);
        paymentOrder.setOrderDiscount(orderDiscount);

        assertThat(orderProdLogic.isEpCommissionYn(orderRequest, orderProd)).isFalse();
    }

    @Test
    public void testIsEpCommissionYn_파트너수수료Y() {
        OrderRequest orderRequest = OrderRequestBuilder.anOrderRequest().build();
        PaymentOrder paymentOrder = orderRequest.getPaymentOrder();
        AffiliateChannelInfo affiliateChannelInfo = new AffiliateChannelInfo();
        affiliateChannelInfo.setEpCommissionYn(Y);
        OrderProd orderProd = new OrderProd();
        List<OrderDiscount> orderDiscount = new ArrayList<>();

        paymentOrder.setAffiliateChannelInfo(affiliateChannelInfo);
        paymentOrder.setOrderDiscount(orderDiscount);

        assertThat(orderProdLogic.isEpCommissionYn(orderRequest, orderProd)).isTrue();
    }

    @Test
    public void testIsEpCommissionYn_파트너수수료Y_직방쿠폰적용N() {
        OrderRequest orderRequest = OrderRequestBuilder.anOrderRequest().build();
        PaymentOrder paymentOrder = orderRequest.getPaymentOrder();
        AffiliateChannelInfo affiliateChannelInfo = new AffiliateChannelInfo();
        affiliateChannelInfo.setEpCommissionYn(Y);
        affiliateChannelInfo.setDirectVisitCouponYn(N);
        OrderProd orderProd = new OrderProd();
        List<OrderDiscount> orderDiscount = new ArrayList<>();

        paymentOrder.setAffiliateChannelInfo(affiliateChannelInfo);
        paymentOrder.setOrderDiscount(orderDiscount);

        assertThat(orderProdLogic.isEpCommissionYn(orderRequest, orderProd)).isTrue();
    }

    @Test
    public void testIsEpCommissionYn_파트너수수료Y_직방쿠폰적용Y() {
        OrderRequest orderRequest = OrderRequestBuilder.anOrderRequest().build();
        PaymentOrder paymentOrder = orderRequest.getPaymentOrder();
        AffiliateChannelInfo affiliateChannelInfo = new AffiliateChannelInfo();
        affiliateChannelInfo.setEpCommissionYn(Y);
        affiliateChannelInfo.setDirectVisitCouponYn(Y);
        OrderProd orderProd = new OrderProd();
        List<OrderDiscount> orderDiscount = new ArrayList<>();

        paymentOrder.setAffiliateChannelInfo(affiliateChannelInfo);
        paymentOrder.setOrderDiscount(orderDiscount);
        paymentOrder.setOrderDiscountCart(new OrderDiscountCart());

        assertThat(orderProdLogic.isEpCommissionYn(orderRequest, orderProd)).isTrue();
    }

    @Test
    public void testIsEpCommissionYn_파트너수수료Y_직방쿠폰적용Y_직방쿠폰사용() {

        AffiliateChannelInfo affiliateChannelInfo = new AffiliateChannelInfo();
        affiliateChannelInfo.setEpCommissionYn(Y);
        affiliateChannelInfo.setDirectVisitCouponYn(Y);

        List<OrderDiscount> orderDiscountList = new ArrayList<>();
        OrderDiscount orderDiscount = new OrderDiscount();
        orderDiscount.setCouponNo(123);
        orderDiscount.setIssueNo((long)123);
        orderDiscount.setProdNo((long)123);
        orderDiscount.setDiscountKind(OrderDiscountType.PROD_COUPON.getCode());
        orderDiscountList.add(orderDiscount);

        PaymentOrder paymentOrder = new PaymentOrder();
        paymentOrder.setBundleList(Collections.emptyList());
        paymentOrder.setAffiliateChannelInfo(affiliateChannelInfo);
        paymentOrder.setOrderDiscount(orderDiscountList);
        paymentOrder.setOrderDiscountCart(new OrderDiscountCart());

        List<Coupon> couponInfoCheckList = new ArrayList<>();
        RemoteCoupon couponInfoCheckDto = new RemoteCoupon();
        couponInfoCheckDto.setCouponNo(123);
        couponInfoCheckDto.setIssueNo((long)123);
        couponInfoCheckDto.setFirstBuyLimit(RemoteUseRestrictionType.DV);
        couponInfoCheckList.add(Coupon.create(couponInfoCheckDto));

        OrderRequest orderRequest = OrderRequest.create(paymentOrder, Lists.newArrayList(), new PurchaseProdType(), couponInfoCheckList,
                new Membership());
        OrderProd orderProd = new OrderProd();
        orderProd.setProdNo(123);
        assertThat(orderProdLogic.isEpCommissionYn(orderRequest, orderProd)).isFalse();
    }

}
