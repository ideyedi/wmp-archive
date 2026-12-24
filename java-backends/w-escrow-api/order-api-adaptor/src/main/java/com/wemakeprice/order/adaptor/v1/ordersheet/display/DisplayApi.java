package com.wemakeprice.order.adaptor.v1.ordersheet.display;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.POST;

public interface DisplayApi {

    @POST("/v1/display-control/ordersheet")
    Call<OrderSheetDisplayControlResponse> ordersheet(@Body OrderSheetDisplayControlRequest request);
}
