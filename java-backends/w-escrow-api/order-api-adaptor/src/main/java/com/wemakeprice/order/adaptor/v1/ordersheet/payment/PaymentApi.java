package com.wemakeprice.order.adaptor.v1.ordersheet.payment;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.Query;

import java.util.List;

public interface PaymentApi {

    @POST("/v1/ordersheet/payment")
    Call<OrderSheetPaymentResponse> findPayment(@Body OrderSheetPaymentRequest request); // TODO: 결제수단 노출방식 개선 후 삭제 예정

    @POST("/v1/ordersheet/payments")
    Call<FindPaymentsResponse> findPayments(@Body FindPaymentsRequest request);

    @GET("/v1/ordersheet/card/freeInterest")
    Call<List<CardFreeInterestResponse>> findCardFreeInterest(@Query("regDate") String regDate);
}
