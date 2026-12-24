package com.wemakeprice.escrow.api.service.order.production;

import com.wemakeprice.HttpRequestHelper;
import com.wemakeprice.escrow.api.core.exception.InvalidRequestParameterException;
import com.wemakeprice.escrow.api.mapper.order.OrderFailMapper;
import com.wemakeprice.escrow.api.service.order.OrderStockService;
import com.wemakeprice.escrow.api.service.order.production.request.OrderRequest;
import com.wemakeprice.escrow.common.Constants;
import com.wemakeprice.escrow.common.dto.cart.CartPathSeed;
import com.wemakeprice.escrow.common.dto.order.production.Bundle;
import com.wemakeprice.escrow.common.dto.payment.Payment;
import com.wemakeprice.escrow.common.dto.payment.PaymentOrder;
import com.wemakeprice.escrow.common.dto.payment.PaymentSeed;
import com.wemakeprice.escrow.common.dto.payment.PaymentStatus;
import com.wemakeprice.escrow.common.dto.response.EscrowApiResult;
import com.wemakeprice.order.discount.coupon.CouponServiceAdaptor;
import org.apache.commons.lang.exception.ExceptionUtils;
import org.assertj.core.util.Lists;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import static com.wemakeprice.escrow.api.service.order.production.request.OrderRequestBuilder.anOrderRequest;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;


@RunWith(MockitoJUnitRunner.class)
public class OrderFailServiceTest {
    @InjectMocks
    private OrderFailService service;

    @Mock
    private OrderStockService orderStockService;

    @Mock
    private OrderFailMapper orderFailMapper;

    @Mock
    private CouponServiceAdaptor couponServiceAdaptor;

    @Captor
    private ArgumentCaptor<PaymentSeed> paymentSeedArgumentCaptor;

    @Captor
    private ArgumentCaptor<Payment> paymentArgumentCaptor;

    @Test
    public void testValidationFail_InvalidRequestParameterException() {
        long cartPathNo = 1001L;
        String partnerId = "111";
        PaymentOrder paymentOrder = new PaymentOrder();
        paymentOrder.setBundleList(Lists.newArrayList(new Bundle()));
        paymentOrder.setCartPathSeed(new CartPathSeed());
        paymentOrder.getCartPathSeed().setCartPathNo(cartPathNo);
        paymentOrder.getCartPathSeed().setPartnerId(partnerId);

        InvalidRequestParameterException exception = InvalidRequestParameterException.create(EscrowApiResult.CLAIM_ORDER_CANCEL_8000);

        service.validationFail(paymentOrder, exception);

        verify(orderStockService).updateStockBuyStatus(paymentOrder.getBundleList(), Constants.STOCK_STATUS_S9);
        verify(orderFailMapper).updateCartPathSeedFail(cartPathNo, partnerId, EscrowApiResult.CLAIM_ORDER_CANCEL_8000.getMessage());
    }

    @Test
    public void testValidationFail_exception() {
        long cartPathNo = 1001L;
        String partnerId = "111";
        PaymentOrder paymentOrder = new PaymentOrder();
        paymentOrder.setBundleList(Lists.newArrayList(new Bundle()));
        paymentOrder.setCartPathSeed(new CartPathSeed());
        paymentOrder.getCartPathSeed().setCartPathNo(cartPathNo);
        paymentOrder.getCartPathSeed().setPartnerId(partnerId);

        Exception exception = new RuntimeException("runtime error ... ");
        String writeErrorMessage = ExceptionUtils.getFullStackTrace(exception).substring(0, 1900);

        service.validationFail(paymentOrder, exception);

        verify(orderStockService).updateStockBuyStatus(paymentOrder.getBundleList(), Constants.STOCK_STATUS_S9);
        verify(orderFailMapper).updateCartPathSeedFail(cartPathNo, partnerId, writeErrorMessage);
    }

    @Test
    public void testOrderFail_exception() {
        long cancelPointAmount = 1000L;
        String pgReturnCode = "pgReturn";
        HttpRequestHelper.createWeMakePriceAppRequest();
        OrderRequest request = anOrderRequest().build();
        request.getPaymentSeed().setPointAmount(cancelPointAmount);
        request.getPgReturn().setReceiveCd(pgReturnCode);
        Exception e = new RuntimeException("runtime");

        //then
        service.orderFail(request, e);

        verify(orderFailMapper).updatePaymentSeedFail(paymentSeedArgumentCaptor.capture());
        verify(orderFailMapper).updatePaymentFail(paymentArgumentCaptor.capture());
        verify(orderStockService).completeStockFail(request.getPaymentOrder(), request.getPurchaseProdType());
        verify(couponServiceAdaptor).cancel(request);

        PaymentSeed updatedPaymentSeed = paymentSeedArgumentCaptor.getValue();
        assertThat(updatedPaymentSeed.getPaymentStatus()).isEqualTo(PaymentStatus.F4);
        assertThat(updatedPaymentSeed.getCancelPointAmount()).isEqualTo(cancelPointAmount);
        assertThat(updatedPaymentSeed.getChgDt()).isNotBlank();

        Payment updatedPayment = paymentArgumentCaptor.getValue();
        assertThat(updatedPayment.getPaymentStatus()).isEqualTo(PaymentStatus.F4);
        assertThat(updatedPayment.getChgDt()).isNotBlank();
        assertThat(updatedPayment.getComment()).contains("java.lang.RuntimeException: runtime");
        assertThat(updatedPayment.getReceiveCd()).isEqualTo(pgReturnCode);
    }

    @Test
    public void testOrderFail_InvalidRequestParameterException() {
        long cancelPointAmount = 1000L;
        String pgReturnCode = "pgReturn";
        HttpRequestHelper.createWeMakePriceAppRequest();
        OrderRequest request = anOrderRequest().build();
        request.getPaymentSeed().setPointAmount(cancelPointAmount);
        request.getPgReturn().setReceiveCd(pgReturnCode);
        InvalidRequestParameterException e = InvalidRequestParameterException.create(EscrowApiResult.BASKET_LIMIT_PROD);

        //then
        service.orderFail(request, e);

        verify(orderFailMapper).updatePaymentSeedFail(paymentSeedArgumentCaptor.capture());
        verify(orderFailMapper).updatePaymentFail(paymentArgumentCaptor.capture());
        verify(orderStockService).completeStockFail(request.getPaymentOrder(), request.getPurchaseProdType());
        verify(couponServiceAdaptor).cancel(request);

        PaymentSeed updatedPaymentSeed = paymentSeedArgumentCaptor.getValue();
        assertThat(updatedPaymentSeed.getPaymentStatus()).isEqualTo(PaymentStatus.F4);
        assertThat(updatedPaymentSeed.getCancelPointAmount()).isEqualTo(cancelPointAmount);
        assertThat(updatedPaymentSeed.getChgDt()).isNotBlank();

        Payment updatedPayment = paymentArgumentCaptor.getValue();
        assertThat(updatedPayment.getPaymentStatus()).isEqualTo(PaymentStatus.F4);
        assertThat(updatedPayment.getChgDt()).isNotBlank();
        assertThat(updatedPayment.getComment()).isEqualTo(EscrowApiResult.BASKET_LIMIT_PROD.getMessage());
        assertThat(updatedPayment.getReceiveCd()).isEqualTo(pgReturnCode);
    }
}