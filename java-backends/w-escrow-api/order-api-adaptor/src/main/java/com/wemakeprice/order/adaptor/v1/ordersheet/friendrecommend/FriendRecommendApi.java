package com.wemakeprice.order.adaptor.v1.ordersheet.friendrecommend;

import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Query;

public interface FriendRecommendApi {

    @GET("/v1/ordersheet/friend-recommend/receive/policy")
    Call<ReceivePolicyResponse> findReceivePolicy(@Query("dealProdNo") Long dealProdNo, @Query("dealProdClassification") String dealProdClassification);
}
