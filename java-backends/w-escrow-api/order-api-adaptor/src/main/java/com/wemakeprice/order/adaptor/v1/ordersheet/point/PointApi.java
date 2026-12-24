package com.wemakeprice.order.adaptor.v1.ordersheet.point;

import retrofit2.Call;
import retrofit2.http.POST;

public interface PointApi {
    @POST("/v1/ordersheet/point")
    Call<PointResponse> find();
}
