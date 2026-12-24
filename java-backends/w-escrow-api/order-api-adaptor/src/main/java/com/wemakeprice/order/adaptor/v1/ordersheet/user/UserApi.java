package com.wemakeprice.order.adaptor.v1.ordersheet.user;

import retrofit2.Call;
import retrofit2.http.POST;

public interface UserApi {

    @POST("/v1/ordersheet/user")
    Call<OrderSheetUserResponse> find();

}
