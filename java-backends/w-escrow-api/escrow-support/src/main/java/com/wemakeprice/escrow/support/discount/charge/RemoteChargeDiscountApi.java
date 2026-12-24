package com.wemakeprice.escrow.support.discount.charge;

import com.wemakeprice.escrow.support.discount.charge.dto.ChargeDiscountResponse;
import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Path;

public interface RemoteChargeDiscountApi {
    @GET("/chargeDiscount/{prodNo}/{channelId}")
    Call<ChargeDiscountResponse> getChargeDiscount(@Path("prodNo") Long prodNo, @Path("channelId") String channelId);
}