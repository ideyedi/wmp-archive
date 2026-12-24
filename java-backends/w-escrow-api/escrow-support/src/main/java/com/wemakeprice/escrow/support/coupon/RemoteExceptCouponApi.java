package com.wemakeprice.escrow.support.coupon;

import retrofit2.Call;
import retrofit2.http.POST;
import retrofit2.http.Query;

/**
 * mq를 통해 처리하는경우, No thread-bound request found 오류 발생되어 별도 구성함
 */
public interface RemoteExceptCouponApi {

    /* 첫구매 정보 저장 */
    @POST("/escrow/coupon/firstIssued")
    Call<Void> firstIssued(@Query("mid") long mid, @Query("paymentDt") String paymentDt);
}
