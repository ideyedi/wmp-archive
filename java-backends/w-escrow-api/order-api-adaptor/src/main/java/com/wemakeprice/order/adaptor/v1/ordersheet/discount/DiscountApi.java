package com.wemakeprice.order.adaptor.v1.ordersheet.discount;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.POST;
import retrofit2.http.Path;

public interface DiscountApi {

    @POST("/v1/order/discount/{cartPathNo}/auto-apply")
    Call<AutoDiscountResponse> autoApply(@Path("cartPathNo") long cartPathNo, @Body AutoDiscountRequest autoDiscountRequest);

    @POST("/v1/ordersheet/discount")
    Call<DiscountResponse> find(@Body DiscountRequest request);

}
