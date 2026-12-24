package com.wemakeprice.order.adaptor.v1.ordersheet.payment;

import com.wemakeprice.order.adaptor.v1.ordersheet.OrderAdaptorUtil;
import com.wemakeprice.order.adaptor.v1.ordersheet.OrderApiIOException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class PaymentAdaptor {

    private final PaymentApi paymentApi;

    public OrderSheetPaymentResponse findPayment(OrderSheetPaymentRequest request) throws OrderApiIOException {
        return OrderAdaptorUtil.tryWithException(() ->
                OrderAdaptorUtil.toResponse(paymentApi.findPayment(request).execute()));
    }

    public FindPaymentsResponse findPayments(FindPaymentsRequest request) throws OrderApiIOException {
        return OrderAdaptorUtil.tryWithException(() ->
                OrderAdaptorUtil.toResponse(paymentApi.findPayments(request).execute()));
    }

    public List<CardFreeInterestResponse> findCardFreeInterest(String regDate) throws OrderApiIOException {
        return OrderAdaptorUtil.tryWithException(() ->
                OrderAdaptorUtil.toResponse(paymentApi.findCardFreeInterest(regDate).execute()));
    }
}
