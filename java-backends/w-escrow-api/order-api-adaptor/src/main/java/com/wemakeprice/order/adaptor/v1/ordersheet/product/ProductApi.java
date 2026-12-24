package com.wemakeprice.order.adaptor.v1.ordersheet.product;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.POST;

public interface ProductApi {

    @POST("/v1/ordersheet/products")
    Call<OrderSheetProductResponse> find(@Body OrderSheetProductRequest request);

}
