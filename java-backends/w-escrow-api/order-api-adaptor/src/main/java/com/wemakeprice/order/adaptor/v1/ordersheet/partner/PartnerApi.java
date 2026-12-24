package com.wemakeprice.order.adaptor.v1.ordersheet.partner;

import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Query;

public interface PartnerApi {

    @GET("/v1/ordersheet/partner/seller/giftOrderYn")
    Call<String> findSellerGiftOrderYn(@Query("partnerId") String partnerId);
}
