package com.wemakeprice.escrow.support.address;

import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Query;

public interface RemoteAddressApi {
    @GET("/v1.0/address/search")
    Call<SearchAddressResponse> searchAddress(@Query("page") int index, @Query("perPage") int pageSize, @Query("q") String query, @Query("os") String os);
}